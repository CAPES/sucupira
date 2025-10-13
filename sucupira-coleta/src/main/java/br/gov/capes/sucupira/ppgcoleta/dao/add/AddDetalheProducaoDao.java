package br.gov.capes.sucupira.ppgcoleta.dao.add;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;

/**
 * Realiza consultas sobre a entidade {@link AddDetalheProducao}
 * @author Jusabe Samuel
 *
 */
public class AddDetalheProducaoDao extends GenericDao{

	/**
	 * Preenche os detalhes de uma lista de produções
	 * @param producoes
	 */
	public void fillDetalhesProducao(List<AddProducao> producoes){
				 
		String sql = " SELECT addDetalhe.id_add_producao_intelectual, " +
					 " addDetalhe.id_add_producao_detalhe, addDetalhe.nm_item_formulario, " + 
					 " addDetalhe.vl_item_formulario as nm_veiculo, "+
					 " COALESCE(idVeiculo.cd_identificador_veiculo, '') as cd_identificador " + 
					 " FROM ppg_coleta.add_producao_detalhe addDetalhe " +
					 " LEFT JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON (" +
				 	 " veiculo.id_veiculo_publicacao = addDetalhe.id_valor_lista " +
				 	 " AND addDetalhe.id_lista = 45 " +
				 	 " AND addDetalhe.id_tipo_dado = 7 ) " +
				 	 " LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO idVeiculo ON idVeiculo.ID_VEICULO_PUBLICACAO = veiculo.ID_VEICULO_PUBLICACAO " +
					 " WHERE " + SQLUtil.gerarStringInPersistDB("addDetalhe.id_add_producao_intelectual", producoes) +
					 " ORDER BY addDetalhe.id_add_producao_intelectual, addDetalhe.nm_item_formulario ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		
		HashMap<Long, List<AddDetalheProducao>> mapDetalhe = new HashMap<Long, List<AddDetalheProducao>>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			
			long idAddProducao = parseLong(obj[i++]);
			
			AddDetalheProducao addDetalhe =  new AddDetalheProducao();
			addDetalhe.setId(parseLong(obj[i++]));
			addDetalhe.setItemFormulario(parseString(obj[i++]));
			addDetalhe.setValorItem(parseString(obj[i++]));
			String issn = parseString(obj[i++]);
			if(!ValidatorUtil.isEmpty(issn))
				addDetalhe.setValorItem(issn += " / " +addDetalhe.getValorItem());
			
			if(!mapDetalhe.containsKey(idAddProducao))
				mapDetalhe.put(idAddProducao, new ArrayList<AddDetalheProducao>());
			
			List<AddDetalheProducao> listaDetalhe = mapDetalhe.get(idAddProducao);
			if(!listaDetalhe.contains(addDetalhe))
				listaDetalhe.add(addDetalhe);
		}
		
		for(AddProducao p : producoes)
			p.setDetalhes(mapDetalhe.get(p.getId()));
	}
	
	
	/**
	 * Método que retorna os detalhes associados a produção intelectual presente no coleta.
	 * @param idAddProducao
	 * @return
	 */
	public List<AddDetalheProducao> findDetalhesProducao(long idAddProducao){
		
		String sql = " SELECT DISTINCT addDetalhe.id_add_producao_detalhe, addDetalhe.nm_item_formulario, " + 
			 	 " addDetalhe.vl_item_formulario as nm_veiculo, addDetalhe.nr_ordem_item, addDetalhe.ID_TIPO_DADO, "+
			 	 " COALESCE(idVeiculo.cd_identificador_veiculo, '') as cd_identificador " + 
			 	 " FROM ppg_coleta.add_producao_detalhe addDetalhe " +
			 	 " LEFT JOIN PPG_QUALIS.VEICULO_PUBLICACAO veiculo ON (" +
					 	 " veiculo.id_veiculo_publicacao = addDetalhe.id_valor_lista " +
					 	 " AND addDetalhe.id_lista = 45 " +
					 	 " AND addDetalhe.id_tipo_dado = 7 ) " +
				 " LEFT JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO idVeiculo ON idVeiculo.id_identificador_veiculo = veiculo.id_identificador_veiculo " +
				 " WHERE addDetalhe.id_add_producao_intelectual = :idAddProducao " +
				 " ORDER BY addDetalhe.nr_ordem_item ASC ";
	
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("idAddProducao", idAddProducao);
		 List<AddDetalheProducao> detalhes = new ArrayList<AddDetalheProducao>();
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		for(Object[] obj : lista){
			int i = 0;
			AddDetalheProducao addDetalhe =  new AddDetalheProducao();
			addDetalhe.setId(parseLong(obj[i++]));
			addDetalhe.setItemFormulario(parseString(obj[i++]));
			addDetalhe.setValorItem(parseString(obj[i++]));
			addDetalhe.setOrdemItem(parseLong(obj[i++]));
			addDetalhe.setIdTipoDado(parseLong(obj[i++]));
			String issn = parseString(obj[i++]);
			if(!ValidatorUtil.isEmpty(issn))
				addDetalhe.setValorItem(issn += " / " +addDetalhe.getValorItem());
			detalhes.add(addDetalhe);
		}
		
		return detalhes;		
	}	
}
