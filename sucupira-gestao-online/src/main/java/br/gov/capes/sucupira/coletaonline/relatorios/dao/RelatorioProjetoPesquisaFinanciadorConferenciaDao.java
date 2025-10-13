package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dominio.SituacaoProjeto;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO;

public class RelatorioProjetoPesquisaFinanciadorConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 2225733843351323865L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			"SELECT P.ID_PROGRAMA,   " + 
			"       P.CD_PROGRAMA_PPG,   " + 
			"       P.NM_PROGRAMA,   " + 
			"       AA.NM_AREA_AVALIACAO,   " + 
			"       IES.SG_INSTITUICAO_ENSINO,   " + 
			"       PES_IES.NM_PESSOA AS NOME_IES,   " + 
			"       PP.ID_PROJETO_PESQUISA,   " + 
			"       PP.NM_PROJETO,   " + 
			"       TO_CHAR(PP.DT_INICIO, 'DD/MM/YYYY') AS DT_INICIO_PROJETO,   " + 
			"       NP.NM_NATUREZA_PROJETO,   " + 
			"       TSP.NM_TIPO_SITUACAO_PROJETO,   " + 
			"       TO_CHAR(PPS.DT_SITUACAO, 'DD/MM/YYYY') AS DT_SITUACAO,   " + 
			"       (SELECT LISTAGG(TO_CHAR(PLP.DT_INICIO, 'DD/MM/YYYY'), ' | ') WITHIN GROUP (ORDER BY LP.NM_LINHA_PESQUISA)  " + 
			"          FROM PPG_ONLINE.PROJETO_LINHA_PESQUISA PLP   " + 
			"               INNER JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PLP.ID_LINHA_PESQUISA  " + 
			"         WHERE PLP.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA" +
			"       AND ((EXTRACT(YEAR FROM PLP.DT_INICIO) <= :ano) AND LP.DH_FIM IS NULL OR EXTRACT(YEAR FROM LP.DH_FIM) = :ano)) AS DH_INICIO_LINHA_PESQUISA,  " + 
			"       (SELECT LISTAGG(LP.NM_LINHA_PESQUISA, ' | ') WITHIN GROUP (ORDER BY LP.NM_LINHA_PESQUISA)  " + 
			"          FROM PPG_ONLINE.PROJETO_LINHA_PESQUISA PLP   " + 
			"               INNER JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PLP.ID_LINHA_PESQUISA  " + 
			"         WHERE PLP.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA" +
			"       AND ((EXTRACT(YEAR FROM PLP.DT_INICIO) <= :ano) AND LP.DH_FIM IS NULL OR EXTRACT(YEAR FROM LP.DH_FIM) = :ano)) AS NM_LINHA_PESQUISA,   " + 
			"       (SELECT LISTAGG(X.NM_AREA_CONCENTRACAO_PROGRAMA, ' | ') WITHIN GROUP (ORDER BY X.NM_AREA_CONCENTRACAO_PROGRAMA) " + 
			"          FROM (SELECT DISTINCT ACP.NM_AREA_CONCENTRACAO_PROGRAMA, PLP.ID_PROJETO_PESQUISA " + 
			"                  FROM PPG_ONLINE.PROJETO_LINHA_PESQUISA PLP  " + 
			"                       INNER JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PLP.ID_LINHA_PESQUISA " + 
			"                       INNER JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = LP.ID_AREA_CONCENTRACAO_PROGRAMA) X " +
			"         WHERE PP.ID_PROJETO_PESQUISA = X.ID_PROJETO_PESQUISA) AS NM_AREA_CONCENTRACAO_PROGRAMA, " + 
			"       PES_FINANCIADOR.NM_PESSOA,  " + 
			"       NATFIN.NM_NATUREZA_FINANCIAMENTO,  " + 
			"       TIRFIN.DS_TIPO_IDENTIFICADOR,  " + 
			"       PES_FINANCIADOR.DS_IDENTIFICADOR_REGISTRADO,  " + 
			"       CASE  " + 
			"         WHEN TAF.IN_ESTRANGEIRO = 1  " + 
			"         THEN 'Sim'  " + 
			"         ELSE 'Não'  " + 
			"       END AS FINANCIADOR_ESTRANGEIRO,  " + 
			"       TO_CHAR(AFP.DH_INICIO, 'DD/MM/YYYY') AS DT_INICIO_FINANCIADOR,  " + 
			"       TO_CHAR(AFP.DH_FIM, 'DD/MM/YYYY') AS DT_FIM_FINANCIADOR  " + 
			"  FROM PPG_GESTAO.PROGRAMA_PPG P   " + 
			"       INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL   " + 
			"       INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO   " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES.IN_IES_PRINCIPAL = 1   " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO   " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO   " + 
			"       INNER JOIN PPG_ONLINE.PROJETO_PESQUISA PP ON PP.ID_PROGRAMA = P.ID_PROGRAMA   " + 
			"       INNER JOIN PPG_ONLINE.NATUREZA_PROJETO NP ON NP.ID_NATUREZA_PROJETO = PP.ID_NATUREZA_PROJETO   " + 
			"       INNER JOIN PPG_ONLINE.PROJETO_PESQUISA_SITUACAO PPS ON PPS.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA   " + 
			"       INNER JOIN PPG_ONLINE.TIPO_SITUACAO_PROJETO TSP ON TSP.ID_TIPO_SITUACAO_PROJETO = PPS.ID_TIPO_SITUACAO_PROJETO " + 
			"       INNER JOIN PPG_ONLINE.AGENCIA_FOMENTO_PROJETO AFP ON AFP.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA  " + 
			"                                                       AND EXTRACT(YEAR FROM AFP.DH_INICIO) <= :ano  " + 
			"                                                       AND (AFP.DH_FIM IS NULL OR EXTRACT(YEAR FROM AFP.DH_FIM) >= :ano)  " + 
			"       LEFT JOIN PPG_ONLINE.AGENCIA_FOMENTO_PROGRAMA AFPRO ON AFPRO.ID_PROGRAMA_FINANCIADOR = AFP.ID_PROGRAMA_FINANCIADOR  " + 
			"       LEFT JOIN PPG_GESTAO.AGENCIA_FOMENTO AF ON AF.ID_AGENCIA_FOMENTO = AFPRO.ID_AGENCIA_FOMENTO  " + 
			"       LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_FINANCIADOR ON PP_FINANCIADOR.ID_PAPEL_PESSOA = AF.ID_AGENCIA_FOMENTO  " + 
			"       LEFT JOIN CORPORATIVO.PESSOA PES_FINANCIADOR ON PES_FINANCIADOR.ID_PESSOA = PP_FINANCIADOR.ID_PESSOA  " + 
			"       LEFT JOIN PPG_ONLINE.NATUREZA_FINANCIAMENTO NATFIN ON NATFIN.ID_NATUREZA_FINANCIAMENTO = AFP.ID_NATUREZA_FINANCIAMENTO  " + 
			"       LEFT JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO TIRFIN ON TIRFIN.ID_TIPO_IDENTIFICADOR = PES_FINANCIADOR.ID_TIPO_IDENTIFICADOR  " + 
			"       LEFT JOIN PPG_GESTAO.TIPO_AGENCIA_FOMENTO TAF ON TAF.ID_TIPO_AGENCIA_FOMENTO = AF.ID_TIPO_AGENCIA_FOMENTO  " + 
			"  WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma)   " + 
			"   AND (:idPrograma > 0 " + 
			"         OR EXISTS (SELECT 1" + 
			"                      FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES2" + 
			"                     WHERE PROG_IES2.ID_PROGRAMA = P.ID_PROGRAMA" + 
			"                       AND PROG_IES2.ID_INSTITUICAO_ENSINO = :idIes)) " +  
			"   AND (:idLinhaPesquisa IS NULL   " + 
			"        OR :idLinhaPesquisa = 0   " + 
			"        OR EXISTS (SELECT 1   " + 
			"                     FROM PPG_ONLINE.PROJETO_LINHA_PESQUISA PLP   " + 
			"                    WHERE PLP.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA   " + 
			"                      AND PLP.ID_LINHA_PESQUISA = :idLinhaPesquisa))  " + 
			"   AND PPS.ID_PROJETO_PESQUISA_SITUACAO = (SELECT MAX(MAX_ID.ID_PROJETO_PESQUISA_SITUACAO)  " + 
			"                                             FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO MAX_ID   " + 
			"                                            WHERE MAX_ID.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA   " + 
			" 	                                          AND (TRUNC(MAX_ID.DT_SITUACAO), MAX_ID.ID_TIPO_SITUACAO_PROJETO)   " + 
			" 	                                              = (SELECT TRUNC(MAX_TIPO.DT_SITUACAO),   " + 
			" 	                                                        MAX(MAX_TIPO.ID_TIPO_SITUACAO_PROJETO)   " + 
			" 		                                               FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO MAX_TIPO   " + 
			" 		                                              WHERE MAX_TIPO.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA   " + 
			" 		                                                AND TRUNC(MAX_TIPO.DT_SITUACAO) = (SELECT TRUNC(MAX(MAX_DATE.DT_SITUACAO))   " + 
			" 			                                                                                 FROM PPG_ONLINE.PROJETO_PESQUISA_SITUACAO MAX_DATE   " + 
			" 			                                                                                WHERE MAX_DATE.ID_PROJETO_PESQUISA = PP.ID_PROJETO_PESQUISA   " + 
			"                                                                                              AND EXTRACT(YEAR FROM MAX_DATE.DT_SITUACAO) <= :ano   " + 
			" 			                                                                                GROUP BY MAX_DATE.ID_PROJETO_PESQUISA)   " + 
			" 		                                              GROUP BY MAX_TIPO.ID_PROJETO_PESQUISA, TRUNC(MAX_TIPO.DT_SITUACAO))   " + 
			"                                            GROUP BY MAX_ID.ID_PROJETO_PESQUISA)  " + 
			"   AND (TSP.ID_TIPO_SITUACAO_PROJETO NOT IN (:idTipoDesativado, :idTipoConcluido)   " + 
			" 	    OR EXTRACT(YEAR FROM PPS.DT_SITUACAO) = :ano)  ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idLinhaPesquisa, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		// Variável
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		query.setParameter("idLinhaPesquisa", (idLinhaPesquisa == null ? 0 : idLinhaPesquisa));
		// Fixo
		query.setParameter("idTipoDesativado", new Long(SituacaoProjeto.DESATIVADO));
		query.setParameter("idTipoConcluido", new Long(SituacaoProjeto.CONCLUIDO));
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioProjetoPesquisaFinanciadorConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdProjeto(parseLong(resultado[i++]));
			registro.setNomeProjeto(parseString(resultado[i++]));
			registro.setDataInicioProjeto(parseString(resultado[i++]));
			registro.setNatureza(parseString(resultado[i++]));
			registro.setSituacao(parseString(resultado[i++]));
			registro.setDataSituacao(parseString(resultado[i++]));
			registro.setDataInicioLinha(parseString(resultado[i++]));
			registro.setLinhaPesquisa(parseString(resultado[i++]));
			registro.setAreaConcentracao(parseString(resultado[i++]));
			registro.setNomeFinanciador(parseString(resultado[i++]));
			registro.setNaturezaFinanciador(parseString(resultado[i++]));
			registro.setTipoDocumentoFinanciador(parseString(resultado[i++]));
			registro.setNumeroDocumentoFinanciador(parseString(resultado[i++]));
			registro.setFinanciadorEstrangeiro(parseString(resultado[i++]));
			registro.setDataInicioFinanciador(parseString(resultado[i++]));
			registro.setDataFimFinanciador(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
