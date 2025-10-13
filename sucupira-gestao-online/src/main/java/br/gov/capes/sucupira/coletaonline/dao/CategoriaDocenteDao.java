package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Named;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.CategoriaDocente;

/**
 * DAO responsável por realizar consultas referentes à categoria do docente
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class CategoriaDocenteDao extends GenericDao {

	/**
	 * Método responsável por retornar os {@link CategoriaDocente} e inserir no 
	 * autocomplete
	 * 
	 * @param nome
	 * @return
	 * @throws DAOException
	 */
	public List<CategoriaDocente> findAutoCompleteCategoriaDocente(String nome) throws DAOException {
		
		StringBuilder hql = new StringBuilder();
		List<CategoriaDocente> result = new ArrayList<CategoriaDocente>();
		
		try{
			hql.append("  SELECT cd FROM  CategoriaDocente cd " +
					   "  WHERE 1=1 AND (lower(cd.denominacao) LIKE ('%' || :nome || '%') ) ORDER BY cd.denominacao ");
			
			Query q = getEntityManager().createQuery(hql.toString());
			q.setParameter("nome", nome);
			
			result = q.getResultList();
		} catch(Exception e) {
			throw new DAOException(e);
		}
		return result;
	}
	
	/**
	 * Método que retorna todos os registros de {@link CategoriaDocente}
	 * 
	 * @return
	 */
	public List<CategoriaDocente> findAllAtivos(){
		String hql = 	" select cat.id, cat.denominacao " +
						" from CategoriaDocente cat " +
						" where cat.dataFim is null " +
						" order by cat.denominacao ";
		Query q = getEntityManager().createQuery(hql);
		
		List<CategoriaDocente> categorias = new ArrayList<CategoriaDocente>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			CategoriaDocente c = new CategoriaDocente();
			c.setId((Long)obj[0]);
			c.setDenominacao((String)obj[1]);
			
			categorias.add(c);
		}
		
		return categorias;
	}
	
	/**
	 * Método que verifica se existe {@link CategoriaDocente} ativa
	 * 
	 * @param denominacao
	 * @return
	 */
	public boolean existeCategoriaAtivaByName(String denominacao){
		String hql = "SELECT categoria " +
				"FROM CategoriaDocente categoria " +
				"WHERE lower(categoria.denominacao) = :denominacao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("denominacao", denominacao.toLowerCase());
		
		@SuppressWarnings("unchecked")
		List<CategoriaDocente> categoriasDocente = q.getResultList();
		
		return !categoriasDocente.isEmpty();
	}
	
	/**
	 * Retorna a {@link CategoriaDocente} de forma otimizada
	 * 
	 * @param idDocente
	 * @return
	 */
	public CategoriaDocente findByDocenteOtimizado(long idDocente){
		try {
			String hql =					
					" SELECT categoriaDocente.id, categoriaDocente.denominacao " +
					" FROM DocenteRelacionamentoCategoria drc " +
					" JOIN drc.docente docente " +
					" JOIN drc.categoriaDocente categoriaDocente " +
					" WHERE docente.id = :idDocente AND (drc.dtFim IS NULL" +
					" OR drc.dtFim > :dataAtual) ";

			Query q = getEntityManager().createQuery(hql);
			
			q.setParameter("idDocente", idDocente);
			q.setParameter("dataAtual", new Date());
			
			CategoriaDocente c = new CategoriaDocente();
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			for(Object[] obj : lista){
				
				c.setId((Long)obj[0]);
				c.setDenominacao((String)obj[1]);				
				return c;
				
			}
			
			return c;
			
		} catch (NoResultException e) {
			throw null;
		}
	}
	
	/**
	 * Metodo que retorna a categoria do docente com base no ano passado como parametro.
	 * @param idDocente
	 * @param ano
	 * @return
	 */
	public CategoriaDocente findByDocenteAno(long idDocente, long ano){
		try {
			
			String sql = " select cd.id_categoria_docente, cd.nm_categoria_docente " +
						 " from ppg_online.docente_categoria dc " +
						 " join ppg_online.categoria_docente cd on cd.id_categoria_docente = dc.id_categoria_docente " +
						 " where (extract(YEAR from dc.dt_inicio) <= :ano) " +
						 " AND (  dc.dt_Fim IS NULL " +
						 " OR EXTRACT(YEAR FROM dc.dt_Fim) >= :ano " +
						 " ) " +
						 " and dc.id_docente = :idDocente " +
						 " ORDER BY dc.dt_inicio DESC ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setMaxResults(1);
			q.setParameter("idDocente", idDocente);
			q.setParameter("ano", ano);
			
			CategoriaDocente c = new CategoriaDocente();
			
			@SuppressWarnings("unchecked")
			List<Object[]> lista = q.getResultList();
			for(Object[] obj : lista){
				
				c.setId(((BigDecimal)obj[0]).longValue());
				c.setDenominacao((String)obj[1]);				
				return c;
				
			}
			
			return c;
			
		} catch (NoResultException e) {
			throw null;
		}
	}
	
	
	
	/**
	 * Responsável por recuperar as {@link CategoriaDocente} de acordo com os id's informados.
	 * 
	 * @param idsCategoria
	 * @return
	 */
	public List<CategoriaDocente> findByIds(long[] idsCategoria){
		try {
			String hql = "SELECT categoria " +
					"FROM CategoriaDocente categoria " +
					"WHERE categoria.id IN " + SQLUtil.gerarStringIn(idsCategoria);
			
			Query q = getEntityManager().createQuery(hql);
			
			@SuppressWarnings("unchecked")
			List<CategoriaDocente> categorias = q.getResultList();
			
			return categorias;
		} catch (NoResultException e) {
			return null;
		}
	}
	
}