package br.gov.capes.sucupira.minter_dinter.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.minter_dinter.dominio.AreaConcentracaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;

@SuppressWarnings("serial")
public class AreaConcentracaoMinterDinterDao extends GenericDao {

	public List<AreaConcentracaoMinterDinter> findByProjeto(long idProjeto){
		
		String sql = " SELECT areaMinterDinter.ID_AREA_CONCENT_MINTER_DINTER, " +
				"			  areaMinterDinter.ID_PROPOSTA_MINTER_DINTER, " +
				"			  areaMinterDinter.ID_AREA_CONCENTRACAO_PROGRAMA, " +
				"			  areaMinterDinter.NM_AREA_CONCENTRACAO, " +
				"			  areaMinterDinter.DT_INICIO, " +
				"			  areaMinterDinter.DT_FIM " +
					 " FROM PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER areaMinterDinter " +
					 " WHERE areaMinterDinter.ID_PROPOSTA_MINTER_DINTER = :idProjeto" ;

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		List<AreaConcentracaoMinterDinter> areas = new ArrayList<AreaConcentracaoMinterDinter>();
		
		for (Object[] obj : lista){
			AreaConcentracaoMinterDinter area = new AreaConcentracaoMinterDinter();
			
			int i = 0;
			area.setId(((BigDecimal) obj[i++]).longValue());
			area.setProposta(new PropostaMinterDinter(parseLong(obj[i++])));
			area.setIdAreaConcentracao(parseLong(obj[i++]));
			area.setNome((String) obj[i++]);
			area.setDataInicio(parseDate(obj[i++]));
			area.setDataFim(parseDate(obj[i++]));
			area.setSelecionada(true);
			
			areas.add(area);
		}
		
		return areas;
	}
	
	public AreaConcentracaoMinterDinter findById(long idAreaMD){
		
		String sql = " SELECT areaMinterDinter.ID_AREA_CONCENT_MINTER_DINTER, " +
				"			  areaMinterDinter.ID_PROPOSTA_MINTER_DINTER, " +
				"			  areaMinterDinter.ID_AREA_CONCENTRACAO_PROGRAMA, " +
				"			  areaMinterDinter.NM_AREA_CONCENTRACAO, " +
				"			  areaMinterDinter.DT_INICIO, " +
				"			  areaMinterDinter.DT_FIM " +
					 " FROM PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER areaMinterDinter " +
					 " WHERE areaMinterDinter.ID_AREA_CONCENT_MINTER_DINTER = :idArea" ;

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idArea", idAreaMD);
		
		List<Object[]> lista = q.getResultList();
		
		for (Object[] obj : lista){
			int i = 0;
			
			AreaConcentracaoMinterDinter area = new AreaConcentracaoMinterDinter();
			area.setId(((BigDecimal) obj[i++]).longValue());
			area.setProposta(new PropostaMinterDinter(parseLong(obj[i++])));
			area.setIdAreaConcentracao(parseLong(obj[i++]));
			area.setNome((String) obj[i++]);
			area.setDataInicio(parseDate(obj[i++]));
			area.setDataFim(parseDate(obj[i++]));
			area.setSelecionada(true);
			
			return area;
		}
		
		return null;
	}
	
	public Map<Long,AreaConcentracaoMinterDinter> findMapaByProjeto(long idProjeto){
		
		String sql = " SELECT areaMinterDinter.ID_AREA_CONCENT_MINTER_DINTER, " +
				"			  areaMinterDinter.ID_PROPOSTA_MINTER_DINTER, " +
				"			  areaMinterDinter.ID_AREA_CONCENTRACAO_PROGRAMA, " +
				"			  areaMinterDinter.NM_AREA_CONCENTRACAO, " +
				"			  areaMinterDinter.DT_INICIO, " +
				"			  areaMinterDinter.DT_FIM " +
					 " FROM PPG_MINTER_DINTER.AREA_CONCENT_MINTER_DINTER areaMinterDinter " +
					 " WHERE areaMinterDinter.ID_PROPOSTA_MINTER_DINTER = :idProjeto" ;

		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idProjeto", idProjeto);
		
		List<Object[]> lista = q.getResultList();
		Map<Long,AreaConcentracaoMinterDinter> areas = new HashMap<Long,AreaConcentracaoMinterDinter>();
		
		for (Object[] obj : lista){
			AreaConcentracaoMinterDinter area = new AreaConcentracaoMinterDinter();
			
			int i = 0;
			area.setId(((BigDecimal) obj[i++]).longValue());
			area.setProposta(new PropostaMinterDinter(parseLong(obj[i++])));
			area.setIdAreaConcentracao(parseLong(obj[i++]));
			area.setNome((String) obj[i++]);
			area.setDataInicio(parseDate(obj[i++]));
			area.setDataFim(parseDate(obj[i++]));
			area.setSelecionada(true);
			
			areas.put(area.getIdAreaConcentracao(), area);
		}
		
		return areas;
	}
}
