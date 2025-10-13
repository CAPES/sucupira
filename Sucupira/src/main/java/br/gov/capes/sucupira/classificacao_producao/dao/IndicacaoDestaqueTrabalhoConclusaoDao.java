package br.gov.capes.sucupira.classificacao_producao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueTrabalhoConclusao;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class IndicacaoDestaqueTrabalhoConclusaoDao extends GenericDao {

	public List<IndicacaoDestaqueTrabalhoConclusao> findGeral(long eventoIndicacaoId, long programaId, 
			List<Long> programasOrigemMigracao, long instituicaoEnsinoId, long addProducaoId, List<Integer> anos, List<Long> subtiposId,
			String titulo, String autor, String orientador, long areaConcentracaoId, long linhaPesquisaId,
			long projetoPesquisaId, Date inicio, Date fim, PaginacaoListagem paginacao){
		
		String sql = " SELECT " + 
					 "	indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, " + 
					 "	ppg.ID_PROGRAMA, ppg.NM_PROGRAMA, ppg.CD_PROGRAMA_PPG, " + 
					 "	ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " + 
					 "	tcc.ID_ADD_PRODUCAO_INTELECTUAL, tcc.ID_DOCUMENTO, tcc.NM_PRODUCAO, tcc.NM_TIPO_PRODUCAO, " + 
					 "	tcc.NM_SUBTIPO_PRODUCAO, tcc.DT_DEFESA, tcc.DT_PRODUCAO, "+
					 "  autorPrincipal.ID_ADD_AUTOR_PRODUCAO, autorPrincipal.NM_AUTOR, " + 
					 "	evento.ID_EVENTO_INDICACAO, evento.NM_EVENTO_INDICACAO , indicacao.NR_ORDEM, mp.ID_PROGRAMA_ORIGEM "+ 
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " + 
					 "	JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " + 
					 "		ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO " + 
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG ppg " + 
					 "		ON ppg.ID_PROGRAMA = indicacao.ID_PROGRAMA " + 
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies " + 
					 "		ON ies.ID_INSTITUICAO_ENSINO = indicacao.ID_INSTITUICAO_ENSINO " + 
					 "	JOIN CORPORATIVO.PESSOA pessoaIes " + 
					 "		ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " + 
					 "	JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL tcc " + 
					 "		ON tcc.ID_ADD_PRODUCAO_INTELECTUAL = indicacao.ID_ADD_PRODUCAO_INTELECTUAL " + 
					 "  JOIN PPG_COLETA.ADD_FOTO_PROGRAMA afp  ON afp.ID_ADD_FOTO_PROGRAMA = tcc.ID_ADD_FOTO_PROGRAMA	" +
					 "  LEFT JOIN PPG_GESTAO.MIGRACAO_PROGRAMA mp ON mp.ID_PROGRAMA_DESTINO = ppg.ID_PROGRAMA AND EXTRACT(YEAR FROM tcc.DT_PRODUCAO) < EXTRACT(YEAR FROM mp.DT_REFERENCIA)" +
					 "	JOIN ( " + 
					 "		SELECT autor.ID_ADD_AUTOR_PRODUCAO, autor.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					 "		COALESCE(discente.NM_DISCENTE, " + 
					 "			COALESCE(docente.NM_DOCENTE, " + 
					 "				COALESCE(participante.NM_PARTICIPANTE_EXTERNO, " + 
					 "					COALESCE(posDoc.NM_PESSOA_POS_DOC , " + 
					 "							COALESCE(egresso.NM_PESSOA ,autor.NM_AUTOR))))) AS NM_AUTOR " + 
					 "		FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
					 "		LEFT JOIN PPG_COLETA.ADD_DISCENTE discente ON discente.ID_ADD_DISCENTE = autor.ID_ADD_DISCENTE " + 
					 "		LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON docente.ID_ADD_DOCENTE = autor.ID_ADD_DOCENTE " + 
					 "		LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON participante.ID_ADD_PARTICIPANTE_EXTERNO = autor.ID_ADD_PARTICIPANTE_EXTERNO " + 
					 "		LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON posDoc.ID_ADD_POS_DOC = autor.ID_ADD_POS_DOC " + 
					 "		LEFT JOIN PPG_COLETA.ADD_EGRESSO egresso ON egresso.ID_ADD_EGRESSO = autor.ID_ADD_EGRESSO " + 
					 "		WHERE autor.NR_ORDEM = ( " + 
					 "			SELECT MIN(autorPrincipal.NR_ORDEM) " + 
					 "			FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal " + 
					 "			WHERE autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = autor.ID_ADD_PRODUCAO_INTELECTUAL) " + 
					 "	) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = tcc.ID_ADD_PRODUCAO_INTELECTUAL " +
					 "	LEFT JOIN ( " + 
					 "		SELECT " + 
					 "			orientadorTcc.ID_ADD_PRODUCAO_INTELECTUAL, " + 
					 "			orientadorTcc.IN_PRINCIPAL, " + 
					 "			COALESCE(docente.NM_DOCENTE, " + 
					 "				COALESCE(participante.NM_PARTICIPANTE_EXTERNO, posDoc.NM_PESSOA_POS_DOC)) AS NM_ORIENTADOR " + 
					 "		FROM " + 
					 "			PPG_COLETA.ADD_ORIENTACAO_TCC orientadorTcc " + 
					 "		JOIN PPG_COLETA.ADD_ORIENTACAO orientador ON " + 
					 "			orientador.ID_ADD_ORIENTACAO = orientadorTcc.ID_ADD_ORIENTACAO " + 
					 "		LEFT JOIN PPG_COLETA.ADD_DOCENTE docente ON " + 
					 "			docente.ID_ADD_DOCENTE = orientador.ID_ADD_DOCENTE " + 
					 "		LEFT JOIN PPG_COLETA.ADD_PARTICIPANTE_EXTERNO participante ON " + 
					 "			participante.ID_ADD_PARTICIPANTE_EXTERNO = orientador.ID_ADD_PARTICIPANTE_EXTERNO " + 
					 "		LEFT JOIN PPG_COLETA.ADD_POS_DOC posDoc ON " + 
					 "			posDoc.ID_ADD_POS_DOC = orientador.ID_ADD_POS_DOC ) orientadorPrincipal ON " + 
					 "		orientadorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = tcc.ID_ADD_PRODUCAO_INTELECTUAL " + 
					 "			AND orientadorPrincipal.IN_PRINCIPAL = :principal " + 
					 "	LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = tcc.ID_ADD_CONTEXTO" + 
					 " WHERE evento.ID_TIPO_EVENTO_INDICACAO = :tipoEvento ";
		
		if (eventoIndicacaoId > 0) {
			sql += " AND evento.ID_EVENTO_INDICACAO = :eventoIndicacaoId ";
		}
		if (programaId > 0 && ValidatorUtil.isEmpty(programasOrigemMigracao)) {
			sql += " AND ppg.ID_PROGRAMA = :programaId ";
		}
		if (instituicaoEnsinoId > 0) {
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :instituicaoEnsinoId ";
		}
		if (addProducaoId > 0) {
			sql += " AND tcc.ID_ADD_PRODUCAO_INTELECTUAL = :addProducaoId ";
		}
		if (ValidatorUtil.isNotEmpty(titulo)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("tcc.NM_PRODUCAO", ":titulo");
		}
		if (ValidatorUtil.isNotEmpty(autor)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("autorPrincipal.NM_AUTOR", ":autor");
		}
		if (ValidatorUtil.isNotEmpty(orientador)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("orientadorPrincipal.NM_ORIENTADOR", ":orientador");
		}
		if (ValidatorUtil.isNotEmpty(subtiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("tcc.ID_SUBTIPO_PRODUCAO", subtiposId);
		}
		if (areaConcentracaoId > 0) {
			sql += "	AND contexto.ID_AREA_CONCENTRACAO = :areaConcentracao ";
		}
		if (linhaPesquisaId > 0) {
			sql += "	AND contexto.ID_LINHA_PESQUISA = :linhaPesquisa ";
		}
		if (projetoPesquisaId > 0) {
			sql += "	AND contexto.ID_PROJETO = :projetoPesquisa ";
		}
		if (ValidatorUtil.isNotEmpty(inicio)) {
			sql += "	AND tcc.DT_DEFESA >= :inicio ";
		}
		if (ValidatorUtil.isNotEmpty(fim)) {
			sql += "	AND tcc.DT_DEFESA <= :fim";
		}
		if (ValidatorUtil.isNotEmpty(programasOrigemMigracao) && programasOrigemMigracao != null) {
			List<Long> ids = new ArrayList<>(programasOrigemMigracao);
			ids.add(programaId);
			
			sql += " AND " + SQLUtil.gerarStringIn("ppg.ID_PROGRAMA", ids);
		}
		
		sql += " ORDER BY evento.NM_EVENTO_INDICACAO ASC, indicacao.NR_ORDEM ASC ";
		
		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO);
		query.setParameter("principal", Boolean.TRUE);
		
		String sqlCount = " SELECT COUNT(1) FROM ("+sql+")";
		Query count = getEntityManager().createNativeQuery(sqlCount);
		count.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO);
		count.setParameter("principal", Boolean.TRUE);
		
		if (eventoIndicacaoId > 0) {
			query.setParameter("eventoIndicacaoId", eventoIndicacaoId);
			count.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		}
		if (programaId > 0 && ValidatorUtil.isEmpty(programasOrigemMigracao)) {
			query.setParameter("programaId", programaId);
			count.setParameter("programaId", programaId);
		}
		if (instituicaoEnsinoId > 0) {
			query.setParameter("instituicaoEnsinoId", instituicaoEnsinoId);
			count.setParameter("instituicaoEnsinoId", instituicaoEnsinoId);
		}
		if (addProducaoId > 0) {
			query.setParameter("addProducaoId", addProducaoId);
			count.setParameter("addProducaoId", addProducaoId);
		}
		if (ValidatorUtil.isNotEmpty(titulo)) {
			query.setParameter("titulo", "%"+titulo+"%");
			count.setParameter("titulo", "%"+titulo+"%");
		}
		if (ValidatorUtil.isNotEmpty(autor)) {
			query.setParameter("autor", "%"+autor+"%");
			count.setParameter("autor", "%"+autor+"%");
		}
		if (ValidatorUtil.isNotEmpty(orientador)) {
			query.setParameter("orientador", "%"+orientador+"%");
			count.setParameter("orientador", "%"+orientador+"%");
		}
		if (areaConcentracaoId > 0) {
			query.setParameter("areaConcentracao", areaConcentracaoId);
			count.setParameter("areaConcentracao", areaConcentracaoId);
		}
		if (linhaPesquisaId > 0) {
			query.setParameter("linhaPesquisa", linhaPesquisaId);
			count.setParameter("linhaPesquisa", linhaPesquisaId);
		}
		if (projetoPesquisaId > 0) {
			query.setParameter("projetoPesquisa", projetoPesquisaId);
			count.setParameter("projetoPesquisa", projetoPesquisaId);
		}
		if (ValidatorUtil.isNotEmpty(inicio)) {
			query.setParameter("inicio", inicio, TemporalType.DATE);
			count.setParameter("inicio", inicio, TemporalType.DATE);
		}
		if (ValidatorUtil.isNotEmpty(fim)) {
			query.setParameter("fim", fim, TemporalType.DATE);
			count.setParameter("fim", fim, TemporalType.DATE);
		}
		
		Integer totalRegistros = parseInteger(count.getSingleResult());
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);
		}
		paginacao.setTotalRegistros(totalRegistros);
		query.setFirstResult(paginacao.getFirstResult());
		query.setMaxResults(paginacao.getMaxResult());
		
		List<Object[]> list = query.getResultList();
		List<IndicacaoDestaqueTrabalhoConclusao> resultado = new ArrayList<IndicacaoDestaqueTrabalhoConclusao>();
		
		for (Object[] obj : list) {
			int i = 0;
			
			IndicacaoDestaqueTrabalhoConclusao indicacao = new IndicacaoDestaqueTrabalhoConclusao();
			indicacao.setId(parseLong(obj[i++]));
			indicacao.setPrograma(new Programa(parseLong(obj[i++])));
			indicacao.getPrograma().setNome(parseString(obj[i++]));
			indicacao.getPrograma().setCodigo(parseString(obj[i++]));
			indicacao.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			indicacao.getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			indicacao.getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			indicacao.setAddProducao(new AddProducao(parseLong(obj[i++])));
			indicacao.getAddProducao().setIdArquivo(parseLong(obj[i++]));
			indicacao.getAddProducao().setNome(parseString(obj[i++]));
			indicacao.getAddProducao().setTipoProducao(parseString(obj[i++]));
			indicacao.getAddProducao().setSubtipoProducao(parseString(obj[i++]));
			indicacao.getAddProducao().setDataDefesa(parseDate(obj[i++]));
			indicacao.getAddProducao().setDataProducao(parseDate(obj[i++]));
			indicacao.getAddProducao().setAddAutorPrincipal(new AddAutorProducao());
			indicacao.getAddProducao().getAddAutorPrincipal().setId(parseLong(obj[i++]));
			indicacao.getAddProducao().getAddAutorPrincipal().setNomeAutor(parseString(obj[i++]));
			indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(parseLong(obj[i++])));
			indicacao.getEventoIndicacao().setNome(parseString(obj[i++]));
			indicacao.setNumeroOrdem(parseInteger(obj[i++]));
			Object valorObj = obj[i++];
			Long id = (valorObj != null) ? ((BigDecimal) valorObj).longValue() : 0L;
			indicacao.setIdProgramaOrigemMigracao(id);
			
			resultado.add(indicacao);
		}
		
		return resultado;
	}

	public IndicacaoDestaqueTrabalhoConclusao findUnica(long eventoIndicacaoId, long programaId, 
			long instituicaoEnsinoId, int numerOrdem){
		
		String sql = " SELECT " + 
					 "	indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, indicacao.ID_PROGRAMA, indicacao.ID_INSTITUICAO_ENSINO," + 
					 "	indicacao.ID_ADD_PRODUCAO_INTELECTUAL, indicacao.ID_EVENTO_INDICACAO, indicacao.NR_ORDEM " + 
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " + 
					 " WHERE 1=1 ";
		sql += " AND indicacao.ID_EVENTO_INDICACAO = :eventoIndicacaoId ";
		sql += " AND indicacao.ID_PROGRAMA = :programaId ";
		sql += " AND indicacao.ID_INSTITUICAO_ENSINO = :instituicaoEnsinoId ";
		sql += " AND indicacao.NR_ORDEM = :numerOrdem ";
		
		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		query.setParameter("programaId", programaId);
		query.setParameter("instituicaoEnsinoId", instituicaoEnsinoId);
		query.setParameter("numerOrdem", numerOrdem);
		
		try {
			Object[] obj = (Object[]) query.getSingleResult();
			
			int i = 0;
			
			IndicacaoDestaqueTrabalhoConclusao indicacao = new IndicacaoDestaqueTrabalhoConclusao();
			indicacao.setId(parseLong(obj[i++]));
			indicacao.setPrograma(new Programa(parseLong(obj[i++])));
			indicacao.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			indicacao.setAddProducao(new AddProducao(parseLong(obj[i++])));
			indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(parseLong(obj[i++])));
			indicacao.setNumeroOrdem(parseInteger(obj[i++]));
				
			return indicacao;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	public Integer count(long eventoIndicacaoId, long programaId, List<Long> idsProgramaOrigem) {
		String sql = " SELECT COUNT(1) "+
				  " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao "+
				  "		JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " + 
				  "			ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO "+
				  " WHERE evento.ID_TIPO_EVENTO_INDICACAO = :tipoEvento " +
				  "		AND evento.ID_EVENTO_INDICACAO = :eventoIndicacaoId ";
		
		if(ValidatorUtil.isNotEmpty(idsProgramaOrigem)) {
			idsProgramaOrigem.add(programaId);
			sql += " AND " + SQLUtil.gerarStringIn("indicacao.ID_PROGRAMA", idsProgramaOrigem);
		} else
			sql += " AND indicacao.ID_PROGRAMA = :programaId ";
		
		Query count = getEntityManager().createNativeQuery(sql);
		count.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_TCC_PRODUCAO);
		count.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		
		if(ValidatorUtil.isEmpty(idsProgramaOrigem))
			count.setParameter("programaId", programaId);
		
		return parseInteger(count.getSingleResult());
	}
}
