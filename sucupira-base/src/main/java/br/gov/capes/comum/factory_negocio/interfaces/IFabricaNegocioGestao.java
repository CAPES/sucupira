package br.gov.capes.comum.factory_negocio.interfaces;

import br.gov.capes.comum.ppg_gestao.adapter.negocio.IProcessadorCalendarioVigente;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaNegocioGestao {
	
	public IProcessadorCalendarioVigente getProcessadorCalendarioVigente();
	
}