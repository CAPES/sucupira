package br.gov.capes.sucupira.qualis.dao;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dominio.ArquivoPublicoQualis;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class ArquivoPublicoQualisDao extends GenericDao{
	
	/**
	 * 
	 * @param idEvento
	 * @param areas
	 * @return
	 */
	public List<ArquivoPublicoQualis> findByEventoAreas(long idEvento, List<AreaAvaliacao> areas){
		String hql = "SELECT arquivo " +
				"FROM ArquivoPublicoQualis arquivo " +
				"WHERE arquivo.evento.id = :idEvento ";
		
		if(isNotEmpty(areas))
			hql += "AND " + SQLUtil.gerarStringInPersistDB("arquivo.area.id", areas);
		else
			hql += "AND arquivo.area IS NULL";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<ArquivoPublicoQualis> lista = q.getResultList();
		
		return lista;
	}
	
	/**
	 * 
	 * @param idEvento
	 * @return
	 */
	public ArquivoPublicoQualis findArquivoUnicoTodasClassificacoes(long idEvento){
		try {
			String hql = "SELECT arquivo " +
					"FROM ArquivoPublicoQualis arquivo " +
					"WHERE arquivo.evento.id = :idEvento " +
					"AND arquivo.area IS NULL";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEvento", idEvento);
			
			ArquivoPublicoQualis arquivo = (ArquivoPublicoQualis)q.getSingleResult();
			
			return arquivo;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * 
	 * @param idEvento
	 * @param areas
	 * @return
	 */
	public Map<AreaAvaliacao, ArquivoPublicoQualis> findArquivosGroupByArea(long idEvento, Collection<AreaAvaliacao> areas){
		String hql = "SELECT arquivo " +
				"FROM ArquivoPublicoQualis arquivo " +
				"WHERE arquivo.evento.id = :idEvento " +
				"AND " + SQLUtil.gerarStringInPersistDB("arquivo.area.id", areas);
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<ArquivoPublicoQualis> lista = q.getResultList();
		
		Map<AreaAvaliacao, ArquivoPublicoQualis> mapaArquivos = new HashMap<AreaAvaliacao, ArquivoPublicoQualis>();
		
		for(ArquivoPublicoQualis a : lista)
			if(!mapaArquivos.containsKey(a.getArea()))
				mapaArquivos.put(a.getArea(), a);
		
		return mapaArquivos;
	}
	
}