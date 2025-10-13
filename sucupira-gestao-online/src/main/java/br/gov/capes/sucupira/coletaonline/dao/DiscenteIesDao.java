package br.gov.capes.sucupira.coletaonline.dao;

import java.util.List;

import javax.ejb.Stateless;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteIes;

@Stateless
public class DiscenteIesDao extends GenericDao {

	@Inject
	private EntityManager em;
	
	public DiscenteIes findAtualByDiscente(long idDiscente){
		String sql = "SELECT dIes FROM Discente d JOIN d.associacaoIesDiscenteAtual dIes WHERE d.id = :idDiscente";
		
		Query q = em.createQuery(sql);
		q.setParameter("idDiscente", idDiscente);
		
		try {
			return (DiscenteIes) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public List<DiscenteIes> findAllByDiscente(long idDiscente){
		String sql = "SELECT dIes FROM DiscenteIes dIes WHERE dIes.discente.id = :idDiscente ORDER BY dIes.dhInicio ASC";
		
		Query q = em.createQuery(sql);
		q.setParameter("idDiscente", idDiscente);
		
		try {
			return q.getResultList();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public int qtAssociacoesByDiscente(long idDiscente){
		String sql = "SELECT count(dIes.id) FROM DiscenteIes dIes WHERE dIes.discente.id = :idDiscente";
		
		Query q = em.createQuery(sql);
		q.setParameter("idDiscente", idDiscente);
		
		try {
			return ((Long)q.getSingleResult()).intValue();
		} catch (NoResultException e) {
			return 0;
		}
	}
}
