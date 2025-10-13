package br.gov.capes.comum.ppg_gestao.adapter.negocio;

import java.util.List;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.comum.adapter.interfaces.IAdapterNegocio;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.DetalhePortariaAdapter;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.PortariaAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IProcessadorPortaria extends IAdapterNegocio{
	
	public void salvar(PortariaAdapter portaria, List<DetalhePortariaAdapter> detalhesRemovidos) throws DAOException, ArqException, NegocioException;
	
	public void remover(PortariaAdapter portaria) throws DAOException;
	
	public String verificarPortariaInicioCurso() throws DAOException;

}