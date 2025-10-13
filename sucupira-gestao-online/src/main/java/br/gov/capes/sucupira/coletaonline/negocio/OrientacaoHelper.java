package br.gov.capes.sucupira.coletaonline.negocio;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.util.List;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;

/**
 * Helper responsável pela Orientação
 * 
 * @author Jusabe Samuel
 *
 */
public class OrientacaoHelper {
	
	/**
	 * Atualiza o index da coleção dos orientadores
	 */
	public static void atualizaIndexColecaoOrientadores(List<Orientacao> orientacoes){
		
		if(!isEmpty(orientacoes)){
			int i = 0;
			for(Orientacao o : orientacoes)
				o.setIndexColecao(i++);
		}
	}
	
	/**
	 * Valida os dados do orientador e retorna uma lista de mensagens de validação
	 * 
	 * @param orientacao
	 * @return
	 * @throws DAOException
	 */
	public static ListaMensagens validateOrientador(Orientacao orientacao, Discente discente, DiscenteSituacaoCurso matricula, GenericDao genericDao) throws DAOException{
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(orientacao.getRelacionamentoOrientador(), "Orientador", lista);
		ValidatorUtil.validateRequiredData(orientacao.getInicio(), "Início da Orientação", lista);
		
		if(!isEmpty(orientacao.getInicio()) && !isEmpty(orientacao.getFim()))
			ValidatorUtil.validaOrdemTemporalDatas(orientacao.getInicio(), orientacao.getFim(), true, "Período de Orientação", lista);
		
		
		if(!isEmpty(orientacao.getInicio()) && !isEmpty(discente.getDataAlteracaoSituacao())){
			ValidatorUtil.validaDataMaiorDataAtual(orientacao.getInicio(), "Início da Orientação", lista);
			
			discente.setDataAlteracaoSituacao(CalendarUtil.descartarHoras(discente.getDataAlteracaoSituacao()));
			
			if(discente.getSituacao().isEntrada() && discente.getSituacao().isInAssociadoMatricula()){
				orientacao.setInicio(CalendarUtil.descartarHoras(orientacao.getInicio()));
				if(orientacao.getInicio().before(discente.getDataAlteracaoSituacao())){
					lista.addErro("O início da orientação deve ser maior ou igual à data de matrícula: " + StringUtil.formataData(discente.getDataAlteracaoSituacao()) + ".");
				}
			}else if(discente.getSituacao().isSaida()){
				
				if( ! ValidatorUtil.isEmpty(matricula)) {
					matricula.setData(CalendarUtil.descartarHoras(matricula.getData()));
					if(orientacao.getInicio().before(matricula.getData()))
						lista.addErro("O início da orientação deve ser maior ou igual à data de matrícula: " + StringUtil.formataData(matricula.getData()) + ".");
				} else {
					lista.addErro("Não foi encontrada a matrícula do discente autor do Trabalho de Conlusão. Por favor, entre em contato com a CAPES, " +
							"através do chamado de atendimento, informando os dados do trabalho de conlusão.");
				}				

				if(orientacao.getInicio().after(discente.getDataAlteracaoSituacao())){
					lista.addErro("O início da orientação deve ser menor ou igual à data da situação: "+StringUtil.formataData(discente.getDataAlteracaoSituacao())+".");
				}
			}
		}
		
		if(!lista.isEmpty())
			return lista;
		
		orientacao.setRelacionamentoOrientador(genericDao.findByPrimaryKey(RelacionamentoPessoa.class, orientacao.getRelacionamentoOrientador().getId()));
				
		if( ! ValidatorUtil.isEmpty(discente.getPessoa())) {
			if(orientacao.getPessoaOrientador().getId() == discente.getPessoa().getId())
				lista.addErro("O discente não pode ter como orientador a si próprio.");			
		}	
		
		//Verifica se há concomitancia de datas de orientação.
		for(Orientacao o : discente.getOrientadores()){
			
			if(ValidatorUtil.existeConcomitancia(orientacao.getInicio(), orientacao.getFim(), o.getInicio(), o.getFim())){
				
				if(o.getIndexColecao() != orientacao.getIndexColecao()){
					
					if(o.getRelacionamentoOrientador().getId() == orientacao.getRelacionamentoOrientador().getId()){
						lista.addErro("Não pode haver período concomitante para um orientador já informado.");
						break;
					}else if(o.isInPrincipal() && orientacao.isInPrincipal()){
						lista.addErro("Não pode haver período concomitante para orientadores principais.");
						break;
					}
				}
			}
		}
		
		return lista;
	}

}
