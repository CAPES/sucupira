package br.gov.capes.comum.ppg_online.adapter.dominio;

import java.util.Date;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface TipoProducaoAdapter extends IAdapterDominioLog{
	
	public String getNome();

	public void setNome(String nome);

	public String getCampoLattes();

	public void setCampoLattes(String campoLattes);

	public Date getDataInicio();

	public void setDataInicio(Date dataInicio);

	public Date getDataFim();

	public void setDataFim(Date dataFim);
	
	public String getSituacao();
	
	public boolean isAtivo();
	
	public boolean isArtistica();
	
	public boolean isBibliografica();
	
	public boolean isTecnica();
	
	public boolean isTrabalhoConclusao();
	
}