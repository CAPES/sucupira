package br.gov.capes.sucupira.ppgcoleta.dao.helper;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class DaoHelper {

	public static String getFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(String colunaIdAddFotoPrograma, String colunaIdAddFotoProgramaIes, boolean filtrarIes, List<Long> programasOrigem) {
		String sql = 	 
				" JOIN ppg_coleta.v_maior_add_foto_programa_sit   maioradd ON maioradd.id_add_foto_programa = " + colunaIdAddFotoPrograma + 
				" JOIN ppg_coleta.add_foto_programa_ies           addies ON addies.id_add_foto_programa = maioradd.id_add_foto_programa " + 
				" JOIN ppg_gestao.clientela_programa              clientela ON clientela.id_clientela_programa = maioradd.id_clientela_programa " + 
				" JOIN ppg_gestao.calendario_evento               calendario ON calendario.id_calendario_evento = clientela.id_calendario_evento ";
		
		sql += " WHERE 1=1 ";
		
		if (colunaIdAddFotoProgramaIes != null)
			sql += " AND (addIes.IN_PRINCIPAL_PROGRAMA_IES = 1 OR addIes.ID_ADD_FOTO_PROGRAMA_IES = " + colunaIdAddFotoProgramaIes + ") ";
		
		if (filtrarIes)
			sql += 		 "		AND addIes.ID_IES = :ies ";
		
		if (ValidatorUtil.isEmpty(programasOrigem)) {
			sql += " AND maiorAdd.ID_PROGRAMA = :programa ";
		}
		
		sql += 			 "		AND calendario.AN_BASE IN :anos " + 
						 "		AND maiorAdd.TP_SITUACAO = :homologado";
				
		return sql;
	}
	
	public static void setFiltroMaiorFotoHomologadaByProgramaInstituicaoAnoBase(Query q, long programaId, long iesId, List<Integer> anos, boolean filtrarIes,List<Long> programasOrigem) {
		if (q != null) {
			if (filtrarIes)
				q.setParameter("ies", iesId);

			
			if(programaId != 0 && ValidatorUtil.isEmpty(programasOrigem)) {
				q.setParameter("programa", programaId);
			}
			q.setParameter("anos", anos);
			q.setParameter("homologado", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		}
	}
	
}
