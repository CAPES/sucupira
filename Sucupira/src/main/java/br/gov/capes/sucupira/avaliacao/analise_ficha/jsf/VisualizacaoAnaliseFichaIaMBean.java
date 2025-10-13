package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.dto.GrupoTextoProcessado;
import br.gov.capes.davi.modelo.ECategoriaAnalise;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.ResultadoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.SolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.helper.FichaAvaliacaoHelper;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

@SucupiraScoped
public class VisualizacaoAnaliseFichaIaMBean extends AbstractSucupiraMBean {

	public static final String METADADOS = "metadados";

	private static final Logger log = LoggerFactory.getLogger(VisualizacaoAnaliseFichaIaMBean.class);
	
	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processador;
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	@Inject
	private ModeloAnaliseFichaDao daoModeloAnalise;
	
	@Inject
	private AutorizacaoHelper authHelper;
	
	@Inject
	private DaviService service;
	
	private AbstractFichaAvaliacao ficha;
	
	private SolicitacaoAnaliseFicha solicitacao;
	
	private String abaAtiva;
	
	private Map<ModeloAnaliseFicha, List<Map<String, Object>>> analises;
	
	private Map<Long, String> perguntas;
	
	private Map<String, Object> parametrizacao;
	
	private Map<Long, Boolean> statusProcessamentos;
	
	private Map<Long, Future<Map<String, Object>>> processamentos;
	
	private List<ResultadoAnaliseFicha> resultadoAnaliseFichas;
	
	private final ObjectMapper mapper = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	
	private boolean alterarConfiguracao;
	
	@PostConstruct
	private void onInit() throws Exception {
		Long ficha = getParameterLong("idFicha");
		Long tipoAvaliacao = getParameterLong("idTipoAvaliacao");
		
		abaAtiva = "original";
		
		analises = new HashMap<>();
		perguntas = new HashMap<>();
		processamentos = new HashMap<>();
		statusProcessamentos = new HashMap<>();
		
		parametrizacao = new HashMap<>();
		
		carregaFicha(ficha, tipoAvaliacao);
		
		this.solicitacao = getGenericDao().findByExactField(SolicitacaoAnaliseFicha.class, 
				"idFichaAvaliacaoPreenchida", this.ficha.getPreenchimentoFicha().getId());
		
		if (solicitacao != null && solicitacao.isLida())
			addMensagemAviso("Solicitação marcada como 'lida'");
			
		montaVisualizacao();
	}
	
	private void carregaFicha(long fichaId, long tipoAvaliacaoId) throws Exception {
		TipoAvaliacao tipoAval = new TipoAvaliacao(tipoAvaliacaoId);
		ficha = null;
		
		if (tipoAval.isCursosNovos()){
			getGenericDao().checkExitencia(FichaAvaliacaoProposta.class,fichaId);
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, fichaId);
			
			long idProposta = ((FichaAvaliacaoProposta) ficha).getProposta().getId();
			((FichaAvaliacaoProposta) ficha).getProposta().setPropostasCurso(getDao(PropostaProgramaDao.class).findPropostasCurso(idProposta));
			((FichaAvaliacaoProposta) ficha).getProposta().setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(idProposta));
			for(PropostaCurso curso : ((FichaAvaliacaoProposta) ficha).getProposta().getPropostasCurso()){
				if(curso.getGrauAcademico().isMestradoAcademicoOrProfissional())
					ficha.setPossuiMestrado(true);
				
				if(curso.getGrauAcademico().isDoutoradoAcademicoOrProfissional())
					ficha.setPossuiDoutorado(true);
			}
		} else if (tipoAval.isMinterDinter()) {
			getGenericDao().checkExitencia(FichaAvaliacaoMinterDinter.class,fichaId);
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, fichaId);
			
			if(((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isMestrado())
				ficha.setPossuiMestrado(true);
			if(((FichaAvaliacaoMinterDinter) ficha).getProposta().getTipo().isDoutorado())
				ficha.setPossuiDoutorado(true);
		} else if (tipoAval.isPrograma()) {
			getGenericDao().checkExitencia(FichaAvaliacaoPrograma.class,fichaId);
			ficha = getGenericDao().findByPrimaryKey(FichaAvaliacaoPrograma.class, fichaId);
			
			long idPrograma = ((FichaAvaliacaoPrograma) ficha).getPrograma().getId();
			((FichaAvaliacaoPrograma) ficha).getPrograma().setIesPrincipal(getDao(ProgramaInstituicaoEnsinoDao.class).findIesPrincipalByProgramas(Arrays.asList(idPrograma)).get(idPrograma));
			((FichaAvaliacaoPrograma) ficha).getPrograma().setCursos(getDao(CursoDao.class).findAtivosByPrograma(idPrograma, true));
			for (Curso c : ((FichaAvaliacaoPrograma) ficha).getPrograma().getCursos()){
				if (c.getGrauAcademico().isDoutorado())
					ficha.setPossuiDoutorado(true);
				if (c.getGrauAcademico().isMestradoAcademicoOrProfissional())
					ficha.setPossuiMestrado(true);
			}
		}
		if(ficha != null) {
			helper.carregarDadosComplementares(ficha.getPreenchimentoFicha(),false);
			ficha.setEmReconsideracao(ValidatorUtil.isNotEmpty(ficha.getPreenchimentoFicha().getReconsideracao()));
		}
	} 

	private void montaVisualizacao() throws Exception {
		
		if (ValidatorUtil.isNotEmpty(solicitacao)) {
			
			List<TipoAnalise> tiposAnalise = service.getTiposAnalise();
			
			List<ModeloAnaliseFicha> modelos = daoModeloAnalise.findAtivosProjetado();
			resultadoAnaliseFichas = getGenericDao().findByField(ResultadoAnaliseFicha.class, "solicitaoAnaliseFicha.id", solicitacao.getId());
			
			List<ECategoriaAnalise> categoriasIA = Arrays.asList(ECategoriaAnalise.LLM, ECategoriaAnalise.RAG);
			
			for (ModeloAnaliseFicha modelo : modelos) {

				int index = tiposAnalise.indexOf(new TipoAnalise(modelo.getTipoAnaliseId()));
				if (index < 0)
					continue;
				
				TipoAnalise tipoAnalise = tiposAnalise.get(index);
				if (!categoriasIA.contains(tipoAnalise.getCategoriaAnalise()))
					continue;
				
				analises.put(modelo, new ArrayList<Map<String, Object>>());
				perguntas.put(modelo.getModeloTipoAnaliseId(), "");
				for (ResultadoAnaliseFicha resultado : resultadoAnaliseFichas) {
					if (resultado.getTipoAnalise() != modelo.getTipoAnaliseId()
							|| (resultado.getTipoModeloAnalise() != null 
								&& resultado.getTipoModeloAnalise() != modelo.getModeloTipoAnaliseId())) {
						continue;
					}
					
					GrupoTextoProcessado grupo = mapper.readValue(resultado.getResultadoAnalise(), GrupoTextoProcessado.class);
					for (Entry<String, Object> questoes : grupo.getProcessado().entrySet()) {
						String pergunta = questoes.getKey();
						
						if (!(questoes.getValue() instanceof List)) {
							continue;
						}
						
						List<LinkedHashMap<String, Object>> respostas = (List) questoes.getValue();
						if (respostas != null && !respostas.isEmpty()) {									
							LinkedHashMap<String, Object> resposta = new LinkedHashMap<>(respostas.get(0));
							resposta.put("pergunta", StringUtil.converteJavaToHtml(pergunta));
							resposta.put("mensagem", StringUtil.converteJavaToHtml((String) resposta.get("mensagem")));
							
							if (resposta.containsKey(METADADOS) && resposta.get(METADADOS) != null) {
								LinkedHashMap<String, Object> metadados = new LinkedHashMap<>((LinkedHashMap<String, Object>) resposta.get(METADADOS));
								resposta.put("classificacao", metadados.get("classificacao"));
								resposta.put("prioridade", metadados.get("prioridade"));
								resposta.put("ocorrencias", metadados.get("ocorrencias"));
							}
							analises.get(modelo).add(resposta);
						}
					}
				}
			}
		}
	}
	
	public void marcarComoLido() throws NegocioException {
		final Long solicitacaoId = solicitacao.getId();
		processador.marcarComoLido(solicitacaoId);
		solicitacao.setLida(true);
		addMensagemInformacao("Solicitação de análise marcada como 'lida'");
	}
	
	public boolean isSolicitacaoLida() {
		return solicitacao.isLida();
	}
	
	public void novaPergunta(AjaxBehaviorEvent event) throws NegocioException {
		
		final Long solicitacaoId = solicitacao.getNumeroSolicitacaoDavi();
		final Long modeloTipoId = getParameterLong("modeloTipoId");
		final String pergunta = perguntas.get(modeloTipoId);
		
		if (pergunta == null || pergunta.trim().isEmpty())
			return;
		
		String accessToken = authHelper.getAccessToken(getInfoUsuario().getUsuarioMBean().getCurrentSession());
		
		ModeloAnaliseFicha modelo = null;
		Iterator<ModeloAnaliseFicha> it = analises.keySet().iterator();
		while (it.hasNext() && modelo == null) {
			ModeloAnaliseFicha m = it.next();
			if (m.getModeloTipoAnaliseId() == modeloTipoId) {
				modelo = m;
			}
		}
		
		Map<String, Object> novaPergunta = new HashMap<>();
		novaPergunta.put("pergunta", StringUtil.converteJavaToHtml(pergunta));
		analises.get(modelo).add(novaPergunta);
		
		processamentos.put(modeloTipoId, processador.novaPergunta(solicitacaoId, modeloTipoId, pergunta, parametrizacao, getUsuarioLogado(), accessToken));
		statusProcessamentos.put(modeloTipoId, false);
		perguntas.put(modeloTipoId, null);
		
	}
	
	public void finishNovaPergunta(long modeloTipoId) throws InterruptedException, ExecutionException {
		if (processamentos == null || processamentos.isEmpty() || !processamentos.containsKey(modeloTipoId))
			return;
		
		if (!processamentos.get(modeloTipoId).isDone()) {
			return;
		}
		
		ModeloAnaliseFicha modelo = null;
		Iterator<ModeloAnaliseFicha> it = analises.keySet().iterator();
		while (it.hasNext() && modelo == null) {
			ModeloAnaliseFicha m = it.next();
			if (m.getModeloTipoAnaliseId() == modeloTipoId) {
				modelo = m;
			}
		}

		Future<Map<String,Object>> future = processamentos.get(modeloTipoId);
		if (!future.isCancelled()) {
			Map<String,Object> result = future.get();
			if (result == null) {
				List<Map<String,Object>> analise = analises.get(modelo);
				analise.get(analise.size()-1).put("mensagem", "Erro ao recuperar resposta.");
				statusProcessamentos.put(modeloTipoId, true);
				return;
			}
				
			
			Map<String, Object> processado = (Map<String, Object>) result.get("processado");
			for (Entry<String, Object> questoes : processado.entrySet()) {
				if (!(questoes.getValue() instanceof List)) {
					continue;
				}
				
				List<Map<String,Object>> analise = analises.get(modelo);
				List<LinkedHashMap<String, Object>> respostas = (List) questoes.getValue();
				if (respostas != null && !respostas.isEmpty()) {									
					LinkedHashMap<String, Object> resposta = new LinkedHashMap<>(respostas.get(0));
					resposta.put("mensagem", StringUtil.converteJavaToHtml(resposta.get("mensagem").toString()));
					analise.get(analise.size()-1).putAll(resposta);
				}
			}
			
			ResultadoAnaliseFicha resultado = null;
			Iterator<ResultadoAnaliseFicha> itr = resultadoAnaliseFichas.iterator();
			while (itr.hasNext() && resultado == null) {
				ResultadoAnaliseFicha atual = itr.next();
				if (atual.getTipoModeloAnalise() == modeloTipoId) {
					resultado = atual;
				}
			}
			
			if (resultado != null) {
				try {
					GrupoTextoProcessado grupo = mapper.readValue(resultado.getResultadoAnalise(), GrupoTextoProcessado.class);
					grupo.getProcessado().putAll(processado);
					resultado.setResultadoAnalise(mapper.writeValueAsString(grupo));
					processador.atualizarProcessamento(resultado);
				} catch (Exception e) {
					log.error("Erro ao armazenar nova pergunta na análise",e);
				}
			}
		} else {
			List<Map<String,Object>> analise = analises.get(modelo);
			analise.get(analise.size()-1).put("mensagem", "Erro ao processar pergunta.");
		}
		statusProcessamentos.put(modeloTipoId, true);
	}
	
	public boolean isFinished(long modeloTipoId) {
		if (statusProcessamentos == null || statusProcessamentos.isEmpty() || !statusProcessamentos.containsKey(modeloTipoId))
			return true;
		
		return statusProcessamentos.get(modeloTipoId);
	}
	
	public void toggleAlterarConfiguracao() {
		if (alterarConfiguracao) {
			parametrizacao.put("opcao", "LLM_01");
			parametrizacao.put("temperatura", 0.5f);
			parametrizacao.put("topK", 40);
			parametrizacao.put("topP", 0.9f);
		} else {
			parametrizacao = new HashMap<>();
		}
	}
	
	public boolean isAlterarConfiguracao() {
		return alterarConfiguracao;
	}

	public void setAlterarConfiguracao(boolean alterarConfiguracao) {
		this.alterarConfiguracao = alterarConfiguracao;
	}

	public Map<ModeloAnaliseFicha, List<Map<String, Object>>> getAnalises() {
		return analises;
	}
	
	public AbstractFichaAvaliacao getFicha() {
		return ficha;
	}

	public void setFicha(AbstractFichaAvaliacao ficha) {
		this.ficha = ficha;
	}

	public String getAbaAtiva() {
		return abaAtiva;
	}

	public void setAbaAtiva(String abaAtiva) {
		this.abaAtiva = abaAtiva;
	}

	public Map<Long, String> getPerguntas() {
		return perguntas;
	}

	public void setPerguntas(Map<Long, String> perguntas) {
		this.perguntas = perguntas;
	}

	public Map<String, Object> getParametrizacao() {
		return parametrizacao;
	}

	public void setParametrizacao(Map<String, Object> parametrizacao) {
		this.parametrizacao = parametrizacao;
	}
	
}
