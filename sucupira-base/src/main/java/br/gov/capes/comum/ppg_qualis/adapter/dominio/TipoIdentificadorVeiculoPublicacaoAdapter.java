package br.gov.capes.comum.ppg_qualis.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface TipoIdentificadorVeiculoPublicacaoAdapter extends IAdapterDominioLog{
	
	public boolean isIssn();
	
	public boolean isIsbn();
	
	public boolean isDoid();

	public boolean isCdu();	

	public String getSigla();

	public void setSigla(String sigla);

	public String getDescricao();

	public void setDescricao(String descricao);
	
	public int getISSN();
	
	public int getISBN();
	
	public int getDOID();
	
	public int getCDU();
	
}