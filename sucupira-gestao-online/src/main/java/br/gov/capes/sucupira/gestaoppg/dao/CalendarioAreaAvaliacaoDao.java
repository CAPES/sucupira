package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioAreaAvaliacao;

/**
 * DAO responsável por realizar consultas referentes ao calendário das áreas de avaliação
 * 
 * @author Jusabe Samuel
 *
 */
@Named
public class CalendarioAreaAvaliacaoDao extends GenericDao {
	
	/**
	 * Responsável por recuperar todos os {@link CalendarioAreaAvaliacao} 
	 * vinculado ao calendário de eventos
	 * 
	 * @param idCalendarioEvento
	 * @return
	 */
	public List<CalendarioAreaAvaliacao> findAllByCalendarioEvento(long idCalendarioEvento){
		String hql =" SELECT c " +
				" FROM CalendarioAreaAvaliacao c " +
				" WHERE c.calendarioEvento.id = "+idCalendarioEvento +
				" ORDER BY c.areaAvaliacao.nome ";
		
		Query q = getEntityManager().createQuery(hql);	
		@SuppressWarnings("unchecked")
		List<CalendarioAreaAvaliacao> calendarios = q.getResultList();		
		return calendarios;
	}
	
	/**
	 * Responsável por recuperar todos os calendários das áreas de avaliação 
	 * vinculada à área de concentração
	 * 
	 * @param idAreaAvaliacao
	 * @return
	 */
	public boolean existeCalendarioAssociadoAreaAvaliacao(long idAreaAvaliacao){
		String hql =" SELECT count ( c.id ) " +
					" FROM CalendarioAreaAvaliacao c " +
					" WHERE c.areaAvaliacao.id = " + idAreaAvaliacao;
		
		Query q = getEntityManager().createQuery(hql);	

		Long calendarios = (Long) q.getSingleResult();		
		return calendarios.longValue() > 0 ;
	}
	
	
}
