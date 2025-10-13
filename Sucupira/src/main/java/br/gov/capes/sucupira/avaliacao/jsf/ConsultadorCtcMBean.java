package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreencMetadadoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.TipoSituacaoFichaPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.ParecerCtcHelper;
import br.gov.capes.sucupira.avaliacao.helper.ParecerDto;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar uma consulta geral das fichas de avaliações.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ConsultadorCtcMBean extends AbstractPreenchimentoFichaMBean{
	
	private static final long serialVersionUID = -5541204245778834640L;

	private final static String LISTAGEM_CTC = "/avaliacao/homologacaoCtc/consultaCtc";
	
	private final static String VISUALIZAR_CTC = "/avaliacao/homologacaoCtc/viewPreenchimentoFichaCtc";
	
	/** Responsável pelas validações de regra de negócio referente ao preenchimento de ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processador;
	
	/** Responsável pelas consultas referentes a ficha de avaliação de cursos novos*/
	@Inject
	private FichaAvaliacaoPropostaDao dao;
	
	/** Responsável pelas consultas referentes a ficha de avaliação de programas*/
	@Inject
	private FichaAvaliacaoProgramaDao daoFichaPrograma;
	
	/** Representa o consultador de ficha */
	private ConsultadorPreenchimentoFicha consultador;
	
	/** Indica se a consulta é pela ficha de avaliação */
	private boolean checkFicha;
	
	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;
	
	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;
	
	/** Indica se a consulta é pela modalidade do programa */
	private boolean checkModalidade;
	
	/** Indica se a consulta é pela área de avaliação */
	private boolean checkArea;
	
	/** Indica se a consulta é pelo tipo da avaliação */
	private boolean checkTipo;
	
	/** Indica se a consulta é pelo período da avaliação */
	private boolean checkPeriodo;
	
	/** Indica se a consulta é pela etapa de avaliação */
	private boolean checkEtapa;
	
	/**Indica se a consulta é pela situação da ficha de avaliação */
	private boolean checkSituacaoFicha;

	/**Indica se a consulta é pelo número/ano da proposta */
	private boolean checkNumProposta;
	
	/** Indica uma ficha de avaliação */
	private String fichaAvaliacao;
	
	/** Indica o número da proposta */
	private long numeroProposta;
	
	/** Indica o ano da proposta */
	private long anoProposta;
	
	/** Indica o número da proposta */
	private long numeroPropostaConsulta;
	
	/** Indica o ano da proposta */
	private long anoPropostaConsulta;
	
	/** Armazena a instituição de ensino utilizada na consulta. */
	private InstituicaoEnsino ies;
	
	/** Armazena o programa utilizado na consulta. */
	private Programa programa;
	
	/** Indica a modalidade do programa utilizada na consulta. */
	private ProgramaModalidade modalidade;
	
	/** Armazena a AreaAvaliacao utilizada na consulta. */
	private AreaAvaliacao areaAvaliacao;
	
	/** Indica o tipo da avaliação utilizado na consulta. */
	private TipoAvaliacao tipo;
	
	/** Indica o período da avaliação utilizado na consulta. */
	private PeriodoAvaliacao periodo;
	
	/** Indica a etapa da avaliação utilizada na consulta. */
	private EtapaAvaliacao etapa;
	
	/** Indica a situação do objeto de avaliação*/
	private long situacao;
	
	/** Indica às fichas de avaliações recuperadas na consulta. */
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	/** Indica a descrição da operação realizada pelo consultador. */
	private String descricaoListagem;
	
	/** Indica a descrição da operação realizada pelo consultador. */
	private String descricao;
	
	/** Exibe asituação */
	private boolean exibirSituacao;
	
	/** Indica se o campo de consulta para o tipo de avaliação será desabilitado. */
	private boolean disabledTipo;
	
	/** Indica se o campo de consulta para área de avaliação será desabilitado. */
	private boolean disabledArea;
	
	/** Indica a homologação */
	private boolean homologar;
	
	/** Indica a consulta */
	private boolean consultar;
	
	/** Indica se o consultador esta sendo usado apenas para listagem de fichas pendente homologação do CTC e já homologadas*/
	private boolean listagemCTC;
	
	/** Indica se o filtro irá mostrar todas as áreas como opção ou não */
	private boolean mostrarTodasAreas;
	
	private boolean diligencia;
	
	private boolean exibirPaginacao;
	
	private String nomeFicha = null;
	private long idIes = 0;
	private String nomePrograma = null;
	private long idModalidade = 0;
	private long idArea = 0;
	private long idTipo = 0;
	private long idPeriodo = 0;
	private long idEtapa = 0;
	private long idConsultor = 0;
	
	private FichaAvaliacaoProposta informacoesFichaProposta;
	
	/**
	 * Construtor padrão
	 */
	public ConsultadorCtcMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		checkFicha = false;
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkArea = false;
		checkTipo = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkSituacaoFicha = false;
		checkNumProposta = false;
		disabledTipo = false;
		disabledArea = false;
		mostrarTodasAreas = false;
		
		fichaAvaliacao = new String();
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		tipo = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		situacao = 0;
		numeroProposta = 0;
		anoProposta = 0;
		resetFiltrosBusca();
		exibirSituacao = false;
		exibirPaginacao = false;
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		consultar = false;
		descricaoListagem = new String();
		
		setDefaultVisualizacao();
		
		listagemCTC = false;
		
		informacoesFichaProposta = new FichaAvaliacaoProposta();
	}
	
	private void resetFiltrosBusca(){
		nomeFicha = null;
		idIes = 0;
		nomePrograma = null;
		idModalidade = 0;
		idArea = 0;
		idTipo = 0;
		idPeriodo = 0;
		idEtapa = 0;
		idConsultor = 0;
		numeroPropostaConsulta = 0;
		anoPropostaConsulta = 0;
		
		exibirPaginacao = true;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	public void setDefaultVisualizacao(){
		homologar = false;
		descricao = "Visualização do Preenchimento da Ficha de Avaliação";
	}
	
	public void setDefaultHomologacao(){
		homologar = true;
		descricao = "Análise de Mérito do CTC";
	}
	
	@Override
	protected String visualizar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		checkTransacao("cursosNovos_fichaAvaliacao_visualizar");
		
		carregaDadosFichaAreaAvaliacao(abstractFicha);
		
		obj.getPreenchimentoFicha().setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setConteudoMetadados(getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setHistorico(getDao(FichaAvaliacaoPreenchidaDao.class).findHistorico(obj.getPreenchimentoFicha().getId()));
		
		if (obj.getPreenchimentoFicha().getId() != 0) {
			obj.getPreenchimentoFicha().setDiligenciasAvaliacao(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, null));
			obj.getPreenchimentoFicha().setDiligenciasCTC(getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE, null));
		}
		
		if (ParecerCtcHelper.isConjuntoPareceres(obj.getPreenchimentoFicha().getJustificativaCtc())){
			List<ParecerDto> pareceres = ParecerCtcHelper.parseObjeto(obj.getPreenchimentoFicha().getJustificativaCtc());
			for (ParecerDto parecer : pareceres){
				if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PRIMEIRO_PARECER)
					obj.getPreenchimentoFicha().setParecerPrimeiroRelator(parecer);
				else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_SEGUNDO_PARECER)
					obj.getPreenchimentoFicha().setParecerSegundoRelator(parecer);
				else if (parecer.getOrdem() == ParecerCtcHelper.ORDEM_PARECER_FINAL)
					obj.getPreenchimentoFicha().setJustificativaCtc(parecer.getTexto());
			}
			
		}
		
		for (FichaAvaliacaoPreencMetadado c : obj.getPreenchimentoFicha().getConteudoMetadados()) {
			if(c.getDetalhe().isInHabilitaConteudo()) {
				String conteudo = c.getConteudo();
				if (ValidatorUtil.isEmpty(c.getDetalhe().getDescricao())) {
					if (ValidatorUtil.isNotEmpty(conteudo)) {
						if ("Sim".equalsIgnoreCase(conteudo))
							c.getDetalhe().setInRespostaSim(true);
						else
							c.getDetalhe().setInRespostaSim(false);
					}
				} else {
					if (ValidatorUtil.isNotEmpty(conteudo)) {
						c.getDetalhe().setInRespostaSim(true);
					}
				}
			}
		}
		
		setDefaultVisualizacao();
		
		return redirect(VISUALIZAR_CTC);
	}
	
	/**
	 * Responsável por selecionar uma ficha de avaliação para iniciar se preenchimento.
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		try {
			processador.verificaPermissaoPreenchimentoCTC(abstractFicha);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return consultar();
		}
		
		consultar = false;
		
		if (abstractFicha.isAvaliacaoPrograma()) {
			informacoesFichaProposta = getDao(FichaAvaliacaoPropostaDao.class).findByIdPrograma(abstractFicha.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(informacoesFichaProposta))
				informacoesFichaProposta.setProposta(getGenericDao().findByPrimaryKey(PropostaPrograma.class, informacoesFichaProposta.getProposta().getId()));
		}
		
		return consultador.selecionar(abstractFicha);
	}
	
	/**
	 * Responsável por redirecionar para a página da listagem
	 * 
	 * @return
	 */
	public String voltarListagem(){
		consultar = false;
		return redirect(LISTAGEM_CTC);
	}
	
	/**
	 * Responsável pelas consultas das fichas de avaliação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultar() throws Exception{
		consultar = false;
		resetFiltrosBusca();
		if(obj instanceof FichaAvaliacaoProposta)
			return consultarFichasAvaliacaoCursosNovos();
		else if(obj instanceof FichaAvaliacaoPrograma)
			return consultarFichasAvaliacaoProgramas();
		else
			return null;
	}
	
	/**
	 * Responsável por realizar a consultar das fichas de avaliação de propostas de novos cursos.
	 * 
	 * @return
	 * @throws Exception 
	 */
	private String consultarFichasAvaliacaoCursosNovos() throws Exception{
		
		ListaMensagens lista = new ListaMensagens();
		
		if (checkNumProposta){
			if (ValidatorUtil.isNotEmpty(numeroProposta))
				numeroPropostaConsulta = numeroProposta;	
			if (ValidatorUtil.isNotEmpty(anoProposta))
				anoPropostaConsulta = anoProposta;
			
			if (ValidatorUtil.isEmpty(numeroProposta) && ValidatorUtil.isEmpty(anoProposta))
				ValidatorUtil.validateRequiredFiltroBusca(numeroProposta, "Número/Ano", lista);
		}
		
		if(checkFicha) {
			ValidatorUtil.validateRequiredFiltroBusca(fichaAvaliacao, "Ficha de Avaliação", lista);
			nomeFicha = fichaAvaliacao;
		}
		
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nomePrograma = programa.getNome();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade.getId();
		}
		
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idArea = areaAvaliacao.getId();
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
			idTipo = tipo.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodo = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapa = etapa.getId();
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return LISTAGEM_CTC;
		}
		
		idConsultor = getUsuarioLogado().getConsultorCtc().getId();
		
		carregarDadosListagem();
	    
		if(fichasAvaliacao.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM_CTC);
	}
	
	/**
	 * Responsável por realizar a consultar das fichas de avaliação de programas
	 * 
	 * @return
	 * @throws Exception 
	 */
	private String consultarFichasAvaliacaoProgramas() throws Exception{
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkFicha) {
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Ficha de Avaliação", lista);
			nomeFicha = fichaAvaliacao;
		}
		
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nomePrograma = programa.getNome();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade.getId();
		}
		
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idArea = areaAvaliacao.getId();
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
			idTipo = tipo.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodo = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapa = etapa.getId();
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return LISTAGEM_CTC;
		}
		
		idConsultor = getUsuarioLogado().getConsultorCtc().getId();
		
		carregarDadosListagem();
		
		if(fichasAvaliacao.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM_CTC);
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		if (isAvaliacaoCursosNovos())
			fichasAvaliacao = dao.findGeralCtc(anoPropostaConsulta, numeroPropostaConsulta, nomeFicha, idIes, nomePrograma, idModalidade, idArea, idTipo, idPeriodo, idEtapa, idConsultor, listagemCTC, getPaginacao());
		else if (isAvaliacaoPrograma())
			fichasAvaliacao = daoFichaPrograma.findGeralCTC(idIes, nomePrograma, idModalidade, idPeriodo, 0, idConsultor, idEtapa, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, 
					TipoSituacaoAvaliacaoPrograma.PENDENTE_HOMOLOGACAO_CTC, idArea, true, !listagemCTC, getPaginacao());
	}
	
	/**
	 * Recupera todas as modalidades existentes
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		
		if(getUsuarioLogado().consultorCtc() && getModuloAtual() == Modulo.PORTAL_CTC && !listagemCTC) {
			Collections.sort(getUsuarioLogado().getConsultorCtc().getAreasRelator(), new Comparator<AreaAvaliacao>() {
				@Override
				public int compare(AreaAvaliacao o1, AreaAvaliacao o2) {
					return o1.getNome().compareTo(o2.getNome());
				}
			});
			return toSelectItens(getUsuarioLogado().getConsultorCtc().getAreasRelator(), "id", "nome");
		}
		
		if(getUsuarioLogado().consultorCtc() && getModuloAtual() == Modulo.PORTAL_CTC && listagemCTC) {
			Collections.sort(getUsuarioLogado().getConsultorCtc().getAreasAvaliacao(), new Comparator<AreaAvaliacao>() {
				@Override
				public int compare(AreaAvaliacao o1, AreaAvaliacao o2) {
					return o1.getNome().compareTo(o2.getNome());
				}
			});
			return toSelectItens(getUsuarioLogado().getConsultorCtc().getAreasAvaliacao(), "id", "nome");
		}
		
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class, "nmTipoAvaliacao", "ASC"), "id", "nmTipoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(PeriodoAvaliacao.class, "nmPeriodoAvaliacao", "ASC"), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação.
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(EtapaAvaliacao.class, "nmEtapaAvaliacao", "ASC"), "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar as situações das fichas preenchidas dependendo do módulo.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSituacoesFichas() throws DAOException{		 
		 return toSelectItens(getDao(TipoSituacaoFichaPreenchidaDao.class).findTipoSituacaoByModulo(isModuloGestaoCursosNovos()), "id", "descricao");
	}
	
	/**
	 * Responsável em verificar se é um curso novo em avaliação
	 * 
	 */
	public boolean isAvaliacaoCursosNovos(){
		return obj instanceof FichaAvaliacaoProposta;
	}
	
	/**
	 * Verifica se é um prograna em avaliação
	 * 
	 * @return
	 */
	public boolean isAvaliacaoProgramas(){
		return obj instanceof FichaAvaliacaoPrograma;
	}
	
	/**
	 * Veerifica se é uma proposta Minter/Dinter em ficha de avaliação
	 * 
	 */
	public boolean isAvaliacaoMinterDinter(){
		return obj instanceof FichaAvaliacaoMinterDinter;
	}
	
	/**
	 * Retorna os anos que os cursos do programa avaliado receberam conceitos
	 * obs.: utilizar apenas quando na avaliação de programa
	 * 
	 * @return
	 */
	public List<Integer> getAnosCursoConceito(){
		List<Integer> anos = new ArrayList<Integer>();
		if(ValidatorUtil.isNotEmpty(getFichaPrograma().getPrograma().getCursos())){
			for (Curso c : getFichaPrograma().getPrograma().getCursos())
				if (ValidatorUtil.isNotEmpty(c.getAnoConceito())){
					for (Entry<Integer,CursoConceito> par : c.getAnoConceito().entrySet())
						if (!anos.contains(par.getKey()))
							anos.add(par.getKey());
				}
		}
		Collections.sort(anos);
		return anos;
	}

	public boolean isCheckFicha() {
		return checkFicha;
	}

	public void setCheckFicha(boolean checkFicha) {
		this.checkFicha = checkFicha;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public boolean isCheckSituacaoFicha() {
		return checkSituacaoFicha;
	}

	public void setCheckSituacaoFicha(boolean checkSituacaoFicha) {
		this.checkSituacaoFicha = checkSituacaoFicha;
	}

	public String getFichaAvaliacao() {
		return fichaAvaliacao;
	}

	public void setFichaAvaliacao(String fichaAvaliacao) {
		this.fichaAvaliacao = fichaAvaliacao;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public List<AbstractFichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<AbstractFichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
	}

	public ConsultadorPreenchimentoFicha getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorPreenchimentoFicha consultador) {
		this.consultador = consultador;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}

	public boolean isExibirSituacao() {
		return exibirSituacao;
	}

	public void setExibirSituacao(boolean exibirSituacao) {
		this.exibirSituacao = exibirSituacao;
	}

	public boolean isDisabledTipo() {
		return disabledTipo;
	}

	public void setDisabledTipo(boolean disabledTipo) {
		this.disabledTipo = disabledTipo;
	}

	public boolean isDisabledArea() {
		return disabledArea;
	}

	public void setDisabledArea(boolean disabledArea) {
		this.disabledArea = disabledArea;
	}

	public boolean isHomologar() {
		return homologar;
	}

	public void setHomologar(boolean homologar) {
		this.homologar = homologar;
	}

	public boolean isConsultar() {
		return consultar;
	}

	public void setConsultar(boolean consultar) {
		this.consultar = consultar;
	}

	public boolean isListagemCTC() {
		return listagemCTC;
	}

	public void setListagemCTC(boolean listagemCTC) {
		this.listagemCTC = listagemCTC;
	}

	public String getDescricaoListagem() {
		return descricaoListagem;
	}

	public void setDescricaoListagem(String descricaoListagem) {
		this.descricaoListagem = descricaoListagem;
	}

	public boolean isMostrarTodasAreas() {
		return mostrarTodasAreas;
	}

	public void setMostrarTodasAreas(boolean mostrarTodasAreas) {
		this.mostrarTodasAreas = mostrarTodasAreas;
	}

	public FichaAvaliacaoProposta getInformacoesFichaProposta() {
		return informacoesFichaProposta;
	}

	public void setInformacoesFichaProposta(FichaAvaliacaoProposta informacoesFichaProposta) {
		this.informacoesFichaProposta = informacoesFichaProposta;
	}
	
	public boolean isCheckNumProposta() {
		return checkNumProposta;
	}

	public void setCheckNumProposta(boolean checkNumProposta) {
		this.checkNumProposta = checkNumProposta;
	}

	public long getNumeroProposta() {
		return numeroProposta;
	}

	public void setNumeroProposta(long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}

	public long getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(long anoProposta) {
		this.anoProposta = anoProposta;
	}

	public long getNumeroPropostaConsulta() {
		return numeroPropostaConsulta;
	}

	public void setNumeroPropostaConsulta(long numeroPropostaConsulta) {
		this.numeroPropostaConsulta = numeroPropostaConsulta;
	}

	public long getAnoPropostaConsulta() {
		return anoPropostaConsulta;
	}

	public void setAnoPropostaConsulta(long anoPropostaConsulta) {
		this.anoPropostaConsulta = anoPropostaConsulta;
	}

	public boolean isDiligencia() {
		return diligencia;
	}

	public void setDiligencia(boolean diligencia) {
		this.diligencia = diligencia;
	}

	public boolean isExibirPaginacao() {
		return exibirPaginacao;
	}

	public void setExibirPaginacao(boolean exibirPaginacao) {
		this.exibirPaginacao = exibirPaginacao;
	}
}