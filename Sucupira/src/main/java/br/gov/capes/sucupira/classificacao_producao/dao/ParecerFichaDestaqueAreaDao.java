package br.gov.capes.sucupira.classificacao_producao.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.ParecerFichaDestaqueArea;
import br.gov.capes.sucupira.classificacao_producao.dominio.QuesitoFichaDestaqueArea;

public class ParecerFichaDestaqueAreaDao extends GenericDao {

	private static final long serialVersionUID = -6715924107784155050L;

	public List<ParecerFichaDestaqueArea> findByQuesito(Long idQuesito) {
		String sql = "SELECT parecer.ID_PARECER_FICHA_DESTAQUE_AREA, parecer.NR_ORDEM as parecerOrdem, parecer.DS_PARECER_FICHA_AREA, " +
					 "quesito.ID_QUESITO_DESTAQUE_AREA as quesitoArea, quesito.NR_ORDEM, quesito.NM_QUESITO, quesito.IN_EXIBE_JUSTIFICATIVA, quesito.IN_EXIBE_PARECER " +
					 "FROM PPG_CLASSIFICACAO_PRODUCAO.PARECER_FICHA_DESTAQUE_AREA parecer " +
					 "LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.FICHA_DESTAQUE_AREA ficha ON ficha.ID_FICHA_DESTAQUE_AREA = parecer.ID_FICHA_DESTAQUE_AREA " + 
					 "JOIN PPG_CLASSIFICACAO_PRODUCAO.QUESITO_DESTAQUE_AREA quesito ON quesito.ID_QUESITO_DESTAQUE_AREA = parecer.ID_QUESITO_DESTAQUE_AREA " +
					 "WHERE parecer.ID_QUESITO_DESTAQUE_AREA = :id";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", idQuesito);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<ParecerFichaDestaqueArea> pareceres = new ArrayList<>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ParecerFichaDestaqueArea p = new ParecerFichaDestaqueArea();
			p.setId(parseLong(obj[i++]));
			p.setOrdem(parseLong(obj[i++]));
			p.setDescricao(parseString(obj[i++]));
			
			QuesitoFichaDestaqueArea quesito = new QuesitoFichaDestaqueArea();
			quesito.setId(parseLong(obj[i++]));
			quesito.setOrdem(parseLong(obj[i++]));
			quesito.setNome(parseString(obj[i++]));
			quesito.setExibeJustificativa(parseBoolean(obj[i++]));
			quesito.setExibeParecer(parseBoolean(obj[i++]));
			
			pareceres.add(p);
		}
		
		return pareceres;
	}
	
	public List<ParecerFichaDestaqueArea> findByFicha(Long idFicha) {
		String sql = "SELECT parecer.ID_PARECER_FICHA_DESTAQUE_AREA, parecer.NR_ORDEM as parecerOrdem, parecer.DS_PARECER_FICHA_AREA, " +
					 "quesito.ID_QUESITO_DESTAQUE_AREA, quesito.NR_ORDEM, quesito.NM_QUESITO, quesito.IN_EXIBE_PARECER, quesito.IN_EXIBE_JUSTIFICATIVA " + 
	
					 "FROM PPG_CLASSIFICACAO_PRODUCAO.PARECER_FICHA_DESTAQUE_AREA parecer " +
					 "LEFT JOIN PPG_CLASSIFICACAO_PRODUCAO.QUESITO_DESTAQUE_AREA quesito ON quesito.ID_QUESITO_DESTAQUE_AREA = parecer.ID_QUESITO_DESTAQUE_AREA " +
					 "WHERE parecer.ID_FICHA_DESTAQUE_AREA = :id";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("id", idFicha);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();
		List<ParecerFichaDestaqueArea> pareceres = new ArrayList<>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			ParecerFichaDestaqueArea p = new ParecerFichaDestaqueArea();
			p.setId(parseLong(obj[i++]));
			p.setOrdem(parseLong(obj[i++]));
			p.setDescricao(parseString(obj[i++]));
			
			QuesitoFichaDestaqueArea quesito = new QuesitoFichaDestaqueArea();
			quesito.setId(parseLong(obj[i++]));
			quesito.setOrdem(parseLong(obj[i++]));
			quesito.setNome(parseString(obj[i++]));
			quesito.setExibeParecer(parseBoolean(obj[i++]));
			quesito.setExibeJustificativa(parseBoolean(obj[i++]));
			p.setQuesitoDestaqueArea(quesito);
			
			pareceres.add(p);
		}
		
		return pareceres;
	}

}
