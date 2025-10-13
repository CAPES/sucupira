package br.gov.capes.corporativo.dao;

import java.sql.SQLException;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericPostgresDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.ProgramaFomento;

public class ProgramaFomentoPostgresDao extends GenericPostgresDao{	
	
	/**
	 * Salva as informações do {@link ProgramaFomento} no banco
	 * 
	 * @param programaFomento
	 * @throws DAOException
	 */
	public void saveProgramaFomento(ProgramaFomento programaFomento) throws DAOException {
		try {
			QueryRunner q = new QueryRunner(getDataSource());
			
			String sql = 	" INSERT INTO corporativo.programa_fomento " +
							" (id_programa, dh_ultima_alteracao, ds_usuario_ultima_alteracao) " +
							" VALUES (?, now(), ?) ";
		
			q.update(getConnection(), sql, programaFomento.getId(), programaFomento.getDsUsuarioUltimaAlteracao());
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
}