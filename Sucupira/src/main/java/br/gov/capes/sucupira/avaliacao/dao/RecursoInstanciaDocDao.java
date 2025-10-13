package br.gov.capes.sucupira.avaliacao.dao;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import javax.persistence.Query;
import javax.persistence.TypedQuery;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInstanciaDoc;

@Stateless
public class RecursoInstanciaDocDao extends GenericDao{

	@Inject
	private EntityManager em;
	
	/**
	 * Responsável por retornar os {@link RecursoInstanciaDoc} anexados ao pedido de recurso passado como parametro.
	 * @param idRecurso - Identificador único do {@link Recurso}
	 * @return
	 */
	public RecursoInstanciaDoc findByRecurso(long idRecurso){
		
		String sql = "SELECT recursoDoc.ID_RECURSO_INSTANCIA_DOC," +
					 "		 recursoDoc.ID_DOCUMENTO " +
					 //" 		 recursoDoc.TP_RECURSO_DOCUMENTO " +
					 " FROM PPG_AVALIACAO.RECURSO_INSTANCIA_DOC recursoDoc" +
					 "	JOIN PPG_AVALIACAO.RECURSO_INSTANCIA_SUPERIOR recurso ON recurso.ID_RECURSO_INSTANCIA_SUPERIOR = recursoDoc.ID_RECURSO_INSTANCIA_SUPERIOR " +
					 "WHERE recurso.ID_RECURSO_INSTANCIA_SUPERIOR = :idRecurso ORDER BY ID_RECURSO_INSTANCIA_DOC desc";
		
		Query q = em.createNativeQuery(sql);
		q.setParameter("idRecurso", idRecurso);
		
		RecursoInstanciaDoc recursoDoc = new RecursoInstanciaDoc();
		try {
			List<Object[]> lista = q.getResultList();
			for(Object[] obj : lista){
				int i = 0;
				recursoDoc.setId(parseLong(obj[i++]));
				recursoDoc.setIdDocumento(parseLong(parseLong(obj[i++])));
				break;
			}
			return recursoDoc;
			
		} catch (NoResultException e) {
			return null;
		}
	}
	public RecursoInstanciaDoc findByRecursoInstanciaSuperior(long idRecurso) throws NegocioException{
		String hql = new String(" Select r from RecursoInstanciaDoc r where r.recurso.id = :idRecurso ");
		TypedQuery<RecursoInstanciaDoc> query = getEntityManager().createQuery(hql,RecursoInstanciaDoc.class);
		
		query.setParameter("idRecurso",idRecurso);
		
		RecursoInstanciaDoc singleResult = new RecursoInstanciaDoc();
		
		try{
			singleResult = query.getSingleResult();
		}
		catch(NonUniqueResultException e){
			throw new NegocioException("Existem mais de um recurso para a mesma ficha de avaliação , por favor contante o suporte para resolução deste problema. ");
		}
		catch (NoResultException  e) {
			return singleResult;
		}		
		return singleResult;
	}
	
}
