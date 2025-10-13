package br.gov.capes.sucupirabase.jsf.filter;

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
import javax.servlet.http.HttpSession;

@WebFilter("/public/*")
public class PublicFilter implements Filter {

	private static final String[] ACESSO_PUBLICO_VERIFICADO;
	
	private static final String[] ACESSO_PUBLICO_LOGADO;
	
	static {
		ACESSO_PUBLICO_VERIFICADO = new String[]{
			"/public/proposta/formProposta",
			"/public/proposta/comprovanteParcialImpressao",
			"/public/proposta/comprovanteParcialProposta"
		};
		ACESSO_PUBLICO_LOGADO = new String[] {
			"/public/avaliacao/",
			"/public/diligencia/",
			"/public/minter_dinter/",
			"/public/proposta/"
		};
	}
	
	@Override
	public void init(FilterConfig filterConfig) throws ServletException {

	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		
		HttpServletResponse res = (HttpServletResponse) response;
		HttpServletRequest req = (HttpServletRequest) request;
		
		String reqUrl = req.getRequestURI();

		/* Se estiver acessando o APCN e Minter/Dinter, obriga existir um usuário público logado. */
		if(!isItensAcessoPublicoPermitido(reqUrl)
				&& isItensAcessoPublicoLogado(reqUrl) 
				&& !existeUsuarioPublicoLogado(req.getSession())){
			
			req.getRequestDispatcher("/public/index.jsf").forward(req, res);
			return;
		}

		chain.doFilter(request, response);
	}
	
	@Override
	public void destroy() {

	}
	
	private boolean isItensAcessoPublicoLogado(String reqUrl) {
		
		for (String urlLogado : ACESSO_PUBLICO_LOGADO) {
			if (reqUrl.contains(urlLogado))
				return true;
		}
		return false;
	}

	private boolean isItensAcessoPublicoPermitido(String reqUrl) {
		for (String urlLogado : ACESSO_PUBLICO_VERIFICADO) {
			if (reqUrl.contains(urlLogado))
				return true;
		}
		return false;
	}
	
	public boolean existeUsuarioPublicoLogado(HttpSession httpSession){
		return httpSession != null && httpSession.getAttribute("usuarioPublico") != null;
	}

}
