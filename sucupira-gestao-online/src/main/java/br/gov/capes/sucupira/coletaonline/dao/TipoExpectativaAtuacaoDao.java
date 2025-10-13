package br.gov.capes.sucupira.coletaonline.dao;

import java.util.List;

import javax.inject.Named;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoExpectativaAtuacao;

/**
 * DAO responsável por realizar consultas no que diz respeito ao tipo de expectativa da atuação
 * 
 * @author Rafael Santos
 *
 */
@Named
public class TipoExpectativaAtuacaoDao extends GenericDao {
	
	/**
	 * Responsável por verificar se existe uma expectativa de atuação ativa pelo nome
	 * 
	 * @param nmExpectativaAtuacao
	 * @return
	 */
	public boolean existeExpectativaAtuacaoAtivaByName(String nmExpectativaAtuacao){
		String hql = "SELECT expectativa " +
				"FROM TipoExpectativaAtuacao expectativa " +
				"WHERE lower(expectativa.nmExpectativaAtuacao) = :nmExpectativaAtuacao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nmExpectativaAtuacao", nmExpectativaAtuacao.toLowerCase());
		@SuppressWarnings("unchecked")
		List<TipoExpectativaAtuacao> expectativasAtuacoes = q.getResultList();
		return !expectativasAtuacoes.isEmpty();
	}
	
	/**
	 * Retorna todos os {@link TipoExpectativaAtuacao} ativos
	 * 
	 * @return
	 */
	public List<TipoExpectativaAtuacao> findAllAtivos(){
		String hql = " SELECT tp FROM TipoExpectativaAtuacao tp " +
					 " WHERE tp.dhFim IS NULL "  ;
		Query q = getEntityManager().createQuery(hql);
		return q.getResultList();
	}
}