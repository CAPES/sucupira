package br.gov.capes.comum.factory_dao.interfaces;

import br.gov.capes.comum.ppg_coleta.adapter.dao.IAddProgramaDao;
import br.gov.capes.comum.ppg_coleta.adapter.dao.IFilaProcessamentoDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDaoColeta {
	
	IFilaProcessamentoDao getFilaProcessamentoDao();
	
	IAddProgramaDao getAddProgramaDao();
	
}