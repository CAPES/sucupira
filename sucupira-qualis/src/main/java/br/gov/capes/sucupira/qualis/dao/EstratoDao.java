package br.gov.capes.sucupira.qualis.dao;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.comum.ppg_qualis.adapter.dao.IEstratoDao;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.EstratoAdapter;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;

/**
 * Dao responsável pelas consultas sobre estrato
 * @author Jusabe Samuel
 */
public class EstratoDao extends GenericDao implements IEstratoDao{

	/**
	 * Retorna todos os estratos agrupados pelo subtipo de produção
	 * @param idsSubtipo
	 * @return
	 */
	public Map<SubtipoProducao, List<Estrato>> findBySubtipos(long... idsSubtipo){
		
		StringBuilder sql = new StringBuilder(
					 " SELECT DISTINCT estrato.id_estrato, estrato.sg_estrato, " +
					 " subtipo.id_tp_subtp_producao, subtipo.nm_tp_subtp_producao " +
					 " FROM ppg_qualis.estrato estrato " +
					 " JOIN ppg_online.tp_subtp_producao subtipo ON subtipo.id_tp_subtp_producao = estrato.id_tp_subtp_producao " +
					 " WHERE estrato.nr_estrato > 0 ");
		
		if(isNotEmpty(idsSubtipo)){
			sql.append(" AND " + SQLUtil.gerarStringIn("subtipo.id_tp_subtp_producao", idsSubtipo));
		}

		sql.append(" ORDER BY estrato.sg_estrato ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		
		Map<SubtipoProducao, List<Estrato>> mapa = new HashMap<>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			Estrato estrato = new Estrato();
			estrato.setId(parseLong(obj[i++]));
			estrato.setSigla(parseString(obj[i++]));
			estrato.setSubtipo(new SubtipoProducao(parseLong(obj[i++])));
			estrato.getSubtipo().setNome(parseString(obj[i++]));
			
			if(!mapa.containsKey(estrato.getSubtipo())){
				mapa.put(estrato.getSubtipo(), new ArrayList<Estrato>());
			}
			
			mapa.get(estrato.getSubtipo()).add(estrato);
		}
		
		return mapa;
		
	}
	
	public List<EstratoAdapter> findBySubTipo(long idSubTipo) {
		String hql = " SELECT e.id, e.sigla " +
					" FROM Estrato e " +
					" WHERE e.subtipo.id = :idSubTipo ";
		
		Query q = getEntityManager().createQuery(hql);
		q.setParameter("idSubTipo", idSubTipo);
		
		List<EstratoAdapter> estratos = new ArrayList<EstratoAdapter>();
		
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			Estrato e = new Estrato();
			e.setId((Long) obj[0]);
			e.setSigla((String)obj[1]);
			
			estratos.add(e);
		}
		
		return estratos;
	}
	
	public List<Estrato> findListBySubtipos(long... idsSubtipo){
		
		StringBuilder sql = new StringBuilder(
					 " SELECT DISTINCT estrato.id_estrato, estrato.sg_estrato, " +
					 " subtipo.id_tp_subtp_producao, subtipo.nm_tp_subtp_producao " +
					 " FROM ppg_qualis.estrato estrato " +
					 " JOIN ppg_online.tp_subtp_producao subtipo ON subtipo.id_tp_subtp_producao = estrato.id_tp_subtp_producao " +
					 " WHERE estrato.nr_estrato > 0 ");
		
		if(isNotEmpty(idsSubtipo)){
			sql.append(" AND " + SQLUtil.gerarStringIn("subtipo.id_tp_subtp_producao", idsSubtipo));
		}

		sql.append(" ORDER BY estrato.sg_estrato ");
		
		Query q = getEntityManager().createNativeQuery(sql.toString());
		
		List<Estrato> estratos = new ArrayList<Estrato>();

		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;			
			Estrato estrato = new Estrato();
			estrato.setId(parseLong(obj[i++]));
			estrato.setSigla(parseString(obj[i++]));
			estrato.setSubtipo(new SubtipoProducao(parseLong(obj[i++])));
			estrato.getSubtipo().setNome(parseString(obj[i++]));			
			
			estratos.add(estrato);
		}
		
		return estratos;
		
	}
	
}
