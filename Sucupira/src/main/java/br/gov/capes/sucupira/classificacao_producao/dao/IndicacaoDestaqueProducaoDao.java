package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.IndicacaoDestaqueProducao;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddAutorProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

public class IndicacaoDestaqueProducaoDao extends GenericDao {
	
	public List<IndicacaoDestaqueProducao> findGeral(long eventoIndicacaoId, long programaId,List<Long> programasOrigemMigracao, long instituicaoEnsinoId, 
			long addProducaoId, List<Integer> anos, List<Long> tiposId, List<Long> subtiposId,
			String titulo, String autor, long areaConcentracaoId, long linhaPesquisaId,
			long projetoPesquisaId,PaginacaoListagem paginacao){
		
		
		String sql = " SELECT DISTINCT " + 
					 "	indicacao.ID_INDICACAO_DESTAQUE_PRODUCAO, " + 
					 "	addFotoPrograma.ID_PROGRAMA, ppg.NM_PROGRAMA, ppg.CD_PROGRAMA_PPG, " + 
					 "	ies.ID_INSTITUICAO_ENSINO, ies.SG_INSTITUICAO_ENSINO, pessoaIes.NM_PESSOA, " + 
					 "	producao.ID_ADD_PRODUCAO_INTELECTUAL, producao.NM_PRODUCAO, "+
					 "  producao.ID_TIPO_PRODUCAO, producao.NM_TIPO_PRODUCAO, " + 
					 "	producao.ID_SUBTIPO_PRODUCAO, producao.NM_SUBTIPO_PRODUCAO, " +
					 "	producao.DT_DEFESA, producao.DT_PRODUCAO, "+
					 "  autorPrincipal.ID_ADD_AUTOR_PRODUCAO, autorPrincipal.NM_AUTOR, " + 
					 "	evento.ID_EVENTO_INDICACAO, evento.NM_EVENTO_INDICACAO , indicacao.NR_ORDEM ," +
					 //Novo campo id documento
					 //" producao.ID_DOCUMENTO ,"+
					 " REPLACE(detalheProducao.vl_item_formulario, '-', '')"+
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao " + 
					 "	JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " + 
					 "		ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO " + 
					 "	JOIN PPG_GESTAO.PROGRAMA_PPG ppg " + 
					 "		ON ppg.ID_PROGRAMA = indicacao.ID_PROGRAMA " +
					 "	JOIN CORPORATIVO.INSTITUICAO_ENSINO ies " + 
					 "		ON ies.ID_INSTITUICAO_ENSINO = indicacao.ID_INSTITUICAO_ENSINO " + 
					 "	JOIN CORPORATIVO.PESSOA pessoaIes " + 
					 "		ON pessoaIes.ID_PESSOA = ies.ID_INSTITUICAO_ENSINO " + 
					 "	JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producao " + 
					 "		ON producao.ID_ADD_PRODUCAO_INTELECTUAL = indicacao.ID_ADD_PRODUCAO_INTELECTUAL " + 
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
					 "	) autorPrincipal ON autorPrincipal.ID_ADD_PRODUCAO_INTELECTUAL = producao.ID_ADD_PRODUCAO_INTELECTUAL " +
					 "	LEFT JOIN PPG_COLETA.ADD_CONTEXTO contexto ON contexto.ID_ADD_CONTEXTO = producao.ID_ADD_CONTEXTO" + 
					 //Novo join para recuperar o id do programa de origem da produção.
					 " left join PPG_COLETA.ADD_FOTO_PROGRAMA_IES addFotoPrograma on producao.ID_ADD_FOTO_PROGRAMA = addFotoPrograma.ID_ADD_FOTO_PROGRAMA "+
					 " LEFT JOIN PPG_COLETA.ADD_PRODUCAO_DETALHE detalheProducao ON detalheProducao.id_add_producao_intelectual = producao.id_add_producao_intelectual "+
					 " AND detalheProducao.id_tipo_dado = :tipoDadoUpload "+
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
			sql += " AND producao.ID_ADD_PRODUCAO_INTELECTUAL = :addProducaoId ";
		}
		if (ValidatorUtil.isNotEmpty(titulo)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("producao.NM_PRODUCAO", ":titulo");
		}
		if (ValidatorUtil.isNotEmpty(autor)) {
			sql += "	AND "+SQLUtil.gerarLikeSemAcentos("autorPrincipal.NM_AUTOR", ":autor");
		}
		if (ValidatorUtil.isNotEmpty(tiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("producao.ID_TIPO_PRODUCAO", tiposId);
		}
		if (ValidatorUtil.isNotEmpty(subtiposId)) {
			sql += "	AND "+SQLUtil.gerarStringIn("producao.ID_SUBTIPO_PRODUCAO", subtiposId);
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
		if (ValidatorUtil.isNotEmpty(programasOrigemMigracao) && programasOrigemMigracao != null) {
			List<Long> ids = new ArrayList<>(programasOrigemMigracao);
			ids.add(programaId);
			
			sql += " AND " + SQLUtil.gerarStringIn("ppg.ID_PROGRAMA", ids);
		}
		
		sql += " ORDER BY evento.NM_EVENTO_INDICACAO ASC, indicacao.NR_ORDEM ASC ";
		
		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		
		String sqlCount = " SELECT COUNT(1) FROM ("+sql+")";
		Query count = getEntityManager().createNativeQuery(sqlCount);
		count.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		
		query.setParameter("tipoDadoUpload", TipoDadoItemFormulario.UPLOAD);
		count.setParameter("tipoDadoUpload", TipoDadoItemFormulario.UPLOAD);
		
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
		
//		if (ValidatorUtil.isNotEmpty(programasOrigemMigracao) && programasOrigemMigracao != null) {
//			List<Long> ids = new ArrayList<>(programasOrigemMigracao);
//			ids.add(programaId);
//
//			sql += " AND " + SQLUtil.gerarStringIn("ppg.ID_PROGRAMA", ids);
//			sqlCount += " AND " + SQLUtil.gerarStringIn("ppg.ID_PROGRAMA", ids);
//		}
		
		Integer totalRegistros = parseInteger(count.getSingleResult());
		if (paginacao == null) {
			paginacao = new PaginacaoListagem(1);
		}
		paginacao.setTotalRegistros(totalRegistros);
		query.setFirstResult(paginacao.getFirstResult());
		query.setMaxResults(paginacao.getMaxResult());
		
		List<Object[]> list = query.getResultList();
		List<IndicacaoDestaqueProducao> resultado = new ArrayList<IndicacaoDestaqueProducao>();
		
		for (Object[] obj : list) {
			int i = 0;
			
			IndicacaoDestaqueProducao indicacao = new IndicacaoDestaqueProducao();
			indicacao.setId(parseLong(obj[i++]));
			indicacao.setPrograma(new Programa(parseLong(obj[i++])));
			indicacao.getPrograma().setNome(parseString(obj[i++]));
			indicacao.getPrograma().setCodigo(parseString(obj[i++]));
			indicacao.setInstituicaoEnsino(new InstituicaoEnsino(parseLong(obj[i++])));
			indicacao.getInstituicaoEnsino().setSgInstituicaoEnsino(parseString(obj[i++]));
			indicacao.getInstituicaoEnsino().setNmPessoa(parseString(obj[i++]));
			indicacao.setAddProducao(new AddProducao(parseLong(obj[i++])));
			indicacao.getAddProducao().setNome(parseString(obj[i++]));
			indicacao.getAddProducao().setIdTipoProducao(parseLong(obj[i++]));
			indicacao.getAddProducao().setTipoProducao(parseString(obj[i++]));
			indicacao.getAddProducao().setIdSubtipoProducao(parseLong(obj[i++]));
			indicacao.getAddProducao().setSubtipoProducao(parseString(obj[i++]));
			indicacao.getAddProducao().setDataDefesa(parseDate(obj[i++]));
			indicacao.getAddProducao().setDataProducao(parseDate(obj[i++]));
			indicacao.getAddProducao().setAddAutorPrincipal(new AddAutorProducao());
			indicacao.getAddProducao().getAddAutorPrincipal().setId(parseLong(obj[i++]));
			indicacao.getAddProducao().getAddAutorPrincipal().setNomeAutor(parseString(obj[i++]));
			indicacao.setEventoIndicacao(new EventoIndicacaoDestaque(parseLong(obj[i++])));
			indicacao.getEventoIndicacao().setNome(parseString(obj[i++]));
			indicacao.setNumeroOrdem(parseInteger(obj[i++]));
			//05/02 Novos campos
//			Object idDocumento = obj[i++];
//			if(ValidatorUtil.isNotEmpty(idDocumento)) {
//				indicacao.setIdDocumento(parseLong(idDocumento));
//			}
			String idArquivo = parseString(obj[i++]);
			if( ValidatorUtil.isNotEmpty(idArquivo)) {
				indicacao.setIdDocumento(new Long(idArquivo));
			}
			
			if(ValidatorUtil.isNotEmpty(programasOrigemMigracao) 
					&& programasOrigemMigracao.contains(indicacao.getPrograma().getId()))
				indicacao.setIdProgramaOrigemMigracao(indicacao.getPrograma().getId());
			
			resultado.add(indicacao);
		}
		
		return resultado;
	}
	
	public IndicacaoDestaqueProducao findUnica(long eventoIndicacaoId, long programaId, 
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
			
			IndicacaoDestaqueProducao indicacao = new IndicacaoDestaqueProducao();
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
	
	public Integer count(long eventoIndicacaoId, long programaId) {
		String sql = " SELECT COUNT(1) "+
				  " FROM PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO indicacao "+
				  "		JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento " + 
				  "			ON evento.ID_EVENTO_INDICACAO = indicacao.ID_EVENTO_INDICACAO "+
				  " WHERE evento.ID_TIPO_EVENTO_INDICACAO = :tipoEvento " +
				  "		AND evento.ID_EVENTO_INDICACAO = :eventoIndicacaoId " + 
				  "		AND indicacao.ID_PROGRAMA = :programaId ";
		Query count = getEntityManager().createNativeQuery(sql);
		count.setParameter("tipoEvento", TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		count.setParameter("eventoIndicacaoId", eventoIndicacaoId);
		count.setParameter("programaId", programaId);
		
		return parseInteger(count.getSingleResult());
	}
	
	public boolean verificarExistenciaFichaAvaliacaoPreenchida(long idIndicacaoDestaqueProducao) {
		
		String sql = "select FDP.ID_FICHA_DESTAQUE_AREA from PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_PREENCHIDA FDP " 
				+ "    inner join PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_AREA FDA on FDP.ID_FICHA_DESTAQUE_AREA = FDA.ID_FICHA_DESTAQUE_AREA "
				+ "    inner join PPG_CLASSIFICACAO_PRODUCAO.FICHA_AVALIACAO_DESTAQUE FAD on FDA.ID_FICHA_DESTAQUE = FAD.ID_FICHA_AVALIACAO_DESTAQUE "
				+ "    inner join PPG_CLASSIFICACAO_PRODUCAO.INDICACAO_DESTAQUE_PRODUCAO IDP on FDP.ID_INDICACAO_DESTAQUE_PRODUCAO = IDP.ID_INDICACAO_DESTAQUE_PRODUCAO "
				+ "		where FAD.ID_EVENTO_INDICACAO = 43 and FDP.ID_INDICACAO_DESTAQUE_PRODUCAO = :idIndicacaoDestaqueProducao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idIndicacaoDestaqueProducao", idIndicacaoDestaqueProducao);
		
		List<Object[]> list = q.getResultList();
		
		if(ValidatorUtil.isNotEmpty(list)) {
			return true;
		}
		
		return false;
	}
}
