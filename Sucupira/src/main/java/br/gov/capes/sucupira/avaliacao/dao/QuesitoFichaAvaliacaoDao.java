package br.gov.capes.sucupira.avaliacao.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;

/**
 * Responsável realizar as consultas que diz respeito aos quesitos das fichas de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
public class QuesitoFichaAvaliacaoDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todos os {@link QuesitoFichaAvaliacao}
	 * 
	 * @param idFicha
	 * @return
	 */
	public List<QuesitoFichaAvaliacao> findByFichaAvaliacao(long idFicha){
		String hql = "SELECT DISTINCT(quesito) " +
				"FROM QuesitoFichaAvaliacao quesito " +
				"JOIN FETCH quesito.itens item " +
				"WHERE quesito.ficha.id = :idFicha " +
				"ORDER BY quesito.ordem, item.ordem ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFicha", idFicha);
		
		@SuppressWarnings("unchecked")
		List<QuesitoFichaAvaliacao> quesitos = q.getResultList();
		
		return quesitos;
	}

}