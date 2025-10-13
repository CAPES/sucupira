package br.gov.capes.comum.ppg_gestao.adapter.dao;

import java.util.List;
import java.util.Map;

import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public interface IProReitorDao extends IAdapterDao{
	
	public Long findIdRelacionamentoByPessoa(long idPessoa, long idIes);


	public List<InstituicaoEnsino> findInstituicoes(long idPessoa);

	public Map<Long, Boolean> findMantenedora(List<InstituicaoEnsino> instituicoes);

	boolean isProReitorPrincipalByProgramaAndPessoa(long idPrograma, long idPessoa);
	
}
