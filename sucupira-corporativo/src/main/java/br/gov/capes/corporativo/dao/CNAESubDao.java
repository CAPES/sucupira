package br.gov.capes.corporativo.dao;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.CNAESubClasse;

/**
 * Responsável realizar as consultas referentes a sub classe CNAE
 * 
 * @author Thalisson Muriel
 *
 */
public class CNAESubDao extends GenericDao{
	
	/**
	 * Recupera o {@link CNAESubClasse} pelo código
	 * 
	 * @param codigo
	 * @return
	 */
	public CNAESubClasse findByCodigo(String codigo){
		String hql = "SELECT DISTINCT(cnae.id) " +
				"FROM CNAESubClasse cnae " +
				"WHERE cnae.cdSubClasseCNAE = :codigo ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("codigo", codigo);
		
		
		CNAESubClasse resultado = new CNAESubClasse();
		resultado.setId((long) q.getSingleResult());
		return resultado;
	}

}
