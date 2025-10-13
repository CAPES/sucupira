package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacaoCalendario;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;

/**
 * Responsável realizar as consultas que diz respeito aos Períodos de Avaliação
 * 
 * @author Cristiano Gomes
 *
 */
public class PeriodoAvaliacaoDao extends GenericDao{
	
	/**
	 * Verifica se já existe um {@link PeriodoAvaliacao} já cadastrado
	 * 
	 * @param idPeriodo
	 * @param nome
	 * @param idTipoAvaliacao
	 * @return
	 */
	public boolean existePeriodoAvaliacao(long idPeriodo, String nome, long idTipoAvaliacao){
		String hql = "SELECT COUNT(periodo.id) " +
				"FROM PeriodoAvaliacao periodo " +
				"WHERE UPPER(periodo.nmPeriodoAvaliacao) = :nome " +
				"AND periodo.tipoAvaliacao.id = :idTipoAvaliacao ";
		
		if(idPeriodo > 0)
			hql += "AND periodo.id <> :idPeriodo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("nome", nome.toUpperCase());
		q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		
		if(idPeriodo > 0)
			q.setParameter("idPeriodo", idPeriodo);
		
		Long periodos = (Long)q.getSingleResult();
		
		if(periodos > 0)
			return true;
		else
			return false;
	}

	/**
	 * Responsável por recuperar todos os {@link PeriodoAvaliacao} de acordo com o 
	 * {@link TipoAvaliacao}
	 * 
	 * @param idTipoAvaliacao
	 * @return
	 */
	public List<PeriodoAvaliacao> findGeral(Long idTipoAvaliacao, PaginacaoListagem paginacao) {
		boolean whereIdTipo = (idTipoAvaliacao != null && idTipoAvaliacao > 0 ? true : false);
		
		String select = "SELECT periodo ";
		
		String where ="FROM PeriodoAvaliacao periodo " +
				"WHERE 1=1 ";
		
		if(whereIdTipo)
			where += "AND periodo.tipoAvaliacao.id = :idTipoAvaliacao ";
		
		Query q = getEntityManager().createQuery(select + where);
		
		if(whereIdTipo)
			q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		
		if(paginacao != null){
			Query count = getEntityManager().createQuery("SELECT COUNT(periodo) " + where);
			
			if(whereIdTipo)
				count.setParameter("idTipoAvaliacao", idTipoAvaliacao);
			
			paginacao.setTotalRegistros(((Long)count.getSingleResult()).intValue());
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		@SuppressWarnings("unchecked")
		List<PeriodoAvaliacao> periodos = q.getResultList();
		
		return periodos;
	}

	/**
	 * Responsável por recuperar todos os {@link CalendarioEvento} de um 
	 * {@link PeriodoAvaliacao}
	 * 
	 * @param idPeriodoAvaliacao
	 * @return
	 */
	public List<CalendarioEvento> findCalendarios(long idPeriodoAvaliacao) {
		String hql = " SELECT periodoCalendario.calendarioEvento " +
					 " FROM PeriodoAvaliacaoCalendario periodoCalendario" +
					 " WHERE periodoCalendario.periodoAvaliacao.id = :idPeriodoAvaliacao " +
					 " ORDER BY periodoCalendario.calendarioEvento.anoBase DESC ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPeriodoAvaliacao", idPeriodoAvaliacao);
		
		return q.getResultList();
	}
	
	/**
	 * Responsável por recuperar as {@link EtapaAvaliacao} que estão utilizando o 
	 * {@link PeriodoAvaliacao} informado
	 * 
	 * @param idPeriodoAvaliacao
	 * @return
	 */
	public List<EtapaAvaliacao> findEtapasByPeriodo(Long idPeriodoAvaliacao){
		String hql = " SELECT etapa " +
					 " FROM EtapaAvaliacao etapa " +
					 " WHERE etapa.dataFinal IS NULL " +
					 " AND etapa.periodoAvaliacao.id = :idPeriodoAvaliacao ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idPeriodoAvaliacao", idPeriodoAvaliacao);
		
		return q.getResultList();
	}
	
	/**
	 * Verifica se o {@link PeriodoAvaliacao} está associado a alguma {@link EtapaAvaliacao}
	 * 
	 * @param idPeriodo
	 * @return
	 */
	public boolean existeEtapaAssociada(Long idPeriodo){
		try {
			String hql = "SELECT COUNT(etapa.id) " +
					 "FROM EtapaAvaliacao etapa " +
					 "WHERE etapa.periodoAvaliacao.id = :idPeriodo";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idPeriodo", idPeriodo);
			
			Long qtdPeriodos = (Long)q.getSingleResult();
			
			return qtdPeriodos > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Método responsável por retornar os {@link PeriodoAvaliacao}
	 * 
	 * @param idTipoAvaliacao
	 * @param idTipoEtapa
	 * @param idSubtpEtapa
	 * @return
	 */
	public List<PeriodoAvaliacao> findPeriodoAvaliacao(long idTipoAvaliacao, long idTipoEtapa, long idSubtpEtapa) {
		/*
		String sql = " SELECT distinct(periodoAvaliacao.ID_PERIODO_AVALIACAO), periodoAvaliacao.NM_PERIODO_AVALIACAO " +
				" FROM PPG_AVALIACAO.TP_AVALIACAO_SUBTP_ETAPA tpAvaSubtpEtapa " +
				" JOIN PPG_AVALIACAO.TP_AVALIACAO_ETAPA tpAvaEtapa ON (tpAvaEtapa.id_tp_avaliacao = tpAvaSubtpEtapa.ID_TP_AVALIACAO " +
				" AND tpAvaEtapa.ID_TP_ETAPA = tpAvaSubtpEtapa.ID_TP_ETAPA) "  +
				" JOIN PPG_AVALIACAO.tp_avaliacao tpAvaliacao ON tpavaliacao.id_tp_avaliacao = tpAvaEtapa.id_tp_avaliacao " +
				" JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodoAvaliacao ON periodoAvaliacao.ID_TP_AVALIACAO = tpavaliacao.ID_TP_AVALIACAO " +
				" WHERE 1 = 1";
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			sql +=  " AND tpAvaSubtpEtapa.ID_TP_AVALIACAO = :idTipoAvaliacao ";
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			sql +=" AND tpAvaSubtpEtapa.ID_TP_ETAPA = :idTipoEtapa ";
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			sql += " AND tpAvaSubtpEtapa.ID_SUBTP_ETAPA = :idSubtpEtapa ";
			*/
		
		String sql = " SELECT periodoAvaliacao.ID_PERIODO_AVALIACAO, periodoAvaliacao.NM_PERIODO_AVALIACAO " +
					 " FROM PPG_AVALIACAO.PERIODO_AVALIACAO periodoAvaliacao " +
					 " WHERE 1=1 ";
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao)) {
			sql += " AND periodoAvaliacao.ID_TP_AVALIACAO = :tpAvaliacao ";
		}
		
		if( ! ValidatorUtil.isEmpty(idTipoEtapa)) {
			sql +=  " AND EXISTS (" + 
					"		SELECT 1 FROM PPG_AVALIACAO.TP_AVALIACAO_ETAPA tpAvaEtapa " + 
					"		WHERE tpAvaEtapa.ID_TP_AVALIACAO = periodoAvaliacao.ID_TP_AVALIACAO " + 
					"			AND tpAvaEtapa.ID_TP_ETAPA = :tpEtapa " + 
					"		) ";
		}
		
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa)) {
			sql += " AND EXISTS ( " +
				   "	SELECT 1 FROM PPG_AVALIACAO.TP_AVALIACAO_SUBTP_ETAPA tpAvaSubtpEtapa " +
				   "	WHERE tpAvaSubtpEtapa.ID_TP_AVALIACAO = periodoAvaliacao.ID_TP_AVALIACAO " +
				   "		AND tpAvaSubtpEtapa.ID_SUBTP_ETAPA = :subtpEtapa) ";
		}
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			q.setParameter("tpAvaliacao", idTipoAvaliacao);
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			q.setParameter("tpEtapa", idTipoEtapa);
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			q.setParameter("subtpEtapa", idSubtpEtapa);		
			
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> pa = new ArrayList<PeriodoAvaliacao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();
			periodoAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
			periodoAvaliacao.setNmPeriodoAvaliacao((String)obj[i++]);
			pa.add(periodoAvaliacao);
		}
		
		return pa;
	}
	
	/**
	 * Responsável por recuperar {@link PeriodoAvaliacaoCalendario}
	 * 
	 * @param idPeriodo
	 * @param idCalendario
	 * @return
	 */
	public PeriodoAvaliacaoCalendario findPeriodoAvaliacaoCalendario(Long idPeriodo, Long idCalendario){
		String hql = " SELECT pac " +
					 " FROM PeriodoAvaliacaoCalendario pac" +
					 " WHERE pac.periodoAvaliacao.id = :idPeriodo " +
					 " AND pac.calendarioEvento.id = :idCalendario ";
		
		Query q = getEntityManager().createQuery(hql);
		
		q.setParameter("idPeriodo", idPeriodo);
		q.setParameter("idCalendario", idCalendario);
		
		List<PeriodoAvaliacaoCalendario> result = q.getResultList();
		if(!result.isEmpty())
			return result.get(0);
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o {@link PeriodoAvaliacao} vigentes
	 * 
	 * @return
	 */
	public List<PeriodoAvaliacao> findPeriodoAvaliacaoVigentes(){
		String sql = "SELECT per_aval.ID_PERIODO_AVALIACAO,per_aval.NM_PERIODO_AVALIACAO "
				+ "FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO per_aval_cal "
				+ "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO per_aval ON per_aval.ID_PERIODO_AVALIACAO = per_aval_cal.ID_PERIODO_AVALIACAO "
				+ "JOIN PPG_GESTAO.CALENDARIO_EVENTO cal_ev ON per_aval_cal.ID_CALENDARIO_EVENTO = cal_ev.ID_CALENDARIO_EVENTO "
				+ "WHERE cal_ev.DT_FIM > TO_CHAR(SYSDATE, 'DD/MM/YYYY')";
		
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> pa = new ArrayList<PeriodoAvaliacao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();
			periodoAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
			periodoAvaliacao.setNmPeriodoAvaliacao((String)obj[i++]);
			pa.add(periodoAvaliacao);
		}
		
		return pa;
				
	}
	
	/**
	 * Método responsável por recuperar o {@link PeriodoAvaliacao} de acordo com o 
	 * {@link TipoAvaliacao}, {@link TipoEtapa} e a {@link SubtipoEtapa} passados como parâmetro
	 * 
	 * @param idTipoAvaliacao
	 * @param idTipoEtapa
	 * @param idSubtpEtapa
	 * @return
	 */
	public List<PeriodoAvaliacao> findPeriodoByTipoAvalTipoEtapaSubEtapa(long idTipoAvaliacao, long idTipoEtapa, long idSubtpEtapa) {
		String sql = "SELECT distinct(periodoAvaliacao.ID_PERIODO_AVALIACAO), "+
			       			"periodoAvaliacao.NM_PERIODO_AVALIACAO  "+
			       	 "FROM PPG_AVALIACAO.ETAPA_AVALIACAO etapaAvaliacao " +
			         "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodoAvaliacao " +
			         "	ON periodoAvaliacao.ID_PERIODO_AVALIACAO = etapaAvaliacao.ID_PERIODO_AVALIACAO "+
			       	 "WHERE 1=1 ";
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			sql +=  " AND etapaAvaliacao.ID_TP_AVALIACAO = :idTipoAvaliacao ";
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			sql +=" AND etapaAvaliacao.ID_TP_ETAPA = :idTipoEtapa ";
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			sql += " AND etapaAvaliacao.ID_SUBTP_ETAPA = :idSubtpEtapa ";
		
		sql += "ORDER BY periodoAvaliacao.NM_PERIODO_AVALIACAO";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			q.setParameter("idTipoEtapa", idTipoEtapa);
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			q.setParameter("idSubtpEtapa", idSubtpEtapa);		
			
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> pa = new ArrayList<PeriodoAvaliacao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();
			periodoAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
			periodoAvaliacao.setNmPeriodoAvaliacao((String)obj[i++]);
			pa.add(periodoAvaliacao);
		}
		
		return pa;
	}
	
	public List<PeriodoAvaliacao> findPeriodoByTipoAvalTipoEtapaSubEtapaVigente(long idTipoAvaliacao, long idTipoEtapa, long idSubtpEtapa) {
		String sql = "SELECT distinct(periodoAvaliacao.ID_PERIODO_AVALIACAO), "+
			       			"periodoAvaliacao.NM_PERIODO_AVALIACAO  "+
			       	 "FROM PPG_AVALIACAO.ETAPA_AVALIACAO etapaAvaliacao " +
			         "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodoAvaliacao " +
			         "	ON periodoAvaliacao.ID_PERIODO_AVALIACAO = etapaAvaliacao.ID_PERIODO_AVALIACAO " +
			       	 "WHERE 1=1 " +
			         "  AND etapaAvaliacao.DT_FIM > TO_CHAR(SYSDATE, 'DD/MM/YYYY') ";
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			sql +=  " AND etapaAvaliacao.ID_TP_AVALIACAO = :idTipoAvaliacao ";
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			sql +=" AND etapaAvaliacao.ID_TP_ETAPA = :idTipoEtapa ";
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			sql += " AND etapaAvaliacao.ID_SUBTP_ETAPA = :idSubtpEtapa ";
		
		sql += "ORDER BY periodoAvaliacao.NM_PERIODO_AVALIACAO";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			q.setParameter("idTipoEtapa", idTipoEtapa);
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			q.setParameter("idSubtpEtapa", idSubtpEtapa);		
			
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> pa = new ArrayList<>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();
			periodoAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
			periodoAvaliacao.setNmPeriodoAvaliacao((String)obj[i++]);
			pa.add(periodoAvaliacao);
		}
		
		return pa;
	}
	
	public List<PeriodoAvaliacao> findPeriodosByEventoClassificacao(long idEventoClassificacao) {
		String sql = "SELECT distinct(periodo.id_periodo_avaliacao), periodo.nm_periodo_avaliacao  "+
				"FROM ppg_qualis.evento_classificacao evento " +
				"JOIN ppg_gestao.calendario_evento calendario " +
				"	ON evento.id_calendario_evento = calendario.id_calendario_evento " +
				"JOIN ppg_avaliacao.periodo_aval_calendario periodoAvalCalendario " +
				"	ON calendario.id_calendario_evento = periodoAvalCalendario.id_calendario_evento " +
				"JOIN ppg_avaliacao.periodo_avaliacao periodo " +
				"	ON periodoAvalCalendario.id_periodo_avaliacao = periodo.id_periodo_avaliacao " +
				"WHERE evento.id_evento_classificacao = :idEventoClassificacao ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEventoClassificacao", idEventoClassificacao);

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();

		List<PeriodoAvaliacao> periodos = new ArrayList<PeriodoAvaliacao>();

		for(Object[] obj : lista){
			int i = 0;

			PeriodoAvaliacao periodo = new PeriodoAvaliacao();
			periodo.setId(((BigDecimal)obj[i++]).longValue());
			periodo.setNmPeriodoAvaliacao((String)obj[i++]);
			periodos.add(periodo);
		}

		return periodos;
	}

	public PeriodoAvaliacao findAvaliacaoQuadrienalAtualizada() {
		String sql = "SELECT periodo.ID_PERIODO_AVALIACAO, " +
					 "   periodo.NM_PERIODO_AVALIACAO, " +
					 "   tpAvaliacao.ID_TP_AVALIACAO, " +
					 "   tpAvaliacao.NM_TP_AVALIACAO " +
					 "FROM PPG_AVALIACAO.PERIODO_AVALIACAO periodo " +
					 "	 JOIN PPG_AVALIACAO.TP_AVALIACAO tpAvaliacao ON tpAvaliacao.ID_TP_AVALIACAO = periodo.ID_TP_AVALIACAO " +
					 "WHERE periodo.ID_TP_AVALIACAO = :idPeriodo " +
					 "ORDER BY ID_PERIODO_AVALIACAO desc ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPeriodo", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		q.setMaxResults(1);

		try {
			Object[] result = (Object[]) q.getSingleResult();
			PeriodoAvaliacao periodo = new PeriodoAvaliacao();
			periodo.setId(parseLong(result[0]));
			periodo.setNmPeriodoAvaliacao(parseString(result[1]));
			periodo.setTipoAvaliacao(new TipoAvaliacao(parseLong(result[2])));
			periodo.getTipoAvaliacao().setNmTipoAvaliacao(parseString(result[3]));
			return periodo;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera o objeto {@link PeriodoAvaliacao} relacionado ao identificador passado como parâmetro
	 * 
	 */
	public PeriodoAvaliacao findById(long idPeriodo){
		String sql = "SELECT periodo.ID_PERIODO_AVALIACAO, " +
					 "		 periodo.NM_PERIODO_AVALIACAO, " +
					 "		 tpAvaliacao.ID_TP_AVALIACAO, " +
					 "		 tpAvaliacao.NM_TP_AVALIACAO " +
					 "FROM PPG_AVALIACAO.PERIODO_AVALIACAO periodo " +
					 "	JOIN PPG_AVALIACAO.TP_AVALIACAO tpAvaliacao ON tpAvaliacao.ID_TP_AVALIACAO = periodo.ID_TP_AVALIACAO " +
					 "WHERE periodo.ID_PERIODO_AVALIACAO = :idPeriodo ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idPeriodo", idPeriodo);
		q.setMaxResults(1);
		
		try {
			Object[] result = (Object[]) q.getSingleResult();
			PeriodoAvaliacao periodo = new PeriodoAvaliacao();
			periodo.setId(parseLong(result[0]));
			periodo.setNmPeriodoAvaliacao(parseString(result[1]));
			periodo.setTipoAvaliacao(new TipoAvaliacao(parseLong(result[2])));
			periodo.getTipoAvaliacao().setNmTipoAvaliacao(parseString(result[3]));
			return periodo;
		} catch (NoResultException e) {
			return null;
		}
		
	}
	
	/**
	 * Retorna o maior ano base entre os calendário associados ao periodo de avaliação de programas
	 * 
	 * @param idPeriodo
	 * @return
	 */
	public Map<PeriodoAvaliacao, Integer> findMaxAnoBaseByPeriodoAvaliacao(long idPeriodo){
		
		String sql = " SELECT periodo.ID_PERIODO_AVALIACAO, MAX(calendario.AN_BASE) " +
					 " FROM PPG_AVALIACAO.PERIODO_AVAL_CALENDARIO periodoCalendario" +
					 "	JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = periodoCalendario.ID_PERIODO_AVALIACAO" +
					 "	JOIN PPG_GESTAO.CALENDARIO_EVENTO calendario ON calendario.ID_CALENDARIO_EVENTO = periodoCalendario.ID_CALENDARIO_EVENTO" +
					 " WHERE periodo.ID_TP_AVALIACAO = :avalPrograma ";
		
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			sql += "periodo.ID_PERIODO_AVALIACAO = :idPeriodo";
		
		sql += " GROUP BY periodo.ID_PERIODO_AVALIACAO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("avalPrograma", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		
		if (ValidatorUtil.isNotEmpty(idPeriodo))
			q.setParameter("idPeriodo",idPeriodo);
		
		Map<PeriodoAvaliacao, Integer> resultado = new HashMap<PeriodoAvaliacao, Integer>();
		List<Object[]> objs = q.getResultList();
		for (Object[] obj : objs) {
			PeriodoAvaliacao periodo = new PeriodoAvaliacao();
			periodo.setId(parseLong(obj[0]));
			resultado.put(periodo, parseInteger(obj[1]));
		}
		
		return resultado;
	}
	
	public List<PeriodoAvaliacao> findPeriodoByIdsETipoAvalTipoEtapaSubEtapa(long idTipoAvaliacao, long idTipoEtapa, long idSubtpEtapa, long[] ids) {
		String sql = "SELECT distinct(periodoAvaliacao.ID_PERIODO_AVALIACAO), "+
			       			"periodoAvaliacao.NM_PERIODO_AVALIACAO  "+
			       	 "FROM PPG_AVALIACAO.ETAPA_AVALIACAO etapaAvaliacao " +
			         "JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodoAvaliacao " +
			         "	ON periodoAvaliacao.ID_PERIODO_AVALIACAO = etapaAvaliacao.ID_PERIODO_AVALIACAO "+
			       	 "WHERE " + SQLUtil.gerarStringNotIn("periodoAvaliacao.ID_PERIODO_AVALIACAO", ids);
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			sql +=  " AND etapaAvaliacao.ID_TP_AVALIACAO = :idTipoAvaliacao ";
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			sql +=" AND etapaAvaliacao.ID_TP_ETAPA = :idTipoEtapa ";
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			sql += " AND etapaAvaliacao.ID_SUBTP_ETAPA = :idSubtpEtapa ";
		
		sql += "ORDER BY periodoAvaliacao.NM_PERIODO_AVALIACAO";
			
		Query q = getEntityManager().createNativeQuery(sql);
		
		if( ! ValidatorUtil.isEmpty(idTipoAvaliacao))
			q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			q.setParameter("idTipoEtapa", idTipoEtapa);
		if( ! ValidatorUtil.isEmpty(idSubtpEtapa))
			q.setParameter("idSubtpEtapa", idSubtpEtapa);		
			
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<PeriodoAvaliacao> pa = new ArrayList<PeriodoAvaliacao>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			PeriodoAvaliacao periodoAvaliacao = new PeriodoAvaliacao();
			periodoAvaliacao.setId(((BigDecimal)obj[i++]).longValue());
			periodoAvaliacao.setNmPeriodoAvaliacao((String)obj[i++]);
			pa.add(periodoAvaliacao);
		}
		
		return pa;
	}
	
	public PeriodoAvaliacao findUltimoPeriodoAvaliacaoProgramas() {
		String sql = "WITH maxPeriodo  " + 
				"        AS (SELECT MAX(periodo.ID_PERIODO_AVALIACAO) AS ID_PERIODO_AVALIACAO " + 
				"			FROM PPG_AVALIACAO.PERIODO_AVALIACAO periodo   " + 
				"			WHERE periodo.ID_TP_AVALIACAO = :idTipoAvaliacao) " + 
				"    SELECT maxPeriodo.ID_PERIODO_AVALIACAO, " + 
				"            p.NM_PERIODO_AVALIACAO " + 
				"    FROM maxPeriodo  " + 
				"    JOIN PPG_AVALIACAO.PERIODO_AVALIACAO p " +
				" ON p.ID_PERIODO_AVALIACAO = maxPeriodo.ID_PERIODO_AVALIACAO ";

		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idTipoAvaliacao", TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);

		Object[] result = (Object[]) q.getSingleResult();
		PeriodoAvaliacao periodo = new PeriodoAvaliacao();
		periodo.setId(parseLong(result[0]));
		periodo.setNmPeriodoAvaliacao(parseString(result[1]));

		return periodo;

	}
	
}
