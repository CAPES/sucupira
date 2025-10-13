package br.gov.capes.sucupira.gestaoppg.jsf;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorCalendarioEvento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * ManagedBean responsável por controlar o fluxo da listagem do Calendário
 * de Solicitações
 * 
 * @author Anelisa Freitas
 *
 */
@Named("manutencaoCalendarioSolicitacoesMBean")
@SessionScoped
public class ManutencaoCalendarioSolicitacoesMBean extends SucupiraMBean<CalendarioEvento>{
	
	private final static String TRANSACAO_GERENCIAR = "gestaoppg_calendarioEventoSolicitacoes_gerenciar";
	
	private final static String TRANSACAO_LISTAR_VISUALIZAR = "gestaoPlanejamento_calendarioEvento_listarVisualizar";
	
	public final static String INDEX = "/gestaoppg/index";
	
	public final static String CADASTRO = "/gestaoppg/calendarioSolicitacoes/formCalendarioSolicitacoes";
	
	public final static String LISTAGEM = "/gestaoppg/calendarioSolicitacoes/listaCalendarioSolicitacoes";
	
	/** Associa a entidade ProcessadorCalendarioEvento a entidade 
	 * ManutencaoCalendarioSolicitacoesMBean */
	@EJB
	private ProcessadorCalendarioEvento processadorCalendarioEvento;
	
	@Inject
	CalendarioEventoDao calendarioEventoDao;
	
	/** Indica uma lista de Calendário de Eventos que serão realizados
	 * na consulta */
	private List<CalendarioEvento> calendariosEventos;
	
	private boolean checkDenominacao, checkPeriodo, checkEvento;
	
	/** Indica as consultas em relação a Denominação e de Evento */
	private String consultaDenominacao, consultaEvento;
	
	/** Indica as consultas em relação as Datas inicial e final */
	private Date consultaDataInicial, consultaDataFinal;

	/** Verifica alteração */
	private boolean alteracao;
	
	private long idEvento;
	
	private List<Long> eventos;
	private List<Long> eventosConsulta;
	
	public ManutencaoCalendarioSolicitacoesMBean(){
		init();
	}
	
	public void init(){
		obj = new CalendarioEvento();
		
		obj.setEvento(new Evento());
		
		consultaDenominacao = "";
		consultaEvento = "";
		checkDenominacao = false;
		checkEvento = false;
		checkPeriodo = false;
		
		consultaDataInicial = null;
		consultaDataFinal = null;
		
		idEvento = 0;
		eventos = new ArrayList<Long>();
		eventosConsulta = new ArrayList<Long>();
		
		alteracao = false;
		obj.setPublico(true);
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);

	}
	
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Indica o cadastro de Calendário de Eventos
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, ConfiguracaoAmbienteException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj.setDenominacao(obj.getDenominacao().trim());
		
		if(!validate())
			return null;
	
		Evento eventoAux = getDao(CalendarioEventoDao.class).findByPrimaryKey(Evento.class, obj.getEvento().getId());
		obj.setEvento(eventoAux);
		
		processadorCalendarioEvento.salvar(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Calendário de Eventos");
		
		finalizarOperacao();
		
		return irParaListar();
	}
	
	/**
	 * Método responsável pelo redirecionamento para listagem
	 * 
	 * @return
	 */
	public String irParaListar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		init();
		reset();
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por cancelar a alteração de calendário
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		consultar();
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pelas consultas de Calendário de Eventos em Solicitações de Mudança
	 * 
	 * @return
	 */
	public String consultarConsiderandoApenasSolicitacaoMudanca() {
		if (checkEvento)
			eventos.add(idEvento);
		else {
			eventos.add(Evento.MUDANCA_AREA_BASICA);
			eventos.add(Evento.MUDANCA_MODALIDADE);
		}
		
		consultar();
		
		return null;
	}
	
	/**
	 * Método responsável pela consulta de calendário de evento
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();

		if(!validateConsulta())
			return null;
		
		String denominacaoParaConsulta = "";
		Date dateInicialParaConsulta = null;
		Date dateFinalParaConsulta = null;
		eventosConsulta = new ArrayList<Long>();

		if(checkDenominacao)
			denominacaoParaConsulta = consultaDenominacao;
		
		if(checkEvento)
			eventosConsulta.add(obj.getEvento().getId());
		
		if(checkPeriodo){
			dateInicialParaConsulta = consultaDataInicial;
			dateFinalParaConsulta = consultaDataFinal;
		}
		
		if (ValidatorUtil.isNotEmpty(eventos))
			eventosConsulta.addAll(eventos);
		
		eventos = new ArrayList<Long>();
		
		calendariosEventos = calendarioEventoDao.consultaPorCampos(denominacaoParaConsulta, eventosConsulta, dateInicialParaConsulta, dateFinalParaConsulta, true, getPaginacao());
		
		if(calendariosEventos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		model = new ListDataModel<CalendarioEvento>(calendariosEventos);
		
		return null;
	}
	
	/**
	 * Método responsável pela visualização de Calendário de Evento
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idCalendarioEvento = getParameterLong("idCalendarioEvento");
		
		obj = getDao(CalendarioEventoDao.class).findByPrimaryKey(CalendarioEvento.class, idCalendarioEvento);
	
	}
	
	/**
	 * Método responsável pela remoção de Calendário de Eventos
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String remover() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj = model.getRowData();
		
		Date dataAtual = CalendarUtil.descartarHoras(new Date());
		if(obj.getDataFinal().before(dataAtual))
			addMensagemErro("O calendário não pode ser removido, pois ele já se encontra fechado.");
		else{
			processadorCalendarioEvento.remover(obj);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Calendário de Eventos");
		}
				
		return consultarConsiderandoApenasSolicitacaoMudanca();
	}
	
	public void reset(){
		calendariosEventos = new ArrayList<CalendarioEvento>();
		
		model = new ListDataModel<CalendarioEvento>(calendariosEventos);
	}
	
	public String preAlterar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		init();
		iniciarOperacao();
		setAlteracao(true);
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Edita o Calendário de Eventos
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String alterar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj.setDenominacao(obj.getDenominacao().trim());
		alteracao = true;
		if(!validate())
			return null;
		
		Evento eventoAux = getDao(CalendarioEventoDao.class).findByPrimaryKey(Evento.class, obj.getEvento().getId());
		obj.setEvento(eventoAux);
		
		processadorCalendarioEvento.alterar(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Calendário de Eventos");
		
		finalizarOperacao();
		
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela validação de consulta de calendário de eventos
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		boolean checkData = true;
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		sdf.setLenient(false);
		Date inicio = null;
		
		try {
			inicio = sdf.parse("02/01/1900");
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		if(checkDenominacao)
			ValidatorUtil.validateRequiredFiltroBusca(consultaDenominacao, "Calendário", lista);
		
		if(consultaDataInicial != null && consultaDataInicial.before(inicio)){
			checkData = false;
			consultaDataInicial = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
		}
		
		if(consultaDataFinal != null && consultaDataFinal.before(inicio)){
			checkData = false;
			consultaDataFinal = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
		}
		
		if(checkPeriodo && checkData){
			ValidatorUtil.validaDatasNoPeriodoInformado(consultaDataInicial, consultaDataFinal, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(consultaDataInicial, consultaDataFinal, true, "Período", lista);
		}
		
		if(checkEvento)
			ValidatorUtil.validateRequiredFiltroBusca(idEvento, "Evento", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Método responsável por validar o cadastro de calendário de eventos
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public boolean validate() throws DAOException, ConfiguracaoAmbienteException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Denominação do Calendário", lista);
		
		ValidatorUtil.validateRequired(obj.getEvento().getId(), "Evento", lista);
		
		ValidatorUtil.validateRequired(obj.getDataInicial(), "Data Inicial", lista);
		ValidatorUtil.validateRequired(obj.getDataFinal(), "Data Final", lista);

		
		if(obj.getDataInicial() != null && obj.getDataFinal() != null){
			
			ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicial(), obj.getDataFinal(), false, "Data Final", lista);
			
			if(getDao(CalendarioEventoDao.class).existeCalendario(obj.getDataInicial(), obj.getDataFinal(), obj.getEvento().getId(), obj.getId(),null)){
				if(isAlteracao()){			
					lista.addErro("Não é possível alterar o calendário deste evento, pois já existe um cadastrado dentro do período informado.");
				} else {
					lista.addErro("Não é possível cadastrar o calendário deste evento, pois já existe um cadastrado dentro do período informado.");
				}
			}
		}
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Cancela o cadastro de um calendário.
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return super.cancelar();
	}
	
	public Collection<SelectItem> getEventos() throws Exception{
		return toSelectItens(getDao(EventoDao.class).findAllAtivos(false, Evento.getEventosColetaAndPropostaCursoNovo()), "id", "denominacao");
	}
	
	public Collection<SelectItem> getEventoSolicitacaoMudanca() throws Exception {
		List<Long> idEventos = new ArrayList<Long>(){{add(Evento.MUDANCA_AREA_BASICA); add(Evento.MUDANCA_MODALIDADE);}};
		List<Evento> eventos = getGenericDao().findByField(Evento.class, "id", idEventos);
		
		return toSelectItens(eventos, "id", "denominacao");
	}

	public List<CalendarioEvento> getCalendariosEventos() {
		return calendariosEventos;
	}

	public void setCalendariosEventos(List<CalendarioEvento> calendariosEventos) {
		this.calendariosEventos = calendariosEventos;
	}

	public boolean isCheckDenominacao() {
		return checkDenominacao;
	}

	public void setCheckDenominacao(boolean checkDenominacao) {
		this.checkDenominacao = checkDenominacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckEvento() {
		return checkEvento;
	}

	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}

	public String getConsultaDenominacao() {
		return consultaDenominacao;
	}

	public void setConsultaDenominacao(String consultaDenominacao) {
		this.consultaDenominacao = consultaDenominacao;
	}

	public String getConsultaEvento() {
		return consultaEvento;
	}

	public void setConsultaEvento(String consultaEvento) {
		this.consultaEvento = consultaEvento;
	}

	public Date getConsultaDataInicial() {
		return consultaDataInicial;
	}

	public void setConsultaDataInicial(Date consultaDataInicial) {
		this.consultaDataInicial = consultaDataInicial;
	}

	public Date getConsultaDataFinal() {
		return consultaDataFinal;
	}

	public void setConsultaDataFinal(Date consultaDataFinal) {
		this.consultaDataFinal = consultaDataFinal;
	}

	public boolean isAlteracao() {
		return alteracao;
	}

	public void setAlteracao(boolean alteracao) {
		this.alteracao = alteracao;
	}

	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}
	
	
	
}
