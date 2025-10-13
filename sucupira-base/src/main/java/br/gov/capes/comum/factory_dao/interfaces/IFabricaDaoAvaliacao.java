package br.gov.capes.comum.factory_dao.interfaces;

import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IClientelaVisitaDao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoAvaliacaoDao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoRelacionamentoDao;



/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDaoAvaliacao {
	
	public IContextoAvaliacaoDao getContextoAvaliacaoDao();
	
	public IClientelaVisitaDao getClientelaVisitaDao();
	
	public IContextoRelacionamentoDao getContextoRelacionamentoDao();
	
}