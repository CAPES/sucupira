package br.gov.capes.comum.ppg_gestao.adapter.dao;

import java.util.Collection;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IClientelaEnvioColetaDao extends IAdapterDao{
	
	public boolean isExisteClientelaVigente(Collection<Long> idsCalendarios, long idPrograma);
	
}