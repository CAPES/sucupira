package br.gov.capes.sucupira.qualis.dao;

import br.gov.capes.arq.dao.GenericDao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
public class QualisDao extends GenericDao{
	
	private final String AREA = "@AREA";
	
	private final String CONCLUIDO = String.valueOf(TipoSituacaoFaseEventoArea.CONCLUIDO);
	
	private final String PUBLICADO = String.valueOf(TipoSituacaoFaseEventoArea.PUBLICADO);
	
	private String ultimasClassificacoesIndependenteDoEvento = "SELECT " +
			"c.id_veiculo_publicacao AS id_veiculo_publicacao, f.id_area_avaliacao,  " +
			"MAX(c.id_classificacao_veiculo) AS id_classificacao_veiculo, " +
			"MAX(f.id_situacao_fase_evento_area) " +
			"FROM ppg_qualis.classificacao_veiculo c " +
			"JOIN ppg_qualis.fase_evento_area f " +
			"  ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
			"JOIN ppg_qualis.situacao_fase_evento_area s " +
			"  ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
			"JOIN ppg_qualis.acesso_veiculo_publicacao acesso " +
			"	ON f.id_fase_evento_area = acesso.id_evento_area_avaliacao " +
			"		AND c.id_veiculo_publicacao = acesso.id_veiculo_publicacao " +
			"WHERE f.id_area_avaliacao = " + AREA + " " +
			"AND s.id_tp_sit_fase_evento_area IN (" + CONCLUIDO + "," + PUBLICADO + ") " +
			"AND acesso.in_acesso_coordenador = 1 " +
			"GROUP BY c.id_veiculo_publicacao, f.id_area_avaliacao";
	
	
	private String ultimasClassificacoesProducaoIndependenteDoEvento = "SELECT " +
			"cp.id_producao_intelectual AS id_producao_intelectual, f.id_area_avaliacao,  " +
			"MAX(cp.id_classificacao_producao) AS id_classificacao_producao, " +
			"MAX(f.id_situacao_fase_evento_area) " +
			"FROM ppg_qualis.classificacao_producao cp " +
			"JOIN ppg_qualis.fase_evento_area f " +
			"  ON cp.id_evento_area_avaliacao = f.id_fase_evento_area " +
			"JOIN ppg_qualis.situacao_fase_evento_area s " +
			"  ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
			"JOIN ppg_qualis.acesso_producao_intelectual acesso " +
			"	ON f.id_fase_evento_area = acesso.id_fase_evento_area " +
			"		AND cp.id_producao_intelectual = acesso.id_producao_intelectual " +
			"WHERE f.id_area_avaliacao = " + AREA +
			"AND s.id_tp_sit_fase_evento_area IN (" + CONCLUIDO + "," + PUBLICADO + ") " +
			"AND acesso.in_acesso_coordenador = 1 " +
			"GROUP BY cp.id_producao_intelectual, f.id_area_avaliacao";
	
	private String ultimasClassificacoesDoUltimoEvento = 
			"SELECT id_veiculo_publicacao, id_classificacao_veiculo " +
			"FROM ppg_qualis.classificacao_veiculo c " +
			"JOIN ppg_qualis.fase_evento_area f " +
			"  ON c.id_evento_area_avaliacao = f.id_fase_evento_area " +
			"WHERE c.id_evento_area_avaliacao = ( " +
			"	SELECT MAX(f.id_fase_evento_area) " +
			"	FROM ppg_qualis.fase_evento_area f " +
			"	JOIN ppg_qualis.situacao_fase_evento_area s " +
			"	  ON f.id_situacao_fase_evento_area = s.id_situacao_fase_evento_area " +
			"	WHERE f.id_area_avaliacao = " + AREA +
			"	AND s.id_tp_sit_fase_evento_area IN (" + CONCLUIDO + "," + PUBLICADO + ")" +
			")";

	private String listaEventos = "SELECT evento.ID_EVENTO_CLASSIFICACAO , evento.NM_EVENTO_CLASSIFICACAO , " +
			"areaAval.ID_AREA_AVALIACAO , areaAval.NM_AREA_AVALIACAO ," +
			"documento.ID_DOCUMENTO, documento.NM_ARQUIVO" +
			"	FROM PPG_CLASSIFICACAO_PRODUCAO.QUALIS_EVENTO qualisEvento" +
			"	JOIN PPG_CLASSIFICACAO_PRODUCAO.EVENTO_CLASSIFICACAO evento ON evento.ID_EVENTO_CLASSIFICACAO = qualisEvento.ID_EVENTO_CLASSIFICACAO" +
			"	JOIN PPG_CLASSIFICACAO_PRODUCAO.CLIENTELA_AVALIACAO clientela ON clientela.ID_EVENTO_CLASSIFICACAO = evento.ID_EVENTO_CLASSIFICACAO" +
			"	JOIN CORPORATIVO.AREA_AVALIACAO areaAval ON areaAval.ID_AREA_AVALIACAO = clientela.ID_AREA_AVALIACAO" +
			"	JOIN DOC.DOCUMENTO documento ON documento.ID_DOCUMENTO = qualisEvento.ID_DOCUMENTO" +
			"	JOIN CORPORATIVO.TIPO_DOCUMENTO tpDocumento ON tpDocumento.ID_TIPO_DOCUMENTO = documento.ID_TIPO_DOCUMENTO";
	public String getUltimasClassificacoes(long idArea){
		return ultimasClassificacoesIndependenteDoEvento.replace(AREA, String.valueOf(idArea));
	}

	public String getListaEventos(){
		return listaEventos;
	}
	public String getUltimasClassificacoesProducao(long idArea){
		return ultimasClassificacoesProducaoIndependenteDoEvento.replace(AREA, String.valueOf(idArea));
	}
	
	
}