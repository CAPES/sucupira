package br.gov.capes.comum.ppg_eleicao.adapter.dao;

import javax.inject.Named;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Named
public interface IAcessoModuloEleicaoDao extends IAdapterDao{
	
	public boolean isSociedadeCientifica(long idPessoa);
	
	public boolean isEleitor(long idPessoa);
	
}