package br.gov.capes.sucupira.publico.dw.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericOracleDao;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.publico.dw.dominio.DwConceito;


/**
 * Classe DAO responsável por acessar as informações de Conceito de Curso/Programa
 * @author thiagoadelino
 *
 */
public class DWConceitoDao extends GenericOracleDao{
	
	/**
	 * Método que retorna todos os conceitos existentes na base DW, desconsiderando os conceitos 1 e 2.
	 * @return
	 * @throws SQLException
	 */
	public List<DwConceito> findAllConceito() throws SQLException{
		
		QueryRunner q = new QueryRunner(ds);
		
		String sql = " SELECT ID_DWD_CONCEITO_PROGRAMA, CD_CONCEITO_PROGRAMA FROM DW_SNPG.DWD_CONCEITO_PROGRAMA " +
				 " WHERE CD_CONCEITO_PROGRAMA NOT IN ('1','2') "+
				 " ORDER BY CD_CONCEITO_PROGRAMA asc ";
					 
		List<Object[]> lista = q.query(con, sql, resultSetList);
			
		List<Object[]> result = lista;
		
		if(ValidatorUtil.isEmpty(result))
			return null;
		
		List<DwConceito> conceitos = new ArrayList<DwConceito>();
		
		for(Object[] obj: result){
			int i = 0;
			
			DwConceito conceito = new DwConceito();
				conceito.setIdConceitoPrograma(((BigDecimal)obj[i++]).longValue());
				conceito.setCodigoConceitoPrograma((String)obj[i++]);
				conceitos.add(conceito);
		}
		
		return conceitos;
	}
}
