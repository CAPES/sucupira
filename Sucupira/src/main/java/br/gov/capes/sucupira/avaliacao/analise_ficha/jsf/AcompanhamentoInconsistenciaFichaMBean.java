package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dao.ModeloAnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dominio.ModeloAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ResultadoAnaliseDto;
import br.gov.capes.sucupira.avaliacao.analise_ficha.relatorio.RelatorioAnaliseXls;
import br.gov.capes.sucupira.avaliacao.analise_ficha.relatorio.RelatorioRunner;
import br.gov.capes.sucupira.avaliacao.dao.AnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.TipoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

@SucupiraScoped
public class AcompanhamentoInconsistenciaFichaMBean extends AbstractSucupiraMBean{

	enum ESituacaoAnalise {
		ENVIADA,CONSISTENTE,INCONSISTENTE,TODAS
	}
	
	private static final String LISTAGEM = "/avaliacao/preenchimentoFichaAvaliacao/analiseIncosistencia/listaAcompanhamento.xhtml";
	
	private static final String VISUALIZACAO = "/avaliacao/preenchimentoFichaAvaliacao/analiseIncosistencia/visualizacaoInconsistencia.xhtml";
	
	@Inject
	private TipoAvaliacaoDao tipoAvaliacaoDao;
	
	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Inject
	private AreaAvaliacaoDao areaAvaliacaoDao;
	
	@Inject
	private AreaConhecimentoDao areaConhecimentoDao;
	
	@Inject
	private AnaliseFichaDao dao;
	
	@Inject
	private ModeloAnaliseFichaDao modeloDao;
	
	private TipoAvaliacao tipoAvaliacao;
	
	private PeriodoAvaliacao periodo;
	
	private AreaAvaliacao area;
	
	private AreaConhecimento areaBasica;
	
	private TipoSituacaoFichaPreenchida tipoSituacao;
	
	private ProgramaModalidade modalidade;
	
	private List<AreaAvaliacao> areasAvaliacao;
	
	private List<TipoSituacaoFichaPreenchida> tiposSituacao;
	
	private Map<AreaAvaliacao, Map<Long,List<Map<Long,Long>>>> mapaInconsistencia;

	private Map<AreaAvaliacao,Map<ModeloAnaliseFicha,Boolean>> tiposAnaliseArea;
	
	private Map<ModeloAnaliseFicha,Boolean> checkTiposAnalise;
	
	private boolean checkPeriodo;
	private boolean checkArea;
	private boolean checkAreaBasica;
	private boolean checkTipoSituacao;
	private boolean checkModalidade;
	private boolean exibirApenasAreasComAnalises;
	
	private long tipoAvaliacaoId; 
	private long periodoId; 
	private long situacaoId;
	private long areaId;
	private long areaBasicaId;
	private long modalidadeId;
	
	private AreaAvaliacao areaVisualizacao;
	private ModeloAnaliseFicha incosistenciaVisualizacao;
	
	private AreaAvaliacao areaRelatorioPlanilha;
	private Map<AreaAvaliacao,Boolean> gerandoRelatorio;
	private Map<AreaAvaliacao,Boolean> relatorioGerado;
	private Map<AreaAvaliacao,Future<List<ResultadoAnaliseDto>>> resultados;
	private Map<AreaAvaliacao,byte[]> relatorios;
	
	private List<ModeloAnaliseFicha> modelos;
	
	@PostConstruct
	private void onInit() {
		checkPeriodo = 
		checkArea = 
		checkTipoSituacao =
		checkModalidade =
		checkAreaBasica =
		exibirApenasAreasComAnalises = false;
		
		tipoAvaliacao = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		area = new AreaAvaliacao();
		areaBasica= new AreaConhecimento();
		tipoSituacao = new TipoSituacaoFichaPreenchida();
		modalidade = new ProgramaModalidade();
		
		checkTiposAnalise = new HashMap<ModeloAnaliseFicha, Boolean>();
		
		tiposAnaliseArea = new HashMap<AreaAvaliacao,Map<ModeloAnaliseFicha, Boolean>>();
		mapaInconsistencia = new HashMap<AreaAvaliacao, Map<Long,List<Map<Long,Long>>>>();
		gerandoRelatorio = new HashMap<AreaAvaliacao, Boolean>();
		relatorioGerado = new HashMap<AreaAvaliacao, Boolean>();
		resultados = new HashMap<AreaAvaliacao, Future<List<ResultadoAnaliseDto>>>();
		relatorios = new HashMap<AreaAvaliacao, byte[]>();
		
		if (isExisteParametro("tipoAvaliacao")) {
			String tipo = getParameter("tipoAvaliacao");
			if (tipo.equalsIgnoreCase("programa")) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			} else if (tipo.equalsIgnoreCase("cursos_novos")) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
			} else if (tipo.equalsIgnoreCase("minter_dinter")) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
			}
		}
		
		areasAvaliacao = areaAvaliacaoDao.findAllAtivos();
		tiposSituacao = getGenericDao().findAll(TipoSituacaoFichaPreenchida.class);
		
		modelos = modeloDao.findAtivosProjetado();
	}

	public String consulta() {
		
		if (ValidatorUtil.isEmpty(tipoAvaliacao)) {
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO,"Tipo de avaliação"));
			return null;
		}
		
		ListaMensagens erros = new ListaMensagens();
		if (checkPeriodo && ValidatorUtil.isEmpty(periodo)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Período de avaliação");
		}
		
		if (checkArea && ValidatorUtil.isEmpty(area)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Área de avaliação");
		}
		
		if (checkAreaBasica && ValidatorUtil.isEmpty(areaBasica)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Área básica");
		}
		
		if (checkTipoSituacao && ValidatorUtil.isEmpty(tipoSituacao)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Situação do preenchimento");
		}
		
		if (checkModalidade && ValidatorUtil.isEmpty(modalidade)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Modalidade do programa");
		}
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return null;
		}
		
		carregaDados();
		
		if (mapaInconsistencia.isEmpty())
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	public void visualizar(AreaAvaliacao area, ModeloAnaliseFicha tipoIncosistencia) {
		this.areaVisualizacao = area;
		this.incosistenciaVisualizacao = tipoIncosistencia;
	}
	
	public List<ResultadoAnaliseDto> getPreenchimentosVisualizacao(){
		List<ResultadoAnaliseDto> preenchimentos = new ArrayList<ResultadoAnaliseDto>();
		
		if (ValidatorUtil.isNotEmpty(mapaInconsistencia) && ValidatorUtil.isNotEmpty(areaVisualizacao) && ValidatorUtil.isNotEmpty(incosistenciaVisualizacao)) {
			List<Long> idsFicha = getIdsFichaFromMapaInconsistencia(areaVisualizacao,incosistenciaVisualizacao,ESituacaoAnalise.INCONSISTENTE);
			if (!idsFicha.isEmpty())
				preenchimentos = dao.getFichas(idsFicha);
		}
		
		return preenchimentos;
	}

	private List<Long> getIdsFichaFromMapaInconsistencia(AreaAvaliacao area, ModeloAnaliseFicha modelo, ESituacaoAnalise situacao) {
		List<Long> idsFicha = new ArrayList<Long>();
		if (ValidatorUtil.isNotEmpty(mapaInconsistencia)) {		
			
			Map<Long, List<Map<Long,Long>>> listaInconsistencia = new HashMap<Long,List<Map<Long,Long>>>();
			if (ValidatorUtil.isNotEmpty(area)) {
				for (Entry<Long,List<Map<Long,Long>>> map : mapaInconsistencia.get(area).entrySet()) {
					if (!listaInconsistencia.containsKey(map.getKey())) {
						listaInconsistencia.put(map.getKey(), new ArrayList<Map<Long,Long>>());
					}
					listaInconsistencia.get(map.getKey()).addAll(map.getValue());
				}
			}
			
			if (ValidatorUtil.isNotEmpty(modelo)) {
				if (listaInconsistencia.isEmpty()) {
					for (Map<Long,List<Map<Long,Long>>> map : mapaInconsistencia.values()) {
						if (map.containsKey(modelo.getId())) {							
							for (Entry<Long,List<Map<Long,Long>>> par : map.entrySet()) {							
								if (!listaInconsistencia.containsKey(par.getKey())) {
									listaInconsistencia.put(par.getKey(), new ArrayList<Map<Long,Long>>());
								}
								listaInconsistencia.get(par.getKey()).addAll(par.getValue());
							}
						}
					}
				} else {
					Map<Long, List<Map<Long,Long>>> map = new HashMap<Long, List<Map<Long,Long>>>();
					map.put(modelo.getId(), new ArrayList<Map<Long,Long>>());
					if (listaInconsistencia.containsKey(modelo.getId()))
						map.put(modelo.getId(), listaInconsistencia.get(modelo.getId()));
					
					listaInconsistencia = map;
				}
			}
			
			for (List<Map<Long,Long>> list : listaInconsistencia.values())
			for (Map<Long,Long> map : list) {
				for (Entry<Long,Long> par : map.entrySet()) {
					if (situacao == ESituacaoAnalise.INCONSISTENTE) {						
						if (par.getValue() > 0 && !idsFicha.contains(par.getKey()))
							idsFicha.add(par.getKey());
					} else if (situacao == ESituacaoAnalise.CONSISTENTE) {
						if (par.getValue() == 0 && !idsFicha.contains(par.getKey()))
							idsFicha.add(par.getKey());
					} else if (situacao == ESituacaoAnalise.ENVIADA) {
						if (par.getValue() < 0 && !idsFicha.contains(par.getKey()))
							idsFicha.add(par.getKey());
					} else if (situacao == ESituacaoAnalise.TODAS && !idsFicha.contains(par.getKey())) {
						idsFicha.add(par.getKey());
					}
				}
			}
		}
		return idsFicha;
	}
	
	public void iniciaRelatorioPlanilha(AreaAvaliacao area) {
		areaRelatorioPlanilha = area;
	}
	
	public void gerarRelatorio() {
		gerandoRelatorio.put(areaRelatorioPlanilha, true);
		relatorioGerado.put(areaRelatorioPlanilha, false);
		tiposAnaliseArea.put(areaRelatorioPlanilha, new HashMap<ModeloAnaliseFicha, Boolean>(checkTiposAnalise));
		
		checkTiposAnalise.clear();
		
		List<Long> idsTiposSituacoes = new ArrayList<Long>();
		if (situacaoId > 0) {
			idsTiposSituacoes.add(situacaoId);
		} else {
			idsTiposSituacoes = SucupiraUtil.getIdsObjetos(tiposSituacao);
		}
		
		RelatorioRunner runner = BeanUtil.getBean(RelatorioRunner.class);
		runner.setTipoAvaliacaoId(tipoAvaliacaoId);
		runner.setPeriodoAvaliacaoId(periodoId);
		runner.setAreaAvaliacaoId(areaRelatorioPlanilha.getId());
		runner.setAreaBasicaId(areaBasicaId);
		runner.setSituacaoId(idsTiposSituacoes);
		runner.setModalidadeId(modalidadeId);
		
		ExecutorService executor = Executors.newSingleThreadExecutor();
		resultados.put(areaRelatorioPlanilha, executor.submit(runner));
		
		executor.shutdown();
	}
	
	public void cancelaGeracaoRelatorio() {
		Future<List<ResultadoAnaliseDto>> out = resultados.remove(areaRelatorioPlanilha);
		
		out.cancel(true);
		
		gerandoRelatorio.remove(areaRelatorioPlanilha);
		relatorioGerado.remove(areaRelatorioPlanilha);
	}
	
	public void resetGeracaoRelatorio() {
		gerandoRelatorio.remove(areaRelatorioPlanilha);
		relatorioGerado.remove(areaRelatorioPlanilha);
		relatorios.remove(areaRelatorioPlanilha);
		
		Future<List<ResultadoAnaliseDto>> out = resultados.remove(areaRelatorioPlanilha);
		
		if (!out.isDone() || !out.isCancelled())
			out.cancel(true);
	}
	
	public boolean isGerandoRelatorio() {
		return ValidatorUtil.isNotEmpty(gerandoRelatorio) && gerandoRelatorio.containsKey(areaRelatorioPlanilha) && gerandoRelatorio.get(areaRelatorioPlanilha);
	}
	
	public boolean isRelatorioGerado() {
		return ValidatorUtil.isNotEmpty(relatorioGerado) && relatorioGerado.containsKey(areaRelatorioPlanilha) && relatorioGerado.get(areaRelatorioPlanilha);
	}
	
	public void verificaRelatorio() {
		if (ValidatorUtil.isNotEmpty(resultados) && resultados.containsKey(areaRelatorioPlanilha)) {
			boolean isDone = resultados.get(areaRelatorioPlanilha).isDone();
			gerandoRelatorio.put(areaRelatorioPlanilha, !isDone);
			relatorioGerado.put(areaRelatorioPlanilha, isDone);
		}
	}
	
	public void baixarRelatorio() throws IOException {
		OutputStream out = getCurrentResponse().getOutputStream();

		if (!relatorios.containsKey(areaRelatorioPlanilha)) {
			List<ResultadoAnaliseDto> resultado = null;
			try {
				resultado = resultados.get(areaRelatorioPlanilha).get();
			} catch (InterruptedException | ExecutionException e1) {
				e1.printStackTrace();
				ListaMensagemUtil.addMensagemErro("Ocorreu um erro ao realizar o download da relatório.");
				return;
			}
			
			if (resultado != null) {				
				List<ModeloAnaliseFicha> modelosSelecionados = new ArrayList<ModeloAnaliseFicha>();
				for (Entry<ModeloAnaliseFicha,Boolean> pares : tiposAnaliseArea.get(areaRelatorioPlanilha).entrySet()) {
					if (pares.getValue()) {
						modelosSelecionados.add(pares.getKey());
					}
				}
				
				RelatorioAnaliseXls builder = new RelatorioAnaliseXls(resultado, modelosSelecionados);
				SucupiraTempFile temp = builder.getArquivo();
				
			    byte[] bytes = new byte[(int) temp.length()];
			    try(FileInputStream fis = new FileInputStream(temp)){
			        fis.read(bytes);
			    }
			    
			    relatorios.put(areaRelatorioPlanilha, bytes);
			}
			
		}
		
		if (relatorioGerado.containsKey(areaRelatorioPlanilha) && relatorios.get(areaRelatorioPlanilha) != null) {			
			try (InputStream is = new ByteArrayInputStream(relatorios.get(areaRelatorioPlanilha))) {
				byte[] buf = new byte[8192];
				int c = 0;			
				while((c = is.read(buf, 0, buf.length)) > 0){
					out.write(buf, 0, c);
					out.flush();
				}
			}
			
			getCurrentResponse().setContentType("application/vnd.ms-excel");
			getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=relatorio.xls");
			
			getFacesContext().responseComplete();
		} else {
			ListaMensagemUtil.addMensagemErro("Ocorreu um erro ao realizar o download da relatório.");
		}
	}
	
	private void carregaDados() {
		
		areaVisualizacao = null;
		incosistenciaVisualizacao = null;
		mapaInconsistencia = new HashMap<AreaAvaliacao, Map<Long,List<Map<Long,Long>>>>();
		
		tipoAvaliacaoId = tipoAvaliacao.getId(); 
		periodoId = checkPeriodo ? periodo.getId() : 0; 
		situacaoId = checkTipoSituacao ? tipoSituacao.getId() : 0;
		areaId = checkArea ? area.getId() : 0;
		areaBasicaId = checkAreaBasica ? areaBasica.getId() : 0;
		modalidadeId = checkModalidade ? modalidade.getId() : 0;
		realizaAnaliseFicha(tipoAvaliacaoId, periodoId, situacaoId, areaId, areaBasicaId, modalidadeId);
		
	}
	
	/**
	 * 1 - Remover o Pool e realizar a chamada ao serviço;
	 * 	1.1 - Salvar o numero da solicitação
	 *  
	 * @param tipoAvaliacaoId
	 * @param periodoId
	 * @param tipoSituacaoId
	 * @param areaId
	 */
	private void realizaAnaliseFicha(long tipoAvaliacaoId, long periodoId, long tipoSituacaoId, long areaId, long areaBasicaId, long modalidadeId) {
		List<Long> idsTiposSituacoes = new ArrayList<Long>();
		if (tipoSituacaoId > 0) {
			idsTiposSituacoes.add(tipoSituacaoId);
		} else {
			idsTiposSituacoes = SucupiraUtil.getIdsObjetos(tiposSituacao);
		}
		
		mapaInconsistencia = dao.getQuantitativoResultadoAnalise(tipoAvaliacaoId, periodoId, areaId, idsTiposSituacoes,areaBasicaId,modalidadeId);
	}

	public int totalEnviadasPorAreaAvaliacao(AreaAvaliacao area) {
		if (!mapaInconsistencia.containsKey(area))
			return 0;
		
		return getIdsFichaFromMapaInconsistencia(area, null, ESituacaoAnalise.TODAS).size();
	}
	
	public int totalAnalisandoPorAreaAvaliacao(AreaAvaliacao area) {
		if (!mapaInconsistencia.containsKey(area))
			return 0;
		
		return getIdsFichaFromMapaInconsistencia(area, null, ESituacaoAnalise.ENVIADA).size();
	}
	
	public int totalInconsistentePorAreaAvaliacao(AreaAvaliacao area) {
		if (!mapaInconsistencia.containsKey(area))
			return 0;
		
		return getIdsFichaFromMapaInconsistencia(area, null, ESituacaoAnalise.INCONSISTENTE).size();
	}
	
	public int totalPorAreaAvaliacaoInconsistencia(AreaAvaliacao area, ModeloAnaliseFicha modelo) {
		if (!mapaInconsistencia.containsKey(area))
			return 0;
		
		if (!mapaInconsistencia.get(area).containsKey(modelo.getId()))
			return 0;
		
		return getIdsFichaFromMapaInconsistencia(area, modelo, ESituacaoAnalise.INCONSISTENTE).size();
	}
	
	public String visualizaInconsistencia() {
		return VISUALIZACAO;
	}
	
	public List<SelectItem> getTiposAvaliacao(){
		List<TipoAvaliacao> tipos = tipoAvaliacaoDao.findAll();
		return ComboBoxUtil.toSelectItens(tipos, "id", "nmTipoAvaliacao");
	}
	
	public List<SelectItem> getSituacoesFicha(){
		return ComboBoxUtil.toSelectItens(tiposSituacao, "id", "descricao");
	}
	
	public List<SelectItem> getPeriodosAvaliacao() {
		List<PeriodoAvaliacao> periodos = periodoAvaliacaoDao.findPeriodoAvaliacao(tipoAvaliacao.getId(), TipoEtapa.AVALIACAO, 0);
		return ComboBoxUtil.toSelectItens(periodos, "id", "nmPeriodoAvaliacao");
	}
	
	public List<SelectItem> getAreasBasicas() {
		List<AreaConhecimento> areasBasicas = new ArrayList<AreaConhecimento>();
		try {
			if (checkArea && ValidatorUtil.isNotEmpty(area)) {
				areasBasicas = areaConhecimentoDao.findByField(AreaConhecimento.class, "areaAvaliacao.id", area.getId());
			} else {
				areasBasicas = areaConhecimentoDao.findAllProjetado();
			}
		} catch (DAOException e) {
			e.printStackTrace();
		}
		return ComboBoxUtil.toSelectItens(areasBasicas, "id", "nome");
	}
	
	public List<SelectItem> getModalidades() {
		return ComboBoxUtil.toSelectItens(getGenericDao().findAll(ProgramaModalidade.class), "id", "nome");
	}
	
	public List<AreaAvaliacao> getAreasAvaliacaoListagem(){
		if (checkArea && ValidatorUtil.isNotEmpty(area)) {
			for (AreaAvaliacao a : areasAvaliacao) {
				if (a.getId() == area.getId()) {
					area.setNome(a.getNome());
				}
			}
			
			return Arrays.asList(area);
		}
		
		if (exibirApenasAreasComAnalises) {
			List<AreaAvaliacao> areasRetorno = new ArrayList<AreaAvaliacao>();
			for (AreaAvaliacao a : areasAvaliacao) {
				if (mapaInconsistencia.containsKey(a)) {
					areasRetorno.add(a);
				}
			}
				
			return areasRetorno;
		}
		
		return areasAvaliacao;
	}
	
	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public List<AreaAvaliacao> getAreasAvaliacao() {
		return areasAvaliacao;
	}

	public void setAreasAvaliacao(List<AreaAvaliacao> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public TipoSituacaoFichaPreenchida getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacaoFichaPreenchida tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public boolean isCheckTipoSituacao() {
		return checkTipoSituacao;
	}

	public void setCheckTipoSituacao(boolean checkTipoSituacao) {
		this.checkTipoSituacao = checkTipoSituacao;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public Map<AreaAvaliacao, Map<Long, List<Map<Long,Long>>>> getMapaInconsistencia() {
		return mapaInconsistencia;
	}

	public void setMapaInconsistencia(Map<AreaAvaliacao, Map<Long, List<Map<Long,Long>>>> mapaInconsistencia) {
		this.mapaInconsistencia = mapaInconsistencia;
	}

	public void setModelos(List<ModeloAnaliseFicha> modelos) {
		this.modelos = modelos;
	}

	public List<ModeloAnaliseFicha> getModelos() {
		return modelos;
	}

	public AreaConhecimento getAreaBasica() {
		return areaBasica;
	}

	public void setAreaBasica(AreaConhecimento areaBasica) {
		this.areaBasica = areaBasica;
	}

	public boolean isCheckAreaBasica() {
		return checkAreaBasica;
	}

	public void setCheckAreaBasica(boolean checkAreaBasica) {
		this.checkAreaBasica = checkAreaBasica;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public boolean isExibirApenasAreasComAnalises() {
		return exibirApenasAreasComAnalises;
	}

	public void setExibirApenasAreasComAnalises(boolean exibirApenasAreasComAnalises) {
		this.exibirApenasAreasComAnalises = exibirApenasAreasComAnalises;
	}

	public Map<ModeloAnaliseFicha, Boolean> getCheckTiposAnalise() {
		return checkTiposAnalise;
	}

	public void setCheckTiposAnalise(Map<ModeloAnaliseFicha, Boolean> checkTiposAnalise) {
		this.checkTiposAnalise = checkTiposAnalise;
	}
	
}
