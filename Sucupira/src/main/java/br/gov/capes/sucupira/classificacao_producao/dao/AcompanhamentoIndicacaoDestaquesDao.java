package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.classificacao_producao.dto.AcompanhamentoIndicacaoDestaquesDto;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class AcompanhamentoIndicacaoDestaquesDao extends GenericDao {

	private static final long serialVersionUID = 1L;
	
	private static final String FROM_EGRESSO = " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " + 
			" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO " + 
			" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.TIPO_EVENTO_INDICACAO tipo ON tipo.ID_TIPO_EVENTO_INDICACAO = evento.ID_TIPO_EVENTO_INDICACAO " + 
			" INNER JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE  " + 
			" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addDiscente.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES  " + 
			" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " +
			" INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = foto.ID_AREA_AVALIACAO ";
	
	private static final String FROM_PRODUCAO = " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao  " + 
			" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO " + 
			" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.TIPO_EVENTO_INDICACAO tipo ON tipo.ID_TIPO_EVENTO_INDICACAO = evento.ID_TIPO_EVENTO_INDICACAO " + 
			" INNER JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON indicacao.ID_ADD_PRODUCAO_INTELECTUAL = addProducao.ID_ADD_PRODUCAO_INTELECTUAL  " + 
			" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addProducao.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES  " + 
			" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA  " +
			" INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = foto.ID_AREA_AVALIACAO " +
			" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = indicacao.ID_ADD_DOCENTE ";
	
	public List<AcompanhamentoIndicacaoDestaquesDto> findQuantitativosByProducao(long eventoId, List<Long> areaAvaliacaoIds, long iesId, long ppgId) {
		
		String sql = "SELECT vm.NM_AREA_AVALIACAO, vm.ID_AREA_AVALIACAO, " + 
					"  COUNT(DISTINCT vm.ID_PROGRAMA) AS TOTAL_PROGRAMAS_COM_INDICACAO_DESTAQUES, " + 
					"  COUNT(vm.ID_INDICACAO_DESTAQUE_PRODUCAO) AS TOTAL_DESTAQUES, " + 
					"  (SELECT COUNT(DISTINCT maiorAdd.ID_PROGRAMA) " + 
					"  	FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maiorAdd " + 
					"  	INNER JOIN (SELECT maior.ID_PROGRAMA, " + 
					"              		MAX(maior.DH_FOTO) AS mf" + 
					"			   		FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maior   " + 
					"					INNER JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = maior.ID_CALENDARIO_EVENTO  " + 
					"					WHERE maior.TP_SITUACAO = " + ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId() + 
					"                   AND maior.ID_AREA_AVALIACAO    = vm.ID_AREA_AVALIACAO " +
					"					AND calendario.AN_BASE IN  " + 
					"						(SELECT anoEvento.AN_BASE  " + 
					"							FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO anoEvento  " + 
					"							WHERE anoEvento.ID_EVENTO_INDICACAO = :eventoId  " + 
					"					    )  " + 
					"				GROUP BY maior.ID_PROGRAMA" + 
					"  ) ultimaFoto ON ultimaFoto.ID_PROGRAMA = maiorAdd.ID_PROGRAMA " + 
					"  AND maiorAdd.DH_FOTO = ultimaFoto.mf " +
					"  INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes " +
					"  ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = maiorAdd.ID_ADD_FOTO_PROGRAMA ";
					
		if(iesId > 0)
			sql += " AND (fotoProgIes.IN_PRINCIPAL_PROGRAMA_IES = 1 OR fotoProgIes.ID_IES =:iesId) ";
		else 
			sql += 	"  AND fotoProgIes.IN_PRINCIPAL_PROGRAMA_IES = 1" ;
		
		sql += "  WHERE maiorAdd.ID_AREA_AVALIACAO = vm.ID_AREA_AVALIACAO ";

		if(iesId > 0) sql += " AND fotoProgIes.ID_IES = :iesId ";
		if(ppgId > 0) sql += " AND maiorAdd.ID_PROGRAMA = :ppgId ";
			
			sql +=  "  ) AS TOTAL_PROGRAMAS_HABILITADOS_PARA_INDICACAO " + 
					" FROM PPG_CLASSIFICACAO_PRODUCAO.VM_EVENTO_PRODUCAO vm " + 
					" WHERE vm.ID_EVENTO_INDICACAO = :eventoId ";
		
		if(!areaAvaliacaoIds.isEmpty())
			sql += " AND " + SQLUtil.gerarStringIn("vm.ID_AREA_AVALIACAO", areaAvaliacaoIds);
		
		if(iesId > 0)
			sql += " AND vm.ID_IES = :iesId ";
		
		if(ppgId > 0)
			sql += " AND vm.ID_PROGRAMA = :ppgId ";
		
		sql += " GROUP BY vm.ID_AREA_AVALIACAO, vm.NM_AREA_AVALIACAO " + 
				" ORDER BY vm.NM_AREA_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		
		if(iesId > 0)
			q.setParameter("iesId", iesId);
		
		if(ppgId > 0)
			q.setParameter("ppgId", ppgId);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
			int i =0;
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setNomeAreaAvaliacao(parseString(obj[i++]));
			dto.setIdAreaAvaliacao(parseLong(obj[i++]));
			dto.setTotalProgramasComIndicacao(parseLong(obj[i++]));
			dto.setTotalIndicados(parseLong(obj[i++]));
			dto.setTotalProgramasHabilitadosParaIndicacao(parseLong(obj[i++]));
			resultado.add(dto);
		}
		
		return resultado;
	}
	
	public List<AcompanhamentoIndicacaoDestaquesDto> findQuantitativosByEgresso(long eventoId, List<Long> areaAvaliacaoIds, long iesId, long ppgId) {
		
		String sql = " SELECT area.NM_AREA_AVALIACAO, " + 
					"  area.ID_AREA_AVALIACAO, " + 
					"  COUNT(DISTINCT foto.ID_PROGRAMA) AS TOTAL_PROGRAMAS_COM_INDICACAO_DESTAQUES, " + 
					"  COUNT(DISTINCT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO) AS TOTAL_DESTAQUES, " + 
					"  (SELECT COUNT(DISTINCT maiorAdd.ID_PROGRAMA) " + 
					"  FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maiorAdd " + 
					"  INNER JOIN (SELECT maiorAdd.ID_PROGRAMA, " + 
					"             MAX(maiorAdd.DH_FOTO) AS mf " + 
					"				FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maiorAdd  " + 
					"				INNER JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = maiorAdd.ID_CALENDARIO_EVENTO  " + 
					"				WHERE maiorAdd.TP_SITUACAO =  " + ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId() + 
					"               AND maiorAdd.ID_AREA_AVALIACAO  = area.ID_AREA_AVALIACAO " +
					"				AND calendario.AN_BASE IN  " + 
					"					(SELECT anoEvento.AN_BASE  " + 
					"						FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO anoEvento  " + 
					"					    WHERE anoEvento.ID_EVENTO_INDICACAO = :eventoId  " + 
					"					 )  " + 
					"					 GROUP BY maiorAdd.ID_PROGRAMA " + 
					"  ) ultimaFoto ON ultimaFoto.ID_PROGRAMA = maiorAdd.ID_PROGRAMA " + 
					"  AND maiorAdd.DH_FOTO = ultimaFoto.mf " + 
					"  INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON fotoProgIes.ID_ADD_FOTO_PROGRAMA  = maiorAdd.ID_ADD_FOTO_PROGRAMA ";
		if(iesId > 0)
			sql += " AND (fotoProgIes.IN_PRINCIPAL_PROGRAMA_IES = 1 OR fotoProgIes.ID_IES =:iesId) ";
		else 
			sql += 	"  AND fotoProgIes.IN_PRINCIPAL_PROGRAMA_IES = 1" ;
		
		sql+=		"  WHERE maiorAdd.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO ";
					
					if(iesId > 0) sql += " AND fotoProgIes.ID_IES = :iesId ";
					if(ppgId > 0) sql += " AND maiorAdd.ID_PROGRAMA = :ppgId ";
					
			sql +=  "  ) AS TOTAL_PROGRAMAS_HABILITADOS_PARA_INDICACAO " + 
					" FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " + 
					" INNER JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " + 
					" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES = addDiscente.ID_ADD_FOTO_PROGRAMA_IES " + 
					" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON foto.ID_ADD_FOTO_PROGRAMA = fotoProgIes.ID_ADD_FOTO_PROGRAMA " + 
					" INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = foto.ID_AREA_AVALIACAO " + 
					" WHERE indicacao.ID_EVENTO_INDICACAO = :eventoId ";
		
		if(!areaAvaliacaoIds.isEmpty())
			sql += " AND " + SQLUtil.gerarStringIn("foto.ID_AREA_AVALIACAO", areaAvaliacaoIds);
		
		if(iesId > 0)
			sql += " AND fotoProgIes.ID_IES = :iesId ";
		
		if(ppgId > 0)
			sql += " AND fotoProgIes.ID_PROGRAMA = :ppgId ";
		
		sql += " GROUP BY area.ID_AREA_AVALIACAO, area.NM_AREA_AVALIACAO " + 
				" ORDER BY area.NM_AREA_AVALIACAO ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		
		if(iesId > 0)
			q.setParameter("iesId", iesId);
		
		if(ppgId > 0)
			q.setParameter("ppgId", ppgId);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
			int i =0;
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setNomeAreaAvaliacao(parseString(obj[i++]));
			dto.setIdAreaAvaliacao(parseLong(obj[i++]));
			dto.setTotalProgramasComIndicacao(parseLong(obj[i++]));
			dto.setTotalIndicados(parseLong(obj[i++]));
			dto.setTotalProgramasHabilitadosParaIndicacao(parseLong(obj[i++]));
			resultado.add(dto);
		}
		
		return resultado;
	}
	
	public List<AcompanhamentoIndicacaoDestaquesDto> findDestaquesEgressoByAreaAvaliacao(List<Long> idAreas, long eventoId, long iesId, 
																								long ppgId,  PaginacaoListagem paginacao) {
		
		String sql = "SELECT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO, " + 
				" evento.nm_evento_indicacao, tipo.NM_TIPO_EVENTO_INDICACAO, " +
				" area.NM_AREA_AVALIACAO, addDiscente.NM_DISCENTE, addDiscente.ID_ADD_DISCENTE, " + 
				" fotoProgIes.NM_IES, fotoProgIes.SG_IES, " + 
				" foto.NM_PROGRAMA, foto.CD_PROGRAMA,  " + 
				" (SELECT LISTAGG(grau.NM_GRAU_ACADEMICO,'/')  " + 
				"	WITHIN GROUP (ORDER BY grau.NM_GRAU_ACADEMICO DESC)   " + 
				"	FROM CURSO.CURSO_PPG curso   " + 
				"	JOIN PPG_GESTAO.CURSO_SITUACAO st   " + 
				"	ON st.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL   " + 
				"	JOIN CORPORATIVO.GRAU_ACADEMICO grau   " + 
				"	ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO   " + 
				"	WHERE curso.ID_PROGRAMA      = foto.ID_PROGRAMA   " + 
				"	AND st.ID_TIPO_SITUACAO  <> 3   " + 
				" ) AS NM_NIVEL," + 
				" foto.NM_MODALIDADE, " +
				"      ( SELECT LISTAGG(eventos.NM_EVENTO_INDICACAO,',')  " + 
				"            WITHIN GROUP (ORDER BY eventos.NM_EVENTO_INDICACAO ASC) " + 
				"      FROM ( SELECT DISTINCT(ev.NM_EVENTO_INDICACAO) " + 
				"      FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO ind " + 
				"      INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO ev ON ev.ID_EVENTO_INDICACAO = ind.ID_EVENTO_INDICACAO " + 
				"      INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO a ON a.ID_EVENTO_INDICACAO = ev.ID_EVENTO_INDICACAO " + 
				"      WHERE ev.ID_EVENTO_INDICACAO <> :eventoId " + 
				"      AND ind.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE  " + 
				"      AND (ev.ID_PERIODO_AVALIACAO = ( " + 
				"                          SELECT pa.ID_PERIODO_AVALIACAO  " + 
				"                          FROM ppg_avaliacao.periodo_avaliacao pa  " + 
				"                          JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO e  " + 
				"                          ON pa.ID_PERIODO_AVALIACAO = e.ID_PERIODO_AVALIACAO " + 
				"                          WHERE e.ID_EVENTO_INDICACAO = :eventoId ) " + 
				"      OR a.AN_BASE IN (SELECT AN_BASE FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO WHERE ID_EVENTO_INDICACAO = :eventoId) " + 
				"          ) ) eventos " + 
				"      ) AS outrosEventos " + 
						FROM_EGRESSO +
				" WHERE indicacao.ID_EVENTO_INDICACAO = :eventoId " ;
		
		if(!idAreas.isEmpty())
			sql += "AND " + SQLUtil.gerarStringIn("foto.ID_AREA_AVALIACAO", idAreas);		
		
		if(iesId > 0)
			sql += " AND fotoProgIes.ID_IES =:iesId ";
			
		if(ppgId > 0)
			sql += " AND fotoProgIes.ID_PROGRAMA =:ppgId ";
		
		sql += " ORDER BY addDiscente.NM_DISCENTE, fotoProgIes.NM_IES, foto.NM_PROGRAMA, foto.NM_MODALIDADE";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		
		if(ppgId > 0)
			q.setParameter("ppgId", ppgId);
		
		if(iesId > 0)
			q.setParameter("iesId", iesId);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(cont.NM_DISCENTE) FROM (" + sql + ") cont");
			count.setParameter("eventoId", eventoId);
			
			if(ppgId > 0)
				count.setParameter("ppgId", ppgId);
			
			if(iesId > 0)
				count.setParameter("iesId", iesId);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
			int i =0;
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setIdIndicacao(parseLong(obj[i++]));
			dto.setNomeEvento(parseString(obj[i++]));
			dto.setNomeTipoEvento(parseString(obj[i++]));
			dto.setNomeAreaAvaliacao(parseString(obj[i++]));
			dto.setNomeEgressoOuProducao(parseString(obj[i++]));
			dto.setIdAddDiscente(parseLong(obj[i++]));
			dto.setNomeIes(parseString(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNomePPG(parseString(obj[i++]));
			dto.setCodigoPPG(parseString(obj[i++]));
			dto.setNivel(parseString(obj[i++]));
			dto.setModalidade(parseString(obj[i++]));
			dto.setNomeOutrosEventos(parseString(obj[i++]));
			
			if(dto.getNivel() != null)
			dto.setNivel(dto.getNivel().substring(0, 1).toUpperCase().concat(dto.getNivel().substring(1).toLowerCase()));
			
			dto.setModalidade(dto.getModalidade().substring(0, 1).toUpperCase().concat(dto.getModalidade().substring(1).toLowerCase()));

			resultado.add(dto);
		}
		
		return resultado;
	}
	
	public List<AcompanhamentoIndicacaoDestaquesDto> findDestaquesProducaoByAreaAvaliacao(List<Long> idAreas, long eventoId, long iesId, 
																							long ppgId, PaginacaoListagem paginacao) {
		
		String sql = "SELECT vm.ID_INDICACAO_DESTAQUE_PRODUCAO, " +
					" vm.NM_TIPO_EVENTO_INDICACAO , vm.NM_EVENTO_INDICACAO, " +
				    " addProducao.ID_TIPO_PRODUCAO,  " + 
					" vm.ID_ADD_PRODUCAO_INTELECTUAL, vm.NM_PRODUCAO, " + 
					" addDocente.NM_DOCENTE, vm.NM_AREA_AVALIACAO, " + 
					" vm.NM_IES, vm.SG_IES, " + 
					" vm.NM_PROGRAMA, vm.CD_PROGRAMA, " + 
					" (SELECT LISTAGG(grau.NM_GRAU_ACADEMICO,'/')     " + 
					"	WITHIN GROUP (ORDER BY grau.NM_GRAU_ACADEMICO DESC)      " + 
					"	FROM CURSO.CURSO_PPG curso      " + 
					"	JOIN PPG_GESTAO.CURSO_SITUACAO st      " + 
					"	ON st.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL      " + 
					"	JOIN CORPORATIVO.GRAU_ACADEMICO grau      " + 
					"	ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO      " + 
					"	WHERE curso.ID_PROGRAMA      = vm.ID_PROGRAMA      " + 
					"	AND st.ID_TIPO_SITUACAO  <> 3      " + 
					"	) AS NM_NIVEL, " + 
					" vm.NM_MODALIDADE, vm.OUTROS_EVENTOS " + 
					" FROM PPG_CLASSIFICACAO_PRODUCAO.VM_EVENTO_PRODUCAO vm " + 
					" INNER JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON addProducao.ID_ADD_PRODUCAO_INTELECTUAL = vm.ID_ADD_PRODUCAO_INTELECTUAL " + 
					" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = vm.ID_ADD_DOCENTE " + 
					" WHERE vm.ID_EVENTO_INDICACAO = :eventoId ";
		
		if(!idAreas.isEmpty())
			sql += "AND " + SQLUtil.gerarStringIn("vm.ID_AREA_AVALIACAO", idAreas);
		
		if(iesId > 0)
			sql += "AND vm.ID_IES = :iesId ";
		
		if(ppgId > 0)
			sql += "AND vm.ID_PROGRAMA = :ppgId ";
		
		sql += " ORDER BY vm.NM_PRODUCAO, vm.NM_IES, vm.NM_PROGRAMA, vm.NM_MODALIDADE";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		
		if(iesId > 0) q.setParameter("iesId", iesId);
		
		if(ppgId > 0) q.setParameter("ppgId", ppgId);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(cont.NM_PRODUCAO) FROM (" + sql + ") cont");
			count.setParameter("eventoId", eventoId);
			
			if(iesId > 0) count.setParameter("iesId", iesId);
			
			if(ppgId > 0) count.setParameter("ppgId", ppgId);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
			int i =0;
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setIdIndicacao(parseLong(obj[i++]));
			dto.setNomeTipoEvento(parseString(obj[i++]));
			dto.setNomeEvento(parseString(obj[i++]));
			dto.setIdTipoProducao(parseLong(obj[i++]));
			dto.setIdAddProducao(parseLong(obj[i++]));
			dto.setNomeEgressoOuProducao(parseString(obj[i++]));
			dto.setNomeDocente(parseString(obj[i++]));
			dto.setNomeAreaAvaliacao(parseString(obj[i++]));
			dto.setNomeIes(parseString(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNomePPG(parseString(obj[i++]));
			dto.setCodigoPPG(parseString(obj[i++]));
			dto.setNivel(parseString(obj[i++]));
			dto.setModalidade(parseString(obj[i++]));
			dto.setNomeOutrosEventos(parseString(obj[i++]));
			
			if(dto.getNivel() != null) {
				if(dto.getNivel().length() > 0) {
					dto.setNivel(dto.getNivel().substring(0, 1).toUpperCase().concat(dto.getNivel().substring(1).toLowerCase()));
				}				
			}
			dto.setModalidade(dto.getModalidade().substring(0, 1).toUpperCase().concat(dto.getModalidade().substring(1).toLowerCase()));
			
			resultado.add(dto);
		}
		
		return resultado;
	}

	public List<AcompanhamentoIndicacaoDestaquesDto> findEventosByDestaqueProducao(long idAddProducao, long eventoId) {

		String sql = "SELECT tipo.NM_TIPO_EVENTO_INDICACAO, evento.NM_EVENTO_INDICACAO,   " + 
				"			 fotoProgIes.NM_IES, fotoProgIes.SG_IES,   " + 
				"			 foto.NM_PROGRAMA, foto.CD_PROGRAMA, addDocente.NM_DOCENTE" + 
						FROM_PRODUCAO +
				"	WHERE evento.ID_EVENTO_INDICACAO <> :eventoId " + 
				"   AND addProducao.ID_ADD_PRODUCAO_INTELECTUAL = :idAddProducao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		q.setParameter("idAddProducao", idAddProducao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
			int i =0;
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setNomeTipoEvento(parseString(obj[i++]));
			dto.setNomeEvento(parseString(obj[i++]));
			dto.setNomeIes(parseString(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNomePPG(parseString(obj[i++]));
			dto.setCodigoPPG(parseString(obj[i++]));
			dto.setNomeDocente(parseString(obj[i++]));

			resultado.add(dto);
		}
		
		return resultado;
	}

	public List<AcompanhamentoIndicacaoDestaquesDto> findEventosByDestaqueEgresso(long idAddDiscente, long eventoId) {

		String sql = "SELECT tipo.NM_TIPO_EVENTO_INDICACAO, evento.NM_EVENTO_INDICACAO, " + 
				"	  fotoProgIes.NM_IES, fotoProgIes.SG_IES,   " + 
				"	  foto.NM_PROGRAMA, foto.CD_PROGRAMA,  " + 
						FROM_EGRESSO +
				"	  WHERE  evento.ID_EVENTO_INDICACAO <> :eventoId" + 
				"     AND addDiscente.ID_ADD_DISCENTE = :idAddDiscente";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		q.setParameter("idAddDiscente", idAddDiscente);
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
			int i =0;
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setNomeTipoEvento(parseString(obj[i++]));
			dto.setNomeEvento(parseString(obj[i++]));
			dto.setNomeIes(parseString(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNomePPG(parseString(obj[i++]));
			dto.setCodigoPPG(parseString(obj[i++]));

			resultado.add(dto);
		}
		
		return resultado;
	}
	
	public List<AcompanhamentoIndicacaoDestaquesDto> findProgramasComDestaquesProducaoByEventoAreaAvaliacao(long idAreaAvaliacao, long eventoId,
																												long idIes, long idPpg, PaginacaoListagem paginacao) {
		
		String sql =" SELECT DISTINCT(foto.ID_PROGRAMA), foto.NM_PROGRAMA, foto.CD_PROGRAMA, " + 
					" fotoProgIes.NM_IES, fotoProgIes.SG_IES, area.NM_AREA_AVALIACAO " + 
					" FROM PPG_CLASSIFICACAO_PRODUCAO.VM_EVENTO_PRODUCAO ind  " + 
					" INNER JOIN ppg_coleta.add_producao_intelectual addProducao ON addProducao.ID_ADD_PRODUCAO_INTELECTUAL = ind.ID_ADD_PRODUCAO_INTELECTUAL " + 
					" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES = addProducao.ID_ADD_FOTO_PROGRAMA_IES  " + 
					" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON foto.ID_ADD_FOTO_PROGRAMA = fotoProgIes.ID_ADD_FOTO_PROGRAMA  " + 
					" INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = foto.ID_AREA_AVALIACAO  " + 
					" WHERE ind.ID_EVENTO_INDICACAO = :eventoId " + 
					" AND ind.ID_AREA_AVALIACAO = :idAreaAvaliacao ";
		
		if(idIes > 0) sql += " AND ind.ID_IES = :idIes ";
		if(idPpg > 0) sql += " AND ind.ID_PROGRAMA = :idPpg ";
		
		sql += " ORDER BY foto.NM_PROGRAMA, fotoProgIes.NM_IES";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		q.setParameter("eventoId", eventoId);
		
		if(idIes > 0) 
			q.setParameter("idIes", idIes);
		
		if(idPpg > 0)
			q.setParameter("idPpg", idPpg);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(DISTINCT(cont.ID_PROGRAMA)) FROM (" + sql + ") cont");
			count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			count.setParameter("eventoId", eventoId);
			
			if(idIes > 0) 
				count.setParameter("idIes", idIes);
			
			if(idPpg > 0)
				count.setParameter("idPpg", idPpg);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		Map<Long, AcompanhamentoIndicacaoDestaquesDto> map = new HashMap<>();
		
		for(Object[] obj : list) {
			int i = 0;
			Long idPrograma = parseLong(obj[i++]);
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setNomePPG(parseString(obj[i++]));
			dto.setCodigoPPG(parseString(obj[i++]));
			dto.setNomeIes(parseString(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNomeAreaAvaliacao(parseString(obj[i++]));	
			
			if(!map.containsKey(idPrograma))
				map.put(idPrograma, dto);
			
		}
		resultado.addAll(map.values());
		
		return resultado;
	}
	
	public List<AcompanhamentoIndicacaoDestaquesDto> findProgramasComDestaquesEgressoByEventoAreaAvaliacao(long idAreaAvaliacao, long eventoId, long idIes, long idPpg, 
																												PaginacaoListagem paginacao) {

		String sql =" SELECT DISTINCT(foto.ID_PROGRAMA), foto.NM_PROGRAMA, " + 
				" foto.CD_PROGRAMA, fotoProgIes.NM_IES, fotoProgIes.SG_IES, area.NM_AREA_AVALIACAO  " +
				" FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " + 
				" INNER JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " + 
				" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES = addDiscente.ID_ADD_FOTO_PROGRAMA_IES " + 
				" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON foto.ID_ADD_FOTO_PROGRAMA = fotoProgIes.ID_ADD_FOTO_PROGRAMA  " + 
				" INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = foto.ID_AREA_AVALIACAO" + 
				" WHERE indicacao.ID_EVENTO_INDICACAO = :eventoId     " + 
				" AND area.ID_AREA_AVALIACAO = :idAreaAvaliacao ";
		
		if(idIes > 0) sql += " AND fotoProgIes.ID_IES = :idIes ";
		if(idPpg > 0) sql += " AND indicacao.ID_PROGRAMA = :idPpg ";
		
		sql += " ORDER BY foto.NM_PROGRAMA, fotoProgIes.NM_IES";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		q.setParameter("eventoId", eventoId);
		
		if(idIes > 0) 
			q.setParameter("idIes", idIes);
		
		if(idPpg > 0)
			q.setParameter("idPpg", idPpg);
		
		if(paginacao != null) {
		
			Query count = getEntityManager().createNativeQuery("SELECT Count(distinct(cont.ID_PROGRAMA)) FROM (" + sql + ") cont");
			count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			count.setParameter("eventoId", eventoId);
			
			if(idIes > 0) 
				count.setParameter("idIes", idIes);
			
			if(idPpg > 0)
				count.setParameter("idPpg", idPpg);
			
			paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		Map<Long, AcompanhamentoIndicacaoDestaquesDto> map = new HashMap<>();
		
		for(Object[] obj : list) {
			int i = 0;
			Long idPrograma = parseLong(obj[i++]);
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setNomePPG(parseString(obj[i++]));
			dto.setCodigoPPG(parseString(obj[i++]));
			dto.setNomeIes(parseString(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			dto.setNomeAreaAvaliacao(parseString(obj[i++]));	
			
			if(!map.containsKey(idPrograma))
				map.put(idPrograma, dto);

		}
		
		resultado.addAll(map.values());
		
		return resultado;
	}

	public List<AcompanhamentoIndicacaoDestaquesDto> findProgramasHabilitadosParaIndicarDestaquesByEventoAreaAvaliacao(long idAreaAvaliacao, long eventoId, 
																														long idIes, long idPpg, PaginacaoListagem paginacao) {
		
		String sql =" SELECT foto.NM_PROGRAMA, " + 
					" foto.CD_PROGRAMA," + 
					" area.NM_AREA_AVALIACAO," + 
					" fotoProgIes.NM_IES," + 
					" fotoProgIes.SG_IES" + 
					" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto   " + 
					" INNER JOIN (SELECT maiorAdd.ID_PROGRAMA, " + 
					"             MAX(maiorAdd.DH_FOTO) AS mf" + 
					"				FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maiorAdd   " + 
					"				INNER JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = maiorAdd.ID_CALENDARIO_EVENTO  " + 
					"				WHERE maiorAdd.TP_SITUACAO =  " + ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId() +
					"               AND maiorAdd.ID_AREA_AVALIACAO = :idAreaAvaliacao " +
					"				AND calendario.AN_BASE IN  " + 
					"					(SELECT anoEvento.AN_BASE  " + 
					"						FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO anoEvento  " + 
					"					    WHERE anoEvento.ID_EVENTO_INDICACAO = :eventoId  " + 
					"					 )  " + 
					"					 GROUP BY maiorAdd.ID_PROGRAMA " + 
					"  ) ultimaFoto ON ultimaFoto.ID_PROGRAMA = foto.ID_PROGRAMA " + 
					"  AND foto.DH_FOTO = ultimaFoto.mf " + 
					"  INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA "; 
					
					if(idIes > 0)
						sql += "AND (fotoProgIes.IN_PRINCIPAL_PROGRAMA_IES = 1 OR fotoProgIes.ID_IES =:idIes) ";
					else 
						sql += "  AND fotoProgIes.IN_PRINCIPAL_PROGRAMA_IES = 1 ";
					
			sql +=  "  INNER JOIN CORPORATIVO.AREA_AVALIACAO area ON area.ID_AREA_AVALIACAO = foto.ID_AREA_AVALIACAO" + 
					"  WHERE foto.ID_AREA_AVALIACAO = :idAreaAvaliacao ";
		
		if(idIes > 0) sql += "AND fotoProgIes.ID_IES = :idIes";
		if(idPpg > 0) sql += "AND foto.ID_PROGRAMA = :idPpg";
		
		sql += " ORDER BY foto.NM_PROGRAMA, fotoProgIes.NM_IES ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAreaAvaliacao", idAreaAvaliacao);
		q.setParameter("eventoId", eventoId);
		
		if(idIes > 0) 
			q.setParameter("idIes", idIes);
		
		if(idPpg > 0) 
			q.setParameter("idPpg", idPpg);
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(cont.NM_PROGRAMA) FROM (" + sql + ") cont");
			count.setParameter("idAreaAvaliacao", idAreaAvaliacao);
			count.setParameter("eventoId", eventoId);
			
			if(idIes > 0) 
				count.setParameter("idIes", idIes);
			
			if(idPpg > 0) 
				count.setParameter("idPpg", idPpg);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
			
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
			int i =0;
			
			AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
			dto.setNomePPG(parseString(obj[i++]));
			dto.setCodigoPPG(parseString(obj[i++]));
			dto.setNomeAreaAvaliacao(parseString(obj[i++]));			
			dto.setNomeIes(parseString(obj[i++]));
			dto.setSiglaIes(parseString(obj[i++]));
			resultado.add(dto);
			
		}
		
		return resultado;
	}
	
	public List<AcompanhamentoIndicacaoDestaquesDto> findDestaquesEgressoByPeriodosEventos(long idperiodo, long eventoId, long iesId,
			List<Long> ppgIdList,  PaginacaoListagem paginacao) {

		String sql = "SELECT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO, " + 
		" evento.nm_evento_indicacao, tipo.NM_TIPO_EVENTO_INDICACAO, " +
		" area.NM_AREA_AVALIACAO, addDiscente.NM_DISCENTE, addDiscente.ID_ADD_DISCENTE, " + 
		" fotoProgIes.NM_IES, fotoProgIes.SG_IES, " + 
		" foto.NM_PROGRAMA, foto.CD_PROGRAMA,  " + 
		" (SELECT LISTAGG(grau.NM_GRAU_ACADEMICO,'/')  " + 
		"	WITHIN GROUP (ORDER BY grau.NM_GRAU_ACADEMICO DESC)   " + 
		"	FROM CURSO.CURSO_PPG curso   " + 
		"	JOIN PPG_GESTAO.CURSO_SITUACAO st   " + 
		"	ON st.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL   " + 
		"	JOIN CORPORATIVO.GRAU_ACADEMICO grau   " + 
		"	ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO   " + 
		"	WHERE curso.ID_PROGRAMA      = foto.ID_PROGRAMA   " + 
		"	AND st.ID_TIPO_SITUACAO  <> 3   " + 
		" ) AS NM_NIVEL," + 
		" foto.NM_MODALIDADE, " +
		"      ( SELECT LISTAGG(eventos.NM_EVENTO_INDICACAO,',')  " + 
		"            WITHIN GROUP (ORDER BY eventos.NM_EVENTO_INDICACAO ASC) " + 
		"      FROM ( SELECT DISTINCT(ev.NM_EVENTO_INDICACAO) " + 
		"      FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO ind " + 
		"      INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO ev ON ev.ID_EVENTO_INDICACAO = ind.ID_EVENTO_INDICACAO " + 
		"      INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO a ON a.ID_EVENTO_INDICACAO = ev.ID_EVENTO_INDICACAO " + 
		"      WHERE ev.ID_EVENTO_INDICACAO <> :eventoId " + 
		"      AND ind.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE  " + 
		
		
		"      AND (ev.ID_PERIODO_AVALIACAO = ( " + 
		"                          SELECT pa.ID_PERIODO_AVALIACAO  " + 
		"                          FROM ppg_avaliacao.periodo_avaliacao pa  " + 
		"                          JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO e  " + 
		"                          ON pa.ID_PERIODO_AVALIACAO = e.ID_PERIODO_AVALIACAO " + 
		"                          WHERE e.ID_EVENTO_INDICACAO = :eventoId )" +
		"      OR a.AN_BASE IN (SELECT AN_BASE FROM PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO WHERE ID_EVENTO_INDICACAO = :eventoId) " + 
		"          ) ) eventos " + 
		"      ) AS outrosEventos " ;
		
			sql+= FROM_EGRESSO +
		" WHERE indicacao.ID_EVENTO_INDICACAO = :eventoId ";// +

		if(idperiodo > 0)
		sql += " AND evento.ID_PERIODO_AVALIACAO = :idperiodo ";
			
		if(iesId > 0)
		sql += " AND fotoProgIes.ID_IES =:iesId ";
		
		if(!ppgIdList.isEmpty())
		sql += " AND " + SQLUtil.gerarStringIn("fotoProgIes.ID_PROGRAMA", ppgIdList);

		sql += " ORDER BY addDiscente.NM_DISCENTE, fotoProgIes.NM_IES, foto.NM_PROGRAMA, foto.NM_MODALIDADE";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);

		if(iesId > 0)
		q.setParameter("iesId", iesId);

		if(idperiodo > 0)
		q.setParameter("idperiodo", idperiodo);


		if(paginacao != null){
		
		Query count = getEntityManager().createNativeQuery("SELECT Count(cont.NM_DISCENTE) FROM (" + sql + ") cont");
		count.setParameter("eventoId", eventoId);
		
		if(iesId > 0)
		count.setParameter("iesId", iesId);

		if(idperiodo > 0)
		count.setParameter("idperiodo", idperiodo);

		paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
		
		q.setFirstResult(paginacao.getFirstResult());
		q.setMaxResults(paginacao.getMaxResult());
		
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
		int i =0;
		
		AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
		dto.setIdIndicacao(parseLong(obj[i++]));
		dto.setNomeEvento(parseString(obj[i++]));
		dto.setNomeTipoEvento(parseString(obj[i++]));
		dto.setNomeAreaAvaliacao(parseString(obj[i++]));
		dto.setNomeEgressoOuProducao(parseString(obj[i++]));
		dto.setIdAddDiscente(parseLong(obj[i++]));
		dto.setNomeIes(parseString(obj[i++]));
		dto.setSiglaIes(parseString(obj[i++]));
		dto.setNomePPG(parseString(obj[i++]));
		dto.setCodigoPPG(parseString(obj[i++]));
		dto.setNivel(parseString(obj[i++]));
		dto.setModalidade(parseString(obj[i++]));
		dto.setNomeOutrosEventos(parseString(obj[i++]));
		
		if(dto.getNivel() != null)
		dto.setNivel(dto.getNivel().substring(0, 1).toUpperCase().concat(dto.getNivel().substring(1).toLowerCase()));
		
		dto.setModalidade(dto.getModalidade().substring(0, 1).toUpperCase().concat(dto.getModalidade().substring(1).toLowerCase()));
		
		resultado.add(dto);
		}
		
			return resultado;
		}

	public List<AcompanhamentoIndicacaoDestaquesDto> findDestaquesProducaoByPeriodosEventos(long idPeriodo, long eventoId, long iesId,
			List<Long> ppgIdList, PaginacaoListagem paginacao) {

		String sql = "SELECT vm.ID_INDICACAO_DESTAQUE_PRODUCAO, " +
		" vm.NM_TIPO_EVENTO_INDICACAO , vm.NM_EVENTO_INDICACAO, " +
		" addProducao.ID_TIPO_PRODUCAO,  " + 
		" vm.ID_ADD_PRODUCAO_INTELECTUAL, vm.NM_PRODUCAO, " + 
		" addDocente.NM_DOCENTE, vm.NM_AREA_AVALIACAO, " + 
		" vm.NM_IES, vm.SG_IES, " + 
		" vm.NM_PROGRAMA, vm.CD_PROGRAMA, " + 
		" (SELECT LISTAGG(grau.NM_GRAU_ACADEMICO,'/')     " + 
		"	WITHIN GROUP (ORDER BY grau.NM_GRAU_ACADEMICO DESC)      " + 
		"	FROM CURSO.CURSO_PPG curso      " + 
		"	JOIN PPG_GESTAO.CURSO_SITUACAO st      " + 
		"	ON st.ID_CURSO_SITUACAO = curso.ID_CURSO_SITUACAO_ATUAL      " + 
		"	JOIN CORPORATIVO.GRAU_ACADEMICO grau      " + 
		"	ON grau.ID_GRAU_ACADEMICO = curso.ID_GRAU_ACADEMICO      " + 
		"	WHERE curso.ID_PROGRAMA      = vm.ID_PROGRAMA      " + 
		"	AND st.ID_TIPO_SITUACAO  <> 3      " + 
		"	) AS NM_NIVEL, " + 
		" vm.NM_MODALIDADE, vm.OUTROS_EVENTOS," +
		" addProducao.dt_producao " + 
		" FROM PPG_CLASSIFICACAO_PRODUCAO.VM_EVENTO_PRODUCAO vm " + 
		" INNER JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON addProducao.ID_ADD_PRODUCAO_INTELECTUAL = vm.ID_ADD_PRODUCAO_INTELECTUAL " + 
		" LEFT JOIN PPG_COLETA.ADD_DOCENTE addDocente ON addDocente.ID_ADD_DOCENTE = vm.ID_ADD_DOCENTE " +
		" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " +
		" ON evento.ID_EVENTO_INDICACAO = vm.ID_EVENTO_INDICACAO " +
		" LEFT JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo on evento.ID_PERIODO_AVALIACAO = periodo.ID_PERIODO_AVALIACAO " +
		" WHERE vm.ID_EVENTO_INDICACAO = :eventoId ";

		if(idPeriodo > 0)
			sql += " AND evento.ID_PERIODO_AVALIACAO = :idperiodo ";

		if(iesId > 0)
		sql += "AND vm.ID_IES = :iesId ";

		if (!ppgIdList.isEmpty())
			sql += " AND " + SQLUtil.gerarStringIn("vm.ID_PROGRAMA", ppgIdList);

		sql += " ORDER BY vm.NM_PRODUCAO, vm.NM_IES, vm.NM_PROGRAMA, vm.NM_MODALIDADE";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("eventoId", eventoId);
		
		if(iesId > 0) q.setParameter("iesId", iesId);
		if(idPeriodo > 0) q.setParameter("idperiodo", idPeriodo);

		if(paginacao != null){
		
		Query count = getEntityManager().createNativeQuery("SELECT Count(cont.NM_PRODUCAO) FROM (" + sql + ") cont");
		count.setParameter("eventoId", eventoId);
		
		if(iesId > 0) count.setParameter("iesId", iesId);
		if(idPeriodo > 0) count.setParameter("idperiodo", idPeriodo);

		paginacao.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
		
		q.setFirstResult(paginacao.getFirstResult());
		q.setMaxResults(paginacao.getMaxResult());
		
		}
		
		@SuppressWarnings("unchecked")
		List<Object[]> list = q.getResultList();
		List<AcompanhamentoIndicacaoDestaquesDto> resultado = new ArrayList<>();
		
		for(Object[] obj : list) {
		int i =0;
		
		AcompanhamentoIndicacaoDestaquesDto dto = new AcompanhamentoIndicacaoDestaquesDto();
		dto.setIdIndicacao(parseLong(obj[i++]));
		dto.setNomeTipoEvento(parseString(obj[i++]));
		dto.setNomeEvento(parseString(obj[i++]));
		dto.setIdTipoProducao(parseLong(obj[i++]));
		dto.setIdAddProducao(parseLong(obj[i++]));
		dto.setNomeEgressoOuProducao(parseString(obj[i++]));
		dto.setNomeDocente(parseString(obj[i++]));
		dto.setNomeAreaAvaliacao(parseString(obj[i++]));
		dto.setNomeIes(parseString(obj[i++]));
		dto.setSiglaIes(parseString(obj[i++]));
		dto.setNomePPG(parseString(obj[i++]));
		dto.setCodigoPPG(parseString(obj[i++]));
		dto.setNivel(parseString(obj[i++]));
		dto.setModalidade(parseString(obj[i++]));
		dto.setNomeOutrosEventos(parseString(obj[i++]));
		
		if(dto.getNivel() != null) {
		if(dto.getNivel().length() > 0) {
		dto.setNivel(dto.getNivel().substring(0, 1).toUpperCase().concat(dto.getNivel().substring(1).toLowerCase()));
		}				
		}
		dto.setModalidade(dto.getModalidade().substring(0, 1).toUpperCase().concat(dto.getModalidade().substring(1).toLowerCase()));
		dto.setDtProducao(parseDate(obj[i++]));
		resultado.add(dto);
		}
		
			return resultado;
		}


}
