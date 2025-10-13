package br.gov.capes.comum.factory_dominio.interfaces;

import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;
import br.gov.capes.comum.ppg_online.adapter.dominio.TipoProducaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDominioOnline {
	
	TipoProducaoAdapter newTipoProducao();
	
	TipoProducaoAdapter newTipoProducao(long id);
	
	SubtipoProducaoAdapter newSubtipoProducao();
	
	SubtipoProducaoAdapter newSubtipoProducao(long id);
	
}