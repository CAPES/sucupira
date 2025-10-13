package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;

public class DiligenciaPciDao extends GenericDao  {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public List<DiligenciaPci> findDiligenciasProjeto(long id) {
		String hql = "Select d FROM DiligenciaPci d " +
						" WHERE d.proposta.id = :id " +
						" ORDER BY d.dataCadastro ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("id", id);
		
		return q.getResultList();
	}


	public DiligenciaPci findUltimaDiligenciaProjeto(long id) {
		String hql = "Select MAX(d) FROM DiligenciaPci d " +
						" WHERE d.proposta.id = :id " +
						" ORDER BY d.dataCadastro ";
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("id", id);
		
		return (DiligenciaPci) q.getSingleResult();
	}
	
}