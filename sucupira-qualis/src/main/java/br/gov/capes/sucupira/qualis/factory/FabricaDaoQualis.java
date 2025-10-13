package br.gov.capes.sucupira.qualis.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoQualis;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IClientelaQualisDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IEstratoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IIdentificadorVeiculoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.ITipoIdentificadorVeiculoPublicacaoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.ClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.EstratoDao;
import br.gov.capes.sucupira.qualis.dao.IdentificadorVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.TipoIdentificadorVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaDaoQualis implements IFabricaDaoQualis{
	
	@Override
	public IClientelaQualisDao getClientelaQualisDao() {
		return BeanUtil.getBean(ClientelaQualisDao.class);
	}
	
	@Override
	public IVeiculoPublicacaoDao getVeiculoPublicacaoDao() {
		return BeanUtil.getBean(VeiculoPublicacaoQualisDao.class);
	}
	
	@Override
	public IIdentificadorVeiculoDao getIdentificadorVeiculoDao() {
		return BeanUtil.getBean(IdentificadorVeiculoDao.class);
	}
	
	@Override
	public ITipoIdentificadorVeiculoPublicacaoDao getITipoIdentificadorVeiculoPublicacaoDao() {
		return BeanUtil.getBean(TipoIdentificadorVeiculoPublicacaoDao.class);
	}
	
	@Override
	public IEstratoDao getIEstratoDao() {
		return BeanUtil.getBean(EstratoDao.class);
	}
	
}