package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PendenciaChancelaTriagem;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações de regra de negócio referente a chancela de triagem
 * de cursos novos
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorChancelaTriagem extends ProcessadorSucupira {

	/** Responsável pelas validações de regra de proposta de programa de pós-graduação */
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	/** Responsável pelas consultas de proposta de programa de pós-graduação */
	@Inject
	private PropostaProgramaDao daoProposta;
	
	/**
	 * Método responsável por realizar o cadastro de uma pendência em Chancela ou triagem
	 * 
	 * @param pendencia
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrar(PendenciaChancelaTriagem pendencia) throws DAOException, NegocioException{
		
		if (ValidatorUtil.isNotEmpty(pendencia.getProposta()) 
				&& ValidatorUtil.isNotEmpty(pendencia.getAreaConhecimentoNova()) 
				&& ValidatorUtil.isNotEmpty(pendencia.getAreaConhecimentoNova().getAreaAvaliacao())){
			
			PropostaPrograma propostaAnterior = daoProposta.findByPrimaryKey(PropostaPrograma.class, pendencia.getProposta().getId());
			
			String msgConhecimentoSituacao = "";
			String msgAvaliacaoSituacao = "";
			
			boolean avaliacaoAlterada = !propostaAnterior.getAreaAvaliacao().equals(pendencia.getAreaConhecimentoNova().getAreaAvaliacao());
			boolean conhecimentoAlterada = !propostaAnterior.getAreaConhecimento().equals(pendencia.getAreaConhecimentoNova());
			
			if (avaliacaoAlterada){
			
				msgAvaliacaoSituacao += "A Área de Avaliação da propsota foi alterada de "+propostaAnterior.getAreaAvaliacao().getNome().trim()+" para "+pendencia.getAreaConhecimentoNova().getAreaAvaliacao().getNome().trim()+".";
				msgConhecimentoSituacao += "A Área de Conhecimento da proposta foi alterada de "+propostaAnterior.getAreaConhecimento().getNome().trim()+" para "+pendencia.getAreaConhecimentoNova().getNome().trim()+".";
				
			} else if (conhecimentoAlterada) {
				throw new NegocioException("Não é possível alterar a Área de Conhecimento sem alterar a Área de Avaliação.", "Nova Área de Conhecimento");
			}
			
			propostaAnterior.setAreaConhecimento(pendencia.getAreaConhecimentoNova());
			propostaAnterior.setAreaAvaliacao(pendencia.getAreaConhecimentoNova().getAreaAvaliacao());
			processadorProposta.saveOrUpdate(propostaAnterior);
			
			getGenericDao().clearSession();
			
			Date dataChancela = new Date();
			pendencia.setDtChancelaTriagem(dataChancela);
			getGenericDao().updateField(PendenciaChancelaTriagem.class, pendencia.getId(), "dtChancelaTriagem", dataChancela);
			
			String justificativa = "Chancela relaizada pelo coordenador de área.";
			
			if (!msgAvaliacaoSituacao.isEmpty()){
				String msgSituacao = msgAvaliacaoSituacao+" "+msgConhecimentoSituacao;
				
				pendencia.getProposta().setJustificativa(msgSituacao);
				
				getGenericDao().clearSession();
				
				processadorProposta.atualizarSituacao(pendencia.getProposta(), TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO);
				
			}
			
			pendencia.getProposta().setJustificativa(justificativa);
			
			getGenericDao().clearSession();
			
			processadorProposta.atualizarSituacao(pendencia.getProposta(), TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
			
			enviarEmailChancela(pendencia, propostaAnterior, getUsuarioLogado().getPessoaFisica().getId(),pendencia.getPessoa().getPessoaFisica().getId());
		}
		
	}
	
	/**
	 * Método responsável em enviar email para o coordenador e/ou consultor referenta a 
	 * situação chancela de triagem da proposta
	 * 
	 * @param pendencia
	 * @param proposta
	 * @param idPessoaCoord
	 * @param idPessoaCons
	 * @throws DAOException 
	 */
	private void enviarEmailChancela(PendenciaChancelaTriagem pendencia, PropostaPrograma proposta, Long idPessoaCoord, Long idPessoaCons) throws DAOException{
		
		String conteudoCoord = "Prezado(a) Coordenador(a) de Área,<br><br>" +
				"A chancela de triagem da proposta de cursos novos, com os seguintes dados:<br><br>" +
				"Número/Ano: <b>" + pendencia.getProposta().getNumeroAno() + "</b><br>" +
				"Instituição de Ensino: <b>" + pendencia.getProposta().getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
				"Programa: <b>" + pendencia.getProposta().getDescricaoPrograma() + "</b><br>" +
				"Coordenador(a): <b>" + pendencia.getProposta().getPessoa().getNmPessoa() + "</b><br>" +
				"Situação: <b>" + pendencia.getProposta().getSituacao().getTipo().getNome() + "</b><br><br>"+
				"foi realizada no dia "+StringUtil.formataData(pendencia.getDtChancelaTriagem())+", "+
				"passando da Área Básica <b>" + pendencia.getProposta().getAreaConhecimento().getNome().trim().toUpperCase() + "</b> "+
				"e Área de Avaliação <b>"+pendencia.getProposta().getAreaAvaliacao().getNome().trim().toUpperCase()+"</b>" +
				"para Área Básica <b>" + proposta.getAreaConhecimento().getNome().trim().toUpperCase() + "</b> "+ 
				"e Área de Avaliação <b>" + proposta.getAreaAvaliacao().getNome().trim().toUpperCase() + "</b>.";
		
		String conteudoCons = "Prezado(a) Consultor(a),<br><br>" +
				"A chancela da triagem da proposta de cursos novos, com os seguintes dados:<br><br>" +
				"Número/Ano: <b>" + pendencia.getProposta().getNumeroAno() + "</b><br>" +
				"Instituição de Ensino: <b>" + pendencia.getProposta().getIntituicaoEnsino().getInstituicao().getNomeSigla() + "</b><br>" +
				"Programa: <b>" + pendencia.getProposta().getDescricaoPrograma() + "</b><br>" +
				"Coordenador(a): <b>" + pendencia.getProposta().getPessoa().getNmPessoa() + "</b><br>" +
				"Situação: <b>" + pendencia.getProposta().getSituacao().getTipo().getNome() + "</b><br><br>"+
				"foi realizada no dia "+StringUtil.formataData(pendencia.getDtChancelaTriagem())+", "+
				"passando da Área Básica <b>" + pendencia.getProposta().getAreaConhecimento().getNome().trim().toUpperCase() + "</b> "+
				"e Área de Avaliação <b>"+pendencia.getProposta().getAreaAvaliacao().getNome().trim().toUpperCase()+"</b>" +
				"para Área Básica <b>" + proposta.getAreaConhecimento().getNome().trim().toUpperCase() + "</b> "+ 
				"e Área de Avaliação <b>" + proposta.getAreaAvaliacao().getNome().trim().toUpperCase() + "</b>.";
		
		if(idPessoaCoord != null)
			enviarEmail(getDao(CorreioEletronicoDao.class).
				findEmailPrincipal(idPessoaCoord), 
				"Chancela de Triagem da Proposta de Cursos Novos", conteudoCoord);
		
		if(idPessoaCons != null)
			enviarEmail(getDao(CorreioEletronicoDao.class).
				findEmailPrincipal(idPessoaCons), 
				"Chancela de Triagem da Proposta de Cursos Novos", conteudoCons);
		
	}
	
}
