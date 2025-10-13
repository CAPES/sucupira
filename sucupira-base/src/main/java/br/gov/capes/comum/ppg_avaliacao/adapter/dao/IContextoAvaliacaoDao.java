package br.gov.capes.comum.ppg_avaliacao.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IContextoAvaliacaoDao extends IAdapterDao{
	
	public List<AreaAvaliacao> findAreasContextoEvento( List<Long> idsEventoSAE, long idTipoEtapa);
	
}