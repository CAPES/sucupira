package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;

/**
 * DAO que realiza persistência dos Tipos de Participação
 * do participante externo
 * 
 * @author Jusabe Samuel
 *
 */
public class TipoParticipacaoDao extends GenericDao{
	
	/**
	 * Responsável por retornar o {@link TipoParticipacao}
	 * 
	 * @param idTipoParticipacao
	 * @return
	 */
	public TipoParticipacao findById(long idTipoParticipacao){
		
		String hql =" SELECT t.id, t.nome " +
					" FROM TipoParticipacao t " +
					"WHERE t.id = :idTipoParticipacao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipoParticipacao", idTipoParticipacao);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj : lista){						
			TipoParticipacao t = new TipoParticipacao();
			t.setId((Long)obj[0]);
			t.setNome((String)obj[1]);
			return t;
		}		
		
		return null;
	}
	
	/**
	 * Conta o numero de {@link TipoParticipacao} pelo nome
	 * 
	 * @param nome
	 * @return
	 */
	public TipoParticipacao findTipoParticipacaoByNome(String nome){
		
		String hql =" SELECT t.id " +
				" FROM TipoParticipacao t " +
				"WHERE lower(t.nome) = :nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toLowerCase());
		
		@SuppressWarnings("unchecked")
		List<Long> lista = q.getResultList();
		for(Long id : lista){						
			TipoParticipacao t = new TipoParticipacao();
			t.setId(id);			
			return t;
		}		
		return null;
	}
	
	/**
	 * Recupera todos os {@link TipoParticipacao} ativos
	 * 
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<TipoParticipacao> findAllAtivos(){
		String hql =" SELECT t FROM TipoParticipacao t " +
				" WHERE t.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		
		return q.getResultList();
	}
	
	/**
	 * Retorna todos os {@link TipoParticipacao} ativo de forma projetada
	 * 
	 * @return
	 */
	public List<TipoParticipacao> findProjetadoAllAtivos(){
		String hql =" SELECT t.id, t.nome "
				+ " FROM TipoParticipacao t "
				+ " WHERE t.dataFim IS NULL " 
				+ " AND t.id != " + TipoParticipacao.POS_DOC;
		
		Query q = getEntityManager().createQuery(hql);
		
		List<TipoParticipacao> tipos = new ArrayList<TipoParticipacao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			TipoParticipacao t = new TipoParticipacao();
			t.setId((Long)obj[0]);
			t.setNome((String)obj[1]);
			
			tipos.add(t);
		}
		
		return tipos;
	}
}
