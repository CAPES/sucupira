package br.gov.capes.sucupira.gestaoppg.dao;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

public class ProgramaModalidadeDao extends GenericDao {
	
	public ProgramaModalidade findById(long id) {
		String hql = "SELECT p FROM ProgramaModalidade p WHERE p.id =:id ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("id", id);
		
		return (ProgramaModalidade) q.getSingleResult();
	}

}
