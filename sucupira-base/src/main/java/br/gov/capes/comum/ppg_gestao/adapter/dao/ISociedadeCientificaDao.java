package br.gov.capes.comum.ppg_gestao.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SociedadeAdapter;

public interface ISociedadeCientificaDao extends IAdapterDao{
	
	public List<SociedadeAdapter> findGeral();
}
