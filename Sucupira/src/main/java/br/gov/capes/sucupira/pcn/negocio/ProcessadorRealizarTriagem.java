package br.gov.capes.sucupira.pcn.negocio;

import java.util.Date;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dominio.PendenciaChancelaTriagem;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorContextoAvaliacao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.SituacaoTriagem;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoTriagem;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Classe responsável nas validações de regra de negócio que envolve a 
 * realização de triagem
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorRealizarTriagem extends ProcessadorSucupira {

	/** Responsável nas validações de regra de negócio de proposta de programa 
	 * de pó-graduação */
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	/** Responsável nas validações de regra de negócio no que diz respeito a
	 * clientela */
	@EJB
	private ProcessadorContextoAvaliacao processadorClientela;
	
	/** Responsável pelas consultas referente a proposta de programa de pós-graduação */
	@Inject
	private PropostaProgramaDao daoProposta;
	
	/**
	 * Método responsável em salvar os dados pendência, chancela ou triagem
	 * 
	 * @param pendencia
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void salvar(PendenciaChancelaTriagem pendencia) throws DAOException, NegocioException{
		
		PropostaPrograma proposta = daoProposta.findByPrimaryKey(pendencia.getProposta());
		PropostaSituacao ultimaSituacao = getGenericDao().findByPrimaryKey(proposta.getSituacao());
		
		if (ultimaSituacao.getTipo().isPendenteChancelaEnquadramento())
			throw new NegocioException("A proposta já foi analisada anteriormente e está com pendência de chancela pelo coordenador de área.");
		
		if (ultimaSituacao.getTipo().isEnquadramentoRealizado())
			throw new NegocioException("Já foi realizada triagem na proposta selecionada.");
		
		pendencia.setProposta(proposta);
		pendencia.setAreaConhecimentoAtual(proposta.getAreaConhecimento());
		RelacionamentoPessoa rel = new RelacionamentoPessoa();
		rel.setId(getUsuarioLogado().getConsultor().getId());

		pendencia.setPessoa(rel);
		
		
		getGenericDao().clearSession();
		
		saveOrUpdate(pendencia);
		
		if(ultimaSituacao.isInclusoClientelaTriagemAtualmente()){

			PropostaSituacao novaSituacao = new PropostaSituacao();
			novaSituacao.setTipo(ultimaSituacao.getTipo());
			novaSituacao.setDescricao(pendencia.getJustificativa());
			novaSituacao.setPessoa(getUsuarioLogado().getPessoaFisica());
			novaSituacao.setProposta(proposta);
			novaSituacao.setDataCadastro(new Date());
			
			getGenericDao().save(novaSituacao);
			
			proposta.setSituacao(novaSituacao);
			
			getGenericDao().updateField(PropostaPrograma.class, proposta.getId(), "situacao.id", novaSituacao.getId());
			
		}else{
			
			ultimaSituacao.setDescricao(pendencia.getJustificativa());
			ultimaSituacao.setPessoa(getUsuarioLogado().getPessoaFisica());
			
			getGenericDao().update(ultimaSituacao);
			
			proposta.setSituacao(ultimaSituacao);
		}
		
		atualizaSituacaoTriagem(proposta, TipoSituacaoTriagem.DISPONIVEL);
	}
	
	/**
	 * Responsável em cadastrar uma triagem
	 * 
	 * @param proposta
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrar(PropostaPrograma proposta) throws DAOException, NegocioException{
		
		validar(proposta);
			
		PropostaPrograma propostaAnterior = daoProposta.findByPrimaryKey(PropostaPrograma.class, proposta.getId());
		
		String msgConhecimentoSituacao = "";
		String msgAvaliacaoSituacao = "";
		
		boolean avaliacaoAlterada = !propostaAnterior.getAreaAvaliacao().equals(proposta.getAreaAvaliacao());
		boolean conhecimentoAlterada = !propostaAnterior.getAreaConhecimento().equals(proposta.getAreaConhecimento());
		
		if (avaliacaoAlterada ){
			msgAvaliacaoSituacao += "A Área de Avaliação da proposta foi alterada de "+propostaAnterior.getAreaAvaliacao().getNome().trim()+" para "+proposta.getAreaAvaliacao().getNome().trim()+".";
		} 
		
		if (conhecimentoAlterada) {
			msgConhecimentoSituacao += "A Área de Conhecimento da proposta foi alterada de "+propostaAnterior.getAreaConhecimento().getNome().trim()+" para "+proposta.getAreaConhecimento().getNome().trim()+".";
		}
		
		getGenericDao().updateFields(PropostaPrograma.class, proposta.getId(), new String[]{"id_area_avaliacao","id_area_conhecimento"}, 
				new Object[]{proposta.getAreaAvaliacao().getId(),proposta.getAreaConhecimento().getId()});

		String justificativa = proposta.getJustificativa();
		
		if (!msgAvaliacaoSituacao.isEmpty()){
			String msgSituacao = msgAvaliacaoSituacao+" "+msgConhecimentoSituacao;
			
			proposta.setJustificativa(msgSituacao);
			
			getGenericDao().clearSession();
			
			processadorProposta.atualizarSituacao(proposta, TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO);
			
		} else if (!msgConhecimentoSituacao.isEmpty()) {
			String msgSituacao = msgConhecimentoSituacao;
			
			proposta.setJustificativa(msgSituacao);
			
			getGenericDao().clearSession();
			
			processadorProposta.atualizarSituacao(proposta, TipoSituacaoProposta.MUDANCA_AREA_AVALIACAO);
		}
		
		proposta.setJustificativa(justificativa);
		
		getGenericDao().clearSession();
		
		processadorProposta.atualizarSituacao(proposta, TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO);
		
		registrarPendenciaChancelaTriagem(proposta, propostaAnterior);
		
		atualizaSituacaoTriagem(proposta, TipoSituacaoTriagem.TRIAGEM_REALIZADA);
		
		processadorClientela.inativarPropostaClientela(proposta, TipoEtapa.TRIAGEM);
	}
	
	/**
	 * Método responsável em cadastrar uma pendência ou chancela
	 * 
	 * @param proposta
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrarPendenciaChancela(PropostaPrograma proposta) throws DAOException, NegocioException{
		
		PendenciaChancelaTriagem pendCadastrada = getGenericDao().findByExactField(PendenciaChancelaTriagem.class, "id_prop_programa", proposta.getId());
		PropostaPrograma propostaPend = daoProposta.findByPrimaryKey(proposta);
		
		if (ValidatorUtil.isNotEmpty(pendCadastrada)){

			PropostaSituacao ultimaSituacao = getGenericDao().findByPrimaryKey(propostaPend.getSituacao());
			
			if (ultimaSituacao.getTipo().isPendenteChancelaEnquadramento())
				throw new NegocioException("A proposta já foi analisada anteriormente e está com pendência de chancela pelo coordenador de área.");
			
			if (ultimaSituacao.getTipo().isEnquadramentoRealizado())
				throw new NegocioException("Já foi realizada triagem na proposta selecionada.");
		} else {
			pendCadastrada = new PendenciaChancelaTriagem();
		}
		
		pendCadastrada.setProposta(propostaPend);
		pendCadastrada.setAreaConhecimentoAtual(propostaPend.getAreaConhecimento());
		pendCadastrada.setAreaConhecimentoNova(proposta.getAreaConhecimento());
		pendCadastrada.setJustificativa(proposta.getJustificativa());
		
		RelacionamentoPessoa rel = getUsuarioLogado().getConsultor();
		pendCadastrada.setPessoa(rel);
		
		propostaPend.setJustificativa(proposta.getJustificativa());
		
		processadorProposta.atualizarSituacao(propostaPend, TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO);
		
		getGenericDao().clearSession();
		
		saveOrUpdate(pendCadastrada);
		
		atualizaSituacaoTriagem(proposta, TipoSituacaoTriagem.TRIAGEM_REALIZADA);
	}
	
	/**
	 * Método responsável em registrar pendência, chancela ou triagem
	 * 
	 * @param propostaAtual
	 * @param propostaAnterior
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void registrarPendenciaChancelaTriagem(PropostaPrograma propostaAtual, PropostaPrograma propostaAnterior) throws DAOException, NegocioException{
		PendenciaChancelaTriagem pendCadastrada = getGenericDao().findByExactField(PendenciaChancelaTriagem.class, "id_prop_programa", propostaAtual.getId());
		
		if (ValidatorUtil.isEmpty(pendCadastrada)){
			pendCadastrada = new PendenciaChancelaTriagem();
		}
		
		pendCadastrada.setProposta(propostaAtual);
		pendCadastrada.setAreaConhecimentoAtual(propostaAnterior.getAreaConhecimento());
		pendCadastrada.setAreaConhecimentoNova(propostaAtual.getAreaConhecimento());
		pendCadastrada.setJustificativa(propostaAtual.getJustificativa());
		pendCadastrada.setDtChancelaTriagem(new Date());
		
		RelacionamentoPessoa rel = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoaTipoSubPapelTipoSuperPapelTipoRelacionamento(getUsuarioLogado().getPessoaFisica().getId(), 
				TipoPapelPessoa.CONSULTOR, TipoPapelPessoa.REFERENCIA_CONSULTOR, TipoRelacionamentoPessoa.CONSULTORIA);
		pendCadastrada.setPessoa(rel);
		
		saveOrUpdate(pendCadastrada);
	}
	
	/**
	 * Método responsável em atualizar a situação atual da triagem
	 * 
	 * @param proposta
	 * @param tipoSituacao
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void atualizaSituacaoTriagem(PropostaPrograma proposta, long tipoSituacao) throws DAOException, NegocioException{
		SituacaoTriagem situacao = getGenericDao().findByExactField(SituacaoTriagem.class, "proposta.id", proposta.getId());
		
		if(ValidatorUtil.isNotEmpty(situacao) && situacao.getTipo().isEmUso() 
			&& ValidatorUtil.isNotEmpty(situacao.getConsultor())
			&& !situacao.getConsultor().equals(getUsuarioLogado().getPessoaFisica()))
			throw new NegocioException("Não é possível selecionar esta proposta pois o consultor(a) " + situacao.getConsultor().getNmPessoa() + " está utilizando-a.");
		else{
			if(ValidatorUtil.isEmpty(situacao))
				situacao = new SituacaoTriagem();
			
			situacao.setProposta(proposta);
			situacao.setConsultor(getUsuarioLogado().getPessoaFisica());
			situacao.setTipo(new TipoSituacaoTriagem(tipoSituacao));
			saveOrUpdate(situacao);
			
			proposta.setSituacaoTriagem(situacao);
		}
	}
	
	/**
	 * Método responsável em verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @param proposta
	 * @throws DAOException
	 * @throws NegocioException
	 */
	private void validar(PropostaPrograma proposta) throws DAOException, NegocioException{
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (ValidatorUtil.isEmpty(proposta)){
			lista.addErro("Não foi possível acessar as informações da proposta.");
		} else {
			if (ValidatorUtil.isEmpty(proposta.getAreaAvaliacao())){
				lista.addErro("Não foi possível encontrar a área de avaliação da proposta selecionada.");
			} 
			
			if (ValidatorUtil.isEmpty(proposta.getAreaConhecimento())){
				lista.addErro("Não foi possível encontrar a área de conhecimento da proposta selecionada.");
			}
			
			PropostaSituacao ultimaSituacao = getGenericDao().findByPrimaryKey(proposta.getSituacao());
			
			if (ultimaSituacao.getTipo().isEnquadramentoRealizado())
				lista.addErro("A proposta selecionada já passou por triagem anteriormente.");
		}
		
		if (!lista.isEmpty())
			throw new NegocioException(lista);
		
	}
	
}