package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;

public class ItemFichaDestaqueAreaDao extends GenericDao {
	
	private static final long serialVersionUID = 1713916734974685562L;

	public List<ItemFichaDestaqueArea> findByQuesitoArea(Long idQuesito) {
		
		String sql = "SELECT item.ID_ITEM_FICHA_DESTAQUE_AREA, item.DS_TITULO_ITEM_DESTAQUE_AREA, item.NR_ORDEM " + 
					 "FROM PPG_CLASSIFICACAO_PRODUCAO.ITEM_FICHA_DESTAQUE_AREA item " + 
					 "WHERE item.ID_QUESITO_DESTAQUE_AREA = :id";

		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", idQuesito);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<ItemFichaDestaqueArea> itens = new ArrayList<>();

		for(Object[] obj : lista){
			int i = 0;
			
			ItemFichaDestaqueArea item = new ItemFichaDestaqueArea();
			item.setId(parseLong(obj[i++]));
			item.setTitulo(parseString(obj[i++]));
			item.setOrdem(parseLong(obj[i++]));
			itens.add(item);
		}
		
		return itens;
	}

}
