package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueEgresso;
import br.gov.capes.sucupira.classificacao_producao.dto.EgressoIndicacaoDto;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDiscente;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class IndicacaoDestaqueEgressoDao extends GenericDao {
	
	public List<EgressoIndicacaoDto> findAllByProgramaAnos(long idPrograma, List<Integer> anos){
		
		String sql = 	" SELECT addDiscente.ID_ADD_DISCENTE, addDiscente.NM_DISCENTE " + 
						" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto " + 
						" JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON foto.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO " + 
						" JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON foto.ID_ADD_FOTO_PROGRAMA = addDiscente.ID_ADD_FOTO_PROGRAMA " + 
						" WHERE addDiscente.ID_TP_DISCENTE_SITUACAO IN (:titulado, :mudancaDefesa) " +
						" AND " + SQLUtil.gerarStringIn("EXTRACT (YEAR FROM addDiscente.DT_SITUACAO_DISCENTE)", anos) +
						" AND " + SQLUtil.gerarStringIn("calendario.AN_BASE", anos) +
						" AND foto.ID_PROGRAMA = :idPrograma " + 
						" AND foto.TP_SITUACAO = :sitHomologadaProReitor " + 
						" ORDER BY addDiscente.NM_DISCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPrograma", idPrograma);
		q.setParameter("sitHomologadaProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("titulado", DiscenteSituacao.TITULADO);
		q.setParameter("mudancaDefesa", DiscenteSituacao.MUDANCA_COM_DEFESA);		
		
		List<Object[]> lista = q.getResultList();
		List<EgressoIndicacaoDto> egressos = new ArrayList<EgressoIndicacaoDto>();
		
		for (Object[] obj : lista) {
			
			EgressoIndicacaoDto dto = new EgressoIndicacaoDto();
			dto.setIdAddDiscente(parseLong(obj[0]));
			dto.setNome(parseString(obj[1]));
			
			egressos.add(dto);
		}
		
		return egressos;
	}
	
	public List<EgressoIndicacaoDto> findGeral(long idEvento, long idPrograma, List<Integer> anos, Long idNivel, 
												List<Long> idsEgressos, PaginacaoListagem paginacao, List<Long> programasOrigem){
		
		boolean whereNivel = idNivel != null && idNivel > 0;
		boolean whereEgressos = idsEgressos != null && idsEgressos.size() > 0;
		boolean whereAnos = anos != null && anos.size() > 0;
		boolean whereProgramasOrigem = programasOrigem != null && programasOrigem.size() > 0;
		
		List<Long> ids = new ArrayList<>();
		
		if(whereProgramasOrigem) {
			ids.addAll(programasOrigem);
			ids.add(idPrograma);
		}
		
		String sql =	" WITH INDICADOS AS ( " + 
						"  SELECT indicacao.ID_ADD_DISCENTE, indicacao.ID_INDICACAO_DESTAQUE_EGRESSO as id ,addDiscenteIndicado.ID_PESSOA," +
						"  addDiscenteIndicado.NR_DOCUMENTO_DISCENTE " + 
						"  FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " + 
						"  JOIN PPG_COLETA.ADD_DISCENTE addDiscenteIndicado ON indicacao.ID_ADD_DISCENTE = addDiscenteIndicado.ID_ADD_DISCENTE " + 
						"  WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento " + 
						(whereProgramasOrigem ? " AND " + SQLUtil.gerarStringIn("indicacao.ID_PROGRAMA", ids) : " AND indicacao.ID_PROGRAMA = :idPrograma ") + 
						" ) " +
						" SELECT addDiscente.ID_ADD_DISCENTE, addDiscente.ID_PESSOA, addDiscente.NM_DISCENTE, " +
						" 	addDiscente.NM_GRAU_ACADEMICO, EXTRACT (YEAR FROM addDiscente.DT_SITUACAO_DISCENTE), foto.ID_PROGRAMA " +
						" FROM PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT foto " + 
						" 	JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON foto.ID_CALENDARIO_EVENTO = calendario.ID_CALENDARIO_EVENTO " + 
						" 	JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON foto.ID_ADD_FOTO_PROGRAMA = addDiscente.ID_ADD_FOTO_PROGRAMA " +
						" 	LEFT JOIN INDICADOS indicado ON  indicado.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " + 
						" WHERE addDiscente.ID_TP_DISCENTE_SITUACAO IN (:titulado, :mudancaDefesa) " +
						(whereProgramasOrigem ? " AND " + SQLUtil.gerarStringIn("foto.ID_PROGRAMA", ids) : " AND foto.ID_PROGRAMA = :idPrograma ") + 
						" 	AND foto.TP_SITUACAO = :sitHomologadaProReitor " +
						"	AND indicado.id IS NULL "; 
		
		if (whereNivel)
			sql += " AND addDiscente.ID_GRAU_ACADEMICO = :nivel ";
		
		if (whereAnos)
			sql += 	" AND " + SQLUtil.gerarStringIn("EXTRACT (YEAR FROM addDiscente.DT_SITUACAO_DISCENTE)", anos) +
					" AND " + SQLUtil.gerarStringIn("calendario.AN_BASE", anos);
		
		if (whereEgressos)
			sql += " AND " + SQLUtil.gerarStringIn("addDiscente.ID_ADD_DISCENTE", idsEgressos);
		
		sql += " ORDER BY addDiscente.NM_DISCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if(!whereProgramasOrigem)
			q.setParameter("idPrograma", idPrograma);

		q.setParameter("idEvento", idEvento);
		q.setParameter("sitHomologadaProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		q.setParameter("titulado", DiscenteSituacao.TITULADO);
		q.setParameter("mudancaDefesa", DiscenteSituacao.MUDANCA_COM_DEFESA);
		
		Query count = getEntityManager().createNativeQuery("SELECT COUNT(1) FROM ("+sql+")");
		
		
		if(!whereProgramasOrigem)
			count.setParameter("idPrograma", idPrograma);
		
		count.setParameter("idEvento", idEvento);
		count.setParameter("sitHomologadaProReitor", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		count.setParameter("titulado", DiscenteSituacao.TITULADO);
		count.setParameter("mudancaDefesa", DiscenteSituacao.MUDANCA_COM_DEFESA);

		if (whereNivel) {
			q.setParameter("nivel", idNivel);
			count.setParameter("nivel", idNivel);
		}
		
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);
		}
		
		Integer total = parseInteger(count.getSingleResult());
		paginacao.setTotalRegistros(total);

		q.setFirstResult(paginacao.getFirstResult());
		q.setMaxResults(paginacao.getMaxResult());
		
		List<Object[]> lista = q.getResultList();
		List<EgressoIndicacaoDto> egressos = new ArrayList<EgressoIndicacaoDto>();
		
		for (Object[] obj : lista) {
			int i = 0;
			EgressoIndicacaoDto dto = new EgressoIndicacaoDto();
			
			dto.setIdAddDiscente(parseLong(obj[i++]));
			dto.setIdPessoa(parseLong(obj[i++]));
			dto.setNome(parseString(obj[i++]));
			dto.setNivel(parseString(obj[i++]));
			dto.setAnoTitulacao(parseInteger(obj[i++]));
			dto.setIdPrograma(parseLong(obj[i++]));
			
			if(programasOrigem != null && programasOrigem.contains(dto.getIdPrograma()))
				dto.setIdProgramaOrigem(dto.getIdPrograma());
			
			egressos.add(dto);
		}
		
		return egressos;
	}
	
	public List<EgressoIndicacaoDto> findIndicados(long idEvento, long idPrograma, List<Long> nrPeriodos,
													List<Integer> anos, Long idNivel, List<Long> idsEgressos, List<Long> programasOrigem, long idPessoa){
		
		boolean whereNivel = idNivel != null && idNivel > 0;
		boolean whereEgressos = idsEgressos != null && idsEgressos.size() > 0;
		boolean whereAnos = anos != null && anos.size() > 0;
		boolean whereProgramasOrigem = programasOrigem != null && programasOrigem.size() > 0;
		boolean whereIdPessoa = idPessoa > 0;

		List<Long> ids = new ArrayList<>();
		
		if(whereProgramasOrigem) {
			ids.addAll(programasOrigem);
			ids.add(idPrograma);
		}
		
		String sql = 	" SELECT addDiscente.ID_ADD_DISCENTE, addDiscente.NM_DISCENTE, addDiscente.NM_GRAU_ACADEMICO, " +
						" EXTRACT (YEAR FROM addDiscente.DT_SITUACAO_DISCENTE), periodo.NR_PERIODO, indicacao.ID_INDICACAO_DESTAQUE_EGRESSO, indicacao.ID_PROGRAMA, addDiscente.ID_PESSOA  " +
						" FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " + 
						" JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO periodo ON indicacao.ID_EVENTO_INDICACAO = periodo.ID_EVENTO_INDICACAO " + 
						" JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON addDiscente.ID_ADD_DISCENTE = indicacao.ID_ADD_DISCENTE  " + 
						" WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento " + 
						(whereProgramasOrigem ? " AND " + SQLUtil.gerarStringIn("indicacao.ID_PROGRAMA", ids) : " AND indicacao.ID_PROGRAMA = :idPrograma ") +
						" AND EXTRACT (YEAR FROM addDiscente.DT_SITUACAO_DISCENTE) = periodo.AN_BASE ";
		
		if (ValidatorUtil.isNotEmpty(nrPeriodos))
			sql += " AND " + SQLUtil.gerarStringIn("periodo.NR_PERIODO", nrPeriodos);
		
		if (whereNivel)
			sql += " AND addDiscente.ID_GRAU_ACADEMICO = :nivel ";
		
		if (whereAnos)
			sql += 	" AND " + SQLUtil.gerarStringIn("EXTRACT (YEAR FROM addDiscente.DT_SITUACAO_DISCENTE)", anos);
		
		if (whereEgressos)
			sql += " AND " + SQLUtil.gerarStringIn("addDiscente.ID_ADD_DISCENTE", idsEgressos);

		if (whereIdPessoa)
			sql += " AND addDiscente.ID_PESSOA = :idPessoa ";
		
		sql += " ORDER BY addDiscente.NM_DISCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		
		if(!whereProgramasOrigem)
			q.setParameter("idPrograma", idPrograma);
		
		if (whereNivel)
			q.setParameter("nivel", idNivel);

		if (whereIdPessoa)
			q.setParameter("idPessoa", idPessoa);

		List<Object[]> lista = q.getResultList();
		List<EgressoIndicacaoDto> egressos = new ArrayList<>();
		
		for (Object[] obj : lista) {
			int i = 0;
			EgressoIndicacaoDto dto = new EgressoIndicacaoDto();
			
			dto.setIdAddDiscente(parseLong(obj[i++]));
			dto.setNome(parseString(obj[i++]));
			dto.setNivel(parseString(obj[i++]));
			dto.setAnoTitulacao(parseInteger(obj[i++]));
			dto.setPeriodo(parseInteger(obj[i++]));
			dto.setIdIndicacao(parseLong(obj[i++]));
			dto.setIdPrograma(parseLong(obj[i++]));
			dto.setIdPessoa(parseLong(obj[i++]));
			
			if(ValidatorUtil.isNotEmpty(programasOrigem) && programasOrigem.contains(dto.getIdPrograma()))
				dto.setIdProgramaOrigem(dto.getIdPrograma());
			
			egressos.add(dto);
		}
		
		return egressos;
	}

	public IndicacaoDestaqueEgresso findById(long id) {
		
		String sql = "SELECT i.ID_INDICACAO_DESTAQUE_EGRESSO, i.ID_EVENTO_INDICACAO," +
				 	 " i.ID_PROGRAMA, i.ID_ADD_DISCENTE, i.DS_JUSTIFICATIVA  " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO i " +
				 	 " WHERE i.ID_INDICACAO_DESTAQUE_EGRESSO = :id";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", id);
		
		IndicacaoDestaqueEgresso indicacao = new IndicacaoDestaqueEgresso();
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista) {
			int i = 0;
			indicacao.setId(parseLong(obj[i++]));
			indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(parseLong(obj[i++])));
			indicacao.setPrograma(new Programa(parseLong(obj[i++])));
			indicacao.setAddDiscente(new AddDiscente(parseLong(obj[i++])));
			indicacao.setJustificativa(parseString(obj[i++]));
		}
		
		return indicacao;
	}
	
}
