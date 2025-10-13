package br.gov.capes.sucupira.mobile.filter;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.faces.application.ResourceHandler;
import javax.inject.Inject;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.http.HttpStatus;
import org.jboss.resteasy.util.HttpResponseCodes;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.seguranca.dominio.RegistroEntrada;
import br.gov.capes.arq.seguranca.helper.ArquivoConfiguracaoHelper;
import br.gov.capes.arq.seguranca.helper.AutorizacaoHelper;
import br.gov.capes.arq.seguranca.log.ProcessadorLog;
import br.gov.capes.arq.seguranca.log.ServiceLogConsumer;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.sucupira.mobile.dao.TokenAutenticacaoDao;
import br.gov.capes.sucupira.mobile.util.TokenUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;
import br.gov.capes.sucupirabase.seguranca.acesso.AcessoMenu;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorLogon;



/**
 * ENtidade responsável pelas ações de operação do Mobile
 * 
 * @author Thiago Adelino
 *
 */
@WebFilter("/rest/*")
public class MobileFilter implements Filter{
	
	/** Responsável pelas operações de persistência de logs */
	@EJB
	private ProcessadorLog processadorLog;
	
	/** Responsável pelas consultas de tokens */
	@Inject
	private TokenAutenticacaoDao tokenDao;
	
	@Inject
	private IdentificadorRegistradoDao irDao;
	
	@Inject
	private AutorizacaoHelper autorizacaoHelper;
	
	private ArquivoConfiguracaoHelper arquivoConfigHelper;
	
	/** Responsável pelo consumo e registro de logs */
	private ServiceLogConsumer logConsumer;
	
	/** Indica o número máximo de requisições */
	private int numMaximoRequisicoesConcorrentes;

	@EJB
	private ProcessadorLogon processador;
	
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		
		HttpServletResponse res = (HttpServletResponse) response;
		HttpServletRequest req = (HttpServletRequest) request;
		//Valida se os serviços para o mobile pro reitor estão habilitados
		
		req.setAttribute("resource", ResourceHandler.RESOURCE_IDENTIFIER);
		
		String requestId = System.currentTimeMillis() + req.toString();

		@SuppressWarnings("unchecked")
		List<String> lista = (List<String>) req.getSession().getAttribute("responses_waiting");
		
		if (lista == null) {
			lista = new ArrayList<String>();
			req.getSession().setAttribute("responses_waiting", lista);
		}
		
		int nVersao = 0;
		String linkAppStore = "";
		

		try{
			nVersao = ParametroHelper.getInstance().getParametroInt( ParametrosGerais.VERSAO_PROTOCOLO_SUPORTE_MOBILE_PRO_REITOR );
			linkAppStore = ParametroHelper.getInstance().getParametro(ParametrosGerais.LINK_APP_STORE);
		}catch(Exception e){
		}
		
		try {
			
			res.addIntHeader("vprotocolo", nVersao);
			res.addHeader("linkAppStore", linkAppStore);
			String reqUrl = req.getRequestURI();
			//Caso seja o serviço de login, não faz validação relativa ao token de autenticação.
			boolean contemUrlLogon = reqUrl.contains("/rest/logon/");
			
			//Caso seja a operação de logar como, realizar a validação de token.
			boolean urlLogarComo = reqUrl.contains("/rest/logon/logarComo/");
			
			if(!contemUrlLogon || urlLogarComo){
				boolean validaTokenSucupira = validarTokenAutenticacaoSucupira(req, res);
				boolean validaTokenSSO = validaTokenAutenticacaoSSO(req, res);
				
				if(!validaTokenSSO&&!validaTokenSucupira)
					throw new NegocioException("Token Inválido.");
			}
			validarJsonProReitorAtivo(req, res);
			
			
			if (!isAjaxRequest(req, res)) {
				lista.add(requestId);
			}
			
			if ( lista.size() >  numMaximoRequisicoesConcorrentes ) {
				lista.remove(requestId);
				req.getRequestDispatcher("/WEB-INF/paginas/excesso_requisicoes.jsfs").forward(req, res);
				return;
			}
			res.setStatus(HttpStatus.SC_OK);
			chain.doFilter(request, response);
		} catch (NegocioException ne){
			res.sendError(HttpResponseCodes.SC_FORBIDDEN,ne.getMessage());

		} catch (Exception e) {
			e.printStackTrace();
			res.sendError(HttpResponseCodes.SC_INTERNAL_SERVER_ERROR);

		} finally {
			lista.remove(requestId);
			
		}
	}
	
	
	private boolean validarTokenAutenticacaoSucupira(HttpServletRequest req, HttpServletResponse res){
		String header = req.getHeader("token");
		 
		return TokenUtil.validaTokenUsuario(header, tokenDao, null);
	}
	
	private boolean validaTokenAutenticacaoSSO(HttpServletRequest req, HttpServletResponse res) throws FileNotFoundException, NegocioException{
		
		if (!autorizacaoHelper.isPossibilitaAutorizacaoService(req))
			return false;
		
		String sub = null;
		RegistroEntrada registro = new RegistroEntrada();
	
		sub = autorizacaoHelper.getUsuarioTokenService(req, res, arquivoConfigHelper.getConfiguracoes());

		registro.setIp(req.getRemoteAddr());
		registro.setServidor(req.getRemoteHost());
		if (ValidatorUtil.isNotEmpty(req.getHeader("user-agent")))
			registro.setNavegador(req.getHeader("user-agent"));
		else
			registro.setNavegador("NÃO INFORMADO");
		
		try {
			UsuarioSucupira usuario = BeanUtil.getBean(ProcessadorLogon.class).realizarLogin(sub, registro);
			AcessoMenu acessoMenu = new AcessoMenu(usuario);
			usuario = acessoMenu.getDados().getUsuario();
			usuario.organizarTransacoes();
			
			if(!usuario.isUsuario() || !usuario.isPossuiAcessoModulos()){
				throw new NegocioException("O usuário não possui acesso ao sistema.");
			}
			
			BeanUtil.getBean(UsuarioLogadoService.class).setUsuarioSucupira(usuario);
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao registrar o usuário na plataforma.",e);
		} 
		
		return true;
	}
	/**
	 * Método responsável pela a verificação de acesso do mobile
	 * 
	 * @param req
	 * @param res
	 * @throws DAOException
	 * @throws Exception
	 */
	private void validarJsonProReitorAtivo(HttpServletRequest req, HttpServletResponse res) throws DAOException, Exception {

		try{
			if(!ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.ACESSO_MOBILE_PRO_REITOR))
				throw new Exception("Acesso não permitido.");
		}catch(Exception e){
			throw new Exception("Sistema não configurado para mobile.");
		}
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
		
		arquivoConfigHelper = new ArquivoConfiguracaoHelper(filterConfig.getServletContext().getInitParameter("arquivoConfiguracao"));
	}
	@Override
	public void destroy() {
		// TODO Auto-generated method stub
		
	}

	/**
	 * Verifica se o token é válido
	 * 
	 * @param idUsuario
	 * @param token
	 * @return
	 */
	public boolean isTokenValido(long idUsuario, String token){
		return TokenUtil.isTokenValido(idUsuario, token, tokenDao);
	}
}
