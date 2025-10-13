package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.ActionEvent;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.GrauAcademicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.GrupoGrauAcademico;
import br.gov.capes.corporativo.dominio.NivelAcademico;
import br.gov.capes.davi.DaviService;
import br.gov.capes.davi.modelo.ECategoriaAnalise;
import br.gov.capes.davi.modelo.TipoAnalise;
import br.gov.capes.sucupira.avaliacao.analise_ficha.dto.ResultadoAnaliseIaDto;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dao.AnaliseFichaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.TipoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

@SucupiraScoped
public class AcompanhamentoAnaliseFichaIaMBean extends AbstractSucupiraMBean{

	enum ESituacaoAnalise {
		ENVIADA,CONSISTENTE,INCONSISTENTE,TODAS
	}

	private static final String VISUALIZACAO = "/avaliacao/preenchimentoFichaAvaliacao/analiseIa/visualizacaoAnaliseIa.xhtml";

	private static final Logger LOG = LoggerFactory.getLogger(AcompanhamentoAnaliseFichaIaMBean.class);
	
	@Inject
	private TipoAvaliacaoDao tipoAvaliacaoDao;
	
	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Inject
	private AreaAvaliacaoDao areaAvaliacaoDao;
	
	@Inject
	private AreaConhecimentoDao areaConhecimentoDao;
	
	@Inject
	private GrauAcademicoDao grauAcademicoDao;
	
	@Inject
	private AnaliseFichaDao dao;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	@Inject
	private DaviService daviService;
	
	@Inject
	private ProcessamentoLoteAnaliseFichaMBean processamentoLote;
	
	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processadorSolicitacaoAnalise;
	
	private TipoAvaliacao tipoAvaliacao;
	
	private PeriodoAvaliacao periodo;
	
	private AreaAvaliacao area;
	
	private AreaConhecimento areaBasica;
	
	private TipoSituacaoFichaPreenchida tipoSituacao;
	
	private ProgramaModalidade modalidade;
	
	private List<AreaAvaliacao> areasAvaliacao;
	
	private List<TipoSituacaoFichaPreenchida> tiposSituacao;
	
	private List<TipoAnalise> tiposAnalise;
	
	private GrauAcademico nivel;
	
	private Boolean programaEmAssociacao;
	
	private Boolean emReconsideracao;
	
	private Integer prioridade;
	
	private OperadorComparacao operadorPrioridade;
	
	private Integer fichaSelecionada;
	
	private Map<String, Object> parametrizacao;
	
	private boolean alteraParametrizacao;
	
	private boolean checkPeriodo;
	private boolean checkArea;
	private boolean checkAreaBasica;
	private boolean checkTipoSituacao;
	private boolean checkModalidade;
	private boolean checkNivel;
	private boolean checkAssociacao;
	private boolean checkReconsideracao;
	private boolean checkPrioridade;
	private boolean exibirApenasAnalisesConcluidas;
	private boolean exibirApenasNaoLidas;
	
	private long tipoAvaliacaoId; 
	private long periodoId; 
	private long situacaoId;
	private long areaId;
	private long areaBasicaId;
	private long modalidadeId;
	private boolean apenasConcluidos;
	private boolean apenasNaoLidas;
	private long nivelId;
	private OperadorComparacao operadorPrioridadeConsulta;
	private Integer prioridadeConsulta;
	private Boolean emAssociacaoConsulta;
	private Boolean emReconsideracaoConsulta;
	private List<Long> tiposAnaliseConsulta;
	
	private boolean bloqueiaTipoAvaliacao = false;
	
	private boolean forcaAnalise = true;
	
	private List<ResultadoAnaliseIaDto> resultados;
	
	private DataModel<ResultadoAnaliseIaDto> resultadosList;
	
	@PostConstruct
	private void onInit() {
		LOG.info("INIT");
		checkPeriodo = 
		checkArea = 
		checkTipoSituacao =
		checkModalidade =
		checkAreaBasica =
		checkAssociacao =
		checkNivel =
		checkReconsideracao =
		checkPrioridade =
		exibirApenasAnalisesConcluidas = 
		exibirApenasNaoLidas = false;
		
		tipoAvaliacao = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		area = new AreaAvaliacao();
		areaBasica= new AreaConhecimento();
		tipoSituacao = new TipoSituacaoFichaPreenchida();
		modalidade = new ProgramaModalidade();
		nivel = new GrauAcademico();
		emReconsideracao = null;
		programaEmAssociacao = null;
		prioridade = 0;
		operadorPrioridade = OperadorComparacao.IGUAL;
		
		resultados = new ArrayList<ResultadoAnaliseIaDto>();
		resultadosList = new ListDataModel<>();
		
		alteraParametrizacao = false;
		parametrizacao = new HashMap<>();
		parametrizacao.put("opcao", "LLM_01");
		parametrizacao.put("temperatura", 0.5f);
		parametrizacao.put("topK", 40);
		parametrizacao.put("topP", 0.9f);
		fichaSelecionada = null;
		
		if (isExisteParametro("tipoAvaliacao")) {
			String tipo = getParameter("tipoAvaliacao");
			if (tipo.equalsIgnoreCase("programa")) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			} else if (tipo.equalsIgnoreCase("cursos_novos")) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
			} else if (tipo.equalsIgnoreCase("minter_dinter")) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
			}
		} else {
			if (getModuloObjAtual().isAvaliacaoProgramas()) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			} else if (getModuloObjAtual().isGestaoCursos()) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
			} else if (getModuloObjAtual().isGestaoMinterDinter()) {
				tipoAvaliacao = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
			}
		}
		
		if (ValidatorUtil.isNotEmpty(tipoAvaliacao)) {
			bloqueiaTipoAvaliacao = true;
		}
		
		areasAvaliacao = areaAvaliacaoDao.findAllAtivos();
		tiposSituacao = getGenericDao().findAll(TipoSituacaoFichaPreenchida.class);

		tiposAnalise = new ArrayList<>();
		try {
			List<ECategoriaAnalise> categoriasIA = Arrays.asList(ECategoriaAnalise.LLM,ECategoriaAnalise.RAG);
			List<TipoAnalise> tiposAnaliseService = daviService.getTiposAnalise();
			for (TipoAnalise tipo : tiposAnaliseService) {
				if (categoriasIA.contains(tipo.getCategoriaAnalise()))
					tiposAnalise.add(tipo);
			}
		} catch (NegocioException e) {
			LOG.error("Erro ao recuperar tipos de análise do DAVi-Analisador", e.getMessage());
			addMensagemErro("Erro ao recuperar tipos de análise do DAVi-Analisador");
		}
		
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		controladorPaginacao.iniciarConversacao();
		iniciarConversacao();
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
		
		if (checkNivel && ValidatorUtil.isEmpty(nivel)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Nível do curso");
		}
		
		if (checkAssociacao && ValidatorUtil.isEmpty(programaEmAssociacao)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Programa em associação");
		}
		
		if (checkReconsideracao && ValidatorUtil.isEmpty(emReconsideracao)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Em reconsideração");
		}
		
		if (checkPrioridade && prioridade == null) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Prioridade");
		}
		
		if (checkPrioridade && ValidatorUtil.isEmpty(operadorPrioridade)) {
			erros.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Operador da prioridade");
		}
		
		if (!erros.isEmpty()) {
			ListaMensagemUtil.addMensagens(erros);
			return null;
		}
		
		setPaginacao(new PaginacaoListagem(0));
		carregaDados();
		
		if (resultados.isEmpty())
			ListaMensagemUtil.addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	private void carregaDados() {
		
		tipoAvaliacaoId = tipoAvaliacao.getId(); 
		periodoId = checkPeriodo ? periodo.getId() : 0; 
		situacaoId = checkTipoSituacao ? tipoSituacao.getId() : 0;
		areaId = checkArea ? area.getId() : 0;
		areaBasicaId = checkAreaBasica ? areaBasica.getId() : 0;
		modalidadeId = checkModalidade ? modalidade.getId() : 0;
		apenasConcluidos = exibirApenasAnalisesConcluidas;
		apenasNaoLidas = exibirApenasNaoLidas;
		nivelId = checkNivel ? nivel.getId() : 0;
		prioridadeConsulta = checkPrioridade ? prioridade : null;
		operadorPrioridadeConsulta = checkPrioridade ? operadorPrioridade : null;
		
		emAssociacaoConsulta = checkAssociacao ? programaEmAssociacao : null;
		emReconsideracaoConsulta = checkReconsideracao ? emReconsideracao : null;
		tiposAnaliseConsulta = SucupiraUtil.getIdsObjetos(tiposAnalise, "id");
		
		carregaResultados();
		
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
	public void carregaResultados() {
		List<Long> idsTiposSituacoes = new ArrayList<Long>();
		if (situacaoId > 0) {
			idsTiposSituacoes.add(situacaoId);
		} else {
			idsTiposSituacoes = SucupiraUtil.getIdsObjetos(tiposSituacao);
		}
		
		resultados = dao.findAnaliseFichaIa(tipoAvaliacaoId, periodoId, areaId, idsTiposSituacoes, areaBasicaId, modalidadeId, nivelId, 
				emAssociacaoConsulta, emReconsideracaoConsulta, apenasConcluidos, apenasNaoLidas, operadorPrioridadeConsulta, 
				prioridadeConsulta, tiposAnaliseConsulta, controladorPaginacao.getPaginacao());
		
		resultadosList = new ListDataModel<>(resultados);
	}
	
	public void processarFichaComIa() {
		fichaSelecionada = resultadosList.getRowIndex();
		alteraParametrizacao = false;
	}
	
	public void enviaAnalise() throws NegocioException {
		
		if (fichaSelecionada != null && fichaSelecionada >= 0) {			
			resultadosList.setRowIndex(fichaSelecionada);
			ResultadoAnaliseIaDto data = resultadosList.getRowData();
			processadorSolicitacaoAnalise.solicitarAnaliseFichaComIa(data.getFicha(), alteraParametrizacao ? parametrizacao : null, forcaAnalise);

			data.setAnaliseConcluida(false);
			fichaSelecionada = null;
			alteraParametrizacao = false;
			addMensagemInformacao("A ficha foi enviada para análise.","msgListagemFichas");
		} else {
			addMensagemErro("Não foi possível identificar a ficha selecionada.","msgListagemFichas");
		}
		
	}
	
	public void analisarLote() throws NegocioException {
		
		if (tipoAvaliacaoId <= 0) {
			addMensagemAviso("É obrigatório selecionar um 'Tipo de Avaliação' para solicitar análise em lote","msgListagemFichas");
			return;
		}
		
		if (periodoId <= 0) {
			addMensagemAviso("É obrigatório selecionar um 'Período de Avaliação' para solicitar análise em lote","msgListagemFichas");
			return;
		}
		
		List<Long> idsTiposSituacoes = new ArrayList<Long>();
		if (situacaoId > 0) {
			idsTiposSituacoes.add(situacaoId);
		} else {
			idsTiposSituacoes = SucupiraUtil.getIdsObjetos(tiposSituacao);
		}
		
		List<ResultadoAnaliseIaDto> resultadoLote = dao.findAnaliseFichaIa(tipoAvaliacaoId, periodoId, areaId, idsTiposSituacoes, areaBasicaId, modalidadeId, nivelId, 
				emAssociacaoConsulta, emReconsideracaoConsulta, apenasConcluidos, apenasNaoLidas, operadorPrioridadeConsulta, 
				prioridadeConsulta, tiposAnaliseConsulta, null);
		
		if (resultadoLote == null || resultadoLote.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return;
		}
		
		boolean hasProcessando = false;
		List<AbstractFichaAvaliacao> fichas = new ArrayList<>();
		for (ResultadoAnaliseIaDto resultado : resultadoLote) {
			if (resultado.isAnaliseConcluida()) {				
				fichas.add(resultado.getFicha());
			} else {
				hasProcessando = true;
			}
		}
		
		final Map<String, Object> parametrizacaoFinal = alteraParametrizacao ? parametrizacao : null;
		try {
			processamentoLote.iniciaProcessamento(fichas, parametrizacaoFinal);
		} catch (NegocioException e) {
			addMensagemErroAjax(e.getMessage(), "msgListagemFichas");
			return;
		}
		
		addMensagemInformacao("Iniciado processo de solicitação de análise em lote","msgListagemFichas");
		if (hasProcessando) {
			addMensagemAviso("Algumas fichas selecionadas já estão em processo de análise e não foram reenviadas.","msgListagemFichas");
		}
	}
	
	public void atualizaListagem(ActionEvent e) {
		Iterator<ResultadoAnaliseIaDto> it = resultadosList.iterator();
		while(it.hasNext()) {
			ResultadoAnaliseIaDto r = it.next();
			if (processamentoLote.isFichaProcessada(r.getFicha())) {
				LOG.info("atualizaListagem - ficha: {}",r.getFicha().getId());
				r.setAnaliseConcluida(false);
			}
		}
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

			LOG.error("Erro ao recuperar Áreas Básicas", e.getMessage());
		}
		return ComboBoxUtil.toSelectItens(areasBasicas, "id", "nome");
	}
	
	public List<SelectItem> getModalidades() {
		return ComboBoxUtil.toSelectItens(getGenericDao().findAll(ProgramaModalidade.class), "id", "nome");
	}
	
	public List<SelectItem> getNiveis() {
		List<GrauAcademico> niveis;
		if (checkModalidade && ValidatorUtil.isNotEmpty(modalidade)) {
			niveis = grauAcademicoDao.findByModalidade(modalidade.getId());
		} else {
			niveis = grauAcademicoDao.findByNivelAcademicoGrupoGrau(NivelAcademico.POS_GRADUACAO, GrupoGrauAcademico.STRICTO_SENSU);
		}
		return ComboBoxUtil.toSelectItens(niveis, "id", "nome");
	}
	
	public Collection<SelectItem> getOperadoresComparacao(){
		return toSelectItens(Arrays.asList(OperadorComparacao.values()), "titulo");
	}
	
	public boolean isBloqueiaTipoAvaliacao() {
		return bloqueiaTipoAvaliacao;
	}
	
	public Map<String, Object> getParametrizacao() {
		return parametrizacao;
	}

	public void setParametrizacao(Map<String, Object> parametrizacao) {
		this.parametrizacao = parametrizacao;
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

	public boolean isExibirApenasAnalisesConcluidas() {
		return exibirApenasAnalisesConcluidas;
	}

	public void setExibirApenasAnalisesConcluidas(boolean exibirApenasAnalisesConcluidas) {
		this.exibirApenasAnalisesConcluidas = exibirApenasAnalisesConcluidas;
	}
	
	public List<ResultadoAnaliseIaDto> getResultados() {
		return resultados;
	}
	
	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public GrauAcademico getNivel() {
		return nivel;
	}

	public void setNivel(GrauAcademico nivel) {
		this.nivel = nivel;
	}

	public Boolean getEmReconsideracao() {
		return emReconsideracao;
	}

	public void setEmReconsideracao(Boolean emReconsideracao) {
		this.emReconsideracao = emReconsideracao;
	}

	public boolean isCheckNivel() {
		return checkNivel;
	}

	public void setCheckNivel(boolean checkNivel) {
		this.checkNivel = checkNivel;
	}

	public boolean isCheckAssociacao() {
		return checkAssociacao;
	}

	public void setCheckAssociacao(boolean checkAssociacao) {
		this.checkAssociacao = checkAssociacao;
	}

	public boolean isCheckReconsideracao() {
		return checkReconsideracao;
	}

	public void setCheckReconsideracao(boolean checkReconsideracao) {
		this.checkReconsideracao = checkReconsideracao;
	}

	public Boolean getProgramaEmAssociacao() {
		return programaEmAssociacao;
	}

	public void setProgramaEmAssociacao(Boolean programaEmAssociacao) {
		this.programaEmAssociacao = programaEmAssociacao;
	}

	public OperadorComparacao getOperadorPrioridade() {
		return operadorPrioridade;
	}

	public void setOperadorPrioridade(OperadorComparacao operadorPrioridade) {
		this.operadorPrioridade = operadorPrioridade;
	}

	public boolean isCheckPrioridade() {
		return checkPrioridade;
	}

	public void setCheckPrioridade(boolean checkPrioridade) {
		this.checkPrioridade = checkPrioridade;
	}
	
	public Integer getPrioridade() {
		return prioridade;
	}
	
	public void setPrioridade(Integer prioridade) {
		this.prioridade = prioridade;
	}

	public boolean isAlteraParametrizacao() {
		return alteraParametrizacao;
	}

	public void setAlteraParametrizacao(boolean alteraParametrizacao) {
		this.alteraParametrizacao = alteraParametrizacao;
	}

	public DataModel<ResultadoAnaliseIaDto> getResultadosList() {
		return resultadosList;
	}

	public boolean isExibirApenasNaoLidas() {
		return exibirApenasNaoLidas;
	}

	public void setExibirApenasNaoLidas(boolean exibirApenasNaoLidas) {
		this.exibirApenasNaoLidas = exibirApenasNaoLidas;
	}
	
}
