package br.gov.capes.comum.ppg_qualis.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IdentificadorVeiculoAdapter extends IAdapterDominioLog{
	
	public TipoIdentificadorVeiculoPublicacaoAdapter getTipo();

	public void setTipo(TipoIdentificadorVeiculoPublicacaoAdapter tipo);
	
	public String getCodigo();

	public void setCodigo(String codigo);
	
	public void inicializaDados();
	
	public VeiculoPublicacaoAdapter getVeiculo();

	public void setVeiculo(VeiculoPublicacaoAdapter veiculo);	
	
}