package br.gov.capes.sucupira.publico.dw.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.sucupira.publico.dw.dominio.DWUf;


/**
 * ClasseDAO que centraliza as operações de acesso a dados da entidade DWUf
 * @author luciano
 *
 */
public class DWUfDao extends GenericOracleDao{

	/**
	 * Retorna as UF com base na região passada como parâmetro.
	 * @param cdRegiao
	 * @return
	 * @throws SQLException
	 */
	public List<DWUf> getAllUfByRegiao(Long cdRegiao) throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT cd_regiao, nm_uf, id_pais, sg_uf "
					 + " FROM DW.DWD_UF "
					 + " WHERE id_pais = ? ";
		
		List<Object> params = new ArrayList<Object>();
		params.add(Pais.PAIS_BRASIL);
		
		if (ValidatorUtil.isNotEmpty(cdRegiao)) {
			sql += " AND cd_regiao = ? ";
			params.add(cdRegiao);
		}
		
		sql += " ORDER BY sg_uf ASC ";
					 
		List<Object[]> result = q.query(con, sql, resultSetList, params.toArray());
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DWUf> ufs = new ArrayList<DWUf>();
		
		for(Object[] obj: result){
			int i = 0;
			
			DWUf uf = new DWUf();
			uf.setCdRegiao(((BigDecimal)obj[i++]).longValue());
			uf.setNomeUf((String)obj[i++]);
			uf.setIdPais(((BigDecimal)obj[i++]).longValue());
			uf.setSgUf((String)obj[i++]);
			
			ufs.add(uf);
		}
		
		return ufs;
	}
}
