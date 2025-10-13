package br.gov.capes.comum.ppg_minter_dinter.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IAcessoPropostasMinterDinterCoordAreaDao extends IAdapterDao{
	
	public boolean existemPropostaMinterDinterPermitida(List<Long> idAreas, long tipoAcesso, List<Long> eventos);
	
}