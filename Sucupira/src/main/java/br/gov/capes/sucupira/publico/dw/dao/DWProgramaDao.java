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
import br.gov.capes.sucupira.publico.dw.dominio.DWDPrograma;

/**
 * 
 * @author thiagoadelino
 *
 */

public class DWProgramaDao extends GenericOracleDao{
	
	
	private static final String SQL_BASE = " FROM DW_SNPG.DWF_PROGRAMA_IES_PRINCIPAL piesPrincipal " + 
					" LEFT JOIN add_snpg.add_Curso curso on curso.cd_programa_ies = piesPrincipal.CD_PROGRAMA and curso.an_base = piesPrincipal.an_base " + 
					" LEFT JOIN dw.dwd_instituicao_ensino ies ON ies.id_instituicao_ensino =  piesPrincipal.id_instituicao_ensino  " + 
					" LEFT JOIN DW.DWD_UF uf on uf.SG_UF = ies.SG_UF " + 
					" LEFT JOIN dw.dwd_programa_ies p_ies on p_ies.cd_programa_ies = curso.cd_programa_ies " + 
					" LEFT JOIN dw_snpg.dwf_programa prog on p_ies.id_programa_ies = prog.id_programa_ies " + 
					" LEFT JOIN dw_snpg.dwd_conceito_programa conceitoprograma ON conceitoprograma.id_dwd_conceito_programa = prog.id_dwd_conceito_programa " +
					" WHERE curso.CD_CONCEITO_CURSO NOT IN ('1','2') " + 
					" AND DS_SITUACAO_PROGRAMA IN ('EM FUNCIONAMENTO', 'EM PROJETO') " +
					" AND piesPrincipal.an_base  " + 
					" IN (select max(AN_BASE)  " + 
					"        FROM DW_SNPG.DWF_PROGRAMA_IES_PRINCIPAL piesPrincipal) " +
					" AND curso.DS_SITUACAO_CURSO not in ('PERDA DE EFICÁCIA') ";

	/**
	 * Retorna o quantitativo de programas agrupados pela área de avaliação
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
	public Map<Object, Map<String, Object>> findMapaQuantitativoProgramaByAreaAvaliacao(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = "select  count(DISTINCT p_ies.id_programa_ies),"
				+ "			  curso.cd_area_avaliacao, "
				+ "			  p_ies.ds_grau_programa " +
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
			sql += "	AND conceitoprograma.CD_CONCEITO_PROGRAMA = ? ";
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
		
		sql += "group by curso.cd_area_avaliacao, p_ies.ds_grau_programa "
			+ "ORDER BY curso.cd_area_avaliacao, p_ies.ds_grau_programa";
		
		List<Object[]> lista = null;
		lista = q.query(con, sql, resultSetList, params.toArray());
		
		List<Object[]> result = lista;
		
		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String,Object>>();
		for(Object[]obj: result){
			int i = 0;
			Long quantidade = (((BigDecimal)obj[i++]).longValue());
			if(quantidade == null)
				quantidade = 0L;
			Long idArea = (((BigDecimal)obj[i++]).longValue());
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);
			
			if(ValidatorUtil.isEmpty(resultado.get(idArea))){
				resultado.put(idArea, new HashMap<String, Object>());
			}
			
			resultado.get(idArea).put(sgNivel, quantidade );
		}
		
		return resultado;
	}

	/**
	 * Retorna o quantitativo de programas agrupados pela área de conhecimento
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
	public Map<Object, Map<String, Object>> findMapaQuantitativoProgramaByAreaConhecimento(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		
		String sql = " select "+
					 " count(DISTINCT p_ies.id_programa_ies), "
					 + "curso.cd_area_conhecimento, "
					 + "p_ies.ds_grau_programa " +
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
			sql += "	AND conceitoprograma.CD_CONCEITO_PROGRAMA = ? ";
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
		
		sql+=" group by curso.cd_area_conhecimento, p_ies.ds_grau_programa " +
			 " order by curso.cd_area_conhecimento, p_ies.ds_grau_programa ";
		
		List<Object[]> lista = null;
			lista = q.query(con, sql, resultSetList, params.toArray());
		
		List<Object[]> result = lista;
		
		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String,Object>>();
		for(Object[]obj: result){
			int i = 0;
			Long quantidade = (((BigDecimal)obj[i++]).longValue());
			if(quantidade == null)
				quantidade = 0l;
			String idArea = parseString(obj[i++]);
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);
			
			if(ValidatorUtil.isEmpty(resultado.get(idArea))){
				resultado.put(idArea, new HashMap<String, Object>());
			}

			resultado.get(idArea).put(sgNivel, quantidade );
			
			
		}
		return resultado;
	}
	
	/**
	 * Retorna o quantitativo de programas agrupados por conceitos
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
	public Map<Object, Map<String, Object>> findMapaQuantitativoProgramaConceito(int anoBase,Long idAreaAvaliacao, 
		String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT count(DISTINCT programa.id_programa_ies),  " +  
					 " conceito.CD_CONCEITO_PROGRAMA, nivel.NM_NIVEL "
					+ "	  from dw_snpg.dwf_programa programa "
					+ " 	join dw.dwd_programa_ies prog_ies on prog_ies.id_programa_ies = programa.id_programa_ies " +
					"					and ds_situacao_programa not in ('EM DESATIVACAO','DESATIVADO', 'PERDA DE EFICÁCIA') "
					+ "		join DW.DWD_NIVEL nivel on nivel.id_nivel = programa.id_nivel "
					+ "		JOIN DW.DWD_DIA_MES_ANO ano ON ano.ID_DIA_MES_ANO = programa.ID_DIA_MES_ANO_BASE"
					+ "		JOIN DW_SNPG.DWD_CONCEITO_PROGRAMA conceito on conceito.id_dwd_conceito_programa = programa.id_dwd_conceito_programa"
					+ "		JOIN DW.DWD_AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO"
					+ "		JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = programa.ID_ENTIDADE_ENSINO"
					+ "		JOIN DW.DWD_UF uf on uf.SG_UF = programa.SG_UF"
					+ "	  WHERE conceito.CD_CONCEITO_PROGRAMA NOT IN ('1','2') "
					+ "		AND ano.ID_ANO = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(anoBase);
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND area.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND programa.ID_AREA_AVALIACAO = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND conceito.CD_CONCEITO_PROGRAMA = ? ";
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

		sql += "group by  conceito.CD_CONCEITO_PROGRAMA, nivel.NM_NIVEL " +
					 " order by  conceito.CD_CONCEITO_PROGRAMA, nivel.NM_NIVEL ";
		
		List<Object[]> lista = null;
			lista = q.query(con, sql, resultSetList, params.toArray());
		
		List<Object[]> result = lista;
		
		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String,Object>>();
		for(Object[]obj: result){
			int i = 0;
			Long quantidade = (((BigDecimal)obj[i++]).longValue());
			if(quantidade == null)
				quantidade = 0l;
			String conceito = (String) obj[i++];
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);
			if(ValidatorUtil.isEmpty(resultado.get(conceito))){
				resultado.put(conceito, new HashMap<String, Object>());
			}

			resultado.get(conceito).put(sgNivel, quantidade);
			
		}
		return resultado;
	}

	/**
	 * 
	 * Retorna o quantitativo de programas agrupados por região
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
	public Map<Object, Map<String, Object>> findMapaQuantitativoProgramaByRegiao(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		
		String sql = " SELECT count(DISTINCT programa.id_programa_ies),  " +  
					 " 		  uf.CD_REGIAO, "
					 + "	  nivel.NM_NIVEL  "
					 + "	  from dw_snpg.dwf_programa programa "
					 + " 	join dw.dwd_programa_ies prog_ies on prog_ies.id_programa_ies = programa.id_programa_ies " +
					   "		and ds_situacao_programa not in ('EM DESATIVACAO','DESATIVADO', 'PERDA DE EFICÁCIA') "
					+ "		join DW.DWD_NIVEL nivel on nivel.id_nivel = programa.id_nivel "
					+ "		JOIN DW.DWD_DIA_MES_ANO ano ON ano.ID_DIA_MES_ANO = programa.ID_DIA_MES_ANO_BASE"
					+ "		JOIN DW_SNPG.DWD_CONCEITO_PROGRAMA conceito on conceito.id_dwd_conceito_programa = programa.id_dwd_conceito_programa"
					+ "		JOIN DW.DWD_AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO"
					+ "		JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = programa.ID_ENTIDADE_ENSINO"
					+ "		JOIN DW.DWD_UF uf on uf.SG_UF = programa.SG_UF"
					+ "	  WHERE conceito.CD_CONCEITO_PROGRAMA NOT IN ('1','2') "
					+ "		AND ano.ID_ANO = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(anoBase);
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND area.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND programa.ID_AREA_AVALIACAO = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND conceito.CD_CONCEITO_PROGRAMA = ? ";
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
				
		sql += " group by  uf.CD_REGIAO, nivel.NM_NIVEL " +
					 " order by  uf.CD_REGIAO, nivel.NM_NIVEL ";
		
		List<Object[]> lista = null;
			lista = q.query(con, sql, resultSetList, params.toArray());
		
		List<Object[]> result = lista;
		
		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String,Object>>();
		for(Object[]obj: result){
			
			int i = 0;
			Long quantidade = (((BigDecimal)obj[i++]).longValue());
			
			if(quantidade == null)
				quantidade = 0l;
			
			Long codigoRegiao = (((BigDecimal)obj[i++]).longValue());
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);
			
			if(ValidatorUtil.isEmpty(resultado.get(codigoRegiao))){
				resultado.put(codigoRegiao, new HashMap<String, Object>());
			}
	
			resultado.get(codigoRegiao).put(sgNivel, quantidade);
			
		}
		return resultado;
	}

	/**
	 * Retorna o quantitativo de programas agrupados por UF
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
	public Map<Object, Map<String, Object>> findMapaQuantitativoProgramaByRegiaoUf(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT count(DISTINCT programa.id_programa_ies),  "
				+ "			  uf.SG_UF, "
				+ "			  nivel.NM_NIVEL "
				+ "	  from dw_snpg.dwf_programa programa "
	            + " 	join dw.dwd_programa_ies prog_ies on prog_ies.id_programa_ies = programa.id_programa_ies " +
				"				and prog_ies.ds_situacao_programa not in ('EM DESATIVACAO','DESATIVADO', 'PERDA DE EFICÁCIA') "
				+ "		join DW.DWD_NIVEL nivel on nivel.id_nivel = programa.id_nivel "
				+ "		JOIN DW.DWD_DIA_MES_ANO ano ON ano.ID_DIA_MES_ANO = programa.ID_DIA_MES_ANO_BASE"
				+ "		JOIN DW_SNPG.DWD_CONCEITO_PROGRAMA conceito on conceito.id_dwd_conceito_programa = programa.id_dwd_conceito_programa"
				+ "		JOIN DW.DWD_AREA_CONHECIMENTO area ON area.ID_AREA_CONHECIMENTO = programa.ID_AREA_CONHECIMENTO"
				+ "		JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = programa.ID_ENTIDADE_ENSINO"
				+ "		JOIN DW.DWD_UF uf on uf.SG_UF = programa.SG_UF "
				+ "	  WHERE conceito.CD_CONCEITO_PROGRAMA NOT IN ('1','2') "
				+ "		AND ano.ID_ANO = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(anoBase);
		
		if (ValidatorUtil.isNotEmpty(cdAreaConhecimento)) {
			sql += "	AND area.cd_area_conhecimento = ? ";
			params.add(cdAreaConhecimento);
		}
		
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += "	AND programa.ID_AREA_AVALIACAO = ? ";
			params.add(idAreaAvaliacao);
		}
		
		if (ValidatorUtil.isNotEmpty(cdConceito)) {
			sql += "	AND conceito.CD_CONCEITO_PROGRAMA = ? ";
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
		
		sql += "		group by   uf.SG_UF,nivel.NM_NIVEL "
				+ "		order by   uf.SG_UF,nivel.NM_NIVEL" ;
		
		List<Object[]> result = q.query(con, sql, resultSetList, params.toArray());
		
		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String, Object>>();
		for (Object[] obj : result) {
			int i = 0;
			Long quantidade = (((BigDecimal) obj[i++]).longValue());
			if (quantidade == null)
				quantidade = 0l;
			String siglaUf = (String)obj[i++];
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);
	
			if (ValidatorUtil.isEmpty(resultado.get(siglaUf))) {
				resultado.put(siglaUf, new HashMap<String, Object>());
			}
	
			resultado.get(siglaUf).put(sgNivel, quantidade);
			
		}
		return resultado;
	}

	/**
	 * 
	 * Retorna uma lista dos programas recomendados associados aos filtros
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @param modalidade 
	 * @param modalidadeEnsino 
	 * @return
	 * @throws SQLException
	 */
	public List<DWDPrograma> findGeral(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito, String conceitoPrograma, Long modalidadeEnsino, String modalidade) throws SQLException {
		
		String sql = "SELECT distinct piesPrincipal.id_programa_ies,  " + 
				"        curso.cd_programa_ies, " + 
				"        curso.nm_programa_ies,  " + 
				"        curso.cd_area_avaliacao,  " + 
				"        curso.cd_area_conhecimento,  " + 
				"        ies.id_instituicao_ensino,  " + 
				"        ies.nm_instituicao_ensino,  " + 
				"        ies.sg_instituicao_ensino,  " + 
				"        ies.sg_uf AS uf " + 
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
		
		if (ValidatorUtil.isNotEmpty(conceitoPrograma)) {
			sql += "	AND conceitoprograma.CD_CONCEITO_PROGRAMA = ? ";
			params.add(conceitoPrograma);
		}
		
		if(ValidatorUtil.isNotEmpty(modalidadeEnsino)) {
			sql += "	AND prog.ID_MODALIDADE_ENSINO = ? ";
			params.add(modalidadeEnsino);
		}
		
		if (ValidatorUtil.isNotEmpty(modalidade)) {
			sql += "	AND p_ies.DS_MODALIDADE_PROGRAMA = ? ";
			params.add(modalidade);
		}
		
		sql += "	  order by curso.NM_PROGRAMA_IES";
		
		QueryRunner q = new QueryRunner(ds);
		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());
		
		List<DWDPrograma> resultado = new ArrayList<DWDPrograma>();
		for(Object[]obj: lista){
			int i = 0;
			
			DWDPrograma programa = new DWDPrograma();
			programa.setId(parseLong(obj[i++]));
			programa.setCodigo(parseString(obj[i++]));
			programa.setNome(parseString(obj[i++]));
			programa.setIdAreaAvaliacao(parseLong(obj[i++]));
			programa.setIdAreaConhecimento(parseString(obj[i++]));
			programa.setIdIes(parseLong(obj[i++]));
			programa.setNomeIes(parseString(obj[i++]));
			programa.setSiglaIes(parseString(obj[i++]));
			programa.setUf(parseString(obj[i++]));
			
			resultado.add(programa);
			
		}
		
		return resultado;
	}

	/**
	 * Retorna o quantitativo de programas agrupados por instituição de ensino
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
	public Map<Object, Map<String, Object>> findMapaQuantitativoProgramaByInstituicao(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT count(DISTINCT p_ies.id_programa_ies), "+
				"  ies.id_instituicao_ensino, "+
			     " p_ies.ds_grau_programa "+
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
		
		sql += "		group by ies.id_instituicao_ensino, p_ies.ds_grau_programa ";
		
		List<Object[]> result = q.query(con, sql, resultSetList, params.toArray());
		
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
	
	/**
	 * Retorna o quantitativo de programas agrupados por programa
	 * 
	 * @param anoBase
	 * @param idAreaAvaliacao
	 * @param cdAreaConhecimento
	 * @param idIes
	 * @param sgUf
	 * @param cdRegiao
	 * @param cdConceito
	 * @param modalidade 
	 * @param modalidadeEnsino 
	 * @return
	 * @throws SQLException
	 */
	public Map<Object, Map<String, Object>> findMapaPrograma(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito, String conceitoPrograma, Long modalidadeEnsino, String modalidade) throws SQLException{
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT  DISTINCT"+
					 " piesPrincipal.id_programa_ies, "+
				     " curso.NM_GRAU_CURSO, "+
				     " curso.CD_CONCEITO_CURSO "+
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
		
		if (ValidatorUtil.isNotEmpty(conceitoPrograma)) {
			sql += "	AND conceitoprograma.CD_CONCEITO_PROGRAMA = ? ";
			params.add(conceitoPrograma);
		}
		
		if(ValidatorUtil.isNotEmpty(modalidadeEnsino)) {
			sql += "	AND prog.ID_MODALIDADE_ENSINO = ? ";
			params.add(modalidadeEnsino);
		}
		
		if (ValidatorUtil.isNotEmpty(modalidade)) {
			sql += "	AND p_ies.DS_MODALIDADE_PROGRAMA = ? ";
			params.add(modalidade);
		}
		
		List<Object[]> lista = null;
		lista = q.query(con, sql, resultSetList, params.toArray());
		
		Map<Object, Map<String, Object>> resultado = new HashMap<Object, Map<String,Object>>();
		for(Object[]obj: lista){
			int i = 0;
			Long idPrograma = (((BigDecimal)obj[i++]).longValue());
			String sgNivel = DWDNivel.recuperarCodigo((String)obj[i++]);
			String conceito = (String)obj[i++];
			
			if(ValidatorUtil.isEmpty(resultado.get(idPrograma))){
				resultado.put(idPrograma, new HashMap<String, Object>());
			}
			resultado.get(idPrograma).put(sgNivel, conceito);

		}
		return resultado;
	}
}
