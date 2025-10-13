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
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoRelacionamento;
import br.gov.capes.sucupira.avaliacao.dominio.EntidadeAvaliativaMinterDinter;
import br.gov.capes.sucupira.avaliacao.helper.AgendaClientelaHelper;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Responsável por realizar as validações das regras de negócio que envolve clientelas 
 * de propostas de programas minter/dinter
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorClientelaMinterDinter extends ProcessadorSucupira{
	
	/** Responsável por realizar as validações de regra de negócio de proposta Minter/Dinter */
	@EJB
	private ProcessadorPropostaMinterDinter processadorProposta;
	
	/** Responável pelas consultas referentes a entidade avaliativa */
	@Inject
	private EntidadeAvaliativaMinterDinterDao entidadeAvaDao;
	
	/** Responsável pelas consultas referente ao contexto de avaliação */
	@Inject
	private ContextoAvaliacaoDao contextoDao;
	
	/**
	 * Responsável por cadastrar uma clientela de avaliação de {@link PropostaMinterDinter}
	 * 
	 * @param contexto
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public void cadastrar(ContextoAvaliacao contexto, List<PropostaMinterDinter> propostasAssociadas, List<RelacionamentoPessoa> comissao) throws NegocioException, DAOException {
		validarContexto(contexto);
		validarProposta(contexto,propostasAssociadas);
		validarComissao(contexto,comissao);
		
		saveOrUpdate(contexto);
		cadastrarConsultores(contexto, comissao);
		cadastrarPropostasAssociadas(contexto, propostasAssociadas);
		
	}
	
	public void remover(ContextoAvaliacao contexto) throws DAOException, NegocioException{
		validarRemocaoProposta(contexto,new ArrayList<PropostaMinterDinter>());
		
		List<EntidadeAvaliativaMinterDinter> entidades = entidadeAvaDao.findEntidadesByContexto(contexto.getId());
		for (EntidadeAvaliativaMinterDinter entidade : entidades){
			retornarPropostaRemovida(entidade.getProposta());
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
	
	private void cadastrarPropostasAssociadas(ContextoAvaliacao contexto, List<PropostaMinterDinter> propostasAssociadas) throws DAOException, NegocioException {
		List<EntidadeAvaliativaMinterDinter> entidades = entidadeAvaDao.findEntidadesByContexto(contexto.getId());
		
		for (PropostaMinterDinter proposta : propostasAssociadas){
			boolean existe = false;
			for (EntidadeAvaliativaMinterDinter entidade : entidades){
				if (proposta.equals(entidade.getProposta())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				EntidadeAvaliativaMinterDinter entidade = new EntidadeAvaliativaMinterDinter();
				entidade.setContextoAvaliacao(contexto);
				entidade.setProposta(proposta);
				entidade.setAtivo(true);
				save(entidade);
				atualizarSituacaoProposta(contexto,proposta);
			}
			
			if(contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoReconsideracaoCTC() && proposta.getSituacao().getTipo().isReconsideracaoAnalisadaArea())
				atualizarSituacaoProposta(contexto,proposta);
		}
		
		for (EntidadeAvaliativaMinterDinter entidade : entidades){
			boolean existe = false;
			for (PropostaMinterDinter proposta : propostasAssociadas){
				if (proposta.equals(entidade.getProposta())){
					existe = true;
					break;
				}
			}
			
			if (!existe){
				retornarPropostaRemovida(entidade.getProposta());
				remove(entidade);
			}
		}
	}

	private void retornarPropostaRemovida(PropostaMinterDinter propostaMinterDinter) throws DAOException {
		PropostaSituacaoMinterDinter situacaoAnterior = getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAnteriorByProposta(propostaMinterDinter.getId());
		PropostaSituacaoMinterDinter situacaoAtual = getDao(PropostaSituacaoMinterDinterDao.class).findSituacaoAtualProjetoMinterDinter(propostaMinterDinter.getId());
		
		getGenericDao().updateFields(PropostaMinterDinter.class, propostaMinterDinter.getId(), 
				new String[]{"id_situacao_prop_minter_dinter","ds_usuario_ultima_alteracao","dh_ultima_alteracao"}, 
				new Object[]{situacaoAnterior.getId(),getUsuarioLogado().getLogin(),new Date()});
		
		remove(situacaoAtual);
	}

	private void atualizarSituacaoProposta(ContextoAvaliacao contexto,PropostaMinterDinter proposta) throws DAOException, NegocioException {
		long tipoSituacao = 0;
		
		if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao())
			tipoSituacao = TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO;
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao())
			tipoSituacao = TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO;
		//Redmine 62368 nova situação para nova proposta de homologação da reconsideração
		else if (contexto.getEtapaAvaliacao().getTipoEtapa().isHomologacaoReconsideracaoCTC())
			tipoSituacao = TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC;
		
		
		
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
		
		//29/10/24 - Criar regra para validar o período, baseado em uma consulta, para recuperar as clientelas de acordo com os parâmetros, e verificar a partir do id, sendo diferente,
		//será feito a verificação da data de inicio e fim, para validar quando tem duas agendas conflitantes.
		boolean periodoConcomitante = false;
		List<ContextoAvaliacao> listaFichasAvaliadasCadastradas = contextoDao.findGeral(null, contexto.getPeriodoAvaliacao().getId(), contexto.getEtapaAvaliacao().getId(), null, contexto.getAreaAvaliacao().getId(), contexto.getModalidade() != null ?contexto.getModalidade().getId() :null , null, null, null, null, null);
		if(!listaFichasAvaliadasCadastradas.isEmpty()) {
			
			for (ContextoAvaliacao contextoAvaliacaoCadastrado : listaFichasAvaliadasCadastradas) {
				periodoConcomitante = CalendarUtil.isConcomitante(contexto.getDataInicial(), contexto.getDataFinal(), contextoAvaliacaoCadastrado.getDataInicial(), contextoAvaliacaoCadastrado.getDataFinal());
				
			}
		}
		
		if (periodoConcomitante && contextoDao.existeClientela(contexto.getId(), contexto.getEtapaAvaliacao().getId(), 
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

	private void validarProposta(ContextoAvaliacao contexto, List<PropostaMinterDinter> propostasAssociadas) throws NegocioException, DAOException {
		ListaMensagens erros = new ListaMensagens();
		
		if (!propostasAssociadas.isEmpty()){
			validarRemocaoProposta(contexto, propostasAssociadas);
			
			validarInclusaoProposta(contexto, propostasAssociadas);
			
		} else {
			erros.addErro("É necessário associar ao menos um projeto a clientela.");
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarInclusaoProposta(ContextoAvaliacao contexto,List<PropostaMinterDinter> propostasAssociadas) throws DAOException, NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		Map<PropostaMinterDinter, PropostaSituacaoMinterDinter> situacaoAtual = getDao(PropostaSituacaoMinterDinterDao.class)
				.findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(propostasAssociadas));
		Map<PropostaMinterDinter, EntidadeAvaliativaMinterDinter> entidadesAssociadas = getDao(EntidadeAvaliativaMinterDinterDao.class)
				.findByContextoProjeto(contexto.getId(), SucupiraUtil.getIdsObjetos(propostasAssociadas));
		
		ModalidadeSAE modalidade = contexto.getModalidadeSAE();
		if (modalidade == null) {
			List<ModalidadeSAE> modalidades = getDao(ConsultasSAEDao.class).findTipoComissaoByEventoModalidadeSAE(contexto.getIdEventoSAE(), 
					SucupiraUtil.getIdsObjetos(AgendaClientelaHelper.getTipoComissaoClientelaAPCNByTipoEtapa(contexto.getEtapaAvaliacao().getTipoEtapa()),"id"));
			if (!modalidades.isEmpty())
				modalidade = modalidades.get(0);
			else
				throw new NegocioException("Não foi possível recuperar as informações referentes ao tipo de comissão da clientela.");
		}
		
		for (PropostaMinterDinter proposta : propostasAssociadas){
			
			if (!entidadesAssociadas.containsKey(proposta)){
			
				if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao()){
					
					if (!situacaoAtual.get(proposta).getTipo().isValidadoTecnicamente() 
								&& !situacaoAtual.get(proposta).getTipo().isValidadoTecnicamentePendencias()
								&& !situacaoAtual.get(proposta).getTipo().isPendenteAnaliseMerito()
								&& !situacaoAtual.get(proposta).getTipo().isAnaliseAreaEstornada())
							erros.addErro("O projeto "+proposta.getNumeroAno()+" não apresenta a situação adequada para ser inserida em uma clientela de avaliação.");
					
				} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao()){
					
					if (!situacaoAtual.get(proposta).getTipo().isAnalisadaReconsideracaoProReitoria() 
							&& !situacaoAtual.get(proposta).getTipo().isPendenteAvaliacaoReconsideracao()
							&& !situacaoAtual.get(proposta).getTipo().isAnaliseReconsideracaoEstornada())
						erros.addErro("O projeto "+proposta.getNumeroAno()+" não apresenta a situação adequada para ser inserida em uma clientela de reconsideracao.");
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}

	private void validarRemocaoProposta(ContextoAvaliacao contexto, List<PropostaMinterDinter> propostasAssociadas) throws DAOException, NegocioException {
		ListaMensagens erros = new ListaMensagens();
		
		List<EntidadeAvaliativaMinterDinter> entidades = entidadeAvaDao.findEntidadesByContexto(contexto.getId());
		if (!entidades.isEmpty()) {
			Map<PropostaMinterDinter, PropostaSituacaoMinterDinter> situacaoAtual = getDao(PropostaSituacaoMinterDinterDao.class)
					.findSituacaoAtualByPropostas(SucupiraUtil.getIdsObjetos(entidades,"proposta.id"));
			for (EntidadeAvaliativaMinterDinter entidade : entidades){
				boolean existe = false;
				for (PropostaMinterDinter proposta : propostasAssociadas){
					if (proposta.equals(entidade.getProposta())){
						existe = true;
						break;
					}
				}
				
				if (!existe){
					if (contexto.getEtapaAvaliacao().getTipoEtapa().isAvaliacao() 
							&& !situacaoAtual.get(entidade.getProposta()).getTipo().isPendenteAnaliseMerito()){
						
						erros.addErro("O projeto "+entidade.getProposta().getNumeroAno()
								+" não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO_DESC+"'.");
					
					} else if (contexto.getEtapaAvaliacao().getTipoEtapa().isReconsideracao() 
							&& !situacaoAtual.get(entidade.getProposta()).getTipo().isPendenteAvaliacaoReconsideracao()){
						
						erros.addErro("O projeto "+entidade.getProposta().getNumeroAno()
								+" não pode ser removida, pois apresenta uma situação diferente de '"+TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC+"'.");
					
					} 
				}
			}
		}
		
		if (!erros.isEmpty())
			throw new NegocioException(erros);
	}
	
	/**
	 * Responsável por ativar uma proposta associada a uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void ativarPropostaUltimaClientela(PropostaMinterDinter proposta, Long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(proposta)){
			EntidadeAvaliativaMinterDinter entidade = getDao(EntidadeAvaliativaMinterDinterDao.class).findUltimaByPropostaTipoEtapa(proposta.getId(), tipoEtapa);
			ativarEntidadeAvaliativaProposta(entidade);
		}
	}
	
	/**
	 * Responsável por ativar uma entidade avaliativa de uma proposta
	 * 
	 * @param entidade
	 * @throws DAOException 
	 */
	private void ativarEntidadeAvaliativaProposta(EntidadeAvaliativaMinterDinter entidade) throws DAOException{
		if(ValidatorUtil.isNotEmpty(entidade))
			getGenericDao().updateField(EntidadeAvaliativaMinterDinter.class, entidade.getId(), "ativo", true);
	}
	
	/**
	 * Responsável por remover uma {@link PropostaMinterDinter} de uma clientela
	 * 
	 * @param entidade
	 * @throws DAOException 
	 */
	private void inativarEntidadeAvaliativaMinterDinter(EntidadeAvaliativaMinterDinter entidade) throws DAOException{
		if(ValidatorUtil.isNotEmpty(entidade))
			getGenericDao().updateField(EntidadeAvaliativaMinterDinter.class, entidade.getId(), "ativo", false);
	}
	
	/**
	 * Responsável por remover uma {@link PropostaMinterDinter} de uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void inativarPropostaClientela(PropostaMinterDinter proposta, long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(proposta)){
			EntidadeAvaliativaMinterDinter entidade = getDao(EntidadeAvaliativaMinterDinterDao.class).findByPropostaTipoEtapa(proposta.getId(), tipoEtapa);
			inativarEntidadeAvaliativaMinterDinter(entidade);
		}
	}
	
	/**
	 * Responsável por remover uma proposta de uma clientela
	 * 
	 * @param proposta
	 * @param tipoEtapa
	 * @throws DAOException
	 */
	public void removerPropostaUltimaClientela(PropostaMinterDinter projeto, Long tipoEtapa) throws DAOException{
		if(ValidatorUtil.isNotEmpty(projeto)){
			EntidadeAvaliativaMinterDinter entidade = getDao(EntidadeAvaliativaMinterDinterDao.class).findUltimaByPropostaTipoEtapa(projeto.getId(), tipoEtapa);
			if (ValidatorUtil.isNotEmpty(entidade))
				remove(entidade);
		}
	}
	
	public void removerPropostaUltimaClientela(List<PropostaMinterDinter> propostas, Long tipoEtapa) throws DAOException{
		for(PropostaMinterDinter p : propostas) {
			removerPropostaUltimaClientela(p, tipoEtapa);
		}
	}
}