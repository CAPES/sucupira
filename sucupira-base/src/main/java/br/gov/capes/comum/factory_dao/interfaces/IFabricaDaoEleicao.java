package br.gov.capes.comum.factory_dao.interfaces;

import br.gov.capes.comum.ppg_eleicao.adapter.dao.IAcessoModuloEleicaoDao;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IFabricaDaoEleicao {
	
	public IAcessoModuloEleicaoDao getAcessoModuloEleicaoDao();
	
}