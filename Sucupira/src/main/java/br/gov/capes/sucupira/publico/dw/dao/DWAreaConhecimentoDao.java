package br.gov.capes.sucupira.publico.dw.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.DWDAreaConhecimento;

public class DWAreaConhecimentoDao extends GenericOracleDao{

	/**
	 * Busca Areas de Avaliação com base numa lista de identificadores.
	 * @param ids
	 * @return
	 */
	public List<DWDAreaConhecimento> findAreasByIds(List<Long> ids){
		
		String sql = " SELECT id_area_avaliacao, nm_area_avaliacao FROM DW.DWD_AREA_AVALIACAO " +
					 " WHERE " + SQLUtil.gerarStringIn("id_area_avaliacao", ids);
		
		List<Object[]> lista = null;
		try {
			lista = q.query(con, sql, resultSetList);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		List<Object[]> result = lista;
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DWDAreaConhecimento> areas = new ArrayList<DWDAreaConhecimento>();
		
		for(Object[] obj: result){
			int i = 0;
			
			DWDAreaConhecimento area = new DWDAreaConhecimento();
			area.setId((Long)obj[i++]);
			area.setNome((String)obj[i++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	public List<DWDAreaConhecimento> findAreasById(Long idAreaAvaliacao) throws SQLException{
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT DISTINCT areaC.cd_area_conhecimento,  areaC.nm_area_conhecimento, areaA.id_area_avaliacao, areaA.NM_AREA_AVALIACAO "
					+ "FROM DW.DWD_AREA_CONHECIMENTO areaC "
					+ "	JOIN DW.DWD_AREA_AVALIACAO areaA on areaA.ID_AREA_AVALIACAO = areaC.ID_AREA_AVALIACAO "
					+ "WHERE areaA.ID_AREA_AVALIACAO < 99 "
					+ "	AND areaC.CD_AREA_CONHECIMENTO <> '-1' ";
		
		List<Object> params = new ArrayList<Object>();
			
		if (ValidatorUtil.isNotEmpty(idAreaAvaliacao)) {
			sql += " AND areaA.id_area_avaliacao = ? ";
			params.add(idAreaAvaliacao);
		}
		
		sql += "ORDER BY areaC.nm_area_conhecimento" ;
		
		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());
		
		
		if(ValidatorUtil.isEmpty(lista))
			return null;
		
		List<DWDAreaConhecimento> areas = new ArrayList<DWDAreaConhecimento>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			DWDAreaConhecimento area = new DWDAreaConhecimento();
			area.setCdArea(parseString(obj[i++]));
			area.setNome((String)obj[i++]);
			area.setIdAreaAvaliacao(parseLong(obj[i++]));
			area.setNomeAreaAvaliacao(parseString(obj[i++]));
			areas.add(area);
		}
		
		return areas;
	}
	
	
	public List<DWDAreaConhecimento> findAllAreas(){
		
		QueryRunner q = new QueryRunner(ds);
		
		
		String sql = " select ID_AREA_CONHECIMENTO, NM_AREA "
					+" from DW.DWD_AREA_CONHECIMENTO order by NM_AREA asc";
					 
		List<Object[]> lista = null;
		try {
			
			lista = q.query(con, sql, resultSetList);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		List<Object[]> result = lista;
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DWDAreaConhecimento> areas = new ArrayList<DWDAreaConhecimento>();
		
		for(Object[] obj: result){
			int i = 0;
			
			DWDAreaConhecimento area = new DWDAreaConhecimento();
				area.setId(((BigDecimal)obj[i++]).longValue());
				area.setNome((String)obj[i++]);
				
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Recupera as área de conhecimento da área de avaliação passada que possuem associação com programas
	 * 
	 * @param idArea
	 * @return
	 * @throws SQLException 
	 */
	public List<DWDAreaConhecimento> findAssocidadosByAreaAvaliacao(Long idArea) throws SQLException{
		String sql = "SELECT DISTINCT"
				+ "			 areaConhecimento.ID_AREA_CONHECIMENTO, "
				+ "			 areaConhecimento.NM_AREA_CONHECIMENTO,"
				+ "			 areaConhecimento.ID_AREA_AVALIACAO "
				+ "	  FROM DW.DWD_AREA_CONHECIMENTO areaConhecimento"
				+ "		JOIN DW_SNPG.DWF_PROGRAMA programa on programa.ID_AREA_CONHECIMENTO = areaConhecimento.ID_AREA_CONHECIMENTO"
				+ "	  WHERE areaConhecimento.ID_AREA_AVALIACAO = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(idArea);
		
		QueryRunner q = new QueryRunner(ds);
		List<Object[]> lista = q.query(con, sql, resultSetList, params.toArray());
		
		List<DWDAreaConhecimento> areas = new ArrayList<DWDAreaConhecimento>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			DWDAreaConhecimento area = new DWDAreaConhecimento();
				area.setId(((BigDecimal)obj[i++]).longValue());
				area.setNome((String)obj[i++]);
				area.setIdAreaAvaliacao(((BigDecimal)obj[i++]).longValue());
				
			areas.add(area);
		}
		return areas;
	}
}