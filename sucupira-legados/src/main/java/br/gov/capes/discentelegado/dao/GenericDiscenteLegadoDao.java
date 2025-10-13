package br.gov.capes.discentelegado.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.sql.DataSource;

import org.apache.commons.dbutils.ResultSetHandler;

import br.gov.capes.arq.dao.annotations.PostgresConnection;
import br.gov.capes.arq.dao.annotations.PostgresDataSource;

public class GenericDiscenteLegadoDao {

	@Inject
	@PostgresConnection
	protected Connection con;
	
	@Inject
	@PostgresDataSource
	protected DataSource dataSourcePostgres;
	
	/**
	 * Resultset utilizado pra retornar consultas de uma única linha 
	 */
	protected ResultSetHandler<Object[]> resultSetObject = new ResultSetHandler<Object[]>(){
		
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
	 * Resultset utilizado pra retornar consultas de multiplas linhas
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
	
}
