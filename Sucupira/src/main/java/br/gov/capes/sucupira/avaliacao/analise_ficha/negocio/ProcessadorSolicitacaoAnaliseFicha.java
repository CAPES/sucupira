package br.gov.capes.sucupira.avaliacao.analise_ficha.negocio;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.annotation.Resource;
import javax.ejb.AsyncResult;
import javax.ejb.Asynchronous;
import javax.ejb.SessionContext;
import javax.ejb.Stateless;
import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundSessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.TipoSituacaoFichaPreenchidaAdapter;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.dto.GrupoTextoProcessado;
import br.gov.capes.davi.dto.SolicitacaoAnaliseFichaDTO;
import br.gov.capes.davi.dto.SolicitacaoTipoAnaliseDTO;
import br.gov.capes.davi.modelo.ECategoriaAnalise;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.analise_ficha.helper.AnaliseFichaHelper;
import br.gov.capes.sucupira.avaliacao.dao.AnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.ResultadoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.SolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRelatorioFichaRecomendacao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

@Stateless
public class ProcessadorSolicitacaoAnaliseFicha extends ProcessadorSucupira{

    private static final Logger LOGGER = LoggerFactory.getLogger(ProcessadorSolicitacaoAnaliseFicha.class);
	
	protected static final List<Long> SITUACOES_PERMITIDAS_ANALISE_AUTOMATICA = Arrays.asList(TipoSituacaoFichaPreenchidaAdapter.DISPONIVEL_CONSISTENTE, TipoSituacaoFichaPreenchidaAdapter.CHANCELADA_AVALIACAO);
    public static final String OCORREU_UM_ERRO_AO_SOLICITAR_ANALISE_PARA_FICHA_SELECIONADA = "Ocorreu um erro ao solicitar análise para ficha selecionada.";

    @Resource
    private SessionContext sessionContext;
	
	@Inject
    private BoundSessionContext boundSessionContext;
	
	@Inject
	private FichaAvaliacaoPreenchidaDao preenchimentoDao;
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	@Inject
	private ProcessadorRelatorioFichaRecomendacao relatorioFichaProcessador;
	
	@Inject
	private DaviService service;
	
	private String accessToken;
	
	private void activateSessionContext(UsuarioSucupira usuario) {
		boundSessionContext.associate(sessionContext.getContextData());
		boundSessionContext.activate();
		if (usuario != null){
			UsuarioMBean usuarioMBean = new UsuarioMBean();
			usuarioMBean.setUsuario(usuario);
			getInfoUsuario().setUsuarioMBean(usuarioMBean);
		}
	}
	
	private void deactivateSessionContext() {
		boundSessionContext.invalidate();
		boundSessionContext.deactivate();
	}
	
	/**
	 * Método responsável por criar a solicitação de análise do conteúdo da ficha.
	 * 
	 * @param fichaAvaliacaoPreenchida
	 * @param token 
	 * @throws Exception 
	 */
	public void solicitarAnaliseFicha(FichaAvaliacaoPreenchida fichaAvaliacaoPreenchida) {

		if (ValidatorUtil.isEmpty(fichaAvaliacaoPreenchida)) {
			LOGGER.error("Preenchimento da Ficha de avaliação não informada");
			return;
		}
		
		FichaAvaliacaoPreenchida preenchimentoClone = getPreenchimento(fichaAvaliacaoPreenchida.getId());
		if (preenchimentoClone == null)
			return;
		
		Map<String, Object> fichaClone = null;
		try {
			fichaClone = AnaliseFichaHelper.limpaCampo(preenchimentoClone, "");
		} catch (Exception e) {
			LOGGER.error("Ocorreu um erro ao monstar os dados da ficha para análise.",e);
			return;
		}

		SolicitacaoAnaliseFichaDTO analiseFichaDTO = new SolicitacaoAnaliseFichaDTO();
		analiseFichaDTO.setDados(fichaClone);
		analiseFichaDTO.setTiposAnalise(new ArrayList<SolicitacaoTipoAnaliseDTO>());
		analiseFichaDTO.setIdFichaPreenchida(preenchimentoClone.getId());
		
		List<ModeloAnaliseFicha> modelos = getDao(ModeloAnaliseFichaDao.class).findAtivos();
		if (modelos != null && !modelos.isEmpty()) {
			for (ModeloAnaliseFicha modelo : modelos) {				
				SolicitacaoTipoAnaliseDTO solicitacaoDto = new SolicitacaoTipoAnaliseDTO();
				solicitacaoDto.setTipoAnaliseId(modelo.getTipoAnaliseId());
				if (modelo.getModeloTipoAnaliseId() != 0)
					solicitacaoDto.setModeloTipoAnaliseId(modelo.getModeloTipoAnaliseId());
				
				analiseFichaDTO.getTiposAnalise().add(solicitacaoDto);
			}
		}
		
		Map<String, Object> response;
		try {
			response = service.getSolicitaAnalise(analiseFichaDTO);
		} catch (Exception e) {
			LOGGER.error(OCORREU_UM_ERRO_AO_SOLICITAR_ANALISE_PARA_FICHA_SELECIONADA,e);
			return;
		}

		if (response.containsKey("id")) {
			analiseFichaDTO.setIdSolicitacaoFicha( Long.valueOf((int) response.get("id")) );
			
			try {
				getDao(AnaliseFichaDao.class).criarSolicitacao(analiseFichaDTO, getUsuarioLogado());
			} catch (DAOException e) {
				LOGGER.error("Ocorreu um erro ao salvar a solicitação de análise para ficha selecionada.",e);
				return;
			}
		}
	}
	
	/*
	 * Realiza o processo de solicitação de análise manual de fichas de avaliação.
	 * 
	 * Metodo exclusivo para o formato de análise utilizando modelos de IA (LLMs)
	 */
	public void solicitarAnaliseFichaComIa(AbstractFichaAvaliacao fichaAvaliacao, Map<String, Object> parametrizacao, boolean forcarAnalise) throws NegocioException {
		
		// Inicia o processo assincrono de construção dos dados da ficha que serão enviados para análise. É criado um json com os dados exibidos no relatório PDF da ficha
		Future<Map<String,Object>> futureObject = null;
		try {
			futureObject = relatorioFichaProcessador.gerarRelatorioFichaObjeto(fichaAvaliacao, false);
		} catch (Exception e) {
			LOGGER.error("Erro ao gerar relatório da ficha "+fichaAvaliacao.getPreenchimentoFicha().getId(), e.getCause());
			throw new NegocioException("Erro ao gerar relatório da ficha");
		}

		if (this.accessToken != null)
			service.setAccessToken(accessToken);
		
		SolicitacaoAnaliseFichaDTO analiseFichaDTO = new SolicitacaoAnaliseFichaDTO();
		analiseFichaDTO.setParametrizacao(parametrizacao);
		analiseFichaDTO.setTiposAnalise(new ArrayList<SolicitacaoTipoAnaliseDTO>());
		analiseFichaDTO.setIdFichaPreenchida(fichaAvaliacao.getPreenchimentoFicha().getId());
		
		// Constroi o objeto de solicitação com os tipos de análises marcados como 'ativos' pelo gestor DAV nas configurações das solicitações
		ObjectMapper mapper = new ObjectMapper();
		List<ECategoriaAnalise> categoriasIA = Arrays.asList(ECategoriaAnalise.LLM, ECategoriaAnalise.RAG);
		List<TipoAnalise> tiposAnalise = service.getTiposAnalise();
		List<ModeloAnaliseFicha> modelos = getDao(ModeloAnaliseFichaDao.class).findAtivos();
		if (modelos != null && !modelos.isEmpty()) {
			for (ModeloAnaliseFicha modelo : modelos) {	
				
				int index = tiposAnalise.indexOf(new TipoAnalise(modelo.getTipoAnaliseId()));
				if (index < 0)
					continue;
				
				TipoAnalise tipoAnalise = tiposAnalise.get(index);
				if (!categoriasIA.contains(tipoAnalise.getCategoriaAnalise())) {
					continue;
				}
				
				SolicitacaoTipoAnaliseDTO solicitacaoDto = new SolicitacaoTipoAnaliseDTO();
				solicitacaoDto.setTipoAnaliseId(modelo.getTipoAnaliseId());
				if (modelo.getModeloTipoAnaliseId() != 0)
					solicitacaoDto.setModeloTipoAnaliseId(modelo.getModeloTipoAnaliseId());
				
				analiseFichaDTO.getTiposAnalise().add(solicitacaoDto);
				
				if (parametrizacao == null && modelo.getParametrizacao() != null) {
					try {
						Map<String,Object> parametrizacaoModelo = mapper.readValue(modelo.getParametrizacao(), new TypeReference<Map<String,Object>>() {});
						analiseFichaDTO.setParametrizacao(parametrizacaoModelo);
					} catch (IOException e) {
						LOGGER.error("Erro ao solicitar Análise da Ficha.", e.getMessage());
					}
				}
			}
		}
		
		if (analiseFichaDTO.getTiposAnalise().isEmpty()) {
			futureObject.cancel(true);
			throw new NegocioException("Não foram encontrados tipos de análise ativos para executar. Verifique se existe algum tipo de análise ativo e solicite novamente.");
		}
		
		// Força recuperar os dados da ficha
		try {
			Map<String,Object> map = futureObject.get();
			analiseFichaDTO.setDados(map);
		} catch (Exception e) {
			LOGGER.error("Erro ao gerar relatório da ficha "+fichaAvaliacao.getPreenchimentoFicha().getId(), e.getCause());
			throw new NegocioException("Erro ao gerar relatório da ficha");
		}
		
		// Processo de verificação de similaridade dos dados da solicitação atual em comparação a ultima solicitação da ficha. 
		// Fichas com um percentual menor que o estipulado pelo paramento DAVI_SIMILARIDADE_CONTEUDO_ANALISE são reenviadas para análise.
		// Obs.: Solicitações manuais não executam esse passo.
		SolicitacaoAnaliseFicha solicitacaoAnterior = getDao(AnaliseFichaDao.class).findByPreenchimentoFichaId(fichaAvaliacao.getPreenchimentoFicha().getId());
		if (!forcarAnalise) {			
			if (solicitacaoAnterior != null && solicitacaoAnterior.getDadosAnalise() != null) {
				String dadosAnterior = solicitacaoAnterior.getDadosAnalise();
				String dadosNovos = null;
				Double similaridadeLimite = 100.0;
				try {
					similaridadeLimite = ParametroAvaliacaoHelper.getInstance().getParametroDouble(ParametrosGeraisAvaliacao.DAVI_SIMILARIDADE_CONTEUDO_ANALISE);
					dadosNovos = mapper.writeValueAsString(analiseFichaDTO.getDados());
				} catch (Exception e) {
					LOGGER.error("Erro ao analisar a similaridade.", e.getMessage());
				}
				Double similaridade = StringUtil.getSimilaridade(dadosAnterior, dadosNovos);
				if (similaridade >= similaridadeLimite) {
					LOGGER.info("A solicitação não será criada, pois, o conteudo da ficha está mais de 98% igual a ultima solicitação. Similaridade: {}%",similaridade);
					return;
				}
			}
		}
		
		// Tenta atualizar a ultima solicitação enviada para evitar criar um nova entrada na fila de processamento.
		// Esse passo retorna exceção se a análise já estiver em processamento ou já foi processada.
		Map<String, Object> response = null;
		if (solicitacaoAnterior != null) {
			try {
				if (service.isPossivelAtualizaSolicitacaoAnalise(solicitacaoAnterior.getNumeroSolicitacaoDavi())) {					
					response = service.atualizaSolicitacaoAnalise(solicitacaoAnterior.getNumeroSolicitacaoDavi(), analiseFichaDTO);
					LOGGER.info("Solicitação de análise alterada. id: {}",solicitacaoAnterior.getNumeroSolicitacaoDavi());
				}
			} catch (Exception e) {
				LOGGER.error("Ocorreu um erro ao atualizar solicitação de análise para ficha selecionada.",e);
			}
		}

		// Caso não foi possivel atualizar a ultima solicitação é criada uma nova para ficha.
		if (response == null) {
			try {
				response = service.getSolicitaAnalise(analiseFichaDTO);
				LOGGER.info("Nova solicitação de análise cadastrada.");
			} catch (Exception e) {
				LOGGER.error(OCORREU_UM_ERRO_AO_SOLICITAR_ANALISE_PARA_FICHA_SELECIONADA,e);
				throw new NegocioException(OCORREU_UM_ERRO_AO_SOLICITAR_ANALISE_PARA_FICHA_SELECIONADA);
			}
		}
		
		// Recupera o id na resposta da solicitação e cria/atualiza o registro na base do sucupira para monitoramento. 
		if (response.containsKey("id")) {
			analiseFichaDTO.setIdSolicitacaoFicha( Long.valueOf(response.get("id").toString()) );
			
			try {
				getDao(AnaliseFichaDao.class).criarSolicitacao(analiseFichaDTO, getUsuarioLogado());
			} catch (DAOException e) {
				LOGGER.error("Ocorreu um erro ao salvar a solicitação de análise para ficha selecionada.",e);
				throw new NegocioException("Ocorreu um erro ao salvar a solicitação de análise para ficha selecionada");
			}
		}
	}
	
	@Asynchronous
	public Future<Boolean> solicitarAnaliseFichaComIaDav(AbstractFichaAvaliacao fichaAvaliacao, Map<String, Object> parametrizacao, UsuarioSucupira usuario, String accessToken) {
		try {
			this.accessToken = accessToken;
			activateSessionContext(usuario);
			solicitarAnaliseFichaComIa(fichaAvaliacao, parametrizacao, true);
			return new AsyncResult<Boolean>(true);
		} catch (NegocioException e) {
			return new AsyncResult<Boolean>(false);
		} finally {
			deactivateSessionContext();
		}
	}
	
	@Asynchronous
	public Future<Boolean> solicitarAnaliseFichaComIaAutomatica(AbstractFichaAvaliacao fichaAvaliacao, Map<String, Object> parametrizacao, UsuarioSucupira usuario, String accessToken) {
		try {
			this.accessToken = accessToken;
			activateSessionContext(usuario);
			solicitarAnaliseFichaComIa(fichaAvaliacao, parametrizacao, false);
			return new AsyncResult<Boolean>(true);
		} catch (NegocioException e) {
			return new AsyncResult<Boolean>(false);
		} finally {
			deactivateSessionContext();
		}
	}
	
	@Asynchronous
	public Future<Map<String, Object>> novaPergunta(long solicitacaoId, long modeloTipoId, String pergunta, Map<String,Object> parametrizacao, UsuarioSucupira usuario, String accessToken) {
		try {
			activateSessionContext(usuario);
			
			this.accessToken = accessToken;
			service = BeanUtil.getBean(DaviService.class);

			if (this.accessToken != null && service != null)
				service.setAccessToken(accessToken);

            Map<String, Object> response = null;
            if (service != null) {
                response = service.solicitarNovaPergunta(solicitacaoId, modeloTipoId, pergunta, parametrizacao);
            }
            return new AsyncResult<Map<String, Object>>(response);
		} catch (Exception e) {
			LOGGER.error("Erro ao solicitar nova pergunta: {}",e.getMessage());
			return new AsyncResult<Map<String, Object>>(null);
		} finally {
			deactivateSessionContext();
		}
	}
	
	public void marcarComoLido(Long solicitacaoId) throws NegocioException {
		SolicitacaoAnaliseFicha solicitacao = getGenericDao().findByPrimaryKey(SolicitacaoAnaliseFicha.class, solicitacaoId);
		if (ValidatorUtil.isEmpty(solicitacao)) {
			throw new NegocioException("Solicitação não foi encontrada.");
		}
		
		try {
			getGenericDao().updateField(SolicitacaoAnaliseFicha.class, solicitacaoId, "lida", true);
		} catch (DAOException e) {
			throw new NegocioException("Ocorreu um erro ao marcar a solicitação como 'Lida'.");
		}
	}
	
	private FichaAvaliacaoPreenchida getPreenchimento(long preenchimentoId) {
		FichaAvaliacaoPreenchida preenchimento = preenchimentoDao.findPreenchimentoById(preenchimentoId);
		if (ValidatorUtil.isEmpty(preenchimento)) {
			LOGGER.error("Preenchimento da Ficha de avaliação não existe");
			return null;
		}
		
		FichaAvaliacaoPreenchida preenchimentoQualidade = preenchimentoDao.findQualidadeDadosByPreenchimentoFichaId(preenchimentoId);
		preenchimento.setQualidadeDados(preenchimentoQualidade.getQualidadeDados());
		preenchimento.setPreenchimentoQuesitos(preenchimentoDao.findQuesitosByPreenchimentoFichaId(preenchimentoId, false));
		preenchimento.setPreenchimentoQuesitosExcelencia(preenchimentoDao.findQuesitosByPreenchimentoFichaId(preenchimentoId, true));
		preenchimento.setConteudoMetadados(preenchimentoDao.findComplementosByPreenchimentoFichaId(preenchimentoId));
		
		try {
			helper.deserializarParecerAvaliacao(preenchimento);
			helper.deserializarParecerReconsideracao(preenchimento);
		} catch (IOException e) {
			LOGGER.error("Ocorreu um erro ao deserializar o parecer da ficha.",e);
			return null;
		}
		
		setTransientesNull(preenchimento);
		
		return preenchimento;
	}
	
	public void validaEAtualizaResultadoAnaliseFicha(ResultadoAnaliseFicha resultadoAnaliseFicha) throws Exception {
		
		if (!ValidatorUtil.isEmpty(resultadoAnaliseFicha.getSolicitaoAnaliseFicha())) {
			
			try {				
				SolicitacaoAnaliseFicha solicitacao = getGenericDao().findByPrimaryKey(SolicitacaoAnaliseFicha.class, resultadoAnaliseFicha.getSolicitaoAnaliseFicha().getId());
				
				FichaAvaliacaoPreenchida preenchimento = getPreenchimento(solicitacao.getIdFichaAvaliacaoPreenchida());
				AbstractFichaAvaliacao ficha = preenchimentoDao.findFichaByFichaAvaliacaoPreenchidaId(solicitacao.getIdFichaAvaliacaoPreenchida());
				ficha.setPreenchimentoFicha(preenchimento);
				
				ObjectMapper mapper = new ObjectMapper();
				GrupoTextoProcessado grupo = mapper.readValue(resultadoAnaliseFicha.getResultadoAnalise(), GrupoTextoProcessado.class);
				
				GrupoTextoProcessado newGrupo = AnaliseFichaHelper.getInconscistenciaFicha(ficha, grupo.getProcessado());
				if (newGrupo != null && resultadoAnaliseFicha.getQuantidadeOcorrencia() != newGrupo.getCount()) {
					resultadoAnaliseFicha.setQuantidadeOcorrencia(newGrupo.getCount());
					resultadoAnaliseFicha.setResultadoAnalise(mapper.writeValueAsString(newGrupo));
				}
			} catch (Exception e) {
				LOGGER.error("Ocorreu um erro ao validar resultados da análise da ficha.",e);
			}
		}
		
		atualizarProcessamento(resultadoAnaliseFicha);	
	}
	
	public void atualizarProcessamento(ResultadoAnaliseFicha resultadoAnaliseFicha) throws Exception {
		getDao(AnaliseFichaDao.class).atualizarProcessamento(resultadoAnaliseFicha);	
	}

	public void atualizarProcessamentos(List<ResultadoAnaliseFicha> resultadosAnaliseFicha) throws Exception {
		for (ResultadoAnaliseFicha resultadoAnaliseFicha : resultadosAnaliseFicha) {			
			atualizarProcessamento(resultadoAnaliseFicha);	
		}
	}
	
	/**
	 * Responsável por setar pra null as váriaveis transientes para que seja possível 
	 * cadastrar/alterar
	 * 
	 * @param abstractFicha
	 */
	private void setTransientesNull(FichaAvaliacaoPreenchida preenchimento){
		
		setTransientesPreenchimentoNull(preenchimento);
		
		setTransienteNullNotaFinal(preenchimento);
		
		setTransienteNullQuesito(preenchimento);
		
		setTransienteNullQuesitoExcelencia(preenchimento);
		
		setTransienteNullQualidadeDados(preenchimento);
	}

	private void setTransientesPreenchimentoNull(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isEmpty(preenchimento.getConceitoFinalComissao()))
			preenchimento.setConceitoFinalComissao(null);
		
		if(ValidatorUtil.isEmpty(preenchimento.getConceitoFinalDoutorado()))
			preenchimento.setConceitoFinalDoutorado(null);

		if(ValidatorUtil.isEmpty(preenchimento.getSituacao()))
			preenchimento.setSituacao(null);
		
		if (ValidatorUtil.isEmpty(preenchimento.getConceitoQualidade()))
			preenchimento.setConceitoQualidade(null);
		
		if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao()))
			preenchimento.setReconsideracao(null);

	}
	
	private void setTransienteNullQualidadeDados(FichaAvaliacaoPreenchida preenchimento) {
		if(isNotEmpty(preenchimento.getPreenchimentoQualidade())){
			for(FichaPreenchidaQualidade fpq : preenchimento.getPreenchimentoQualidade()){
				
				if(isEmpty(fpq.getConceitoComissao())){
					fpq.setConceitoComissao(null);
				}
				
				if(isEmpty(fpq.getConceitoReconsideracao())){
					fpq.setConceitoReconsideracao(null);
				}
			}
		}
	}

	private void setTransienteNullQuesitoExcelencia(FichaAvaliacaoPreenchida preenchimento) {
		if(ValidatorUtil.isNotEmpty(preenchimento.getPreenchimentoQuesitosExcelencia())){
			for(FichaPreenchidaQuesito quesitos : preenchimento.getPreenchimentoQuesitosExcelencia()){
				if(ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
					quesitos.setConceitoComissao(null);
				
				if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()))
					quesitos.setConceitoReconsideracao(null);

				for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()){
					
					if(ValidatorUtil.isEmpty(i.getAvaliacao()))
						i.setAvaliacao(null);
					
					if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()))
						i.setAvaliacaoReconsideracao(null);
				}
			}
		}
	}

	private void setTransienteNullQuesito(FichaAvaliacaoPreenchida preenchimento) {
		for(FichaPreenchidaQuesito quesitos : preenchimento.getPreenchimentoQuesitos()){
			if(ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
				quesitos.setConceitoComissao(null);
			
			if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()))
				quesitos.setConceitoReconsideracao(null);
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()){
				
				if(ValidatorUtil.isEmpty(i.getAvaliacao()))
					i.setAvaliacao(null);
				
				if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()))
					i.setAvaliacaoReconsideracao(null);
			}
		}
	}

	private void setTransienteNullNotaFinal(FichaAvaliacaoPreenchida preenchimento) {
		if (preenchimento.getReconsideracao() != null) {
			if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao().getConceitoFinalMestrado()))
				preenchimento.getReconsideracao().setConceitoFinalMestrado(null);
		
			if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao().getConceitoFinalDoutorado()))
				preenchimento.getReconsideracao().setConceitoFinalDoutorado(null);
			
			if(ValidatorUtil.isEmpty(preenchimento.getReconsideracao().getConceitoQualidade()))
				preenchimento.getReconsideracao().setConceitoQualidade(null);
		}
	}

	public boolean isPermiteAnaliseAutomatica(long tipoSituacao) throws DAOException {
		boolean permiteAnaliseAutomaticaFicha = ParametroAvaliacaoHelper.getInstance().getParametroBoolean(ParametrosGeraisAvaliacao.DAVI_HABILITA_ANALISE_FICHA);
		return permiteAnaliseAutomaticaFicha && SITUACOES_PERMITIDAS_ANALISE_AUTOMATICA.contains(tipoSituacao);
	}

}