package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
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
 * Bean responsável pelas consultas gerais referente ao calendário de evento
 * 
 * @author Jusabe Samuel
 *
 */

@Named("calendarioEventoMBean")
@SessionScoped
public class CalendarioEventoMBean extends SucupiraMBean<CalendarioEvento>{
	
	private final static String TRANSACAO_GERENCIAR = "gestaoPlanejamento.calendarioEvento.gerenciar";
	
	private final static String TRANSACAO_LISTAR_VISUALIZAR = "gestaoPlanejamento_calendarioEvento_listarVisualizar";
	
	public final static String INDEX = "/gestao_planejamento/index";
	
	public final static String CADASTRO = "/gestao_planejamento/calendarioEvento/formCalendarioEvento";
	
	public final static String LISTAGEM = "/gestao_planejamento/calendarioEvento/listaCalendarioEvento";
	
	/** Responsável pelas validações de regra referente ao calendário de evento */
	@EJB
	private ProcessadorCalendarioEvento processadorCalendarioEvento;
	
	/** Representa uma lista de calendário de eventos */
	private List<CalendarioEvento> calendariosEventos;
	
	private boolean checkDenominacao, checkPeriodo, checkEvento;
	
	/** Representa as consultas */
	private String consultaDenominacao, consultaEvento;
	
	/** Representa o período da consulta */
	private Date consultaDataInicial, consultaDataFinal;
	
	/**
	 * Construtor
	 */
	public CalendarioEventoMBean(){
		init();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void init(){
		obj = new CalendarioEvento();
		
		obj.setEvento(new Evento());
		
		obj.setHoraInicial(CalendarUtil.setHoraMinutosSegundos(new Date(),"00:00:00"));
		obj.setHoraFinal(CalendarUtil.setHoraMinutosSegundos(new Date(),"23:59:59"));
		
		consultaDenominacao = "";
		consultaEvento = "";
		checkDenominacao = false;
		checkEvento = false;
		checkPeriodo = false;
		
		consultaDataInicial = null;
		consultaDataFinal = null;
		
		obj.setPublico(true);
		
		setPaginacao(new PaginacaoListagem(1));
		
	}
	
	/**
	 * Método responsável por inicializar a operação de cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Método que seta a hora inicial e final nas datas inicial e final
	 */
	private void setarHoraCalendario(){
		
		if(ValidatorUtil.isNotEmpty(obj.getHoraInicial()) && ValidatorUtil.isNotEmpty(obj.getHoraFinal())){
				
			String horaMinutosInicio = CalendarUtil.getHoraMinutosSegundos(obj.getHoraInicial());
			String horaMinutosFinal = CalendarUtil.getHoraMinutosSegundos(obj.getHoraFinal());
				
			obj.setDataInicial(CalendarUtil.setHoraMinutosSegundos(obj.getDataInicial(), horaMinutosInicio));
			obj.setDataFinal(CalendarUtil.setHoraMinutosSegundos(obj.getDataFinal(), horaMinutosFinal));
				
		}else{
			obj.setDataInicial(CalendarUtil.setHoraMinutosSegundos(obj.getDataInicial(), "00:00:00"));
			obj.setDataFinal(CalendarUtil.setHoraMinutosSegundos(obj.getDataFinal(), "23:59:59"));
			
		}
		
		if(obj.getEvento().isColetaInformacao()){
			if(ValidatorUtil.isNotEmpty(obj.getHoraHomologacao())){
				String horaMinutosHomolog = CalendarUtil.getHoraMinutosSegundos(obj.getHoraHomologacao());
				obj.setDataFinalHomologacao(CalendarUtil.setHoraMinutosSegundos(obj.getDataFinalHomologacao(), horaMinutosHomolog));
			}else
				obj.setDataFinalHomologacao(CalendarUtil.setHoraMinutosSegundos(obj.getDataFinalHomologacao(), "23:59:59"));
		}else
			obj.setDataFinalHomologacao(null);
	}
	
	/**
	 * Método responsável pelo cadastro de evento 
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(!validate()) {
			return CADASTRO;
		}
		
		setarHoraCalendario();
		
		
		obj.setDenominacao(obj.getDenominacao().trim());	
		Evento eventoAux = getDao(CalendarioEventoDao.class).findByPrimaryKey(Evento.class, obj.getEvento().getId());
		obj.setEvento(eventoAux);
		
		processadorCalendarioEvento.salvar(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Calendário de Eventos");
		
		finalizarOperacao();
		
		return irParaListar();
	}
	
	/**
	 * Método responsável em redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String irParaListar() throws Exception{
		
		init();
		consultar();
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por cancelar uma alteração
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cancelarAlterar() throws Exception{
		reset();
		init();
		consultar();
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela consulta de calendário de evento
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultar() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		reset();

		if(!validateConsulta())
			return null;

		carregarDadosListagem();
		
		return null;
	}

	public void carregarDadosListagem() throws Exception{

		String denominacaoParaConsulta = "";
		List<Long> eventosParaConsulta = new ArrayList<Long>();
		Date dateInicialParaConsulta = null;
		Date dateFinalParaConsulta = null;

		if(checkDenominacao)
			denominacaoParaConsulta = consultaDenominacao;
		
		if(checkEvento)
			eventosParaConsulta.add(obj.getEvento().getId());
		
		if(checkPeriodo){
			dateInicialParaConsulta = consultaDataInicial;
			dateFinalParaConsulta = consultaDataFinal;
		}
		
		calendariosEventos = getDao(CalendarioEventoDao.class).consultaPorCampos(denominacaoParaConsulta, eventosParaConsulta, dateInicialParaConsulta, dateFinalParaConsulta, false, getPaginacao());
		
		if(calendariosEventos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		model = new ListDataModel<CalendarioEvento>(calendariosEventos);

	}
	
	
	/**
	 * Método responsável pela visualização de calendário de evento
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idCalendarioEvento = getParameterLong("idCalendarioEvento");
		
		obj = getDao(CalendarioEventoDao.class).findByPrimaryKey(CalendarioEvento.class, idCalendarioEvento);
	}
	
	/**
	 * Método responsável por remover o calendário de evento
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String remover() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj = model.getRowData();
		Date dataAtual = new Date();
		
		if (obj.getDataFinal().before(dataAtual)) {
			addMensagemErro("O calendário não pode ser removido, pois ele já se encontra fechado.");
			
		} else{
			processadorCalendarioEvento.remover(obj);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Calendário de Eventos");
		}	
				
		
		return consultar();
		
	}
	
	/**
	 * Método responsável por ativar/desativar calendário de evento
	 * 
	 * @param calendario
	 * @return
	 * @throws Exception 
	 */
	public String ativarDesativar(CalendarioEvento calendario) throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		//Se atualmente estiver desativado
		if(obj.getDataExclusao() != null) {
			if(getDao(CalendarioEventoDao.class).existeCalendario(obj.getDataInicial(), obj.getDataFinal(), obj.getEvento().getId(), obj.getId(), obj.getAnoBase()))
				addMensagemErro("Não é possível ativar este calendário, pois já existe um outro calendário ativo para o mesmo ano base e dentro do período deste.");
			
			//return null;
		}
		
		obj = calendario;
		
		Date dataAtual = new Date();
		if(dataAtual.before(obj.getDataInicial())){
			if(calendario.getDataExclusao() != null)
				calendario.setDataExclusao(null);
			else
				calendario.setDataExclusao(new Date());
			processadorCalendarioEvento.ativarDesativar(obj);
			
			if(ativoDesativo(obj))
				addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "O calendário");
			else
				addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "O calendário");
			
		} else if (obj.getDataFinal().before(dataAtual)) {
			addMensagemErro("O calendário não pode ser ativado/desativado, pois ele já se encontra fechado.");
		} else if ((dataAtual.after(obj.getDataInicial()) || dataAtual.equals(obj.getDataInicial()))&& dataAtual.before(obj.getDataFinal())){
			addMensagemErro("O calendário não pode ser desativado, pois ele está atualmente em uso.");
		}
		
		return consultar();
	}
	
	/**
	 * Indica se o calendário está ativo
	 * 
	 * @param calendario
	 * @return
	 */
	public boolean ativoDesativo(CalendarioEvento calendario){
		if(calendario.getDataExclusao() != null)
			return false;
		return true;
	}
	
	public void reset(){
		
		
		calendariosEventos = new ArrayList<CalendarioEvento>();
		model = new ListDataModel<CalendarioEvento>(calendariosEventos);
		
		
	}	
	
	/**
	 * Método responsável por inicializar a alteração de calendário de evento
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		init();
		iniciarOperacao();
		
		obj = model.getRowData();
		obj.populaHoraCalendario();
		
		Date dataAtual = new Date();
		
		if(obj.getDataFinal().before(dataAtual)){
			addMensagemErro("O calendário não pode ser alterado, pois ele encontra-se fechado.");
			return null;
		}
		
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
		
		setarHoraCalendario();
		
		if(!validate())
			return CADASTRO;
		
		
		
		Evento eventoAux = getDao(CalendarioEventoDao.class).findByPrimaryKey(Evento.class, obj.getEvento().getId());
		obj.setEvento(eventoAux);
				
		processadorCalendarioEvento.alterar(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Calendário de Eventos");
		
		finalizarOperacao();
		
		init();
		return LISTAGEM;
	}
	
	/**
	 * Verifica se é possível realizar a consulta
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkDenominacao)
			ValidatorUtil.validateRequiredFiltroBusca(consultaDenominacao, "Calendário", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(consultaDataInicial, consultaDataFinal, "Período", lista);
			if(consultaDataInicial != null && consultaDataFinal != null)
				ValidatorUtil.validaOrdemTemporalDatas(consultaDataInicial, consultaDataFinal, false, "Período", lista);			
		}
		
		if(checkEvento)
			ValidatorUtil.validateRequiredFiltroBusca(obj.getEvento().getId(), "Evento", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public boolean validate() throws DAOException, ConfiguracaoAmbienteException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Denominação do Calendário", lista);
		
		ValidatorUtil.validateRequired(obj.getEvento().getId(), "Evento", lista);
		
		ValidatorUtil.validateRequired(obj.getAnoBase(), "Ano Base", lista);
		
		if (ValidatorUtil.isEmpty(obj.getDataInicial()))
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
		
		if (ValidatorUtil.isEmpty(obj.getDataFinal()))
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
		
		if (ValidatorUtil.isEmpty(obj.getHoraInicial()))
			lista.addErro(MensagensArquitetura.HORA_OBRIGATORIA_INVALIDA, "Hora Inicial");
			
		if (ValidatorUtil.isEmpty(obj.getHoraFinal()))
			lista.addErro(MensagensArquitetura.HORA_OBRIGATORIA_INVALIDA, "Hora Final");

		ValidatorUtil.validaDataAnteriorDataAtual(obj.getDataFinal(), "Data Final", lista);
		
		if(obj.getEvento().isColetaInformacao())
			ValidatorUtil.validateRequiredData(obj.getDataFinalHomologacao(), "Data Final para Homologação", lista);
		
		if(obj.getDataInicial() != null && obj.getDataFinal() != null){
			
			if(obj.getDataInicial().after(obj.getDataFinal())) {
				lista.addErro("Data final deve ser posterior à data inicial."); 
			}

			Integer anoBase = null;
			if(obj.getEvento()!= null && (obj.getEvento().isColetaInformacao() || obj.getEvento().isQualis())) {
				anoBase = obj.getAnoBase();
			}
			
			if (getDao(CalendarioEventoDao.class).existeCalendario(obj.getDataInicial(), obj.getDataFinal(), obj.getEvento().getId(), obj.getId(), anoBase))
				lista.addErro("Não é possível cadastrar o calendário deste evento, pois já existe um cadastrado dentro do período informado.");
			
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Cancela o cadastro de um calendário
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return super.cancelar();
	}
	
	/**
	 * Recupera os eventos ativos
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws Exception{
		return toSelectItens(getDao(EventoDao.class).findAllAtivos(true, Evento.getEventosBase()), "id", "denominacao");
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
}
