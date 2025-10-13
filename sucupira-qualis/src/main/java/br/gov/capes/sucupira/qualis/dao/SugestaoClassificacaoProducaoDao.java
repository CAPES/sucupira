package br.gov.capes.sucupira.qualis.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoProducao;

/**
 * Responsável realizar as consultas que diz respeito às sugestões de classificação de produções.
 *
 * @author Igor Linnik
 *
 */
public class SugestaoClassificacaoProducaoDao extends GenericDao{
	
	/**
	 * Recupera as sugestões de classificação de um consultor de acordo com o evento, área de avaliação e subtipo de produção.
	 * 
	 * @param idPessoa
	 * @param idEvento
	 * @param idArea
	 * @param idSubtipoProducao
	 * @return
	 */
	public Map<AddProducao, SugestaoClassificacaoProducao> findByEventoArea(long idPessoa, long idEvento, long idArea, long idSubtipoProducao){
		String hql = "SELECT sugestao " +
				"FROM SugestaoClassificacaoProducao sugestao " +
				"JOIN sugestao.classificacao classificacao " +
				"JOIN sugestao.producao producao " +
				"JOIN classificacao.faseEvento faseEvento " +
				"WHERE faseEvento.area.id = :idArea " +
				"AND faseEvento.evento.id = :idEvento " +
				"AND producao.idSubtipoProducao = :idSubtipoProducao " +
				"AND sugestao.consultor.relacionamento.subPapel.pessoa.id = :idPessoa " +
				"ORDER BY classificacao.producao.nome, producao.subtipoProducao ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		@SuppressWarnings("unchecked")
		List<SugestaoClassificacaoProducao> sugestoes = q.getResultList();
		
		Map<AddProducao, SugestaoClassificacaoProducao> mapaVeiculosSugestoes = new HashMap<AddProducao, SugestaoClassificacaoProducao>();
		
		for(SugestaoClassificacaoProducao s : sugestoes){
			s.getProducao().setTransientsQualis(new HashMap<String,Object>());
			s.getProducao().getTransientsQualis().put("sugestao", s);
			mapaVeiculosSugestoes.put(s.getProducao(), s);
		}
		
		return mapaVeiculosSugestoes;
	}
	
}