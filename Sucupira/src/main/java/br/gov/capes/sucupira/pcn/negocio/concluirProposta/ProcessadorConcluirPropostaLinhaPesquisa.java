package br.gov.capes.sucupira.pcn.negocio.concluirProposta;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.LinhaPesquisa;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorLinhaPesquisa;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.exception.concluirproposta.ConcluirPropostaLinhaPesquisaException;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Encarregado de concluir a proposta salvando os dados das linhas de pesquisa 
 * @author Jusabe Samuel
 */
@Stateless
public class ProcessadorConcluirPropostaLinhaPesquisa extends ProcessadorSucupira{

	@EJB
	private ProcessadorLinhaPesquisa processadorLinhaPesquisa;
	
	@Inject
	private LinhaPesquisaDao linhaPesquisaDao;
	
	/**
	 * Salva todas as linhas de pesquisa associadas a proposta de programa
	 * @param propostaPrograma
	 * @param programa
	 * @param mapaPropostaAreaConcentracao
	 * @throws DAOException
	 */
	public void cadastrarLinhas(PropostaPrograma propostaPrograma, Programa programa, Map<PropostaAreaConcentracao, AreaConcentracaoPrograma> mapaPropostaAreaConcentracao) throws ConcluirPropostaLinhaPesquisaException {
		
		PropostaLinhaPesquisa propLinhaAtual = null;
		
		try{
		
			List<PropostaLinhaPesquisa> listaPropostaLinha = getGenericDao().findByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", propostaPrograma.getId());
			
			//Se não tem linhas, então faz nada
			if(isEmpty(listaPropostaLinha)){
				return;
			}
			
			for(PropostaLinhaPesquisa propLinha : listaPropostaLinha){
				
				propLinhaAtual = propLinha;
				
				LinhaPesquisa linha = new LinhaPesquisa();
				linha.setAreaConcentracaoPrograma(mapaPropostaAreaConcentracao.get(propLinha.getAreaConcentracao()));
				linha.setDescricao(propLinha.getDescricao());
				linha.setDhInicio(new Date());
				linha.setNome(propLinha.getNome().toUpperCase().trim());
				linha.setPrograma(programa);
				
				List<LinhaPesquisa> linhas = linhaPesquisaDao.findByNomeExato(linha.getNome(), linha.getPrograma().getId());
				if(ValidatorUtil.isEmpty(linhas)){
					save(linha);
				}
					
			}
		
		//Se foi outra exceção fora negócio exception, então deu ruim e escala a exceção!!
		}catch(Exception e){
			
			if(propLinhaAtual == null){
				throw new ConcluirPropostaLinhaPesquisaException(propostaPrograma, e);
			}else{
				throw new ConcluirPropostaLinhaPesquisaException(propLinhaAtual, e);
			}
			
		}
		
	}
	
}
