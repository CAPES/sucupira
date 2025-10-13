package br.gov.capes.sucupira.publico.dw.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.DWDAreaAvaliacao;

public class DWAreaAvaliacaoDao extends GenericOracleDao{

	/**
	 * Busca Areas de Avaliação com base numa lista de identificadores.
	 * @param ids
	 * @return
	 */
	public List<DWDAreaAvaliacao> findAreasByIds(List<Long> ids){
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT distinct id_area_avaliacao, nm_area_avaliacao FROM DW.DWD_AREA_AVALIACAO " +
					 " WHERE " + SQLUtil.gerarStringIn("id_area_avaliacao", ids)+ " ORDER BY NM_AREA_AVALIACAO ";
		
		List<Object[]> lista = null;
		
		try {
			lista = q.query(con, sql, resultSetList);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		List<Object[]> result = lista;
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DWDAreaAvaliacao> areas = new ArrayList<DWDAreaAvaliacao>();
		
		for(Object[] obj: result){
			int i = 0;
			
			DWDAreaAvaliacao area = new DWDAreaAvaliacao();
			area.setId(((BigDecimal)obj[i++]).longValue());
			area.setNome((String)obj[i++]);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	
	/**
	 * Método que retorna todas as áreas de avaliação.
	 * 
	 * @return
	 * @throws SQLException
	 */
	public List<DWDAreaAvaliacao> findAllAreas() throws SQLException{
		 
		QueryRunner q = new QueryRunner(ds);
		
		
		String sql = " select ID_AREA_AVALIACAO, NM_AREA_AVALIACAO " +
					" from DW.DWD_AREA_AVALIACAO "
					+ " where id_area_avaliacao > 0 AND id_area_avaliacao < 99 " + 
					" order by NM_AREA_AVALIACAO asc";
					 
		List<Object[]> lista = q.query(con, sql, resultSetList);
			
		List<Object[]> result = lista;
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DWDAreaAvaliacao> areas = new ArrayList<DWDAreaAvaliacao>();
		
		for(Object[] obj: result){
			int i = 0;
			
			DWDAreaAvaliacao area = new DWDAreaAvaliacao();
				area.setId(((BigDecimal)obj[i++]).longValue());
				area.setNome((String)obj[i++]);
				
			areas.add(area);
		}
		
		return areas;
	}
	
	/**
	 * Retorna todas as áreas de avaliação associadas a programas
	 * 
	 * @return
	 * @throws SQLException 
	 */
	
	public List<DWDAreaAvaliacao> findAllAssociadas() throws SQLException{
		String sql = "SELECT DISTINCT "
				+ "			 area.ID_AREA_AVALIACAO, "
				+ "			 area.NM_AREA_AVALIACAO "
				+ "	  FROM DW.DWD_AREA_AVALIACAO area"
				+ "		JOIN DW_SNPG.DWF_PROGRAMA programa on programa.ID_AREA_AVALIACAO = area.ID_AREA_AVALIACAO "
				+ "	  ORDER BY NM_AREA_AVALIACAO asc";
		
		QueryRunner q = new QueryRunner(ds);
		List<Object[]> lista = q.query(con, sql, resultSetList);
		
		List<DWDAreaAvaliacao> areas = new ArrayList<DWDAreaAvaliacao>();
		for(Object[] obj: lista){
			int i = 0;
			
			DWDAreaAvaliacao area = new DWDAreaAvaliacao();
				area.setId(((BigDecimal)obj[i++]).longValue());
				area.setNome((String)obj[i++]);
				
			areas.add(area);
		}
		return areas;
	}
	
}