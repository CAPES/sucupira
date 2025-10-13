package br.gov.capes.sucupira.indicadores.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoFaseEventoGlosaArea;

/**
 * Dao responsável pelas consultas referentes aos eventos 
 * 
 * @author Rafael Amorim / Alysson Lima
 *
 */
public class EventoGlosaDao extends GenericDao {
	
	public List<EventoGlosa> findGeral(String nome, Date dtInicial, Date dtFinal, Integer ano, boolean soVigente, List<Long> idsAreaAvaliacao, List<Long> idsTiposSituacao){
		
		String sql = " SELECT DISTINCT(eveGlos.ID_evento_GLOSA), eveGlos.nm_evento_glosa, eveGlos.ds_evento_glosa, eveGlos.dt_inicio_evento_glosa, eveGlos.dt_fim_evento_glosa " +
					 " FROM PPG_PAINEL_INDICADORES.evento_GLOSA eveGlos " +
					 " INNER JOIN ppg_painel_indicadores.fase_evento_glosa_area fase ON fase.id_evento_glosa = eveGlos.ID_evento_GLOSA " +
					 " INNER JOIN PPG_PAINEL_INDICADORES.situacao_fase_even_glosa_ar sit ON fase.ID_FASE_EVENTO_GLOSA_AREA = sit.ID_FASE_EVENTO_GLOSA_AREA" +
					 " INNER JOIN ppg_painel_indicadores.ano_evento_glosa ano ON ano.id_evento_glosa = eveGlos.ID_evento_GLOSA " +
					 " WHERE 1=1 ";
							
		if (!ValidatorUtil.isEmpty(nome))
			sql += " AND  UPPER(eveGlos.nm_evento_glosa) LIKE :nome ";
		
		if (!ValidatorUtil.isEmpty(dtInicial) && !ValidatorUtil.isEmpty(dtFinal))
			sql += " AND ((eveGlos.dt_inicio_evento_glosa <= :dtInicial AND eveGlos.dt_fim_evento_glosa >= :dtInicial) " +
				   " OR (eveGlos.dt_inicio_evento_glosa <= :dtFinal AND eveGlos.dt_fim_evento_glosa >= :dtInicial)) ";
		
		if(soVigente)
			sql += " AND eveGlos.dt_inicio_evento_glosa <= :hoje AND eveGlos.dt_fim_evento_glosa >= :hoje ";
		
		if(ValidatorUtil.isNotEmpty(idsAreaAvaliacao))
			sql+= " AND " + SQLUtil.gerarStringIn("fase.id_area_avaliacao", idsAreaAvaliacao);
		
		if(ValidatorUtil.isNotEmpty(idsTiposSituacao))
			sql+= " AND " + SQLUtil.gerarStringIn("sit.ID_TIPO_SIT_FASE_EVEN_GLOSA_AR", idsTiposSituacao);
		
		if(ValidatorUtil.isNotEmpty(ano))
			sql += " AND ano.an_evento_glosa = :ano ";
		
		Query q = getEntityManager().createNativeQuery(sql);
						
		if (!ValidatorUtil.isEmpty(nome))
			q.setParameter("nome", "%"+nome.toUpperCase()+"%");
		
		if (!ValidatorUtil.isEmpty(dtInicial) && !ValidatorUtil.isEmpty(dtFinal)){
			q.setParameter("dtInicial", dtInicial);
			q.setParameter("dtFinal", dtFinal);
		}
		
		if (soVigente)
			q.setParameter("hoje", new Date(), TemporalType.DATE);
		
		if(ValidatorUtil.isNotEmpty(ano))
			q.setParameter("ano", ano);
		
		List<Object[]> lista = q.getResultList();
		List<EventoGlosa> eventos = new ArrayList<EventoGlosa>();
		
		for (Object[] obj : lista){
			
			int i = 0;
			EventoGlosa c = new EventoGlosa();
			
			c.setId(((BigDecimal)obj[i++]).longValue());
			c.setNome((String) obj[i++]);
			c.setDescricao((String) obj[i++]);
			c.setDataInicial(parseDate(obj[i++]));
			c.setDataFinal(parseDate(obj[i++]));			
			
			eventos.add(c);
			
		}
		
		return eventos;
		
	}
	
	/**
	 * Verifica se existe Evento com o mesmo Evento do coleta no período indicado
	 * @param e
	 * @return
	 */
	public boolean existeEventoGlosaByAnoPeriodo(EventoGlosa e, List<Integer> anos){

		String sql = " SELECT evento.ID_evento_GLOSA " +
					 " FROM PPG_PAINEL_INDICADORES.evento_GLOSA evento" +
					 " JOIN PPG_PAINEL_INDICADORES.ano_evento_glosa ano ON ano.id_evento_glosa = evento.id_evento_glosa " +
					 " WHERE 1=1 " +					
					 " AND ((evento.dt_inicio_evento_glosa <= :dtInicio AND evento.dt_fim_evento_glosa >= :dtInicio) " +
					 " OR (evento.dt_inicio_evento_glosa <= :dtFim AND evento.dt_fim_evento_glosa >= :dtInicio)) " +
					 " AND " + SQLUtil.gerarStringIn("ano.an_evento_glosa", anos);
		
		if (e.getId() > 0)
			sql += " AND evento.ID_evento_GLOSA != :ideventoGlosa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		
		q.setParameter("dtInicio", e.getDataInicial());
		q.setParameter("dtFim", e.getDataFinal());
		
		if (e.getId() > 0)
			q.setParameter("ideventoGlosa", e.getId());
		
		return !q.getResultList().isEmpty();
		
	}
	
	/**
	 * Verifica se existe calendário com o mesmo calendário do coleta no período indicado
	 * @param e
	 * @return
	 */
	public boolean existeEventoGlosaByNome(EventoGlosa e){
		
		String sql = " SELECT ID_evento_GLOSA " +
					 " FROM PPG_PAINEL_INDICADORES.evento_GLOSA " +
					 " WHERE 1=1 " +
					 " AND UPPER(nm_evento_glosa) LIKE :nome ";
		
		if (e.getId() > 0)
			sql += " AND ID_evento_GLOSA != :ideventoGlosa ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("nome", e.getDescricao().toUpperCase());
		
		if (e.getId() > 0)
			q.setParameter("ideventoGlosa", e.getId());
		
		return !q.getResultList().isEmpty();
		
	}
	
	public Map<Long, Long> findEventoGlosaByProducao(List<Long> idsProducoes){
		
		String sql = " SELECT distinct producao.ID_ADD_PRODUCAO_INTELECTUAL, eveGlosa.ID_evento_GLOSA FROM PPG_PAINEL_INDICADORES.evento_GLOSA eveGlosa " +
					 " JOIN PPG_GESTAO.evento_EVENTO calColeta ON eveGlosa.ID_evento_COLETA = calColeta.ID_evento_EVENTO " +
					 " JOIN PPG_COLETA.ADD_FOTO_PROGRAMA_IES foto ON foto.ID_evento_EVENTO = calColeta.ID_evento_EVENTO " +
					 " JOIN PPG_COLETA.ADD_PRODUCAO_INTELECTUAL producao ON producao.ID_ADD_FOTO_PROGRAMA_IES = foto.ID_ADD_FOTO_PROGRAMA_IES " +
					 " WHERE "  + SQLUtil.gerarStringIn("producao.ID_ADD_PRODUCAO_INTELECTUAL", idsProducoes) ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		List<Object[]> lista = q.getResultList();
		Map<Long, Long> mapa = new HashMap<Long, Long>();
		
		for (Object[] obj : lista){
			
			mapa.put(((BigDecimal) obj[0]).longValue(), ((BigDecimal) obj[1]).longValue());
			
		}
		
		return mapa;
		
	}
	
	public boolean existeHistoricoByEvento(Long idEvento){
		
		String sql = " SELECT ID_HISTORICO_GLOSA_PRODUCAO " + 
					 " FROM PPG_PAINEL_INDICADORES.HISTORICO_GLOSA_PRODUCAO " +
					 " WHERE ID_evento_GLOSA = :idEvento ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		
		return !q.getResultList().isEmpty();
		
	}
	
	public boolean eventoLiberadoCoordenador(Long idEvento){		
		String sql = 
				" SELECT FASE.ID_FASE_EVENTO_GLOSA_AREA " +
				" FROM PPG_PAINEL_INDICADORES.fase_evento_glosa_area fase " +
				" JOIN PPG_PAINEL_INDICADORES.situacao_fase_even_glosa_ar sit ON SIT.ID_FASE_EVENTO_GLOSA_AREA = FASE.ID_FASE_EVENTO_GLOSA_AREA " +
				" WHERE FASE.ID_EVENTO_GLOSA = :idEvento " +
				" AND SIT.ID_TIPO_SIT_FASE_EVEN_GLOSA_AR != :idTipo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEvento", idEvento);
		q.setParameter("idTipo", TipoSituacaoFaseEventoGlosaArea.ABERTO);
		
		return !q.getResultList().isEmpty();
		
	}
	
	
	
	/**
	 * Responsável por recuperar todos os eventos de glosa ativos.
	 * 
	 * @return
	 */
	public List<EventoGlosa> findEventosAtivos(){
		String hql = "SELECT evento " +
				 "FROM EventoGlosa evento " +
				 "WHERE 1=1 " +
				 "ORDER BY evento.nome";
		
		Query q = getEntityManager().createQuery(hql);
		
		@SuppressWarnings("unchecked")
		List<EventoGlosa> eventos = q.getResultList();
		
		return eventos;
	}
	
}