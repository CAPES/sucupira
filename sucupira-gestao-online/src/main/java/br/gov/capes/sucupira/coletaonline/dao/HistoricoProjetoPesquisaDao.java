package br.gov.capes.sucupira.coletaonline.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;

/**
 * Dao responsável por realizar consultas em HistoricoProjetoPesquisa 
 * @author Jusabe Samuel
 *
 */
public class HistoricoProjetoPesquisaDao extends GenericDao{

	/**
	 * Retorna o histório do projeto de pesquisa de forma projetada
	 * @param idProjeto
	 * @return
	 * @throws DAOException
	 */
	public List<HistoricoProjetoPesquisa> findHistorico(long idProjeto) throws DAOException{
		return findSituacoes(idProjeto, 0, "ASC", 0);
	}
	
	/**
	 * Retorna a situação atual do projeto de pesquisa de forma projetada
	 * @param idProjeto
	 * @return
	 * @throws DAOException
	 */
	public HistoricoProjetoPesquisa findSituacaoAtual(long idProjeto) throws DAOException{
		List<HistoricoProjetoPesquisa> situacoes = findSituacoes(idProjeto, 0, "DESC", 1);
		return situacoes.isEmpty() ? null : situacoes.get(0);
	}
	
	/**
	 * Retorna a situação mais atual ou a mais antiga baseado no projeto e no tipo
	 * @param idProjeto
	 * @return
	 */
	public HistoricoProjetoPesquisa findSituacaoInicial(long idProjeto) {
		List<HistoricoProjetoPesquisa> situacoes = findSituacoes(idProjeto, SituacaoProjeto.EM_ANDAMENTO, "ASC", 1);
		return situacoes.isEmpty() ? null : situacoes.get(0);
	}
	
	/**
	 * Retorna as situações de um projeto de pesquisa
	 * @param idProjeto
	 * @param idTipo
	 * @param ordem
	 * @param limit
	 * @return
	 */
	private List<HistoricoProjetoPesquisa> findSituacoes(long idProjeto, long idTipo, String ordem, int limit){
		String sql = 	" SELECT DISTINCT situacao.id_projeto_pesquisa_situacao, situacao.id_projeto_pesquisa, " +
						" tipo.ID_TIPO_SITUACAO_PROJETO, tipo.nm_TIPO_SITUACAO_PROJETO, " +
						" situacao.DT_SITUACAO, situacao.DH_ALTERACAO_SITUACAO  " +
					
						" FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO	situacao " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipo ON tipo.id_TIPO_SITUACAO_PROJETO = situacao.id_TIPO_SITUACAO_PROJETO " +
						
						" WHERE situacao.id_projeto_pesquisa = :idProjeto ";
		
		if(idTipo > 0)
			sql += " AND tipo.ID_TIPO_SITUACAO_PROJETO = :idTipo ";
		
		sql += " ORDER BY TRUNC(situacao.DT_SITUACAO) " + ordem + ", tipo.ID_TIPO_SITUACAO_PROJETO " + ordem;
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idProjeto", idProjeto);
		if(idTipo > 0)
			q.setParameter("idTipo", idTipo);
		if(limit > 0)
			q.setMaxResults(limit);
		
		List<HistoricoProjetoPesquisa> situacoes = new ArrayList<HistoricoProjetoPesquisa>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			
			int i = 0;
			
			HistoricoProjetoPesquisa h = new HistoricoProjetoPesquisa();
			h.setProjeto(new ProjetoPesquisa());
			h.setSituacao(new SituacaoProjeto());
			
			h.setId(((BigDecimal)obj[i++]).longValue());
			h.getProjeto().setId(((BigDecimal)obj[i++]).longValue());
			h.getSituacao().setId(((BigDecimal)obj[i++]).longValue());
			h.getSituacao().setNome((String)obj[i++]);
			h.setDataSituacao((Date)obj[i++]);
			h.setDataAlteracao((Date)obj[i++]);
			
			situacoes.add(h);
		}		
		
		return situacoes;
	}
}
