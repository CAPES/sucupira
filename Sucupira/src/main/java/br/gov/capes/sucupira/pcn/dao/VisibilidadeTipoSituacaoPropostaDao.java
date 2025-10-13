package br.gov.capes.sucupira.pcn.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.VisibilidadeTipoSituacaoProposta;

public class VisibilidadeTipoSituacaoPropostaDao extends GenericDao {

	public TipoSituacaoProposta findTipoSituacaoByCalendarioTipoSituacao(Long idCalendario, Long idTipoSituacao){
		
		String sql = "SELECT tpSit.ID_PROP_TP_SITUACAO, tpSit.NM_PROP_TP_SITUACAO, COALESCE(visibilidade.IN_VISIVEL,tpSit.IN_VISIVEL) " +
				"	  FROM PPG_PCN.PROP_TP_SITUACAO tpSit" +
				"		LEFT JOIN PPG_PCN.VISIBILIDADE_PROP_TP_SITUACAO visibilidade ON tpSit.ID_PROP_TP_SITUACAO = visibilidade.ID_PROP_TP_SITUACAO " +
				"			AND visibilidade.ID_CALENDARIO_EVENTO = :calendario" +
				"	  WHERE tpSit.ID_PROP_TP_SITUACAO = :tipoSituacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("calendario", idCalendario);
		q.setParameter("tipoSituacao", idTipoSituacao);
		
		q.setMaxResults(1);
		
		try {
			Object[] obj = (Object[]) q.getSingleResult();
			
			TipoSituacaoProposta tipo = new TipoSituacaoProposta();
			tipo.setId(parseLong(obj[0]));
			tipo.setNome(parseString(obj[1]));
			tipo.setVisivel(parseBoolean(obj[2]));
			
			return tipo;
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	public Map<TipoSituacaoProposta, VisibilidadeTipoSituacaoProposta> findByCalendario(Long idCalendario){
		
		String sql = "SELECT tpSit.ID_PROP_TP_SITUACAO, " +
				"			 tpSit.NM_PROP_TP_SITUACAO, " +
				"			 COALESCE(visibilidade.IN_VISIVEL,tpSit.IN_VISIVEL) as situacao, " +
				"			 COALESCE(visibilidade.IN_DESCRICAO_VISIVEL,tpSit.IN_VISIVEL) as descricao" +
				"	  FROM PPG_PCN.PROP_TP_SITUACAO tpSit" +
				"		LEFT JOIN PPG_PCN.VISIBILIDADE_PROP_TP_SITUACAO visibilidade ON tpSit.ID_PROP_TP_SITUACAO = visibilidade.ID_PROP_TP_SITUACAO " +
				"			AND visibilidade.ID_CALENDARIO_EVENTO = :calendario" +
				"	  WHERE 1 = 1 ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("calendario", idCalendario);
		
		Map<TipoSituacaoProposta, VisibilidadeTipoSituacaoProposta> resultado = new HashMap<TipoSituacaoProposta, VisibilidadeTipoSituacaoProposta>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
		
			int i = 0;
			
			VisibilidadeTipoSituacaoProposta visibilidade = new VisibilidadeTipoSituacaoProposta();
			visibilidade.setTipo(new TipoSituacaoProposta(parseLong(obj[i++]),parseString(obj[i++])));
			visibilidade.setVisivel(parseBoolean(obj[i++]));
			visibilidade.setDescricaoVisivel(parseBoolean(obj[i++]));
			
			resultado.put(visibilidade.getTipo(), visibilidade);
		}
		
		return resultado;
	}
	
	public Map<CalendarioCursosNovos, TipoSituacaoProposta> findTipoSituacaoByCalendarioTipoSituacao(List<Long> idsCalendario, Long idTipoSituacao){
		
		String sql = "SELECT visibilidade.ID_CALENDARIO_EVENTO, tpSit.ID_PROP_TP_SITUACAO, tpSit.NM_PROP_TP_SITUACAO, COALESCE(visibilidade.IN_VISIVEL,tpSit.IN_VISIVEL) " +
				"	  FROM PPG_PCN.PROP_TP_SITUACAO tpSit" +
				"		LEFT JOIN PPG_PCN.VISIBILIDADE_PROP_TP_SITUACAO visibilidade ON tpSit.ID_PROP_TP_SITUACAO = visibilidade.ID_PROP_TP_SITUACAO " +
				"			AND " +SQLUtil.gerarStringIn("visibilidade.ID_CALENDARIO_EVENTO",idsCalendario)+
				"	  WHERE tpSit.ID_PROP_TP_SITUACAO = :tipoSituacao ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("tipoSituacao", idTipoSituacao);
		
		List<Object[]> lista = q.getResultList();
		Map<CalendarioCursosNovos, TipoSituacaoProposta> resultado = new HashMap<CalendarioCursosNovos, TipoSituacaoProposta>();
		
		for (Object[] obj : lista){
		
			CalendarioCursosNovos cal = new CalendarioCursosNovos();
			cal.setId(parseLong(obj[0]));
			
			TipoSituacaoProposta tipo = new TipoSituacaoProposta();
			tipo.setId(parseLong(obj[1]));
			tipo.setNome(parseString(obj[2]));
			tipo.setVisivel(parseBoolean(obj[3]));
			
			resultado.put(cal, tipo);
			
		}
		return resultado;
	}
	
}
