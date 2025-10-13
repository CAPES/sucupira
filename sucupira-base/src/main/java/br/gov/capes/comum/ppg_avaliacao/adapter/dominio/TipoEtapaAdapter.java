package br.gov.capes.comum.ppg_avaliacao.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface TipoEtapaAdapter extends IAdapterDominioLog{
	
  public long getAvaliacao();
	
  public long getAcompanhamento();
	
  public long getTriagem();
	
  public long getHomologacaoCTC();
	
  public long getReconsideracao();
	
  public String getNmTipoEtapa();
	
  public void setNmTipoEtapa(String nmTipoEtapa);
	
  public boolean isAvaliacao();
	
  public boolean isTriagem();
	
	
  public boolean isReconsideracao();
	
  public boolean isAcompanhamento();
	
}