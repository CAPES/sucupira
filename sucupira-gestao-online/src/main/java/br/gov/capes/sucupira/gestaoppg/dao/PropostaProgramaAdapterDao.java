package br.gov.capes.sucupira.gestaoppg.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.sucupira.coletaonline.dominio.PropostaProgramaAdapter;

public class PropostaProgramaAdapterDao extends GenericDao{
	
	public Map<Long, List<PropostaProgramaAdapter>> findPropostasModalidadeByCalendarioEvento(long calendario){
		String sql = "SELECT prop.ID_PROGRAMA_MODALIDADE, " +
				"			 prop.ID_PROP_PROGRAMA " +
				"	  FROM PPG_PCN.PROP_PROGRAMA prop " +
				"		JOIN PPG_GESTAO.CALENDARIO_EVENTO cal ON cal.ID_CALENDARIO_EVENTO = prop.ID_CALENDARIO_EVENTO" +
				"		JOIN PPG_GESTAO.CALENDARIO_MODALIDADE_PROGRAMA calMod ON calMod.ID_CALENDARIO_EVENTO = cal.ID_CALENDARIO_EVENTO " +
				"	  WHERE cal.ID_CALENDARIO_EVENTO = :calendario ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("calendario", calendario);
		
		List<Object[]> objetos = q.getResultList();
		Map<Long, List<PropostaProgramaAdapter>> resultado = new HashMap<Long, List<PropostaProgramaAdapter>>();
		
		for (Object[] obj : objetos){
			
			int i = 0;
			
			Long idModalidade = parseLong(obj[i++]);
			PropostaProgramaAdapter p = ReflectionUtil.newInstance(PropostaProgramaAdapter.IMPLEMENTACAO);
			p.setId(parseLong(obj[i++]));
			
			if (!resultado.containsKey(idModalidade))
				resultado.put(idModalidade, new ArrayList<PropostaProgramaAdapter>());
			
			if (!resultado.get(idModalidade).contains(p))
				resultado.get(idModalidade).add(p);
			
		}
		
		return resultado;
	}
	

}
