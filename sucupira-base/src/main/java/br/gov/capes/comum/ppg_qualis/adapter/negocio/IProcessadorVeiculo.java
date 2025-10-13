package br.gov.capes.comum.ppg_qualis.adapter.negocio;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.comum.adapter.interfaces.IAdapterNegocio;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IProcessadorVeiculo extends IAdapterNegocio{
	
	public VeiculoPublicacaoAdapter cadastrarVeiculoPeriodico(String titulo, String codigo, String justificativa) throws NegocioException, DAOException;
	
}