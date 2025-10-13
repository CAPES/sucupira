package br.gov.capes.arq.dao;

import java.util.Calendar;

import javax.persistence.Query;

import br.gov.capes.arq.util.ValidatorUtil;

public class TempoOperacaoDao extends GenericDao {

	private static final long serialVersionUID = 2228468900501516379L;

	public String getMediaByUrl(String url, Calendar data) {
		String sql = "SELECT AVG(t.qt_tempo_execucao) " +
					" FROM ppg_auditoria.tempo_operacao t " +
					" WHERE TRUNC(t.dh_execucao) =  TRUNC(:data) ";
		
		if(ValidatorUtil.isNotEmpty(url))
			sql += " AND t.DS_URL_EXECUCAO LIKE '%" +url + "'";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("data", data);
		
		return (q.getSingleResult() + "");
	}
}
