package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;

/**
 * DAO responsável por realizar consultas que envolvem as subetapas
 *
 * @author Anelisa Diógenes
 *
 */
public class SubtipoEtapaDao extends GenericDao{
	
	/**
	 * Método responsável por retornar uma lista de {@link SubtipoEtapa}
	 * 
	 * @param idTipoAvaliacao
	 * @param idTipoEtapa
	 * @param idSubtpEtapa
	 * @return
	 */
	public List<SubtipoEtapa> findSubEtapa(long idTipoAvaliacao, long idTipoEtapa, long idSubtpEtapa){
		
		String sql = " SELECT distinct subtpEtapa.ID_SUBTP_ETAPA, subtpEtapa.NM_SUBTP_ETAPA " +
				" FROM PPG_AVALIACAO.TP_AVALIACAO_SUBTP_ETAPA tpAvaSubtpEtapa " +
				" JOIN PPG_AVALIACAO.TP_SUBTP_ETAPA tpSubtpEtapa ON (tpSubtpEtapa.ID_SUBTP_ETAPA = tpAvaSubtpEtapa.ID_SUBTP_ETAPA " +
				" AND tpSubtpEtapa.ID_TP_ETAPA = tpAvaSubtpEtapa.ID_TP_ETAPA) " +
				" JOIN PPG_AVALIACAO.SUBTP_ETAPA subtpEtapa ON subtpEtapa.ID_SUBTP_ETAPA = tpAvaSubtpEtapa.ID_SUBTP_ETAPA " +
				" WHERE 1 = 1";
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			sql +=  " AND tpAvaSubtpEtapa.ID_TP_AVALIACAO = :idTipoAvaliacao ";
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			sql +=" AND tpAvaSubtpEtapa.ID_TP_ETAPA = :idTipoEtapa ";
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			sql += " AND tpAvaSubtpEtapa.ID_SUBTP_ETAPA = :idSubtpEtapa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			q.setParameter("idTipoEtapa", idTipoEtapa);
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			q.setParameter("idSubtpEtapa", idSubtpEtapa);		
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<SubtipoEtapa> subtipoEtapa = new ArrayList<SubtipoEtapa>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			SubtipoEtapa subtpEtapa = new SubtipoEtapa();
			subtpEtapa.setId(((BigDecimal)obj[i++]).longValue());
			subtpEtapa.setNmSubtipoEtapa((String)obj[i++]);
			subtipoEtapa.add(subtpEtapa);
		}
		
		return subtipoEtapa;
	}
}