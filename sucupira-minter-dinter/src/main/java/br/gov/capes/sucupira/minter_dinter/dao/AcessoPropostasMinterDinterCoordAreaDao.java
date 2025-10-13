package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_minter_dinter.adapter.dao.IAcessoPropostasMinterDinterCoordAreaDao;

/**
 * Dao responsável por realizar as consultas referentes ao acesso de propostas Minter/Dinter
 * pelo coordenador de área
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class AcessoPropostasMinterDinterCoordAreaDao extends GenericDao implements IAcessoPropostasMinterDinterCoordAreaDao{
	
	public boolean existemPropostaMinterDinterPermitida(List<Long> idAreas, long tipoAcesso, List<Long> eventos){
		
		String sql = "SELECT COUNT (*) " +
				"	  FROM PPG_MINTER_DINTER.PERMISSAO_PROD_MD_COORD_AREA " +
				"	  WHERE ((DT_INICIAL <= :hoje AND DT_FINAL IS NULL) " +
				"			OR (DT_FINAL IS NOT NULL AND :hoje BETWEEN DT_INICIAL AND DT_FINAL)) " +
				"		AND TP_ACESSO = :tpAcesso ";
		
		if (ValidatorUtil.isNotEmpty(idAreas))
			sql += "		AND "+ SQLUtil.gerarStringIn("ID_AREA_AVALIACAO", idAreas);
		if (ValidatorUtil.isNotEmpty(eventos))
			sql += "		AND "+ SQLUtil.gerarStringIn("ID_EVENTO_SAE", eventos);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("tpAcesso", tipoAcesso);
		
		return ((BigDecimal) q.getSingleResult()).longValue() > 0;
	}
	
}