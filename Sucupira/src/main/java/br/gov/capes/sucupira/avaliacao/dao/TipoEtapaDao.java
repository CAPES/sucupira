package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSubtipoEtapa;

/**
 * DAO responsável por realizar consultas que envolvem as etapas
 *
 * @author Anelisa Diógenes
 *
 */

public class TipoEtapaDao extends GenericDao{

	/**
	 * Método que realiza a busca do {@link TipoEtapa} baseado no id do {@link TipoAvaliacao},
	 * {@link TipoEtapa} e o {@link TipoSubtipoEtapa}
	 * 
	 * @param idTipoAvaliacao
	 * @param idTipoEtapa
	 * @param idSubtpEtapa
	 * @return
	 */
	public List<TipoEtapa> findTipoEtapa(long idTipoAvaliacao, long idTipoEtapa, long idSubtpEtapa){
		String sql = " SELECT  distinct(tpEtapa.ID_TP_ETAPA), tpEtapa.NM_TP_ETAPA " +
				" FROM PPG_AVALIACAO.TP_AVALIACAO_SUBTP_ETAPA tpAvaSubtpEtapa " +
				" JOIN PPG_AVALIACAO.TP_AVALIACAO_ETAPA tpAvaEtapa ON (tpAvaEtapa.ID_TP_ETAPA = tpAvaSubtpEtapa.ID_TP_ETAPA " +
				" AND tpAvaEtapa.ID_TP_AVALIACAO = tpAvaEtapa.ID_TP_AVALIACAO) " +
				" JOIN PPG_AVALIACAO.TP_ETAPA tpEtapa ON tpEtapa.ID_TP_ETAPA = tpAvaEtapa.id_tp_etapa " +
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
		
		List<TipoEtapa> te = new ArrayList<TipoEtapa>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			TipoEtapa tipoEtapa = new TipoEtapa();
			tipoEtapa.setId(((BigDecimal)obj[i++]).longValue());
			tipoEtapa.setNmTipoEtapa((String)obj[i++]);
			te.add(tipoEtapa);
		}
		
		return te;
	}
	
	/**
	 * Método que realiza a busca do {@link TipoEtapa} baseado no id do {@link TipoAvaliacao} e no 
	 * id do {@link TipoEtapa}
	 * 
	 * @param idTipoAvaliacao
	 * @param idTipoEtapa
	 * @return
	 */
	public List<TipoEtapa> findTipoEtapa(Long idTipoAvaliacao, Long idTipoEtapa){
		String sql = " SELECT  distinct(tpEtapa.ID_TP_ETAPA), tpEtapa.NM_TP_ETAPA " +
				" FROM PPG_AVALIACAO.TP_AVALIACAO_ETAPA tpAvaEtapa " +
				" JOIN PPG_AVALIACAO.TP_ETAPA tpEtapa ON tpEtapa.ID_TP_ETAPA = tpAvaEtapa.id_tp_etapa " +
				" WHERE 1 = 1";
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			sql +=  " AND tpAvaEtapa.ID_TP_AVALIACAO = :idTipoAvaliacao ";
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			sql +=" AND tpAvaEtapa.ID_TP_ETAPA = :idTipoEtapa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			q.setParameter("idTipoEtapa", idTipoEtapa);	
		

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<TipoEtapa> te = new ArrayList<TipoEtapa>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			TipoEtapa tipoEtapa = new TipoEtapa();
			tipoEtapa.setId(((BigDecimal)obj[i++]).longValue());
			tipoEtapa.setNmTipoEtapa((String)obj[i++]);
			te.add(tipoEtapa);
		}
		return te;
	}
}
