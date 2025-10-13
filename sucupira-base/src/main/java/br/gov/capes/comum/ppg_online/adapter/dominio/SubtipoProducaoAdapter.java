package br.gov.capes.comum.ppg_online.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface SubtipoProducaoAdapter extends IAdapterDominioLog{
	
	public String getNome();

	public void setNome(String nome);

	public String getDescricao();

	public void setDescricao(String descricao);

	public TipoProducaoAdapter getTipo();

	public void setTipo(TipoProducaoAdapter tipo);
	
	public String getSituacao();
	
	public boolean isAtivo();

	public TipoProducaoQualis getTipoProducaoQualis();

	public void setTipoProducaoQualis(TipoProducaoQualis tipoProducaoQualis);
	
	public String getCampoLattes();

	public void setCampoLattes(String campoLattes);

	public void setInAtivo(boolean inAtivo);
	
	public boolean isTese();
	
	public boolean isDissertacao();
	
	public boolean isArtigoEmPeriodico();
	
}