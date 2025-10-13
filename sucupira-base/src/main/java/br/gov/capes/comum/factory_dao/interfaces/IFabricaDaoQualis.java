package br.gov.capes.comum.factory_dao.interfaces;

import br.gov.capes.comum.ppg_qualis.adapter.dao.IClientelaQualisDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IEstratoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IIdentificadorVeiculoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.ITipoIdentificadorVeiculoPublicacaoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IVeiculoPublicacaoDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDaoQualis {
	
	public IClientelaQualisDao getClientelaQualisDao();
	
	public IVeiculoPublicacaoDao getVeiculoPublicacaoDao();
	
	public IIdentificadorVeiculoDao getIdentificadorVeiculoDao();
	
	public ITipoIdentificadorVeiculoPublicacaoDao getITipoIdentificadorVeiculoPublicacaoDao();
	
	public IEstratoDao getIEstratoDao();
	
}