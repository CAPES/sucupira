package br.gov.capes.sucupira.publico.dw.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.DWDModalidadeEnsino;

/**
 * @author rebeccas
 *
 */
public class DWDModalidadeEnsinoDao extends GenericOracleDao {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -728895048358925835L;

	public List<DWDModalidadeEnsino> findAll() throws SQLException {
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT ID_MODALIDADE_ENSINO, NM_MODALIDADE_ENSINO " +
				 " FROM DW.DWD_MODALIDADE_ENSINO " +
				 " ORDER BY NM_MODALIDADE_ENSINO asc ";
					 
		List<Object[]> lista = q.query(con, sql, resultSetList);
		List<Object[]> result = lista;
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DWDModalidadeEnsino> modalidades = new ArrayList<DWDModalidadeEnsino>();
		
		for(Object[] obj: result) {
			int i = 0;
			
			DWDModalidadeEnsino modalidade = new DWDModalidadeEnsino();
			modalidade.setId(((BigDecimal)obj[i++]).longValue());
			modalidade.setNomeModalidade((String)obj[i++]);
			modalidades.add(modalidade);
		}
		
		return modalidades;
	}

}
