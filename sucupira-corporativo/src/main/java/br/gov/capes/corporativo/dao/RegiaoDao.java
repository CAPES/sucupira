package br.gov.capes.corporativo.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.Regiao;

/**
 * Entidade responsável por realizar as consultas referentes a Região
 * 
 * @author Jusabe Samuel
 *
 */
public class RegiaoDao  extends GenericDao{

	/**
	 * Método responsável por recuperar todas as {@link Regiao} de forma projetada
	 * 
	 * @return
	 */
	public List<Regiao> findAllProjetado(){
		
		String sql = " SELECT r.id, r.nmRegiao "
					+ " FROM Regiao r "
					+ " ORDER BY r.nmRegiao ";
		
		Query q = getEntityManager().createQuery(sql);
		
		List<Regiao> retorno = new ArrayList<Regiao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			Regiao r = new Regiao();
			r.setId((Long)obj[0]);
			r.setNmRegiao((String)obj[1]);
			
			retorno.add(r);
		}
		
		return retorno;
	}
}
