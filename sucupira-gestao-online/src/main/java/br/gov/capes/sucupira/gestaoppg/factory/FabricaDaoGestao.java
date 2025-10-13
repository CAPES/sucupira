package br.gov.capes.sucupira.gestaoppg.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoGestao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IClientelaEnvioColetaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ICoordenadorProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProReitorDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaInstituicaoEnsinoDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaMinterDinterDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ISecretarioProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ClientelaDetalhePeriodoDao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.SecretarioProgramaDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaDaoGestao implements IFabricaDaoGestao{

	@Override
	public ICoordenadorProgramaDao getCoordenadorProgramaDao() {
		return BeanUtil.getBean(CoordenadorProgramaDao.class);
	}
	
	@Override
	public ISecretarioProgramaDao getSecretarioProgramaDao() {
		return BeanUtil.getBean(SecretarioProgramaDao.class);
	}

	@Override
	public IProgramaDao getProgramaDao() {
		return BeanUtil.getBean(ProgramaDao.class);
	}

	@Override
	public IProgramaInstituicaoEnsinoDao getProgramaInstituicaoEnsinoDao() {
		return BeanUtil.getBean(ProgramaInstituicaoEnsinoDao.class);
	}

	@Override
	public IProReitorDao getProReitorDao() {
		return BeanUtil.getBean(ProReitorDao.class);
	}

	@Override
	public IClientelaEnvioColetaDao getClientelaEnvioColetaDao() {
		return BeanUtil.getBean(ClientelaDetalhePeriodoDao.class);
	}

	@Override
	public IProgramaMinterDinterDao getProgramaMinterDinterDao() {
		// TODO Auto-generated method stub
		return BeanUtil.getBean(ProgramaMinterDinterDao.class);
	}
	
}