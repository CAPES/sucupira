package br.gov.capes.sucupira.qualis.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadoraVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * Responsável realizar as consultas que diz respeito às bases indexadoras.
 *
 * @author Thalisson Muriel
 *
 */
public class BaseIndexadoraDao extends GenericDao{
	
	public Map<VeiculoPublicacao, BaseIndexadoraVeiculo> findByBaseAno(long idBase, int ano){
		String sql = "SELECT ID_BASE_INDEXADORA_VEICULO, VL_BASE_INDEXADORA_ANO, ID_VEICULO_PUBLICACAO " +
				"FROM PPG_QUALIS.BASE_INDEXADORA_VEICULO " +
				"WHERE ID_BASE_INDEXADORA = :idBase " +
				"AND AN_BASE_CLASSIFICACAO = :ano";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idBase", idBase);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<VeiculoPublicacao, BaseIndexadoraVeiculo> mapaBasesVeiculos = new HashMap<VeiculoPublicacao, BaseIndexadoraVeiculo>();
		
		for(int i = 0; i < lista.size(); i++){
			BaseIndexadoraVeiculo bv = new BaseIndexadoraVeiculo();
			VeiculoPublicacao v = new VeiculoPublicacao();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			bv.setId(parseLong(obj[j++]));
			bv.setValorBaseAno(parseString(obj[j++]));
			v.setId(parseLong(obj[j++]));
			
			mapaBasesVeiculos.put(v, bv);
		}
		
		return mapaBasesVeiculos;
	}
	
	/**
	 * 
	 * @param idEvento
	 * @param veiculos
	 * @param bases
	 * @return
	 */
	public Map<VeiculoPublicacao, List<BaseIndexadora>> findByEventoVeiculos(long idFaseEvento, List<VeiculoPublicacao> veiculos, List<BaseIndexadora> bases){
		boolean whereVeiculos = !ValidatorUtil.isEmpty(veiculos);
		boolean whereBase = !ValidatorUtil.isEmpty(bases);
		
		String sql = "SELECT acesso.id_veiculo_publicacao, base.id_base_indexadora, " +
				"base.nm_base_indexadora, biv.vl_base_indexadora_ano " +
				"FROM ppg_qualis.acesso_veiculo_publicacao acesso " +
				"JOIN ppg_qualis.fase_evento_area fase " +
				"	ON acesso.id_evento_area_avaliacao = fase.id_fase_evento_area " +
				"		AND fase.id_fase_evento_area = :idFaseEvento " +
				"JOIN ppg_qualis.base_indexadora_veiculo biv " +
				"	ON acesso.id_veiculo_publicacao = biv.id_veiculo_publicacao " +
				"JOIN ppg_qualis.base_indexadora base " +
				"	ON biv.id_base_indexadora = base.id_base_indexadora ";
		
		if(whereVeiculos)
			sql += "AND " + SQLUtil.gerarStringInPersistDB("biv.id_veiculo_publicacao", veiculos);
		
		if(whereBase)
			sql += "AND " + SQLUtil.gerarStringInPersistDB("base.id_base_indexadora", bases);
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idFaseEvento", idFaseEvento);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<VeiculoPublicacao, List<BaseIndexadora>> veiculosBase = new HashMap<VeiculoPublicacao, List<BaseIndexadora>>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			BaseIndexadora b = new BaseIndexadora();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId(parseLong(obj[j++]));
			
			b.setId(parseLong(obj[j++]));
			b.setNome(parseString(obj[j++]));
			b.setValor(parseString(obj[j++]));
			
			if(!veiculosBase.containsKey(v))
				veiculosBase.put(v, new ArrayList<BaseIndexadora>());
			
			if(!veiculosBase.get(v).contains(b))
				veiculosBase.get(v).add(b);
		}
		
		return veiculosBase;
	}
	
	/**
	 * 
	 * @param ano
	 * @param idsVeiculos
	 * @return
	 */
	public Map<VeiculoPublicacao, List<BaseIndexadora>> findByVeiculos(int ano, List<VeiculoPublicacao> idsVeiculos){
		String sql = "SELECT v.id_veiculo_publicacao, base.id_base_indexadora, " +
				"base.nm_base_indexadora, biv.vl_base_indexadora_ano " +
				"FROM ppg_qualis.veiculo_publicacao v " +
				"JOIN ppg_qualis.base_indexadora_veiculo biv " +
				"	ON v.id_veiculo_publicacao = biv.id_veiculo_publicacao " +
				"JOIN ppg_qualis.base_indexadora base " +
				"	ON biv.id_base_indexadora = base.id_base_indexadora " +
				"WHERE biv.an_base_classificacao = :ano " +
				"AND " + SQLUtil.gerarStringInPersistDB("v.id_veiculo_publicacao", idsVeiculos) +
				"ORDER BY v.ds_titulo_padronizado";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("ano", ano);
		
		@SuppressWarnings("unchecked")
		List<Object> lista = q.getResultList();
		
		Map<VeiculoPublicacao, List<BaseIndexadora>> veiculosBase = new HashMap<VeiculoPublicacao, List<BaseIndexadora>>();
		
		for(int i = 0; i < lista.size(); i++){
			VeiculoPublicacao v = new VeiculoPublicacao();
			BaseIndexadora b = new BaseIndexadora();
			
			Object[] obj = (Object[]) lista.get(i);
			int j = 0;
			
			v.setId(parseLong(obj[j++]));
			
			b.setId(parseLong(obj[j++]));
			b.setNome(parseString(obj[j++]));
			b.setValor(parseString(obj[j++]));
			
			if(!veiculosBase.containsKey(v))
				veiculosBase.put(v, new ArrayList<BaseIndexadora>());
			
			if(!veiculosBase.get(v).contains(b))
				veiculosBase.get(v).add(b);
		}
		
		return veiculosBase;
	}

}