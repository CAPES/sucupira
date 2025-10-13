package br.gov.capes.sucupira.avaliacao.dao;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.NoResultException;
import javax.persistence.Query;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;

/**
 * DAO responsável por realizar consultas que envolvem as etapas de avaliações
 * 
 * @author Anelisa Diógenes
 *
 */
public class EtapaAvaliacaoDao extends GenericDao{
	
	/**
	 * Responsável por verificar se o nome da {@link EtapaAvaliacao} passada
	 * como parâmetro está cadastrada na base de dados
	 * 
	 * @param idEtapa
	 * @param nomeEtapa
	 * @return
	 */
	public boolean existeEtapa(long idEtapa, String nomeEtapa){
		try {
			String hql = "SELECT COUNT(etapa.id) " + 
					"FROM EtapaAvaliacao etapa " +
					"WHERE " + SQLUtil.gerarLikeSemAcentos("etapa.nmEtapaAvaliacao", ":nomeEtapa") + " ";
			
			if(idEtapa > 0)
				hql += " AND etapa.id != :idEtapa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("nomeEtapa", nomeEtapa.toUpperCase());
			
			if(idEtapa > 0)
				q.setParameter("idEtapa", idEtapa);
				
			Long qtdEtapas = (Long)q.getSingleResult();
			
			return qtdEtapas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	/**
	 * Verifica se a {@link EtapaAvaliacao} está associada a alguma {@link FichaAvaliacao}
	 * 
	 * @param idEtapa
	 * @return
	 */
	public boolean existeFichaAssociada(Long idEtapa){
		try {
			String hql = "SELECT COUNT(ficha.id) " +
					 "FROM FichaAvaliacao ficha " +
					 "WHERE ficha.etapa.id = :idEtapa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEtapa", idEtapa);
			
			Long qtdFichas = (Long)q.getSingleResult();
			
			return qtdFichas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
	
	public boolean existeContextoAssociado(Long idEtapa){
		try {
			String hql = "SELECT COUNT(contexto.id) " +
					 "FROM ContextoAvaliacao contexto " +
					 "WHERE contexto.etapaAvaliacao.id = :idEtapa";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idEtapa", idEtapa);
			
			Long qtdFichas = (Long)q.getSingleResult();
			
			return qtdFichas > 0;
		} catch (NoResultException e) {
			return false;
		}		
	}
	
	/**
	 * Método responsável por realizar a consulta geral das {@link EtapaAvaliacao}
	 * 
	 * @param idPeridoAvaliacao
	 * @param nome
	 * @param dataInicio
	 * @param dataFim
	 * @param idTipoEtapa
	 * @param idSubtipo
	 * @param paginacao
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public List<EtapaAvaliacao> findGeral (Long idPeridoAvaliacao, String nome, Date dataInicio, Date dataFim,
			Long idTipoEtapa, Long idSubtipo, Long idTpAvaliacao, PaginacaoListagem paginacao) throws IOException, SQLException{
		
		String select = " SELECT tpAvaliacao.ID_TP_AVALIACAO, tpAvaliacao.NM_TP_AVALIACAO, periodoAva.ID_PERIODO_AVALIACAO, periodoAva.NM_PERIODO_AVALIACAO, tpEtapa.ID_TP_ETAPA, tpEtapa.nm_tp_etapa, " +
				" subtpEtapa.ID_SUBTP_ETAPA, subtpEtapa.NM_SUBTP_ETAPA, etapaAva.NM_ETAPA_AVALIACAO, etapaAva.DS_ETAPA_AVALIACAO, etapaAva.DT_INICIO, etapaAva.DT_FIM, " +
				" etapaAva.IN_NOTA_ASSOCIADA, etapaAva.ID_ETAPA_AVALIACAO " ;
		
		String sql = " FROM PPG_AVALIACAO.etapa_avaliacao etapaAva " +
				" JOIN PPG_AVALIACAO.TP_ETAPA tpEtapa ON tpetapa.id_tp_etapa = etapaava.id_tp_etapa " +
				" JOIN PPG_AVALIACAO.SUBTP_ETAPA subtpEtapa ON subtpEtapa.ID_SUBTP_ETAPA = etapaava.ID_SUBTP_ETAPA " +
				" JOIN PPG_AVALIACAO.tp_avaliacao tpAvaliacao ON tpAvaliacao.id_tp_avaliacao = etapaava.id_tp_avaliacao " +
				" JOIN PPG_AVALIACAO.periodo_avaliacao periodoAva ON periodoAva.ID_PERIODO_AVALIACAO = etapaava.id_periodo_avaliacao " +
				" WHERE 1 = 1 ";
		
		if (ValidatorUtil.isNotEmpty(idTpAvaliacao))
			sql += " AND periodoAva.ID_TP_AVALIACAO = :idTpAvaliacao ";
		
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			sql +=" AND etapaAva.ID_TP_ETAPA = :idTipoEtapa ";
		
		if( ! ValidatorUtil.isEmpty(idSubtipo))
			sql += " AND etapaAva.ID_SUBTP_ETAPA = :idSubtipo ";
		
		if( ! ValidatorUtil.isEmpty(idPeridoAvaliacao))
			sql +=" AND etapaAva.ID_PERIODO_AVALIACAO = :idPeridoAvaliacao ";
		
		if( ! ValidatorUtil.isEmpty(nome))
			sql +=" AND " + SQLUtil.gerarLikeSemAcentos("etapaAva.NM_ETAPA_AVALIACAO", ":nome") + " ";
		
		if( ! ValidatorUtil.isEmpty(dataInicio) &&  ! ValidatorUtil.isEmpty(dataFim)){
			sql += " AND ( (etapaAva.DT_INICIO BETWEEN :dataInicio AND :dataFim) AND (etapaAva.DT_FIM BETWEEN :dataInicio AND :dataFim) )" ;
		} else if( ! ValidatorUtil.isEmpty(dataInicio)){
			sql += " AND (etapaAva.DT_INICIO >= :dataInicio) ";
		} else if( ! ValidatorUtil.isEmpty(dataFim)){
			sql += "AND (etapaAva.DT_FIM <= :dataFim) ";
		}
		
		sql += " ORDER BY etapaAva.NM_ETAPA_AVALIACAO";
		
		Query q = getEntityManager().createNativeQuery(select + sql);
		
		if (ValidatorUtil.isNotEmpty(idTpAvaliacao))
			q.setParameter("idTpAvaliacao", idTpAvaliacao);
		
		if( ! ValidatorUtil.isEmpty(idTipoEtapa))
			q.setParameter("idTipoEtapa", idTipoEtapa);
		
		if( ! ValidatorUtil.isEmpty(idSubtipo))
			q.setParameter("idSubtipo", idSubtipo);
		
		if( ! ValidatorUtil.isEmpty(idPeridoAvaliacao))
			q.setParameter("idPeridoAvaliacao", idPeridoAvaliacao);
		
		if( ! ValidatorUtil.isEmpty(nome))
			q.setParameter("nome", "%" + nome.toUpperCase() + "%");	
		
		if( ! ValidatorUtil.isEmpty(dataInicio) &&  ! ValidatorUtil.isEmpty(dataFim)){
			q.setParameter("dataInicio", dataInicio);
			q.setParameter("dataFim", dataFim);
		} else if( ! ValidatorUtil.isEmpty(dataInicio)){
			q.setParameter("dataInicio", dataInicio);
		} else if( ! ValidatorUtil.isEmpty(dataFim)){
			q.setParameter("dataFim", dataFim);
		}
		
		if(paginacao != null){
			
			Query count = getEntityManager().createNativeQuery("SELECT count(distinct etapaAva.ID_ETAPA_AVALIACAO) " + sql);
			
			if (ValidatorUtil.isNotEmpty(idTpAvaliacao))
				count.setParameter("idTpAvaliacao", idTpAvaliacao);
			
			if( ! ValidatorUtil.isEmpty(idTipoEtapa))
				count.setParameter("idTipoEtapa", idTipoEtapa);
			
			if( ! ValidatorUtil.isEmpty(idSubtipo))
				count.setParameter("idSubtipo", idSubtipo);
			
			if( ! ValidatorUtil.isEmpty(idPeridoAvaliacao))
				count.setParameter("idPeridoAvaliacao", idPeridoAvaliacao);
			
			if( ! ValidatorUtil.isEmpty(nome))
				count.setParameter("nome", "%" + nome.toUpperCase() + "%");	
			
			if( ! ValidatorUtil.isEmpty(dataInicio) &&  ! ValidatorUtil.isEmpty(dataFim)){
				count.setParameter("dataInicio", dataInicio);
				count.setParameter("dataFim", dataFim);
			} else if( ! ValidatorUtil.isEmpty(dataInicio)){
				count.setParameter("dataInicio", dataInicio);
			} else if( ! ValidatorUtil.isEmpty(dataFim)){
				count.setParameter("dataFim", dataFim);
			}
			
			Long quant = ((BigDecimal) count.getSingleResult()).longValue();
			paginacao.setTotalRegistros(Integer.parseInt(""+quant));
			
			
			q.setFirstResult(paginacao.getFirstResult());
			q.setMaxResults(paginacao.getMaxResult());
		}
		
		ArrayList<EtapaAvaliacao> etapaAvaliacao = new ArrayList<EtapaAvaliacao>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		for(Object[] obj: lista){
			int i = 0;
			EtapaAvaliacao ea = new EtapaAvaliacao();
			ea.getTipoAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			ea.getTipoAvaliacao().setNmTipoAvaliacao((String)obj[i++]);
			ea.getPeriodoAvaliacao().setId(((BigDecimal)obj[i++]).longValue());
			ea.getPeriodoAvaliacao().setNmPeriodoAvaliacao((String)obj[i++]);
			ea.getTipoEtapa().setId(((BigDecimal)obj[i++]).longValue());
			ea.getTipoEtapa().setNmTipoEtapa((String)obj[i++]);
			ea.getSubtipoEtapa().setId(((BigDecimal)obj[i++]).longValue());
			ea.getSubtipoEtapa().setNmSubtipoEtapa((String)obj[i++]);
			ea.setNmEtapaAvaliacao((String)obj[i++]);
			ea.setDescricao(parseString(obj[i++]));
			ea.setDataInicial((Date) obj[i++]);
			ea.setDataFinal((Date) obj[i++]);
			Long numero = (((BigDecimal)obj[i++]).longValue());
			if(numero > 0)
				ea.setNotaAssociada(true);
			else
				ea.setNotaAssociada(false);
			ea.setId(((BigDecimal)obj[i++]).longValue());

			etapaAvaliacao.add(ea);
			
		}
		
		return etapaAvaliacao;
	}
	
	/**
	 * Responsável por recuperar as {@link EtapaAvaliacao} de acordo com o {@link TipoAvaliacao} 
	 * e o {@link PeriodoAvaliacao}
	 * 
	 * @param idTipoAvaliacao
	 * @param idPeriodoAvaliacao
	 * @return
	 */
	public List<EtapaAvaliacao> findByTipoPeriodo(long idTipoAvaliacao, long idPeriodoAvaliacao){
		String hql = "SELECT etapa " +
				"FROM EtapaAvaliacao etapa " +
				"WHERE etapa.tipoAvaliacao.id = :idTipoAvaliacao " +
				"AND etapa.periodoAvaliacao.id = :idPeriodoAvaliacao " +
				"ORDER BY etapa.nmEtapaAvaliacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		q.setParameter("idPeriodoAvaliacao", idPeriodoAvaliacao);
		
		@SuppressWarnings("unchecked")
		List<EtapaAvaliacao> etapas = q.getResultList();
		
		return etapas;
	}
	
	/**
	 * Responsável por recuperar as {@link EtapaAvaliacao} de acordo com o {@link TipoAvaliacao},
	 * {@link PeriodoAvaliacao} e o {@link TipoEtapa}
	 * 
	 * @param idTipoAvaliacao
	 * @param idPeriodoAvaliacao
	 * @param idTipoEtapa
	 * @return
	 */
	public List<EtapaAvaliacao> findByTipoAvaliacaoPeriodoTipoEtapa(long idTipoAvaliacao, long idPeriodoAvaliacao, long idTipoEtapa){
		String hql = "SELECT etapa.id, etapa.nmEtapaAvaliacao " +
				"FROM EtapaAvaliacao etapa " +
				"WHERE etapa.tipoAvaliacao.id = :idTipoAvaliacao " +
				"AND etapa.periodoAvaliacao.id = :idPeriodoAvaliacao " +
				"AND etapa.tipoEtapa.id = :idTipoEtapa " +
				"ORDER BY etapa.nmEtapaAvaliacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		q.setParameter("idPeriodoAvaliacao", idPeriodoAvaliacao);
		q.setParameter("idTipoEtapa", idTipoEtapa);
		
		@SuppressWarnings("unchecked")
		List<Object[]> result = q.getResultList();
		
		List<EtapaAvaliacao> etapas = new ArrayList<EtapaAvaliacao>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			EtapaAvaliacao e = new EtapaAvaliacao();
			e.setId((Long)obj[i++]);
			e.setNmEtapaAvaliacao((String)obj[i++]);
			
			if (!etapas.contains(e))
				etapas.add(e);
		}
		
		
		return etapas;
	}
	
	/**
	 * Responsável por recuperar as {@link EtapaAvaliacao} de acordo com o id da Etapa
	 * 
	 * @param idEtapa
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 */
	public EtapaAvaliacao findEtapaByIdEtapa (Long idEtapa) {
		String sql = "SELECT etapa.ID_ETAPA_AVALIACAO, " +
					" etapa.NM_ETAPA_AVALIACAO, " +
					" etapa.DS_ETAPA_AVALIACAO, " +
					" tpEtapa.ID_TP_ETAPA, " +
					" tpEtapa.NM_TP_ETAPA, " +
					" periodo.ID_PERIODO_AVALIACAO, " +
					" periodo.NM_PERIODO_AVALIACAO, " +
					" tpAval.ID_TP_AVALIACAO, " +
					" tpAval.NM_TP_AVALIACAO, " +
					" subtp.id_subtp_etapa, " +
					" subtp.nm_subtp_etapa " +
					"FROM PPG_AVALIACAO.ETAPA_AVALIACAO etapa " +
					" INNER JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo ON periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
					" INNER JOIN PPG_AVALIACAO.TP_AVALIACAO tpAval ON tpAval.ID_TP_AVALIACAO = etapa.ID_TP_AVALIACAO " +
					" INNER JOIN PPG_AVALIACAO.TP_ETAPA tpEtapa ON tpEtapa.ID_TP_ETAPA = etapa.ID_TP_ETAPA " +
					" INNER JOIN PPG_AVALIACAO.SUBTP_ETAPA subtp ON subtp.id_subtp_etapa = etapa.id_subtp_etapa " +
					"WHERE etapa.ID_ETAPA_AVALIACAO = :idEtapa";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idEtapa", idEtapa);
		
		q.setMaxResults(1);
		
		try {
			Object[] result = (Object[]) q.getSingleResult();
			
			int i = 0;
			
			EtapaAvaliacao etapa = new EtapaAvaliacao();
			etapa.setTipoEtapa(new TipoEtapa());
			etapa.setPeriodoAvaliacao(new PeriodoAvaliacao());
			etapa.getPeriodoAvaliacao().setTipoAvaliacao(new TipoAvaliacao());
			etapa.setId(((BigDecimal)result[i++]).longValue());
			etapa.setNmEtapaAvaliacao((String) result[i++]);
			etapa.setDescricao(parseString(result[i++]));
			etapa.getTipoEtapa().setId(((BigDecimal)result[i++]).longValue());
			etapa.getTipoEtapa().setNmTipoEtapa((String) result[i++]);
			etapa.getPeriodoAvaliacao().setId(((BigDecimal)result[i++]).longValue());
			etapa.getPeriodoAvaliacao().setNmPeriodoAvaliacao((String) result[i++]);
			etapa.getTipoAvaliacao().setId(((BigDecimal)result[i++]).longValue());
			etapa.getTipoAvaliacao().setNmTipoAvaliacao((String) result[i++]);
			etapa.setSubtipoEtapa(new SubtipoEtapa());
			etapa.getSubtipoEtapa().setId(((BigDecimal)result[i++]).longValue());
			etapa.getSubtipoEtapa().setNmSubtipoEtapa((String) result[i++]);
			return etapa;
		} catch (NoResultException e) {
			return null;
		}
		
	}
	
	/**
	 * Recupera as {@link EtapaAvaliacao} vigentes de acordo com o {@link TipoEtapa}
	 * 
	 * @param idsTiposEtapa
	 * @return
	 */
	public List<TipoEtapa> findVigentesByTipoEtapa(long[] idsTiposEtapa, long idTipoAvaliacao){
		String hql = "SELECT etapa.tipoEtapa " +
				"FROM EtapaAvaliacao etapa " +
				"WHERE etapa.dataFinal >= :hoje " +
				"AND etapa.tipoAvaliacao.id = :idTipoAvaliacao " +
				"AND etapa.periodoAvaliacao.tipoAvaliacao.id = :idTipoAvaliacao " +
				"AND etapa.tipoEtapa.id IN " + SQLUtil.gerarStringIn(idsTiposEtapa) +
				"ORDER BY etapa.nmEtapaAvaliacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("hoje", new Date(), TemporalType.DATE);
		q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		
		@SuppressWarnings("unchecked")
		List<TipoEtapa> listaTipos = q.getResultList();
		
		List<TipoEtapa> tiposEtapas = new ArrayList<TipoEtapa>();
		
		for(TipoEtapa tipo : listaTipos)
			if(!tiposEtapas.contains(tipo))
				tiposEtapas.add(tipo);
		
		return tiposEtapas;
	}
	
	/**
	 * Método resposável por recuperar as {@link EtapaAvaliacao} de acordo
	 * com o período
	 * 
	 * @param idPeriodo
	 * @param idTipoEtapa
	 * @param idFase
	 * @return
	 */
	public List<EtapaAvaliacao> findEtapaByPeriodoTipoEtapaFase(Long idPeriodo, Long idTipoEtapa, Long idFase){
		
		String sql = "SELECT etapa.ID_ETAPA_AVALIACAO, etapa.NM_ETAPA_AVALIACAO " +
				"	  FROM PPG_AVALIACAO.ETAPA_AVALIACAO etapa " +
				"		JOIN PPG_AVALIACAO.SUBTP_ETAPA subtp on subtp.ID_SUBTP_ETAPA = etapa.ID_SUBTP_ETAPA " +
				"		JOIN PPG_AVALIACAO.TP_ETAPA tp on tp.ID_TP_ETAPA = etapa.ID_TP_ETAPA " +
				"		JOIN PPG_AVALIACAO.PERIODO_AVALIACAO periodo on periodo.ID_PERIODO_AVALIACAO = etapa.ID_PERIODO_AVALIACAO " +
				"	  WHERE periodo.ID_PERIODO_AVALIACAO = :periodoEtapa " +
				"		AND tp.ID_TP_ETAPA = :tpEtapa " +
				"		AND subtp.ID_SUBTP_ETAPA = :fase";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("periodoEtapa", idPeriodo);
		q.setParameter("tpEtapa", idTipoEtapa);
		q.setParameter("fase", idFase);
		
		List<Object[]> result = q.getResultList();
		
		List<EtapaAvaliacao> etapas = new ArrayList<EtapaAvaliacao>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			EtapaAvaliacao etapa = new EtapaAvaliacao();
			etapa.setId(((BigDecimal) obj[i++]).longValue());
			etapa.setNmEtapaAvaliacao((String) obj[i++]);
			
			etapas.add(etapa);
		}
		
		return etapas;
	}
	
	/**
	 * Recupera as etapas de avaliação de acordo com o tipo da avaliação e o subtipo da etapa.
	 * 
	 * @param idTipoAvaliacao
	 * @param idSubtipoEtapa
	 * @return
	 */
	public List<EtapaAvaliacao> findByTipoAvaliacaoSubtipoEtapa(long idTipoAvaliacao, long idSubtipoEtapa, long idTipoEtapa){
		String hql = "SELECT etapa " +
				"FROM EtapaAvaliacao etapa " +
				"WHERE etapa.tipoAvaliacao.id = :idTipoAvaliacao ";
		
		if (ValidatorUtil.isNotEmpty(idSubtipoEtapa))
			hql += "AND etapa.subtipoEtapa.id = :idSubtipoEtapa ";
		
		if (idTipoEtapa > 0)
			hql += " AND etapa.tipoEtapa.id = :idTipoEtapa ";
			
		hql += " ORDER BY etapa.nmEtapaAvaliacao";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idTipoAvaliacao", idTipoAvaliacao);
		
		if (ValidatorUtil.isNotEmpty(idSubtipoEtapa))
			q.setParameter("idSubtipoEtapa", idSubtipoEtapa);
		
		if (idTipoEtapa > 0)
			q.setParameter("idTipoEtapa", idTipoEtapa);
		
		@SuppressWarnings("unchecked")
		List<EtapaAvaliacao> etapas = q.getResultList();
		
		return etapas;
	}
	
}