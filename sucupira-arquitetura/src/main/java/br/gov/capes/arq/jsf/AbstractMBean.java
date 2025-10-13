package br.gov.capes.arq.jsf;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.Conversation;
import javax.enterprise.inject.spi.BeanManager;
import javax.faces.application.Application;
import javax.faces.application.FacesMessage;
import javax.faces.application.ProjectStage;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.componente.util.ComboBoxUtil;
import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.helper.ManutencaoSistemaHelper;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagemUtil;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Este MBean possuí o comportamento comum a todos os controladores do sistema.  
 * Implementa o padrão Layer Supertype 
 * 
 * @author Mário Melo AbstractMBean
 *
 */
public abstract class AbstractMBean implements Serializable{

	private static final long serialVersionUID = 1L;

	
	@Inject
	private BeanManager beanManager;

	@Inject
	private Conversation conversation;

	/** Responsável pelo controle do mecanismo de paginação do relatório */
	private PaginacaoListagem paginacao;

	/** Responsável pela limitação quantidade da quantidade de registros recuperados na consulta */
	private ControladorLimiteConsulta limiteConsulta;

	/** Atributo utilizado na paginação.
	 *  Indica a página da listagem a ser carregada após a realização da consulta. */
	private String paginaListagem;
	
	/**
	 * Verifica se é o ambiente de desenvolvimento
	 * 
	 * @return
	 */
	public boolean isAmbienteDesenvolvimento(){
		return getFacesContext().isProjectStage(ProjectStage.Development) ;
	}
	
	/**
	 * Verifica se é o ambiente de teste
	 * 
	 * @return
	 */
	public boolean isAmbienteTeste(){
		return isAmbienteDesenvolvimento() || getFacesContext().isProjectStage(ProjectStage.SystemTest);
	}

	public void carregarDadosListagem() throws Exception{

	}
	
	public BeanManager getBeanManager(){
		return beanManager;
	}

	/**
	 * Verifica se o sistema está em manutenção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean isManutencaoSistemaAtiva() throws DAOException{
		return ManutencaoSistemaHelper.isManutencaoAtiva();
	}
	
	/**
	 * Verifica se o sistema está com algum problema de comunicação com o RNP
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean isManutencaoFalhaComunicacaoOutrosSistemas() throws DAOException{
		return ManutencaoSistemaHelper.isManutencaoFalhaComunicacaoOutrosSistemas();
	}
	
	public String getMensagemFalhaOutrosSistemas() throws DAOException{
		return ManutencaoSistemaHelper.getMensagemFalhaOutrosSistemas();
	}
	
	/**
	 * Busca a mensagem de manutenção
	 * 
	 * @return
	 */
	public String getMensagemAntesManutencao(){
		return ManutencaoSistemaHelper.getMensagemAntesManutencao();
	}

	/**
	 * Busca a mensagem de manutenção
	 * 
	 * @return
	 */
	public String getMensagemDuranteManutencao(){
		return ManutencaoSistemaHelper.getMensagemDuranteManutencao();
	}
	
	/**
	 * Verifica se existe uma manutenção agendada para o sistema
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean isPeriodoManutencaoCadastrado() throws DAOException{
		return ManutencaoSistemaHelper.isPeriodoManutencaoCadastrado();
	}
	
	/**
	 * Método que direciona para a próxima página da consulta paginada
	 * 
	 * @return
	 */
	public void nextPage(AjaxBehaviorEvent e) throws Exception{
		paginacao.setPaginaAtual(getPaginacao().getPaginaAtual()+1);
		carregarDadosListagem();		
		getContadorTelaBusca();		
	}

	/**
	 * Método que direciona para a página anterior da consulta paginada
	 * 
	 * @return
	 */
	public void previousPage(AjaxBehaviorEvent e) throws Exception{
		paginacao.setPaginaAtual(getPaginacao().getPaginaAtual()-1);
		
		if(getPaginacao().getPaginaAtual() <= 0)
			paginacao.setPaginaAtual(1);
		
		carregarDadosListagem();
		getContadorTelaBusca();		
	}

	/**
	 * Método que direciona para a primeira página da consulta paginada
	 * 
	 * @return
	 */
	public void firstPage(AjaxBehaviorEvent e) throws Exception{
		paginacao.setPaginaAtual(1);
		carregarDadosListagem();		
		getContadorTelaBusca();		
	}

	/**
	 * Método que direciona para a última página da consulta paginada
	 * 
	 * @return
	 */
	public void lastPage(AjaxBehaviorEvent e) throws Exception{
		paginacao.setPaginaAtual(getPaginacao().getQuantidadePaginas());
		carregarDadosListagem();		
		getContadorTelaBusca();
		
	}

	/**
	 * Método que atualiza a listagem no momento em que o usuário 
	 * seleciona a página no combobox
	 * 
	 * @return
	 * @throws Exception
	 */
	public String mudarPagina() throws Exception{
		carregarDadosListagem();
		if(ValidatorUtil.isEmpty(paginaListagem))
			return null;
		getContadorTelaBusca();
		return paginaListagem;
	}

	/**
	 * Método que Gera uma coleção de SelectItem para popular o combobox.
	 * Representa as páginas existentes
	 * 
	 * @return
	 */
	public Collection<SelectItem> getListaPaginas(){
		Collection<SelectItem> colecao = new ArrayList<SelectItem>();
		if(getPaginacao() != null) {
			for(int i = 1; i<=getPaginacao().getQuantidadePaginas(); i++){
				SelectItem item = new SelectItem();
				item.setValue(i);
				item.setLabel(i+"");
				colecao.add(item);
			}
		}
		
		return colecao;
	}

	/**
	 * Get FacesContext
	 * 
	 * @return FacesContext
	 */
	protected FacesContext getFacesContext() {
		return FacesContext.getCurrentInstance();
	}

	/**
	 * Get FacesContext
	 * 
	 * @return FacesContext
	 */
	public Application getApplication() {
		return getFacesContext().getApplication();
	}

	/**
	 * Acessa o external context do JavaServer Faces
	 **/
	protected ExternalContext getExternalContext() {
		if(FacesContext.getCurrentInstance() != null)
			return FacesContext.getCurrentInstance().getExternalContext();
		
		return null;
	}

	/**
	 * Recupera um parâmetro em Reques
	 */
	public String getParameter(String param) {
		return getCurrentRequest().getParameter(param);
	}

	public boolean isExisteParametro(String param){
		return getCurrentRequest().getParameterMap().containsKey(param);
	}

	/**
	 * Recupera um parâmetro em Request e retorna como Integer
	 */
	public Integer getParameterInt(String param) {
		String value = getParameter(param);
		Integer result = null;

		try {
			result = Integer.parseInt(value);
		} catch(Exception e) {	}

		return result;
	}

	/**
	 * Recupera um parâmetro em Request e retorna como Integer
	 * 
	 * @param param
	 * @return
	 */
	public Long getParameterLong(String param) {
		String value = getParameter(param);
		Long result = null;

		try {
			result = Long.parseLong(value);
		} catch(Exception e) {	
			result = new Long(0);
		}

		return result;
	}
	
	/**
	 * Recupera um parâmetro em Request e retorna como Boolean
	 */
	public Boolean getParameterBoolean(String param) {
		return Boolean.valueOf(getParameter(param));
	}

	/**
	 * Possibilita o acesso ao HttpServletRequest
	 */
	public HttpServletRequest getCurrentRequest() {
		return (HttpServletRequest) getExternalContext().getRequest();
	}

	/**
	 * Possibilita o acesso ao HttpServletRequest
	 */
	public HttpServletResponse getCurrentResponse() {
		return (HttpServletResponse) getExternalContext().getResponse();
	}

	/**
	 * Possibilita o acesso ao HttpSession
	 */
	public HttpSession getCurrentSession() {
		if(getExternalContext() != null)
			return ((HttpServletRequest) getExternalContext().getRequest()).getSession();
		
		return null;
	}

	/**
	 * Possibilita o acesso ao HttpSession
	 */
	public HttpSession getCurrentSession(boolean criar) {
		return ((HttpServletRequest) getExternalContext().getRequest()).getSession(criar);
	}

	/**
	 * Verifica se existe mensagens 
	 * 
	 * @return
	 */
	public boolean isExisteMensagens(){
		return getFacesContext().getMessages().hasNext();
	}
	
	/**
	 * Informa mensagem de erro
	 * 
	 * @return
	 */
	public boolean isExisteMensagensErro(){
		List<FacesMessage> mensagens = getFacesContext().getMessageList();
		for(FacesMessage fm: mensagens){
			if(fm.getSeverity().equals(FacesMessage.SEVERITY_ERROR))
				return true;
		}
		return false;
	}

	private void addFacesMessage(String clientId,FacesMessage fm){
		getFacesContext().addMessage(clientId, fm);
	}

	/**
	 * Add JSF info message
	 * 
	 * @param msg
	 *            info message string
	 */
	public  void addMensagemInformacao(String msg) {
		addFacesMessage(null,MensagemUtil.criarMensagemInformacao(msg));
	}

	/**
	 * Adiciona uma mensagem de informação de acordo com a mensagem 
	 * parametrizada da arquitetura e o campo informado
	 * 
	 * @param msg
	 * @param campo
	 */
	public  void addMensagemInformacao(String msg, String campo){
		addFacesMessage(null,MensagemUtil.criarMensagemInformacao(msg,campo));
	}
	
	/**
	 * Adiciona mensagem de sucesso em ajax
	 * 
	 * @param msg
	 * @param idComponente
	 */
	public void addMensagemInformacaoAjax(String msg, String idComponente){
		addFacesMessage(idComponente, MensagemUtil.criarMensagemInformacao(msg));
	}

	/**
	 * Add JSF error message
	 * 
	 * @param msg
	 *            error message string
	 */
	public  void addMensagemErro(String msg) {
		addFacesMessage(null,MensagemUtil.criarMensagemErro(msg));
	}
	
	/**
	 * Add JSF error message
	 * 
	 * @param msg
	 *            error message string
	 */
	public  void addMensagemErro(ListaMensagemNegocio lista) {
		ListaMensagens msgs = new ListaMensagens();
		msgs.addAllErro(lista.getMensagens());
		addMensagens(msgs);
	}
	
	public  void addMensagemErroAjax(String msg, String campo, String idComponente) {
		addFacesMessage(idComponente,MensagemUtil.criarMensagemErro(msg, campo));
	}
	
	/**
	 * Add JSF error message
	 * 
	 * @param msg
	 *            error message string
	 */
	public  void addMensagemErroAjax(String msg, String idComponente) {
		addFacesMessage(idComponente,MensagemUtil.criarMensagemErro(msg));
	}

	/**
	 * Add JSF error message
	 * 
	 * @param msg
	 *            error message string
	 */
	public  void addMensagemErro(String msg,String campo) {
		addFacesMessage(null,MensagemUtil.criarMensagemErro(msg,campo));
	}

	/**
	 * Add JSF warn message
	 * 
	 * @param msg
	 *            error message string
	 */
	public  void addMensagemAviso(String msg) {
		addFacesMessage(null,MensagemUtil.criarMensagemAviso(msg));
	}
	
	/**
	 * Add JSF warn message
	 * @param msg
	 * @param campo
	 */
	public  void addMensagemAviso(String msg, Object campo) {
		addFacesMessage(null,MensagemUtil.criarMensagemAviso(msg, campo));
	}

	/**
	 * Add JSF error message
	 * 
	 * @param msg
	 *            error message string
	 */
	public  void addMensagemAvisoAjax(String msg, String idComponente) {
		addFacesMessage(idComponente,MensagemUtil.criarMensagemAviso(msg));
	}
	
	/**
	 * Add JSF warn message
	 * 
	 * @param msg
	 *            error message string
	 */
	public  void addMensagemFatal(String msg) {
		addFacesMessage(null,MensagemUtil.criarMensagemFatal(msg));
	}

	/**
	 * Adiciona uma lista de mensagens na view
	 * 
	 * @param lista
	 */
	public void addMensagens(ListaMensagens lista){
		if(lista != null && !lista.isEmpty()){
			for(FacesMessage m : lista.iterator()){
				addFacesMessage(null,m);
			}
		}
	}
	
	/**
	 * Adiciona uma lista de mensagens na view
	 * 
	 * @param lista
	 */
	public void addMensagens(ListaMensagemNegocio lista){
		addMensagemErro(lista);
	}
	
	/**
	 * Adiciona uma lista de mensagens na view
	 * 
	 * @param lista
	 */
	public void addMensagensAjax(ListaMensagens lista, String idComponente){
		if(lista != null && !lista.isEmpty()){
			for(FacesMessage m : lista.iterator()){
				addFacesMessage(idComponente, m);
			}
		}
	}
	
	/**
	 * Adiciona uma lista de mensagens de erro na view
	 * 
	 * @param lista
	 */
	public void addMensagensErroAjax(ListaMensagens lista, String idComponente){
		if(lista != null && !lista.isEmpty())
			for(FacesMessage m : lista.iterator())
				addFacesMessage(idComponente, MensagemUtil.criarMensagemErro(m.getSummary()));
	}

	/**
	 * Get view id of the view root
	 * 
	 * @return view id of the view root
	 */
	public  String getRootViewId() {
		return getFacesContext().getViewRoot().getViewId();
	}

	/**
	 * Get component id of the view root
	 *
	 * @return component id of the view root
	 */
	public  String getRootViewComponentId() {
		return getFacesContext().getViewRoot().getId();
	}


	/**
	 * Método que seta um atributo na sessão
	 * 
	 * @param attributeName
	 * @param attributeValue
	 */
	public void setSessionAttribute(String attributeName, Object attributeValue) {  
		ExternalContext ec = getExternalContext();  
		if (ec != null){  
			Map<String,Object> attrMap = ec.getSessionMap();     
			if (attrMap != null) {  
				attrMap.put(attributeName, attributeValue);  
			}   
		}   
	}
	
	/**
	 * Seta um parametro no request
	 * 
	 * @param nomeParameter
	 */
	public void setParameterRequest(String nomeParameter){
		String parameter = getParameter(nomeParameter);
		getCurrentRequest().setAttribute(nomeParameter, parameter);
	}

	public String redirect(String page){
		return page+"?faces-redirect=true";
	}
	
	public void redirectExternal(String page) throws IOException {
		if(ValidatorUtil.isNotEmpty(page) && page.contains("?faces-redirect=true"))
			page = page.replace("?faces-redirect=true", "");
		FacesContext.getCurrentInstance().getExternalContext().redirect(getCurrentRequest().getContextPath() + page + ".xhtml");
	}
	
	public String redirectAjax(String page) throws Exception{
		if("partial/ajax".equalsIgnoreCase(getCurrentRequest().getHeader("Faces-Request"))){
			getCurrentResponse().getWriter().print(xmlPartialRedirectToPage(page));  
			getCurrentResponse().flushBuffer();
			return null;
		}else{
			return redirect(page);
		}
	}

	private String xmlPartialRedirectToPage(String page) {  
		StringBuilder sb = new StringBuilder();  
		sb.append("<?xml version='1.0' encoding='UTF-8'?>");  
		sb.append("<partial-response><redirect url=\"").append(getCurrentRequest().getContextPath()).append("/").append(page).append(".jsf\"/></partial-response>");  
		return sb.toString();		
	}

	public void iniciarOperacao(){

		if(conversation == null){
			throw new ConfiguracaoAmbienteException("O MBean não está com o Escopo de @Conversation.");
		}

		if(!conversation.isTransient()){
			conversation.end();
		}
		
		iniciarConversacao();
	}
	
	/**
	 * Método responsável por finalizar uma operação
	 */
	public void finalizarOperacao(){
		finalizarConversacao();
	}
	
	/**
	 * Inicia uma conversação, caso não exista uma ativa
	 */
	public void iniciarConversacao(){
		if(conversation.isTransient()){
			conversation.begin();
//			conversation.setTimeout(7*60*1000); //coloca a conversação para 7 minutos
		}
	}
	
	/**
	 * Finaliza uma conversação, caso esteja ativa
	 */
	public void finalizarConversacao(){
		if(!conversation.isTransient()){
			conversation.end();
		}
	}
	
	protected String getConversationId(){
		return conversation.getId();
	}

	public <T> T getDao(Class<T> type) throws ConfiguracaoAmbienteException{
		return BeanUtil.getBean(type,beanManager);
	}

	public <T> T getMBean(Class<T> type) throws ConfiguracaoAmbienteException{
		return BeanUtil.getBean(type,beanManager);
	}
	
	/**
	 * Método responsável pela listagem
	 * 
	 * @return
	 */
	public PaginacaoListagem getPaginacao() {
		if(paginacao == null)
			paginacao = new PaginacaoListagem(1);
		return paginacao;
	}

	public void setPaginacao(PaginacaoListagem paginacao) {
		this.paginacao = paginacao;
	}

	public String getPaginaListagem() {
		return paginaListagem;
	}

	public void setPaginaListagem(String paginaListagem) {
		this.paginaListagem = paginaListagem;
	}

	public ControladorLimiteConsulta getLimitacaoConsulta(){
		return limiteConsulta;
	}

	public void setLimitacaoConsulta(ControladorLimiteConsulta limiteConsulta){
		this.limiteConsulta = limiteConsulta; 
	}
	
	/**
	 * Método responsável pelo contador na consulta
	 * 
	 * @return
	 */
	public String getContadorTelaBusca() {
		
		if(paginacao != null){
			String contador = "%d a %d de %d registro(s)";

			
			int inicioRegistro = 1;
			int fimRegistro = 1;
			int totalRegistros = 1;
			
			if(paginacao.getPaginaAtual() == 1){
				fimRegistro = paginacao.getPaginaAtual() * paginacao.getQuantidadeRegistrosPagina();
				
				if(paginacao.getQuantidadeRegistrosPagina() > paginacao.getTotalRegistros()){
					fimRegistro = paginacao.getTotalRegistros();
					totalRegistros = paginacao.getTotalRegistros();
				}else
					totalRegistros = paginacao.getTotalRegistros();
			}
			else{
				inicioRegistro = (paginacao.getPaginaAtual() - 1) * paginacao.getQuantidadeRegistrosPagina() + 1;
				fimRegistro = paginacao.getPaginaAtual() * paginacao.getQuantidadeRegistrosPagina();
				totalRegistros = paginacao.getTotalRegistros();
				
				int ultimaPagina = paginacao.getQuantidadePaginas();
				
				if(ultimaPagina == paginacao.getPaginaAtual())
					fimRegistro = paginacao.getTotalRegistros();
					
			}
			
			return String.format(contador,inicioRegistro,fimRegistro,totalRegistros);
		}
		
		return null;
	}

	/**
	 * Retorna o genericDAO.
	 * 
	 * @return
	 */
	protected GenericDao getGenericDao(){
		return getDao(GenericDao.class);
	}
	
	/**
	 * Retorna um combo com projeção dos dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getAllCombo(Class<? extends PersistDB> classe , String value, String label) {
		Collection<?> retorno = getGenericDao().findAll(classe, label, "asc");
		
		ArrayList<SelectItem> combo = new ArrayList<SelectItem>();
		
		for (Object name : retorno)
			combo.add(new SelectItem(ReflectionUtil.getProperty(name,value), (String) ReflectionUtil.getProperty(name, label)));
		
		return combo;
	}
	
	public List<? extends PersistDB> getAll(Class<? extends PersistDB> classe) throws DAOException{
		List<? extends PersistDB> findAll = getGenericDao().findAll(classe,"id","asc");
		
		if(ValidatorUtil.isNotEmpty(findAll))
			return findAll;
		else 
			return new ArrayList<PersistDB>();
	}
	
	public List<SelectItem> toSelectItensReitor(Collection<?> lista , String value, String label)  {
		return ComboBoxUtil.toSelectItensProReitor(lista, value, label);
	}
	
	/**
	 * Retorna um combo com projeção dos dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> toSelectItens(Collection<?> lista , String value, String label)  {
		return ComboBoxUtil.toSelectItens(lista, value, label);
	}
	
	/**
	 * Retorna um combo com projeção dos dados
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> toSelectItens(Collection<?> lista , String label)  {
		return ComboBoxUtil.toSelectItens(lista, label);
	}
	
	/**
	 * Retorna um combo com os dados passados
	 * 
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> toSelectItens(Collection<?> lista)  {
		return ComboBoxUtil.toSelectItens(lista);
	}
	
	protected String getLabelCombo(){
		return "denominacao";
	}
	
	protected String getIdCombo(){
		return "id";
	}
	
	/**
	 * Recupera o gênero do cadastrado
	 * 
	 * @return
	 */
	public List<SelectItem> getSexo(){
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem('M', "Masculino"));
		itens.add(new SelectItem('F', "Feminino"));
		itens.add(new SelectItem('X', "Não Informado"));
		
		return itens;
	}
	
	public List<SelectItem> getSimNao() {
		List<SelectItem> simNao = new ArrayList<SelectItem>();
		
		simNao.add(new SelectItem(Boolean.TRUE, "Sim"));
		simNao.add(new SelectItem(Boolean.FALSE, "Não"));
		
		return simNao;
	}
	
	public List<SelectItem> getConceitosAprovacao() {
		List<SelectItem> simNao = new ArrayList<SelectItem>();
		
		simNao.add(new SelectItem(Boolean.TRUE, "Aprovado"));
		simNao.add(new SelectItem(Boolean.FALSE, "Não Aprovado"));
		
		return simNao;
	}

	
	/**
	 * Responsável por injetar todos o objetos anotados com @Inject em um MBean instanciado.
	 * 
	 * @param mbean
	 * @return
	 */
	public <T> T getInjecaoBean(T mbean){
		return BeanUtil.injectBeans(mbean, beanManager);
	}
}
