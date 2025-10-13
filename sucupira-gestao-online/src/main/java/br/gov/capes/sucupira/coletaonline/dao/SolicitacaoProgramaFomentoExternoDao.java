package br.gov.capes.sucupira.coletaonline.dao;

import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoProgramaFomentoExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;

/**
 * DAO responsável por realizar consultas referentes as solicitações do programa formento externo
 * 
 * @author Jusabe Samuel
 *
 */
public class SolicitacaoProgramaFomentoExternoDao extends GenericDao{
	
	/**
	 * Responsável por verificar se existe uma {@link SolicitacaoProgramaFomentoExterno}
	 * 
	 * @param nome
	 * @param idFinanciador
	 * @param idPrograma
	 * @return
	 */
	public boolean existeSolicitacaoProgFomento(String nome, long idFinanciador, long idPrograma){
		String hql = " SELECT pf FROM SolicitacaoProgramaFomentoExterno pf " +
				 " WHERE lower(pf.nmProgramaExterno) = :nome " +
				 " AND pf.financiador.id = :idFinanciador " +
				 " AND pf.solicitacao.usuarioSolicitacao.programaIes.programa.id = :idPrograma ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toLowerCase());
		q.setParameter("idFinanciador", idFinanciador);
		q.setParameter("idPrograma", idPrograma);
	
		List<SolicitacaoProgramaFomentoExterno> solicitacoes = q.getResultList();
		
		return !solicitacoes.isEmpty();
	}
	
	/**
	 * Responsável por retornar uma {@link SolicitacaoProgramaFomentoExterno} associada 
	 * à uma solicitação
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public SolicitacaoProgramaFomentoExterno findSolicProgFomentoByiDSolicitacao(long idSolicitacao){
		String hql = " SELECT pf FROM SolicitacaoProgramaFomentoExterno pf " +
				 " WHERE pf.solicitacao.id = :idSolicitacao ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
	
		List<SolicitacaoProgramaFomentoExterno> solicitacoes = q.getResultList();
		
		if(!solicitacoes.isEmpty())
			return solicitacoes.get(0);

		return null;
	}
	
	/**
	 * Retorna uma {@link SolicitacaoProgramaFomentoExterno} pelo nome do programa e financiador
	 * 
	 * @param nomePrograma
	 * @param idFinanciador
	 * @return
	 */
	public SolicitacaoProgramaFomentoExterno findSolicitacaoProgFomentoExistente(String nomePrograma, long idFinanciador){
		String hql =  " SELECT pf " +
					  " FROM SolicitacaoProgramaFomentoExterno pf " +
					  " JOIN pf.solicitacao solicitacao " +
					  " JOIN solicitacao.situacao situacao " +					  
					  " WHERE lower(pf.nmProgramaExterno) = :nomePrograma " +
					  " AND pf.financiador.id = :idFinanciador and situacao.status <> :status ";
	
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nomePrograma", nomePrograma.toLowerCase());
		q.setParameter("idFinanciador", idFinanciador);
		q.setParameter("status", StatusSolicitacao.RECUSADA);
	
		List<SolicitacaoProgramaFomentoExterno> solicitacoes = q.getResultList();
		
		if(solicitacoes.isEmpty())
			return null;
		
		return solicitacoes.get(0);
		
	}
}
