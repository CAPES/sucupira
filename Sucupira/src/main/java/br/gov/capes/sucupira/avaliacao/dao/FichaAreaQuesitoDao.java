package br.gov.capes.sucupira.avaliacao.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;

/**
 * Responsável realizar as consultas que diz respeito às associações de quesitos das 
 * fichas e área de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
public class FichaAreaQuesitoDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todos os {@link FichaAreaQuesito} de acordo com a 
	 * {@link FichaAvaliacao} e {@link AreaAvaliacao}
	 * 
	 * @param idFicha
	 * @param idArea
	 * @return
	 */
	public List<FichaAreaQuesito> findAllByFichaArea(long idFicha, long idArea){
		String hql = "SELECT quesitoFichaArea " +
				"FROM FichaAreaQuesito quesitoFichaArea " +
				"JOIN quesitoFichaArea.itens itenFichaArea " +
				"WHERE quesitoFichaArea.fichaArea.area.id = :idArea " +
				"AND quesitoFichaArea.fichaArea.ficha.id = :idFicha " +
				"AND quesitoFichaArea.quesito.excelencia = :excelencia " +
				"ORDER BY quesitoFichaArea.quesito.ordem, itenFichaArea.itemQuesito.ordem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFicha", idFicha);
		q.setParameter("idArea", idArea);
		q.setParameter("excelencia", Boolean.FALSE);
		
		@SuppressWarnings("unchecked")
		List<FichaAreaQuesito> lista = (List<FichaAreaQuesito>)q.getResultList();
		
		List<FichaAreaQuesito> quesitos = new ArrayList<FichaAreaQuesito>();
		
		for(FichaAreaQuesito fichaAreaQuesito : lista)
			if(!quesitos.contains(fichaAreaQuesito))
				quesitos.add(fichaAreaQuesito);
		
		return quesitos;
	}
	
	/**
	 * Responsável por recuperar os {@link FichaAreaQuesito} de acordo com a {@link AreaAvaliacao}
	 * 
	 * @param idFicha
	 * @param idFichaArea
	 * @return
	 */
	public List<FichaAreaQuesito> findByFichaAvaliacao(long idFichaArea, long idFicha){
		String sql = "SELECT areaquesito.id_ficha_area_quesito, areaquesito.vl_peso AS pesoQuesito, " +
				"quesito.id_quesito_ficha_avaliacao, quesito.nm_quesito_ficha_avaliacao, quesito.in_ponderavel, " +
				"quesito.nr_ordem AS ordemQuesito, COALESCE(itemarea.id_ficha_area_item_quesito, 0), " +
				"itemarea.vl_peso, itemquesito.id_item_quesito_ficha, itemquesito.nm_item_quesito_ficha, " +
				"itemquesito.in_ponderavel as item_ponderavel, itemquesito.nr_ordem " +
				"FROM ppg_avaliacao.ficha_area_quesito areaQuesito " +
				"JOIN ppg_avaliacao.quesito_ficha_avaliacao quesito " +
				"  ON areaquesito.id_quesito_ficha_avaliacao = quesito.id_quesito_ficha_avaliacao " +
				"LEFT JOIN ppg_avaliacao.ficha_area_item_quesito itemArea " +
				"  ON areaQuesito.id_ficha_area_quesito = itemArea.id_ficha_area_quesito " +
				"LEFT JOIN ppg_avaliacao.item_quesito_ficha itemQuesito " +
				" ON itemArea.id_item_quesito_ficha = itemQuesito.id_item_quesito_ficha " +
				"WHERE areaQuesito.id_ficha_area_avaliacao = :idFichaArea " +
				"AND areaQuesito.id_ficha_avaliacao = :idFicha " +
		
				"ORDER BY quesito.nr_ordem, itemquesito.nr_ordem";
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFichaArea", idFichaArea);
		q.setParameter("idFicha", idFicha);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<FichaAreaQuesito> quesitos = new ArrayList<FichaAreaQuesito>();
		
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			FichaAreaQuesito areaQuesito = new FichaAreaQuesito();
			areaQuesito.inicializaDados();
			areaQuesito.setId(((BigDecimal)obj[j++]).longValue());
			areaQuesito.setPeso(((BigDecimal)obj[j++]).doubleValue());
			areaQuesito.getQuesito().setId(((BigDecimal)obj[j++]).longValue());
			areaQuesito.getQuesito().setNome((String)obj[j++]);
			areaQuesito.getQuesito().setPonderavel(((BigDecimal)obj[j++]).intValue() == 1);
			areaQuesito.getQuesito().setOrdem(((BigDecimal)obj[j++]).longValue());
			
			
			FichaAreaItemQuesito areaItem = new FichaAreaItemQuesito();
			areaItem.inicializaDados();
			areaItem.setId(((BigDecimal)obj[j++]).longValue());
			
			if(!ValidatorUtil.isEmpty(areaItem)){
				areaItem.setPeso(((BigDecimal)obj[j++]).doubleValue());
				areaItem.getItemQuesito().setId(((BigDecimal)obj[j++]).longValue());
				areaItem.getItemQuesito().setNome((String)obj[j++]);
				areaItem.getItemQuesito().setPonderavel(((BigDecimal)obj[j++]).intValue() == 1);
				areaItem.getItemQuesito().setOrdem(((BigDecimal)obj[j++]).longValue());
			}
			
			if(!quesitos.contains(areaQuesito))
				quesitos.add(areaQuesito);
			
			if(!ValidatorUtil.isEmpty(areaItem))
				quesitos.get(quesitos.indexOf(areaQuesito)).getItens().add(areaItem);
		}
		
		return quesitos;
	}
	
	/**
	 * Responsável por recuperar as {@link FichaAreaQuesito} de acordo com a 
	 * {@link FichaAvaliacao}
	 * 
	 * @param idsFichaArea
	 * @param idFicha
	 * @return
	 */
	public HashMap<Long, HashMap<Long, List<FichaAreaQuesito>>> findByFichaAvaliacao(List<Long> idsFichaArea, long idFicha){
		String sql = "SELECT areaQuesito.id_ficha_area_avaliacao, " +
				" areaquesito.id_ficha_area_quesito, areaquesito.vl_peso AS pesoQuesito, " +
				" quesito.id_quesito_ficha_avaliacao, quesito.nm_quesito_ficha_avaliacao, " +
				" quesito.nr_ordem AS ordemQuesito, COALESCE(itemarea.id_ficha_area_item_quesito, 0), " +
				" itemarea.vl_peso, itemquesito.id_item_quesito_ficha, itemquesito.nm_item_quesito_ficha, " +
				" itemquesito.nr_ordem " +
				" FROM ppg_avaliacao.ficha_area_quesito areaQuesito " +
				" JOIN ppg_avaliacao.quesito_ficha_avaliacao quesito " +
				"   ON areaquesito.id_quesito_ficha_avaliacao = quesito.id_quesito_ficha_avaliacao " +
				" LEFT JOIN ppg_avaliacao.ficha_area_item_quesito itemArea " +
				"   ON areaQuesito.id_ficha_area_quesito = itemArea.id_ficha_area_quesito " +
				" LEFT JOIN ppg_avaliacao.item_quesito_ficha itemQuesito " +
				"  ON itemArea.id_item_quesito_ficha = itemQuesito.id_item_quesito_ficha " +
				
				" WHERE " + SQLUtil.gerarStringIn("areaQuesito.id_ficha_area_avaliacao", idsFichaArea) +
		
				" ORDER BY quesito.nr_ordem, itemquesito.nr_ordem";
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, HashMap<Long, List<FichaAreaQuesito>>> hashQuesito = new HashMap<Long, HashMap<Long, List<FichaAreaQuesito>>>();
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		for(int i = 0; i < lista.size(); i++){
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			long idFichaArea = ((BigDecimal)obj[j++]).longValue();
			
			if(!hashQuesito.containsKey(idFichaArea))
				hashQuesito.put(idFichaArea, new HashMap<Long, List<FichaAreaQuesito>>());
			if(!hashQuesito.get(idFichaArea).containsKey(idFicha))
				hashQuesito.get(idFichaArea).put(idFicha, new ArrayList<FichaAreaQuesito>());
			
			FichaAreaQuesito areaQuesito = new FichaAreaQuesito();
			areaQuesito.inicializaDados();
			areaQuesito.setId(((BigDecimal)obj[j++]).longValue());
			areaQuesito.setPeso(((BigDecimal)obj[j++]).doubleValue());
			areaQuesito.getQuesito().setId(((BigDecimal)obj[j++]).longValue());
			areaQuesito.getQuesito().setNome((String)obj[j++]);
			areaQuesito.getQuesito().setOrdem(((BigDecimal)obj[j++]).longValue());
			
			
			FichaAreaItemQuesito areaItem = new FichaAreaItemQuesito();
			areaItem.inicializaDados();
			areaItem.setId(((BigDecimal)obj[j++]).longValue());
			
			if(!ValidatorUtil.isEmpty(areaItem)){
				areaItem.setPeso(((BigDecimal)obj[j++]).doubleValue());
				areaItem.getItemQuesito().setId(((BigDecimal)obj[j++]).longValue());
				areaItem.getItemQuesito().setNome((String)obj[j++]);
				areaItem.getItemQuesito().setOrdem(((BigDecimal)obj[j++]).longValue());
			}
			
			if(!hashQuesito.get(idFichaArea).get(idFicha).contains(areaQuesito))
				hashQuesito.get(idFichaArea).get(idFicha).add(areaQuesito);
			
			if(!ValidatorUtil.isEmpty(areaItem))
				hashQuesito.get(idFichaArea).get(idFicha).get(hashQuesito.get(idFichaArea).get(idFicha).indexOf(areaQuesito)).getItens().add(areaItem);
		}
		
		return hashQuesito;
	}
	
	/**
	 * Responsável por recuperar as {@link FichaAreaQuesito} de acordo com os quesitos de 
	 * excelência
	 * 
	 * @param idFicha
	 * @param idArea
	 * @return
	 */
	public List<FichaAreaQuesito> findQuesitosExcelencia(long idFicha, long idArea){
		String hql = "SELECT quesitoFichaArea " +
				"FROM FichaAreaQuesito quesitoFichaArea " +
				"	JOIN quesitoFichaArea.itens itenFichaArea " +
				"WHERE quesitoFichaArea.quesito.excelencia = :excelencia " +
				"	AND quesitoFichaArea.fichaArea.area.id = :idArea " +
				"	AND quesitoFichaArea.fichaArea.ficha.id = :idFicha " +
				"ORDER BY quesitoFichaArea.quesito.ordem, itenFichaArea.itemQuesito.ordem";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idFicha", idFicha);
		q.setParameter("idArea", idArea);
		q.setParameter("excelencia", Boolean.TRUE);
		
		@SuppressWarnings("unchecked")
		List<FichaAreaQuesito> lista = (List<FichaAreaQuesito>)q.getResultList();
		
		List<FichaAreaQuesito> quesitos = new ArrayList<FichaAreaQuesito>();
		
		for(FichaAreaQuesito fichaAreaQuesito : lista)
			if(!quesitos.contains(fichaAreaQuesito))
				quesitos.add(fichaAreaQuesito);
		
		return quesitos;
	}
	
	/**
	 * Método responsável por recuperar as {@link FichaAreaQuesito}
	 * 
	 * @param idQuesitoFicha
	 * @param idFichaArea
	 * @param excelencia
	 * @return
	 */
	public FichaAreaQuesito findByQuesitoFichaArea(long idQuesitoFicha, long idFichaArea, boolean excelencia){
		String hql = "SELECT quesitoFichaArea " +
				"FROM FichaAreaQuesito quesitoFichaArea " +
				"WHERE quesitoFichaArea.quesito.excelencia = :excelencia " +
				"AND quesitoFichaArea.quesito.id = :idQuesitoFicha " +
				"AND quesitoFichaArea.fichaArea.id = :idFichaArea";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idQuesitoFicha", idQuesitoFicha);
		q.setParameter("idFichaArea", idFichaArea);
		q.setParameter("excelencia", excelencia);
		
		FichaAreaQuesito quesito = (FichaAreaQuesito)q.getSingleResult();
		
		return quesito;
	}
	
}