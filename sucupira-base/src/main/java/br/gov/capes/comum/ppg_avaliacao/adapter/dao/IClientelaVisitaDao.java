package br.gov.capes.comum.ppg_avaliacao.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IClientelaVisitaDao extends IAdapterDao{
	
	public boolean isConsultorVisita(Long idArea, Long idIes, Long idSubDil, List<Long> tipoSituacao, long num, long ano, List<Long> eventos);
	
}