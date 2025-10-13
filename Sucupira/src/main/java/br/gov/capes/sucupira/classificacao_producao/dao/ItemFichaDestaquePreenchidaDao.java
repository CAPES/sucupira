package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.ItemFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;

public class ItemFichaDestaquePreenchidaDao extends GenericDao {
	
	private static final long serialVersionUID = 1868456165705492741L;

	public List<ItemFichaDestaquePreenchida> findByQuesitoFichaPreenchida(Long idQuesito) {
		
		String sql = "SELECT item.ID_ITEM_FIC_DEST_PREENCHIDA, " + 
				"parecerArea.ID_PARECER_FICHA_DESTAQUE_AREA, parecerArea.NR_ORDEM as parecerOrdem, parecerArea.DS_PARECER_FICHA_AREA, " + 
				"itemArea.ID_ITEM_FICHA_DESTAQUE_AREA, itemArea.ID_QUESITO_DESTAQUE_AREA, itemArea.ID_ITEM_FICHA_DESTAQUE, itemArea.DS_TITULO_ITEM_DESTAQUE_AREA, itemArea.NR_ORDEM, " +
				"quesito.ID_QUESITO_FIC_DEST_PREENCHIDA, quesito.TX_JUSTIFICATIVA, quesito.TX_JUSTIFICATIVA_HOMOLOGACAO "+
				
				"FROM PPG_CLASSIFICACAO_PRODUCAO.ITEM_FIC_DEST_PREENCHIDA item " + 
				"LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.PARECER_FICHA_DESTAQUE_AREA parecerArea ON parecerArea.ID_PARECER_FICHA_DESTAQUE_AREA = item.ID_PARECER_FICHA_DESTAQUE_AREA " + 
				"JOIN PPG_CLASSIFICACAO_PRODUCAO.ITEM_FICHA_DESTAQUE_AREA itemArea ON itemArea.ID_ITEM_FICHA_DESTAQUE_AREA = item.ID_ITEM_FICHA_DESTAQUE_AREA " +
				"JOIN PPG_CLASSIFICACAO_PRODUCAO.QUESITO_FIC_DEST_PREENCHIDA quesito ON quesito.ID_QUESITO_FIC_DEST_PREENCHIDA = item.ID_QUESITO_FIC_DEST_PREENCHIDA " +
				"WHERE item.ID_QUESITO_FIC_DEST_PREENCHIDA = :id";

		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", idQuesito);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<ItemFichaDestaquePreenchida> itens = new ArrayList<>();

		for(Object[] obj : lista){
			int i = 0;

			ItemFichaDestaquePreenchida item = new ItemFichaDestaquePreenchida();
			item.setId(parseLong(obj[i++]));
			
			ParecerFichaDestaqueArea parecer = new ParecerFichaDestaqueArea();
			parecer.setId(parseLong(obj[i++]));
			parecer.setOrdem(parseLong(obj[i++]));
			parecer.setDescricao(parseString(obj[i++]));
			
			ItemFichaDestaqueArea itemArea = new ItemFichaDestaqueArea();
			itemArea.setId(parseLong(obj[i++]));
			itemArea.setQuesitoArea(new QuesitoFichaDestaqueArea());
			itemArea.getQuesitoArea().setId(parseLong(obj[i++]));
			itemArea.setItemDestaque(new ItemFichaDestaque());
			itemArea.getItemDestaque().setId(parseLong(obj[i++]));
			itemArea.setTitulo(parseString(obj[i++]));
			itemArea.setOrdem(parseLong(obj[i++]));
			
			QuesitoFichaDestaquePreenchida quesito = new QuesitoFichaDestaquePreenchida();
			quesito.setId(parseLong(obj[i++]));
			quesito.setJustificativa(parseString(obj[i++]));
			quesito.setJustificativaHomologacao(parseString(obj[i++]));

			item.setParecerArea(parecer);
			item.setItemArea(itemArea);
			item.setQuesitoFichaPreenchida(quesito);
			
			itens.add(item);
		}
		
		return itens;
	}

}
