package br.gov.capes.arq.seguranca.helper;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.Serializable;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Map;
import java.util.Properties;

import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;

@Named
public class AutorizacaoHelper implements Serializable{

	public static final String TOKEN = "token";
	public static final String ACCESS_TOKEN = "access_token";
	public static final String TOKEN_TYPE = "token_type";
	
	private static final String AUTHORIZATION = "Authorization";
	private static final String TOKEN_TYPE_BEARER = "Bearer";
	private static final String CERTIFICATE_TYPE = "X509";
	private static final String CERTIFICADO_IDP_PROPERTY = "arquivoCertificadoIDP";
	
	public boolean isPossibilitaAutorizacao(HttpSession session) {
		
		if (session == null)
			return false;	
		
		Object tokenMap = session.getAttribute(TOKEN);
		return ValidatorUtil.isNotEmpty(tokenMap);
	}
	
	private void validaDadosNecessariosAutorizacao(HttpSession session) throws NegocioException {
		
		if (!isPossibilitaAutorizacao(session))
			throw new NegocioException("Ocorreu um erro ao realizar a autorização de acesso a plataforma.");
		
		Map<String,Object> tokenMap = (Map<String,Object>) session.getAttribute(TOKEN);
		
		if(!tokenMap.containsKey(TOKEN_TYPE) || !tokenMap.containsKey(ACCESS_TOKEN))
			throw new NegocioException("Ocorreu um erro ao realizar a autorização de acesso a plataforma.");
		
		String token_type = tokenMap.get(TOKEN_TYPE).toString();
		String token = tokenMap.get(ACCESS_TOKEN).toString();
		
		if(!token_type.equalsIgnoreCase(TOKEN_TYPE_BEARER) || ValidatorUtil.isEmpty(token))
			throw new NegocioException("Ocorreu um erro ao realizar a autorização de acesso a plataforma.");
	}
	
	public String getAccessToken(HttpSession session) throws NegocioException{
		
		validaDadosNecessariosAutorizacao(session);
		
		Map<String,Object> tokenMap = (Map<String,Object>) session.getAttribute(TOKEN);
		String token = tokenMap.get(ACCESS_TOKEN).toString();
		
		return token;
	}
	
	public String getUsuarioAccessToken(HttpSession session, Properties configuracoes) throws NegocioException{
		
		validaDadosNecessariosAutorizacao(session);
		
		Map<String,Object> tokenMap = (Map<String,Object>) session.getAttribute(TOKEN);
		String token = tokenMap.get(ACCESS_TOKEN).toString();
		
		Jws<Claims> claims = getJwsClaims(configuracoes, token);
		
		return claims.getBody().getSubject();
	}

	private Jws<Claims> getJwsClaims(Properties configuracoes, String token) throws NegocioException {
		FileInputStream fr;
		X509Certificate cert;
		Jws<Claims> claims;
		try {
			fr = new FileInputStream(configuracoes.getProperty(CERTIFICADO_IDP_PROPERTY));
			CertificateFactory cf = CertificateFactory.getInstance(CERTIFICATE_TYPE);
			cert = (X509Certificate) cf.generateCertificate(fr);
			claims = Jwts.parser().setSigningKey(cert.getPublicKey()).parseClaimsJws(token);
		} catch (FileNotFoundException | CertificateException e) {
			throw new NegocioException("Ocorreu um erro ao realizar a autorização de acesso a plataforma.",e);
		} catch (UnsupportedJwtException | MalformedJwtException | SignatureException | ExpiredJwtException e) {
			throw new NegocioException("Token inválido.",e);
		}
	
		return claims;
	}
	
	public boolean isPossibilitaAutorizacaoService(HttpServletRequest req) {
		
		String auth = req.getHeader(AUTHORIZATION);
		
		return ValidatorUtil.isNotEmpty(auth);
	}
	
	public String getUsuarioTokenService(HttpServletRequest req, HttpServletResponse res, Properties configuracoes) throws NegocioException{
		
		if (!isPossibilitaAutorizacaoService(req))
			return null;
		
		String auth = req.getHeader(AUTHORIZATION);
		validaNecessarioAutorizacaoService(auth);
		
		String[] token = auth.trim().split(" ");
		String tokenValue = token[1];
		
		Jws<Claims> claims = getJwsClaims(configuracoes, tokenValue);
		
		String sub = claims.getBody().getSubject();
		
		return sub;

	}

	private void validaNecessarioAutorizacaoService(String auth) throws NegocioException {
		String[] token = auth.trim().split(" ");
		
		if (token.length != 2)
			throw new NegocioException("Formato de token inválido.");
		
		String tokenPrefix = token[0];
		
		if(!tokenPrefix.equalsIgnoreCase(TOKEN_TYPE_BEARER))
			throw new NegocioException("Prefixo no valor do header 'Authorization' não encontrado.");
		
		String tokenValue = token[1];
		
		if(ValidatorUtil.isEmpty(tokenValue))
			throw new NegocioException("Token no valor do header 'Authorization' não encontrado.");
		
	}
	
}
