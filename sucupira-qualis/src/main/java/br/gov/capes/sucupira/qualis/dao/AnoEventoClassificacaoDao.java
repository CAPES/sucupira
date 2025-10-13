package br.gov.capes.sucupira.qualis.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.qualis.dominio.AnoEventoClassificacao;

/**
 * Responsável por realizar as consultas que diz respeito aos anos dos eventos de classificação.
 *
 * @author Thalisson Muriel
 *
 */
public class AnoEventoClassificacaoDao extends GenericDao{
	
	/**
	 * Responsável por recuperar os anos dos eventos de classificação de acordo com o evento.
	 * 
	 * @param idEvento
	 * @return
	 */
	public List<AnoEventoClassificacao> findByEventoClassificacao(long idEvento){
		String hql = "SELECT anoEvento " +
				"FROM AnoEventoClassificacao anoEvento " +
				"WHERE anoEvento.evento.id = :idEvento " +
				"ORDER BY anoEvento.ano";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<AnoEventoClassificacao> anos = q.getResultList();
		
		return anos;
	}
	
}