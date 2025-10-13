package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.CNAEClasse;

/**
 * Responsável realizar as consultas referentes a CNAE
 * 
 * @author Thalisson Muriel
 *
 */
public class CNAEDao extends GenericDao{
	
	/**
	 * Recupera o {@link CNAEClasse} pelo código
	 * 
	 * @param codigo
	 * @return
	 */
	public CNAEClasse findByCodigo(String codigo){
		String hql = "SELECT DISTINCT(cnae.id) " +
				"FROM CNAEClasse cnae " +
				"WHERE cnae.cdClasseCNAE = :codigo ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("codigo", codigo);
		
		CNAEClasse resultado = new CNAEClasse();
		resultado.setId((long) q.getSingleResult());
		
		return resultado;
	}

	/**
	 * Retorna todas as {@link CNAEClasse} de forma projetada
	 * 
	 * @param codigo
	 * @return
	 */
	public List<CNAEClasse> findAllProjetado(){
		String hql = 	" SELECT cnae.id, cnae.nmClasseCNAE " +
						" FROM CNAEClasse cnae " +
				        " ORDER BY cnae.nmClasseCNAE";
		
		Query q = getEntityManager().createQuery(hql);

		List<CNAEClasse> classes = new ArrayList<CNAEClasse>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			CNAEClasse cnae = new CNAEClasse();
			cnae.setId((Long) obj[0]);
			cnae.setNmClasseCNAE((String)obj[1]);
			
			classes.add(cnae);
		}
		
		return classes;
	}
}
