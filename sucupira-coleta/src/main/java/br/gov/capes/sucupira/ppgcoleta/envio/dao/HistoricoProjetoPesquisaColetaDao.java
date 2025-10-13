package br.gov.capes.sucupira.ppgcoleta.envio.dao;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.coletaonline.dominio.HistoricoProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;

public class HistoricoProjetoPesquisaColetaDao extends GenericDao{

	/**
	 * Retorna as situações de um projeto de pesquisa
	 * @param idProjeto
	 * @param idTipo
	 * @param ordem
	 * @param limit
	 * @return
	 */
	public Map<ProjetoPesquisa, HistoricoProjetoPesquisa> findSituacaoInicial(Collection<Long> idsProjeto){
		String sql = 	" SELECT DISTINCT situacao.id_projeto_pesquisa_situacao, situacao.id_projeto_pesquisa, " +
						" tipo.ID_TIPO_SITUACAO_PROJETO, tipo.nm_TIPO_SITUACAO_PROJETO, " +
						" situacao.DT_SITUACAO, situacao.DH_ALTERACAO_SITUACAO  " +
					
						" FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO	situacao " +
						" JOIN ppg_online.TIPO_SITUACAO_PROJETO tipo ON tipo.id_TIPO_SITUACAO_PROJETO = situacao.id_TIPO_SITUACAO_PROJETO " +
						
						" WHERE tipo.ID_TIPO_SITUACAO_PROJETO = :idTipo " +
						" AND " + SQLUtil.gerarStringIn("situacao.id_projeto_pesquisa", idsProjeto) +
						" AND situacao.DT_SITUACAO = ( " +
						"	SELECT MIN(min_situacao.DT_SITUACAO) " +
						"	FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO min_situacao" +
						"	WHERE min_situacao.id_projeto_pesquisa = situacao.id_projeto_pesquisa " +
						" ) ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipo", SituacaoProjeto.EM_ANDAMENTO);
		
		Map<ProjetoPesquisa, HistoricoProjetoPesquisa> mapa = new HashMap<ProjetoPesquisa, HistoricoProjetoPesquisa>();
		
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
			
			mapa.put(h.getProjeto(), h);
		}		
		
		return mapa;
	}
	
}
