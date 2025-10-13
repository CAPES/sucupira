package br.gov.capes.sucupira.publico.dw.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.DWDNivel;

/**
 * Classe Dao responsável por acessar as informações presentes no DW envolvendo
 * Curso.
 * 
 * @author thiagoadelino
 *
 */

public class DWCursoDao extends GenericOracleDao {

	private static final String SQL_BASE = " FROM DW_SNPG.DWF_PROGRAMA_IES_PRINCIPAL piesPrincipal " + 
					" LEFT JOIN add_snpg.add_Curso curso on curso.cd_programa_ies = piesPrincipal.CD_PROGRAMA and curso.an_base = piesPrincipal.an_base " + 
					" LEFT JOIN dw.dwd_instituicao_ensino ies ON ies.id_instituicao_ensino =  piesPrincipal.id_instituicao_ensino  " + 
					" LEFT JOIN DW.DWD_UF uf on uf.SG_UF = ies.SG_UF " + 
					" LEFT JOIN dw.dwd_programa_ies p_ies on p_ies.cd_programa_ies = curso.cd_programa_ies " + 
					" LEFT JOIN dw_snpg.dwf_programa prog on p_ies.id_programa_ies = prog.id_programa_ies " + 
					" WHERE curso.CD_CONCEITO_CURSO NOT IN ('1','2') " + 
					" AND piesPrincipal.an_base  " + 
					" IN (select max(AN_BASE)  " + 
					"        from DW_SNPG.DWF_PROGRAMA_IES_PRINCIPAL piesPrincipal) " +
					" AND curso.DS_SITUACAO_CURSO not in ('PERDA DE EFICÁCIA') ";


	/**
	 * Retorna o quantitativo em mapa de cursos agrupado por área de avaliação.
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @return
	 * @throws SQLException
	 */
	public Map<Object, Map<String, Object>> findMapaQuantitativoCurso(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException {
		QueryRunner q = new QueryRunner(ds);

		String sql = " select count(DISTINCT curso.CD_CURSO), "
				+ "			  curso.cd_area_avaliacao, "
				+ "			  curso.NM_GRAU_CURSO " +
				SQL_BASE;
		
		List<Object> params = new ArrayList<Object>();
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND curso.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND curso.CD_AREA_AVALIACAO = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND curso.CD_CONCEITO_CURSO = ? ";
			params.add(cdConceito);
		}
		
		if (ValidatorUtil.isNotEmpty(idIes)) {
			sql += "	AND piesPrincipal.ID_INSTITUICAO_ENSINO = ? ";
			params.add(idIes);
		}
		
		if (ValidatorUtil.isNotEmpty(sgUf)) {
			sql += "	AND uf.SG_UF = ? ";
			params.add(sgUf);
		}
		
		if (ValidatorUtil.isNotEmpty(cdRegiao)) {
			sql += "	AND uf.CD_REGIAO = ? ";
			params.add(cdRegiao);
		}

		sql += " group by curso.cd_area_avaliacao, curso.NM_GRAU_CURSO "
				+ " order by curso.cd_area_avaliacao, curso.NM_GRAU_CURSO";

		List<Object[]> lista = null;
		lista = q.query(con, sql, resultSetList, params.toArray());

		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String, Object>>();
		for (Object[] obj : lista) {
			int i = 0;
			Long quantidade = (((BigDecimal) obj[i++]).longValue());
			if (quantidade == null)
				quantidade = 0L;
			Long idArea = (((BigDecimal) obj[i++]).longValue());
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);

			if (ValidatorUtil.isEmpty(resultado.get(idArea))) {
				resultado.put(idArea, new HashMap<String, Object>());
			}
			resultado.get(idArea).put(sgNivel, quantidade);
		}
		return resultado;
	}

	/**
	 * Retorna o quantitativo em mapa de cursos agrupado por área de conhecimento
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @return
	 * @throws SQLException
	 */
	public Map<Object, Map<String, Object>> findMapaQuantitativoCursoByAreaConhecimento(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito)throws SQLException {
		QueryRunner q = new QueryRunner(ds);

		String sql = " select count(DISTINCT curso.CD_CURSO),  "
				+ " 		  curso.CD_AREA_CONHECIMENTO, "
				+ " 		   curso.NM_GRAU_CURSO " +
				SQL_BASE ;
		
		List<Object> params = new ArrayList<Object>();
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND curso.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND curso.cd_area_avaliacao = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND curso.CD_CONCEITO_CURSO = ? ";
			params.add(cdConceito);
		}
		
		if (ValidatorUtil.isNotEmpty(idIes)) {
			sql += "	AND ies.id_instituicao_ensino = ? ";
			params.add(idIes);
		}
		
		if (ValidatorUtil.isNotEmpty(sgUf)) {
			sql += "	AND uf.SG_UF = ? ";
			params.add(sgUf);
		}
		
		if (ValidatorUtil.isNotEmpty(cdRegiao)) {
			sql += "	AND uf.CD_REGIAO = ? ";
			params.add(cdRegiao);
		}
		
		sql += " group by curso.CD_AREA_CONHECIMENTO, curso.NM_GRAU_CURSO "
				+ " order by curso.CD_AREA_CONHECIMENTO, curso.NM_GRAU_CURSO ";

		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());

		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String, Object>>();
		for (Object[] obj : lista) {
			int i = 0;

			Long quantidade = (((BigDecimal) obj[i++]).longValue());
			if (quantidade == null)
				quantidade = 0L;
			String idArea = parseString(obj[i++]);
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);

			if (ValidatorUtil.isEmpty(resultado.get(idArea))) {
				resultado.put(idArea, new HashMap<String, Object>());
			}

			resultado.get(idArea).put(sgNivel, quantidade);

		}
		return resultado;
	}
	
	/**
	 * Retorna o quantitativo em mapa de cursos agrupado por conceito.
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @return
	 * @throws SQLException
	 */
	public Map<Object, Map<String, Object>> findMapaQuantitativoCursoConceito(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito)
			throws SQLException {

		QueryRunner q = new QueryRunner(ds);

		String sql = " SELECT count(distinct curso.ID_CURSO_PPG),  "
				+ " conceito.CD_CONCEITO_CURSO, nivel.NM_NIVEL "
				+ "	   from dw_snpg.dwf_curso curso "
				+ "			join DW_SNPG.DWF_PROGRAMA ppg on ppg.ID_PROGRAMA_IES = curso.ID_PROGRAMA_IES "
	            + "			join dw.dwd_programa_ies prog_ies on prog_ies.id_programa_ies = ppg.id_programa_ies " +
				"					and prog_ies.ds_situacao_programa not in ('EM DESATIVACAO','DESATIVADO', 'PERDA DE EFICÁCIA') "
				+ "			join DW.DWD_NIVEL nivel on nivel.id_nivel = curso.ID_NIVEL_CURSO "
				+ "			JOIN DW.DWD_DIA_MES_ANO ano ON ano.ID_DIA_MES_ANO = curso.ID_DIA_MES_ANO_BASE"
				+ "			JOIN DW_SNPG.DWD_CONCEITO_CURSO conceito on conceito.ID_DWD_CONCEITO_CURSO = curso.ID_DWD_CONCEITO_CURSO"
				+ "			JOIN DW.DWD_AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = curso.ID_AREA_CONHECIMENTO"
				+ "			JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = curso.ID_ENTIDADE_ENSINO"
				+ "			JOIN DW.DWD_UF uf on uf.SG_UF = ies.SG_UF"
				+ "	   WHERE conceito.CD_CONCEITO_CURSO NOT IN ('1','2')"
				+ "			AND ano.ID_ANO = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(anoBase);
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND area.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND curso.ID_AREA_AVALIACAO = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND conceito.CD_CONCEITO_CURSO = ? ";
			params.add(cdConceito);
		}
		
		if (ValidatorUtil.isNotEmpty(idIes)) {
			sql += "	AND ies.ID_ENTIDADE_ENSINO = ?";
			params.add(idIes);
		}
		
		if (ValidatorUtil.isNotEmpty(sgUf)) {
			sql += "	AND uf.SG_UF = ? ";
			params.add(sgUf);
		}
		
		if (ValidatorUtil.isNotEmpty(cdRegiao)) {
			sql += "	AND uf.CD_REGIAO = ? ";
			params.add(cdRegiao);
		}
		
		sql += " group by   conceito.CD_CONCEITO_CURSO, nivel.nm_nivel "
				+ " order by   conceito.CD_CONCEITO_CURSO, nivel.nm_nivel ";

		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());

		List<Object[]> result = lista;

		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String, Object>>();
		for (Object[] obj : result) {
			int i = 0;
			Long quantidade = (((BigDecimal) obj[i++]).longValue());
			if (quantidade == null)
				quantidade = 0l;
			String conceito = (String) obj[i++];
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);

			if (ValidatorUtil.isEmpty(resultado.get(conceito))) {
				resultado.put(conceito, new HashMap<String, Object>());
			}

			resultado.get(conceito).put(sgNivel, quantidade);
		}
		return resultado;
	}

	/**
	 * Retorna o quantitativo em mapa de cursos agrupado por região
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @return
	 * @throws SQLException
	 */
	public Map<Object, Map<String, Object>> findMapaQuantitativoCursoByRegiao(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito)
			throws SQLException {

		QueryRunner q = new QueryRunner(ds);

		String sql = " SELECT count(DISTINCT curso.ID_CURSO_PPG), "
				+ "			  uf.CD_REGIAO, "
				+ "			  nivel.NM_NIVEL  "
				+ "	   from dw_snpg.dwf_curso curso "
				+ "			join DW_SNPG.DWF_PROGRAMA ppg on ppg.ID_PROGRAMA_IES = curso.ID_PROGRAMA_IES "
	            + "			join dw.dwd_programa_ies prog_ies on prog_ies.id_programa_ies = ppg.id_programa_ies " +
				"						and prog_ies.ds_situacao_programa not in ('EM DESATIVACAO','DESATIVADO', 'PERDA DE EFICÁCIA') "
				+ "			join DW.DWD_NIVEL nivel on nivel.id_nivel = curso.ID_NIVEL_CURSO "
				+ "			JOIN DW.DWD_DIA_MES_ANO ano ON ano.ID_DIA_MES_ANO = curso.ID_DIA_MES_ANO_BASE"
				+ "			JOIN DW_SNPG.DWD_CONCEITO_CURSO conceito on conceito.ID_DWD_CONCEITO_CURSO = curso.ID_DWD_CONCEITO_CURSO"
				+ "			JOIN DW.DWD_AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = curso.ID_AREA_CONHECIMENTO"
				+ "			JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = curso.ID_ENTIDADE_ENSINO"
				+ "			JOIN DW.DWD_UF uf on uf.SG_UF = ppg.SG_UF"
				+ "	   WHERE conceito.CD_CONCEITO_CURSO NOT IN ('1','2')"
				+ "			AND ano.ID_ANO = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(anoBase);
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND area.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
			
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND curso.ID_AREA_AVALIACAO = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND conceito.CD_CONCEITO_CURSO = ? ";
			params.add(cdConceito);
		}
		
		if (ValidatorUtil.isNotEmpty(idIes)) {
			sql += "	AND ies.ID_ENTIDADE_ENSINO = ? ";
			params.add(idIes);
		}
		
		if (ValidatorUtil.isNotEmpty(sgUf)) {
			sql += "	AND uf.SG_UF = ? ";
			params.add(sgUf);
		}
		
		if (ValidatorUtil.isNotEmpty(cdRegiao)) {
			sql += "	AND uf.CD_REGIAO = ? ";
			params.add(cdRegiao);
		}
		
		sql += " group by uf.CD_REGIAO, nivel.nm_nivel "
				+ " order by uf.CD_REGIAO, nivel.nm_nivel ";

		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());

		List<Object[]> result = lista;

		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String, Object>>();
		for (Object[] obj : result) {
			int i = 0;
			Long quantidade = (((BigDecimal) obj[i++]).longValue());
			if (quantidade == null)
				quantidade = 0l;
			Long codigoRegiao = (((BigDecimal) obj[i++]).longValue());
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);

			if (ValidatorUtil.isEmpty(resultado.get(codigoRegiao))) {
				resultado.put(codigoRegiao, new HashMap<String, Object>());
			}

			resultado.get(codigoRegiao).put(sgNivel, quantidade);
		}
		return resultado;
	}
	
	
	/**
	 * Retorna o quantitativo em mapa de cursos agrupado por UF.
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @return
	 * @throws SQLException
	 */
	public Map<Object, Map<String, Object>> findMapaQuantitativoCursoByRegiaoUf(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito)
			throws SQLException {

		QueryRunner q = new QueryRunner(ds);

		String sql = " SELECT count(DISTINCT curso.ID_CURSO_PPG), "
				+ "			  uf.SG_UF, "
				+ "			  nivel.NM_NIVEL "
				+ "	   from dw_snpg.dwf_curso curso "
				+ "			join DW_SNPG.DWF_PROGRAMA ppg on ppg.ID_PROGRAMA_IES = curso.ID_PROGRAMA_IES "
	            + "			join dw.dwd_programa_ies prog_ies on prog_ies.id_programa_ies = ppg.id_programa_ies " +
				"			and prog_ies.ds_situacao_programa not in ('EM DESATIVACAO','DESATIVADO', 'PERDA DE EFICÁCIA') "
				+ "			join DW.DWD_NIVEL nivel on nivel.id_nivel = curso.ID_NIVEL_CURSO "
				+ "			JOIN DW.DWD_DIA_MES_ANO ano ON ano.ID_DIA_MES_ANO = curso.ID_DIA_MES_ANO_BASE"
				+ "			JOIN DW_SNPG.DWD_CONCEITO_CURSO conceito on conceito.ID_DWD_CONCEITO_CURSO = curso.ID_DWD_CONCEITO_CURSO"
				+ "			JOIN DW.DWD_AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = curso.ID_AREA_CONHECIMENTO"
				+ "			JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = curso.ID_ENTIDADE_ENSINO"
				+ "			JOIN DW.DWD_UF uf on uf.SG_UF = ppg.SG_UF"
				+ "	   WHERE conceito.CD_CONCEITO_CURSO NOT IN ('1','2')"
				+ "			AND ano.ID_ANO = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(anoBase);
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND area.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND curso.ID_AREA_AVALIACAO = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND conceito.CD_CONCEITO_CURSO = ? ";
			params.add(cdConceito);
		}
		
		if (ValidatorUtil.isNotEmpty(idIes)) {
			sql += "	AND ies.ID_ENTIDADE_ENSINO = ? ";
			params.add(idIes);
		}
		
		if (ValidatorUtil.isNotEmpty(sgUf)) {
			sql += "	AND uf.SG_UF = ? ";
			params.add(sgUf);
		}
		
		if (ValidatorUtil.isNotEmpty(cdRegiao)) {
			sql += "	AND uf.CD_REGIAO = ? ";
			params.add(cdRegiao);
		}
		
		sql +="	   group by   uf.SG_UF,nivel.nm_nivel"
				+ "	   order by   uf.SG_UF,nivel.nm_nivel"  ;

		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());

		List<Object[]> result = lista;

		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String, Object>>();
		for (Object[] obj : result) {
			int i = 0;
			Long quantidade = (((BigDecimal) obj[i++]).longValue());
			if (quantidade == null)
				quantidade = 0l;
			String siglagUf = (String)obj[i++];
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);

			if (ValidatorUtil.isEmpty(resultado.get(siglagUf))) {
				resultado.put(siglagUf, new HashMap<String, Object>());
			}

			resultado.get(siglagUf).put(sgNivel, quantidade);
			
		}
		return resultado;
	}

	
	/**
	 * Retorna o quantitativo em mapa de cursos agrupado por instituição de ensino.
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @return
	 * @throws SQLException
	 */
	public Map<Object, Map<String, Object>> findMapaQuantitativoCursoByInstituicao(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito)
			throws SQLException {

		QueryRunner q = new QueryRunner(ds);

		String sql = " SELECT count(DISTINCT curso.CD_CURSO), " +
				"			  ies.id_instituicao_ensino, " +
				"			  curso.NM_GRAU_CURSO " +
				SQL_BASE;
		
		List<Object> params = new ArrayList<Object>();
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND curso.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND curso.cd_area_avaliacao = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND curso.CD_CONCEITO_CURSO = ? ";
			params.add(cdConceito);
		}
		
		if (ValidatorUtil.isNotEmpty(idIes)) {
			sql += "	AND ies.id_instituicao_ensino = ? ";
			params.add(idIes);
		}
		
		if (ValidatorUtil.isNotEmpty(sgUf)) {
			sql += "	AND uf.SG_UF = ? ";
			params.add(sgUf);
		}
		
		if (ValidatorUtil.isNotEmpty(cdRegiao)) {
			sql += "	AND uf.CD_REGIAO = ? ";
			params.add(cdRegiao);
		}
		
		sql +="	   group by   ies.id_instituicao_ensino, curso.NM_GRAU_CURSO";

		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());

		List<Object[]> result = lista;

		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String, Object>>();
		for (Object[] obj : result) {
			int i = 0;
			Long quantidade = (((BigDecimal) obj[i++]).longValue());
			if (quantidade == null)
				quantidade = 0l;
			Long ies = parseLong(obj[i++]);
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);

			if (ValidatorUtil.isEmpty(resultado.get(ies))) {
				resultado.put(ies, new HashMap<String, Object>());
			}

			resultado.get(ies).put(sgNivel, quantidade);
			
		}
		return resultado;
	}
	
}