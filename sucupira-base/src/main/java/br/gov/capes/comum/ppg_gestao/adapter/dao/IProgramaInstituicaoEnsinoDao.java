package br.gov.capes.comum.ppg_gestao.adapter.dao;

import java.util.List;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IProgramaInstituicaoEnsinoDao extends IAdapterDao{
	
	public ProgramaInstituicaoEnsinoAdapter findAtivoByProgramaInstituicaoEnsino(long idIes, long idPrograma) throws DAOException;
	
	public ProgramaInstituicaoEnsinoAdapter findByPrimaryKey(long idProgramaIes) throws DAOException;
	
	public List<InstituicaoEnsino> findProjetadoByPrograma(long idPrograma, Long idIes, Boolean iesPrincipal);
	
	public ProgramaInstituicaoEnsinoAdapter findByCoordenadorIes(long idCoordenador, long idIes);
	
	public List<ProgramaInstituicaoEnsinoAdapter> findAdapterByPessoaCoordenador(long idPessoaCoordenador);
	
	public TipoPapelPessoa findProgramaRelPessoa(long idPrograma, String nomePessoa);
	
}