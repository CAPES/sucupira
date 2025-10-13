package br.gov.capes.comum.factory_dominio.interfaces;

import br.gov.capes.comum.ppg_qualis.adapter.dominio.ClassificacaoVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.EstratoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDominioQualis {
	
	VeiculoPublicacaoAdapter newVeiculoPublicacao();
	
	IdentificadorVeiculoAdapter newIdentificadorVeiculo();
	
	TipoIdentificadorVeiculoPublicacaoAdapter newTipoIdentificadorVeiculoPublicacao();
	
	EstratoAdapter newEstrato();
	
	ClassificacaoVeiculoAdapter newClassificacaoVeiculo();
	
}