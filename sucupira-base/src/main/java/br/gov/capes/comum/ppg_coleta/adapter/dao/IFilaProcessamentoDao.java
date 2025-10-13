package br.gov.capes.comum.ppg_coleta.adapter.dao;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFilaProcessamentoDao extends IAdapterDao{
	
	public boolean isPermiteColeta(long idPrograma);
	
}