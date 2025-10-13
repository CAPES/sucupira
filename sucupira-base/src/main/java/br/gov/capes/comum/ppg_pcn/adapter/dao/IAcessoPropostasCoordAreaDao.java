package br.gov.capes.comum.ppg_pcn.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IAcessoPropostasCoordAreaDao extends IAdapterDao{
	
	public boolean existemPropostaPermitida(List<Long> idAreas, long tipoAcesso, List<Long> eventos);
	
}