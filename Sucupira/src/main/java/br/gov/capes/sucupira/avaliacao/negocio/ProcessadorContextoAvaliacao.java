package br.gov.capes.sucupira.avaliacao.negocio;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaProposta;
import br.gov.capes.sucupira.avaliacao.helper.AgendaClientelaHelper;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio
 * referentes ao Contexto de Avaliação
 * 
 * @author Taeko Elias
 *
 */
@Stateless
public class ProcessadorContextoAvaliacao extends ProcessadorSucupira {

	/** Responsável pelas validações de regra de negócio referente a proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	/** Responsável pelas consultas de propsotas de entidade avaliativa */
	@Inject
	private EntidadeAvaliativaPropostaDao entAvaliativaPropostaDao;
	
	/** Responsável pelas consultas referente ao contexto de avaliação */
	@Inject
	private ContextoAvaliacaoDao contextoAvaliacaoDao;
	
	@EJB
	private ProcessadorPreenchimentoFicha processadorPreenchimento;
	
	public void cadastrar(ContextoAvaliacao contexto, List<PropostaPrograma> propostasAssociadas, List<RelacionamentoPessoa> comissao) throws NegocioException, DAOException {
		validarContexto(contexto);
		validarProposta(contexto,propostasAssociadas);
		validarComissao(contexto,comissao);
		
		saveOrUpdate(contexto);
		cadastrarConsultores(contexto, comissao);
		cadastrarPropostasAssociadas(contexto, propostasAssociadas);
		
	}
	
	public void remover(ContextoAvaliacao contexto) throws DAOException, NegocioException{
		validarRemocaoProposta(contexto,new ArrayList<PropostaPrograma>());
		
		List<EntidadeAvaliativaProposta> entidades = entAvaliativaPropostaDao.findEntidadesByContexto(contexto.getId());
		for (EntidadeAvaliativaProposta entidade : entidades){
			retornarPropostaRemovida(entidade.getPropostaPrograma());
			remove(entidade);
		}
		
		List<ContextoRelacionamento> comissao = getDao(ContextoRelacionamentoDao.class).findByContextoAvaliacao(contexto.getId());
		for (ContextoRelacionamento consultor : comissao){
			remove(consultor);
		}
		
		remove(contexto);
	}
	
	/**
	 * Método responsável pelo cadastro de consultores no contexto de avaliação
	 * 
	 * @param contexto
	 * @throws DAOException 
	 */
	public void cadastrarConsultores(ContextoAvaliacao contexto, List<RelacionamentoPessoa> consultores) throws DAOException{
		List<ContextoRelacionamento> listaAtual = getDao(ContextoRelacionamentoDao.class).findByContextoAvaliacao(contexto.getId());

		for(RelacionamentoPessoa rel : consultores){
			boolean existe = false;
			
			for(ContextoRelacionamento contRel : listaAtual){
				if(contRel.getRelacionamento().getId() == rel.getId()){
					if (rel.isSelecionado()) {
						if (contRel.isRelatorCtc() != rel.isRelator()) {
							getGenericDao().updateField(ContextoRelacionamento.class, contRel.getId(), "in_relator_ctc", rel.isRelator());
						}
						existe = true;
						break;
					}
				}
			}
			
			if(!existe && rel.isSelecionado()){
				ContextoRelacionamento cr = new ContextoRelacionamento();
				cr.setContextoAvaliacao(contexto);
				cr.setRelacionamento(rel);
				cr.setRelatorCtc(rel.isRelator());
				save(cr);
			}
		}
		
		for(ContextoRelacionamento contRel : listaAtual){
			boolean existe = false;
			for(RelacionamentoPessoa rel : consultores){
				
				if(contRel.getRelacionamento().getId() == rel.getId()){
					if (rel.isSelecionado()) {
						existe = true;
						break;
					}
				}
			}
			
			if(!existe){
				remove(contRel);
			}
		}
	}
	
	private void cadastrarPropostasAssociadas(ContextoAvaliacao contexto, List<PropostaPrograma> propostasAssociadas) throws DAOException, NegocioException {
		List<EntidadeAvaliativaProposta> entidades = entAvaliativaPropostaDao.findEntidadesByContexto(contexto.getId());
		
		for (PropostaPrograma proposta : propostasAssociadas){
			boolean existe = false;
			for (EntidadeAvaliativaProposta entidade : entidades){
				if (proposta.equals(entidade.getPropostaPrograma())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				EntidadeAvaliativaProposta entidade = new EntidadeAvaliativaProposta();
				entidade.setContextoAvaliacao(contexto);
				entidade.setPropostaPrograma(proposta);
				entidade.setAtivo(true);
				save(entidade);
				atualizarSituacaoProposta(contexto,proposta);
			}
			
		}
		
		for (EntidadeAvaliativaProposta entidade : entidades){
			boolean existe = false;
			for (PropostaPrograma proposta : propostasAssociadas){
				if (proposta.equals(entidade.getPropostaPrograma())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				retornarPropostaRemovida(entidade.getPropostaPrograma());
				remove(entidade);
			}
		}
	}

	private void retornarPropostaRemovida(PropostaPrograma propostaPrograma) throws DAOException {
		PropostaSituacao situacaoAnterior = getDao(PropostaSituacaoDao.class).findSituacaoAnteriorPropostaPrograma(propostaPrograma.getId());
		PropostaSituacao situacaoAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(propostaPrograma.getId());
		
		getGenericDao().updateFields(PropostaPrograma.class, propostaPrograma.getId(), 
				new String[]{"id_prop_situacao","ds_usuario_ultima_alteracao","dh_ultima_alteracao"}, 
				new Object[]{situacaoAnterior.getId(),getUsuarioLogado().getLogin(),new Date()});
		
		remove(situacaoAtual);
	}

	private void atualizarSituacaoProposta(ContextoAvaliacao contexto,PropostaPrograma proposta) throws DAOException, NegocioException {
		long tipoSituacao = 0;
		
		if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao())
			tipoSituacao = TipoSituacaoProposta.PENDENTE_ANALISE_MERITO;
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isTriagem())
			tipoSituacao = TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA;
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise())
			tipoSituacao = TipoSituacaoProposta.PENDENTE_ANALISE_CTC;
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao())
			tipoSituacao = TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC;
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao())
			tipoSituacao = TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO;
		
		proposta.setJustificativa(getTextoJustificativaClientela(contexto));
		processadorProposta.atualizarSituacao(proposta, tipoSituacao);
	}

	/**
	 * Método responsável em retornar uma mensagem de justificativa de inclusão de uma proposta
	 * em uma clientela
	 * 
	 * @param tipoEtapa
	 * @return
	 * @throws NegocioException
	 */
	private String getTextoJustificativaClientela(ContextoAvaliacao contexto) throws NegocioException{
		String just =  "Inclusão em Clientela de %s.";
		
		if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao())
			return String.format(just, "Avaliação");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isTriagem())
			return String.format(just, "Triagem");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise())
			return String.format(just, "Homologação da Avaliação");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao())
			return String.format(just, "Homologação da Reconsideração");
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao())
			return String.format(just, "Reconsideração da Avaliação");
		
		return null;
	}
	
	private void validarContexto(ContextoAvaliacao contexto) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(contexto.getPeriodoAvaliacao(), "Período de Avaliação", erros);
		ValidatorUtil.validateRequired(contexto.getEtapaAvaliacao(), "Etapa de Avaliação", erros);
		ValidatorUtil.validateRequired(contexto.getAreaAvaliacao(), "Área de Avaliação", erros);
		ValidatorUtil.validateCampoDate(contexto.getDataInicial(), "Data Inicial", erros);
		ValidatorUtil.validateCampoDate(contexto.getDataFinal(), "Data Final", erros);
		ValidatorUtil.validaOrdemTemporalDatas(contexto.getDataInicial(), contexto.getDataFinal(), true, "Período", erros);
		
		if (contextoAvaliacaoDao.existeClientela(contexto.getId(), contexto.getEtapaAvaliacao().getId(), 
				contexto.getEtapaAvaliacao().getTipoEtapa().getId(), contexto.getAreaAvaliacao().getId(), 
				ValidatorUtil.isNotEmpty(contexto.getModalidade()) ? contexto.getModalidade().getId() : null))
			erros.addErro("Já existe uma clientela agendada nesse período com a mesma etapa, área e modalidade informados.");
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarComissao(ContextoAvaliacao contexto, List<RelacionamentoPessoa> comissao) throws NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(contexto.getModalidadeSAE().getId(), "Tipo da Comissão", erros);
		ValidatorUtil.validateRequired(contexto.getIdEventoSAE(), "Evento Associado", erros);
		
		if (comissao.isEmpty()){
			erros.addErro("Não existem Consultores relacionadas aos dados informados.");
		}else{
			boolean existe = false;
			for(RelacionamentoPessoa rel : comissao){
				if(rel.isSelecionado()){
					existe=true;
					break;
				}
			}
			
			if(!existe)
				erros.addErro("É necessário selecionar pelo menos um consultor.");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarProposta(ContextoAvaliacao contexto, List<PropostaPrograma> propostasAssociadas) throws NegocioException, DAOException {
		ListaMensagens erros = new ListaMensagens();
		
		if (!propostasAssociadas.isEmpty()){
			validarRemocaoProposta(contexto, propostasAssociadas);
			
			validarInclusaoProposta(contexto, propostasAssociadas);
			
		} else {
			erros.addErro("É necessário associar ao menos uma proposta a clientela.");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarInclusaoProposta(ContextoAvaliacao contexto,List<PropostaPrograma> propostasAssociadas) throws DAOException, NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		Map<PropostaPrograma, PropostaSituacao> situacaoAtual = getDao(PropostaSituacaoDao.class)
				.findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(propostasAssociadas));
		Map<PropostaPrograma, EntidadeAvaliativaProposta> entidadesAssociadas = getDao(EntidadeAvaliativaPropostaDao.class)
				.findEntidadesByContextoProposta(contexto.getId(), SucupiraUtil.getIdsObjetos(propostasAssociadas));
		
		ModalidadeSAE modalidade = contexto.getModalidadeSAE();
		if (modalidade == null) {
			List<ModalidadeSAE> modalidades = getDao(ConsultasSAEDao.class).findTipoComissaoByEventoModalidadeSAE(contexto.getIdEventoSAE(), 
					SucupiraUtil.getIdsObjetos(AgendaClientelaHelper.getTipoComissaoClientelaAPCNByTipoEtapa(contexto.getEtapaAvaliacao().getTipoEtapa()),"id"));
			if (!modalidades.isEmpty())
				modalidade = modalidades.get(0);
			else
				throw new NegocioException("Não foi possível recuperar as informações referentes ao tipo de comissão da clientela.");
		}
		
		for (PropostaPrograma proposta : propostasAssociadas){
			
			if (!entidadesAssociadas.containsKey(proposta)){
				
				if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao()){
					
					if (modalidade.isEventoReavaliacao()){
						if (!situacaoAtual.get(proposta).getTipo().isAnalisadaCoordenadorAreaReavaliacaoCTC() 
								&& !situacaoAtual.get(proposta).getTipo().isPendenteAnaliseMeritoAposDiligencia()
								&& !situacaoAtual.get(proposta).getTipo().isPendenteAnaliseMerito())
							erros.addErro("A proposta "+proposta.getNumeroAno()+" não apresenta a situação " 
								+ situacaoAtual.get(proposta).getTipo().getNome() + " para ser inserida em uma clientela de reavaliação.");
					} else {
						if (!situacaoAtual.get(proposta).getTipo().isEmAnaliseMerito() 
								&& !situacaoAtual.get(proposta).getTipo().isEnquadramentoRealizado()
								&& !situacaoAtual.get(proposta).getTipo().isAnalisadaMudancaAreaAvaliacao()
								&& !situacaoAtual.get(proposta).getTipo().isPendenteAnaliseMerito()
								&& !situacaoAtual.get(proposta).getTipo().isAnaliseAreaEstornada())
							erros.addErro("A proposta "+proposta.getNumeroAno()+" não apresenta a situação " 
								+ situacaoAtual.get(proposta).getTipo().getNome() + " para ser inserida em uma clientela de avaliação.");
					}
					
				} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isTriagem()){
					
					if (!situacaoAtual.get(proposta).getTipo().isEmAnaliseMerito()
							&& !situacaoAtual.get(proposta).getTipo().isPendenteEnquadramentoArea()
							&& !situacaoAtual.get(proposta).getTipo().isPendenteChancelaEnquadramento())
						erros.addErro("A proposta "+proposta.getNumeroAno()+" não apresenta a situação " 
							+ situacaoAtual.get(proposta).getTipo().getNome() + " para ser inserida em uma clientela de triagem.");
				
				} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao()){
					
					if (!situacaoAtual.get(proposta).getTipo().isAnalisadaReconsideracaoProReitoria() 
							&& !situacaoAtual.get(proposta).getTipo().isPendenteAvaliacaoReconsideracao()
							&& !situacaoAtual.get(proposta).getTipo().isAnaliseReconsideracaoEstornada())
						erros.addErro("A proposta "+proposta.getNumeroAno()+" não apresenta a situação" 
								+ situacaoAtual.get(proposta).getTipo().getNome() +  " para ser inserida em uma clientela de reconsideracao.");
				
				} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise()) {
					
					if (!situacaoAtual.get(proposta).getTipo().isAnalisadaAreaAvaliacao() 
							&& !situacaoAtual.get(proposta).getTipo().isPendenteAnaliseCtc()
							&& !situacaoAtual.get(proposta).getTipo().isAnalisadaCoordenadorAreaReavaliacaoCTC()
							&& !situacaoAtual.get(proposta).getTipo().isAnaliseCTCEstornada())
						erros.addErro("A proposta "+proposta.getNumeroAno()+" não apresenta a situação "
								+ situacaoAtual.get(proposta).getTipo().getNome() +  " para ser inserida em uma clientela de homologação da avaliação.");
				
				} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() && contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao()) {
					
					if (!situacaoAtual.get(proposta).getTipo().isReconsideracaoAnalisadaArea() 
							&& !situacaoAtual.get(proposta).getTipo().isPendenteAnaliseReconsideracaoCTC()
							&& !situacaoAtual.get(proposta).getTipo().isAnaliseReconsideracaoCTCEstornada()
							&& !situacaoAtual.get(proposta).getTipo().isAnalisadaCoordAreaReavaliacaoReconsideracaoCTC())
						erros.addErro("A proposta "+proposta.getNumeroAno()+" não apresenta a situação "
								+ situacaoAtual.get(proposta).getTipo().getNome() +  " para ser inserida em uma clientela de homologação da reconsideração.");
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarRemocaoProposta(ContextoAvaliacao contexto, List<PropostaPrograma> propostasAssociadas) throws DAOException, NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		List<EntidadeAvaliativaProposta> entidades = entAvaliativaPropostaDao.findEntidadesByContexto(contexto.getId());
		if (!entidades.isEmpty()) {
			Map<PropostaPrograma, PropostaSituacao> situacaoAtual = getDao(PropostaSituacaoDao.class).findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(entidades,"propostaPrograma.id"));
			for (EntidadeAvaliativaProposta entidade : entidades){
				boolean existe = false;
				for (PropostaPrograma proposta : propostasAssociadas){
					if (proposta.equals(entidade.getPropostaPrograma())){
						existe = true;
						break;
					}
				}
				
				if (!existe){
					if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao() 
							&& !situacaoAtual.get(entidade.getPropostaPrograma()).getTipo().isPendenteAnaliseMerito()){
						
						erros.addErro("A proposta "+entidade.getPropostaPrograma().getNumeroAno()
								+" não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_DESC+"'.");
					
					} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isTriagem() 
							&& !situacaoAtual.get(entidade.getPropostaPrograma()).getTipo().isPendenteEnquadramentoArea()) {
						
						erros.addErro("A proposta "+entidade.getPropostaPrograma().getNumeroAno()
								+" não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA_DESC+"'.");
					
					} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao() 
							&& !situacaoAtual.get(entidade.getPropostaPrograma()).getTipo().isPendenteAvaliacaoReconsideracao()){
						
						erros.addErro("A proposta "+entidade.getPropostaPrograma().getNumeroAno()
								+" não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC+"'.");
					
					} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() 
							&& contexto.getEtapaAvaliacao().getSubtipoEtapa().isAnalise()
							&& !situacaoAtual.get(entidade.getPropostaPrograma()).getTipo().isPendenteAnaliseCtc()){
						
						erros.addErro("A proposta "+entidade.getPropostaPrograma().getNumeroAno()
								+" não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoProposta.PENDENTE_ANALISE_CTC_DESC+"'.");
					
					} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoCTC() 
							&& contexto.getEtapaAvaliacao().getSubtipoEtapa().isReconsideracao()
							&& !situacaoAtual.get(entidade.getPropostaPrograma()).getTipo().isPendenteAnaliseReconsideracaoCTC()){
						
						erros.addErro("A proposta "+entidade.getPropostaPrograma().getNumeroAno()
								+" não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoProposta.PENDENTE_ANALISE_RECONSIDERACAO_CTC_DESC+"'.");
					
					}
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	/**
	 * Responsável por inativar uma entidade avaliativa de uma proposta
	 * 
	 * @param entidade
	 * @throws DAOException 
	 */
	private void inativarEntidadeAvaliativaProposta(EntidadeAvaliativaProposta entidade) throws DAOException{
		if(ValidatorUtil.isNotEmpty(entidade))
			getGenericDao().updateField(EntidadeAvaliativaProposta.class, entidade.getId(), "ativo", false);
	}
	
	/**
	 * Responsável por ativar uma entidade avaliativa de uma proposta
	 * 
	 * @param entidade
	 * @throws DAOException 
	 */
	private void ativarEntidadeAvaliativaProposta(EntidadeAvaliativaProposta entidade) throws DAOException{
		if(ValidatorUtil.isNotEmpty(entidade))
			getGenericDao().updateField(EntidadeAvaliativaProposta.class, entidade.getId(), "ativo", true);
	}
	
	/**
	 * Responsável por inativar uma proposta associada a uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void inativarPropostaClientela(PropostaPrograma proposta, long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(proposta)){
			EntidadeAvaliativaProposta entidade = getDao(EntidadeAvaliativaPropostaDao.class).findByPropostaTipoEtapa(proposta.getId(), tipoEtapa);
			inativarEntidadeAvaliativaProposta(entidade);
		}
	}
	
	/**
	 * Responsável por ativar uma proposta associada a uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void ativarPropostaUltimaClientela(PropostaPrograma proposta, Long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(proposta)){
			EntidadeAvaliativaProposta entidade = getDao(EntidadeAvaliativaPropostaDao.class).findUltimaDesativadaByPropostaTipoEtapa(proposta.getId(), tipoEtapa);
			ativarEntidadeAvaliativaProposta(entidade);
		}
	}
	
	/**
	 * Responsável por remover uma proposta de uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void removerPropostaUltimaClientela(PropostaPrograma proposta, Long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(proposta)){
			EntidadeAvaliativaProposta entidade = getDao(EntidadeAvaliativaPropostaDao.class).findUltimaDesativadaByPropostaTipoEtapa(proposta.getId(), tipoEtapa);
			if (ValidatorUtil.isNotEmpty(entidade))
				remove(entidade);
		}
	}
	
	public void removerPropostaUltimaClientela(Map<PropostaPrograma, Long> mapTpEtapa) throws DAOException{
		for(PropostaPrograma p : mapTpEtapa.keySet()) {
			removerPropostaUltimaClientela(p, mapTpEtapa.get(p));
		}
	}
}