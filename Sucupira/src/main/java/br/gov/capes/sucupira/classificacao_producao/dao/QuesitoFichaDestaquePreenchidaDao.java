package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaAvaliacaoDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaquePreenchida;

public class QuesitoFichaDestaquePreenchidaDao extends GenericDao {
	
	private static final long serialVersionUID = 5580600737475078207L;

	public List<QuesitoFichaDestaquePreenchida> findByFichaPreenchida(Long idFicha) {
		
		String sql = "SELECT quesitos.ID_QUESITO_FIC_DEST_PREENCHIDA, quesitos.ID_FICHA_DESTAQUE_PREENCHIDA, quesitos.ID_QUESITO_DESTAQUE_AREA,  " +
				     "quesitos.TX_JUSTIFICATIVA, quesitos.TX_JUSTIFICATIVA_HOMOLOGACAO, " +
					 "parecerArea.ID_PARECER_FICHA_DESTAQUE_AREA, parecerArea.ID_FICHA_DESTAQUE_AREA, parecerArea.NR_ORDEM, parecerArea.DS_PARECER_FICHA_AREA, " + 
				     "quesitoArea.ID_QUESITO_DESTAQUE_AREA as quesitoArea, quesitoArea.NR_ORDEM as ordemQuesitoArea, quesitoArea.IN_EXIBE_PARECER, quesitoArea.IN_EXIBE_JUSTIFICATIVA, quesitoArea.NM_QUESITO " +
					 
					 "FROM PPG_CLASSIFICACAO_PRODUCAO.QUESITO_FIC_DEST_PREENCHIDA quesitos "+
					 "LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.PARECER_FICHA_DESTAQUE_AREA parecerArea ON parecerArea.ID_PARECER_FICHA_DESTAQUE_AREA = quesitos.ID_PARECER_FICHA_DESTAQUE_AREA " +
					 "JOIN PPG_CLASSIFICACAO_PRODUCAO.QUESITO_DESTAQUE_AREA quesitoArea ON quesitoArea.ID_QUESITO_DESTAQUE_AREA = quesitos.ID_QUESITO_DESTAQUE_AREA " +
					 "WHERE quesitos.ID_FICHA_DESTAQUE_PREENCHIDA = :id";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", idFicha);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<QuesitoFichaDestaquePreenchida> quesitos = new ArrayList<>();

		for(Object[] obj : lista){
			int i = 0;
			
			QuesitoFichaDestaquePreenchida quesito = new QuesitoFichaDestaquePreenchida();
			quesito.setId(parseLong(obj[i++]));
			quesito.setFichaPreenchida(new FichaDestaquePreenchida());
			quesito.getFichaPreenchida().setId(parseLong(obj[i++]));
			quesito.setQuesitoArea(new QuesitoFichaDestaqueArea());
			quesito.getQuesitoArea().setId(parseLong(obj[i++]));
			quesito.setJustificativa(parseString(obj[i++]));
			quesito.setJustificativaHomologacao(parseString(obj[i++]));
						
			ParecerFichaDestaqueArea parecerArea = new ParecerFichaDestaqueArea();
			parecerArea.setId(parseLong(obj[i++]));
			parecerArea.setFichaDestaqueArea(new FichaAvaliacaoDestaqueArea());
			parecerArea.getFichaDestaqueArea().setId(parseLong(obj[i++]));
			parecerArea.setOrdem(parseLong(obj[i++]));
			parecerArea.setDescricao(parseString(obj[i++]));
			quesito.setParecerArea(parecerArea);
			
			QuesitoFichaDestaqueArea quesitoArea = new QuesitoFichaDestaqueArea();
			quesitoArea.setId(parseLong(obj[i++]));
			quesitoArea.setOrdem(parseLong(obj[i++]));
			quesitoArea.setExibeParecer(parseBoolean(obj[i++]));
			quesitoArea.setExibeJustificativa(parseBoolean(obj[i++]));
			quesitoArea.setNome(parseString(obj[i++]));
			quesito.setQuesitoArea(quesitoArea);

			
			//			quesito.setParecerArea(parecerArea);
//			
//			ItemFichaDestaquePreenchida item = new ItemFichaDestaquePreenchida();
//			item.setId(parseLong(obj[i++]));
//			item.setQuesitoFichaPreenchida(new QuesitoFichaDestaquePreenchida());
//			item.getQuesitoFichaPreenchida().setId(parseLong(obj[i++]));
//			
//			ItemFichaDestaqueArea itemArea = new ItemFichaDestaqueArea();
//			itemArea.setId(parseLong(obj[i++]));
//			itemArea.setTitulo(parseString(obj[i++]));
//			item.setItemArea(itemArea);
//			
//			ParecerFichaDestaqueArea parecerItemArea = new ParecerFichaDestaqueArea();
//			parecerItemArea.setId(parseLong(obj[i++]));
//			parecerItemArea.setDescricao(parseString(obj[i++]));
//			item.setParecerArea(parecerItemArea);
//			
//			quesito.getItens().add(item);
			
//			if(!quesitos.contains(quesito))
				quesitos.add(quesito);

		}
		
		return quesitos;
	}

}
