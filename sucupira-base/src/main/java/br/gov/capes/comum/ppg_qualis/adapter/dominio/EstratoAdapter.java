package br.gov.capes.comum.ppg_qualis.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.comum.ppg_online.adapter.dominio.SubtipoProducaoAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface EstratoAdapter extends IAdapterDominioLog{
	
	public SubtipoProducaoAdapter getSubtipo();
	
	public void setSubtipo(SubtipoProducaoAdapter subtipo);
	
	public String getSigla();
	
	public void setSigla(String sigla);
	
	public String getDescricao();
	
	public void setDescricao(String descricao);
	
	public int getValor();
	
	public void setValor(int valor);
	
}