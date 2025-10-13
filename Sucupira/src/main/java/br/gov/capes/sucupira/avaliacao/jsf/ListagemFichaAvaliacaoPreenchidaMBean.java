package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dto.FiltroFichaAvaliacaoPreenchimentoDTO;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class ListagemFichaAvaliacaoPreenchidaMBean extends AbstractMBean implements Serializable {

	private static final String LISTAGEM = "/avaliacao/preenchimentoFichaAvaliacao/listagemCursosNovos";
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 4603990472651198435L;

	/** Indica se a consulta é pelo número da proposta */
	private boolean checkNumeroProposta;
	
	/** Indica o filtro do número da proposta */
	private Long numeroProposta;
	
	/** Indica o filtro do ano da proposta */
	private Integer anoProposta;
			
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
	
	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;
	
	/** Armazena o programa utilizado na consulta */
	private Programa programa;
	
	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;
	
	/** Armazena a AreaAvaliacao utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	/** Indica o tipo da avaliação utilizado na consulta */
	private TipoAvaliacao tipo;
	
	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;
	
	/** Indica o tipo de situação da ficha utilizado na consulta */
	private TipoSituacaoFichaPreenchida situacaoFicha;
	
	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;
	
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	/** 
	 * Parametros utilizados nas consultas
	 * */
	private ArrayList<Long> idIesConsulta;
	private String nomeProgramaConsulta;
	private long idPeriodoConsulta;
	private long idEtapaConsulta;
	private long idModalidadeConsulta;
	private ArrayList<Long> idsSituacaoAvaliacaoConsulta;
	private ArrayList<Long> idsSituacaoFichaConsulta;
	private boolean naoPreenchidasConsulta;
	private long idConsultorConsulta;
	private long numPropostaConsulta;
	private long anoPropostaConsulta;
	private long idTipoConsulta;
	private List<Long> idsAreaConsulta;
	
	private List<AreaAvaliacao> areasConsultor;
	
	@Inject @Named
	private GenericDao genericDao;
	
	@Inject
	private FichaAvaliacaoDao fichaAvaliacaoDao;
	
	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Inject
	private EtapaAvaliacaoDao etapaAvaliacaoDao;
	
	@Inject
	private FichaAvaliacaoDao dao;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultadorFicha;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	public ListagemFichaAvaliacaoPreenchidaMBean() {
	}
	
	@PostConstruct
	private void init() throws NegocioException {

		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkArea = false;
		checkTipo = true;
		checkPeriodo = false;
		checkEtapa = false;
		checkSituacaoFicha = false;
		checkNumeroProposta = false;
		
		numeroProposta = null;
		anoProposta = null;
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		situacaoFicha = new TipoSituacaoFichaPreenchida();
		
		fichasAvaliacao = new ArrayList<>();
		
		areasConsultor = getAreasConsultor();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Responsável pelas consultas das fichas de avaliação
	 * 
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 * @throws Exception 
	 */
	public String consultar() throws NegocioException, DAOException{
	
		verificaAcessoPermitido();
		
		resetaFiltrosConsulta();
		
		if(!filtrosConsultaFichasAvaliacaoCursosNovos())
			return null;
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		try {
			carregarDadosListagem();
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao realizar a consulta de fichas de avaliação.", e);
		}
		
		if(fichasAvaliacao.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}

	public String cancelar() {
		return getModuloObjAtual().getPagina();
	}
	
	public String selecionar(AbstractFichaAvaliacao ficha) throws ConfiguracaoAmbienteException, Exception {
		
		return BeanUtil.getBean(PreenchimentoFichaAvaliacaoMBean.class).selecionar(ficha);
	}
	
	private void resetaFiltrosConsulta() {
		numPropostaConsulta = 0;
		anoPropostaConsulta = 0;
		idTipoConsulta = 0;
		idIesConsulta = new ArrayList<Long>();
		nomeProgramaConsulta = "";
		idsAreaConsulta = new ArrayList<Long>();
		idPeriodoConsulta = 0;
		idEtapaConsulta = 0;
		idModalidadeConsulta = 0;
		idsSituacaoFichaConsulta = new ArrayList<Long>();
		idConsultorConsulta = 0;
	}
	
	/**
	 * Responsável por realizar a consulta das fichas de avaliação de propostas de 
	 * novos cursos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean filtrosConsultaFichasAvaliacaoCursosNovos() throws DAOException{

		ListaMensagens lista = new ListaMensagens();
		
		if (checkNumeroProposta){
			ValidatorUtil.validateRequired(numeroProposta, "Número da Proposta", lista);
			ValidatorUtil.validateRequired(anoProposta, "Ano da Proposta", lista);
			numPropostaConsulta = numeroProposta;
			anoPropostaConsulta = anoProposta;
		}

		if(checkIes && ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista))
			idIesConsulta.add(ies.getId());
		
		if(checkPrograma && ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista))
			nomeProgramaConsulta = programa.getNome();
		
		if(checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista))
			idModalidadeConsulta = modalidade.getId();
		
		if(checkArea && ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista))
			idsAreaConsulta.add(areaAvaliacao.getId());
		
		if(checkTipo && ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista))
			idTipoConsulta = tipo.getId();
		
		if(checkPeriodo && ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista))
			idPeriodoConsulta = periodo.getId();
		
		if(checkEtapa && ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista))
			idEtapaConsulta = etapa.getId();
		
		if(checkSituacaoFicha && ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situacao da Ficha", lista)) {
						
			naoPreenchidasConsulta = (situacaoFicha.getId() == TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
			idsSituacaoFichaConsulta.add(situacaoFicha.getId());
		}
		
		if(!lista.isEmpty()){
			ListaMensagemUtil.addMensagens(lista);
			return false;
		}
		
		return true;
		
	}
	
	public void carregarDadosListagem() throws Exception {
		
		if (ValidatorUtil.isEmpty(idsAreaConsulta))
			idsAreaConsulta = SucupiraUtil.getIdsObjetos(areasConsultor,"id");
		
		if (ValidatorUtil.isEmpty(idsSituacaoFichaConsulta)){
			idsSituacaoFichaConsulta.addAll(SucupiraUtil.getIdsObjetos(getSituacaoPreenchimento()));
			naoPreenchidasConsulta = true;
		}
		
		idConsultorConsulta = infoUsuario.getUsuario().getConsultor().getId();
		
		FiltroFichaAvaliacaoPreenchimentoDTO filtro = new FiltroFichaAvaliacaoPreenchimentoDTO();
		filtro.setIdIes(idIesConsulta);
		filtro.setNomePrograma(nomeProgramaConsulta);
		filtro.setIdModalidade(idModalidadeConsulta);
		filtro.setIdsArea(idsAreaConsulta);
		filtro.setIdsAreaSubmissao(null);
		filtro.setIdTipo(idTipoConsulta);
		filtro.setIdPeriodo(idPeriodoConsulta);
		filtro.setIdEtapa(idEtapaConsulta);
		filtro.setIdPessoaCoord(null);
		filtro.setDisponivel(null);
		filtro.setPublicados(null);
		filtro.setIdsSituacaoPreenchimento(idsSituacaoFichaConsulta);
		filtro.setIdsSituacaoAvaliacao(idsSituacaoAvaliacaoConsulta);
		filtro.setIdConsultor(idConsultorConsulta);
		filtro.setTrazerNaoPreenchidas(naoPreenchidasConsulta);
		filtro.setConsiderarPeriodo(true);
		filtro.setNumProposta(numPropostaConsulta);
		filtro.setAnoProposta(anoPropostaConsulta);
		filtro.setPaginacao(controladorPaginacao.getPaginacao());
		
		fichasAvaliacao = dao.buscarFichasDeAvaliacaoParaPreenchimento(filtro);
		
	}
	
public long carregarQuantidadeDeFichasListagem() throws Exception {
		
		
		idConsultorConsulta = infoUsuario.getUsuario().getConsultor().getId();
		
		FiltroFichaAvaliacaoPreenchimentoDTO filtro = new FiltroFichaAvaliacaoPreenchimentoDTO();
		filtro.setIdIes(idIesConsulta);
		filtro.setNomePrograma(nomeProgramaConsulta);
		filtro.setIdModalidade(idModalidadeConsulta);
		filtro.setIdsArea(idsAreaConsulta);
		filtro.setIdsAreaSubmissao(null);
		filtro.setIdTipo(idTipoConsulta);
		filtro.setIdPeriodo(idPeriodoConsulta);
		filtro.setIdEtapa(idEtapaConsulta);
		filtro.setIdPessoaCoord(null);
		filtro.setDisponivel(null);
		filtro.setPublicados(null);
		filtro.setIdsSituacaoPreenchimento(idsSituacaoFichaConsulta);
		filtro.setIdsSituacaoAvaliacao(idsSituacaoAvaliacaoConsulta);
		filtro.setIdConsultor(idConsultorConsulta);
		filtro.setTrazerNaoPreenchidas(naoPreenchidasConsulta);
		filtro.setConsiderarPeriodo(true);
		filtro.setNumProposta(numPropostaConsulta);
		filtro.setAnoProposta(anoPropostaConsulta);
		filtro.setPaginacao(controladorPaginacao.getPaginacao());
		
		fichasAvaliacao = dao.buscarFichasDeAvaliacaoParaPreenchimento(filtro);
		return fichasAvaliacao.size();
		
	}
	/**
	 * Informa a quantidade de fichas de avaliação disponíveis
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public long getQtdFichasProposta() throws Exception{
		verificaAcessoPermitido();
		
		resetaFiltrosConsulta();
		
		if(!filtrosConsultaFichasAvaliacaoCursosNovos())
			return 0;
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		try {
			carregarDadosListagem();
			return fichasAvaliacao.size();
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao realizar a consulta de fichas de avaliação.", e);
		}	
	}
	
	private List<TipoSituacaoFichaPreenchida> getSituacaoPreenchimento(){
		List<TipoSituacaoFichaPreenchida> situacoesFicha = new ArrayList<>();
		
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.NAO_PREENCHIDA,TipoSituacaoFichaPreenchida.NAO_PREENCHIDA_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.EM_USO,TipoSituacaoFichaPreenchida.EM_USO_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE,TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE,TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE_DESC));
		
		return situacoesFicha;
	}
	
	private List<AreaAvaliacao> getAreasConsultor(){
		
		try {
			verificaAcessoPermitido();
			List<Long> situacoesAvaliacaoConsulta = new ArrayList<>();
			situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
			
			List<AreaAvaliacao> areasCombo = fichaAvaliacaoDao.areasAvaliacaoConsultorPropostaCursosNovosCombo(ies.getId(), programa.getNome(), modalidade.getId() , areaAvaliacao.getId(), 
					tipo.getId(), periodo.getId(), etapa.getId(), null, null, null, SucupiraUtil.getIdsObjetos(getSituacaoPreenchimento()), situacoesAvaliacaoConsulta ,  
					infoUsuario.getUsuario().getConsultor().getEventosSAE(), true, true, infoUsuario.getUsuario().getConsultor().getAreasAvaliacao() , 
					numeroProposta, anoProposta);
			
			return areasCombo;
		} catch (NegocioException e) {
			return new ArrayList<>();
		}
		
	}
	
	private Modulo getModuloObjAtual(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");

		return moduloAtual;
	}
	
	private void verificaAcessoPermitido() throws NegocioException {
		if (!infoUsuario.getUsuario().consultor() || !getModuloObjAtual().isPortalConsultor())
			throw new NegocioException("Área restrita apenas para consultores de área vinculados a avaliação de cursos novos.");
	}
	
	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return ComboBoxUtil.toSelectItens(areasConsultor, "id", "nome");
	}
	
	/**
	 * Recupera todas as modalidades existentes
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return ComboBoxUtil.toSelectItens(genericDao.findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}
	
	/**
	 * Responsável por popular a lista com os valores referentes aos tipos de situação 
	 * de fichas
	 * @return 
	 * @throws DAOException 
	 */
	public List<SelectItem> getSituacoesFicha() throws DAOException{
		return ComboBoxUtil.toSelectItens(getSituacaoPreenchimento(), "id", "descricao");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAvaliacao() throws Exception {
		return ComboBoxUtil.toSelectItens(genericDao.findAll(TipoAvaliacao.class, "nmTipoAvaliacao", "ASC"), "id", "nmTipoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return ComboBoxUtil.toSelectItens(periodoAvaliacaoDao.findPeriodoByTipoAvalTipoEtapaSubEtapa(getTipo().getId(), 0, SubtipoEtapa.ANALISE), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return ComboBoxUtil.toSelectItens(etapaAvaliacaoDao.findByTipoAvaliacaoSubtipoEtapa(getTipo().getId(), SubtipoEtapa.ANALISE, 0), "id", "nmEtapaAvaliacao");
	}
	
	public boolean isPortalConsultor(){
		Modulo moduloAtual = (Modulo) getCurrentSession().getAttribute("moduloAtual");
		
		return moduloAtual.isPortalConsultor();
	}

	public boolean isCheckNumeroProposta() {
		return checkNumeroProposta;
	}

	public void setCheckNumeroProposta(boolean checkNumeroProposta) {
		this.checkNumeroProposta = checkNumeroProposta;
	}

	public Long getNumeroProposta() {
		return numeroProposta;
	}

	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}

	public Integer getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(Integer anoProposta) {
		this.anoProposta = anoProposta;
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

	public TipoSituacaoFichaPreenchida getSituacaoFicha() {
		return situacaoFicha;
	}

	public void setSituacaoFicha(TipoSituacaoFichaPreenchida situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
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

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}
	
}
