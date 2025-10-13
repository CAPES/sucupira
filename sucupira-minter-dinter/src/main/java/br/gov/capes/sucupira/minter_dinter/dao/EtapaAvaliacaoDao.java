package br.gov.capes.sucupira.minter_dinter.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.minter_dinter.dto.EtapaAvaliacaoDto;

public class EtapaAvaliacaoDao extends GenericDao {
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 3090206467115335220L;

	public List<EtapaAvaliacaoDto> findEtapasPci() {
		
		String sql = "SELECT etapaAva.id_etapa_avaliacao, etapaAva.NM_ETAPA_AVALIACAO "+
					 " FROM PPG_AVALIACAO.etapa_avaliacao etapaAva  " + 
					 " JOIN PPG_AVALIACAO.TP_ETAPA tpEtapa ON tpetapa.id_tp_etapa = etapaava.id_tp_etapa  " + 
					 " JOIN PPG_AVALIACAO.SUBTP_ETAPA subtpEtapa ON subtpEtapa.ID_SUBTP_ETAPA = etapaava.ID_SUBTP_ETAPA  " + 
					 " JOIN PPG_AVALIACAO.tp_avaliacao tpAvaliacao ON tpAvaliacao.id_tp_avaliacao = etapaava.id_tp_avaliacao  " + 
					 " JOIN PPG_AVALIACAO.periodo_avaliacao periodoAva ON periodoAva.ID_PERIODO_AVALIACAO = etapaava.id_periodo_avaliacao  " + 
					 "	WHERE periodoAva.ID_TP_AVALIACAO = 3 " + 
					 "  AND etapaAva.ID_TP_ETAPA = 1 " + 
					 "  ORDER BY etapaAva.NM_ETAPA_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		List<Object[]> result = q.getResultList();
		
		List<EtapaAvaliacaoDto> etapas = new ArrayList<>();
		
		for(Object[] obj : result) {
			int i = 0;
			
			EtapaAvaliacaoDto e = new EtapaAvaliacaoDto();
			e.setId(parseLong(obj[i++]));
			e.setNmEtapaAvaliacao(parseString(obj[i++]));
			
			etapas.add(e);
		}
		
		return etapas;
	}

    public List<EtapaAvaliacaoDto> findByTipoAvaliacaoSubtipoEtapa(long idTipoAvaliacao, long idSubtipoEtapa, long idTipoEtapa){
        String sql = "SELECT " +
                "  ID_ETAPA_AVALIACAO, NM_ETAPA_AVALIACAO " +
                "FROM PPG_AVALIACAO.ETAPA_AVALIACAO " +
                "WHERE ID_TP_AVALIACAO = :idTipoAvaliacao ";

        if (ValidatorUtil.isNotEmpty(idSubtipoEtapa)) {
            sql += "AND ID_SUBTP_ETAPA = :idSubtipoEtapa ";
        }

        if (idTipoEtapa > 0) {
            sql += "AND ID_TP_ETAPA = :idTipoEtapa ";
        }

        sql += "ORDER BY NM_ETAPA_AVALIACAO";

        Query query = getEntityManager().createNativeQuery(sql);

        query.setParameter("idTipoAvaliacao", idTipoAvaliacao);
        if (ValidatorUtil.isNotEmpty(idSubtipoEtapa)) {
            query.setParameter("idSubtipoEtapa", idSubtipoEtapa);
        }
        if (idTipoEtapa > 0) {
            query.setParameter("idTipoEtapa", idTipoEtapa);
        }

        List<Object[]> rows = query.getResultList();
        List<EtapaAvaliacaoDto> lista = new ArrayList<>();

        for (Object[] row : rows) {
            EtapaAvaliacaoDto dto = new EtapaAvaliacaoDto();
            dto.setId(((Number) row[0]).longValue());
            dto.setNmEtapaAvaliacao((String) row[1]);
            lista.add(dto);
        }

        return lista;
    }
	
}
