package br.gov.capes.sucupira.classificacao_producao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueDocente;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDocente;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.ETipoSituacaoAddPrograma;

public class IndicacaoDestaqueDocenteDao extends GenericDao {


	public Map<Long, Integer> findQuantitativoDestacado(long idPrograma, long idIes, long idEvento, long idDocente){
		String sql = "SELECT " + 
						"	count(1) AS quantidade, " + 
						"	doc.ID_DOCENTE  " + 
						" FROM " + 
						"	PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO idp " + 
						" JOIN PPG_COLETA.ADD_DOCENTE doc ON " + 
						"	doc.ID_ADD_DOCENTE = idp.ID_ADD_DOCENTE " + 
						" WHERE idp.ID_EVENTO_INDICACAO = :idEvento " + 
						" AND idp.ID_PROGRAMA  = :idPrograma "; 
						
		if(idIes > 0)	sql += " AND idp.ID_INSTITUICAO_ENSINO = :idIes ";
						
		if(ValidatorUtil.isNotEmpty(idDocente)) {
			sql+=" AND doc.id_docente = :idDocente ";
		}
		
		sql+=" GROUP BY doc.ID_DOCENTE ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idPrograma", idPrograma);
		if(idIes > 0)	q.setParameter("idIes", idIes);
		
		if(ValidatorUtil.isNotEmpty(idDocente)) {
			q.setParameter("idDocente", idDocente);
		}
		
		List<Object[]> result = q.getResultList();
		
		Map<Long, Integer> retorno = new HashMap<Long, Integer>();
		
		for(Object[] obj:result) {
			
			int i = 0;
			Integer quantidade = parseInteger(obj[i++]);
			Long idDoc = parseLong(obj[i++]);
			
			retorno.put(idDoc, quantidade);
		}
		
		return retorno;
	}
	
	
	public List<Long> findDocentesComIndicacao(long idEvento){
		
		String sql = 	" SELECT distinct addDocente.ID_DOCENTE " + 
						" FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " + 
						" JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento ON indicacao.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO " + 
						" JOIN PPG_COLETA.ADD_DOCENTE addDocente ON indicacao.ID_ADD_DOCENTE = addDocente.ID_ADD_DOCENTE " + 
						" WHERE evento.ID_EVENTO_INDICACAO = :idEvento";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		
		List<Long> idsDocentes = new ArrayList<>();
		List<Object> lista = q.getResultList();
		
		for (Object obj : lista) {
			idsDocentes.add(parseLong(obj));
		}
		
		return idsDocentes;
	}
	
	public List<IndicacaoDestaqueDocente> findGeral(
			long eventoIndicacaoId, 
			long programaId,
			List<Long> programasOrigemMigracao,
			long instituicaoEnsinoId, 
			long addProducaoId,
			List<Integer> anosBase,
			List<Long> idsDocente,
			String titulo,
			List<Long> idsTipoProducao,
			List<Long> idsSubtipo,
			long idAreaConcentracao,
			long idLinhaPesquisa,
			long idProjetoPesquisa,
			PaginacaoListagem paginacao){
		
		String sql = " SELECT " + 
					 "	indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, " + 
					 "	ppg.ID_PROGRAMA, " +
					 "  ppg.NM_PROGRAMA, " +
					 "  ppg.CD_PROGRAMA_PPG, " + 
					 "	ies.ID_INSTITUICAO_ENSINO, " +
					 "  ies.SG_INSTITUICAO_ENSINO, " +
					 "  pessoaIes.NM_PESSOA, " + 
					 "	tcc.ID_ADD_PRODUCAO_INTELECTUAL, " +
					 "	tcc.id_tipo_producao,	"+
					 "  tcc.NM_PRODUCAO, " +
					 "  tcc.NM_TIPO_PRODUCAO, " + 
					 "	tcc.NM_SUBTIPO_PRODUCAO, " +
					 "  autorPrincipal.ID_ADD_AUTOR_PRODUCAO, " +
					 "  autorPrincipal.NM_AUTOR, " + 
					 "	COALESCE(tcc.dt_producao, tcc.dt_defesa) as data, "+
					 "	evento.ID_EVENTO_INDICACAO, " +
					 " 	add_docente.id_add_Docente, " +
					 "	add_docente.nm_docente, " +
				     "  tcc.ID_DOCUMENTO, " +
					 "  mp.ID_PROGRAMA_ORIGEM " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " +
					 "	JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " + 
					 "		ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO " + 
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG ppg " + 
					 "		ON ppg.ID_PROGRAMA = indicacao.ID_PROGRAMA " + 
					 "	JOIN PPG_COLETA.add_docente add_docente on add_docente.id_add_docente = indicacao.id_add_docente		"+
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies " + 
					 "		ON ies.ID_INSTITUICAO_ENSINO = indicacao.ID_INSTITUICAO_ENSINO " + 
					 "	JOIN CORPORATIVO.PESSOA pessoaIes " + 
					 "		ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " + 
					 "	JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL tcc " + 
					 "		ON tcc.ID_ADD_PRODUCAO_INTELECTUAL = indicacao.ID_ADD_PRODUCAO_INTELECTUAL " + 
					 " LEFT JOIN PPG_GESTAO.MIGRACAO_PROGRAMA mp ON mp.ID_PROGRAMA_DESTINO = ppg.ID_PROGRAMA AND EXTRACT(YEAR FROM tcc.DT_PRODUCAO) < EXTRACT(YEAR FROM mp.DT_REFERENCIA)" +
					 "	JOIN ( " +
					 "		SELECT " +
					 "			autorPrincipal.ID_ADD_AUTOR_PRODUCAO, " + 
					 "			autorPrincipal.NM_AUTOR, " +
					 "			autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL " + 
					 "		FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal " + 
					 "		WHERE autorPrincipal.NR_ORDEM = ( " + 
					 "			SELECT MIN(autor.NR_ORDEM) " + 
					 "			FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " + 
					 "			WHERE autor.ID_ADD_PRODUCAO_INTELECTUAL = autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL) " + 
					 "	) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = tcc.ID_ADD_PRODUCAO_INTELECTUAL " + 
					 " LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = tcc.ID_ADD_CONTEXTO " +
					 " WHERE evento.ID_TIPO_EVENTO_INDICACAO = :tipoEvento " +
					 " AND add_docente.id_add_Docente is not null ";


		String sqlCount = " SELECT COUNT(1) FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " +
		"	JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " +
				"		ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO " +
				"	JOIN PPG_GESTAO.PROGRAMA_PPG ppg " +
				"		ON ppg.ID_PROGRAMA = indicacao.ID_PROGRAMA " +
				"	JOIN PPG_COLETA.add_docente add_docente on add_docente.id_add_docente = indicacao.id_add_docente		"+
				"	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies " +
				"		ON ies.ID_INSTITUICAO_ENSINO = indicacao.ID_INSTITUICAO_ENSINO " +
				"	JOIN CORPORATIVO.PESSOA pessoaIes " +
				"		ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " +
				"	JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL tcc " +
				"		ON tcc.ID_ADD_PRODUCAO_INTELECTUAL = indicacao.ID_ADD_PRODUCAO_INTELECTUAL " +
				"	JOIN ( " +
				"		SELECT " +
				"			autorPrincipal.ID_ADD_AUTOR_PRODUCAO, " +
				"			autorPrincipal.NM_AUTOR, " +
				"			autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL " +
				"		FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autorPrincipal " +
				"		WHERE autorPrincipal.NR_ORDEM = ( " +
				"			SELECT MIN(autor.NR_ORDEM) " +
				"			FROM PPG_COLETA.ADD_PRODUCAO_AUTOR autor " +
				"			WHERE autor.ID_ADD_PRODUCAO_INTELECTUAL = autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL) " +
				"	) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = tcc.ID_ADD_PRODUCAO_INTELECTUAL " +
				" LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = tcc.ID_ADD_CONTEXTO " +
				" WHERE evento.ID_TIPO_EVENTO_INDICACAO = :tipoEvento " +
				" AND add_docente.id_add_Docente is not null ";


		if(anosBase!= null && anosBase.size()>0) {
			sql+=" AND " + SQLUtil.gerarStringIn("extract(year from COALESCE(tcc.dt_defesa, tcc.dt_producao))" , anosBase) + " ";	
			
			sqlCount+=" AND " + SQLUtil.gerarStringIn("extract(year from COALESCE(tcc.dt_defesa, tcc.dt_producao))" , anosBase) + " ";	
		}
		
		if(ValidatorUtil.isNotEmpty(titulo)) {
			sqlCount += " AND UPPER(tcc.NM_PRODUCAO) LIKE :titulo ";
			sql += " AND UPPER(tcc.NM_PRODUCAO) LIKE :titulo ";
		}
		
		if (eventoIndicacaoId > 0) {
			sqlCount += " AND evento.ID_EVENTO_INDICACAO = :eventoIndicacaoId ";
			sql += " AND evento.ID_EVENTO_INDICACAO = :eventoIndicacaoId ";
		}
		if (programaId > 0 && ValidatorUtil.isEmpty(programasOrigemMigracao)) {
			sqlCount += " AND indicacao.ID_PROGRAMA = :programaId ";
			sql += " AND ppg.ID_PROGRAMA = :programaId ";
		}
		if (instituicaoEnsinoId > 0) {
			sqlCount += " AND indicacao.ID_INSTITUICAO_ENSINO = :instituicaoEnsinoId ";
			sql += " AND ies.ID_INSTITUICAO_ENSINO = :instituicaoEnsinoId ";
		}
		if (addProducaoId > 0) {
			sqlCount += " AND indicacao.ID_ADD_PRODUCAO_INTELECTUAL = :addProducaoId ";
			sql += " AND tcc.ID_ADD_PRODUCAO_INTELECTUAL = :addProducaoId ";
		}
		if (ValidatorUtil.isNotEmpty(idsDocente)) {
			sql += " AND "+SQLUtil.gerarStringIn("add_docente.ID_DOCENTE", idsDocente);
		}
		if (ValidatorUtil.isNotEmpty(idsTipoProducao)) {
			sqlCount += "	AND "+SQLUtil.gerarStringIn("tcc.ID_TIPO_PRODUCAO", idsTipoProducao);
			sql += "	AND "+SQLUtil.gerarStringIn("tcc.ID_TIPO_PRODUCAO", idsTipoProducao);
		}
		if (ValidatorUtil.isNotEmpty(idsSubtipo)) {
			sqlCount += "	AND "+SQLUtil.gerarStringIn("tcc.ID_SUBTIPO_PRODUCAO", idsSubtipo);
			sql += "	AND "+SQLUtil.gerarStringIn("tcc.ID_SUBTIPO_PRODUCAO", idsSubtipo);
		}
		if (idAreaConcentracao > 0) {
			sqlCount += "	AND contexto.ID_AREA_CONCENTRACAO = :areaConcentracao ";
			sql += "	AND contexto.ID_AREA_CONCENTRACAO = :areaConcentracao ";
		}
		if (idLinhaPesquisa > 0) {
			sqlCount += "	AND contexto.ID_LINHA_PESQUISA = :linhaPesquisa ";
			sql += "	AND contexto.ID_LINHA_PESQUISA = :linhaPesquisa ";
		}
		if (idProjetoPesquisa > 0) {
			sqlCount += "	AND contexto.ID_PROJETO = :projetoPesquisa ";
			sql += "	AND contexto.ID_PROJETO = :projetoPesquisa ";
		}
		if (ValidatorUtil.isNotEmpty(programasOrigemMigracao) && programasOrigemMigracao != null) {
			List<Long> ids = new ArrayList<>(programasOrigemMigracao);
			ids.add(programaId);

			sql += " AND " + SQLUtil.gerarStringIn("ppg.ID_PROGRAMA", ids);
			sqlCount += " AND " + SQLUtil.gerarStringIn("ppg.ID_PROGRAMA", ids);
		}

		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE);
		
		Query count = getEntityManager().createNativeQuery(sqlCount);
		count.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE);
		
		if(ValidatorUtil.isNotEmpty(titulo)) {
			query.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
			count.setParameter("titulo", "%"+titulo.toUpperCase()+"%");
		}
		
		if (eventoIndicacaoId > 0) {
			query.setParameter("eventoIndicacaoId", eventoIndicacaoId);
			count.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		}

		if (idProjetoPesquisa > 0) {
			query.setParameter("projetoPesquisa", idProjetoPesquisa);
			count.setParameter("projetoPesquisa", idProjetoPesquisa);
		}
		
		if (idLinhaPesquisa > 0) {
			query.setParameter("linhaPesquisa", idLinhaPesquisa);
			count.setParameter("linhaPesquisa", idLinhaPesquisa);
		}
		
		
		if (idAreaConcentracao > 0) {
			query.setParameter("areaConcentracao", idAreaConcentracao);
			count.setParameter("areaConcentracao", idAreaConcentracao);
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
		
		Integer totalRegistros = parseInteger(count.getSingleResult());
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);
		}
		paginacao.setTotalRegistros(totalRegistros);
		query.setFirstResult(paginacao.getFirstResult());
		query.setMaxResults(paginacao.getMaxResult());
		
		List<Object[]> list = query.getResultList();
		List<IndicacaoDestaqueDocente> resultado = new ArrayList<IndicacaoDestaqueDocente>();
		
		for (Object[] obj : list) {
			int i = 0;
			
			IndicacaoDestaqueDocente indicacao = new IndicacaoDestaqueDocente();
			indicacao.setId(parseLong(obj[i++]));
			indicacao.setPrograma(new Programa(parseLong(obj[i++])));
			indicacao.getPrograma().setNome(parseString(obj[i++]));
			indicacao.getPrograma().setCodigo(parseString(obj[i++]));
			indicacao.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			indicacao.getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			indicacao.getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			indicacao.setAddProducao(new AddProducao(parseLong(obj[i++])));
			indicacao.getAddProducao().setIdTipoProducao(parseLong(obj[i++]));
			indicacao.getAddProducao().setNome(parseString(obj[i++]));
			indicacao.getAddProducao().setTipoProducao(parseString(obj[i++]));
			indicacao.getAddProducao().setSubtipoProducao(parseString(obj[i++]));
			indicacao.getAddProducao().setAddAutorPrincipal(new AddAutorProducao());
			indicacao.getAddProducao().getAddAutorPrincipal().setId(parseLong(obj[i++]));
			indicacao.getAddProducao().getAddAutorPrincipal().setNomeAutor(parseString(obj[i++]));
			indicacao.getAddProducao().setDataDefesa(parseDate(obj[i++]));
			indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(parseLong(obj[i++])));
			indicacao.setAddDocente(new AddDocente(parseLong(obj[i++])));
			indicacao.getAddDocente().setNome((String)obj[i++]);
			indicacao.setIdDocuento(parseLong(obj[i++]));
			Object valorObj = obj[i++];
			Long id = (valorObj != null) ? ((BigDecimal) valorObj).longValue() : 0L;
			indicacao.setIdProgramaOrigemMigracao(id);
			
			resultado.add(indicacao);
		}
		
		return resultado;
	}
	
	
	public Map<Long, List<Integer>> findQuantitativoDocentes(long eventoIndicacaoId, long programaId, long instituicaoEnsinoId){
		
		
		String sql = "SELECT DISTINCT " + 
					"	docente.ID_DOCENTE, " + 
					"	CALENDARIO.an_base " + 
					"FROM " + 
					"	PPG_COLETA.V_MAIOR_ADD_FOTO_PROGRAMA_SIT maiorAdd " + 
					"JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES addIes ON " + 
					"	addIes.ID_ADD_FOTO_PROGRAMA = maiorAdd.ID_ADD_FOTO_PROGRAMA " + 
					"JOIN PPG_GESTAO.CLIENTELA_PROGRAMA clientela ON " + 
					"	clientela.ID_CLIENTELA_PROGRAMA = maiorAdd.ID_CLIENTELA_PROGRAMA " + 
					"JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON " + 
					"	calendario.ID_CALENDARIO_EVENTO = clientela.ID_CALENDARIO_EVENTO " + 
					"JOIN PPG_COLETA.ADD_DOCENTE docente ON " + 
					"	maiorAdd.ID_ADD_FOTO_PROGRAMA = docente.ID_ADD_FOTO_PROGRAMA " + 
					"JOIN PPG_COLETA.ADD_CATEGORIA_DOCENTE cat ON " + 
					"	cat.ID_ADD_DOCENTE = docente.ID_ADD_DOCENTE " + 
					"WHERE " + 
					"	1 = 1 " + 
					"	AND cat.NM_CATEGORIA_DOCENTE = :categoria " + 
					"	AND maiorAdd.ID_PROGRAMA = :idprograma " + 
					"	AND calendario.AN_BASE IN ( " + 
					"	SELECT " + 
					"		eia.AN_BASE " + 
					"	FROM " + 
					"		PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO_ANO eia " + 
					"	WHERE " + 
					"		eia.ID_EVENTO_INDICACAO = :idevento ) " + 
					"	AND maiorAdd.TP_SITUACAO = :idsituacao "; 
					
					if(instituicaoEnsinoId > 0)	sql += "	AND addIes.ID_IES = :idies ";
					
					sql += "ORDER BY " + 
					"	docente.ID_DOCENTE, " + 
					"	calendario.AN_BASE";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idevento", eventoIndicacaoId);
		q.setParameter("idprograma", programaId);
		q.setParameter("categoria", "PERMANENTE");
		q.setParameter("idsituacao", ETipoSituacaoAddPrograma.HOMOLOGADA_PRO_REITOR.getId());
		
		if(instituicaoEnsinoId > 0) q.setParameter("idies", instituicaoEnsinoId);
		
		Map<Long, List<Integer>> quantitativo = new HashMap<Long, List<Integer>>();
		
		List<Object[]> list = q.getResultList();
		for(Object[] obj: list) {
			int i = 0;
			Long idDocente = parseLong(obj[i++]);
			Integer ano = parseInteger(obj[i++]);
			
			if(quantitativo.get(idDocente)==null)
				quantitativo.put(idDocente, new ArrayList<Integer>());
			
			quantitativo.get(idDocente).add(ano);
			
		}
		
		return quantitativo;
	}
	
	
	public Integer count(long eventoIndicacaoId, long programaId, long instituicaoEnsinoId) {
		String sql = " SELECT COUNT(1) "+
				  " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao "+
				  "		JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " + 
				  "			ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO "+
				  " WHERE evento.ID_TIPO_EVENTO_INDICACAO = :tipoEvento " +
				  "		AND evento.ID_EVENTO_INDICACAO = :eventoIndicacaoId " + 
				  "		AND ppg.ID_PROGRAMA = :programaId " + 
				  "		AND ies.ID_INSTITUICAO_ENSINO = :instituicaoEnsinoId ";
		Query count = getEntityManager().createNativeQuery(sql);
		count.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_DOCENTE);
		count.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		count.setParameter("programaId", programaId);
		count.setParameter("instituicaoEnsinoId", instituicaoEnsinoId);
		
		return parseInteger(count.getSingleResult());
	}
	
	public List<AddDocente> findDocentesComIndicacaoByEventoArea(long idEvento, long idArea){
		
		String sql = 	" SELECT distinct addDocente.ID_ADD_DOCENTE, addDocente.NM_DOCENTE " + 
						" FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " + 
						" JOIN PPG_COLETA.ADD_DOCENTE addDocente ON indicacao.ID_ADD_DOCENTE = addDocente.ID_ADD_DOCENTE " +
						" JOIN PPG_COLETA.ADD_FOTO_PROGRAMA foto ON foto.ID_ADD_FOTO_PROGRAMA = addDocente.ID_ADD_FOTO_PROGRAMA " + 
						" WHERE indicacao.ID_EVENTO_INDICACAO = :idEvento " +
						" AND foto.ID_AREA_AVALIACAO = :idArea" +
						" ORDER BY addDocente.NM_DOCENTE";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		
		List<Object[]> lista = q.getResultList();
		List<AddDocente> docentes = new ArrayList<>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			AddDocente d = new AddDocente(parseLong(obj[i++]));
			d.setNome(parseString(obj[i++]));
			docentes.add(d);
		}
		
		return docentes; 
	}
	
}
