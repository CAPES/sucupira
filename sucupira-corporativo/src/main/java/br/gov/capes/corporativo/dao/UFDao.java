package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * DAO responsável em centralizar as consultas referentes ao UF (União Federativa)
 * 
 * @author Mário Melo
 *
 */
@SuppressWarnings("serial")
public class UFDao extends GenericDao{
	
	/**
	 * Retorna as {@link Uf} de forma projetada
	 * 
	 * @return
	 */
	public List<Uf> findAllProjetada(long idRegiao) {
		String hql = " SELECT uf.id, uf.nmUf, uf.sgUf " +
					" FROM Uf uf " +
					" WHERE uf.pais.id = :idPais ";
		
		if(idRegiao > 0)
			hql += " AND uf.regiao.id = :idRegiao ";
		
		hql += " ORDER BY uf.nmUf";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPais", Pais.PAIS_BRASIL);
		if(idRegiao > 0)
			q.setParameter("idRegiao", idRegiao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Uf> ufs = new ArrayList<Uf>();
		
		for(Object[] obj :  lista){
			int i = 0;
			
			Uf uf = new Uf();
			
			uf.setId((Long)obj[i++]);
			uf.setNmUf((String) obj[i++]);
			uf.setSgUf((String) obj[i++]);
			
			ufs.add(uf);
		}
		
		return ufs;
	}
	
	/**
	 * Retorna as {@link Uf} de forma projetada
	 * 
	 * @return
	 */
	public List<Uf> findAllProjetadaByPais(long idPais) {
		String hql = " SELECT uf.id, uf.nmUf, uf.sgUf " +
					" FROM Uf uf " +
					" WHERE uf.pais.id = :idPais " +
					" ORDER BY uf.nmUf";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPais", idPais);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<Uf> ufs = new ArrayList<Uf>();
		
		for(Object[] obj :  lista){
			int i = 0;
			
			Uf uf = new Uf();
			
			uf.setId((Long)obj[i++]);
			uf.setNmUf((String) obj[i++]);
			uf.setSgUf((String) obj[i++]);
			
			ufs.add(uf);
		}
		
		return ufs;
	}
	
	public Uf findByMunicipio(long idMunicio) {
		String hql = "SELECT u FROM Municipio m JOIN m.uf u JOIN u.pais p WHERE m.id = :id";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("id", idMunicio);
		
		return (Uf) q.getSingleResult();
	}
}
