package br.gov.capes.comum.ppg_classificacao.dao;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;
import javax.sql.DataSource;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;

import br.gov.capes.arq.exceptions.DAOException;

/**
 * Dao responsável pela consulta de agenda de consultores
 * 
 * 
 * @author Leonardo Castro
 *
 */
@Named
public class ConsultaAgendaConsultorDao implements Serializable {

	
	private static final long serialVersionUID = 1L;
	
	@Inject
	private DataSource ds;
	
	@Inject
	private Connection con;
	
	private QueryRunner q;
	
	public boolean isAcompanhaFichaAvaliacao(long idPessoa) throws DAOException {
		
		String sql = "SELECT DISTINCT ID_PESSOA_SAE "
				+ " FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA consultor "
				+ " JOIN PPG_CLASSIFICACAO_PRODUCAO.AGENDA_CLASSIFICACAO agenda ON "
				+ "	(consultor.ID_AREA_AVALIACAO = agenda.ID_AREA_AVALIACAO AND consultor.ID_EVENTO_FASE = agenda.ID_EVENTO_FASE) "
				+ " WHERE ID_PESSOA_SAE = ? " 
				+ "       AND agenda.DT_INICIO <= sysdate "
				+ "       AND agenda.DT_FIM >= sysdate " ;
		
		Object[] lista = null;
		
		try {
			
			lista = createQuery().query(getConnection(), sql, getResultSetObject(), new Object[]{idPessoa});
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		return lista != null ? Boolean.TRUE : Boolean.FALSE;
	}

	public boolean isAcompanhaFichaAvaliacaoDestaque(long idPessoa) throws DAOException {
		
		String sql = "SELECT DISTINCT ID_PESSOA_SAE "
				+ " FROM PPG_CLASSIFICACAO_PRODUCAO.CONSULTOR_AGENDA_DESTAQUE consultor "
				+ " JOIN PPG_CLASSIFICACAO_PRODUCAO.AGENDA_AVALIACAO_DESTAQUE agenda ON "
				+ "	(consultor.ID_AREA_AVALIACAO = agenda.ID_AREA_AVALIACAO) "
				+ " WHERE ID_PESSOA_SAE = ? "
				+ "       AND agenda.DT_INICIO <= sysdate "
				+ "       AND agenda.DT_FIM >= sysdate ";
		
		Object[] lista = null;
		
		try {
			
			lista = createQuery().query(getConnection(), sql, getResultSetObject(), new Object[]{idPessoa});
		} catch (SQLException e) {
			throw new DAOException(e);
		}
		return lista != null ? Boolean.TRUE : Boolean.FALSE;
	}

	

	
	public QueryRunner createQuery(){
		
		if (q == null)
			q =  new QueryRunner(ds);
		
		
		return q;
		
	}

	public Connection getConnection() {
		return con;
	}
	
	public DataSource getDataSource() {
		return ds;
	}
	
	public ResultSetHandler<Object[]> getResultSetObject() {
		return resultSetObject;
	}

	public ResultSetHandler<List<Object[]>> getResultSetList() {
		return resultSetList;
	}


	
	
	/**
	 * Resultset utilizado pra retornar consultas de uma única linha 
	 */
	private ResultSetHandler<Object[]> resultSetObject = new ResultSetHandler<Object[]>(){
		
		@Override
		public Object[] handle(ResultSet rs) throws SQLException{
			ResultSetMetaData meta = rs.getMetaData();
	    	
			if(!rs.next())
				return null;
			
    		int cols = meta.getColumnCount();
    		Object[] linha = new Object[cols];
    		
    		for(int i = 0; i < cols; i++)
    			linha[i] = rs.getObject(i + 1);
    		
    		return linha;
	    }
	};
	
	/**
	 * Resultset utilizado pra retornar consultas de multiplas linhas. 
	 */
	private ResultSetHandler<List<Object[]>> resultSetList = new ResultSetHandler<List<Object[]>>(){
		
		@Override
		public List<Object[]> handle(ResultSet rs) throws SQLException{
	    	
	    	List<Object[]> retorno = new ArrayList<Object[]>();

	    	while(rs.next())
	    		retorno.add(processLine(rs));
	        
	        return retorno;
	    }

		public Object[] processLine(ResultSet rs) throws SQLException {
    		ResultSetMetaData meta = rs.getMetaData();
    		int cols = meta.getColumnCount();
    		Object[] linha = new Object[cols];
    		
    		for(int i = 0; i < cols; i++)
    			linha[i] = rs.getObject(i + 1);
    		
    		return linha;
		}
	};

}
