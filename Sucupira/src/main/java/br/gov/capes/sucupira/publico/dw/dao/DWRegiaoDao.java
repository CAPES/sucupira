package br.gov.capes.sucupira.publico.dw.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.DwRegiao;


public class DWRegiaoDao extends GenericOracleDao{
	
	
	public List<DwRegiao> findAllRegioes() throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		
		String sql = " select " +  
				 	" CD_REGIAO, NM_REGIAO, SG_REGIAO  "
				 + " FROM DW.DWD_REGIAO where cd_regiao != -1 "
				 + " order by "
				 + " NM_REGIAO asc ";
					 
		List<Object[]> lista = q.query(con, sql, resultSetList);
			
		List<Object[]> result = lista;
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DwRegiao> regioes = new ArrayList<DwRegiao>();
		
		for(Object[] obj: result){
			int i = 0;
			
			DwRegiao regiao = new DwRegiao();
				regiao.setCodigoRegiao(((BigDecimal)obj[i++]).longValue());
				regiao.setNomeRegiao((String)obj[i++]);
				regiao.setSiglaRegiao((String)obj[i++]);
				
				regioes.add(regiao);
		}
		
		return regioes;
	}
}
