package br.gov.capes.comum.ppg_gestao.adapter.dao;

import java.util.List;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IProgramaDao extends IAdapterDao{
	
	public boolean isProgramaEmAssociacao(long idPrograma);
	
	public List<ProgramaAdapter> findByInstituicaoEnsino(long idIES);
	
	public List<ProgramaAdapter> findByInstituicoesEnsino(List<Long> idIES);
	
	public List<ProgramaAdapter> findByCodigo(List<String> codigos);
	
	public List<ProgramaAdapter> findByInstituicaoEnsinoDesativados(long idIES);
}