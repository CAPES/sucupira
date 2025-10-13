package br.gov.capes.comum.ppg_qualis.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.EstratoAdapter;

public interface IEstratoDao extends IAdapterDao {

	public List<EstratoAdapter> findBySubTipo(long idSubtipo);
	
}