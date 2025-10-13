package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;

public class FichaAvaliacaoDestaqueAreaDao extends GenericDao {
	
	public List<FichaAvaliacaoDestaqueArea> findFichasAreaByFichasEIdArea(List<FichaAvaliacaoDestaque> fichas, long idArea){
		
		String sql = " SELECT fichaArea.ID_FICHA_DESTAQUE_AREA, fichaArea.ID_FICHA_DESTAQUE " +
				 	 " FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_AREA fichaArea " +
				 	 " WHERE " + SQLUtil.gerarStringIn("fichaArea.ID_FICHA_DESTAQUE", fichas) +
				 	 " AND ID_AREA_AVALIACAO = :idArea ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idArea", idArea);
		
		List<Object[]> lista = q.getResultList();
		
		List<FichaAvaliacaoDestaqueArea> fichasArea = new ArrayList<>();
		
		for (Object[] obj : lista) {
			FichaAvaliacaoDestaqueArea fichaArea = new FichaAvaliacaoDestaqueArea();
			
			fichaArea.setId(parseLong(obj[0]));
			fichaArea.setFicha(new FichaAvaliacaoDestaque());
			fichaArea.getFicha().setId(parseLong(obj[1]));
			
			fichasArea.add(fichaArea);
		}
		
		return fichasArea;		
	}
	
	public FichaAvaliacaoDestaqueArea findFichaAreaByEventoArea(long idEvento, long idArea) {
		
		String sql = " SELECT fichaArea.ID_FICHA_DESTAQUE_AREA " +
					 " FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_AREA fichaArea " +
					 " JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_AVALIACAO_DESTAQUE ficha ON fichaArea.ID_FICHA_DESTAQUE = ficha.ID_FICHA_AVALIACAO_DESTAQUE " +
					 " JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_INDICACAO evento ON ficha.ID_EVENTO_INDICACAO = evento.ID_EVENTO_INDICACAO " +
					 " WHERE fichaArea.ID_AREA_AVALIACAO = :idArea " +
					 " AND evento.ID_EVENTO_INDICACAO = :idEvento ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		q.setParameter("idArea", idArea);
		q.setParameter("idEvento", idEvento);
		
		List<Object> lista = q.getResultList();
		for (Object obj : lista) {
			FichaAvaliacaoDestaqueArea fichaArea = new FichaAvaliacaoDestaqueArea();
			fichaArea.setId(parseLong(obj));
			fichaArea.setArea(new AreaAvaliacao(idArea));
			return fichaArea;
		}
		
		return null;		
	}
	
	public List<AreaAvaliacao> findAreasByFichaDestaqueArea(long idEventoIndicacao, List<Long> areasId) {
		String sql = "SELECT aa.id_area_avaliacao, aa.nm_area_avaliacao " + 
					" FROM PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_AREA fichaArea " + 
					" INNER JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_AVALIACAO_DESTAQUE ficha ON ficha.ID_FICHA_AVALIACAO_DESTAQUE = fichaArea.ID_FICHA_DESTAQUE " + 
					" INNER JOIN corporativo.area_avaliacao aa  ON fichaArea.id_area_avaliacao = aa.id_area_avaliacao " + 
					" WHERE ficha.ID_EVENTO_INDICACAO = :idEventoIndicacao ";
		
					if(!areasId.isEmpty())
						sql += "AND " + SQLUtil.gerarStringIn("aa.id_area_avaliacao", areasId);
					
					sql += " ORDER BY aa.nm_area_avaliacao";

		Query query = getEntityManager().createNativeQuery(sql);
		query.setParameter("idEventoIndicacao", idEventoIndicacao);
	
		List<AreaAvaliacao> areas = new ArrayList<>();
		List<Object[]> list = query.getResultList();
		
		for (Object[] row : list) {
			areas.add(new AreaAvaliacao(parseLong(row[0]), parseString(row[1])));
		}
		
		return areas;
	}

}
