package br.gov.capes.comum.factory_dao.interfaces;

import br.gov.capes.comum.ppg_gestao.adapter.dao.IClientelaEnvioColetaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ICoordenadorProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProReitorDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaInstituicaoEnsinoDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.IProgramaMinterDinterDao;
import br.gov.capes.comum.ppg_gestao.adapter.dao.ISecretarioProgramaDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDaoGestao {
	
	ICoordenadorProgramaDao getCoordenadorProgramaDao();
	
	ISecretarioProgramaDao getSecretarioProgramaDao();
	
	IProgramaDao getProgramaDao();
	
	IProgramaInstituicaoEnsinoDao getProgramaInstituicaoEnsinoDao();
	
	IProReitorDao getProReitorDao();
	
	IClientelaEnvioColetaDao getClientelaEnvioColetaDao();
	
	IProgramaMinterDinterDao getProgramaMinterDinterDao();
}