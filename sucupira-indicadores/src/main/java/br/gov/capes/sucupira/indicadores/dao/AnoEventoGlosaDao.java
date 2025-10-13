package br.gov.capes.sucupira.indicadores.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;

/**
 * Responsável realizar as consultas que diz respeito aos anos dos Eventos de glosa.
 *
 * @author Alysson Lima
 *
 */
public class AnoEventoGlosaDao extends GenericDao{

	public List<Integer> findAnosByEvento(Long idEvento){
		
		String sql =
				" SELECT ano.AN_EVENTO_GLOSA " +
				" FROM PPG_PAINEL_INDICADORES.ANO_EVENTO_GLOSA ano " +
				" WHERE ano.ID_EVENTO_GLOSA = :idEvento"; 
					
		Query q = getEntityManager().createNativeQuery(sql);		
		
		q.setParameter("idEvento", idEvento);
				 		 		 
		 List<Object> lista = q.getResultList();
		List<Integer> anos = new ArrayList<Integer>();
		 
		 for (Object obj : lista)		 			 
			 anos.add(((BigDecimal) obj).intValue());			 
		 		
		return anos;
	}
	
}
