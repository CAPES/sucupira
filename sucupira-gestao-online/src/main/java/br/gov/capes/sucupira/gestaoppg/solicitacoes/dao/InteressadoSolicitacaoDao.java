package br.gov.capes.sucupira.gestaoppg.solicitacoes.dao;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;

/**
 * Realiza as consultas que diz respeito aos interessados nas solicitações
 * 
 * @author Mário Melo
 *
 */
public class InteressadoSolicitacaoDao extends GenericDao {
	
	/**
	 * Método responsável por recuperar os usuários interessados em solicitação
	 * 
	 * 
	 * @param idSolicitacao
	 * @return
	 */
	public Collection<InteressadoSolicitacao> findInteressados(long idSolicitacao, long idTipoSolicitante){
		String hql = "SELECT DISTINCT(interessado), email.dsCorreioEletronico " +
				"FROM InteressadoSolicitacao interessado, " +
				"CorreioEletronico email " +
				"INNER JOIN interessado.solicitacao solicitacao " +
				"INNER JOIN interessado.relacionamento relacionamento " +				
				"INNER JOIN relacionamento.subPapel papel " +
				"INNER JOIN papel.tipoPapel tipoPapel " +
				"INNER JOIN papel.pessoa pessoa " +
				"INNER JOIN email.pessoa pessoaEmail " +
				"WHERE pessoaEmail.id = pessoa.id AND " +
				"solicitacao.id = :idSolicitacao AND " +
				"email.inPrincipalFinalidade = 'S' " +
				" AND tipoPapel.id = :idTipoSolicitante " +
				" AND pessoa.id = pessoaEmail.id  " +
				"ORDER BY interessado.dataSolicitacao DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		q.setParameter("idTipoSolicitante", idTipoSolicitante);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<InteressadoSolicitacao> interessados = new ArrayList<InteressadoSolicitacao>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[])lista.get(i);
			
			InteressadoSolicitacao h = (InteressadoSolicitacao)obj[0];
			h.setEmail((String)obj[1]);
			if( ! interessados.contains(h)) {
				interessados.add(h);
			}
			
		}
		
		return interessados;
	}
	
	/**
	 * Verifica se existe usário interessado
	 * 
	 * @param idSolicitacao
	 * @param idUsuarioInteressado
	 * @return
	 */
	public boolean existeInteressado(long idSolicitacao, long idUsuarioInteressado){
		String hql = 	" SELECT  i " +
						" FROM InteressadoSolicitacao i " +
						" JOIN i.solicitacao sol " +
						" WHERE sol.id = :idSolicitacao " +
						" AND ( i.relacionamento.id = :idUsuarioInteressado ) ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSolicitacao", idSolicitacao);
		q.setParameter("idUsuarioInteressado", idUsuarioInteressado);
		
		List<InteressadoSolicitacao> lista = q.getResultList();
		
		return !lista.isEmpty();
	}

}
