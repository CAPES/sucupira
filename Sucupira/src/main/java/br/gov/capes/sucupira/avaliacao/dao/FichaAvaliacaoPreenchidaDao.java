package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;

/**
 * Dao que centraliza todas as buscas no que diz respeito aos preenchimentos
 * das fichas de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAvaliacaoPreenchidaDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todos os {@link FichaPreenchidaQuesito} de uma 
	 * {@link FichaAvaliacao}
	 * 
	 * @param idPreenchimentoFicha
	 * @return
	 * @throws DAOException 
	 */
	public List<FichaPreenchidaQuesito> findQuesitos(long idPreenchimentoFicha) {
		String hql = "SELECT preenchimentoQuesito " +
				"FROM FichaAvaliacaoPreenchida preenchimentoFicha " +
				"JOIN preenchimentoFicha.preenchimentoQuesitos preenchimentoQuesito " +
				"JOIN FETCH preenchimentoQuesito.preenchimentoItens preenchimentoItem " +
				"JOIN preenchimentoQuesito.quesito quesitoFichaArea " +
				"JOIN preenchimentoItem.itemQuesito itemQuesitoArea " +
				"WHERE preenchimentoFicha.id = :idPreenchimentoFicha " +
				"AND quesitoFichaArea.quesito.excelencia = :excelencia " +
				"ORDER BY quesitoFichaArea.quesito.ordem, itemQuesitoArea.itemQuesito.ordem ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPreenchimentoFicha", idPreenchimentoFicha);
		q.setParameter("excelencia", Boolean.FALSE);
		
		@SuppressWarnings("unchecked")
		List<FichaPreenchidaQuesito> lista = q.getResultList();
		
		List<FichaPreenchidaQuesito> quesitos = new ArrayList<FichaPreenchidaQuesito>();
		
		for(FichaPreenchidaQuesito quesito : lista){
			FichaPreenchidaQuesito quesitoCopia = CloneUtil.cloneCloneable(quesito);
			
			if(!quesitos.contains(quesitoCopia))
				quesitos.add(quesitoCopia);
			
		}
		
		return quesitos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link FichaPreenchidaQuesito} de excelência de 
	 * uma {@link FichaAvaliacao}
	 * 
	 * @param idPreenchimentoFicha
	 * @return
	 */
	public List<FichaPreenchidaQuesito> findQuesitosExcelencia(long idPreenchimentoFicha){
		String hql = "SELECT preenchimentoQuesito " +
				"FROM FichaAvaliacaoPreenchida preenchimentoFicha " +
				"JOIN preenchimentoFicha.preenchimentoQuesitos preenchimentoQuesito " +
				"JOIN FETCH preenchimentoQuesito.preenchimentoItens preenchimentoItem " +
				"JOIN preenchimentoQuesito.quesito quesitoFichaArea " +
				"JOIN preenchimentoItem.itemQuesito itemQuesitoArea " +
				"WHERE preenchimentoFicha.id = :idPreenchimentoFicha " +
				"AND quesitoFichaArea.quesito.excelencia = :excelencia " +
				"ORDER BY quesitoFichaArea.quesito.ordem, itemQuesitoArea.itemQuesito.ordem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPreenchimentoFicha", idPreenchimentoFicha);
		q.setParameter("excelencia", true);
		
		@SuppressWarnings("unchecked")
		List<FichaPreenchidaQuesito> lista = q.getResultList();
		
		List<FichaPreenchidaQuesito> quesitosExcelencia = new ArrayList<FichaPreenchidaQuesito>();
		for(FichaPreenchidaQuesito quesito : lista){
			FichaPreenchidaQuesito quesitoCopia = CloneUtil.cloneCloneable(quesito);
			
			if(!quesitosExcelencia.contains(quesitoCopia))
				quesitosExcelencia.add(quesitoCopia);
			
		}
		
				
		return quesitosExcelencia;
	}
	
	/**
	 * Responsável por recuperar o histórico de preenchimento da {@link FichaAvaliacao}
	 * 
	 * @param idPreenchimentoFicha
	 * @return
	 */
	public List<SituacaoFichaPreenchida> findHistorico(long idPreenchimentoFicha){
		String hql = "SELECT situacao " +
				"FROM SituacaoFichaPreenchida situacao " +
				"WHERE situacao.preenchimentoFicha.id = :idPreenchimentoFicha " +
				"AND situacao.tipo.id != :naoPreenchida " +
				"ORDER BY situacao.dhUltimaAlteracao DESC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPreenchimentoFicha", idPreenchimentoFicha);
		q.setParameter("naoPreenchida", TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
		
		@SuppressWarnings("unchecked")
		List<SituacaoFichaPreenchida> historico = q.getResultList();
		
		return historico;
	}
	
	/**
	 * Recupera a situação atual de uma {@link FichaAvaliacao} preenchida
	 * 
	 * @param idPreenchimentoFicha
	 * @return
	 */
	public SituacaoFichaPreenchida findSituacaoAtual(long idPreenchimentoFicha){
		try {
			String sql = "SELECT situacao.id_situacao_ficha_preenchida, fap.id_ficha_avaliacao_preenchida, " +
					"id_relacionamento, id_tp_situacao_ficha_preenchid, ds_tp_situacao_ficha_preenchid, " +
					"situacao.dh_situacao_ficha_preenchida, situacao.ds_usuario_ultima_alteracao, " +
					"situacao.dh_ultima_alteracao, situacao.nr_ip " +
					"FROM ppg_avaliacao.situacao_ficha_preenchida situacao " +
					"JOIN ppg_avaliacao.tp_situacao_ficha_preenchida tipo " +
					"	ON id_tp_situacao_ficha_preench = id_tp_situacao_ficha_preenchid " +
					"JOIN ppg_avaliacao.FICHA_AVALIACAO_PREENCHIDA fap " +
					"  ON situacao.ID_SITUACAO_FICHA_PREENCHIDA = fap.ID_SITUACAO_FICHA_PREENCHIDA " +
					"WHERE fap.id_ficha_avaliacao_preenchida = :idPreenchimentoFicha " +
					"ORDER BY situacao.dh_ultima_alteracao DESC";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idPreenchimentoFicha", idPreenchimentoFicha);
			q.setMaxResults(1);
			
			Object[] obj = (Object[])q.getSingleResult();
			int i = 0;
			
			SituacaoFichaPreenchida situacao = new SituacaoFichaPreenchida();
			situacao.setConsultor(new RelacionamentoPessoa());
			situacao.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			situacao.setTipo(new TipoSituacaoFichaPreenchida());
			
			situacao.setId(((BigDecimal)obj[i++]).longValue());
			situacao.getPreenchimentoFicha().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getConsultor().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getTipo().setId(((BigDecimal)obj[i++]).longValue());
			situacao.getTipo().setDescricao((String)obj[i++]);
			situacao.setDataSituacao((Date)obj[i++]);
			situacao.setDsUsuarioUltimaAlteracao((String)obj[i++]);
			situacao.setDhUltimaAlteracao((Date)obj[i++]);
			situacao.setIp(parseString(obj[i++]));
			
			return situacao;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Recupera o id da penultima situação da ficha 
	 * @param idFichaPreenchida
	 * @return
	 */
	public Long getSituacaoAnteriorAtualFicha(Long idFichaPreenchida) {
		try {
			String sql = "WITH Situacoes AS ( "
					+ "  SELECT  "
					+ "      stFchP.*,  "
					+ "      ROW_NUMBER() OVER (PARTITION BY ID_FICHA_AVALIACAO_PREENCHIDA  "
					+ "                         ORDER BY ID_SITUACAO_FICHA_PREENCHIDA DESC) AS RANK_SITUACAO "
					+ "  FROM PPG_AVALIACAO.SITUACAO_FICHA_PREENCHIDA stFchP "
					+ "  WHERE ID_FICHA_AVALIACAO_PREENCHIDA = :idFichaPreenchida "
					+ ") "
					+ "SELECT CAST(stFchP.id_tp_situacao_ficha_preench AS integer) AS id_tp_situacao_ficha_preench "
					+ "FROM Situacoes stFchP "
					+ "JOIN PPG_AVALIACAO.TP_SITUACAO_FICHA_PREENCHIDA tpStFchP  "
					+ "  ON tpStFchP.ID_TP_SITUACAO_FICHA_PREENCHID = stFchP.ID_TP_SITUACAO_FICHA_PREENCH "
					+ "WHERE stFchP.RANK_SITUACAO = 2";
			
			Query q = getEntityManager().createNativeQuery(sql);
			q.setParameter("idFichaPreenchida", idFichaPreenchida);
			
			return ((BigDecimal)q.getSingleResult()).longValue();
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Método responsável por recuperar as {@link FichaAvaliacao} preenchidas pelo contexto 
	 * de ficha
	 * 
	 * @param idPreenchimento
	 * @param idFicha
	 * @param idFichaArea
	 * @return
	 */
	public long findIdByContextoFichaArea(long idPreenchimento, long idFicha, long idFichaArea){
		try {
			String hql = "SELECT COALESCE(fichaPreenchida.id, 0) " +
					"FROM FichaAvaliacaoPreenchida fichaPreenchida " +
					"WHERE fichaPreenchida.fichaAvaliacao.id = :idFicha " +
					"AND fichaPreenchida.fichaAreaAvaliacao.id = :idFichaArea ";
			
			if(idPreenchimento > 0)
				hql += "AND fichaPreenchida.id != :idPreenchimento ";
			
			hql += "ORDER BY fichaPreenchida DESC";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idFicha", idFicha);
			q.setParameter("idFichaArea", idFichaArea);
			
			if(idPreenchimento > 0)
				q.setParameter("idPreenchimento", idPreenchimento);
			
			Long idFichaPreenchida = (Long)q.getResultList().get(0);
			
			return idFichaPreenchida;
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Retorna a situação anterior da situação de {@link FichaAvaliacao} preechidas
	 * 
	 * @param id
	 * @return
	 */
	public SituacaoFichaPreenchida findSituacaoAnterior(long idFichaAreaPreenchida) {
		
		String sql = " SELECT DISTINCT situacao.id_situacao_ficha_preenchida, situacao.id_tp_situacao_ficha_preench, situacao.dh_situacao_ficha_preenchida " +
					 " FROM ppg_avaliacao.situacao_ficha_preenchida situacao " +
					 " JOIN ppg_avaliacao.ficha_avaliacao_preenchida ficha ON ficha.id_ficha_avaliacao_preenchida = situacao.id_ficha_avaliacao_preenchida " +
					 " WHERE situacao.id_situacao_ficha_preenchida <> ficha.id_situacao_ficha_preenchida " +
					 " AND ficha.id_ficha_avaliacao_preenchida = :idFichaAreaPreenchida " +
					 " ORDER BY situacao.dh_situacao_ficha_preenchida DESC ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFichaAreaPreenchida", idFichaAreaPreenchida);
		q.setMaxResults(1);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
		
			int i =0;
			
			SituacaoFichaPreenchida sit = new SituacaoFichaPreenchida();
			sit.setId(((BigDecimal)obj[i++]).longValue());
			sit.setTipo(new TipoSituacaoFichaPreenchida(((BigDecimal)obj[i++]).longValue()));
			sit.setDataSituacao((Date)obj[i++]);
			
			return sit;
		}
		
		return null;
	}
	
	/**
	 * Retorna a situação atual de {@link FichaAvaliacao}
	 * 
	 * @param idPreenc
	 * @return
	 */
	public Map<Long, SituacaoFichaPreenchida> findSituacaoAtualByPreenchimento(List<Long> idPreenc){
		
		String hql = "SELECT sit FROM FichaAvaliacaoPreenchida preenc " +
				"		JOIN preenc.situacao sit " +
				"	  WHERE " + SQLUtil.gerarStringIn("preenc.id", idPreenc);
		
		Query q = getEntityManager().createQuery(hql);
		
		List<SituacaoFichaPreenchida> lista = q.getResultList();
		
		Map<Long, SituacaoFichaPreenchida> resultado = new HashMap<Long, SituacaoFichaPreenchida>();
		
		for (SituacaoFichaPreenchida sit : lista){
			
			if (!resultado.containsKey(sit.getPreenchimentoFicha().getId()))
				resultado.put(sit.getPreenchimentoFicha().getId(), sit);
			
		}
		
		return resultado;
	}
	
	public Map<Long,Boolean> existePreenchimentoQuesitoByFichaAvaliacao(Long idFichaAvaliacao){
		
		String sql = "SELECT quesito.ID_QUESITO_FICHA_AVALIACAO, COUNT(preencQuesito.ID_FICHA_PREENCHIDA_QUESITO) " +
				"	  FROM PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito" +
				"		LEFT JOIN PPG_AVALIACAO.FICHA_PREENCHIDA_QUESITO preencQuesito ON preencQuesito.ID_QUESITO_FICHA_AVALIACAO = quesito.ID_QUESITO_FICHA_AVALIACAO" +
				"	  WHERE quesito.ID_FICHA_AVALIACAO = :idFicha" +
				"	  GROUP BY quesito.ID_QUESITO_FICHA_AVALIACAO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFicha", idFichaAvaliacao);
		
		Map<Long,Boolean> resultado = new HashMap<Long, Boolean>();
		List<Object[]> objetos = q.getResultList();
		
		for (Object[] obj : objetos){
			
			int i = 0;
			
			Long idQuesito = parseLong(obj[i++]);
			Long numeroPreenchimentos = parseLong(obj[i++]);
			
			resultado.put(idQuesito, numeroPreenchimentos > 0);
			
		}
		
		return resultado;
	}
	
	public Map<Long,Boolean> existePreenchimentoItemQuesitoByFichaAvaliacao(Long idFichaAvaliacao){
		
		String sql = "SELECT item.ID_ITEM_QUESITO_FICHA, COUNT(preenchItem.ID_FICHA_PREENC_ITEM_QUESITO) " +
				"	  FROM PPG_AVALIACAO.ITEM_QUESITO_FICHA item" +
				"		JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = item.ID_QUESITO_FICHA_AVALIACAO" +
				"		LEFT JOIN PPG_AVALIACAO.FICHA_PREENC_ITEM_QUESITO preenchItem ON preenchItem.ID_ITEM_QUESITO_FICHA = item.ID_ITEM_QUESITO_FICHA" +
				"	  WHERE quesito.ID_FICHA_AVALIACAO = :idFicha" +
				"	  GROUP BY item.ID_ITEM_QUESITO_FICHA";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFicha", idFichaAvaliacao);
		
		Map<Long,Boolean> resultado = new HashMap<Long, Boolean>();
		List<Object[]> objetos = q.getResultList();
		
		for (Object[] obj : objetos){
			
			int i = 0;
			
			Long idItem = parseLong(obj[i++]);
			Long numeroPreenchimentos = parseLong(obj[i++]);
			
			resultado.put(idItem, numeroPreenchimentos > 0);
			
		}
		
		return resultado;
	}
	
	public FichaAreaAvaliacao findFichaAreaAvaliacaoByFichaAvaliacaoPreenchida(long idPreenchimento){
		String hql = " SELECT fichaArea " +
					 " FROM FichaAvaliacaoPreenchida preenchimento" +
					 "	JOIN preenchimento.fichaAreaAvaliacao fichaArea " +
					 " WHERE preenchimento.id = :idPreenchimento ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idPreenchimento", idPreenchimento);
		try {
			return (FichaAreaAvaliacao) q.getSingleResult();
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	public Map<FichaAvaliacaoPreenchida, FichaAreaAvaliacao> findFichaAreaAvaliacaoByFichaAvaliacaoPreenchida(List<Long> idsPreenchimento){
		String hql = " SELECT preenchimento.id, fichaArea " +
					 " FROM FichaAvaliacaoPreenchida preenchimento" +
					 "	JOIN preenchimento.fichaAreaAvaliacao fichaArea " +
					 " WHERE "+SQLUtil.gerarStringIn("preenchimento.id", idsPreenchimento);
		
		Query q = getEntityManager().createQuery(hql);
		
		Map<FichaAvaliacaoPreenchida, FichaAreaAvaliacao> resultado = new HashMap<FichaAvaliacaoPreenchida, FichaAreaAvaliacao>();
		List<Object[]> lista = q.getResultList();
		for (Object[] obj : lista){
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			FichaAreaAvaliacao fichaArea = (FichaAreaAvaliacao) obj[i++];
			
			resultado.put(preenchimento, fichaArea);
		}
		
		return resultado;
	}
	
	public boolean existeDataPublicacao(long idPreenchimentoFicha) {
		String sql = 	" SELECT DT_DISPONIVEL FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA " +
						" WHERE ID_FICHA_AVALIACAO_PREENCHIDA = :idPreenchimentoFicha ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idPreenchimentoFicha", idPreenchimentoFicha);
		
		return ValidatorUtil.isNotEmpty(parseDate(q.getSingleResult()));
	}
	
	public Date findDataPublicacao(long idPreenchimentoFicha) {
		
		try {
			String sql = 	" SELECT DT_DISPONIVEL FROM PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA " +
							" WHERE ID_FICHA_AVALIACAO_PREENCHIDA = :idPreenchimentoFicha ";
			
			Query q = getEntityManager().createNativeQuery(sql);
			
			q.setParameter("idPreenchimentoFicha", idPreenchimentoFicha);
			
			return parseDate(q.getSingleResult());
		} catch (NoResultException nre) {
			return null;
		}
	}
	
	public Map<Long, FichaAvaliacaoPreenchida> findByIds(List<Long> idsPreenchimento){
		
		String hql = " SELECT preenchimento " +
					 " FROM FichaAvaliacaoPreenchida preenchimento " +
					 " WHERE "+SQLUtil.gerarStringIn("preenchimento.id", idsPreenchimento);
		
		Query q = getEntityManager().createQuery(hql);
		List<FichaAvaliacaoPreenchida> lista = q.getResultList();
		
		Map<Long, FichaAvaliacaoPreenchida> resultado = new HashMap<Long, FichaAvaliacaoPreenchida>();
		for(FichaAvaliacaoPreenchida p : lista){
			
			p.getReconsideracao();
			resultado.put(p.getId(), p);
			
		}
		
		return resultado;
	}
	
	public Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>> findQuesitosByPreenchimentos(List<Long> idsPreenchimentoFicha){
		
		String hql = "SELECT preenchimentoQuesito " +
				"FROM FichaAvaliacaoPreenchida preenchimentoFicha " +
				"JOIN preenchimentoFicha.preenchimentoQuesitos preenchimentoQuesito " +
				"JOIN FETCH preenchimentoQuesito.preenchimentoItens preenchimentoItem " +
				"JOIN preenchimentoQuesito.quesito quesitoFichaArea " +
				"JOIN preenchimentoItem.itemQuesito itemQuesitoArea " +
				"WHERE quesitoFichaArea.quesito.excelencia = :excelencia " +
				"	AND " +SQLUtil.gerarStringIn("preenchimentoFicha.id", idsPreenchimentoFicha)+
				"ORDER BY quesitoFichaArea.quesito.ordem, itemQuesitoArea.itemQuesito.ordem ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("excelencia", Boolean.FALSE);
		
		@SuppressWarnings("unchecked")
		List<FichaPreenchidaQuesito> lista = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>> quesitos = new HashMap<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>>();
		
		for(FichaPreenchidaQuesito quesito : lista){
			FichaPreenchidaQuesito quesitoCopia = CloneUtil.cloneCloneable(quesito);
			
			if (!quesitos.containsKey(quesitoCopia.getPreenchimentoFicha()))
				quesitos.put(quesitoCopia.getPreenchimentoFicha(), new ArrayList<FichaPreenchidaQuesito>());
			
			if(!quesitos.get(quesitoCopia.getPreenchimentoFicha()).contains(quesitoCopia))
				quesitos.get(quesitoCopia.getPreenchimentoFicha()).add(quesitoCopia);
			
		}
		
		return quesitos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link FichaPreenchidaQuesito} de excelência de 
	 * uma {@link FichaAvaliacao}
	 * 
	 * @param idPreenchimentoFicha
	 * @return
	 */
	public Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>> findQuesitosExcelenciaByPreenchimentos(List<Long> idsPreenchimentoFicha){
		String hql = "SELECT preenchimentoQuesito " +
				"FROM FichaAvaliacaoPreenchida preenchimentoFicha " +
				"JOIN preenchimentoFicha.preenchimentoQuesitos preenchimentoQuesito " +
				"JOIN FETCH preenchimentoQuesito.preenchimentoItens preenchimentoItem " +
				"JOIN preenchimentoQuesito.quesito quesitoFichaArea " +
				"JOIN preenchimentoItem.itemQuesito itemQuesitoArea " +
				"WHERE quesitoFichaArea.quesito.excelencia = :excelencia " +
				"	AND " +SQLUtil.gerarStringIn("preenchimentoFicha.id", idsPreenchimentoFicha)+
				"ORDER BY quesitoFichaArea.quesito.ordem, itemQuesitoArea.itemQuesito.ordem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("excelencia", true);
		
		@SuppressWarnings("unchecked")
		List<FichaPreenchidaQuesito> lista = q.getResultList();
		
		Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>> quesitosExcelencia = new HashMap<FichaAvaliacaoPreenchida,List<FichaPreenchidaQuesito>>();
		for(FichaPreenchidaQuesito quesito : lista){
			FichaPreenchidaQuesito quesitoCopia = CloneUtil.cloneCloneable(quesito);
			
			if (!quesitosExcelencia.containsKey(quesitoCopia.getPreenchimentoFicha()))
				quesitosExcelencia.put(quesitoCopia.getPreenchimentoFicha(), new ArrayList<FichaPreenchidaQuesito>());
			
			if(!quesitosExcelencia.get(quesitoCopia.getPreenchimentoFicha()).contains(quesitoCopia))
				quesitosExcelencia.get(quesitoCopia.getPreenchimentoFicha()).add(quesitoCopia);
			
		}
		
				
		return quesitosExcelencia;
	}
	
	public List<FichaPreenchidaQuesito> findFichaPreenchimentoQueridoConferenciaByFichaAvaliacaoPreenchida(long idFichaAvaliacaoPreenchida, boolean isExcelencia){
		String sql = "SELECT  preenchimentoQuesito.ID_FICHA_PREENCHIDA_QUESITO, " +
					 "		  preenchimentoQuesito.ID_FICHA_AREA_AVALIACAO, " +
					 "		  preenchimentoQuesito.ID_FICHA_AVALIACAO_PREENCHIDA, " +
					 "		  preenchimentoQuesito.ID_QUESITO_FICHA_AVALIACAO, " +
					 "		  preenchimentoQuesito.ID_FICHA_AREA_QUESITO " +
					 "FROM PPG_AVALIACAO.FICHA_PREENCHIDA_QUESITO preenchimentoQuesito " +
					 "	JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = preenchimentoQuesito.ID_QUESITO_FICHA_AVALIACAO " +
					 "WHERE preenchimentoQuesito.ID_FICHA_AVALIACAO_PREENCHIDA = :preenchimento " +
					 "	AND quesito.IN_EXCELENCIA = :isExcelencia ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("preenchimento", idFichaAvaliacaoPreenchida);
		q.setParameter("isExcelencia", isExcelencia);
		
		List<Object[]> lista = q.getResultList();
		List<FichaPreenchidaQuesito> resultado = new ArrayList<>();
		
		for (Object[] obj : lista){
			int i = 0;
			
			FichaPreenchidaQuesito quesito = new FichaPreenchidaQuesito();
			quesito.setId(parseLong(obj[i++]));
			quesito.setFichaAreaAvaliacao(new FichaAreaAvaliacao());
			quesito.getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
			quesito.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			quesito.getPreenchimentoFicha().setId(parseLong(obj[i++]));
			quesito.setQuesitoFicha(new QuesitoFichaAvaliacao());
			quesito.getQuesitoFicha().setId(parseLong(obj[i++]));
			quesito.setQuesito(new FichaAreaQuesito());
			quesito.getQuesito().setId(parseLong(obj[i++]));
			
			resultado.add(quesito);
		}
		
		return resultado;
	}
}