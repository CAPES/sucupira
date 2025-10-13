package br.gov.capes.comum.ppg_qualis.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ClassificacaoVeiculoAdapter extends IAdapterDominioLog{
	
	public VeiculoPublicacaoAdapter getVeiculo();

	public void setVeiculo(VeiculoPublicacaoAdapter veiculo);

	public SubtipoProducaoAdapter getSubtipoProducao();

	public void setSubtipoProducao(SubtipoProducaoAdapter subtipoProducao);

	public EstratoAdapter getEstrato();

	public void setEstrato(EstratoAdapter estrato);
	
}