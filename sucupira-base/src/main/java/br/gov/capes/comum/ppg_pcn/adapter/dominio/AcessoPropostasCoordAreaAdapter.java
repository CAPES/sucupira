package br.gov.capes.comum.ppg_pcn.adapter.dominio;

import br.gov.capes.comum.adapter.interfaces.IAdapterDominioLog;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface AcessoPropostasCoordAreaAdapter extends IAdapterDominioLog{
	
	public boolean isAcessoCoordenadorArea();
	
	public long ACESSO_COORDENADOR_AREA();
	
	public boolean isAcessoComissao();
	
	public long ACESSO_COMISSAO();
	
}