package br.gov.capes.sucupirabase.erro;


import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.enterprise.context.BusyConversationException;
import javax.enterprise.context.NonexistentConversationException;
import javax.faces.FacesException;
import javax.faces.application.FacesMessage;
import javax.faces.application.NavigationHandler;
import javax.faces.application.ViewExpiredException;
import javax.faces.context.ExceptionHandler;
import javax.faces.context.ExceptionHandlerWrapper;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.faces.event.ExceptionQueuedEvent;
import javax.faces.event.ExceptionQueuedEventContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.exceptions.ServiceException;
import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.jsf.phaselistener.MultiPageMessagesSupportPhaseListener;
import br.gov.capes.arq.mensagem.MensagemUtil;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ExceptionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeAlteracaoConcorrente;
import br.gov.capes.cadastropessoas.exceptions.FalhaDeValidacao;
import br.gov.capes.cadastropessoas.exceptions.MensagemErro;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Handler responsável pelo controle de mensagem de erro
 * 
 * @author Mário Melo
 *
 */
public class ErrorHandler extends ExceptionHandlerWrapper {

	private String errorPage = "/WEB-INF/paginas/error.xhtml";
	
	private ExceptionHandler wrapped;

	public ErrorHandler(ExceptionHandler wrapped) {
		this.wrapped = wrapped;
	}

	@Override
	public ExceptionHandler getWrapped() {
		return this.wrapped;
	}

	@Override
	public void handle() throws FacesException {
		
		for (Iterator<ExceptionQueuedEvent> i = getUnhandledExceptionQueuedEvents().iterator(); i.hasNext();) {
			ExceptionQueuedEvent event = i.next();
			ExceptionQueuedEventContext context = (ExceptionQueuedEventContext) event.getSource();
			Throwable t = context.getException();
			FacesContext fc = context.getContext();
			ExternalContext ec = fc.getExternalContext();
			
			String page = errorPage;
			HttpSession session = (HttpSession) ec.getSession(false);
			HttpServletRequest req = (HttpServletRequest) ec.getRequest();
			
			String reqUrl = req.getRequestURI();
			
			try{
				if(ExceptionUtil.is(t, ContentNotFoundException.class)){
					throw new Exception(t);
				}else if((session == null || (BeanUtil.getBean(UsuarioMBean.class) == null && !isPortalPublico(req))) && !reqUrl.contains("login")){
					
					fc.addMessage(null, MensagemUtil.criarMensagemErro("A sua sessão expirou! Por favor, realize o login novamente."));
					page = "/";
					if (session != null) {
						// should not happen
						session.invalidate();
					}
					
					if(isPortalPublico(req))
						page = "/public/";
					
					ec.redirect(ec.getRequestContextPath() + page);
				}else if(ExceptionUtil.is(t, NegocioException.class)){					
					NegocioException ex = (NegocioException) ExceptionUtil.unwrap(t, NegocioException.class);					
					for(String msg : ex.getListaMensagens().getMensagens()){
						fc.addMessage(null, MensagemUtil.criarMensagemErro(msg));
					}
					page = null;
				}else if(ExceptionUtil.is(t, ServiceException.class)){					
					ServiceException ex = (ServiceException) ExceptionUtil.unwrap(t, ServiceException.class);					
					for(String msg : ex.getListaMensagens().getMensagens()){
						fc.addMessage(null, MensagemUtil.criarMensagemErro(msg));
					}
					page = null;
				}else if(ExceptionUtil.is(t, FalhaDeValidacao.class)){					
					FalhaDeValidacao ex = (FalhaDeValidacao) ExceptionUtil.unwrap(t, FalhaDeValidacao.class);					
					for(MensagemErro msg : ex.getMensagensErro()){
						fc.addMessage(null, MensagemUtil.criarMensagemErro(msg.getMensagem()));
					}
					page = null;
				}else if(ExceptionUtil.is(t, SegurancaException.class)){
					page = "/WEB-INF/paginas/acesso_negado.xhtml";
					renderResponse(fc, page);
				}
				else if(t instanceof FalhaDeAlteracaoConcorrente || ExceptionUtil.is(t,FalhaDeAlteracaoConcorrente.class)){					
					fc.addMessage(null, MensagemUtil.criarMensagemErro("O registro foi alterado por outro usuário. Por favor, reinicie o procedimento."));
					renderRedirectForPublicInternal(fc,req);
				}else if(t instanceof NonexistentConversationException){					
					fc.addMessage(null, MensagemUtil.criarMensagemErro("A página não pode ser exibida. Por favor, reinicie o procedimento."));					
					renderRedirectForPublicInternal(fc,req);
				}else if(ExceptionUtil.is(t,BusyConversationException.class)){
					fc.addMessage(null, MensagemUtil.criarMensagemErro("Você tentou realizar uma operação enquanto a anterior estava sendo processada. Por favor, reinicie o procedimento."));
					page = null;
				}else if(ExceptionUtil.is(t, ViewExpiredException.class)){
					fc.addMessage(null, MensagemUtil.criarMensagemErro("O tempo para esta operação expirou. Por favor, reinicie o procedimento."));					
					renderRedirectForPublicInternal(fc,req);
				}
				else {
					throw new Exception(t);
				}
			}catch(Exception e){
				throw new FacesException(e);
			}finally{
				i.remove();
			}
			
			// As mensagens devem ser salvas na sessão apenas se a página mudar
			if(!ExceptionUtil.is(t, NegocioException.class) && page != null) {			
				addMensagemErro(fc);
			}
			
			return;
		}
		// At this point, the queue will not contain any ViewExpiredEvents.
		// Therefore, let the parent handle them.
		getWrapped().handle();

	}
	
	/**
	 * Método responsável por redirecionar as mensagens de erro ao usuário
	 * 
	 * @param fc
	 * @param req
	 * @throws Exception
	 */
	private void renderRedirectForPublicInternal(FacesContext fc, HttpServletRequest req) throws Exception{
		
		if(isPortalPublico(req) && !isPortalPublicoProposta(req)){
			fc.getExternalContext().redirect(fc.getExternalContext().getRequestContextPath() + "/public/index.xhtml");
		}else if(isPortalPublico(req) && isPortalPublicoProposta(req)){
			fc.getExternalContext().redirect(fc.getExternalContext().getRequestContextPath() + "/restrito/solicitacoes/loginPublico.xhtml");
		}
		else{
			renderErroRedirectResponse(fc);
		}
		
	}
	
	private void renderResponse(FacesContext context,String pageError){
		context.setViewRoot(context.getApplication().getViewHandler().createView(context, pageError));
		context.getPartialViewContext().setRenderAll(true);
		context.renderResponse();
	}
	
	private void renderErroRedirectResponse(FacesContext fc){
		Modulo modulo = (Modulo) ((HttpSession)fc.getExternalContext().getSession(false)).getAttribute("moduloAtual");
		
		String page = errorPage;
		
		if(modulo != null){
			page = modulo.getPagina();
		}
				
		page += "?faces-redirect=true";
		
		NavigationHandler nav =	fc.getApplication().getNavigationHandler();
		nav.handleNavigation(fc, null, page);
		fc.renderResponse();
	}
	
	/**
	 * Adicion uma mensagem de erro
	 * 
	 * @param fc
	 */
	
	private void addMensagemErro(FacesContext fc){
		HttpSession session = ((HttpSession)fc.getExternalContext().getSession(false));
		
		if(!ValidatorUtil.isEmpty(fc.getMessageList()) && session != null){
			List<FacesMessage> lista = new ArrayList<FacesMessage>();
			lista.addAll( fc.getMessageList());
			session.setAttribute(MultiPageMessagesSupportPhaseListener.SESSION_TOKEN,lista);
		}
	}
	
	private boolean isPortalPublico(HttpServletRequest req){
		String reqUrl = req.getRequestURI();
		
		return reqUrl.contains("/public/");
	}
	
	private boolean isPortalPublicoProposta(HttpServletRequest req){
		String reqUrl = req.getRequestURI();
		
		return reqUrl.contains("/public/proposta/");
	}
	
}

