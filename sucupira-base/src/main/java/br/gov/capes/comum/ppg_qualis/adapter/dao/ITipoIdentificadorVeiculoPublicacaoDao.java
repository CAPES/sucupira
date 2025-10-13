package br.gov.capes.comum.ppg_qualis.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ITipoIdentificadorVeiculoPublicacaoDao extends IAdapterDao{
	
	public List<TipoIdentificadorVeiculoPublicacaoAdapter> findByTipoProducao(Long idTipoProducaoQualis);
	
}