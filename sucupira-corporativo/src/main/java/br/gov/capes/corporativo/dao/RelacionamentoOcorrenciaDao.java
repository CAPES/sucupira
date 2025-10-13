package br.gov.capes.corporativo.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.corporativo.dominio.RelacionamentoOcorrencia;

/**
 * Responsável por realizar as consultas de relacionamento ocorrências
 * 
 * @author Thalisson Muriel
 *
 */
public class RelacionamentoOcorrenciaDao extends GenericDao{

	/**
	 * Retorna o {@link RelacionamentoOcorrencia} pelo id do relacionamento pessoa
	 * 
	 * @param idRelacionamentoPessoa
	 * @return
	 * @throws DAOException
	 */
	public RelacionamentoOcorrencia findLastByRelacionamentoPessoa(long idRelacionamentoPessoa) throws DAOException{
		String hql = "SELECT ocorrencia " +
				"FROM RelacionamentoOcorrencia ocorrencia " +
				"WHERE ocorrencia.dtFimRelacionamento IS NULL AND " +
				"ocorrencia.relacionamento.id = :idRelacionamentoPessoa";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idRelacionamentoPessoa", idRelacionamentoPessoa);
		
		List<RelacionamentoOcorrencia> lista = q.getResultList();
		
		if(lista.isEmpty())
			return null;
		
		int index = lista.size() -1;
		return lista.get(index);
	}
}
