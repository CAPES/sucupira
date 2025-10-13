package br.gov.capes.sucupira.coletaonline.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;

/**
 * DAO responsável por realizar consultas referentes a situação do projeto
 * 
 * @author Jusabe Samuel
 *
 */
public class SituacaoProjetoDao extends GenericDao{
	
	/**
	 * Responsável por retornar uma {@link SituacaoProjeto} pelo nome
	 * 
	 * @param nome
	 * @return
	 */
	public SituacaoProjeto existeSituacaoByName(String nome){
		String hql = "SELECT situacao " +
				"FROM SituacaoProjeto situacao " +
				"WHERE lower(situacao.nome) = :nome ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toLowerCase());
		
		@SuppressWarnings("unchecked")
		List<SituacaoProjeto> situacoes = q.getResultList();
		
		if(situacoes.isEmpty())
			return null;
		
		return situacoes.get(0);
	}
	
	/**
	 * Responsável por retornar uma lista de {@link SituacaoProjeto} ativos
	 * 
	 * @return
	 */
	public List<SituacaoProjeto> findAllAtivosProjetado(){
		String hql = "SELECT situacao.id, situacao.nome " +
				"FROM SituacaoProjeto situacao " +
				"WHERE situacao.dataFim IS NULL ";
		
		Query q = getEntityManager().createQuery(hql);
		
		List<SituacaoProjeto> situacoes = new ArrayList<SituacaoProjeto>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			SituacaoProjeto s = new SituacaoProjeto();
			s.setId((Long)obj[0]);
			s.setNome((String)obj[1]);
			
			situacoes.add(s);
		}
		
		return situacoes;
	}
}
