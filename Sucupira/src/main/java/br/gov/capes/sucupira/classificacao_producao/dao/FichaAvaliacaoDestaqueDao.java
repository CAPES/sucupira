package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;

public class FichaAvaliacaoDestaqueDao extends GenericDao {
	
	public boolean existeFichaComNome(long idFicha, String nome) {
		
		String sql = " SELECT 1 " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_AVALIACAO_DESTAQUE " +
					 " WHERE UPPER(NM_FICHA_AVALIACAO_DESTAQUE) = :nome " + 
					 " AND ID_FICHA_AVALIACAO_DESTAQUE != :idFicha ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("nome", nome.toUpperCase());
		q.setParameter("idFicha", idFicha);
		
		return q.getResultList().size() > 0;
	}
	
	public List<FichaAvaliacaoDestaque> findGeral(long idEvento, long idTipoEvento, long idFicha, boolean apenasAtivo, PaginacaoListagem paginacao){
		
		String select = " SELECT ficha.ID_FICHA_AVALIACAO_DESTAQUE, ficha.NM_FICHA_AVALIACAO_DESTAQUE, evento.ID_EVENTO_INDICACAO, " +
					 	" evento.NM_EVENTO_INDICACAO, tipoEvento.NM_TIPO_EVENTO_INDICACAO, ficha.IN_ATIVO ";
		
		String fromWhere = " FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_AVALIACAO_DESTAQUE ficha " +
					  " JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento ON ficha.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO " +
					  " JOIN PPG_CLASSIFICACAO_PRODUCAO.TIPO_EVENTO_INDICACAO tipoEvento ON tipoEvento.ID_TIPO_EVENTO_INDICACAO = evento.ID_TIPO_EVENTO_INDICACAO " +
					  " WHERE (0 = :idEvento OR evento.ID_EVENTO_INDICACAO = :idEvento) " +
					  " AND (0 = :idTipoEvento OR evento.ID_TIPO_EVENTO_INDICACAO = :idTipoEvento) " + 
					  " AND (0 = :idFicha OR ficha.ID_FICHA_AVALIACAO_DESTAQUE = :idFicha) ";
		
		if (apenasAtivo)
			fromWhere +=	" AND ficha.IN_ATIVO = 1 ";
		
		Query q = getEntityManager().createNativeQuery(select + fromWhere);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipoEvento", idTipoEvento);
		q.setParameter("idFicha", idFicha);
		
		if (paginacao != null) {
			Query count = getEntityManager().createNativeQuery("SELECT COUNT(DISTINCT ficha.ID_FICHA_AVALIACAO_DESTAQUE) " + fromWhere);
			
			count.setParameter("idEvento", idEvento);
			count.setParameter("idTipoEvento", idTipoEvento);
			count.setParameter("idFicha", idFicha);
			
			paginacao.setTotalRegistros(parseInteger(count.getSingleResult()));
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		List<Object[]> lista = q.getResultList();
		List<FichaAvaliacaoDestaque> fichas = new ArrayList<>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			FichaAvaliacaoDestaque ficha = new FichaAvaliacaoDestaque();
			
			ficha.setId(parseLong(parseLong(obj[i++])));
			ficha.setNome(parseString(obj[i++]));
			ficha.setEvento(new EventoIndicacaoDestaque(parseLong(obj[i++])));
			ficha.getEvento().setNome(parseString(obj[i++]));
			ficha.getEvento().setTipoEvento(new TipoEventoIndicacaoDestaque());
			ficha.getEvento().getTipoEvento().setNome(parseString(obj[i++]));
			ficha.setAtivo(parseBoolean(obj[i++]));
			
			fichas.add(ficha);
		}
		
		return fichas;
	}
	public List<TipoSituacaoFichaDestaquePreenchida> findBySituacoesDesbloqueio() {
		
		String sql = "SELECT ID_TP_SIT_FIC_DEST_PREENCHIDA, DS_TP_SIT_FIC_DEST_PREENCHIDA FROM PPG_CLASSIFICACAO_PRODUCAO.TP_SIT_FICHA_DEST_PREENCHIDA WHERE ID_TP_SIT_FIC_DEST_PREENCHIDA in(2, 3, 4, 5, 6, 8)";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		List<TipoSituacaoFichaDestaquePreenchida> situacoes = new ArrayList<>();
		
		for (Object[] obj : lista) {
			int i = 0;
			
			TipoSituacaoFichaDestaquePreenchida situacao = new TipoSituacaoFichaDestaquePreenchida();
			
			situacao.setId(parseLong(parseLong(obj[i++])));
			situacao.setDescricao(parseString(obj[i++]));
			
			
			situacoes.add(situacao);
		}
		
		return situacoes;

		
		}
	
	
}
