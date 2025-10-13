package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO;

public class RelatorioLinhaPesquisaProjetoConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 5358718829706891515L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			" SELECT P.ID_PROGRAMA,  " + 
			"        P.CD_PROGRAMA_PPG,  " + 
			"        P.NM_PROGRAMA,  " + 
			"        AA.NM_AREA_AVALIACAO,  " + 
			"        IES.SG_INSTITUICAO_ENSINO,  " + 
			"        PES_IES.NM_PESSOA AS NOME_IES,  " + 
			"        LP.ID_LINHA_PESQUISA AS ID_LINHA_PESQUISA," + 
			"        LP.NM_LINHA_PESQUISA AS NOME_LINHA_PESQUISA," +
			"        ACP.ID_AREA_CONCENTRACAO_PROGRAMA," +
			"        ACP.NM_AREA_CONCENTRACAO_PROGRAMA AS AREA_CONCENTRACAO," + 
			"        TO_CHAR(LP.DH_INICIO, 'DD/MM/YYYY') AS DATA_INICIO_LINHA," + 
			"        TO_CHAR(LP.DH_FIM, 'DD/MM/YYYY') AS DATA_FIM_LINHA," + 
			"        PP.ID_PROJETO_PESQUISA,  " + 
			"        PP.NM_PROJETO,  " + 
			"        TO_CHAR(PP.DT_INICIO, 'DD/MM/YYYY') AS DT_INICIO_PROJETO,  " + 
			"        NP.NM_NATUREZA_PROJETO,  " + 
			"        TSP.NM_TIPO_SITUACAO_PROJETO,  " + 
			"        TO_CHAR(PPS.DT_SITUACAO, 'DD/MM/YYYY') AS DT_SITUACAO,  " + 
			"        TO_CHAR(PLP.DT_INICIO, 'DD/MM/YYYY') AS DATA_INICIO_LINHA_PROJETO " + 
			"   FROM PPG_GESTAO.PROGRAMA_PPG P  " + 
			"        INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL  " + 
			"        INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO  " + 
			"        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES.IN_IES_PRINCIPAL = 1  " + 
			"        INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO  " + 
			"        INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO  " + 
			"        INNER JOIN PPG_ONLINE.PROJETO_PESQUISA PP ON PP.ID_PROGRAMA = P.ID_PROGRAMA  " + 
			"        INNER JOIN PPG_ONLINE.NATUREZA_PROJETO NP ON NP.ID_NATUREZA_PROJETO = PP.ID_NATUREZA_PROJETO  " + 
			"        INNER JOIN PPG_ONLINE.PROJETO_PESQUISA_SITUACAO PPS ON PPS.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA  " + 
			"        INNER JOIN PPG_ONLINE.TIPO_SITUACAO_PROJETO TSP ON TSP.ID_TIPO_SITUACAO_PROJETO = PPS.ID_TIPO_SITUACAO_PROJETO " + 
			"        INNER JOIN PPG_ONLINE.PROJETO_LINHA_PESQUISA PLP ON PLP.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA" + 
			"        INNER JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PLP.ID_LINHA_PESQUISA " + 
			"        LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = LP.ID_AREA_CONCENTRACAO_PROGRAMA" + 
			"  WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma)  " + 
			"    AND (:idPrograma > 0 " + 
			"         OR EXISTS (SELECT 1" + 
			"                      FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES2" + 
			"                     WHERE PROG_IES2.ID_PROGRAMA = P.ID_PROGRAMA" + 
			"                       AND PROG_IES2.ID_INSTITUICAO_ENSINO = :idIes)) " + 
			"    AND (EXTRACT(YEAR FROM LP.DH_INICIO) <= :ano" + 
			"         AND LP.DH_FIM IS NULL OR EXTRACT(YEAR FROM LP.DH_FIM) >= :ano) " + 
			"  	 AND PPS.ID_PROJETO_PESQUISA_SITUACAO = 	" +
			"		(SELECT MAX(max_id.id_projeto_pesquisa_situacao) AS maior_id_situacao" + 
			"  			FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_id" + 
			"  			WHERE max_id.id_projeto_pesquisa       = PP.id_projeto_pesquisa" + 
			"  			AND (TRUNC(max_id.DT_SITUACAO), max_id.ID_TIPO_SITUACAO_PROJETO) =" + 
			"    	(SELECT TRUNC(max_tipo.DT_SITUACAO)," + 
			"      		MAX(max_tipo.ID_TIPO_SITUACAO_PROJETO)" + 
			"    		FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_tipo" + 
			"    		WHERE max_tipo.id_projeto_pesquisa = PP.id_projeto_pesquisa" + 
			"    AND TRUNC(max_tipo.DT_SITUACAO)    =" + 
			"      (SELECT TRUNC(MAX(max_date.dt_situacao))" + 
			"      		FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO max_date" + 
			"      		WHERE max_date.id_projeto_pesquisa           = PP.id_projeto_pesquisa" + 
			"      		AND EXTRACT(YEAR FROM max_date.DT_SITUACAO) <= :ano" + 
			"      		GROUP BY max_date.ID_PROJETO_PESQUISA )" + 
			"    		GROUP BY max_tipo.ID_PROJETO_PESQUISA," + 
			"      		TRUNC(max_tipo.DT_SITUACAO))" + 
			"  			GROUP BY max_id.id_projeto_pesquisa )" + 
			"	AND (EXTRACT (year from PPS.DT_SITUACAO) = :ano OR (PPS.ID_TIPO_SITUACAO_PROJETO != :tipoProjetoDesativado AND PPS.ID_TIPO_SITUACAO_PROJETO != :tipoProjetoConcluido))";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		query.setParameter("tipoProjetoDesativado", SituacaoProjeto.DESATIVADO);
		query.setParameter("tipoProjetoConcluido", SituacaoProjeto.CONCLUIDO);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioLinhaPesquisaProjetoConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdLinhaPesquisa(parseLong(resultado[i++]));
			registro.setNomeLinhaPesquisa(parseString(resultado[i++]));
			registro.setIdAreaConcentracao(parseLong(resultado[i++]));
			registro.setNomeAreaConcentracao(parseString(resultado[i++]));
			registro.setDataInicioLinha(parseString(resultado[i++]));
			registro.setDataFimLinha(parseString(resultado[i++]));
			registro.setIdProjetoPesquisa(parseLong(resultado[i++]));
			registro.setNomeProjeto(parseString(resultado[i++]));
			registro.setDataInicioProjeto(parseString(resultado[i++]));
			registro.setNaturezaProjeto(parseString(resultado[i++]));
			registro.setSituacao(parseString(resultado[i++]));
			registro.setDataSituacao(parseString(resultado[i++]));
			registro.setDataInicioProjetoLinha(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
