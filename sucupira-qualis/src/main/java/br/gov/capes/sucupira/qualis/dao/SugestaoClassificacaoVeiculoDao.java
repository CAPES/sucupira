package br.gov.capes.sucupira.qualis.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.qualis.dominio.SugestaoClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * Responsável realizar as consultas que diz respeito às sugestões de classificação de veículos.
 *
 * @author Thalisson Muriel
 *
 */
public class SugestaoClassificacaoVeiculoDao extends GenericDao{
	
	private int contadorRegistros = 0;
	
	public void inicializa(){
		contadorRegistros = 0;
	}
	
	public void saveClassificacao(PersistDB obj) throws DAOException {
		setaInfoUsuario(obj);
		getSession().persist(obj);
		
		if(contadorRegistros > 0 && contadorRegistros % 100 == 0){
			getSession().flush();
			getSession().clear();
		}
		
		contadorRegistros++;
	}
	
	/**
	 * Recupera as sugestões de classificação de um consultor de acordo com o evento, área de avaliação e subtipo de produção.
	 * 
	 * @param idPessoa
	 * @param idEvento
	 * @param idArea
	 * @param idSubtipoProducao
	 * @return
	 */
	public Map<VeiculoPublicacao, SugestaoClassificacaoVeiculo> findByEventoArea(long idPessoa, long idEvento, long idArea, long idSubtipoProducao){
		String hql = "SELECT sugestao " +
				"FROM SugestaoClassificacaoVeiculo sugestao " +
				"JOIN sugestao.classificacao classificacao " +
				"JOIN sugestao.veiculo veiculo " +
				"JOIN classificacao.faseEvento faseEvento " +
				"WHERE faseEvento.area.id = :idArea " +
				"AND faseEvento.evento.id = :idEvento " +
				"AND veiculo.subtipoProducao.id = :idSubtipoProducao " +
				"AND sugestao.consultor.relacionamento.subPapel.pessoa.id = :idPessoa " +
				"ORDER BY classificacao.veiculo.titulo ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPessoa", idPessoa);
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idSubtipoProducao", idSubtipoProducao);
		
		@SuppressWarnings("unchecked")
		List<SugestaoClassificacaoVeiculo> sugestoes = q.getResultList();
		
		Map<VeiculoPublicacao, SugestaoClassificacaoVeiculo> mapaVeiculosSugestoes = new HashMap<VeiculoPublicacao, SugestaoClassificacaoVeiculo>();
		
		for(SugestaoClassificacaoVeiculo s : sugestoes){
			s.getVeiculo().setSugestao(s);
			mapaVeiculosSugestoes.put(s.getVeiculo(), s);
		}
		
		return mapaVeiculosSugestoes;
	}
	
}