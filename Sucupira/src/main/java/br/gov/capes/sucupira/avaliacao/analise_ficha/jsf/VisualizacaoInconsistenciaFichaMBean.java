package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.davi.dto.GrupoTextoProcessado;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ProcessamentoTexto;
import br.gov.capes.sucupira.avaliacao.analise_ficha.helper.AnaliseFichaHelper;
import br.gov.capes.sucupira.avaliacao.analise_ficha.helper.AnaliseFichaRetorno;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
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
public class VisualizacaoInconsistenciaFichaMBean extends AbstractSucupiraMBean {

	private static final String VISUALIZACAO = "/avaliacao/preenchimentoFichaAvaliacao/analiseIncosistencia/visualizacaoInconsistencia.xhtml";
	
	private static final String TAG_INICIO = "<span class='tooltip'>";
	private static final String TAG_FIM = "<span class='tooltiptext'> %s <span class='close' onclick='ocultaInconsistencia(%d,\"%s\",%d,%d); escondeInconsistencia(this); return;'></span></span></span>";
	
	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processador;
	
	@Inject
	private FichaAvaliacaoHelper helper;
	
	@Inject
	private ModeloAnaliseFichaDao daoModeloAnalise;
	
	private AbstractFichaAvaliacao ficha;
	
	private String abaAtiva;
	
	private Map<ModeloAnaliseFicha,Map<String,Object>> processamentos;
	
	private Map<Long, Map<String, List<Pair<Integer, Integer>>>> ocultados;
	
	private Map<Long, List<String>> ocorrencias;
	
	private Map<Long, Map<String, Integer>> ocorrenciasVisiveis;
	
	private Map<Long, Map<String, Integer>> ocorrenciasOcultadas;
	
	private Map<Long, Map<String, String>> quantitativoSecao;
	
	@PostConstruct
	private void onInit() throws Exception {
		Long ficha = getParameterLong("ficha");
		Long tipoAvaliacao = getParameterLong("tipoAvaliacao");
		
		processamentos = new HashMap<ModeloAnaliseFicha, Map<String,Object>>();
		ocultados = new HashMap<Long, Map<String,List<Pair<Integer, Integer>>>>();
		ocorrencias = new HashMap<Long, List<String>>();
		ocorrenciasVisiveis = new HashMap<Long, Map<String,Integer>>();
		ocorrenciasOcultadas = new HashMap<Long, Map<String,Integer>>();
		
		abaAtiva = "original";
		carregaFicha(ficha, tipoAvaliacao);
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
		montaVisualizacao();
	}

	private void montaVisualizacao() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		processamentos = new HashMap<ModeloAnaliseFicha, Map<String,Object>>();
		ocultados = new HashMap<Long, Map<String,List<Pair<Integer, Integer>>>>();
		ocorrencias = new HashMap<Long, List<String>>();
		ocorrenciasVisiveis = new HashMap<Long, Map<String,Integer>>();
		ocorrenciasOcultadas = new HashMap<Long, Map<String,Integer>>();
		quantitativoSecao = new HashMap<Long, Map<String, String>>();
		
		SolicitacaoAnaliseFicha solicitacao = getGenericDao().findByExactField(SolicitacaoAnaliseFicha.class, 
				"idFichaAvaliacaoPreenchida", ficha.getPreenchimentoFicha().getId());
		
		if (ValidatorUtil.isNotEmpty(solicitacao)) {
			
			List<ModeloAnaliseFicha> modelos = daoModeloAnalise.findAtivosProjetado();
			List<ResultadoAnaliseFicha> resultadoAnaliseFichas = getGenericDao().findByField(ResultadoAnaliseFicha.class, "solicitaoAnaliseFicha.id", solicitacao.getId());
			
			for (ModeloAnaliseFicha modelo : modelos) {
			
				Map<String,Object> mapa = null;
				for (ResultadoAnaliseFicha resultado : resultadoAnaliseFichas) {
					if (resultado.getTipoAnalise() == modelo.getTipoAnaliseId()
							&& (resultado.getTipoModeloAnalise() == null 
							|| resultado.getTipoModeloAnalise() == modelo.getModeloTipoAnaliseId())) {
						
						FichaAvaliacaoPreenchida preenchimento = CloneUtil.cloneCloneable(ficha.getPreenchimentoFicha());
						if (resultado.getQuantidadeOcorrencia() > 0) {					
							GrupoTextoProcessado grupo = mapper.readValue(resultado.getResultadoAnalise(), GrupoTextoProcessado.class);
							preenchimento = AnaliseFichaHelper.aplicaAnaliseFicha(ficha, grupo.getProcessado(), new ResultadoVisualizacao(modelo.getId()));
						}
						
						int ocorrenciasTipo = 0;
						if (ocorrenciasVisiveis.containsKey(modelo.getId())) {
							for (Integer valor : ocorrenciasVisiveis.get(modelo.getId()).values()) {
								ocorrenciasTipo += valor;
							}
						}
						
						mapa = new HashMap<String, Object>();
						mapa.put("ocorrencias", ocorrenciasTipo);
						mapa.put("preenchimento", preenchimento);
					}
				}
				processamentos.put(modelo, mapa);
			}
			
		}
	}
	
	public void ocultaInconsistencia() {
		Long analise = getParameterLong("analise");
		String campo = getParameter("campo");
		Integer inicio = getParameterInt("inicio");
		Integer fim = getParameterInt("fim");
		
		addOcultados(analise, campo, inicio, fim);
		
		return;
	}

	private void addOcultados(Long analise, String campo, Integer inicio, Integer fim) {
		if (!ocultados.containsKey(analise)) {
			ocultados.put(analise, new HashMap<String, List<Pair<Integer, Integer>>>());
		}
		
		Pair<Integer, Integer> par = new Pair<Integer, Integer>(inicio, fim);
		
		if (!ocultados.get(analise).containsKey(campo))
			ocultados.get(analise).put(campo, new ArrayList<Pair<Integer, Integer>>());			
		
		if (ocultados.get(analise).get(campo).contains(par))
			ocultados.get(analise).get(campo).remove(par);
		else
			ocultados.get(analise).get(campo).add(par);

	}
	
	private void addOcorrencia(Long analise, String msg, boolean ocultado) {
		
		if (!ocorrencias.containsKey(analise)) {
			ocorrencias.put(analise, new ArrayList<String>());
		}
		
		if (!ocorrencias.get(analise).contains(msg)) {
			ocorrencias.get(analise).add(msg);
		}
		
		if (!ocorrenciasOcultadas.containsKey(analise)) {
			ocorrenciasOcultadas.put(analise, new HashMap<String, Integer>());
		}
		
		if (!ocorrenciasOcultadas.get(analise).containsKey(msg)) {
			ocorrenciasOcultadas.get(analise).put(msg, 0);
		}
		
		if (!ocorrenciasVisiveis.containsKey(analise)) {
			ocorrenciasVisiveis.put(analise, new HashMap<String, Integer>());
		}
		
		if (!ocorrenciasVisiveis.get(analise).containsKey(msg)) {
			ocorrenciasVisiveis.get(analise).put(msg, 0);
		}
		
		if (ocultado) {
			ocorrenciasOcultadas.get(analise).put(msg, ocorrenciasOcultadas.get(analise).get(msg)+1);
		} else {			
			ocorrenciasVisiveis.get(analise).put(msg, ocorrenciasVisiveis.get(analise).get(msg)+1);
		}
		
	}
	
	public int numeroOcultados(long analise) {
		if (ocultados == null)
			return 0;
		
		if (ocultados.containsKey(analise)) {
			return CollectionUtil.getAllInOne(ocultados.get(analise).values()).size();
		}
		
		return 0;
	}
	
	public String aplicar() throws Exception {
		
		if (ocultados.isEmpty() || ocultados.values().isEmpty()) {
			addMensagemAviso("Não foram informados itens para ocultar.");
			return null;
		}
		
		SolicitacaoAnaliseFicha solicitacao = getGenericDao().findByExactField(SolicitacaoAnaliseFicha.class, 
				"idFichaAvaliacaoPreenchida", ficha.getPreenchimentoFicha().getId());
		
		if (ValidatorUtil.isNotEmpty(solicitacao)) {
			ObjectMapper mapper = new ObjectMapper();

			List<ModeloAnaliseFicha> modelos = daoModeloAnalise.findAtivosProjetado();
			List<ResultadoAnaliseFicha> resultadoAnaliseFichas = getGenericDao().findByField(ResultadoAnaliseFicha.class, "solicitaoAnaliseFicha.id", solicitacao.getId());
			
			for (ResultadoAnaliseFicha resultado : resultadoAnaliseFichas) {
				
				long modeloAnaliseId = 0;
				for (ModeloAnaliseFicha modelo : modelos) {					
					if (resultado.getTipoAnalise() == modelo.getTipoAnaliseId()
							&& (resultado.getTipoModeloAnalise() == null 
							|| resultado.getTipoModeloAnalise() == modelo.getModeloTipoAnaliseId())) {
						modeloAnaliseId = modelo.getId();
						break;
					}
				}
				
				try {
					
					if (ocultados.containsKey(modeloAnaliseId)) {						
						GrupoTextoProcessado grupo = mapper.readValue(resultado.getResultadoAnalise(), GrupoTextoProcessado.class);
						int ocorrencias = repopulaProcessamento(grupo.getProcessado(), ocultados.get(modeloAnaliseId), "");
						
						resultado.setQuantidadeOcorrencia(ocorrencias);
						resultado.setResultadoAnalise(mapper.writeValueAsString(grupo));
					}
				} catch (IOException e) {
					throw new NegocioException("Ocorreu um erro ao tratar o resultado da análise.",e);
				}
			}
			
			try {
				processador.atualizarProcessamentos(resultadoAnaliseFichas);
			} catch (Exception e) {
				throw new NegocioException("Ocorreu um erro ao aplicar as alterações.",e);
			}
			
			montaVisualizacao();
			addMensagemInformacao("Alterações aplicadas com sucesso.");
		}
		
		return null;
	}
	
	public String mostraOcultaTodasOcorrencias(long tipoAnalise, String ocorrencias, boolean oculta) throws Exception {
		SolicitacaoAnaliseFicha solicitacao = getGenericDao().findByExactField(SolicitacaoAnaliseFicha.class, 
				"idFichaAvaliacaoPreenchida", ficha.getPreenchimentoFicha().getId());
		
		if (ValidatorUtil.isNotEmpty(solicitacao)) {
			ObjectMapper mapper = new ObjectMapper();
			
			List<ModeloAnaliseFicha> modelos = daoModeloAnalise.findAtivosProjetado();
			List<ResultadoAnaliseFicha> resultadoAnaliseFichas = getGenericDao().findByField(ResultadoAnaliseFicha.class, "solicitaoAnaliseFicha.id", solicitacao.getId());
			
			for (ResultadoAnaliseFicha resultado : resultadoAnaliseFichas) {
				
				long modeloAnaliseId = 0;
				for (ModeloAnaliseFicha modelo : modelos) {					
					if (resultado.getTipoAnalise() == modelo.getTipoAnaliseId()
							&& (resultado.getTipoModeloAnalise() == null 
							|| resultado.getTipoModeloAnalise() == modelo.getModeloTipoAnaliseId())) {
						modeloAnaliseId = modelo.getId();
						break;
					}
				}
				
				if (modeloAnaliseId != tipoAnalise)
					continue;
				
				try {
					GrupoTextoProcessado grupo = mapper.readValue(resultado.getResultadoAnalise(), GrupoTextoProcessado.class);
					int numOcorrencias = ocultaMostraOcorrenciaProcessamento(grupo.getProcessado(), "", ocorrencias, oculta);
					resultado.setResultadoAnalise(mapper.writeValueAsString(grupo));
					resultado.setQuantidadeOcorrencia(numOcorrencias);
				} catch (IOException e) {
					throw new NegocioException("Ocorreu um erro ao tratar o resultado da análise.",e);
				}
			}
			
			try {
				processador.atualizarProcessamentos(resultadoAnaliseFichas);
			} catch (Exception e) {
				throw new NegocioException("Ocorreu um erro ao aplicar as alterações.",e);
			}
			
			montaVisualizacao();
			addMensagemInformacao("Alterações aplicadas com sucesso.");
		}
		return null;
	}
	
	private int repopulaProcessamento(LinkedHashMap<String,Object> processamento, Map<String,List<Pair<Integer,Integer>>> processamentoReconstruido, String path) throws IOException{
		int ocorrencias = 0;
		for (Entry<String,Object> pares : processamento.entrySet()) {
			
			String pathTmp = path != null && !path.isEmpty() ? path+"."+pares.getKey() : pares.getKey();
			
			if (pares.getValue() == null) {
				continue;
			} else if (pares.getValue() instanceof List) {

				List<LinkedHashMap<String,Object>> processados = (List<LinkedHashMap<String,Object>>) pares.getValue();
				if (processamentoReconstruido.containsKey(pathTmp)) {
					if (processados != null) {
						for (LinkedHashMap<String,Object> pt : processados) {
							Integer inicio = Integer.valueOf(pt.get("inicio").toString());
							Integer fim = Integer.valueOf(pt.get("fim").toString());
							Pair<Integer, Integer> coordenada = new Pair<Integer, Integer>(inicio, fim);
							boolean ocultada = processamentoReconstruido.get(pathTmp).contains(coordenada);
							
							pt.put("ocultado",ocultada);
						}
					}
				}
				
				for (LinkedHashMap<String,Object> pt : processados) {					
					if (pt.containsKey("ocultado")) {
						boolean ocultado = Boolean.parseBoolean(pt.get("ocultado").toString());
						if (ocultado)
							continue;
					}
						
					ocorrencias++;
				}
				
			} else {
				LinkedHashMap<String, Object> processamentoTmp = (LinkedHashMap<String, Object>) pares.getValue();
				for (Entry<String,Object> internos :  processamentoTmp.entrySet()) {
					ocorrencias += repopulaProcessamento((LinkedHashMap<String, Object>)internos.getValue(), processamentoReconstruido, pathTmp+"."+internos.getKey());
				}
			}
		}
		
		return ocorrencias;
	}
	
	private int ocultaMostraOcorrenciaProcessamento(LinkedHashMap<String,Object> processamento, String path, String msg, boolean oculto) throws IOException{
		int ocorrencias = 0;
		for (Entry<String,Object> pares : processamento.entrySet()) {
			String pathTmp = path != null && !path.isEmpty() ? path+"."+pares.getKey() : pares.getKey();
			if (pares.getValue() == null) {
				continue;
			}else if (pares.getValue() instanceof List) {
				List<LinkedHashMap<String,Object>> processados = (List<LinkedHashMap<String,Object>>) pares.getValue();
				if (processados != null) {
					for (LinkedHashMap<String,Object> pt : processados) {
						if (((String) pt.get("mensagem")).equals(msg)) {							
							pt.put("ocultado",oculto);
						}
						
						boolean ocultado = (boolean) pt.get("ocultado");
						if (!ocultado)
							ocorrencias++;
					}
				}
			} else {
				LinkedHashMap<String, Object> processamentoTmp = (LinkedHashMap<String, Object>) pares.getValue();
				for (Entry<String,Object> internos :  processamentoTmp.entrySet()) {
					ocorrencias += ocultaMostraOcorrenciaProcessamento((LinkedHashMap<String, Object>)internos.getValue(), pathTmp+"."+internos.getKey(), msg, oculto);
				}
			}
		}
		
		return ocorrencias;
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

	public Map<ModeloAnaliseFicha, Map<String, Object>> getProcessamentos() {
		return processamentos;
	}

	public void setProcessamentos(Map<ModeloAnaliseFicha, Map<String, Object>> processamentos) {
		this.processamentos = processamentos;
	}

	public Map<Long, Map<String, List<Pair<Integer,Integer>>>> getOcultados() {
		return ocultados;
	}

	public void setOcultados(Map<Long, Map<String, List<Pair<Integer,Integer>>>> ocultados) {
		this.ocultados = ocultados;
	}

	public Map<Long, List<String>> getOcorrencias() {
		return ocorrencias;
	}

	public void setOcorrencias(Map<Long, List<String>> ocorrencias) {
		this.ocorrencias = ocorrencias;
	}

	public Map<Long, Map<String, Integer>> getOcorrenciasVisiveis() {
		return ocorrenciasVisiveis;
	}

	public void setOcorrenciasVisiveis(Map<Long, Map<String, Integer>> ocorrenciasVisiveis) {
		this.ocorrenciasVisiveis = ocorrenciasVisiveis;
	}

	public Map<Long, Map<String, Integer>> getOcorrenciasOcultadas() {
		return ocorrenciasOcultadas;
	}

	public void setOcorrenciasOcultadas(Map<Long, Map<String, Integer>> ocorrenciasOcultadas) {
		this.ocorrenciasOcultadas = ocorrenciasOcultadas;
	}

	public Map<Long, Map<String, String>> getQuantitativoSecao() {
		return quantitativoSecao;
	}

	public void setQuantitativoSecao(Map<Long, Map<String, String>> quantitativoSecao) {
		this.quantitativoSecao = quantitativoSecao;
	}

	class ResultadoVisualizacao implements AnaliseFichaRetorno {

		private Pattern pattern = Pattern.compile("\\b[0-9]+\\b");
		
		private long analise;
		
		public ResultadoVisualizacao(long analise) {
			this.analise = analise;
		}
		
		@Override
		public String processaTextoRetorno(AbstractFichaAvaliacao ficha, String campo, String conteudo, List<ProcessamentoTexto> processados) {
			if (!quantitativoSecao.containsKey(analise)) {
				quantitativoSecao.put(analise, new HashMap<String,String>());
			}
			
			int ocorrencias = 0;
			
			StringBuilder highlightedText = new StringBuilder();
			int previousEndIndex = 0;
			
			
			for (ProcessamentoTexto processado : processados) {
				if (AnaliseFichaHelper.isExisteInconsistenciaFicha(ficha, conteudo, campo, processado)) {
				
					addOcorrencia(analise,processado.getMensagem(),processado.isOcultado());
					
					if (processado.isOcultado()) {
						addOcultados(analise, campo, processado.getInicio(),processado.getFim());
						highlightedText.append(conteudo.substring(previousEndIndex, processado.getFim()));
						previousEndIndex = processado.getFim();
						continue;
					} else {
						ocorrencias++;
					}
					
					int startIndex = processado.getInicio();
					int endIndex = processado.getFim();
					if (startIndex > previousEndIndex) {
						highlightedText.append(conteudo.substring(previousEndIndex, startIndex));
					}
					
					highlightedText.append(TAG_INICIO).append(conteudo.substring(startIndex, endIndex)).append(String.format(TAG_FIM, processado.getMensagem(), analise, campo, startIndex, endIndex));
					previousEndIndex = endIndex;
					
				} else {
					highlightedText.append(conteudo.substring(previousEndIndex, processado.getFim()));
					previousEndIndex = processado.getFim();
				}
			}
			if (previousEndIndex < conteudo.length()) {
			    highlightedText.append(conteudo.substring(previousEndIndex));
			}
			
			calculaComplementoTituloSecao(campo, ocorrencias);
			
			return highlightedText.toString();
		}
		
		private void populaOcorrencias(ProcessamentoTexto processado, String campo, StringBuilder sb) {
			addOcorrencia(analise,processado.getMensagem(),processado.isOcultado());
			
			if (processado.isOcultado()) {
				addOcultados(analise, campo, processado.getInicio(), processado.getFim());
				return;
			}
			
			sb.insert(processado.getFim(), String.format(TAG_FIM, processado.getMensagem(), analise, campo, processado.getInicio()));
			sb.insert(processado.getInicio(), TAG_INICIO);
		}

		private void calculaComplementoTituloSecao(String campo, int ocorrencias) {
			
			String nomeCampo = campo;
			String[] partesCampo = campo.split("\\.");
			if (partesCampo.length > 0)
				nomeCampo = partesCampo[0];
			
			if (nomeCampo.equalsIgnoreCase("reconsideracao")) {
				nomeCampo = partesCampo[1];
			}
			
			switch (nomeCampo) {
				case "preenchimentoQuesitos" :
					populaQuantitativoSecao("quesitos",ocorrencias);
				break;
				case "preenchimentoQualidade" :
					populaQuantitativoSecao("qualidadeDados",ocorrencias);
				break;
				case "qualidadeDados" :
					populaQuantitativoSecao("qualidadeDados",ocorrencias);
				break;
				case "preenchimentoQuesitosExcelencia" :
					populaQuantitativoSecao("quesitosExcelencia",ocorrencias);
				break;
				case "conceitoNota" :
					populaQuantitativoSecao("notaFinal",ocorrencias);
				break;
				case "justificativa" :
					populaQuantitativoSecao("notaFinal",ocorrencias);
				break;
				case "justificativaCtc" :
					populaQuantitativoSecao("parecerCtc",ocorrencias);
				break;
				case "conteudoMetadados" :
					populaQuantitativoSecao("complementos",ocorrencias);
				break;
			}
		}

		private void populaQuantitativoSecao(String secao, int ocorrencias) {
			if (ocorrencias > 0) {				
				if (!quantitativoSecao.get(analise).containsKey(secao)) {
					String textoOcorrencias = "("+ocorrencias+")";
					quantitativoSecao.get(analise).put(secao,textoOcorrencias);
				} else {
					Matcher matches = pattern.matcher(quantitativoSecao.get(analise).get(secao));
					if (matches.find()) {
						int ocorrenciaAntiga = Integer.parseInt(matches.group());
						quantitativoSecao.get(analise).put(secao,"("+(ocorrenciaAntiga + ocorrencias)+")");
					}
				}
			}
		}
		
	}
	
}
