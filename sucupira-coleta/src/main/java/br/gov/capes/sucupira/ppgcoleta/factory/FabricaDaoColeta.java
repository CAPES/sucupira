package br.gov.capes.sucupira.ppgcoleta.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoColeta;
import br.gov.capes.comum.ppg_coleta.adapter.dao.IAddProgramaDao;
import br.gov.capes.comum.ppg_coleta.adapter.dao.IFilaProcessamentoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.FilaProcessamentoDao;
import br.gov.capes.sucupira.ppgcoleta.dao.add.AddProgramaDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaDaoColeta implements IFabricaDaoColeta{

	@Override
	public IFilaProcessamentoDao getFilaProcessamentoDao() {
		return BeanUtil.getBean(FilaProcessamentoDao.class);
	}

	@Override
	public IAddProgramaDao getAddProgramaDao() {
		return BeanUtil.getBean(AddProgramaDao.class);
	}
	
}