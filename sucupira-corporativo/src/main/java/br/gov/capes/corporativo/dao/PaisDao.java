package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pais;

/**
 * Responsável realizar as consultas que diz respeito ao País
 * 
 * @author Thalisson Muriel
 *
 */
public class PaisDao extends GenericDao{
	
	/**
	 * Recupera o {@link Pais} de acordo com o nome
	 * 
	 * @param nome
	 * @return
	 */
	public List<Pais> findByNome(String nome){
		String hql = " SELECT DISTINCT pais.id, pais.nmPais " +
				" FROM Pais pais " +
				" WHERE "+SQLUtil.gerarLikeSemAcentos("pais.nmPais", ":nome")+
				" ORDER BY pais.nmPais";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<Pais> paises = new ArrayList<Pais>();
		
		for(int i = 0; i < lista.size(); i++){
			Pais pais = new Pais();
			
			Object[] obj = (Object[]) lista.get(i);
			
			pais.setId((Long)obj[0]);
			pais.setNmPais((String)obj[1]);
			
			paises.add(pais);
		}
		
		return paises;
	}
	
	/**
	 * Retorna o {@link Pais} baseado no id
	 * 
	 * @param excluir
	 * @param ids
	 * @return
	 */
	public List<Pais> findByIds(boolean inside, long[] ids){
		String hql = 	" SELECT DISTINCT pais.id, pais.nmPais " +
						" FROM Pais pais ";
		
		if(ids.length > 0)
			hql += " WHERE pais.id " + (inside ? " IN " : " NOT IN ") + SQLUtil.gerarStringIn(ids);
		
		hql += " ORDER BY pais.nmPais ";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<Pais> paises = new ArrayList<Pais>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Pais p = new Pais();
			p.setId((Long)obj[i++]);
			p.setNmPais((String)obj[i++]);
			
			paises.add(p);
		}
		
		return paises;
	}

	/**
	 * Método que recupera as siglas dos {@link Pais} e coloca em um mapa, onde a 
	 * chave é a sigla, e o valor é o id do país na base
	 * 
	 * @return
	 */
	public Map<String, Long> findMapaAllSiglaPais() {
		
		String hql = " SELECT pais.cdPaisIso, pais.id FROM Pais pais ";
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		Map<String, Long> mapa = new HashMap<String, Long>();
		
		for(Object[] obj: result){
			int i = 0;
			mapa.put((String)obj[i++], (Long)obj[i++]);
		}
		
		return mapa;
	}
	
	/**
	 * Recupera todos os {@link Pais} em ordem alfabética
	 * 
	 * @return
	 */
	public List<Pais> findAllOrdenadoNome(){
		
		String hql = " SELECT p FROM Pais p ORDER BY p.nmPais ";
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<Pais> lista = q.getResultList();
		
		return lista;
		
	}
	
	public Pais findByIdOrCodigoIso(long id, String codigo){
		
		String hql = " SELECT p FROM Pais p WHERE 1=2 ";
		
		if (id > 0) {
			hql += " OR p.id = :id ";
		}
		
		if (ValidatorUtil.isNotEmpty(codigo)) {
			hql += " OR p.cdPaisIso = :codigo ";
		}
		
		Query q = getEntityManager().createQuery(hql);
		
		if (id > 0) {
			q.setParameter("id", id);
		}
		
		if (ValidatorUtil.isNotEmpty(codigo)) {
			q.setParameter("codigo", codigo);
		}
		
		try {
			return (Pais) q.getSingleResult();
		} catch (NoResultException | NonUniqueResultException e) {
			return null;
		}
		
	}

}
