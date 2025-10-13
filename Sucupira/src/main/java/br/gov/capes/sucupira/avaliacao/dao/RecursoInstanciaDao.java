package br.gov.capes.sucupira.avaliacao.dao;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInstanciaSuperior;

public class RecursoInstanciaDao extends GenericDao{

	private static final long serialVersionUID = 1L;

	/**
	 * Verifica se já existe uma solicitação de {@link RecursoInstanciaSuperior} para a ficha
	 * 
	 * @param idFichaPreenchida
	 * @return
	 */
	public boolean existeRecurso(long idFichaPreenchida) {
		String hql = "SELECT COUNT(DISTINCT re.id) " +
				"FROM RecursoInstanciaSuperior re " +
				"WHERE re.preenchimentoFicha.id = :idFichaPreenchida";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFichaPreenchida", idFichaPreenchida);
		
		return ((Long)q.getSingleResult()).longValue() > 0;
	}
	
	
	/**
	 * @param idPreenchimento
	 * @return
	 */
	public RecursoInstanciaSuperior findByPreenchimentoFicha(long idPreenchimento){
		try{
			String hql = " SELECT r FROM RecursoInstanciaSuperior r WHERE r.preenchimentoFicha.id = :idPreenchimento";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPreenchimento", idPreenchimento);
			
			return (RecursoInstanciaSuperior) q.getSingleResult();
		} catch (NoResultException e) {
			return null;
		}
	}
}
