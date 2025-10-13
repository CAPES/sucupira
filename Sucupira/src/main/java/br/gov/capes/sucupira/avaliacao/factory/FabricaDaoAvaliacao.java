package br.gov.capes.sucupira.avaliacao.factory;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.comum.factory_dao.interfaces.IFabricaDaoAvaliacao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IClientelaVisitaDao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoAvaliacaoDao;
import br.gov.capes.comum.ppg_avaliacao.adapter.dao.IContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.ClientelaVisitaDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class FabricaDaoAvaliacao implements IFabricaDaoAvaliacao{
	
	@Override
	public IContextoAvaliacaoDao getContextoAvaliacaoDao() {
		return BeanUtil.getBean(ContextoAvaliacaoDao.class);
	}
	
	@Override
	public IClientelaVisitaDao getClientelaVisitaDao() {
		return BeanUtil.getBean(ClientelaVisitaDao.class);
	}
	
	@Override
	public IContextoRelacionamentoDao getContextoRelacionamentoDao() {
		return BeanUtil.getBean(ContextoRelacionamentoDao.class);
	}
	
}