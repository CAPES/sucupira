package br.gov.capes.sucupira.mobile.dao;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.mobile.dominio.TokenAutenticacao;

/**
 * Entidade responsável pela consulta dos tokens
 * 
 * @author Thiago Adelino
 *
 */
public class TokenAutenticacaoDao extends GenericDao {

	public TokenAutenticacao findTokenByUsuario (Long idUsuario, String token){
		try{
			boolean whereUsuario = (idUsuario != null && idUsuario > 0) ? Boolean.TRUE : Boolean.FALSE;
			boolean whereToken = (ValidatorUtil.isNotEmpty(token)) ? Boolean.TRUE : Boolean.FALSE;
			
			String sql = "SELECT tokenAuth " +
					" FROM TokenAutenticacao tokenAuth " +
					" WHERE 1 = 1 ";
			
			if (whereUsuario)
				sql += " AND tokenAuth.idUsuario = :idUsuario ";
			if (whereToken)
				sql += " AND tokenAuth.token = :token ";
			
			Query q = getEntityManager().createQuery(sql);
			
			if (whereUsuario)
				q.setParameter("idUsuario", idUsuario);
			if (whereToken)
				q.setParameter("token", token);
			
			q.setMaxResults(1);
			
			return (TokenAutenticacao) q.getSingleResult();
		}catch(NoResultException nre){
			return null;
		}
	}
	
	public TokenAutenticacao findUsuarioByToken(String token){
		try{
			boolean whereToken = (ValidatorUtil.isNotEmpty(token)) ? Boolean.TRUE : Boolean.FALSE;
			
			String sql = "SELECT tokenAuth " +
					" FROM TokenAutenticacao tokenAuth " +
					" WHERE 1 = 1 ";
			
			if (whereToken)
				sql += " AND tokenAuth.token = :token ";
			
			Query q = getEntityManager().createQuery(sql);
			
			if (whereToken)
				q.setParameter("token", token);
			
			q.setMaxResults(1);
			
			return (TokenAutenticacao) q.getSingleResult();
		}catch(NoResultException nre){
			return null;
		}
	}
}
