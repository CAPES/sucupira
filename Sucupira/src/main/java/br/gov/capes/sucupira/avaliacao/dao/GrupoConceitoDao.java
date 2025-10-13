package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;

/**
 * Responsável realizar as consultas que diz respeito aos Grupos de Conceito
 * 
 * @author Cristiano Gomes
 *
 */
public class GrupoConceitoDao extends GenericDao {

	/**
	 * Responsável por recuperar todos os {@link GrupoConceito} ativos
	 * 
	 * @param paginacao
	 * @return
	 */
	public List<GrupoConceito> findAllAtivo(PaginacaoListagem paginacao){
		String hql1 = " SELECT grupo ";
		String hql2 = " FROM GrupoConceito grupo " +
					  " WHERE grupo.ativo = TRUE ";
		
		Query q = getEntityManager().createQuery(hql1 + hql2);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(grupo.id) " + hql2);
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		return q.getResultList();
	}
	
	/**
	 * Responsável por recupar todos os {@link ItemGrupoConceito}
	 * 
	 * @param idGrupo
	 * @return
	 */
	public List<ItemGrupoConceito> findAllByGrupo(Long idGrupo){
		String hql = " SELECT item " +
					 " FROM ItemGrupoConceito item" +
					 " WHERE item.grupoConceito.id = :idGrupo" +
					 " ORDER BY item.ordem ASC ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idGrupo", idGrupo);
		
		return q.getResultList();
	}
	
	/**
	 * Responsável por recuperar, caso exista, um {@link GrupoConceito} desativado com o 
	 * mesmo nome
	 * 
	 * @param nomeGrupo
	 * @return
	 */
	public GrupoConceito findGrupoMesmoNome(String nomeGrupo){
		try{
			String hql = " SELECT grupo" +
						 " FROM GrupoConceito grupo " +
						 " WHERE UPPER(grupo.nome) = :nomeGrupo ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setMaxResults(1);
			q.setParameter("nomeGrupo", nomeGrupo.toUpperCase());
			
			return (GrupoConceito) q.getSingleResult();
		}catch(NoResultException nre){
			return null;
		}
	}
	
	/**
	 * Responsável por verificar se o {@link GrupoConceito} está sendo utilizado
	 * 
	 * @param grupoConceito
	 * @return
	 */
	public boolean grupoConceitoEmUso(GrupoConceito grupoConceito){
		String hql = " SELECT COUNT(ficha.id) " +
					 " FROM FichaAvaliacao ficha " +
					 " WHERE ficha.ativo = TRUE " +
					 " AND grupoConceito.id = :grupoConceito ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("grupoConceito", grupoConceito.getId());
		
		Long result = (Long) q.getSingleResult();
		
		return result > 0;
	}
	
	/**
	 * Responsável por indicar se existe algum {@link GrupoConceito} ativo com o nome informado
	 * 
	 * @param idGrupo
	 * @param nomeGrupo
	 * @return
	 */
	public boolean existeGrupoConceito(long idGrupo, String nomeGrupo){
		
			String hql = " SELECT COUNT(grupo.id) " +
						 " FROM GrupoConceito grupo " +
						 " WHERE UPPER(grupo.nome) = :nomeGrupo " +
						 " AND grupo.ativo = 1 ";
			if(idGrupo > 0)
				hql += " AND grupo.id != :idGrupo ";
			
			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("nomeGrupo", nomeGrupo.toUpperCase());
			if(idGrupo > 0)
				q.setParameter("idGrupo", idGrupo);
			
			Long qtdGrupos = (Long)q.getSingleResult();
			
			return qtdGrupos > 0;					
	}
	
	public Map<GrupoConceito, List<ItemGrupoConceito>> findAll(){
		String hql = " SELECT item " +
				 " FROM ItemGrupoConceito item" +
				 " ORDER BY item.ordem ASC ";
	
		Query q = getEntityManager().createQuery(hql);
		
		Map<GrupoConceito, List<ItemGrupoConceito>> resultado = new HashMap<GrupoConceito, List<ItemGrupoConceito>>();
		List<ItemGrupoConceito> conceitos = q.getResultList();
		
		for (ItemGrupoConceito item : conceitos){
			if (!resultado.containsKey(item.getGrupoConceito()))
				resultado.put(item.getGrupoConceito(), new ArrayList<ItemGrupoConceito>());
			
			resultado.get(item.getGrupoConceito()).add(item);
		}
		
		return resultado;
	}
	
}
