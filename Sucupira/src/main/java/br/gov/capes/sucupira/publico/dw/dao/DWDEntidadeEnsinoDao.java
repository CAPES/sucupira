package br.gov.capes.sucupira.publico.dw.dao;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.DWDEntidadeEnsino;

public class DWDEntidadeEnsinoDao extends GenericOracleDao {

	public List<DWDEntidadeEnsino> findByUf(String sgUf) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = "SELECT DISTINCT"
				+ "			 ies.ID_ENTIDADE_ENSINO,"
				+ "			 ies.NM_ENTIDADE_ENSINO,"
				+ "			 ies.SG_ENTIDADE_ENSINO,"
				+ "			 ies.SG_UF "
				+ "	  FROM DW_SNPG.DWF_PROGRAMA programa"
				+ "		JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = programa.ID_ENTIDADE_ENSINO"
				+ "	  WHERE ies.SG_UF = ?"
				+ "	  ORDER BY ies.NM_ENTIDADE_ENSINO";
		
		List<Object> params = new ArrayList<Object>();
		params.add(sgUf);
		
		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());
		List<DWDEntidadeEnsino> resultado = new ArrayList<DWDEntidadeEnsino>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DWDEntidadeEnsino entidade = new DWDEntidadeEnsino();
			entidade.setId(parseLong(obj[i++]));
			entidade.setNome(parseString(obj[i++]));
			entidade.setSigla(parseString(obj[i++]));
			entidade.setSgUf(parseString(obj[i++]));
			
			resultado.add(entidade);
			
		}
		
		return resultado;
	}
	
	public List<DWDEntidadeEnsino> findAutoCompleteByNomeSigla(int anoBase, String nomeSigla) throws SQLException{
		QueryRunner q = new QueryRunner(ds);
		
		String sql = "SELECT DISTINCT"
				+ "			 instituicao.id_instituicao_ensino,"
				+ "			 ies.NM_ENTIDADE_ENSINO,"
				+ "			 ies.SG_ENTIDADE_ENSINO,"
				+ "			 ies.SG_UF "
				+ "	  from dw_snpg.dwf_programa programa "
				+ "		JOIN DW.DWD_DIA_MES_ANO ano ON ano.ID_DIA_MES_ANO = programa.ID_DIA_MES_ANO_BASE"
				+ "		JOIN DW_SNPG.DWD_CONCEITO_PROGRAMA conceito on conceito.id_dwd_conceito_programa = programa.id_dwd_conceito_programa"
				+ "		JOIN DW.DWD_ENTIDADE_ENSINO ies ON ies.ID_ENTIDADE_ENSINO = programa.ID_ENTIDADE_ENSINO"
				+ "		JOIN DW.DWD_INSTITUICAO_ENSINO instituicao ON ies.SG_ENTIDADE_ENSINO = instituicao.SG_INSTITUICAO_ENSINO and ies.SG_UF = instituicao.SG_UF "
				+ "     JOIN DW_SNPG.DWF_PROGRAMA_IES_PRINCIPAL piesPrincipal ON instituicao.id_instituicao_ensino =  piesPrincipal.id_instituicao_ensino "
				+ "	  WHERE conceito.CD_CONCEITO_PROGRAMA NOT IN ('1','2') "
				+ "	  AND ano.ID_ANO = ? "
				+ "   AND ( " 
				+			SQLUtil.gerarLikeSemAcentos("instituicao.NM_INSTITUICAO_ENSINO", "?") + " or " 
				+           SQLUtil.gerarLikeSemAcentos("instituicao.SG_INSTITUICAO_ENSINO", "?")
				+ "       ) "
				+ " ORDER BY ies.NM_ENTIDADE_ENSINO ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(anoBase);
		params.add("%" + nomeSigla.toUpperCase() + "%");
		params.add("%" + nomeSigla.toUpperCase() + "%");
		
		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());
		List<DWDEntidadeEnsino> resultado = new ArrayList<DWDEntidadeEnsino>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DWDEntidadeEnsino entidade = new DWDEntidadeEnsino();
			entidade.setId(parseLong(obj[i++]));
			entidade.setNome(parseString(obj[i++]));
			entidade.setSigla(parseString(obj[i++]));
			entidade.setSgUf(parseString(obj[i++]));
			
			resultado.add(entidade);
			
		}
		
		return resultado;
	}

	public List<DWDEntidadeEnsino> findGeral(int anoBase,Long idAreaAvaliacao, 
			String cdAreaConhecimento, Long idIes, String sgUf, Long cdRegiao, String cdConceito) throws SQLException {

		QueryRunner q = new QueryRunner(ds);
		
		String sql = "SELECT DISTINCT"
				+ "			 ies.id_instituicao_ensino, "
				+ "			 ies.nm_instituicao_ensino, "
				+ "			 ies.sg_instituicao_ensino, "
				+ "			 ies.SG_UF " +
				" from DW_SNPG.DWF_PROGRAMA_IES_PRINCIPAL piesPrincipal " + 
				" LEFT JOIN add_snpg.add_Curso curso on curso.cd_programa_ies = piesPrincipal.CD_PROGRAMA and curso.an_base = piesPrincipal.an_base " + 
				" LEFT JOIN dw.dwd_instituicao_ensino ies ON ies.id_instituicao_ensino =  piesPrincipal.id_instituicao_ensino  " + 
				" LEFT JOIN DW.DWD_UF uf on uf.SG_UF = ies.SG_UF " + 
				" LEFT JOIN dw.dwd_programa_ies p_ies on p_ies.cd_programa_ies = curso.cd_programa_ies " + 
				" LEFT JOIN dw_snpg.dwf_programa prog on p_ies.id_programa_ies = prog.id_programa_ies " + 
				" WHERE curso.CD_CONCEITO_CURSO NOT IN ('1','2') " + 
				" AND piesPrincipal.an_base  " + 
				" IN (select max(AN_BASE)  " + 
				" FROM DW_SNPG.DWF_PROGRAMA_IES_PRINCIPAL piesPrincipal) " +
				" AND ies.id_instituicao_ensino IS NOT NULL ";
		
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
			sql += "	AND p_ies.nr_nota_atual_programa = ? ";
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
		
		sql += "	  ORDER BY ies.nm_instituicao_ensino";
		
		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());
		List<DWDEntidadeEnsino> resultado = new ArrayList<DWDEntidadeEnsino>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			DWDEntidadeEnsino entidade = new DWDEntidadeEnsino();
			entidade.setId(parseLong(obj[i++]));
			entidade.setNome(parseString(obj[i++]));
			entidade.setSigla(parseString(obj[i++]));
			entidade.setSgUf(parseString(obj[i++]));
			
			resultado.add(entidade);
			
		}
		
		return resultado;
	}
	
}
