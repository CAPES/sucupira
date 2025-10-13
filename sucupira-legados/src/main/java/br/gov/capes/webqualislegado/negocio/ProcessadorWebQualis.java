package br.gov.capes.webqualislegado.negocio;

import javax.inject.Inject;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.webqualislegado.dao.WebQualisPostgresDao;

/**
 * Responsável por cadastrar veículos e identificadores de veículos na base do webqualis.
 *
 * @author Thalisson Muriel
 *
 */
public class ProcessadorWebQualis extends ProcessadorCadastro{
	
	@Inject
	private WebQualisPostgresDao webQualisPostgresDao;
	
	public void cadastrarVeiculo(Long idVeiculo, Long idTipoProducaoQualis, String titulo) throws DAOException{
//		webQualisPostgresDao.saveVeiculoPublicacao(idVeiculo, idTipoProducaoQualis, titulo.trim());
	}
	
	public void cadastrarIdentificadorVeiculo(Long idIdentificador, Long idVeiculo, Long idTipoIdentificador, String codigoIdentificador) throws DAOException{
//		webQualisPostgresDao.saveIdentificadorVeiculo(idIdentificador, idVeiculo, idTipoIdentificador, codigoIdentificador);
	}
	
}