package br.gov.capes.arq.seguranca.helper;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.eclipse.jetty.client.HttpClient;
import org.eclipse.jetty.client.api.ContentResponse;
import org.eclipse.jetty.http.HttpStatus;
import org.eclipse.jetty.util.ssl.SslContextFactory;

import com.google.common.base.Throwables;
import com.google.gson.Gson;

import br.gov.capes.seguranca.FalhaDeSistema;
import br.gov.capes.seguranca.autenticacao.sp.FiltroProtetorRecursos;
import br.gov.capes.seguranca.autenticacao.sp.oauth2.Constants;
import br.gov.capes.seguranca.util.CodecUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;

@SuppressWarnings("serial")
public class AuthorizationCodeEndpoint extends HttpServlet implements Constants {
	protected Properties configuracoes;

	@Override
	public void init(ServletConfig config) throws ServletException {
		String ArquivoConfiguracao = config.getServletContext().getInitParameter("arquivoConfiguracao");
		try {
			configuracoes = new Properties();
			configuracoes.load(new FileInputStream(System.getProperty("arquivos") + "/" + ArquivoConfiguracao));
		} catch (Exception e) {
			Throwables.propagate(e);
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		HttpClient httpClient = null;
		try {
			
			String urlIdpOauth = configuracoes.getProperty("idp.oauth.url");
			String outhUrlCode = configuracoes.getProperty("oauth.url.code");
			
			//Caso não tenha IDP mapeado ou não tenha URL para troca do código, então faz nada
			if(StringUtils.isEmpty(urlIdpOauth) || StringUtils.isEmpty(outhUrlCode)){
				return;
			}
			
			String code = req.getParameter(CODE);
			String state = req.getParameter(STATE);

			SslContextFactory sslContextFactory = new SslContextFactory();
			httpClient = new HttpClient(sslContextFactory);
			httpClient.start();

			String url = String.format(	"%s?grant_type=authorization_code&code=%s&redirect_uri=%s&client_id=%s",
										urlIdpOauth, 
										code,
										CodecUtils.urlEncode(outhUrlCode),
										configuracoes.getProperty("provedorServico"));

			ContentResponse response = httpClient.POST(url).send();
			if (response.getStatus() == HttpStatus.INTERNAL_SERVER_ERROR_500) {
				throw new FalhaDeSistema("Código de autorização inválido ou expirado");
			}

			Gson gson = new Gson();
			Map<String, Object> json = gson.fromJson(response.getContentAsString(), HashMap.class);

			Jws<Claims> jws = getJwtClaims((String) json.get(ACCESS_TOKEN));

			req.getSession().setAttribute(FiltroProtetorRecursos.ATRIBUTO_AUTENTICACAO, jws);
			req.getSession().setAttribute(TOKEN, json);
			req.getSession().setAttribute(AUTHORIZATION_CODE, code);

			resp.sendRedirect(CodecUtils.urlDecode(state));
		} 
		catch (Exception e) {
			Throwables.propagate(e);
		}
		finally{
			if (httpClient != null)
				try {
					httpClient.stop();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
		}
	}

	/**
	 * Faz o parsing de um token JWT. No parsing, todas as validações
	 * (expiração, assinatura, etc) necessárias são realizadas.
	 */
	private Jws<Claims> getJwtClaims(String token) {
		try {
			FileInputStream fr = new FileInputStream(configuracoes.getProperty("arquivoCertificadoIDP"));
			CertificateFactory cf = CertificateFactory.getInstance("X509");
			X509Certificate cert = (X509Certificate) cf.generateCertificate(fr);
			return Jwts.parser().setSigningKey(cert.getPublicKey()).parseClaimsJws(token);
		} catch (Exception e) {
			Throwables.propagate(e);
		}
		return null;
	}
}
