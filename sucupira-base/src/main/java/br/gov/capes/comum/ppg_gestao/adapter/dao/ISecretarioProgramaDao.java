package br.gov.capes.comum.ppg_gestao.adapter.dao;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.comum.adapter.interfaces.IAdapterDao;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SecretarioProgramaAdapter;

public interface ISecretarioProgramaDao extends IAdapterDao{
	
	public SecretarioProgramaAdapter findSecretarioProgramaByPessoa(long idPessoa) throws DAOException;
	
	public SecretarioProgramaAdapter findSecretarioProgramaByProgramaIes(long idPrograma, long idIes, Long idPessoa) throws DAOException;
	
	boolean isPrincipalByProgramaAndPessoa(long idPrograma, long idPessoa);
}