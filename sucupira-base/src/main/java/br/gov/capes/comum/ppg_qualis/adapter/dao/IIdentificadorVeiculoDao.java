package br.gov.capes.comum.ppg_qualis.adapter.dao;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IIdentificadorVeiculoDao extends IAdapterDao{
	
	public IdentificadorVeiculoAdapter findByCodigo(String codigo);
	
	public boolean  existeCodigoIdentificador(String codigo);
	
	public IdentificadorVeiculoAdapter findByVeiculo(long idVeiculo);
	
}