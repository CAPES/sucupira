package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaque;

public class IndicacaoDestaqueDao extends GenericDao {

	public Long countByEventoIndicacao(long eventoId) {
		return countByField(IndicacaoDestaque.class, "eventoIndicacao.id", eventoId);
	}
	
	public Map<Long, Long> countIndicacaoPorEvento(String nome, long tipoEventoId, long tipoProducaoId, 
			long subtipoProducaoId, int anoBase){
		
		String sql = "SELECT evento.ID_EVENTO_INDICACAO, COUNT(indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO) " + 
				"	  FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " +
				"	  LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO " +
				"	  WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(nome)) {
			sql += "AND "+SQLUtil.gerarLikeSemAcentos("evento.NM_EVENTO_INDICACAO", ":nome");
		}
		
		if (tipoEventoId > 0) {
			sql += "		AND evento.ID_TIPO_EVENTO_INDICACAO = :tipoEventoId ";
		}
		
		if (tipoProducaoId > 0) {
			sql += "		AND EXISTS ( " + 
					"			SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD eisp  " + 
					"			WHERE eisp.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO  " + 
					"				AND eisp.ID_TP_PRODUCAO = :tipoProducaoId) ";
		}
		
		if (subtipoProducaoId > 0) {
			sql += "		AND EXISTS ( " + 
					"			SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_SUBTP_PROD eisp  " + 
					"			WHERE eisp.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO  " + 
					"				AND eisp.ID_TP_SUBTP_PRODUCAO = :subtipoProducaoId) ";
		}
		
		if (anoBase > 0) {
			sql += "		AND EXISTS ( " + 
					"			SELECT 1 FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO eia " + 
					"			WHERE eia.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO  " + 
					"				AND eia.AN_BASE = :anoBase) ";
		}
		
		sql += " GROUP BY evento.ID_EVENTO_INDICACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		if (ValidatorUtil.isNotEmpty(nome)) {
			q.setParameter("nome", "%"+nome+"%");
		}
		if (tipoEventoId > 0) {
			q.setParameter("tipoEventoId", tipoEventoId);
		}
		if (tipoProducaoId > 0) {
			q.setParameter("tipoProducaoId", tipoProducaoId);
		}
		if (subtipoProducaoId > 0) {
			q.setParameter("subtipoProducaoId", subtipoProducaoId);
		}
		if (anoBase > 0) {
			q.setParameter("anoBase", anoBase);
		}
		
		Map<Long, Long> resultado = new HashMap<Long, Long>();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			resultado.put(parseLong(obj[i++]), parseLong(obj[i++]));
		}
		
		return resultado;
	}
}
