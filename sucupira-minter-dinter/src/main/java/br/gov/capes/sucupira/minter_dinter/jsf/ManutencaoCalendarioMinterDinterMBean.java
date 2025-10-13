package br.gov.capes.sucupira.minter_dinter.jsf;

import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.minter_dinter.dao.CalendarioMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.CalendarioMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorCalendarioMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

@Named
@ConversationScoped
public class ManutencaoCalendarioMinterDinterMBean extends SucupiraMBean<CalendarioMinterDinter> {

	private static final String TRANSACAO = "minterDinter_calendario_gerenciar";
	
	private static final String LISTAGEM = "/gestao_minter_dinter/calendarioMinterDinter/listarCalendarioMinterDinter";
	
	private static final String FORMULARIO = "/gestao_minter_dinter/calendarioMinterDinter/formCalendarioMinterDinter";
	
	private static final String VISUALIZAR = "/gestao_minter_dinter/calendarioMinterDinter/viewCalendarioMinterDinter";
	
	/** Variáveis usadas nos filtros da consulta do calendário minter/dinter */
	private boolean checkEvento, checkPeriodo, checkNome;
	private Date periodoInicio, periodoFim;
	private long idEvento;
	private String nome;
	private String horaInicio;
	private String horaFim;
	
	/** Dados usados para a consulta de calendários minter/dinter */
	private long idEventoConsulta;
	private String nomeConsulta;
	private Date inicioConsulta, fimConsulta;
	
	/** Lista de calendários resultado da consulta */
	private List<CalendarioMinterDinter> listaCalendarios;
	
	@EJB
	private ProcessadorCalendarioMinterDinter processador;
	
	@PostConstruct
	private void resetDadosListagem(){
		checkEvento = false;
		checkPeriodo = false;
		checkNome = false;
		
		nome = "";
		periodoInicio = null;
		periodoFim = null;
		idEvento = 0;
	}
	
	/**
	 * Ponto de entrada para a listagem dos calendários
	 * @return
	 */
	public String listagem(){
		checkTransacao(TRANSACAO);
		
		iniciarConversacao();
		
		resetDadosListagem();
		consultar();
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Valida os campos preenchidos para a consulta de calendários minter/dinter
	 * @return
	 */
	private boolean validarConsultar(){

		ListaMensagens lista = new ListaMensagens();
		
		if (checkEvento){
			ValidatorUtil.validateRequiredFiltroBusca(idEvento, "Evento", lista);
		}
		if (checkNome){
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome", lista);
		}
		if (checkPeriodo){
			if (ValidatorUtil.validaDatasNoPeriodoInformado(periodoInicio, periodoFim, "Período", lista)){
				if (periodoInicio != null){
					ValidatorUtil.validateCampoDate(periodoInicio, "Data Inicial do Período", lista);
				}
				if (periodoFim != null){
					ValidatorUtil.validateCampoDate(periodoFim, "Data Final do Período", lista);
				}
				if (periodoInicio != null && periodoFim != null){
					ValidatorUtil.validaOrdemTemporalDatas(periodoInicio, periodoFim, false, "Período", lista);
				}
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Consulta os calendários minter/dinter, passando os novos parâmetros
	 * @return
	 */
	public void consultar(){
		
		if(!validarConsultar()){
			return;
		}
		
		setVariaveisConsulta();
		setPaginacao(new PaginacaoListagem(1));

		carregarDadosListagem();
		
		if (listaCalendarios.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
	}

	/**
	 * Preenche as variáveis para a consulta dos calendários
	 */
	private void setVariaveisConsulta() {
		idEventoConsulta = 0;
		nomeConsulta = null;
		inicioConsulta = null;
		fimConsulta = null;
		
		if (checkEvento){
			idEventoConsulta = idEvento;
		}
		if (checkNome){
			nomeConsulta = nome;
		}
		if (checkPeriodo){
			if (periodoInicio != null){
				inicioConsulta = periodoInicio;
			}
			if (periodoFim != null){
				fimConsulta = periodoFim;
			}
		}
	}

	public void carregarDadosListagem(){
		listaCalendarios = getDao(CalendarioMinterDinterDao.class).findGeral(nomeConsulta,idEventoConsulta,inicioConsulta,fimConsulta,getPaginacao());
	}
	
	public String carregarDadosCadastro(){
		checkTransacao(TRANSACAO);
		
		obj = new CalendarioMinterDinter();
		obj.setEvento(new Evento());
		horaInicio = "00:00";
		horaFim = "23:59";
		
		iniciarConversacao();
		
		return redirect(FORMULARIO);
	}
	
	/**
	 * Valida o preenchimento dos dados do calendário
	 * @return
	 */
	private boolean validarCadastro(){
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Denominação do Calendário", lista);
		ValidatorUtil.validateRequired(obj.getEvento(), "Evento", lista);
		ValidatorUtil.validateCampoDate(obj.getDataInicial(), "Data Inicial", lista);
		ValidatorUtil.validateCampoDate(obj.getDataFinal(), "Data Final", lista);
		ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicial(), obj.getDataFinal(), false, "Período", lista);
		ValidatorUtil.validateCampoHoraMinuto("Hora Inicial", horaInicio, lista);
		ValidatorUtil.validateCampoHoraMinuto("Hora Final", horaFim, lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método que efetua o cadastro de um calendário evento
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, NegocioException{
		
		if (!validarCadastro()){
			return null;
		}
		
		boolean alterar = obj.getId() > 0;
		obj.setHoraInicial(CalendarUtil.setHoraMinutos(obj.getDataInicial(), horaInicio));
		obj.setHoraFinal(CalendarUtil.setHoraMinutos(obj.getDataFinal(), horaFim));
		
		processador.salvar(obj);

		addMensagemInformacao(alterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Calendário Minter/Dinter");
		
		finalizarConversacao();
		
		return listagem();
	}
	
	/**
	 * Método de entrada para alterar um calendário minter/dinter
	 * @param idCalendario
	 * @return
	 */
	public String carregarDadosAlteracao(long idCalendario){
		checkTransacao(TRANSACAO);

		obj = getGenericDao().findByPrimaryKey(CalendarioMinterDinter.class, idCalendario);
		obj.populaHoraCalendario();
		horaInicio = CalendarUtil.getHoraMinutos(obj.getHoraInicial());
		horaFim = CalendarUtil.getHoraMinutos(obj.getHoraFinal());
		
		iniciarConversacao();
		
		return redirect(FORMULARIO);
	}
	
	/**
	 * Carrega os dados para a visualização de um calendário minter/dinter
	 */
	public void visualizar(){
		
		long idCalendario = getParameterLong("calendario");
		
		getGenericDao().checkExitencia(CalendarioMinterDinter.class, idCalendario);
		
		objView = getDao(CalendarioMinterDinterDao.class).findByPrimaryKey(CalendarioMinterDinter.class, idCalendario);
	}
	
	/**
	 * Remove um calendário minter/dinter
	 * @param idCalendario
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String remover(long idCalendario) throws DAOException, NegocioException{
		
		checkTransacao(TRANSACAO);
		
		CalendarioMinterDinter calendario = getGenericDao().findByPrimaryKey(CalendarioMinterDinter.class, idCalendario);
		
		if(calendario != null){
			processador.remover(calendario);
		}
		
		addMensagemInformacao("Calendário Minter/Dinter removido com sucesso.");
		
		return listagem();
	}
	
	public String ativarDesativar(CalendarioMinterDinter calendario) throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		CalendarioMinterDinter calendarioAtivarDesativar = getGenericDao().findByPrimaryKey(calendario);
		if(calendarioAtivarDesativar != null){
			processador.ativarDesativar(calendarioAtivarDesativar);
			if (calendarioAtivarDesativar.getDataExclusao() != null){
				addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO,"O Calendário minter/dinter");
			}else{
				addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO,"O Calendário minter/dinter");
			}
		}
		
		return listagem();
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public List<SelectItem> getEventos(){
		return toSelectItens(getDao(EventoDao.class).findEventosSubmissaoMinterDinter(), "id", "denominacao");
	}
	
	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Date getPeriodoInicio() {
		return periodoInicio;
	}

	public void setPeriodoInicio(Date periodoInicio) {
		this.periodoInicio = periodoInicio;
	}

	public Date getPeriodoFim() {
		return periodoFim;
	}

	public void setPeriodoFim(Date periodoFim) {
		this.periodoFim = periodoFim;
	}

	public List<CalendarioMinterDinter> getListaCalendarios() {
		return listaCalendarios;
	}

	public void setListaCalendarios(List<CalendarioMinterDinter> listaCalendarios) {
		this.listaCalendarios = listaCalendarios;
	}

	public boolean isCheckEvento() {
		return checkEvento;
	}

	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}

	public String getHoraInicio() {
		return horaInicio;
	}

	public void setHoraInicio(String horaInicio) {
		this.horaInicio = horaInicio;
	}

	public String getHoraFim() {
		return horaFim;
	}

	public void setHoraFim(String horaFim) {
		this.horaFim = horaFim;
	}

}
