package br.gov.capes.comum.ppg_gestao.adapter.negocio;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.comum.adapter.interfaces.IAdapterNegocio;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CalendarioModalidadeProgramaAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IProcessadorCalendarioVigente extends IAdapterNegocio{
	
	public CalendarioModalidadeProgramaAdapter getCalendarioAcademicoVigenteProposta() throws DAOException;
	
	public CalendarioModalidadeProgramaAdapter getCalendarioProfissionalVigenteProposta() throws DAOException;
	
}