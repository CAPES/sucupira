package br.gov.capes.sucupira.lattes.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class RelacionamentosAssociacoesDao extends GenericDao{
	
	public List<Long> findIdsRelacionamentosAtivosNoPrograma(long idPrograma, int ano, List<Long> idsRelacionamento){
		String sql = " SELECT DISTINCT * " +
					 " FROM (" +
					 "	(SELECT DISTINCT docente.id_relacionamento, categoria.dt_inicio, categoria.dt_fim " +
					 "	FROM ppg_online.docente " +
					 "	JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa_instituicao_ensino = docente.id_programa_instituicao_ensino " +
					 "	JOIN ppg_online.docente_categoria categoria ON categoria.id_docente = docente.id_docente " +
					 "	WHERE " + SQLUtil.gerarStringIn("docente.id_relacionamento", idsRelacionamento) +
					 "	AND pies.id_programa = :idPrograma " +
					 "  AND EXTRACT(YEAR FROM categoria.dt_inicio) <= :ano " +
					 "  AND ( " +
					 "		EXTRACT(YEAR FROM categoria.dt_fim) >= :ano " +
					 "		OR EXTRACT(YEAR FROM categoria.dt_fim) IS NULL " +
					 "  )) " +
					 "	UNION " +
					 "	(SELECT DISTINCT participante.id_relacionamento, tipo.dh_inicio as dt_inicio, tipo.dh_fim as dt_fim " +
					 " 	FROM ppg_online.participante_ppg_ies participante " +
					 "	JOIN ppg_gestao.programa_instituicao_ensino pies ON pies.id_programa_instituicao_ensino = participante.id_programa_instituicao_ensino " +
					 "	JOIN ppg_online.TP_PARTICIPACAO_PARTICIPANTE tipo ON tipo.ID_PARTICIPANTE_PPG_IES = participante.ID_PARTICIPANTE_PPG_IES " +
					 "	WHERE " + SQLUtil.gerarStringIn("participante.id_relacionamento", idsRelacionamento) +
					 "	AND pies.id_programa = :idPrograma " +
					 "  AND ( " +
					 "		EXTRACT(YEAR FROM tipo.dh_inicio) <= :ano " +
					 "  	AND ( EXTRACT(YEAR FROM tipo.dh_fim) >= :ano OR  EXTRACT(YEAR FROM tipo.dh_fim) IS NULL) " +
					 "  )) " +
					 ") q ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		q.setParameter("idPrograma", idPrograma);
		
		List<Long> idsRelacionamentos = new ArrayList<Long>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int j = 0;
			idsRelacionamentos.add(parseLong(obj[j++]));
		}
		
		return idsRelacionamentos;
	}
	
}