package br.gov.capes.sucupira.qualis.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;

/**
 * Responsável por realizar as consultas que diz respeito apenas aos subtipos de produção envolvidas no Qualis.
 * 
 * @author Thalisson Muriel
 *
 */
public class SubtipoProducaoQualisDao extends GenericDao{
	
	/**
	 * Responsável por recuperar todas as tipos de produções utilizadas no qualis.
	 * 
	 * @return
	 */
	public List<SubtipoProducao> findAllQualis(){
		String sql = "SELECT DISTINCT(id_tp_subtp_producao), nm_tp_subtp_producao " +
				"FROM ppg_qualis.veiculo_publicacao " +
				"JOIN ppg_online.tp_subtp_producao USING(id_tp_subtp_producao) " +
				"ORDER BY nm_tp_subtp_producao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<SubtipoProducao> tipos = new ArrayList<SubtipoProducao>();
		
		for(int i = 0; i < lista.size(); i++){
			SubtipoProducao tipo = new SubtipoProducao();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			tipo.setId(((BigDecimal)obj[j++]).longValue());
			tipo.setNome((String)obj[j++]);
			
			tipos.add(tipo);
		}
		
		return tipos;
	}
	
	
	
	/**
	 * Responsável por recuperar todas as subtipos de produções utilizadas no qualis artistico.
	 * 
	 * @return
	 */
	public List<SubtipoProducao> findAllSubtiposQualisArtistico(){
		String sql = "SELECT DISTINCT(id_tp_subtp_producao), nm_tp_subtp_producao " +
				"FROM ppg_online.TP_SUBTP_PRODUCAO " +
				"WHERE ID_TP_PRODUCAO = :ARTISTICA " +
				"ORDER BY nm_tp_subtp_producao";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("ARTISTICA", TipoProducao.ARTISTICA);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		List<SubtipoProducao> tipos = new ArrayList<SubtipoProducao>();
		
		for(int i = 0; i < lista.size(); i++){
			SubtipoProducao tipo = new SubtipoProducao();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			tipo.setId(((BigDecimal)obj[j++]).longValue());
			tipo.setNome((String)obj[j++]);
			
			tipos.add(tipo);
		}
		
		return tipos;
	}
	
	
	
}