/**
 * 
 */
package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dominio.NaturezaProjeto;

/**
 * DAO que realiza a persistência das naturezas de projetos
 * 
 * @author Daniel Cunha
 *
 */
public class NaturezaProjetoDao extends GenericDao{
	
	
	public NaturezaProjeto findBySigla(String sigla) {
		String hql = " SELECT natureza FROM NaturezaProjeto natureza " +
					 " WHERE lower(natureza.sigla) = :sigla ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("sigla", sigla.toLowerCase());
		q.setMaxResults(1);
		List<NaturezaProjeto> resultados = q.getResultList();
		
		if(!ValidatorUtil.isEmpty(resultados)){
			return resultados.get(0);
		}
		
		return null;
	}
	
	/**
	 * Responsável por encontrar as {@link NaturezaProjeto} pelo nome
	 * 
	 * @param nome
	 * @return
	 */
	public NaturezaProjeto existeNaturezaByName(String nome){
		String hql = "SELECT natureza.id " +
				"FROM NaturezaProjeto natureza " +
				"WHERE lower(natureza.nome) = :nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toLowerCase());
		
		List<Long> lista = q.getResultList();
		for(Long id : lista){						
			NaturezaProjeto t = new NaturezaProjeto();
			t.setId(id);			
			return t;
		}		
		return null;
	}
	
	/**
	 * Busca todas as {@link NaturezaProjeto} ativas de forma projetada para o combo
	 * 
	 * @return
	 */
	public List<NaturezaProjeto> findAllAtivosProjetado(){
		String hql = "SELECT natureza.id, natureza.nome " +
				"FROM NaturezaProjeto natureza " +
				"WHERE natureza.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<NaturezaProjeto> naturezas = new ArrayList<NaturezaProjeto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			NaturezaProjeto n = new NaturezaProjeto();
			n.setId((Long)obj[0]);
			n.setNome((String)obj[1]);
			
			naturezas.add(n);
		}
		
		return naturezas;
	}
	
}
