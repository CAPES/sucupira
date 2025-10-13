package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.NaturezaJuridica;

/**
 * Responsável realizar as consultas que diz respeito a Natureza Jurídica
 * 
 * @author Caio César
 *
 */
public class NaturezaJuridicaDao extends GenericDao{
	
	/**
	 * Recupera {@link NaturezaJuridica} pelo código
	 * 
	 * @param codigo
	 * @return
	 */
	public NaturezaJuridica findByCodigo(String codigo){
		String hql = "SELECT n " +
				"FROM NaturezaJuridica n " +
				"WHERE n.cdNaturezaJuridica = '"+codigo+"' ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<NaturezaJuridica> lista = q.getResultList();
		
		if(lista.isEmpty())
			return null;
		
		return lista.get(0);
	}

	/**
	 * Retorna todas {@link NaturezaJuridica} de forma projetada
	 * 
	 * @return
	 */
	public List<NaturezaJuridica> findAllProjetado(){
		String hql = "SELECT n.id, n.nmNaturezaJuridica " +
				"FROM NaturezaJuridica n ";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<NaturezaJuridica> naturezas = new ArrayList<NaturezaJuridica>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj: lista){
			
			NaturezaJuridica n = new NaturezaJuridica();
			n.setId((Long)obj[0]);
			n.setNmNaturezaJuridica((String)obj[1]);
			
			naturezas.add(n);
		}
		
		return naturezas;
	}
}
