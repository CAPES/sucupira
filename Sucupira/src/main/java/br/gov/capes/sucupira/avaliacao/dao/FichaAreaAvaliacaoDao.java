package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.NoResultException;
import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.ParserUtil;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFicha;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * Responsável realizar as consultas que diz respeito às áreas de avaliação das fichas
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAreaAvaliacaoDao extends GenericDao{
	
	/**
	 * Responsável por recuperar as {@link FichaAreaAvaliacao}
	 * 
	 * @param idCalendario
	 * @param idPeriodo
	 * @param idTipo
	 * @param idEtapa
	 * @param idFicha
	 * @param idModalidade
	 * @return
	 */
	public List<FichaAreaAvaliacao> findAreasAvaliacao(long idCalendario, long idPeriodo, long idTipo, long idEtapa, long idFicha, long idModalidade){
		
		StringBuilder sql = new StringBuilder("SELECT DISTINCT(areaAvaliacao.id_area_avaliacao), areaAvaliacao.nm_area_avaliacao, ");
		sql.append(" COALESCE(fichaArea.id_ficha_area_avaliacao, 0), COALESCE(situacaoFichaArea.id_sit_ficha_area_avaliacao, 0), ");
		sql.append(" COALESCE(situacaoFichaArea.tp_sit_ficha_area_avaliacao, 0), COALESCE(ficha.id_ficha_avaliacao, 0) ");
		sql.append(" FROM ppg_avaliacao.ficha_area_avaliacao fichaArea ");
		
		sql.append(" JOIN corporativo.area_avaliacao areaAvaliacao ");
		sql.append(" ON fichaArea.id_area_avaliacao = areaAvaliacao.id_area_avaliacao ");
		sql.append(" JOIN ppg_avaliacao.situacao_ficha_area_avaliacao situacaoFichaArea ");
		
		sql.append(" ON fichaArea.id_sit_ficha_area_avaliacao = situacaoFichaArea.id_sit_ficha_area_avaliacao ");
		sql.append(" JOIN ppg_avaliacao.ficha_avaliacao ficha  ");
		sql.append(" ON fichaArea.id_ficha_avaliacao = ficha.id_ficha_avaliacao ");
		sql.append(" JOIN ppg_avaliacao.etapa_avaliacao etapaAva ");
		sql.append(" ON ficha.id_etapa_avaliacao = etapaAva.id_etapa_avaliacao ");
		sql.append(" JOIN ppg_avaliacao.periodo_avaliacao periodoAva ");
		sql.append(" ON etapaAva.id_periodo_avaliacao = periodoAva.id_periodo_avaliacao ");
		sql.append(" JOIN ppg_avaliacao.tp_avaliacao tipoAva ");
		sql.append(" ON etapaAva.id_tp_avaliacao = tipoAva.id_tp_avaliacao ");
		
		if(idTipo != TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS && idTipo != TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER && ValidatorUtil.isNotEmpty(idCalendario)){
			sql.append(" JOIN ppg_avaliacao.periodo_aval_calendario periodoAvaCal  ");
			sql.append(" ON periodoAva.id_periodo_avaliacao = periodoAvaCal.id_periodo_avaliacao ");
		}
		
		sql.append(" WHERE ficha.in_ativo = :ativo ");
		
		if(idTipo != TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS && idTipo != TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER && ValidatorUtil.isNotEmpty(idCalendario)){
			sql.append(" AND periodoAvaCal.id_calendario_evento = :idCalendario ");
		}
		
		sql.append(" AND etapaAva.id_etapa_avaliacao = :idEtapa ");
		sql.append(" AND periodoAva.id_periodo_avaliacao = :idPeriodo  ");
		sql.append(" AND tipoAva.id_tp_avaliacao = :idTipo ");
		sql.append(" AND ficha.id_ficha_avaliacao = :idFicha ");
		sql.append(" AND ficha.id_programa_modalidade = :idModalidade ");
		
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		q.setParameter("ativo", Boolean.TRUE);
		q.setParameter("idTipo", idTipo);
		q.setParameter("idPeriodo", idPeriodo);
		q.setParameter("idEtapa", idEtapa);
		q.setParameter("idFicha", idFicha);
		q.setParameter("idModalidade", idModalidade);
		if(idTipo != TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS && idTipo != TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER && ValidatorUtil.isNotEmpty(idCalendario))
			q.setParameter("idCalendario", idCalendario);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<FichaAreaAvaliacao> areas = new ArrayList<FichaAreaAvaliacao>();
		
		for (int i = 0; i < lista.size(); i++) {
			FichaAreaAvaliacao fichaArea = new FichaAreaAvaliacao();
			fichaArea.inicializaDados();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			fichaArea.getArea().setId(((BigDecimal)obj[j++]).longValue());
			fichaArea.getArea().setNome((String)obj[j++]);
			
			fichaArea.setId(((BigDecimal)obj[j++]).longValue());
			
			fichaArea.getSituacao().setId(((BigDecimal)obj[j++]).longValue());
			fichaArea.getSituacao().setTipo(((BigDecimal)obj[j++]).longValue());
			
			fichaArea.getFicha().setId(((BigDecimal)obj[j++]).longValue());
			
			areas.add(fichaArea);
		}
		
		return areas;
	}
	
	/**
	 * Responsável por recuperar {@link AreaAvaliacao} de acordo com a {@link FichaAreaAvaliacao}
	 * 
	 * @param idFicha
	 * @param idArea
	 * @return
	 */
	public FichaAreaAvaliacao findByFichaArea(long idFicha, long idArea){
		try {
			String hql = "SELECT fichaArea " +
					"FROM FichaAreaAvaliacao fichaArea " +
					"WHERE fichaArea.ficha.id = :idFicha " +
					"AND fichaArea.area.id = :idArea ";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idFicha", idFicha);
			q.setParameter("idArea", idArea);
			
			FichaAreaAvaliacao fichaArea = (FichaAreaAvaliacao)q.getSingleResult();
			
			return fichaArea;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	/**
	 * Indica quais {@link AreaAvaliacao} estão consistentes
	 * 
	 * @param areas
	 * @return
	 */
	public Map<Long, Boolean> indicaAreasConsistentes(List<FichaAreaAvaliacao> areas){
		String sql = "SELECT areaFicha.id_ficha_area_avaliacao, " +
				"areaQuesito.id_ficha_area_quesito, itemArea.id_ficha_area_item_quesito " +
				"FROM ppg_avaliacao.ficha_area_avaliacao areaFicha " +
				"JOIN ppg_avaliacao.ficha_area_quesito areaQuesito " +
				"  ON areaFicha.id_ficha_area_avaliacao = areaQuesito.id_ficha_area_avaliacao " +
				"JOIN ppg_avaliacao.ficha_area_item_quesito itemArea " +
				"  ON areaQuesito.id_ficha_area_quesito = itemArea.id_ficha_area_quesito " +
				"WHERE " + SQLUtil.gerarStringInPersistDB("areaficha.id_ficha_area_avaliacao", areas);
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<Long, Boolean> mapa = new HashMap<Long, Boolean>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			Long idFichaArea = ((BigDecimal)obj[j++]).longValue();
			
			if(!mapa.containsKey(idFichaArea))
				mapa.put(idFichaArea, true);
		}
		
		return mapa;
	}
	
	/**
	 * Responsável por recuperar todas as {@link FichaAreaAvaliacao} cadastradas de uma 
	 * {@link AreaAvaliacao}
	 * 
	 * @param idArea
	 * @return
	 */
	public List<FichaAreaAvaliacao> findCadastradasByArea(long idArea, long idTpAval){
		try {
			String hql = "SELECT fichaArea " +
					"FROM FichaAreaAvaliacao fichaArea " +
					"JOIN fichaArea.ficha fichaAval " +
					"JOIN fichaAval.etapa etapa  " +
					"JOIN etapa.tipoAvaliacao tpAval " +
					"WHERE fichaArea.area.id = :idArea " +
					"AND fichaArea.situacao.tipo = :idSituacao " +
					"AND tpAval.id = :idTpAval " +
					"ORDER BY fichaArea.ficha.nome";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idArea", idArea);
			q.setParameter("idSituacao", TipoSituacaoFicha.CADASTRADA);
			q.setParameter("idTpAval", idTpAval);
			
			@SuppressWarnings("unchecked")
			List<FichaAreaAvaliacao> fichas = q.getResultList();
			
			return fichas;
		} catch (NoResultException e) {
			return null;
		}
	}
	
	
	public long findQtdCadastradasByArea(long idArea, long idTpAval){
		try {
			String hql = "SELECT  COUNT(fichaArea) " +
					"FROM FichaAreaAvaliacao fichaArea " +
					"JOIN fichaArea.ficha fichaAval " +
					"JOIN fichaAval.etapa etapa  " +
					"JOIN etapa.tipoAvaliacao tpAval " +
					"WHERE fichaArea.area.id = :idArea " +
					"AND fichaArea.situacao.tipo = :idSituacao " +
					"AND tpAval.id = :idTpAval " +
					"ORDER BY fichaArea.ficha.nome";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idArea", idArea);
			q.setParameter("idSituacao", TipoSituacaoFicha.CADASTRADA);
			q.setParameter("idTpAval", idTpAval);
			
			return ParserUtil.parseLong(q.getSingleResult()).longValue();
		} catch (NoResultException e) {
			return 0;
		}
	}
	
	/**
	 * Verifica se existe alguma {@link FichaAreaAvaliacao} associada
	 * 
	 * @param idFicha
	 * @return
	 */
	public boolean existeFichaAssociada(long idFicha){
		try {
			String hql = "SELECT COUNT(fichaArea.id) " +
					"FROM FichaAreaAvaliacao fichaArea " +
					"WHERE fichaArea.ficha.id = :idFicha";
			
			Query q = getEntityManager().createQuery(hql);
			q.setParameter("idFicha", idFicha);
			
			Long qtdFichas = (Long)q.getSingleResult();
			
			return qtdFichas > 0;
		} catch (NoResultException e) {
			return false;
		}
	}

	public Map<Long,Boolean> existeFichaAreaQuesitoAssociada(long idFicha){
		
		String sql = "SELECT quesito.ID_QUESITO_FICHA_AVALIACAO, " +
				"			 COUNT(fichaQuesito.ID_FICHA_AREA_QUESITO) " +
				"	  FROM PPG_AVALIACAO.FICHA_AVALIACAO ficha" +
				"		JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO" +
				"		LEFT JOIN PPG_AVALIACAO.FICHA_AREA_QUESITO fichaQuesito ON fichaQuesito.ID_QUESITO_FICHA_AVALIACAO = quesito.ID_QUESITO_FICHA_AVALIACAO" +
				"	  WHERE ficha.ID_FICHA_AVALIACAO = :idFicha" +
				"	  GROUP BY quesito.ID_QUESITO_FICHA_AVALIACAO";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFicha", idFicha);
		
		List<Object[]> result = q.getResultList();
		Map<Long,Boolean> resultado = new HashMap<Long, Boolean>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			Long idQuesito = parseLong(obj[i++]);
			Long qnt = parseLong(obj[i++]);
			
			resultado.put(idQuesito, qnt > 0);
			
		}
		
		return resultado;
		
	}
	
	public Map<Long,Boolean> existeFichaAreaItemAssociada(long idFicha){
		
		String sql = "SELECT item.ID_ITEM_QUESITO_FICHA, " +
				"			 COUNT(fichaItem.ID_FICHA_AREA_ITEM_QUESITO) " +
				"	  FROM PPG_AVALIACAO.FICHA_AVALIACAO ficha" +
				"		JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_FICHA_AVALIACAO = ficha.ID_FICHA_AVALIACAO" +
				"		JOIN PPG_AVALIACAO.ITEM_QUESITO_FICHA item ON item.ID_QUESITO_FICHA_AVALIACAO = quesito.ID_QUESITO_FICHA_AVALIACAO " +
				"		LEFT JOIN PPG_AVALIACAO.FICHA_AREA_ITEM_QUESITO fichaItem ON fichaItem.ID_ITEM_QUESITO_FICHA = item.ID_ITEM_QUESITO_FICHA" +
				"	  WHERE ficha.ID_FICHA_AVALIACAO = :idFicha" +
				"	  GROUP BY item.ID_ITEM_QUESITO_FICHA";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFicha", idFicha);
		
		List<Object[]> result = q.getResultList();
		Map<Long,Boolean> resultado = new HashMap<Long, Boolean>();
		
		for (Object[] obj : result){
			
			int i = 0;
			
			Long idItem = parseLong(obj[i++]);
			Long qnt = parseLong(obj[i++]);
			
			resultado.put(idItem, qnt > 0);
			
		}
		
		return resultado;
	}
	
	public Map<ProgramaModalidade,FichaAreaAvaliacao> findByAreaEtapa(long idArea, long idEtapa){
		String sql = " SELECT ficha.ID_PROGRAMA_MODALIDADE," +
					 "		  fichaArea.ID_FICHA_AREA_AVALIACAO, " +
					 "		  fichaArea.ID_FICHA_AVALIACAO " +
					 " FROM PPG_AVALIACAO.FICHA_AREA_AVALIACAO fichaArea " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = fichaArea.ID_FICHA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.SITUACAO_FICHA_AREA_AVALIACAO situacao ON situacao.ID_SIT_FICHA_AREA_AVALIACAO = fichaArea.ID_SIT_FICHA_AREA_AVALIACAO " +
					 " WHERE ficha.IN_ATIVO = :ativa " +
					 "	AND situacao.TP_SIT_FICHA_AREA_AVALIACAO = :chancelado " +
					 "	AND fichaArea.ID_AREA_AVALIACAO = :idArea " +
					 "	AND ficha.ID_ETAPA_AVALIACAO = :idEtapa " ;
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ativa", Boolean.TRUE);
		q.setParameter("chancelado", TipoSituacaoFicha.CHANCELADA_PESOS);
		q.setParameter("idArea", idArea);
		q.setParameter("idEtapa", idEtapa);
		
		List<Object[]> lista = q.getResultList();
		Map<ProgramaModalidade,FichaAreaAvaliacao> resultado = new HashMap<>();
		for (Object[] obj : lista){
			
			ProgramaModalidade modalidade = new ProgramaModalidade(parseLong(obj[0]));
			
			FichaAreaAvaliacao fichaArea = new FichaAreaAvaliacao();
			fichaArea.setId(parseLong(obj[1]));
			fichaArea.setFicha(new FichaAvaliacao(parseLong(obj[2])));
			
			resultado.put(modalidade, fichaArea);
		}
		
		return resultado;
	}
	
	public FichaAreaAvaliacao findByAreaEtapaModalidade(long idArea, long idEtapa, long idModalidade){
		Map<ProgramaModalidade,FichaAreaAvaliacao> resultado = findByAreaEtapa(idArea, idEtapa);
		
		ProgramaModalidade modalidade = new ProgramaModalidade(idModalidade);
		
		if (resultado.containsKey(modalidade))
			return resultado.get(modalidade);
		
		return null;
	}
	
}