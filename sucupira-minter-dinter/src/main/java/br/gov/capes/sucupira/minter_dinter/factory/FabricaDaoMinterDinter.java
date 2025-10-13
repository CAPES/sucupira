package br.gov.capes.sucupira.minter_dinter.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoMinterDinter;
import br.gov.capes.comum.ppg_minter_dinter.adapter.dao.IAcessoPropostasMinterDinterCoordAreaDao;
import br.gov.capes.sucupira.minter_dinter.dao.AcessoPropostasMinterDinterCoordAreaDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaDaoMinterDinter implements IFabricaDaoMinterDinter{
	
	@Override
	public IAcessoPropostasMinterDinterCoordAreaDao getAcessoPropostasMinterDinterCoordAreaDao() {
		return BeanUtil.getBean(AcessoPropostasMinterDinterCoordAreaDao.class);
	}
	
}