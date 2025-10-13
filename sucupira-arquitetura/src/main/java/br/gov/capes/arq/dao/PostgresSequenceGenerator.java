package br.gov.capes.arq.dao;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;

import org.hibernate.MappingException;
import org.hibernate.dialect.Dialect;
import org.hibernate.engine.spi.SessionImplementor;
import org.hibernate.id.SequenceGenerator;
import org.hibernate.type.Type;

/**
 * Gerador de sequencias recuperando a sequence do postgres
 * 
 * @author Caio César
 * 
 */
public class PostgresSequenceGenerator extends SequenceGenerator {

	private static final Logger log = Logger.getLogger(PostgresSequenceGenerator.class.getName());

	public static final String CLASSNAME = "br.gov.capes.arq.dao.PostegresSequenceGenerator";

	private String sequenceName;

	@Override
	public void configure(Type arg0, Properties arg1, Dialect arg2) throws MappingException {
		sequenceName = (String) arg1.get("sequenceName");

		if (sequenceName == null)
			throw new RuntimeException("Informe o parametro sequenceName no mapeamento");
	}

	@Override
	public Serializable generate(SessionImplementor session, Object obj) {
		try {
			Method method = obj.getClass().getMethod("getId");
			Object value= method.invoke(obj);
			if (value != null && ((Long)value) > 0) {
				return (Serializable) value;
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "Não foi possivel obter o valor diretamente do objeto", e);
		}

		Context ctx = null;
		DataSource ds = null;
		Connection connection = null;
		PreparedStatement ps = null;
		ResultSet rs = null;
		Long sequence = null;

		try {
			ctx = new InitialContext();
			ds = (DataSource) ctx.lookup("java:jboss/datasources/postgres");
			connection = ds.getConnection();
		} catch (Exception e) {
			log.log(Level.SEVERE, "Não foi possivel obter o datasource para obter as sequence", e);
			throw new RuntimeException(e);
		}

		try {
			ps = connection.prepareStatement("SELECT nextval (?) as nextval");
			ps.setString(1, sequenceName);
			rs = ps.executeQuery();
			if (rs.next()) {
				sequence = rs.getLong("nextval");
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, "Ocorreu um erro ao fazer a recuperação da sequence no postgres", e);
			throw new RuntimeException("Ocorreu um erro ao fazer a recuperação da sequence no postgres");
		} finally {
			try {
				rs.close();
				ps.close();
				connection.close();
			} catch (Exception e) {
				log.log(Level.SEVERE, "Ocorreu um erro ao fechar as conexões do gerador de sequence", e);
			}
		}
		return sequence;
	}

}
