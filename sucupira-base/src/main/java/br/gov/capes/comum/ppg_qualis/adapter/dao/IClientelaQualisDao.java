package br.gov.capes.comum.ppg_qualis.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IClientelaQualisDao extends IAdapterDao{
	
	public boolean possuiAcessoVeiculoPublicacao(long idPessoa);
	
	public List<AreaAvaliacao> findAreasPossuiAcessoVeiculoPublicacao(long idRelacionamento);
	
}