package br.gov.capes.sucupira.avaliacao.dao;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaItemQuesito;

/**
 * Responsável realizar as consultas que diz respeito às associações de itens quesitos 
 * das fichas e área de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAreaItemQuesitoDao extends GenericDao{
	
	/**
	 * Método responsável por recuperar as {@link FichaAreaItemQuesito} de acordo com os itens
	 * de quesito
	 * 
	 * @param idItemQuesitoFicha
	 * @param idFichaAreaQuesito
	 * @return
	 */
	public FichaAreaItemQuesito findByItemQuesitoFichaArea(long idItemQuesitoFicha, long idFichaAreaQuesito){
		String hql = "SELECT itemQuesitoFichaArea " +
				"FROM FichaAreaItemQuesito itemQuesitoFichaArea " +
				"WHERE itemQuesitoFichaArea.itemQuesito.id = :idItemQuesitoFicha " +
				"AND itemQuesitoFichaArea.fichaAreaQuesito.id = :idFichaAreaQuesito";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idItemQuesitoFicha", idItemQuesitoFicha);
		q.setParameter("idFichaAreaQuesito", idFichaAreaQuesito);
		
		FichaAreaItemQuesito itemQuesito = (FichaAreaItemQuesito)q.getSingleResult();
		
		return itemQuesito;
	}

}