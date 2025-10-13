package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.Idioma;

/**
 * Classe Dao que centraliza as consultas referentes ao Idioma
 * 
 * @author Rafael Amorim
 *
 */
@Named
public class IdiomaDao extends GenericDao {
	
	/**
	 * Encontra o id do {@link Idioma} referente à sigla
	 * 
	 * @param sgIdioma
	 * @return
	 */
	public long findBySgIdioma(String sgIdioma){
		String hql =  "SELECT i.id FROM Idioma i WHERE " +
							" i.sgIdioma = :sgIdioma"; 
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("sgIdioma", sgIdioma);
		Long idioma = (Long) q.getSingleResult();
		
		return idioma;
	}
	
	/**
	 * Método que realiza a consulta de {@link Idioma} com base no nome
	 * 
	 * @param nomeIdioma
	 * @return
	 */
	public Idioma findByNome(String nomeIdioma) {
		
		try{
			String hql = " SELECT idioma " +
						 " FROM Idioma idioma " +
						 " WHERE idioma.nmIdioma = :nomeIdioma ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("nomeIdioma", nomeIdioma);
			q.setMaxResults(1);
			return (Idioma) q.getSingleResult();
			
		} catch(NoResultException nre) {
			return null;
		}
	}
	
	/**
	 * Retorna a lista de {@link Idioma} existentes
	 * 
	 * @return
	 */
	public List<Idioma> findAllIdioma(){
	
		String hql = " SELECT idioma.id, idioma.nmIdioma " +
					 " FROM Idioma idioma " +
					 " ORDER BY idioma.nmIdioma ";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Idioma> idiomas = new ArrayList<Idioma>();
		
		for(int i = 0; i < lista.size(); i++){
			Idioma idioma = new Idioma();
			Object[] obj = (Object[]) lista.get(i);
			
			idioma.setId((Long)obj[0]);
			idioma.setNmIdioma((String)obj[1]);
			
			idiomas.add(idioma);
		}
		
		return idiomas;
	
	}
	
	/**
	 * Retorna uma lista {@link Idioma} baseado no nome
	 * 
	 * @param nome
	 * @return
	 */
	public List<Idioma> findListIdiomaByNome(String nome){
		String hql = "SELECT DISTINCT(i.id), i.nmIdioma " +
				"FROM Idioma i " +
				"WHERE "+SQLUtil.gerarLikeSemAcentos("i.nmIdioma", ":nome")+
				"ORDER BY i.nmIdioma";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Idioma> idiomas = new ArrayList<Idioma>();
		
		for(int i = 0; i < lista.size(); i++){
			Idioma idioma = new Idioma();
			
			Object[] obj = (Object[]) lista.get(i);
			
			idioma.setId((Long)obj[0]);
			idioma.setNmIdioma((String)obj[1]);
			
			idiomas.add(idioma);
		}
		
		return idiomas;
	}
	
}