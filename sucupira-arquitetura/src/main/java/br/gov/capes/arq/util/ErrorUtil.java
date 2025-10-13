/*
 * Universidade Federal do Rio Grande do Norte
 * Superintendência de Informática 
 * Diretoria de Sistemas
 * 
 * Criação em: 22/12/2006
 */
package br.gov.capes.arq.util;

import java.sql.BatchUpdateException;
import java.util.Arrays;
import java.util.Date;
import java.util.Enumeration;
import java.util.Map;
import java.util.Set;

import javax.faces.FacesException;
import javax.faces.application.ProjectStage;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.seguranca.dominio.Usuario;

/**
 * Método utilizados para notificar erros
 *
 * @author Mário Melo
 *
 */
public class ErrorUtil {

	/**
	 * Converte os parâmetros de uma requisição em uma string
	 *
	 * @param req
	 * @return
	 */
	public static String parametrosToString(HttpServletRequest req) {
		StringBuilder s = new StringBuilder(400);

		try {
			Set<Map.Entry<String, String[]>> parametersEntrySet = req.getParameterMap().entrySet();
			for (Map.Entry<String, String[]> entry : parametersEntrySet) {
				// Nao logar os parametros de view de JSF
				if (!entry.getKey().toString().startsWith("jsf_state") && !entry.getKey().toString().startsWith("jsf_tree") && entry.getKey().toString().indexOf("senha") == -1) {
					s.append("PARAM: ");
					s.append(entry.getKey());
					s.append(" ");
					s.append(" : ");
					s.append(Arrays.toString(entry.getValue()));
					s.append("\n");
				}
			}
			
		} catch (Exception e) {
			s.append("\n !!!! ERRO AO OBTER PARAMETROS!!!!! \n");
			s.append(e + "\n");
			s.append("STACK: " + Arrays.toString(e.getStackTrace()));
		}
		
		return s.toString();
	}
	
	/**
	 * Converte os atributos de uma requisição para String
	 * 
	 * @param req
	 * @return
	 */
	public static String atributosToString(HttpServletRequest req) {
		StringBuilder s = new StringBuilder(1000);

		Enumeration<?> reqAttrbNames = req.getAttributeNames();
		while (reqAttrbNames.hasMoreElements()) {
			String attrName = (String) reqAttrbNames.nextElement();
			s.append(attrName);
			s.append(" [");
			try {
				s.append(String.valueOf(req.getAttribute(attrName)));
			} catch (Exception e) {
				s.append("Erro ao obter valor de atributo:" + e);
			}
			s.append("]\n");
		}

		return s.toString();
	}
	
	/**
	 * Converte os atributos de uma sessão para String
	 * 
	 * @param session
	 * @return
	 */
	public static String atributosToString(HttpSession session) {
		StringBuilder s = new StringBuilder(1000);

		Enumeration<?> reqAttrbNames = session.getAttributeNames();
		while (reqAttrbNames.hasMoreElements()) {
			String attrName = (String) reqAttrbNames.nextElement();
			s.append(attrName);
			s.append(" [");
			try {
				s.append(String.valueOf(session.getAttribute(attrName)));
			} catch (Exception e) {
				s.append("Erro ao obter valor de atributo:" + e);
			}
			s.append("]\n");
		}

		return s.toString();
	}
	
	/**
	 * Método que controla os erros
	 * 
	 * @param e
	 * @param req
	 * @param usuario
	 * @return
	 */
	public static String traceException(Throwable e, HttpServletRequest req, Usuario usuario) {
		
		Throwable cause = null;
		if (e.getCause() != null)
			cause = e.getCause();
		else
			cause = e;

		if (e instanceof ServletException)
			cause = ((ServletException) e).getRootCause();

		if (cause instanceof ServletException)
			cause = ((ServletException) cause).getRootCause();

		/**
		 * Exceções de violacão vem como ContraintViolationException
		 */
		if ( cause instanceof BatchUpdateException ) {
			cause = ((BatchUpdateException) cause).getNextException();
		}


		StringBuilder s = new StringBuilder(8000);

		s.append("\n\n");
		// Informações da host remoto
		s.append("Node name: ");
		s.append(AmbienteUtil.getNodeName());
		s.append("\n");
		s.append("Servidor do cluster: ");
		s.append(AmbienteUtil.getLocalName());
		s.append("\n");
		s.append("IP Bind: ");
		s.append(AmbienteUtil.getIPBind());
		s.append("\n");
		s.append("Balanceador: ");
		s.append(AmbienteUtil.getBalancerName());
		s.append("\n");
		s.append("Ambiente: ");
		s.append(AmbienteUtil.getAmbiente());
		
		s.append("\n\n");
		// Informações da host remoto
		if( req != null ){
			s.append("Endereço remoto:");
			s.append(req.getRemoteAddr());
			s.append("\n");
			s.append("Host remoto: ");
			s.append(req.getRemoteHost());
			s.append("\n");
			s.append("URL: ");
			s.append(req.getRequestURL() + "?" + req.getQueryString());
		}
		s.append("\n");
		s.append("Hora: ");
		s.append(new Date());

		s.append("\n\n");
		
		if(usuario != null){
			Usuario logado = (usuario.getUsuarioLogado() == null ? usuario : usuario.getUsuarioLogado());
			
			s.append("Usuário: "+logado.getNome()+" ("+logado.getLogin()+")</p>");
			s.append("\n");
			
			if(usuario.getUsuarioLogado() != null)
				s.append("Logado como: "+usuario.getNome()+" ("+usuario.getLogin()+")\n");
			
			if(logado.getRegistroEntrada() != null)
				s.append("Registro de Entrada: "+logado.getRegistroEntrada().getId()+"");
			
			s.append("\n");
		}
		else
			s.append("Portal Público");
		
		// Detalhes da exceção
		s.append("\n\n");
		s.append("===DADOS DA EXCEÇÃO DISPARADA=== ");
		s.append("\n");
		s.append("Exceção: ");
		s.append(e.toString());
		s.append("\n\n");

		/*
		 * if (e.getCause() == null) { s.append("STACK TRACE:"); s.append("\n");
		 * s.append(Arrays.toString(e.getStackTrace())); s.append("\n\n"); }
		 */

		// Detalhes da causa da exceção
		// cause = e.getCause();
		while (cause != null) {
			s.append("Cause: ");
			s.append(String.valueOf(cause) + "\n");
			s.append("CAUSE STACK TRACE:");
			s.append("\n");
			String trace = Arrays.toString(cause.getStackTrace());
			trace = trace.replace(",", "\n");
			s.append(trace);
			s.append("\n\n");

			cause = cause.getCause();
		}

		// Se for um servlet exception, imprime detalhes do root cause
		if (e instanceof ServletException) {
			ServletException sE = (ServletException) e;
			if (sE.getRootCause() != null) {
				s.append("Root cause: ");
				s.append(String.valueOf(sE.getRootCause()));
				s.append("\n\n");
				s.append("ROOT CAUSE STACK TRACE:");
				s.append("\n");
				String trace = Arrays.toString(sE.getRootCause()
						.getStackTrace());
				trace = trace.replace(",", "\n");
				s.append(trace);
				s.append("\n\n");
			}
		} else if (e instanceof BatchUpdateException
				&& ((BatchUpdateException) e).getNextException() != null) {
			s.append("Cause BATCH UPDATE EXCEPTION: ");
			s.append(String.valueOf(((BatchUpdateException) e)
					.getNextException()));
			s.append("\n\n");
		}

		if( req != null ){
			// Escreve parâmatros da requisição
			s.append("\n\n");
			s.append("===PARAMETROS DA REQUISIÇÃO=== ");
			s.append("\n");
			s.append(parametrosToString(req));
		}

		
		return s.toString();
	}

	public static String traceHtmlException(Throwable e, HttpServletRequest req, Usuario usuario) {
		return StringUtil.textoToHtml(traceException(e, req, usuario));
	}

	/**
	 * Retorna e exceção real encapsulada na exceção JSF
	 *
	 * @param e
	 * @return
	 */
	public static Throwable traceFacesException(ServletException e) {

		if (e.getRootCause() instanceof FacesException) {

			FacesException fe = (FacesException) e.getRootCause();
			Throwable cause = fe;
			Throwable real = fe;

			while ((cause = cause.getCause()) != null) {
				real = cause;
				if (cause.getClass().getName().indexOf("javax.faces") == -1)
					break;
			}

			return real;
		}
		return e;

	}
	
	/**
	 * Método responsável pela recuperação de erros
	 * 
	 * @param t
	 * @param req
	 * @param usuario
	 */
	public static void recuperarTraceErro(Throwable t, HttpServletRequest req, Usuario usuario){
		
		String trace = ErrorUtil.traceHtmlException(t, req,usuario);
		req.setAttribute("trace", trace);
		
		InitialContext ctx;
		try {
			ctx = new InitialContext();
			String ambiente = (String) ctx.lookup(ProjectStage.PROJECT_STAGE_JNDI_NAME);
			
			boolean valor = "Development".equals(ambiente) || "SystemTest".equals(ambiente);
			req.setAttribute("ambiente", valor);
		} catch (NamingException e) {
			//Erro não tratável
			e.printStackTrace();
		}
	}
}
