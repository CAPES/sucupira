package br.gov.capes.sucupira.avaliacao.dao;

import javax.persistence.NoResultException;
import javax.persistence.NonUniqueResultException;
import javax.persistence.TypedQuery;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInstanciaSuperior;

public class RecursoInstanciaSuperiorDao extends GenericDao{
		
	public RecursoInstanciaSuperior findByFichaAvaliacao(long idFicha) throws NegocioException{
		String hql = new String(" Select r from RecursoInstanciaSuperior r where r.fichaAvaliacao.id = :idFicha ");
		TypedQuery<RecursoInstanciaSuperior> query = getEntityManager().createQuery(hql,RecursoInstanciaSuperior.class);
		
		query.setParameter("idFicha",idFicha);
		
		RecursoInstanciaSuperior singleResult = new RecursoInstanciaSuperior();
		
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
