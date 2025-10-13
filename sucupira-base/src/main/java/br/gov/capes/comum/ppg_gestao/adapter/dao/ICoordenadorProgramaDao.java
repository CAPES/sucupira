package br.gov.capes.comum.ppg_gestao.adapter.dao;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.CoordenadorProgramaAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface ICoordenadorProgramaDao extends IAdapterDao{
	
	public CoordenadorProgramaAdapter findCoordenadorProgramaVigenteByPessoa(long idPessoa) throws DAOException;
	
	public CoordenadorProgramaAdapter findCoordenadorVigenteByProgramaIes(long idPrograma,long idIes) throws DAOException;
	
	CoordenadorProgramaAdapter findPrincipalByPrograma(long idPrograma);
}