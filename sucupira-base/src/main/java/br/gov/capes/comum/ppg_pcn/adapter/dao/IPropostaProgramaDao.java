package br.gov.capes.comum.ppg_pcn.adapter.dao;

import java.util.List;
import java.util.Map;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IPropostaProgramaDao extends IAdapterDao{
	
	public Map<Long, List<PropostaProgramaAdapter>> findPropostasModalidadeByCalendarioEvento(long calendario);
	
	public boolean existePropostaProgramaEmTramitacaoByPrograma(long idPrograma);
	
	public Long existePropostaCursoByIes(List<Long> ids);
}