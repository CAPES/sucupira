package br.gov.capes.comum.factory_dao.interfaces;

import br.gov.capes.comum.ppg_pcn.adapter.dao.IAcessoPropostasCoordAreaDao;
import br.gov.capes.comum.ppg_pcn.adapter.dao.IPropostaProgramaDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDaoPcn {
	
	public IAcessoPropostasCoordAreaDao getAcessoPropostasCoordAreaDao();
	
	public IPropostaProgramaDao getPropostaProgramaDao();
	
}