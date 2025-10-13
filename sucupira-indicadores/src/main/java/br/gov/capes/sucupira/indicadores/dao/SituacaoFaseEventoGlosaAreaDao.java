package br.gov.capes.sucupira.indicadores.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoFaseEventoGlosaArea;

/**
 * Responsável realizar as consultas que diz respeito às situações das fases do eventos e áreas.
 *
 * @author Alysson Lima
 *
 */
public class SituacaoFaseEventoGlosaAreaDao extends GenericDao{

	public TipoSituacaoFaseEventoGlosaArea findSituacaoAnteriorASituacaoAtual(long idEvento, long idArea) {
		String sql ="";
		
		//aJUSTAR A CONSULTA
//				"SELECT t.ID_TP_SIT_FASE_EVENTO_AREA, t.NM_TP_SIT_FASE_EVENTO_AREA " +
//				"FROM PPG_PAINEL_INDICADORES.FASE_EVENTO_GLOSA_AREA f " +
//				"JOIN PPG_PAINEL_INDICADORES.SITUACAO_FASE_EVENTO_AREA s " +
//				"	ON s.ID_FASE_EVENTO_AREA = f.ID_FASE_EVENTO_AREA " +
//				"JOIN PPG_QUALIS.TIPO_SITUACAO_FASE_EVENTO_AREA t " +
//				"	ON t.ID_TP_SIT_FASE_EVENTO_AREA = s.ID_TP_SIT_FASE_EVENTO_AREA " +
//				"WHERE f.ID_EVENTO_CLASSIFICACAO = :idEvento " +
//				"AND f.ID_AREA_AVALIACAO = :idArea " +
//				"ORDER BY s.DH_ULTIMA_ALTERACAO DESC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		TipoSituacaoFaseEventoGlosaArea tipo = new TipoSituacaoFaseEventoGlosaArea();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			tipo = new TipoSituacaoFaseEventoGlosaArea();
			tipo.setId(parseLong(obj[j++]));
			tipo.setNome(parseString(obj[j++]));
			
			if(i == 1)
				break;
		}
		
		return tipo;
	}

}
