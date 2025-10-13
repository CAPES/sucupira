package br.gov.capes.sucupira.minter_dinter.dao;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dto.PeriodoAvaliacaoDTO;

import javax.persistence.Query;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável realizar as consultas que diz respeito aos Períodos de Avaliação
 * 
 * @author Cristiano Gomes
 *
 */
public class PeriodoAvaliacaoMinterDinterDao extends GenericDao {


    public List<PeriodoAvaliacaoDTO> findPeriodoByTipoAvalTipoEtapaSubEtapa(long idTipoAvaliacao, long idTipoEtapa, long idSubtpEtapa) {
        String sql = "SELECT distinct(periodoAvaliacao.ID_PERIODO_AVALIACAO), "+
                "periodoAvaliacao.NM_PERIODO_AVALIACAO  "+
                "FROM PPG_AVALIACAO.ETAPA_AVALIACAO etapaAvaliacao " +
                "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodoAvaliacao " +
                "	ON periodoAvaliacao.ID_PERIODO_AVALIACAO = etapaAvaliacao.ID_PERIODO_AVALIACAO "+
                "WHERE 1=1 ";

        if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
            sql +=  " AND etapaAvaliacao.ID_TP_AVALIACAO = :idTipoAvaliacao ";
        if( ! ValidatorUtil.isEmpty(idTipoEtapa))
            sql +=" AND etapaAvaliacao.ID_TP_ETAPA = :idTipoEtapa ";
        if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
            sql += " AND etapaAvaliacao.ID_SUBTP_ETAPA = :idSubtpEtapa ";

        sql += "ORDER BY periodoAvaliacao.NM_PERIODO_AVALIACAO";

        Query q = getEntityManager().createNativeQuery(sql);

        if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
            q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
        if( ! ValidatorUtil.isEmpty(idTipoEtapa))
            q.setParameter("idTipoEtapa", idTipoEtapa);
        if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
            q.setParameter("idSubtpEtapa", idSubtpEtapa);

        @SuppressWarnings("unchecked")
        List<Object[]> lista = q.getResultList();

        List<PeriodoAvaliacaoDTO> pa = new ArrayList<PeriodoAvaliacaoDTO>();

        for(Object[] obj : lista){
            int i = 0;

            PeriodoAvaliacaoDTO periodoAvaliacao = new PeriodoAvaliacaoDTO();
            periodoAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
            periodoAvaliacao.setNmPeriodoAvaliacao((String)obj[i++]);
            pa.add(periodoAvaliacao);
        }

        return pa;
    }
}
