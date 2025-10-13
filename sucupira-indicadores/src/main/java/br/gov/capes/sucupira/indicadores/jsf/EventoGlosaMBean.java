package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.indicadores.dao.EventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dominio.AnoEventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorEventoGlosa;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean que realiza as operações referentes aos calendários de glosa de produções
 * 
 * @author Rafael Amorim
 *
 */

@Named
@SessionScoped
public class EventoGlosaMBean extends SucupiraMBean<EventoGlosa> {
	
	private static final String TRANSACAO = "indicadores_manutencaoCalendarioGlosa_gerenciar";
	
	private static final String LISTAGEM = "/indicadores/evento_glosa/listaEventoGlosa";
	
	private static final String CADASTRAR = "/indicadores/evento_glosa/formEventoGlosa";
	
	private final static String VISUALIZAR = "/indicadores/evento_glosa/viewEventoGlosa";
		
	/** Checks para a consulta */
	private boolean checkNome, checkPeriodo, checkAno;
	
	/** Nome do calendário buscado */
	private String nomeConsulta;
	
	/** Ano base utilizado na consulta */
	private Integer anoConsulta;
	
	/** Data de inicio utilizada na busca */
	private Date dtInicioConsulta;
	
	/** Data de fim utilizada na busca */
	private Date dtFimConsulta;
	
	/** Lista com os calendários de glosa encontrados na consulta */
	private List<EventoGlosa> EventosGlosa;
	
	/** Indica as áreas de avaliação utilizadas no evento. */
	private List<AreaAvaliacao> areas;
	
	/** Armazena as áreas de avaliação que foram marcadas no cadastro/alteração do evento. */
	private Map<AreaAvaliacao, Boolean> checkedAreas;
	
	@EJB
	private ProcessadorEventoGlosa processador;
	
	@Inject
	private EventoGlosaDao dao;
	
	/** Indica se já foi realizada alguma operação no calendário selecionado */
	private boolean eventoUsado;
	
	private boolean apenasEventoVigente;
		
	private Integer ano;
	
	/** Anos base do calendário de glosa */
	private List<AnoEventoGlosa> anos;
	
	private List<AnoEventoGlosa> anosRemovidos;
	
	public void reset(){
		
		obj = new EventoGlosa();
		EventosGlosa = new ArrayList<EventoGlosa>();
		eventoUsado = false;
		apenasEventoVigente = false;
		
		anoConsulta = null;
		nomeConsulta = "";
		dtInicioConsulta = null;
		dtFimConsulta = null;
		
		checkNome = false;
		checkPeriodo = false;
		checkAno = false;
		
		ano = 0;
		anos = new ArrayList<AnoEventoGlosa>();
		anosRemovidos = new ArrayList<AnoEventoGlosa>();
				
		areas = getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao();
		checkedAreas = new HashMap<AreaAvaliacao, Boolean>();
	}
	
	/**
	 * Entra no caso de uso de cadastrar
	 * 
	 * @return
	 */
	public String iniciarCadastro(){
		checkTransacao(TRANSACAO);
		reset();
		iniciarAreas();
				
		return CADASTRAR;
	}
	
	/**
	 * Entra no caso de uso de consultar
	 * 
	 * @return
	 */
	public String iniciarConsulta(){
		checkTransacao(TRANSACAO);
		reset();
		
		return LISTAGEM;
	}

	/**
	 * Consultar calendários
	 * @return
	 */
	public String consultar(){
		checkTransacao(TRANSACAO);
		if (!validateConsulta())
			return null;
		
		Integer anoConsulta = null;
		String nomeConsulta = null;
		Date inicioConsulta = null;
		Date fimConsulta = null;
		
		if (checkAno)
			anoConsulta = this.anoConsulta;
		if (checkNome)
			nomeConsulta = this.nomeConsulta;
		if (checkPeriodo){
			inicioConsulta = dtInicioConsulta;
			fimConsulta = dtFimConsulta;
		}
		
		EventosGlosa = dao.findGeral(nomeConsulta, inicioConsulta, fimConsulta, anoConsulta, apenasEventoVigente, new ArrayList<Long>(), new ArrayList<Long>());
		if (EventosGlosa.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	public String visualizar(long idEvento) throws DAOException{
		checkTransacao(TRANSACAO);
				
		obj = new EventoGlosa();
		obj = dao.findByPrimaryKey(EventoGlosa.class, idEvento);
		obj.setAnosEvento(new ArrayList<>(dao.findByField(AnoEventoGlosa.class, "id_evento_glosa", obj.getId())));
		obj.setFasesEventoArea(dao.findByField(FaseEventoGlosaArea.class, "id_evento_glosa", obj.getId()));
		
		return redirect(VISUALIZAR);
	}
	
	public String preAlterar(EventoGlosa evento) throws DAOException{
		checkTransacao(TRANSACAO);
		reset();
		
		if (dao.eventoLiberadoCoordenador(evento.getId()))
			eventoUsado = true;
				
		obj = dao.findByPrimaryKey(evento);
		obj.setFasesEventoArea(dao.findByField(FaseEventoGlosaArea.class, "id_evento_glosa", evento.getId()));
		obj.setAnosEvento(dao.findByField(AnoEventoGlosa.class, "id_evento_glosa", evento.getId()));
		
		iniciarAreas();
		
		for(AreaAvaliacao a : obj.getAreas())
			checkedAreas.put(a, true);
		
		anos = obj.getAnosEvento();
				
		return CADASTRAR;
	}
	
	/**
	 * Altera um Evento
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String alterar() throws DAOException, NegocioException{
		
		if (!validate())
			return null;
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		for(Entry<AreaAvaliacao, Boolean> a : checkedAreas.entrySet())
			if(a.getValue())
				areas.add(a.getKey());
		
		processador.alterar(obj, areas, anos, anosRemovidos);
		
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Evento de Glosa");
				
		finalizarOperacao();
				
		return LISTAGEM;
	}
	
	/**
	 * 
	 * @param e
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String remover(EventoGlosa e) throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		obj = dao.findByPrimaryKey(e);
		
		processador.remover(obj);
				
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Evento de Glosa");
		
		return iniciarConsulta();
	}
	
	/**
	 * Verifica se os campos selecionados para a consulta foram preenchidos.
	 * 
	 * @return
	 */
	private boolean validateConsulta(){
		erros = new ListaMensagens();
		
		if (checkAno)
			ValidatorUtil.validateRequiredFiltroBusca(anoConsulta, "Ano Base", erros);
		
		if (checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nomeConsulta, "Calendário", erros);
		
		if (checkPeriodo){
			if (ValidatorUtil.isEmpty(dtInicioConsulta) || ValidatorUtil.isEmpty(dtFimConsulta))
				erros.addErro("Período: Campo selecionado deve ser de preenchimento obrigatório ou a data informada é inválida.");
			ValidatorUtil.validaOrdemTemporalDatas(dtInicioConsulta, dtFimConsulta, true, "Período", erros);
		}
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Volta para a tela de listagem
	 * @return
	 */
	public String voltarListagem(){
		
		reset();
		
		return consultar();
	}
	
	/**
	 * Cancela o cadastro de um evento
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return super.cancelar();
	}
	
	/**
	 * Cadastra um evento de glosa
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String cadastrar() throws DAOException, NegocioException{
			
		if (!validate())
			return null;
				
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		for(Entry<AreaAvaliacao, Boolean> a : checkedAreas.entrySet())
			if(a.getValue())
				areas.add(a.getKey());
		
		processador.cadastrar(obj, areas, anos);
		addMensagemInformacao("Evento de Glosa cadastrado com sucesso!");
				
		return iniciarConsulta();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	private boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome do Evento", erros);
		ValidatorUtil.validateRequiredData(obj.getDataInicial(), "Data Inicial", erros);
		ValidatorUtil.validateRequiredData(obj.getDataFinal(), "Data Final", erros);		
		ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicial(), obj.getDataFinal(), false, "Período", erros);
		
		if(ValidatorUtil.isEmpty(anos))
			erros.addErro("É necessário adicionar pelo menos um Ano Base.");
		
		ValidatorUtil.validateRequired(obj.getDescricao(), "Descrição do Evento", erros);
				
		if(CalendarUtil.isAnteriorDataAtual(obj.getDataFinal()))
			erros.addErro(MensagensArquitetura.DATA_INFORMADA_ANTERIOR_DATA_ATUAL, "Data Final");
				
		if(!checkedAreas.containsValue(Boolean.TRUE))
			erros.addErro("É necessário selecionar pelo menos uma Área de Avaliação.");
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Associa um ano ao Evento de glosa.
	 */
	public void adicionarAno(){
		erros = new ListaMensagens();
		
		AnoEventoGlosa a = new AnoEventoGlosa();
		a.setAno(ano);
		
		ValidatorUtil.validateRequired(ano, "Ano Base", erros);
		
		if(ano > CalendarUtil.getAnoAtual())
			erros.addErro("Ano Base: O campo deve ser menor ou igual a " + CalendarUtil.getAnoAtual() + ".");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return;
		}
		
		if(!anos.contains(a)){
			anos.add(a);
			Collections.sort(anos);
			ano = 0;
		}else{
			erros.addErro("Ano Base já foi adicionado.");
			addMensagens(erros);
			return;
		}
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação e marcar todos os checks como false.
	 */
	private void iniciarAreas(){
		areas = getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao();
		for(AreaAvaliacao a : areas)
			checkedAreas.put(a, false);
		
						
		for(AreaAvaliacao a : areas)
			a.setDisable(checkedAreas.get(a));
		
	}
	
	/**
	 * Remove um ano do evento de classificação.
	 * 
	 * @param a
	 */
	public void removerAno(AnoEventoGlosa a){
		if(a.getId() != 0)
			anosRemovidos.add(a);		
		
		anos.remove(a);
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public Integer getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(Integer anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public String getNomeConsulta() {
		return nomeConsulta;
	}

	public void setNomeConsulta(String nomeConsulta) {
		this.nomeConsulta = nomeConsulta;
	}

	public Date getDtInicioConsulta() {
		return dtInicioConsulta;
	}

	public void setDtInicioConsulta(Date dtInicioConsulta) {
		this.dtInicioConsulta = dtInicioConsulta;
	}

	public Date getDtFimConsulta() {
		return dtFimConsulta;
	}

	public void setDtFimConsulta(Date dtFimConsulta) {
		this.dtFimConsulta = dtFimConsulta;
	}

	public List<EventoGlosa> getEventosGlosa() {
		return EventosGlosa;
	}

	public void setEventosGlosa(List<EventoGlosa> eventosGlosa) {
		EventosGlosa = eventosGlosa;
	}

	public boolean isEventoUsado() {
		return eventoUsado;
	}

	public void setEventoUsado(boolean eventoUsado) {
		this.eventoUsado = eventoUsado;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public List<AnoEventoGlosa> getAnos() {
		return anos;
	}

	public void setAnos(List<AnoEventoGlosa> anos) {
		this.anos = anos;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Map<AreaAvaliacao, Boolean> getCheckedAreas() {
		return checkedAreas;
	}

	public void setCheckedAreas(Map<AreaAvaliacao, Boolean> checkedAreas) {
		this.checkedAreas = checkedAreas;
	}

	public boolean isApenasEventoVigente() {
		return apenasEventoVigente;
	}

	public void setApenasEventoVigente(boolean apenasEventoVigente) {
		this.apenasEventoVigente = apenasEventoVigente;
	}

	public List<AnoEventoGlosa> getAnosRemovidos() {
		return anosRemovidos;
	}

	public void setAnosRemovidos(List<AnoEventoGlosa> anosRemovidos) {
		this.anosRemovidos = anosRemovidos;
	}
	
}
