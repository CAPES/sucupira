package br.gov.capes.arq.dao;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Named;
import javax.sql.DataSource;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.ResultSetHandler;

import br.gov.capes.arq.dao.annotations.OracleConnection;
import br.gov.capes.arq.dao.annotations.OracleDataSource;

/**
 * Responsável pelas consultas no banco de dados
 * 
 * @author Taeko Elias
 *
 */
@Named("genericOracleDao")
public class GenericOracleDao implements Serializable{
	
	private static final long serialVersionUID = 1L;

	@Inject
	@OracleDataSource
	protected DataSource ds;
	
	@Inject
	@OracleConnection
	protected Connection con;
	
	protected QueryRunner q;
	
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
	protected ResultSetHandler<List<Object[]>> resultSetList = new ResultSetHandler<List<Object[]>>(){
		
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
	
	public QueryRunner createQuery(){
		
		if (q == null)
			q =  new QueryRunner(ds);
		
		
		return q;
		
	}

	public Connection getConnection() {
		return con;
	}

	public ResultSetHandler<Object[]> getResultSetObject() {
		return resultSetObject;
	}

	public ResultSetHandler<List<Object[]>> getResultSetList() {
		return resultSetList;
	}


	public String parseString(Object obj){
		if(obj == null)
			return null;
		
		if(obj instanceof String)
			return (String)obj;
		else if(obj instanceof Clob){
			Clob clob = (Clob) obj;
			try {
				return clob.getSubString(1, new Long(clob.length()).intValue() );
			} catch (SQLException e) {
				return null;
			}
		}
		
		return null;
	}
	
	public Long parseLong(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).longValue();
			else
				return (Long)obj;
		}
		
		return new Long(0);
	}
	
	public Integer parseInteger(Object obj){
		if(obj != null){
			if(obj instanceof BigDecimal)
				return ((BigDecimal)obj).intValue();
			else if(obj instanceof Long)
				return ((Long)obj).intValue();
			else
				return (Integer)obj;
		}
		
		return new Integer(0);
	}
	
	public Date parseDate(Object obj){
		return obj != null ? ((Date)obj) : null;
	}
	
	public Boolean parseBoolean(Object obj){
		if(obj != null){
			if(obj instanceof Number)
				return obj.toString().equals("1") ? true : false;
			else
				return (Boolean)obj;
		}
		
		return false;
	}
	
}
