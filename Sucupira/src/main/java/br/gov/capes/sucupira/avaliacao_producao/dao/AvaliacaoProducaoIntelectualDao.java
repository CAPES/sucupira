package br.gov.capes.sucupira.avaliacao_producao.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao_producao.dto.AvaliacaoDestaqueDto;
import br.gov.capes.sucupira.avaliacao_producao.dto.AvaliacaoProducaoIntelectualDto;

public class AvaliacaoProducaoIntelectualDao extends GenericDao {

	private static final long serialVersionUID = 6152498760581367022L;

	public List<AreaAvaliacao> getAreasUsuarioLogado(Long idPessoa) {
		String sql = "SELECT DISTINCT area.id_area_avaliacao, " + 
				" area.nm_area_avaliacao " + 
				" FROM PPG_AVALIACAO.contexto_relacionamento cr " + 
				" JOIN ppg_avaliacao.contexto_avaliacao ca ON ca.id_contexto_avaliacao = cr.id_contexto_avaliacao " + 
				" JOIN corporativo.area_avaliacao area ON ca.id_area_avaliacao = area.id_area_avaliacao " + 
				" JOIN ppg_avaliacao.etapa_avaliacao      etapa ON etapa.id_etapa_avaliacao = ca.id_etapa_avaliacao " + 
				" JOIN ppg_avaliacao.periodo_avaliacao    periodo ON periodo.id_periodo_avaliacao = etapa.id_periodo_avaliacao " + 
				" JOIN corporativo.relacionamento_pessoa rel ON rel.id_relacionamento = cr.id_relacionamento " + 
				" JOIN corporativo.papel_pessoa pp ON pp.id_papel_pessoa = rel.id_sub_papel " + 
				" JOIN corporativo.pessoa p ON p.id_pessoa = pp.id_pessoa " + 
				" WHERE " + SQLUtil.gerarStringIn("periodo.id_periodo_avaliacao", Arrays.asList(13, 15)) +
				" AND etapa.id_subtp_etapa = 2 " + 
				" AND " + SQLUtil.gerarStringIn("etapa.id_tp_etapa", Arrays.asList(4, 5)) +
				" AND etapa.id_tp_avaliacao = 1 " + 
				" AND p.id_pessoa = :idPessoa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPessoa", idPessoa);
		
		List<AreaAvaliacao> areas = new ArrayList<>();
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj : result) {
			int i = 0;
			
			AreaAvaliacao a = new AreaAvaliacao(parseLong(obj[i++]), parseString(obj[i++]));
			areas.add(a);
		}
		
		return areas;
	}
	
	public List<AvaliacaoProducaoIntelectualDto> consultarProducoes(List<Long> idsAreas, long idPrograma, PaginacaoListagem paginacaoListagem) {
		String projecao = 
				"SELECT dp.id_DISTRIBUICAO_PRODUCAO, " + 
				"addProducao.ID_ADD_PRODUCAO_INTELECTUAL,   " + 
				"pc.NM_PRODUCAO,      " + 
				"pr.ID_PRODUCAO_RELEVANTE, " + 
				"pc.AN_PRODUCAO, " + 
				"pc.NM_TP_PRODUCAO,  " + 
				"pc.NM_SUBTP_PRODUCAO,  " + 
				"ap.NM_PESSOA, " +
				"pc.id_programa ";
		
		String sql  =
				" FROM PPG_CLASSIFICACAO_PRODUCAO.DISTRIBUICAO_PRODUCAO dp " + 
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.ficha_avaliacao_preenchida fp ON fp.id_DISTRIBUICAO_PRODUCAO = dp.id_DISTRIBUICAO_PRODUCAO " + 
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.DISTRIBUICAO_EVENTO de ON de.ID_DISTRIBUICAO_EVENTO = dp.ID_DISTRIBUICAO_EVENTO      " + 
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.evento_classificacao ev ON ev.id_evento_classificacao = de.id_evento_classificacao " +
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.PRODUCAO_CLASSIFICACAO pc ON pc.ID_PRODUCAO_CLASSIFICACAO = dp.ID_PRODUCAO_CLASSIFICACAO      " + 
				" INNER JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL addProducao ON addProducao.ID_ADD_PRODUCAO_INTELECTUAL = pc.ID_ADD_PRODUCAO  " + 
				" INNER JOIN PPG_COLETA.ADD_FOTO_PROGRAMA afp ON afp.CD_PROGRAMA = pc.CD_PROGRAMA AND afp.ID_ADD_FOTO_PROGRAMA = pc.ID_ADD_FOTO_PROGRAMA  " + 
				" AND  afp.IN_PROGRAMA_FORMACAO = ev.IN_EVENTO_PROF " +
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.AUTOR_PRODUCAO ap ON ap.ID_PRODUCAO_CLASSIFICACAO = pc.ID_PRODUCAO_CLASSIFICACAO  " + 
				" AND ap.IN_AUTOR_PRINCIPAL = 1 " +
				" LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.PRODUCAO_RELEVANTE PR ON pr.ID_PRODUCAO_CLASSIFICACAO = pc.ID_PRODUCAO_CLASSIFICACAO    " + 
				" WHERE (pc.ID_PRODUCAO_CLASS_PRINCIPAL IS NULL OR pc.ID_PRODUCAO_CLASS_PRINCIPAL = pc.ID_PRODUCAO_CLASSIFICACAO)       " + 
				" AND " + SQLUtil.gerarStringIn("de.ID_AREA_AVALIACAO", idsAreas) + 
				" AND de.ID_FASE_CLASSIFICACAO = 2  " +
				(idPrograma > 0 ? " AND pc.id_programa = :idPrograma " : " ") +
				" ORDER BY pc.NM_PRODUCAO, pc.NM_TP_PRODUCAO";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(paginacaoListagem != null) {
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(dp.id_DISTRIBUICAO_PRODUCAO)  " + sql);
			
			if(idPrograma > 0)
				count.setParameter("idPrograma", idPrograma);
			
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
			
		}
		
		List<AvaliacaoProducaoIntelectualDto> producoes = new ArrayList<>();
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj : result) {
			int i = 0;
			
			AvaliacaoProducaoIntelectualDto dto = new AvaliacaoProducaoIntelectualDto();
			dto.setIdDistribuicao(parseLong(obj[i++]));
			dto.setIdAddProducao(parseLong(obj[i++]));
			dto.setNomeProducao(parseString(obj[i++]));
			dto.setIdProducaoRelevante(parseLong(obj[i++]));
			dto.setAno(parseInteger(obj[i++]));
			dto.setNomeTipoProducao(parseString(obj[i++]));
			dto.setNomeSubtipoProducao(parseString(obj[i++]));
			dto.setNomeAutor(parseString(obj[i++]));
			dto.setIdPrograma(parseLong(obj[i++]));
			
			producoes.add(dto);
		}
		
		
		return producoes;
	}
	
	public List<AvaliacaoDestaqueDto> consultarDestaquesEgresso(List<Long> idsAreas, long idPrograma, long idEvento, PaginacaoListagem paginacaoListagem) {
		String projecao = 
				" SELECT indicacao.ID_INDICACAO_DESTAQUE_EGRESSO, " + 
				" addDiscente.ID_ADD_DISCENTE, " + 
				" addDiscente.NM_DISCENTE, " + 
				" addDiscente.NM_GRAU_ACADEMICO, " +
				" EXTRACT (YEAR FROM addDiscente.DT_SITUACAO_DISCENTE), " +
				" fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA ";
		
		String sql  =
				" FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_EGRESSO indicacao " + 
				" JOIN PPG_COLETA.ADD_DISCENTE addDiscente ON indicacao.ID_ADD_DISCENTE = addDiscente.ID_ADD_DISCENTE " + 
				" JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES fotoProgIes ON addDiscente.ID_ADD_FOTO_PROGRAMA_IES = fotoProgIes.ID_ADD_FOTO_PROGRAMA_IES " + 
				" JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON fotoProgIes.ID_ADD_FOTO_PROGRAMA = foto.ID_ADD_FOTO_PROGRAMA " + 
				" JOIN PPG_GESTAO.programa_ppg ppg on ppg.id_programa = foto.id_programa " + 
				" JOIN corporativo.area_conhecimento ac ON ac.id_area_conhecimento = ppg.id_area_conhecimento_atual " + 
				" JOIN corporativo.area_avaliacao aa ON aa.id_area_avaliacao = ac.id_area_avaliacao " + 
				" JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida " +
				" ON fichaPreenchida.ID_INDICACAO_DESTAQUE_EGRESSO = indicacao.ID_INDICACAO_DESTAQUE_EGRESSO " +
				" WHERE " + SQLUtil.gerarStringIn("aa.ID_AREA_AVALIACAO", idsAreas) +
				" AND indicacao.id_evento_indicacao = :idEvento " +
				(idPrograma > 0 ? " AND ppg.id_programa = :idPrograma " : " ") +
				" ORDER BY addDiscente.NM_DISCENTE ";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		q.setParameter("idEvento", idEvento);
		
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(paginacaoListagem != null) {
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(indicacao.ID_INDICACAO_DESTAQUE_EGRESSO)  " + sql);
			count.setParameter("idEvento", idEvento); 
			if(idPrograma > 0)
				count.setParameter("idPrograma", idPrograma);
			
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
			
		}
		
		List<AvaliacaoDestaqueDto> producoes = new ArrayList<>();
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj : result) {
			int i = 0;
			
			AvaliacaoDestaqueDto dto = new AvaliacaoDestaqueDto();
			dto.setIdIndicacao(parseLong(obj[i++]));
			dto.setIdAddDiscente(parseLong(obj[i++]));
			dto.setNomeAutor(parseString(obj[i++]));
			dto.setGrauAcademicoEgresso(parseString(obj[i++]));
			dto.setAnoTitulacaoEgresso(parseInteger(obj[i++]));
			dto.setIdFicha(parseLong(obj[i++]));
			
			producoes.add(dto);
		}
		
		return producoes;
	}
	
	public List<AvaliacaoDestaqueDto> consultarDestaquesProducoes(List<Long> idsAreas, long idPrograma, long idEvento, PaginacaoListagem paginacaoListagem) {
		String projecao = " SELECT destaque.ID_ADD_PRODUCAO_INTELECTUAL," +
				" indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO,  " + 
				" indicacao.NM_PRODUCAO as NM_PRODUCAO,  " + 
				" indicacao.NM_AUTOR , " + 
				" addp.NM_TIPO_PRODUCAO, " + 
				" addp.NM_SUBTIPO_PRODUCAO, " + 
				" EXTRACT(YEAR FROM addp.DT_PRODUCAO), " + 
				" fichaPreenchida.ID_FICHA_DESTAQUE_PREENCHIDA, " +
				" indicacao.ID_AREA_AVALIACAO " ;
		
		String sql  =
				" FROM PPG_CLASSIFICACAO_PRODUCAO.VM_PRODUCAO_DESTAQUE indicacao " + 
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA fichaPreenchida " +
				" ON fichaPreenchida.ID_INDICACAO_DESTAQUE_PRODUCAO = indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO " + 
				" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO destaque " +
				" ON destaque.ID_INDICACAO_DESTAQUE_PRODUCAO = indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO " + 
				" INNER JOIN ppg_coleta.add_producao_intelectual addp ON addp.ID_ADD_PRODUCAO_INTELECTUAL = destaque.ID_ADD_PRODUCAO_INTELECTUAL " + 
				" WHERE " + SQLUtil.gerarStringIn("indicacao.ID_AREA_AVALIACAO", idsAreas) +
				" AND indicacao.id_evento_indicacao = :idEvento " +
				(idPrograma > 0 ? "AND indicacao.ID_PROGRAMA = :idPrograma" : " ") + 
				" ORDER BY indicacao.nm_producao";
		
		Query q = getEntityManager().createNativeQuery(projecao + sql);
		q.setParameter("idEvento", idEvento);
		if(idPrograma > 0)
			q.setParameter("idPrograma", idPrograma);
		
		if(paginacaoListagem != null) {
			
			Query count = getEntityManager().createNativeQuery("SELECT Count(destaque.ID_ADD_PRODUCAO_INTELECTUAL)  " + sql);
			count.setParameter("idEvento", idEvento);
			if(idPrograma > 0)
				count.setParameter("idPrograma", idPrograma);
			
			paginacaoListagem.setTotalRegistros(Integer.parseInt(""+count.getSingleResult()));
			
			q.setFirstResult(paginacaoListagem.getFirstResult());
			q.setMaxResults(paginacaoListagem.getMaxResult());
			
		}
		
		List<AvaliacaoDestaqueDto> producoes = new ArrayList<>();
		List<Object[]> result = q.getResultList();
		
		for(Object[] obj : result) {
			int i = 0;
			
			AvaliacaoDestaqueDto dto = new AvaliacaoDestaqueDto();
			dto.setIdAddProducao(parseLong(obj[i++]));
			dto.setIdIndicacao(parseLong(obj[i++]));
			dto.setNomeProducao(parseString(obj[i++]));
			dto.setNomeAutor(parseString(obj[i++]));
			dto.setNomeTipoProducao(parseString(obj[i++]));
			dto.setNomeSubtipoProducao(parseString(obj[i++]));
			dto.setAno(parseInteger(obj[i++]));
			dto.setIdFicha(parseLong(obj[i++]));
			dto.setIdArea(parseLong(obj[i++]));
			
			producoes.add(dto);
		}
		
		return producoes;
	}

	
}
