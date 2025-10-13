package br.gov.capes.corporativo.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;

public class ModalidadeEnsinoDao extends GenericDao {

	private static final long serialVersionUID = 1L;

	
	public List<ModalidadeEnsino> getModalidadesDisponiveisParaMudanca(long idModalidadeAtual) {
		String hql = " SELECT modalidadeEnsino " +
				" FROM ModalidadeEnsino modalidadeEnsino " +
				" WHERE modalidadeEnsino.id <> :idModalidadeAtual ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idModalidadeAtual", idModalidadeAtual);
		
		@SuppressWarnings("unchecked")
		List<ModalidadeEnsino> modalidades = (List<ModalidadeEnsino>) q.getResultList();
		
		return modalidades;
		
	}
}
