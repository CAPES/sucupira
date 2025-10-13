package br.gov.capes.webqualislegado.dao;

import java.sql.SQLException;

import org.apache.commons.dbutils.QueryRunner;

import br.gov.capes.arq.dao.GenericPostgresDao;
import br.gov.capes.arq.exceptions.DAOException;

public class WebQualisPostgresDao extends GenericPostgresDao{
	
	/**
	 * Salva as informações de um veículo de publicação.
	 * 
	 * @param idVeiculo
	 * @param idTipoProducaoQualis
	 * @param titulo
	 * @throws DAOException
	 */
	public void saveVeiculoPublicacao(Long idVeiculo, Long idTipoProducaoQualis, String titulo) throws DAOException {
		try {
			QueryRunner q = new QueryRunner(getDataSource());
			
			String sql = 	" INSERT INTO webqualis.veiculo_publicacao( " +
							" id_veiculo_publicacao, id_veiculo_sugerido, id_tipo_producao, " + 
							" ds_titulo_padronizado, st_padronizacao, st_verificado) " +
							" VALUES (?, ?, ?,  " +
							" ?, ?, ?) ";
		
			q.update(getConnection(), sql, idVeiculo, null, idTipoProducaoQualis, titulo, "N", "N");
			
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
	/**
	 * Salva as informações de um identificador de veículo.
	 * 
	 * @param idIdentificador
	 * @param idVeiculo
	 * @param idTipoIdentificador
	 * @param codigoIdentificador
	 * @throws DAOException
	 */
	public void saveIdentificadorVeiculo(Long idIdentificador, Long idVeiculo, Long idTipoIdentificador, String codigoIdentificador) throws DAOException{
		try {
			QueryRunner q = new QueryRunner(getDataSource());
			
			String sql = 	" INSERT INTO webqualis.identificador_veiculo( " +
							" id_identificador_veiculo, id_veiculo_publicacao, id_tipo_identificador, " + 
							" cd_identificador_registrado) " +
							" VALUES (?, ?, ?,  " +
							" ?) ";
			
			q.update(getConnection(), sql, idIdentificador, idVeiculo, idTipoIdentificador, codigoIdentificador);
			
		} catch (SQLException e) {
			throw new DAOException(e);
		}
	}
	
}