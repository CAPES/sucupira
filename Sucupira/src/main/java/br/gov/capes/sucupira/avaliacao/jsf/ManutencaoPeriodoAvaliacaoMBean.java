package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Collection;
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
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioColetaDadosDao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * ManagedBean que controla as operações do período de avaliação
 * 
 * @author Rafael Amorim
 *
 */
@Named
@SessionScoped
public class ManutencaoPeriodoAvaliacaoMBean extends SucupiraMBean<PeriodoAvaliacao> {
	private static final String TRANSACAO_GERENCIAR = "gestaoCursosNovos.periodoAvaliacao.gerenciar";
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoCursosNovos_periodoAvaliacao_listarVisualizar";
	
	private static final String CADASTRO = "/avaliacao/periodoAvaliacao/formPeriodoAvaliacao";
	private static final String LISTAGEM = "/avaliacao/periodoAvaliacao/listaPeriodoAvaliacao";
	
	/** Responsável pela consulta referente ao período de avaliação */
	@Inject
	private PeriodoAvaliacaoDao dao;
	
	/** Responsável pelas validações de regra de negócio de período de avaliação */
	@EJB
	private ProcessadorPeriodoAvaliacao processador;
	
	/** Indica o calendário de evento vigente */
	private CalendarioEvento calendarioVigente;
	
	/** Identificador de tipo de avaliação */
	private Long idTipoAvaliacao;
	
	/** Indica os calendários adicionados */
	private List<CalendarioEvento> calendarios;
	
	/** Indica os calendários removidos */
	private List<CalendarioEvento> calendariosRemovidos;
	
	/** Indica os períodos de avaliação */
	private List<PeriodoAvaliacao> periodos;
	
	/** Variável utilizada no filtro de busca */
	private boolean checkTipoAvaliacao;
	
	/** Variável que define se as opções de calendário aparecem ou não */
	private boolean checkCalendario;
	
	/** Variável que indica Tipo da Avaliação da Consulta */
	private Long idTipoAvaliacaoConsulta;
	
	private boolean operacaoCadastrar;
	
	/**
	 * Construtor padrão
	 */
	public ManutencaoPeriodoAvaliacaoMBean(){
		reset();
	}
	
	/**
	 * Limpa todos os dados do MBean para entrar no caso de uso
	 */
	public void reset(){
		obj = new PeriodoAvaliacao();
		obj.setTipoAvaliacao(new TipoAvaliacao());
		calendarioVigente = new CalendarioEvento();
		idTipoAvaliacao = null;
		calendarios = new ArrayList<CalendarioEvento>();
		calendariosRemovidos = new ArrayList<CalendarioEvento>();
		periodos = new ArrayList<PeriodoAvaliacao>();
		model = null;
		checkTipoAvaliacao = false;
		operacaoCadastrar = false;
	}
	
	/**
	 * Limpa os dados do período para se iniciar o cadastro do mesmo
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		reset();
		operacaoCadastrar = true;
		
		return CADASTRO;
	}
	
	/**
	 * Responsável por cadastrar ou alterar o período de avaliação
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String cadastrar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
			
		if(!validate())
			return null;

		obj.setNmPeriodoAvaliacao(obj.getNmPeriodoAvaliacao().trim());
		obj.setCalendarioEventos(calendarios);
		obj.setCalendarioEventosRemovidos(calendariosRemovidos);
		
		if (obj.getTipoAvaliacao().isCursosNovos() || obj.getTipoAvaliacao().isMinterDinter())
			obj.setCalendarioEventos(new ArrayList<CalendarioEvento>());
					
		processador.cadastrar(obj);
		
		if(operacaoCadastrar)
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Período de Avaliação");
		else 
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Período de Avaliação");
		
		return LISTAGEM;
	}
	
	/**
	 * Carrega os dados do período para a fase de alteração
	 *
	 * @return
	 * @throws Exception
	 */
	public String preAlterar() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		reset();
		
		int idPeriodo = getParameterInt("idPeriodo");
		obj = dao.findByPrimaryKey(PeriodoAvaliacao.class, idPeriodo);
		calendarios = dao.findCalendarios(obj.getId());
		
		return CADASTRO;
	}
	
	/**
	 * Método usado para validar os filtros passados e preencher a lista de resultados
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		if(!validateConsulta())
			return null;
		
		idTipoAvaliacaoConsulta = null;
		
		popularVariaveisConsulta();
		
		carregarDadosListagem();

		if(periodos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return LISTAGEM;
	}
	
	public boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();
	
		if(checkTipoAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(idTipoAvaliacao, "Tipo de Avaliação", lista);
		}
		
		addMensagens(lista);
	
		return lista.isEmpty();
	}
	
	private void popularVariaveisConsulta() {
		if(checkTipoAvaliacao)
			idTipoAvaliacaoConsulta = idTipoAvaliacao;
	}
	
	/**
	 * Método usado para preencher a lista dos períodos consultados
	 */
	public void carregarDadosListagem(){
		periodos = dao.findGeral(idTipoAvaliacaoConsulta, getPaginacao());
		model = new ListDataModel<PeriodoAvaliacao>(periodos);
	}
	
	/**
	 * Método usado para o preenchimento dos dados do período de avaliação para a visualização
	 * 
	 * @throws Exception
	 */
	public void visualizar() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idPeriodoAvaliacao = getParameterLong("idPeriodoAvaliacao");
		obj = dao.findByPrimaryKey(PeriodoAvaliacao.class, idPeriodoAvaliacao);
		
		calendarios = dao.findCalendarios(idPeriodoAvaliacao);
	}
	
	/**
	 * Usado para cancelar a operação
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		finalizarOperacao();
		
		return LISTAGEM;
	}
	
	/**
	 * Responsável por remover um período de avaliação
	 *
	 * @return
	 * @throws Exception
	 */
	public String remover() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
	
		obj = model.getRowData();
			
		processador.remover(obj);
			
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Período de Avaliação");
			
		finalizarOperacao();
			
		return consultar();
	}
	
	/**
	 * Valida o preenchimento dos campos do formulário
	 * 
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNmPeriodoAvaliacao(), "Nome do Período de Avaliação", lista);
		ValidatorUtil.validateRequired(obj.getTipoAvaliacao(), "Tipo da Avaliação", lista);
		
		if(obj.getTipoAvaliacao().isPrograma() || obj.getTipoAvaliacao().isQualis())
			ValidatorUtil.validateRequired(calendarios, "Calendário", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}

	/**
	 * Adiciona um calendário a lista de calendário
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void adicionarCalendario() throws DAOException, ConfiguracaoAmbienteException{
		Long idCalendario = getParameterLong("form:idCalendario");
		
		if (idCalendario != 0){
			CalendarioEvento calendario = getDao(CalendarioEventoDao.class).findByPrimaryKey(CalendarioEvento.class, idCalendario);
			
			if (!calendarios.contains(calendario)){
				calendarios.add(calendario);
			} else {
				addMensagemErro("Calendário já selecionado.");
				return;
			}
		}
	}
	
	/**
	 * Remove um calendário da lista de calendários
	 * 
	 * @param idCalendario
	 */
	public void removerCalendario(Long idCalendario){
		for (CalendarioEvento ce : calendarios){
			if (ce.getId() == idCalendario){
				calendariosRemovidos.add(ce);
				calendarios.remove(ce);
				break;
			}
		}
	}
	
	/**
	 * Responsável por exibir os dados de calendário
	 * 
	 * @return
	 */
	public boolean isExibeCalendarios(){
		return ValidatorUtil.isNotEmpty(obj.getTipoAvaliacao()) && 
				(obj.getTipoAvaliacao().isPrograma() || obj.getTipoAvaliacao().isQualis());
	}
	
	/**
	 * Retorna todos os tipos de avaliação em um combo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllTiposAvaliacaoCombo() throws DAOException, Exception{
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class), "id", "nmTipoAvaliacao");
	}
	
	/**
	 * Recupera os calenários de programa ou qualis de acordo com o tipo.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getCalendariosCombo() throws ConfiguracaoAmbienteException, Exception{
		if(obj.getTipoAvaliacao().isPrograma())
			return toSelectItens(getDao(CalendarioColetaDadosDao.class).findGeral(), "id", "denominacao");
		else if(obj.getTipoAvaliacao().isQualis())
			return toSelectItens(getDao(CalendarioEventoDao.class).getCalendariosQualis(), "id", "denominacao");
		else
			return toSelectItens(new ArrayList<>(), "id", "denominacao");
	}

	public String getDescricaoBotao() {
		if (operacaoCadastrar)
			return "Cadastrar";
		return "Alterar";
	}
	
	public boolean isOperacaoCadastrar() {
		return operacaoCadastrar;
	}
	
	public void setOperacaoCadastrar(boolean operacaoCadastrar) {
		this.operacaoCadastrar = operacaoCadastrar;
	}
	
	public long getTipoAvaliacaoPrograma(){
		return TipoAvaliacao.AVALIACAO_DE_PROGRAMAS;
	}
	
	public CalendarioEvento getCalendarioVigente() {
		return calendarioVigente;
	}

	public void setCalendarioVigente(CalendarioEvento calendarioVigente) {
		this.calendarioVigente = calendarioVigente;
	}

	public List<CalendarioEvento> getCalendarios() {
		return calendarios;
	}

	public void setCalendarios(List<CalendarioEvento> calendarios) {
		this.calendarios = calendarios;
	}

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public boolean isCheckTipoAvaliacao() {
		return checkTipoAvaliacao;
	}

	public void setCheckTipoAvaliacao(boolean checkTipoAvaliacao) {
		this.checkTipoAvaliacao = checkTipoAvaliacao;
	}

	public Long getIdTipoAvaliacao() {
		return idTipoAvaliacao;
	}

	public void setIdTipoAvaliacao(Long idTipoAvaliacao) {
		this.idTipoAvaliacao = idTipoAvaliacao;
	}

	public List<PeriodoAvaliacao> getPeriodos() {
		return periodos;
	}

	public void setPeriodos(List<PeriodoAvaliacao> periodos) {
		this.periodos = periodos;
	}
	
}
