package br.gov.capes.sucupira.avaliacao.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Query;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.arq.util.SQLUtil;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;

/**
 * Cuida das consultas envolvendo a entidade {@link FichaPreenchidaQualidade}
 * @author Jusabe Samuel
 */
public class FichaPreenchidaQualidadeDao extends GenericDao{

	/**
	 * Responsável por recuperar todos os {@link FichaPreenchidaQualidade} de uma {@link FichaAvaliacao}
	 * @param idPreenchimentoFicha
	 * @return
	 */
	public List<FichaPreenchidaQualidade> findByPreenchimentoFicha(long idPreenchimentoFicha) {
		String sql = " SELECT qualidade.ID_FICHA_PREENCHIDA_QUALIDADE, " +
					 "		  ficha.ID_FICHA_AVALIACAO, " +
					 "		  ficha.ID_GRUPO_CONCEITO_QUESITO, " +
					 "		  qualidade.ID_FICHA_AREA_AVALIACAO, " +
					 "		  fichaQuesito.ID_FICHA_AREA_QUESITO, " +
					 "		  fichaQuesito.VL_PESO, " +
					 "		  conceito.ID_ITEM_GRUPO_CONCEITO as idConceitoAvaliacao, " +
					 "		  conceito.NM_ITEM_GRUPO_CONCEITO  as nmConceitoAvaliacao, " +
					 "		  conceitoRecon.ID_ITEM_GRUPO_CONCEITO  as idConceitoRecon, " +
					 "		  conceitoRecon.NM_ITEM_GRUPO_CONCEITO  as nmConceitoRecon, " +
					 "		  quesito.ID_QUESITO_FICHA_AVALIACAO, " +
					 "		  quesito.NM_QUESITO_FICHA_AVALIACAO, " +
					 "		  quesito.NR_ORDEM, " +
					 "		  quesito.IN_PONDERAVEL, " +
					 "		  quesito.VL_PESO_MAXIMO, " +
					 "		  quesito.VL_PESO_MINIMO, " +
					 "		  quesito.ID_GRUPO_CONCEITO_ITEM " +
					 " FROM PPG_AVALIACAO.FICHA_PREENCHIDA_QUALIDADE qualidade " +
					 "	LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceito ON conceito.ID_ITEM_GRUPO_CONCEITO = qualidade.ID_CONCEITO_AVALIACAO " +
					 "	LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoRecon ON conceitoRecon.ID_ITEM_GRUPO_CONCEITO = qualidade.ID_CONCEITO_RECONSIDERACAO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = qualidade.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "	JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = qualidade.ID_QUESITO_FICHA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AREA_QUESITO fichaQuesito ON fichaQuesito.ID_FICHA_AREA_QUESITO = qualidade.ID_FICHA_AREA_QUESITO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = qualidade.ID_FICHA_AVALIACAO " +
					 " WHERE preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = :preenc " +
					 "	AND quesito.IN_EXCELENCIA = :excelencia " +
					 " ORDER BY quesito.NR_ORDEM ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("preenc", idPreenchimentoFicha);
		q.setParameter("excelencia", Boolean.FALSE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();		
		List<FichaPreenchidaQualidade> quesitos = new ArrayList<FichaPreenchidaQualidade>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			FichaPreenchidaQualidade qualidade = new FichaPreenchidaQualidade();
			
			qualidade.setId(parseLong(obj[i++]));
			
			qualidade.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			qualidade.getPreenchimentoFicha().setId(idPreenchimentoFicha);
			
			qualidade.setFichaAvaliacao(new FichaAvaliacao());
			qualidade.getFichaAvaliacao().setId(parseLong(obj[i++]));
			qualidade.getFichaAvaliacao().setGrupoConceito(new GrupoConceito());
			qualidade.getFichaAvaliacao().getGrupoConceito().setId(parseLong(obj[i++]));
			
			qualidade.setFichaAreaAvaliacao(new FichaAreaAvaliacao());
			qualidade.getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
			
			qualidade.setQuesito(new FichaAreaQuesito());
			qualidade.getQuesito().setId(parseLong(obj[i++]));
			qualidade.getQuesito().setPeso(parseDouble(obj[i++]));
			
			qualidade.setConceitoComissao(new ItemGrupoConceito(parseLong(obj[i++])));
			qualidade.getConceitoComissao().setNome(parseString(obj[i++]));
			
			qualidade.setConceitoReconsideracao(new ItemGrupoConceito(parseLong(obj[i++])));
			qualidade.getConceitoReconsideracao().setNome(parseString(obj[i++]));
			
			qualidade.setQuesitoFicha(new QuesitoFichaAvaliacao());
			qualidade.getQuesitoFicha().setId(parseLong(obj[i++]));
			qualidade.getQuesitoFicha().setNome(parseString(obj[i++]));
			qualidade.getQuesitoFicha().setOrdem(parseLong(obj[i++]));
			qualidade.getQuesitoFicha().setPonderavel(parseBoolean(obj[i++]));
			qualidade.getQuesitoFicha().setPesoMaximo(parseDouble(obj[i++]));
			qualidade.getQuesitoFicha().setPesoMinimo(parseDouble(obj[i++]));
			qualidade.getQuesitoFicha().setGrupo(new GrupoConceito());
			qualidade.getQuesitoFicha().getGrupo().setId(parseLong(obj[i++]));
			
			if (!quesitos.contains(qualidade))
				quesitos.add(qualidade);
		}
		
		return quesitos;
	}
	
	/**
	 * Responsável por recuperar todos os {@link FichaPreenchidaQualidade} de uma {@link FichaAvaliacao}
	 * @param idPreenchimentoFicha
	 * @return
	 */
	public Map<FichaAvaliacaoPreenchida, List<FichaPreenchidaQualidade>> findByPreenchimentoFicha(List<Long> idsPreenchimentoFicha) {
		String sql = " SELECT preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA, " +
					 "		  qualidade.ID_FICHA_PREENCHIDA_QUALIDADE, " +
					 "		  ficha.ID_FICHA_AVALIACAO, " +
					 "		  ficha.ID_GRUPO_CONCEITO_QUESITO, " +
					 "		  qualidade.ID_FICHA_AREA_AVALIACAO, " +
					 "		  fichaQuesito.ID_FICHA_AREA_QUESITO, " +
					 "		  fichaQuesito.VL_PESO, " +
					 "		  conceito.ID_ITEM_GRUPO_CONCEITO as idConceitoAvaliacao, " +
					 "		  conceito.NM_ITEM_GRUPO_CONCEITO  as nmConceitoAvaliacao, " +
					 "		  conceitoRecon.ID_ITEM_GRUPO_CONCEITO  as idConceitoRecon, " +
					 "		  conceitoRecon.NM_ITEM_GRUPO_CONCEITO  as nmConceitoRecon, " +
					 "		  quesito.ID_QUESITO_FICHA_AVALIACAO, " +
					 "		  quesito.NM_QUESITO_FICHA_AVALIACAO, " +
					 "		  quesito.NR_ORDEM, " +
					 "		  quesito.IN_PONDERAVEL, " +
					 "		  quesito.VL_PESO_MAXIMO, " +
					 "		  quesito.VL_PESO_MINIMO, " +
					 "		  quesito.ID_GRUPO_CONCEITO_ITEM " +
					 " FROM PPG_AVALIACAO.FICHA_PREENCHIDA_QUALIDADE qualidade " +
					 "	LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceito ON conceito.ID_ITEM_GRUPO_CONCEITO = qualidade.ID_CONCEITO_AVALIACAO " +
					 "	LEFT JOIN PPG_AVALIACAO.ITEM_GRUPO_CONCEITO conceitoRecon ON conceitoRecon.ID_ITEM_GRUPO_CONCEITO = qualidade.ID_CONCEITO_RECONSIDERACAO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO_PREENCHIDA preenchimento ON preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA = qualidade.ID_FICHA_AVALIACAO_PREENCHIDA " +
					 "	JOIN PPG_AVALIACAO.QUESITO_FICHA_AVALIACAO quesito ON quesito.ID_QUESITO_FICHA_AVALIACAO = qualidade.ID_QUESITO_FICHA_AVALIACAO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AREA_QUESITO fichaQuesito ON fichaQuesito.ID_FICHA_AREA_QUESITO = qualidade.ID_FICHA_AREA_QUESITO " +
					 "	JOIN PPG_AVALIACAO.FICHA_AVALIACAO ficha ON ficha.ID_FICHA_AVALIACAO = qualidade.ID_FICHA_AVALIACAO " +
					 " WHERE quesito.IN_EXCELENCIA = :excelencia " +
					 "	AND "+ SQLUtil.gerarStringIn("preenchimento.ID_FICHA_AVALIACAO_PREENCHIDA", idsPreenchimentoFicha) +
					 " ORDER BY quesito.NR_ORDEM ";
		
		Query q = getEntityManager().createNativeQuery(sql);
		q.setParameter("excelencia", Boolean.FALSE);
		
		@SuppressWarnings("unchecked")
		List<Object[]> lista = q.getResultList();		
		Map<FichaAvaliacaoPreenchida,List<FichaPreenchidaQualidade>> quesitos = new HashMap<FichaAvaliacaoPreenchida,List<FichaPreenchidaQualidade>>();
		
		for(Object[] obj : lista){
			int i = 0;
			
			FichaAvaliacaoPreenchida preenchimento = new FichaAvaliacaoPreenchida();
			preenchimento.setId(parseLong(obj[i++]));
			
			if (!quesitos.containsKey(preenchimento))
				quesitos.put(preenchimento, new ArrayList<FichaPreenchidaQualidade>());
			
			FichaPreenchidaQualidade qualidade = new FichaPreenchidaQualidade();
			
			qualidade.setId(parseLong(obj[i++]));
			qualidade.setFichaAvaliacao(new FichaAvaliacao());
			qualidade.getFichaAvaliacao().setId(parseLong(obj[i++]));
			qualidade.getFichaAvaliacao().setGrupoConceito(new GrupoConceito());
			qualidade.getFichaAvaliacao().getGrupoConceito().setId(parseLong(obj[i++]));
			
			qualidade.setFichaAreaAvaliacao(new FichaAreaAvaliacao());
			qualidade.getFichaAreaAvaliacao().setId(parseLong(obj[i++]));
			
			qualidade.setQuesito(new FichaAreaQuesito());
			qualidade.getQuesito().setId(parseLong(obj[i++]));
			qualidade.getQuesito().setPeso(parseDouble(obj[i++]));
			
			qualidade.setConceitoComissao(new ItemGrupoConceito(parseLong(obj[i++])));
			qualidade.getConceitoComissao().setNome(parseString(obj[i++]));
			
			qualidade.setConceitoReconsideracao(new ItemGrupoConceito(parseLong(obj[i++])));
			qualidade.getConceitoReconsideracao().setNome(parseString(obj[i++]));
			
			qualidade.setQuesitoFicha(new QuesitoFichaAvaliacao());
			qualidade.getQuesitoFicha().setId(parseLong(obj[i++]));
			qualidade.getQuesitoFicha().setNome(parseString(obj[i++]));
			qualidade.getQuesitoFicha().setOrdem(parseLong(obj[i++]));
			qualidade.getQuesitoFicha().setPonderavel(parseBoolean(obj[i++]));
			qualidade.getQuesitoFicha().setPesoMaximo(parseDouble(obj[i++]));
			qualidade.getQuesitoFicha().setPesoMinimo(parseDouble(obj[i++]));
			qualidade.getQuesitoFicha().setGrupo(new GrupoConceito());
			qualidade.getQuesitoFicha().getGrupo().setId(parseLong(obj[i++]));
			
			if (!quesitos.get(preenchimento).contains(qualidade))
				quesitos.get(preenchimento).add(qualidade);
		}
		
		return quesitos;
	}
	
}
