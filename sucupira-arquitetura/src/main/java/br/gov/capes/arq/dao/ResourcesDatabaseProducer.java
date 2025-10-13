package br.gov.capes.arq.dao;

import java.sql.Connection;

import javax.annotation.Resource;
import javax.enterprise.context.RequestScoped;
import javax.enterprise.inject.Disposes;
import javax.enterprise.inject.Produces;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.PersistenceUnit;
import javax.sql.DataSource;

import br.gov.capes.arq.dao.annotations.OracleConnection;
import br.gov.capes.arq.dao.annotations.OracleDataSource;
import br.gov.capes.arq.dao.annotations.PostgresConnection;
import br.gov.capes.arq.dao.annotations.PostgresDataSource;

/**
 * Classe a ser utilizada para gerar todas as resources de bancos de dados
 * 
 * @author Mário Melo
 * 
 */
public class ResourcesDatabaseProducer {

    // -------------------------------------------------------------------------------||
    // Required resources ------------------------------------------------------------||
    // -------------------------------------------------------------------------------||
    
	public static final String UNIDADE_PERSISTENCIA = "sucupira";
	
	@PersistenceUnit(unitName=UNIDADE_PERSISTENCIA)
    private static EntityManagerFactory emf;
    
	@Resource(lookup="java:jboss/datasources/postgres")
	@Produces
	@PostgresDataSource
	private DataSource dataSourcePostgres;
	
	@Resource(lookup="java:jboss/datasources/addCAPESDS")
	@Produces
	@OracleDataSource
	private DataSource dataSourceAddCapes;
	
	@Resource(lookup="java:jboss/datasources/sucupiraDS")
	@Produces
	private DataSource dataSource;
	
    // -------------------------------------------------------------------------------||
    // Producers and Disposers -------------------------------------------------------||
    // -------------------------------------------------------------------------------||
	
	@Produces
	@RequestScoped
	public Connection produzirConexaoSucupira() throws Exception{
		return dataSource.getConnection();
	}
	
	public void fechaConexaoSucupira(@Disposes Connection connection) throws Exception{
		connection.close();
	}
	
	@Produces
	@PostgresConnection
	@RequestScoped
	public Connection produzirConexao() throws Exception{
		return dataSourcePostgres.getConnection();
	}
	
	public void fechaConexao(@Disposes @PostgresConnection Connection connection) throws Exception{
		connection.close();
	}
	
	@Produces
	@OracleConnection
	@RequestScoped
	public Connection produzirConexaoAddCapes() throws Exception{
		return dataSourceAddCapes.getConnection();
	}
	
	public void fechaConexaoAddCapes(@Disposes @OracleConnection Connection connection) throws Exception{
		connection.close();
	}
		
    public EntityManagerFactory getEntityManagerFactory(){
    	return emf;
    }
    
    @Produces
    @RequestScoped
    public EntityManager produzirEntityManager() {
        return emf.createEntityManager();
    }
    
    public void destroyEntityManager(@Disposes EntityManager em) {
    	em.clear();
    	if (em.isOpen()) {
            em.close();
        }
    }
}
