package br.gov.capes.comum.ppg_coleta.adapter.dao;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;

/**
 * Interface adaptativa para as consultas do AddProgramaDao 
 * @author Jusabe Samuel
 */
public interface IAddProgramaDao extends IAdapterDao{

	public boolean existeEnvioParaClientelaDetalhePeriodo(long idClientelaDetalhePeriodo);
	
	public boolean existeEnvioParaPrograma(long idPrograma);
	
	public boolean existeSituacaoRetornadaParaProgramaNoCalendario(long idPrograma, long idCalendario);
	
}
