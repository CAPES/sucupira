package br.gov.capes.sucupirabase.seguranca.jsf;

import java.util.Date;

import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.FactoryFinder;
import javax.faces.context.FacesContext;
import javax.faces.context.FacesContextFactory;
import javax.faces.lifecycle.Lifecycle;
import javax.faces.lifecycle.LifecycleFactory;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.lang.StringUtils;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.WebServiceException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.RegistroEntrada;
import br.gov.capes.arq.seguranca.helper.ArquivoConfiguracaoHelper;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.servlet.GeradorCaptcha;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.acesso.AcessoMenu;
import br.gov.capes.sucupirabase.seguranca.acesso.DadosAcesso;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorLogon;

/**
 * MBean Responsável por realizar a autenticação do usuário utilizando o segurança
 * 
 * @author Mário Melo
 *
 */
@Named
@RequestScoped
public class LoginMBean extends AbstractSucupiraMBean{
	
	private static final long serialVersionUID = -7554776352167668879L;

	/** Informação do CAPTCHA */
	public static final String INDICADOR_CAPTCHA = "INDICADOR_CAPTCHA";
	
	/** Indica o login do usuário */
	private String login;
	
	/** Representa a senha */
	private String senha;
	
	/** Responsável pelo serviço de autenticação */
	@EJB
    private ProcessadorLogon processador;
	
	/** Responsável pelas ações de módulo dos portais Sucupira */
	@Inject
	private PortaisMBean portal;
	
	/** Indica a versão */
	@Inject
	@Named("versao")
	private String versao;
	
	@Inject
	private AutorizacaoHelper autoricacaoHelper;
	
	private ArquivoConfiguracaoHelper configuracoes;
	
	/** Indica o código */
	private String codigo;
	
	private static String urlLogout;
	
	public void invalidateSession(){
		getExternalContext().invalidateSession();
	}
	
	/**
	 * Método utilizado na autorização do login oriundo do OAuth
	 * @return
	 * @throws Exception
	 */
	public String redirectLogin() throws Exception {
		
		HttpServletResponse res = getCurrentResponse();
		HttpServletRequest req = getCurrentRequest();
		HttpSession session = getCurrentSession(false);
		
		if (session == null) {
			getFacesContext().getExternalContext().redirect(getCurrentRequest().getContextPath());
			return null;
		}
		
		Object usuarioLogado = session.getAttribute("usuarioLogado");
		
		if(ValidatorUtil.isEmpty(usuarioLogado) && autoricacaoHelper.isPossibilitaAutorizacao(session)) {
			
			ServletContext context = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
			
			configuracoes = new ArquivoConfiguracaoHelper(context.getInitParameter("arquivoConfiguracao"));
			
			String login = autoricacaoHelper.getUsuarioAccessToken(session, configuracoes.getConfiguracoes());
			
			String redirect = logonSSO(req, res, login);
			FacesContext.getCurrentInstance().getExternalContext().redirect(redirect);
		} else {
			FacesContext.getCurrentInstance().getExternalContext().redirect(req.getContextPath() + "/portais/menu_portal.jsf");
		}
		return null;
	}
	
	/**
	 * Método que realiza o logon na aplicação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logon() throws Exception{
		String retorno = null;	    
	    
	    if(isManutencaoSistemaAtiva())
	    	return retorno;
	    
	    isManutencaoFalhaComunicacaoOutrosSistemas();
	    	
		try{
			getExternalContext().getSession(true);
	        
			RegistroEntrada registro = new RegistroEntrada();
			registro.setIp(getCurrentRequest().getRemoteAddr());
			registro.setServidor(getCurrentRequest().getRemoteHost());
			registro.setNavegador(getCurrentRequest().getHeader("user-agent"));
			
			login = StringUtil.convertUtf8ToIso88591(login);
			senha = StringUtil.convertUtf8ToIso88591(senha);
			
			if(login == null || senha == null || "".equals(login.trim()) || "".equals(senha.trim())){
				addMensagemErro("Por favor, informe login e senha para que seja autorizada a sua entrada na plataforma.");
				return "login";
			}else if(isValidacaoCaptcha()){
				addMensagemErro("Por favor, informe o código exibido na imagem corretamente.");
				return "login";
			}
			
			codigo = null;
			
			UsuarioSucupira usuario = processador.realizarLogin(login.trim(),senha.trim(), registro);
			
			if(usuario != null){
				realizarLogin(usuario);
				
				return null;
			}
		}catch(Exception e){
			if(e instanceof NegocioException){
				getCurrentSession().setAttribute(INDICADOR_CAPTCHA, "true");
				addMensagemErro(e.getMessage());
				return "login";
			}
			else if(e instanceof WebServiceException){
				addMensagemErro(e.getMessage());
				return  retorno;
			}
			
			throw e;
		}finally{
			senha = null;
		}
		
		return retorno;
	}
	
	
	
	/**
	 * Método que realiza o logon na aplicação
	 * 
	 * @return
	 * @throws Exception
	 */
	public void logonPublico() throws Exception{
		HttpServletResponse res = getCurrentResponse();
		HttpServletRequest req = getCurrentRequest();
		HttpSession session = getCurrentSession(false);
		
		if (session == null) {
			getFacesContext().getExternalContext().redirect(getCurrentRequest().getContextPath());
			return;
		}	    

	    	
		try{
		    if( isManutencaoSistemaAtiva() ) {
		    	throw new NegocioException("Sistema em Manutenção");
		    }
	        
			RegistroEntrada registro = new RegistroEntrada();
			registro.setIp(getCurrentRequest().getRemoteAddr());
			registro.setServidor(getCurrentRequest().getRemoteHost());
			registro.setNavegador(getCurrentRequest().getHeader("user-agent"));
			
			FacesContext facesContext = FacesContext.getCurrentInstance();  
			if(facesContext== null) {
				FacesContextFactory contextFactory = (FacesContextFactory) FactoryFinder  
		                .getFactory(FactoryFinder.FACES_CONTEXT_FACTORY);  
		        LifecycleFactory lifecycleFactory = (LifecycleFactory) FactoryFinder  
		                .getFactory(FactoryFinder.LIFECYCLE_FACTORY);  
		        Lifecycle lifecycle = lifecycleFactory  
		                .getLifecycle(LifecycleFactory.DEFAULT_LIFECYCLE);  
		  
		        facesContext = contextFactory.getFacesContext(req.getServletContext(), req,  
		        		res, lifecycle);				
			}
			
			ServletContext context = (ServletContext) facesContext.getExternalContext().getContext();
			
			configuracoes = new ArquivoConfiguracaoHelper(context.getInitParameter("arquivoConfiguracao"));
			
			String login = autoricacaoHelper.getUsuarioAccessToken(session, configuracoes.getConfiguracoes());
			
			UsuarioSucupira usuario = processador.realizarLogin(login.trim(), registro);
			
			if(usuario != null){
				realizarLoginPublico(usuario);
				return ;
			}
		}catch(Exception e){
			if(e instanceof NegocioException){
				getCurrentSession().setAttribute(INDICADOR_CAPTCHA, "true");
				addMensagemErro(e.getMessage());
				return;
			}
			else if(e instanceof WebServiceException){
				addMensagemErro(e.getMessage());
				return;
			}
			
			throw e;
		}finally{
			senha = null;
		}
		
		return;
	}
	
	/**
	 * Método que realiza o logon na aplicação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logonSSO(HttpServletRequest req, HttpServletResponse res, String login) throws Exception{
		String retorno = null;	    
	    
	    if(isManutencaoSistemaAtiva()) {
	    	addMensagemAviso("O sistema encontra-se em manutenção. Por favor, tente novamente em alguns minutos.");
	    	return req.getContextPath() + "/public/index.xhtml";
	    }
	    
	    isManutencaoFalhaComunicacaoOutrosSistemas();
	    	
		try{
			
			
			FacesContext facesContext = FacesContext.getCurrentInstance();  
	        //Como o logon agora é feito através de um redirecionamento com link html simples, o
			//contenxto do JSF ainda não foi criado neste ponto. Portanto cria tal contexto neste ponto.
			if(facesContext== null) {
				FacesContextFactory contextFactory = (FacesContextFactory) FactoryFinder  
		                .getFactory(FactoryFinder.FACES_CONTEXT_FACTORY);  
		        LifecycleFactory lifecycleFactory = (LifecycleFactory) FactoryFinder  
		                .getFactory(FactoryFinder.LIFECYCLE_FACTORY);  
		        Lifecycle lifecycle = lifecycleFactory  
		                .getLifecycle(LifecycleFactory.DEFAULT_LIFECYCLE);  
		  
		        facesContext = contextFactory.getFacesContext(req.getServletContext(), req,  
		        		res, lifecycle);				
			}

			getExternalContext().getSession(true);

			RegistroEntrada registro = new RegistroEntrada();
			registro.setIp(req.getRemoteAddr());
			registro.setServidor(req.getRemoteHost());
			registro.setNavegador(req.getHeader("user-agent"));

			UsuarioSucupira usuario = processador.realizarLogin(login.trim(),registro);
			
			if(usuario != null){
				AcessoMenu acessoMenu = new AcessoMenu(usuario);
				
				usuario = acessoMenu.getDados().getUsuario();
				usuario.organizarTransacoes();
				
				if(!usuario.isUsuario() || !usuario.isPossuiAcessoModulos()){					
					addMensagemAviso("O usuário não possui acesso a plataforma sucupira");
			    	return req.getContextPath() + "/public/autorizacao_negada.xhtml";
				}

				usuario.setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getPessoaFisica().getId()));
										
				req.getSession().setAttribute("acesso", acessoMenu.getDados());
				req.getSession().setAttribute("dados", acessoMenu.getDados());
				req.getSession().setAttribute("usuario",usuario);
				req.getSession().setAttribute("usuarioLogado",usuario);
				
				req.getSession().removeAttribute(INDICADOR_CAPTCHA);
				
				return req.getContextPath() + "/portais/menu_portal.jsf";				
			} else {
		    	return req.getContextPath() + "/public/autorizacao_negada.xhtml";
			}
		}catch(Exception e){
			if(e instanceof NegocioException){
				getCurrentSession().setAttribute(INDICADOR_CAPTCHA, "true");
				addMensagemErro(e.getMessage());
				return "login";
			}
			else if(e instanceof WebServiceException){
				addMensagemErro(e.getMessage());
				return  retorno;
			}
			
			throw e;
		}finally{
			senha = null;
		}
	}
	
	/**
	 * Responsável por realizar o login na plataforma sucupira
	 * 
	 * @param usuario
	 * @return
	 * @throws Exception
	 */
	private void realizarLogin(UsuarioSucupira usuario) throws Exception{
		if(getParameterBoolean("public"))
			realizarLoginPublico(usuario);
		else
			realizarLoginSistema(usuario);
	}
	
	/**
	 * Utilizado para mostrar o tempo restante de sessao em minutos para usuários logados.
	 * 
	 * @return
	 */
	public int getMaxMinutosInactiveInterval() {
		HttpSession session = (HttpSession) getExternalContext().getSession(false);
		return session.getMaxInactiveInterval()/60;		
	}
	
	
	/**
	 * 
	 * Método simbólico chamado para fazer com que o JSF renove a session.
	 * 
	 * @return
	 */
	public String renovarSession() {
		return null;
	}
	
	
	/**
	 * Responsável por realizar o login no sistema
	 * 
	 * @param usuario
	 * @return
	 * @throws NegocioException 
	 */
	public void realizarLoginSistema(UsuarioSucupira usuario) throws NegocioException {
		AcessoMenu acessoMenu = null;
		try {
			acessoMenu = new AcessoMenu(usuario);
		} catch (ArqException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro ao realizar o entrar no sistema.");
		}
		
		usuario = acessoMenu.getDados().getUsuario();
		
		usuario.organizarTransacoes();
		
		if(!usuario.isUsuario() || !usuario.isPossuiAcessoModulos()){
			addMensagemErro("O usuário não possui acesso a plataforma sucupira");
			return; 
		}
		
		getCurrentSession().setAttribute("acesso", acessoMenu.getDados());
		
		usuario.setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getPessoaFisica().getId()));
				
		getInfoUsuario().newUsuario(usuario);
		getInfoUsuario().setAcesso(acessoMenu.getDados());
		
		getCurrentSession().removeAttribute(INDICADOR_CAPTCHA);

	}
	
	/**
	 * Responsável por realizar o login no portal público
	 * 
	 * @param usuario
	 * @return
	 * @throws Exception
	 */
	private String realizarLoginPublico(UsuarioSucupira usuario) throws Exception{
		usuario.setAcessoPublico(true);
		
		usuario.setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(usuario.getPessoaFisica().getId()));
		
		getInfoUsuario().newUsuarioPublico(usuario);
		
		getCurrentSession().removeAttribute(INDICADOR_CAPTCHA);
		
		return new String();
	}
	
	/**
	 * Responsável por redirecionar para algum dos painéis no Sucupira
	 * 
	 * @param acesso
	 * @return
	 * @throws Exception
	 */
	public void redirectModulo() throws Exception{
		portal.setRequest(getCurrentRequest());
		
		DadosAcesso acesso = (DadosAcesso) getCurrentRequest().getSession().getAttribute("acesso");
		UsuarioSucupira usuario = acesso.getUsuario();
		
		if(usuario.isPermissaoUnicoModulo()){
			String pagina = getCurrentRequest().getContextPath()+"%s.jsf";
			
			if(acesso.isCoordenadorPrograma())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarPortalCoordenador()));
			else if(acesso.isSecretarioPpg())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarPortalCoordenador()));
			else if(acesso.isProReitor())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarPortalIes()));
			else if(acesso.isAdministracao())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarAdministracao()));
			else if(acesso.isCoordenadorArea())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarPortalCoordenadorArea()));
			else if(acesso.isGestaoCursosNovos())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarGestaoCursosNovos()));
			else if(acesso.isGestaoInformacao())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarColetaOnline()));
			else if(acesso.isGestaoMinterDinter())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarGestaoMinterDinter()));
			else if(acesso.isGestaoPlanejamento())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarGestaoPlanejamento()));
			else if(acesso.isGestaoProgramas())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarGestaoPpg()));
			else if(acesso.isGestaoQualis())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarGestaoQualis()));
			else if(acesso.isGestorCapes())
				getCurrentResponse().sendRedirect(String.format(pagina, portal.entrarPortalGestorCAPES()));
		} else {
			portal.entrarPainelModulos();
		}
		
	}
	
	/**
	 * Responsável por realizar a alteração de senha
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String getEnderecoServicoAlterarSenha() throws DAOException {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_ALTERACAO_SENHA);
	}
	
	/**
	 * Responsável por fazer o logout do usuário
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logout() throws Exception{

		if(!ValidatorUtil.isEmpty(getUsuarioLogado()))
			processador.realizarLogout(getUsuarioLogado());
		
		if(!ValidatorUtil.isEmpty(getUsuarioPublico())) {
			processador.realizarLogout(getUsuarioPublico());
			getInfoUsuario().newUsuarioPublico(null);
			getCurrentSession().setAttribute("usuarioPublico", null);
		}
		
		HttpServletRequest req = (HttpServletRequest) getExternalContext().getRequest();
		getExternalContext().invalidateSession();
		String serverName = req.getServerName();
		String porta = req.getLocalPort()+"";
		String contexto = req.getContextPath();	
		
		ServletContext context = (ServletContext) FacesContext.getCurrentInstance().getExternalContext().getContext();
		
		configuracoes = new ArquivoConfiguracaoHelper(context.getInitParameter("arquivoConfiguracao"));
		
		String urlLogout = configuracoes.getConfiguracoes().getProperty("urlLogout");
		String relayUrl = "";
		if(StringUtils.equalsIgnoreCase(serverName, "localhost")){
			relayUrl = (req.isSecure()?"https":"http")+"://"+serverName+":"+porta+contexto+"/public/index.xhtml";
		}else{
			relayUrl = (req.isSecure()?"https":"http")+"://"+serverName+contexto+"/public/index.xhtml";
		}

		String relay = "RelayState="+relayUrl;
		
		FacesContext.getCurrentInstance().getExternalContext().redirect(urlLogout+"?"+relay);
		return null;
	}
	
	/*
	 * public String logoutPublico() throws Exception {
	 * if(ValidatorUtil.isEmpty(getUsuarioPublico())) return null;
	 * 
	 * processador.realizarLogout(getUsuarioPublico());
	 * 
	 * getInfoUsuario().newUsuarioPublico(null);
	 * getCurrentSession().setAttribute("usuarioPublico", null);
	 * 
	 * getExternalContext().invalidateSession();
	 * 
	 * return null; }
	 */
	
	public String logoutUsuarioNaoAutorizado() throws Exception{
		
		HttpServletRequest req = (HttpServletRequest) getExternalContext().getRequest();
		
		String serverName = req.getServerName();		
		String porta = req.getLocalPort()+"";
		String contexto = req.getContextPath();		
					
		FacesContext.getCurrentInstance().getExternalContext().redirect(urlLogout+"?RelayState="+(req.isSecure()?"https":"http")+"://"+serverName+":"+porta+contexto+"/public/index.xhtml");				
		return null;
		
	}
	
	
	/**
	 * Responsável por verificar o código CAPTCHA
	 * 
	 * @return
	 */
	public boolean isValidacaoCaptcha(){
		HttpSession session = (HttpSession) getExternalContext().getSession(true);
		
		String c = (String) session.getAttribute(GeradorCaptcha.CAPTCHA_KEY);
		
		c = StringUtil.convertUtf8ToIso88591(c);
		
		return getCurrentSession().getAttribute(INDICADOR_CAPTCHA) != null && (codigo == null || !codigo.trim().equals(c.trim()));
	}
	
	public boolean isLogado(){
		return getInfoUsuario() != null &&  (getInfoUsuario().getUsuario() != null || getInfoUsuario().getUsuarioPublico() != null);
	}
	
	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}
	
	public Date getDataAtual(){
		return new Date();
	}
	
	public long getIdModuloPainel(){
		return Modulo.PORTAL_MODULOS;
	}
	
	public String getVersao() {
		return versao;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public void setUrlLogout(String urlLogout) {
		this.urlLogout = urlLogout;
	}
	
	public String getUrlBarraBrasil() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.ENDERECO_CSS_BARRA_BRASIL);
	}
	
	public String getUrlBarraBrasilIngles() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.ENDERECO_CSS_BARRA_BRASIL_INGLES);
		
	}
	
	public String getUrlLinkLogoSucupira() {
		return ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_LOGO_SUCUPIRA);
	}	
}
