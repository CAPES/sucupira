package br.gov.capes.eleicao.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.eleicao.dao.DefinirIndicaveisDao;
import br.gov.capes.eleicao.dao.DefinirPublicoDao;
import br.gov.capes.eleicao.dao.EventoIndicacaoDao;
import br.gov.capes.eleicao.dao.PessoaElegivelDao;
import br.gov.capes.eleicao.dao.PessoaEleitorDao;
import br.gov.capes.eleicao.dominio.Elegivel;
import br.gov.capes.eleicao.dominio.Eleitor;
import br.gov.capes.eleicao.dominio.EventoIndicacao;
import br.gov.capes.eleicao.dominio.GrupoElegivel;
import br.gov.capes.eleicao.dominio.GrupoEleitor;
import br.gov.capes.eleicao.negocio.ProcessadorEventoIndicacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Rafael Amorim
 * Responsável pelas operações do caso de uso de evento de indicação
 *
 */

@Named
@ViewScoped
public class EventoIndicacaoMBean extends SucupiraMBean<EventoIndicacao> {
	
	public final static String CADASTRAR = "/eleicao/eventoIndicacao/formEventoIndicacao";
	public final static String LISTAGEM = "/eleicao/eventoIndicacao/listaEventoIndicacao";
	public final static String VIEW = "/eleicao/eventoIndicacao/viewEventoIndicacao";
	public final static String VIEW_ELEITORES = "/eleicao/eventoIndicacao/viewGruposEleitores";
	public final static String VIEW_ELEGIVEIS = "/eleicao/eventoIndicacao/viewGruposElegiveis";
	
	private final static String TRANSACAO = "eleicoes_manutencaoEventoIndicacao_gerenciar";
	
	@EJB
	private ProcessadorEventoIndicacao processador;
	
	@Inject
	private EventoIndicacaoDao dao;

	private EventoIndicacao evento;
	private GrupoElegivel elegivel;
	private GrupoEleitor eleitor;
	
	private List<GrupoElegivel> allElegiveis;
	private List<GrupoEleitor> allEleitores;
	
	private String nomeConsulta;
	private Date dtInicioConsulta;
	private Date dtFimConsulta;
	private boolean checkNome;
	private boolean checkPeriodo;
	private boolean checkVigente;
	private boolean isViewEleitor;
	private long idEvento;
	
	private List<EventoIndicacao> eventos;
		
	@PostConstruct
	public void iniciar() throws DAOException{
		
		evento = new EventoIndicacao();
		evento.setGruposElegiveis(new ArrayList<GrupoElegivel>());
		evento.setGruposEleitor(new ArrayList<GrupoEleitor>());
		elegivel = new GrupoElegivel();
		eleitor = new GrupoEleitor();
		eventos = new ArrayList<>();
		idEvento = 0L;
		isViewEleitor = false;
		
		nomeConsulta = "";
		dtInicioConsulta = null;
		dtFimConsulta = null;
		
		checkNome = false;
		checkPeriodo = false;
		checkVigente = true;
		
		dao = getDao(EventoIndicacaoDao.class);
		
		iniciarListas();
		
		Long idEvento = getParameterLong("idEvento");
		 
		if (idEvento != null && idEvento > 0)
			evento = getGenericDao().findByPrimaryKey(EventoIndicacao.class, idEvento);
		
		Boolean isVisualizarElegiveis = getParameterBoolean("isVisualizarElegiveis");
		Boolean isVisualizarEleitores = getParameterBoolean("isVisualizarEleitores");
		
		
		
				 
		Boolean isAlterar = getParameterBoolean("isAlterar");
		 
		if (isAlterar != null && isAlterar){
			evento.setGruposEleitor(getDao(DefinirPublicoDao.class).findGruposEleitoresByIdEvento(idEvento));
			evento.setGruposElegiveis(getDao(DefinirIndicaveisDao.class).findGruposElegiveisByIdEvento(idEvento));
			
			//evento.setElegiveis(getGenericDao().findByFields(Elegivel.class, campos, valores));
			//evento.setEleitores(getGenericDao().findByFields(Eleitor.class, campos, valores));
		}
				
	}
	
	public void iniciarListas(){
		
		allElegiveis = dao.findByField(GrupoElegivel.class, "ativo", true,"nome","asc");
		allEleitores = dao.findByField(GrupoEleitor.class, "ativo", true,"nome","asc");
	}
	
	public String preCadastrar() throws DAOException{
		checkTransacao(TRANSACAO);
		iniciar();
		iniciarListas();
		
		erros = new ListaMensagens();
		
		if (ValidatorUtil.isEmpty(allElegiveis))
			erros.addErro("É necessário existir pelo menos um Grupo de Indicáveis disponível.");
		
		if (ValidatorUtil.isEmpty(allEleitores))
			erros.addErro("É necessário existir pelo menos um Grupo de Eleitores disponível.");
			
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
				
		return CADASTRAR;
	}
	
	public String preAlterar(long idEvento) throws DAOException{
		checkTransacao(TRANSACAO);
		addMensagemAviso("Se algum grupo adicionado ao evento foi alterado, seus componentes serão atualizados no evento após clicar em \"Atualizar Grupos\".");
		
		return redirect (CADASTRAR) + "&idEvento=" + idEvento + "&isAlterar=true";
	}
	
	public String visualizar(long idEvento){
		checkTransacao(TRANSACAO);
		evento = dao.findByPrimaryKey(EventoIndicacao.class, idEvento);
		
		return redirect (VIEW) + "&idEvento=" + idEvento;
	}
	
	public void visualizarElegiveis() throws DAOException{
		idEvento = getParameterLong("idEvento");
		isViewEleitor = false;
		evento.setElegiveis(new ArrayList<Elegivel>());	
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(VIEW_ELEGIVEIS);
		
		carregarDadosListagem();
	}
	
	public void visualizarEleitores() throws DAOException{
		idEvento = getParameterLong("idEvento");
		isViewEleitor = true;
		evento.setEleitores(new ArrayList<Eleitor>());
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(VIEW_ELEITORES);
		
		carregarDadosListagem();
	}
	
	public void carregarDadosListagem(){
		if(isViewEleitor){
			evento.setEleitores(getDao(PessoaEleitorDao.class).findAllByEvento(idEvento, getPaginacao()));
		}else {
			evento.setElegiveis(getDao(PessoaElegivelDao.class).findAllByEvento(idEvento, getPaginacao()));
		}
	}
	
	public String listar(){
		checkTransacao(TRANSACAO);
		consultar();
		
		return LISTAGEM;
	}
	
	public String consultar(){
		
		erros = new ListaMensagens();
		
		String nome = "";
		
		if (checkNome){
			ValidatorUtil.validateRequired(nomeConsulta, "Nome", erros);
			nome = nomeConsulta;
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		eventos = dao.findGeral(nome, checkVigente);
		
		if(eventos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	public String atualizarGrupos() throws NegocioException, DAOException{
		
		processador.atualizarGrupos(evento, getUsuarioLogado().getId());
		
		return LISTAGEM;
	}
	
	public String cadastrar() throws Exception{
		
		
		if (!validate())
			return null;
		
		if (evento.getId() == 0){
			processador.cadastrar(evento, getUsuarioLogado().getId());
			addMensagemAviso("O evento de indicação está sendo cadastrado, e pode demorar alguns minutos de acordo com a quantidade de pessoas nos grupos selecionados. Você será notificado via e-mail assim que o processo finalizar ou detectar algum erro.");			
		} else {
			processador.alterar(evento, getUsuarioLogado().getId());
			addMensagemAviso("O evento de indicação está sendo alterado, e pode demorar alguns minutos de acordo com a quantidade de pessoas nos grupos selecionados. Você será notificado via e-mail assim que o processo finalizar ou detectar algum erro.");
		}
		
		
		return listar();
	}
	
	public String remover(EventoIndicacao evento) throws NegocioException, DAOException{
		
		processador.remover(evento);
		
		addMensagemInformacao("Evento de Indicação removido com sucesso!");
		
		return consultar();
	}
	
	private boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento.getNome(), "Nome", erros);
		ValidatorUtil.validateRequired(evento.getDescricao(), "Descrição", erros);
		ValidatorUtil.validateRequiredData(evento.getDataInicio(), "Data Inicial", erros);
		ValidatorUtil.validateRequiredData(evento.getDataFim(), "Data Final", erros);		
		ValidatorUtil.validaOrdemTemporalDatas(evento.getDataInicio(), evento.getDataFim(), false, "Período", erros);
		
		if(CalendarUtil.isAnteriorDataAtual(evento.getDataFim()))
			erros.addErro(MensagensArquitetura.DATA_INFORMADA_ANTERIOR_DATA_ATUAL, "Data Final");
				
		if(evento.getGruposElegiveis().isEmpty())
			erros.addErro("É necessário adicionar pelo menos um Grupo de Indicáveis.");
		
		if(evento.getGruposEleitor().isEmpty())
			erros.addErro("É necessário adicionar pelo menos um Grupo de Públicos Eleitores.");
		
		if (evento.getId() == 0 && dao.existeEventoByNome(evento.getNome()))
			erros.addErro("Já existe um evento cadastrado com o nome informado.");
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		
		return erros.isEmpty();
	}
	
	public void adicionarElegiveis(AjaxBehaviorEvent e){
		
		if (elegivel.getId() == 0)
			addMensagemErroAjax("É necessário selecionar um Grupo de Indicáveis válido para adicionar.", e.getComponent().getClientId());
		
		for (GrupoElegivel g : allElegiveis){
			if (g.getId() == elegivel.getId()){
				boolean podeAdd = true;
				for (GrupoElegivel ge : evento.getGruposElegiveis()){
					if (elegivel.getId() == ge.getId())
						podeAdd = false;
				}
				if (podeAdd){
					evento.getGruposElegiveis().add(g);
					break;
				} else
					addMensagemErroAjax("Grupo de Indicáveis selecionado já foi adicionado ao evento.", e.getComponent().getClientId());
			}
		}
		
	}
	
	public void removerElegiveis(GrupoElegivel e){
		
		for (GrupoElegivel g : evento.getGruposElegiveis()){
			if (g.getId() == e.getId()){
				evento.getGruposElegiveis().remove(g);
				break;
			}
		}
		
	}
	
	public void adicionarEleitores(AjaxBehaviorEvent e){
		
		if (eleitor.getId() == 0)
			addMensagemErroAjax("É necessário selecionar um Grupo de Eleitores válido para adicionar.", e.getComponent().getClientId());
		
		for (GrupoEleitor g : allEleitores){
			if (g.getId() == eleitor.getId()){
				boolean podeAdd = true;
				for (GrupoEleitor ge : evento.getGruposEleitor()){
					if (eleitor.getId() == ge.getId())
						podeAdd = false;
				}
				if (podeAdd){
					evento.getGruposEleitor().add(g);
					break;
				} else
					addMensagemErroAjax("Grupo de Eleitores selecionado já foi adicionado ao evento.", e.getComponent().getClientId());
			}
		}
		
	}
	
	public void removerEleitores(GrupoEleitor e){
		
		for (GrupoEleitor g : evento.getGruposEleitor()){
			if (g.getId() == e.getId()){
				evento.getGruposEleitor().remove(g);
				break;
			}
		}
		
	}
	
	public String cancelar(){
		
		return super.cancelar();
	}
	
	public List<SelectItem> getAllElegiveis(){
		
		return toSelectItens(allElegiveis, "id", "nome");
	}

	public List<SelectItem> getAllEleitores(){
		
		return toSelectItens(allEleitores, "id", "nome");
	}
	

	public EventoIndicacao getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacao evento) {
		this.evento = evento;
	}

	public String getNomeConsulta() {
		return nomeConsulta;
	}

	public void setNomeConsulta(String nomeConsulta) {
		this.nomeConsulta = nomeConsulta;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public GrupoElegivel getElegivel() {
		return elegivel;
	}

	public void setElegivel(GrupoElegivel elegivel) {
		this.elegivel = elegivel;
	}

	public GrupoEleitor getEleitor() {
		return eleitor;
	}

	public void setEleitor(GrupoEleitor eleitor) {
		this.eleitor = eleitor;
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

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public List<EventoIndicacao> getEventos() {
		return eventos;
	}

	public void setEventos(List<EventoIndicacao> eventos) {
		this.eventos = eventos;
	}
	
	public void setAllElegiveis(List<GrupoElegivel> allElegiveis) {
		this.allElegiveis = allElegiveis;
	}

	public void setAllEleitores(List<GrupoEleitor> allEleitores) {
		this.allEleitores = allEleitores;
	}

	public boolean isViewEleitor() {
		return isViewEleitor;
	}

	public void setViewEleitor(boolean isViewEleitor) {
		this.isViewEleitor = isViewEleitor;
	}

	public long getIdEvento() {
		return idEvento;
	}

	public void setIdEvento(long idEvento) {
		this.idEvento = idEvento;
	}

	public boolean isCheckVigente() {
		return checkVigente;
	}

	public void setCheckVigente(boolean checkVigente) {
		this.checkVigente = checkVigente;
	}
		
	

}
