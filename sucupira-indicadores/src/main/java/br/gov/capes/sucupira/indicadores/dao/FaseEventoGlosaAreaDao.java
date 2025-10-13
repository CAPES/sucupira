package br.gov.capes.sucupira.indicadores.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;

/**
 * Responsável realizar as consultas que diz respeito das fases do eventos e áreas da glosa.
 *
 * @author Alysson Lima
 *
 */
public class FaseEventoGlosaAreaDao extends GenericDao{

	
	/**
	 *  Recupera as fases dos eventos de acordo com o evento e área.
	 *  
	 * @param idArea
	 * @param idEvento
	 * @return
	 */
	public FaseEventoGlosaArea findByAreaEvento(long idArea, long idEvento){
		String hql = "SELECT fase " +
				"FROM FaseEventoGlosaArea fase " +
				"WHERE fase.evento.id = :idEvento " +
				"AND fase.area.id = :idArea ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		q.setParameter("idArea", idArea);
		
		FaseEventoGlosaArea fase = (FaseEventoGlosaArea) q.getSingleResult();
		
		return fase;
	}
	
	/**
	 * Recupera as fases de acordo com o evento.
	 * 
	 * @param idEvento
	 * @return
	 */
	public List<FaseEventoGlosaArea> findByEvento(long idEvento){
		String hql = " SELECT fase " +
				"FROM FaseEventoGlosaArea fase " +
				"WHERE fase.evento.id = :idEvento " +
				"ORDER BY fase.area.nome ASC";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<FaseEventoGlosaArea> fases = (List<FaseEventoGlosaArea>)q.getResultList();
		
		return fases;
	}
	
	public boolean permitidoRemoverAcesso(FaseEventoGlosaArea fase){		
		String sql = 
				" SELECT HIS.ID_HISTORICO_GLOSA_PRODUCAO " +
				" FROM ppg_painel_indicadores.historico_glosa_producao his " +
				" INNER JOIN ppg_coleta.add_producao_intelectual p ON P.ID_ADD_PRODUCAO_INTELECTUAL = HIS.ID_ADD_PRODUCAO_INTELECTUAL " +
				" INNER JOIN ppg_coleta.add_foto_programa pro ON PRO.ID_ADD_FOTO_PROGRAMA = P.ID_ADD_FOTO_PROGRAMA " +
				" INNER JOIN ppg_painel_indicadores.fase_evento_glosa_area fase ON FASE.ID_AREA_AVALIACAO = PRO.ID_AREA_AVALIACAO " +
				" WHERE FASE.ID_FASE_EVENTO_GLOSA_AREA = :idFase " +
				" AND FASE.ID_EVENTO_GLOSA = :idEvento " +
				" AND FASE.ID_AREA_AVALIACAO = :idArea";
						
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFase", fase.getId());
		q.setParameter("idEvento", fase.getEvento().getId());
		q.setParameter("idArea", fase.getArea().getId());
						
		return q.getResultList().isEmpty();
	}
	
	/**
	 * Responsável por recuperar as áreas de avaliação associadas a um evento de glosa.
	 * 
	 * @param idEvento
	 * @return
	 */
	public List<AreaAvaliacao> findAreasByEvento(long idEvento){
		String sql = "SELECT a.id_area_avaliacao, a.nm_area_avaliacao " +
				"FROM ppg_painel_indicadores.fase_evento_glosa_area f " +
				"JOIN corporativo.area_avaliacao a " +
				"	ON f.id_area_avaliacao = a.id_area_avaliacao " +
				"WHERE f.id_evento_glosa = :idEvento " +
				"ORDER BY a.nm_area_avaliacao ASC";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idEvento", idEvento);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		
		for(Object[] obj: lista){
			int i = 0;
			
			AreaAvaliacao area = new AreaAvaliacao();
			area.setId(parseLong(obj[i++]));
			area.setNome(parseString(obj[i++]));
			
			areas.add(area);
		}
		
		return areas;
	}
	
}
