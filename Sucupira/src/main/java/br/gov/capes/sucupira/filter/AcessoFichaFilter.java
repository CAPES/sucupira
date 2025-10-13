package br.gov.capes.sucupira.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.helper.AcessoFichaHelper;

/**
 * Servlet Filter implementation class AcessoFichaFilter
 */
@WebFilter(urlPatterns={
		"/avaliacao/preenchimentoFichaAvaliacao/formPreenchimentoFicha.jsf", 
		"/avaliacao/reconsideracao/formPreenchimentoFicha.jsf"})
public class AcessoFichaFilter implements Filter {
	
	private Logger log = LoggerFactory.getLogger(AcessoFichaFilter.class);
	
    public AcessoFichaFilter() {
		// Auto-generated constructor
    }

	public void destroy() {
		// Metodo criado pela interface Filter
	}

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

		HttpServletResponse res = (HttpServletResponse) response;
		HttpServletRequest req = (HttpServletRequest) request;
		
		AcessoFichaHelper helper = null;
		try {
			helper = new AcessoFichaHelper(req, log);
		} catch (NegocioException e1) {
			log.error("Erro ao inicial analise de acesso a ficha");
			throw new ServletException(e1);
		}
		
		if (!helper.isDuploFatorAcessoFichaHabilitada()) {
			chain.doFilter(request, response);
			return;
		}
		
		String sessionId = req.getSession().getId();
		Object codigo = req.getSession().getAttribute(AcessoFichaHelper.ACESSO_FICHA_KEY);
		
		if (ValidatorUtil.isEmpty(codigo)) {
			log.debug("SessionID: "+sessionId+" - Não possui codigo de acesso na sessão.");
			boolean isReconsideracao = req.getRequestURL().indexOf("reconsideracao") > -1;
			
			req.getRequestDispatcher(AcessoFichaHelper.ACESSO_FICHA_URL+"?reconsideracao="+isReconsideracao).forward(req, res);
			return;
		} 
		
		if (!isAJAXRequest(req)) {
			log.debug("SessionID: "+sessionId+" - Possui timestamp de acesso na sessão: "+codigo);
			
			int ttl = helper.getParametroTempoMaximoDeSessao();
			
			log.debug("SessionID: "+sessionId+" - TTL do codigo de acesso: "+ttl);
			
			Long longAcesso = (Long) codigo;
			long duracaoSegundos = helper.calculaTempoDeSessaoDecorridoEmSegundos(longAcesso);
			
			log.debug("SessionID: "+sessionId+" - Tempo decorrido em segundos: "+duracaoSegundos);
			if (duracaoSegundos >= ttl) {
				log.info("SessionID: "+sessionId+" - Removendo codigo da sessão");
				req.getSession().removeAttribute(AcessoFichaHelper.ACESSO_FICHA_KEY);
			}
		}
		
		// pass the request along the filter chain
		chain.doFilter(request, response);
	}

	private boolean isAJAXRequest(HttpServletRequest request) {
		boolean check = false;
		String facesRequest = request.getHeader("Faces-Request");
		if (facesRequest != null && facesRequest.equals("partial/ajax")) {
			check = true;
		}
		return check;
	}
	
	/**
	 * @see Filter#init(FilterConfig)
	 */
	public void init(FilterConfig fConfig) throws ServletException {

	}

}
