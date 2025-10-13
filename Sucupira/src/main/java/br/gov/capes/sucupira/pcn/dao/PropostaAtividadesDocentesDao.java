package br.gov.capes.sucupira.pcn.dao;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;

/**
 * Responsável realizar as consultas que diz respeito ao Propostas de Atividades
 * dos Docentes
 * 
 * @author Thalisson Muriel
 *
 */
public class PropostaAtividadesDocentesDao extends GenericDao{
	
	/**
	 * Recupera em forma de mapa as atividades dos Docentes
	 * 
	 * @param idProposta
	 * @return
	 */
	public Map<Long, Long> findMapaAtividadesDocentes(Long idProposta){
		String sql = "SELECT docente.id_prop_docente, COUNT(quantitativo.id_prop_docente_qt_prod) " +
				"FROM ppg_pcn.prop_docente docente " +
				"LEFT JOIN ppg_pcn.prop_docente_qt_prod quantitativo " +
				"	ON docente.id_prop_docente = quantitativo.id_prop_docente " +
				"WHERE docente.id_prop_programa = :idProposta " +
				"GROUP BY docente.id_prop_docente";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProposta", idProposta);
		
		@SuppressWarnings("unchecked")
		List<PropostaQuantProducaoDocente> lista = q.getResultList();
		
		Map<Long, Long> mapaAtividades = new HashMap<Long, Long>();
		
		for(Object item : lista){
			Object[] obj = (Object[])item;
			int j = 0;
			
			mapaAtividades.put(((BigDecimal)obj[j++]).longValue(), ((BigDecimal)obj[j++]).longValue());
		}

		return mapaAtividades;
	}

}
