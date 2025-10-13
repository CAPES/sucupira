package br.gov.capes.sucupirabase.jsf.filter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.faces.application.ResourceHandler;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.seguranca.dominio.RastreioOperacao;
import br.gov.capes.arq.seguranca.log.ProcessadorLog;
import br.gov.capes.arq.seguranca.log.ServiceLogConsumer;
import br.gov.capes.arq.util.ErrorUtil;
import br.gov.capes.arq.util.ExceptionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * Realiza a interceptação de todas as requisições vindas do cliente
 * 
 * @author Mário Melo
 *
 */
@WebFilter(urlPatterns={"*.jsf", "*.xhtml"})
public class ViewFilter implements Filter {

	/** Responsável por realizar as operações de persistência relativas aos logs */
	@EJB
	private ProcessadorLog processadorLog;
	
	/** Responsável pelo consumo e registro de logs */
	private ServiceLogConsumer logConsumer;
	
	/** Indica o número máximo de requisiçãoes */
	private int numMaximoRequisicoesConcorrentes;
	
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		long init = System.currentTimeMillis();
		
		HttpServletResponse res = (HttpServletResponse) response;
		HttpServletRequest req = (HttpServletRequest) request;
		
		request.setCharacterEncoding("UTF-8");
		//
		//        response.setContentType("text/html; charset="+this.encoding);
		response.setCharacterEncoding("UTF-8");
		
		HttpSession session = req.getSession(false);
						
		req.setAttribute("resource", ResourceHandler.RESOURCE_IDENTIFIER);
		
		String requestId = System.currentTimeMillis() + req.toString();

		@SuppressWarnings("unchecked")
		List<String> lista = (List<String>) req.getSession().getAttribute("responses_waiting");
		
		if (lista == null) {
			lista = new ArrayList<String>();
			req.getSession().setAttribute("responses_waiting", lista);
		}
		
		if (!isAjaxRequest(req, res)) {
			lista.add(requestId);
		}
		
		if ( lista.size() >  numMaximoRequisicoesConcorrentes ) {
			lista.remove(requestId);
			
			// redireciona para página dizendo que foi detectado um excesso de requisições e que isso pode representar um problema de segurança
			req.getRequestDispatcher("/WEB-INF/paginas/excesso_requisicoes.jsfs").forward(req, res);
			return;
		}
		
		String reqUrl = req.getRequestURI();
		boolean permitido = !reqUrl.equals(req.getContextPath()) 
				&& !reqUrl.contains(ResourceHandler.RESOURCE_IDENTIFIER)  
				&& !reqUrl.contains("org.richfaces.resource") 
				&& !reqUrl.contains("/rfRes/");
		
		//Liberação para acesso externo do mapa do google na plataforma.
		if(reqUrl.contains("/googlemaps/mapa")){
			chain.doFilter(req, res);
			return;
		}
		
		if(permitido){
			if (reqUrl.contains(req.getContextPath()+"/login.jsf")){
				req.getRequestDispatcher("/portais/menu_portal.jsf").forward(req, res);
				return;
			}
			
			UsuarioSucupira u = null;
			
			boolean areaPublica = false;
			if (reqUrl.contains(req.getContextPath()+"/login.jsf") ||
					reqUrl.contains("/public/") || 
					reqUrl.contains("/restrito/"))
				areaPublica = true;

			boolean sendEmailErro = false;
			
			try{
				//Indica se o acesso está sendo feito pela área pública.
				//Pelo portal público, o usuário não precisa estar autenticado no sistema
				
				if(session != null && !areaPublica){
					u = (UsuarioSucupira) session.getAttribute("usuarioLogado");
				}
				
				if(!areaPublica && u == null){
					
					if (isAjaxRequest(req, res) && !req.isRequestedSessionIdValid()) {			  
						res.getWriter().print(xmlPartialRedirectToPage(req));  
						res.flushBuffer();  
						return;
					}
					
					Object tokenMap = session.getAttribute("token");
					if(ValidatorUtil.isNotEmpty(tokenMap)) {
						req.getRequestDispatcher("/public/redirect.jsf").forward(req, res);
					}else{
						res.sendRedirect(req.getContextPath() + "/");
					}
					return;
				}
				
				if(reqUrl.contains("portais/ies/index")&&u.getProReitor()==null){
					req.getRequestDispatcher("/WEB-INF/paginas/acesso_negado.jsf").forward(req, res);
					return;
				}
				
				if(req.getParameter("valorAba") != null){
					req.getSession().setAttribute("aba", req.getParameter("valorAba"));
				}
				
				if(req.getParameter("orderby") != null){
					req.getSession().setAttribute("orderby", req.getParameter("orderby"));
					req.getSession().setAttribute("colunasort", req.getParameter("colunasort"));
				}
				
				chain.doFilter(req, res);
				
				if(req.getAttribute("coletaExceptionAjax") != null){
					Exception e = (Exception) req.getAttribute("coletaExceptionAjax");
					throw e;
				}
				
			}catch(Exception e){
				
				e.printStackTrace();
				
				if(ExceptionUtil.is(e, ContentNotFoundException.class)){
					sendEmailErro = false;
					req.getRequestDispatcher("/WEB-INF/paginas/conteudo_nao_encontrado.jsf").forward(req, res);
				}else{
					sendEmailErro = true;
					ErrorUtil.recuperarTraceErro(e, req, u);
					req.getRequestDispatcher("/WEB-INF/paginas/error.jsf").forward(req, res);
				}
				
			}finally{
					
				String trace = null;
				
				if(req.getAttribute("trace") != null)
					trace = (String) req.getAttribute("trace");
				
				if(u != null){
					RastreioOperacao r = logConsumer.gerarRastreioOperacao(	ErrorUtil.parametrosToString(req), 
																			req.getRequestURL().toString(), 
																			trace, 
																			System.currentTimeMillis() - init,
																			u);
					
					processadorLog.gravaLogOperacao(r);
				}else{
					try {
						if(sendEmailErro)
							processadorLog.enviarEmailErro(req.getRequestURL().toString(), "PORTAL PÚBLICO", trace);
					} catch (DAOException e) {
						throw new ServletException(e);
					}
				}
				
				lista.remove(requestId);
			}
			
		}else{
			lista.remove(requestId);
			chain.doFilter(request, response);
		}
		
	}
	
	/**
	 * Método responsável por retornar o usuário no porta público
	 * @param httpSession 
	 * 
	 * @return
	 */
	public UsuarioSucupira getUsuarioPublico(HttpSession httpSession) {
		if(!existeUsuarioPublicoLogado(httpSession))
			return null;
		return (UsuarioSucupira) httpSession.getAttribute("usuarioPublico");
	}
	
	public boolean existeUsuarioPublicoLogado(HttpSession httpSession){
		return httpSession != null && httpSession.getAttribute("usuarioPublico") != null;
	}
	
	private String xmlPartialRedirectToPage(HttpServletRequest request) {  
		StringBuilder sb = new StringBuilder();  
		sb.append("<?xml version='1.0' encoding='UTF-8'?>");  
		sb.append("<partial-response><redirect url=\"").append(request.getContextPath()).append("/").append("\"/></partial-response>");  
		return sb.toString();		
	}  



	private boolean isAjaxRequest(HttpServletRequest req,	HttpServletResponse res) {
		String uri = req.getRequestURI();
		
		return "XmlHttpRequest".equalsIgnoreCase(req.getHeader("X-Requested-With")) 
					|| "partial/ajax".equalsIgnoreCase(req.getHeader("Faces-Request"))
					|| req.getParameter("AJAXREQUEST") != null
					|| uri.indexOf("a4j_") != -1
					|| uri.indexOf("richfaces") != -1
					|| uri.indexOf("verArquivo") != -1
					|| uri.indexOf("verFoto") != -1;
	}


	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		numMaximoRequisicoesConcorrentes = 30;
		
		if(logConsumer == null){
			logConsumer = new ServiceLogConsumer(null);
			//logConsumer.start();
		}
	}

	@Override
	public void destroy() {
	}
}
