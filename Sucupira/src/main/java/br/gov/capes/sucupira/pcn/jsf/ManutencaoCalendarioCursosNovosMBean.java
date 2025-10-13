package br.gov.capes.sucupira.pcn.jsf;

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
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorCalendarioCursosNovos;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * Responsável pela manutenção de calendários para submissão de proposta de cursos novos.
 * 
 * @author taeko
 *
 */

@Named
@ConversationScoped
public class ManutencaoCalendarioCursosNovosMBean extends SucupiraMBean<CalendarioCursosNovos> {

	private static final String TRANSACAO = "cursosNovos_calendarioEventos_gerenciar";
	
	private static final String LISTAGEM = "/cursos_novos/calendario/listarCalendarioCursosNovos";
	
	private static final String FORMULARIO = "/cursos_novos/calendario/formCalendarioCursosNovos";
	
	private static final String VISUALIZAR = "/cursos_novos/calendario/viewCalendarioCursosNovos";
	
	@EJB
	private ProcessadorCalendarioCursosNovos processador;
	
	/** Variáveis usadas nos filtros da consulta do calendário de cursos novos */
	private boolean checkEvento, checkPeriodo, checkNome;
	private Date periodoInicio, periodoFim;
	private long idEvento;
	private String nome;

	/** Dados usados para a consulta de calendários de cursos novos */
	private long idEventoConsulta;
	private String nomeConsulta;
	private Date inicioConsulta, fimConsulta;

	private List<CalendarioCursosNovos> listaCalendarios;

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
	 * Valida os campos preenchidos para a consulta de calendários de cursos novos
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
	 * Consulta os calendários de cursos novos, passando os novos parâmetros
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
		listaCalendarios = getDao(CalendarioCursosNovosDao.class).findGeral(nomeConsulta,idEventoConsulta,inicioConsulta,fimConsulta,getPaginacao());
	}
	
	public String carregarDadosCadastro(){
		checkTransacao(TRANSACAO);
		
		obj = new CalendarioCursosNovos();
		obj.setEvento(new Evento());
		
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
		
		processador.salvar(obj);

		addMensagemInformacao(alterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Calendário de cursos novos");
		
		finalizarConversacao();
		
		return listagem();
	}
	
	/**
	 * Método de entrada para alterar um calendário de cursos novos
	 * @param idCalendario
	 * @return
	 */
	public String carregarDadosAlteracao(long idCalendario){
		checkTransacao(TRANSACAO);

		obj = getGenericDao().findByPrimaryKey(CalendarioCursosNovos.class, idCalendario);
		obj.populaHoraCalendario();

		iniciarConversacao();
		
		return redirect(FORMULARIO);
	}
	
	/**
	 * Carrega os dados para a visualização de um calendário de cursos novos
	 */
	public void visualizar(){
		
		long idCalendario = getParameterLong("calendario");
		
		getGenericDao().checkExitencia(CalendarioCursosNovos.class, idCalendario);
		
		objView = getDao(CalendarioCursosNovosDao.class).findByPrimaryKey(CalendarioCursosNovos.class, idCalendario);
	}
	
	/**
	 * Remove um calendário cursos novos
	 * @param idCalendario
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String remover(long idCalendario) throws DAOException, NegocioException{
		
		checkTransacao(TRANSACAO);
		
		CalendarioCursosNovos calendario = getGenericDao().findByPrimaryKey(CalendarioCursosNovos.class, idCalendario);
		
		if(calendario != null){
			processador.remover(calendario);
		}
		
		addMensagemInformacao("Calendário de cursos novos removido com sucesso.");
		
		return listagem();
	}
	
	public String ativarDesativar(CalendarioCursosNovos calendario) throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		CalendarioCursosNovos calendarioAtivarDesativar = getGenericDao().findByPrimaryKey(calendario);
		if(calendarioAtivarDesativar != null){
			processador.ativarDesativar(calendarioAtivarDesativar);
			if (calendarioAtivarDesativar.getDataExclusao() != null){
				addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO,"O Calendário de cursos novos");
			}else{
				addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO,"O Calendário de cursos novos");
			}
		}
		
		return listagem();
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}
	
	public List<SelectItem> getEventos(){
		return toSelectItens(getDao(EventoDao.class).findEventosSubmissaoAPCN(), "id", "denominacao");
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

	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public List<CalendarioCursosNovos> getListaCalendarios() {
		return listaCalendarios;
	}

	public void setListaCalendarios(List<CalendarioCursosNovos> listaCalendarios) {
		this.listaCalendarios = listaCalendarios;
	}
		
}
