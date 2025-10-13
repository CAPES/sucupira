package br.gov.capes.sucupira.eleicao.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoEleicao;
import br.gov.capes.comum.ppg_eleicao.adapter.dao.IAcessoModuloEleicaoDao;
import br.gov.capes.eleicao.dao.AcessoModuloEleicaoDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaDaoEleicao implements IFabricaDaoEleicao{
	
	@Override
	public IAcessoModuloEleicaoDao getAcessoModuloEleicaoDao() {
		return BeanUtil.getBean(AcessoModuloEleicaoDao.class);
	}
	
}