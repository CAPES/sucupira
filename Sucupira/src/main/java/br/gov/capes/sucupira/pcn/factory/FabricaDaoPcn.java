package br.gov.capes.sucupira.pcn.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoPcn;
import br.gov.capes.comum.ppg_pcn.adapter.dao.IAcessoPropostasCoordAreaDao;
import br.gov.capes.comum.ppg_pcn.adapter.dao.IPropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.AcessoPropostasCoordAreaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaDaoPcn implements IFabricaDaoPcn{
	
	@Override
	public IAcessoPropostasCoordAreaDao getAcessoPropostasCoordAreaDao() {
		return BeanUtil.getBean(AcessoPropostasCoordAreaDao.class);
	}
	
	@Override
	public IPropostaProgramaDao getPropostaProgramaDao() {
		return BeanUtil.getBean(PropostaProgramaDao.class);
	}
	
}