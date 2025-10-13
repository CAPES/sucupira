package br.gov.capes.sucupira.mobile.negocio;

import java.util.Date;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.mobile.dao.TokenAutenticacaoDao;
import br.gov.capes.sucupira.mobile.dominio.TokenAutenticacao;
import br.gov.capes.sucupira.mobile.util.TokenUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorSucupira;

/**
 * Entidade responsável validação de regras de negócio referente a autenticação de tokens
 * 
 * @author Thiago Adelino
 *
 */

@Stateless
public class ProcessadorTokenAutenticacao extends ProcessadorSucupira{
	
	/** Responsável pela consulta referente a autenticação de tokens */
	@Inject
	private TokenAutenticacaoDao dao;
	
	/**
	 * Método responsável pelo cadastro de tokens de usuário no mobile do Sucupira
	 * 
	 * @param token
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void cadastrarToken(TokenAutenticacao token) throws DAOException, NegocioException{
		
		TokenAutenticacao tokenBanco = dao.findTokenByUsuario(token.getIdUsuario(),token.getToken());
		
		if (ValidatorUtil.isNotEmpty(tokenBanco)){
			Date dataLimite = CalendarUtil.decrementarDias(TokenAutenticacao.VALIDADE_TOKEN_DIAS);
			
			if (dataLimite.after(tokenBanco.getData()))
				throw new NegocioException("O usuário possui um token cadastrado ainda válido.");
			else
				throw new NegocioException("O usuário possui um token cadastrado inválido.");
			
		} else {
			token.setData(new Date());
			save(token);
		}
	}
	
	/**
	 * Método responsável pela verificação de tokens no mobile do Sucupira
	 * 
	 * @param usuario
	 * @return
	 * @throws DAOException
	 */
	public TokenAutenticacao gerarResgatarToken(UsuarioSucupira usuario) throws DAOException {
		
		//TokenAutenticacao token = new TokenAutenticacao();
		TokenAutenticacao tokenBanco = dao.findTokenByUsuario(usuario.getId(),null);
		
		if(ValidatorUtil.isEmpty(tokenBanco))
			tokenBanco = new TokenAutenticacao();
			
			
		if( ValidatorUtil.isEmpty(tokenBanco.getToken()) || 
		    !TokenUtil.isTokenValido(usuario.getId(), tokenBanco.getToken(), dao)){
				
			tokenBanco.setId(tokenBanco.getId());
			tokenBanco.setIdUsuario(usuario.getId());
			tokenBanco.setToken(TokenUtil.gerarToken(usuario));
			tokenBanco.setData(new Date());
			save(tokenBanco);
		}
		
		return tokenBanco;
	}

}
