package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProducaoIntelectualConferenciaDTO;

public class RelatorioProducaoIntelectualConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = -2384274573453154783L;

	public static final long PUBLICADO = 6;
	public static final long CONCLUIDO = 7;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			" WITH QUALIS AS (SELECT IFPV.ID_PRODUCAO_INTELECTUAL," + 
			" 					     IDENTIFICADOR.CD_IDENTIFICADOR_VEICULO AS ISSN," + 
			" 				         VEICULO.DS_TITULO_PADRONIZADO AS TITULO_QUALIS," + 
			" 				         E.SG_ESTRATO AS ESTRATO" + 
			" 				    FROM PPG_ONLINE.PRODUCAO PROD" + 
			" 					     INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROD.ID_INSTITUICAO_ENSINO " + 
			" 					     INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PROD.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
			"						 INNER JOIN PPG_GESTAO.PROGRAMA_PPG PROG ON PROD.ID_PROGRAMA = PROG.ID_PROGRAMA " + 
			"     					 INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON PROG.ID_AREA_CONHECIMENTO_ATUAL = AC.ID_AREA_CONHECIMENTO " + 
			"     					 INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AC.ID_AREA_AVALIACAO = AA.ID_AREA_AVALIACAO " +		
			" 				         INNER JOIN PPG_ONLINE.ITEM_FORM_PRODUCAO_VALOR IFPV ON PROD.ID_PRODUCAO_INTELECTUAL = IFPV.ID_PRODUCAO_INTELECTUAL" + 
			" 				         INNER JOIN PPG_ONLINE.ITEM_FORMULARIO_PRODUCAO IFP ON IFP.ID_ITEM_FORMULARIO_PRODUCAO = IFPV.ID_ITEM_FORMULARIO_PRODUCAO" + 
			" 				         INNER JOIN PPG_QUALIS.VEICULO_PUBLICACAO VEICULO ON VEICULO.ID_VEICULO_PUBLICACAO = IFPV.ID_VALOR_CLASSE" + 
			" 				         INNER JOIN PPG_QUALIS.IDENTIFICADOR_VEICULO IDENTIFICADOR  ON IDENTIFICADOR.ID_IDENTIFICADOR_VEICULO = VEICULO.ID_IDENTIFICADOR_VEICULO" + 
			" 					     LEFT JOIN (SELECT CV.ID_VEICULO_PUBLICACAO," + 
			" 						 				   FEA.ID_AREA_AVALIACAO, " +
			" 								           MAX(CV.ID_CLASSIFICACAO_VEICULO) AS ID_CLASSIFICACAO_VEICULO" + 
			" 								      FROM PPG_QUALIS.CLASSIFICACAO_VEICULO CV" + 
			"									  JOIN PPG_QUALIS.FASE_EVENTO_AREA FEA ON CV.ID_EVENTO_AREA_AVALIACAO = FEA.ID_FASE_EVENTO_AREA " +
			" 								     WHERE CV.ID_TP_SUBTP_PRODUCAO = :idSubtipoProducaoPeriodicos" + 
			" 								       AND EXISTS (SELECT 1 " + 
			" 								                     FROM PPG_QUALIS.FASE_EVENTO_AREA FEA" + 
			" 								                          INNER JOIN PPG_QUALIS.ANO_EVENTO_CLASSIFICACAO AEC ON AEC.ID_EVENTO_CLASSIFICACAO = FEA.ID_EVENTO_CLASSIFICACAO" + 
			" 								                          INNER JOIN PPG_QUALIS.SITUACAO_FASE_EVENTO_AREA SFEA ON FEA.ID_SITUACAO_FASE_EVENTO_AREA = SFEA.ID_SITUACAO_FASE_EVENTO_AREA " + 
			" 								                    WHERE FEA.ID_FASE_EVENTO_AREA = CV.ID_EVENTO_AREA_AVALIACAO" + 
			" 								                      AND SFEA.ID_TP_SIT_FASE_EVENTO_AREA IN (:publicado, :concluido)" + 
			" 								                      AND AEC.AN_EVENTO_CLASSIFICACAO = :ano)" + 
			" 								     GROUP BY CV.ID_VEICULO_PUBLICACAO, FEA.ID_AREA_AVALIACAO) ULTIMA_CLASSIFICACAO ON (ULTIMA_CLASSIFICACAO.ID_VEICULO_PUBLICACAO = VEICULO.ID_VEICULO_PUBLICACAO" +
			"																														 AND  ULTIMA_CLASSIFICACAO.ID_AREA_AVALIACAO = AA.ID_AREA_AVALIACAO) " +
			" 				         LEFT JOIN PPG_QUALIS.CLASSIFICACAO_VEICULO CV ON CV.ID_CLASSIFICACAO_VEICULO = ULTIMA_CLASSIFICACAO.ID_CLASSIFICACAO_VEICULO" + 
			" 					     LEFT JOIN PPG_QUALIS.ESTRATO E ON CV.ID_ESTRATO = E.ID_ESTRATO " + 
			" 				   WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR PROD.ID_PROGRAMA = :idPrograma) " + 
			" 				     AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			" 				     AND EXTRACT(YEAR FROM PROD.DT_PRODUCAO) = :ano" + 
			" 				     AND IFP.ID_LISTA = :idLista" + 
			" 				     AND IFP.ID_TIPO_DADO_ITEM_FORMULARIO = :idTipoDadoAutocomplete)" + 
			" SELECT P.ID_PROGRAMA, " + 
			"        P.CD_PROGRAMA_PPG, " + 
			"        P.NM_PROGRAMA, " + 
			"        AA.NM_AREA_AVALIACAO, " + 
			"        IES.SG_INSTITUICAO_ENSINO, " + 
			"        PES_IES.NM_PESSOA AS NOME_IES, " + 
			"        EXTRACT(YEAR FROM PROD.DT_PRODUCAO) AS ANO_PRODUCAO, " + 
			"        PROD.ID_PRODUCAO_INTELECTUAL, " + 
			"        PROD.NM_PRODUCAO, " + 
			"        CASE " + 
			"          WHEN PROD.IN_TRAB_VINCULADO = 1 " + 
			"          THEN 'Sim' " + 
			"          ELSE 'Não' " + 
			"        END AS VINCULADO_TCC_CONCLUIDO, " + 
			"        CASE " + 
			"          WHEN PROD.IN_IMPORTADA_LATTES = 1 " + 
			"          THEN 'Sim' " + 
			"          ELSE 'Não' " + 
			"        END AS IMPORTADO_LATTES, " + 
			"        CASE " + 
			"          WHEN PROD.IN_CONSISTENCIA = 1 " + 
			"          THEN 'Não' " + 
			"          ELSE 'Sim' " + 
			"        END AS INCONSISTENTE, " + 
			"        TP_PROD.NM_TP_PRODUCAO, " + 
			"        STP_PROD.NM_TP_SUBTP_PRODUCAO, " + 
			"        ACP.NM_AREA_CONCENTRACAO_PROGRAMA, " + 
			"        LP.NM_LINHA_PESQUISA, " + 
			"        PP.NM_PROJETO, " + 
			"        CASE " + 
			"          WHEN A.ID_REL_AUTOR IS NOT NULL " + 
			"          THEN PES_AUTOR.NM_PESSOA " + 
			"          ELSE A.NM_AUTOR " + 
			"        END AS NM_AUTOR, " + 
			"        CASE " + 
			"          WHEN A.ID_REL_AUTOR IS NOT NULL " + 
			"          THEN (CASE WHEN TPP_AUTOR.ID_TIPO_PAPEL = :tipoPapelPosDoc THEN 'Pós-Doc' ELSE TPP_AUTOR.DS_TIPO_PAPEL END) " + 
			"          ELSE 'Sem categoria' " + 
			"        END AS CATEGORIA, " + 
			"        CASE " + 
			"          WHEN RELEV.NR_ORDEM IS NULL OR RELEV.NR_ORDEM > 5 " + 
			"          THEN 'Não' " + 
			"          ELSE 'Sim' " + 
			"        END AS PROD_RELEVANTE," + 
			"        Q.ISSN," + 
			"        Q.TITULO_QUALIS," + 
			"        Q.ESTRATO" + 
			"   FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"        INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"        INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"        INNER JOIN PPG_ONLINE.PRODUCAO PROD ON PROD.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"        INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROD.ID_INSTITUICAO_ENSINO " + 
			"        INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"        INNER JOIN PPG_ONLINE.TP_PRODUCAO TP_PROD ON TP_PROD.ID_TP_PRODUCAO = PROD.ID_TP_PRODUCAO  " + 
			"        INNER JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO STP_PROD ON STP_PROD.ID_TP_SUBTP_PRODUCAO = PROD.ID_TP_SUBTP_PRODUCAO " + 
			"        LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = PROD.ID_AREA_CONCENTRACAO_PROGRAMA " + 
			"        LEFT JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PROD.ID_LINHA_PESQUISA " + 
			"        LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA PP ON PP.ID_PROJETO_PESQUISA = PROD.ID_PROJETO_PESQUISA " + 
			"        INNER JOIN PPG_ONLINE.AUTOR A ON A.ID_PRODUCAO_INTELECTUAL = PROD.ID_PRODUCAO_INTELECTUAL " + 
			"        LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP_AUTOR ON RP_AUTOR.ID_RELACIONAMENTO = A.ID_REL_AUTOR " + 
			"        LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_AUTOR ON PP_AUTOR.ID_PAPEL_PESSOA = RP_AUTOR.ID_SUB_PAPEL " + 
			"        LEFT JOIN CORPORATIVO.PESSOA PES_AUTOR ON PES_AUTOR.ID_PESSOA = PP_AUTOR.ID_PESSOA " + 
			"        LEFT JOIN CORPORATIVO.TIPO_PAPEL_PESSOA TPP_AUTOR ON TPP_AUTOR.ID_TIPO_PAPEL = PP_AUTOR.ID_TIPO_PAPEL " + 
			"        LEFT JOIN PPG_ONLINE.RELEVANCIA_PRODUCAO RELEV ON RELEV.ID_PRODUCAO_INTELECTUAL = PROD.ID_PRODUCAO_INTELECTUAL" + 
			"        LEFT JOIN QUALIS Q ON Q.ID_PRODUCAO_INTELECTUAL = PROD.ID_PRODUCAO_INTELECTUAL" + 
			"  WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"    AND (:idIes IS NULL " + 
			"         OR :idIes = 0 " + 
			"         OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " + 
			"         OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"    AND EXTRACT(YEAR FROM PROD.DT_PRODUCAO) = :ano " + 
			"    AND TP_PROD.ID_TP_PRODUCAO <> :tipoProducaoTCC " + 
			"    AND PROD.DH_EXCLUSAO IS NULL " + 
			"    AND (:idTipoProducao IS NULL OR :idTipoProducao = 0 OR :idTipoProducao = TP_PROD.ID_TP_PRODUCAO) " + 
			"    AND (:idSubTipoProducao IS NULL OR :idSubTipoProducao = 0 OR :idSubTipoProducao = STP_PROD.ID_TP_SUBTP_PRODUCAO) " + 
			"    AND A.NR_ORDEM = (SELECT MIN(A2.NR_ORDEM) " + 
			"                        FROM PPG_ONLINE.AUTOR A2 " + 
			"                       WHERE A2.ID_PRODUCAO_INTELECTUAL = A.ID_PRODUCAO_INTELECTUAL)";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioProducaoIntelectualConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idTipoProducao, Long idSubTipoProducao, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		//Variáveis
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		query.setParameter("idTipoProducao", (idTipoProducao == null ? 0 : idTipoProducao));
		query.setParameter("idSubTipoProducao", (idSubTipoProducao == null ? 0 : idSubTipoProducao));
		//Constantes
		query.setParameter("tipoPapelPosDoc", TipoPapelPessoa.TIPO_PAPEL_PESQUISADOR);
		query.setParameter("tipoProducaoTCC", TipoProducao.TRABALHO_CONCLUSAO);
		query.setParameter("idTipoDadoAutocomplete", TipoDadoItemFormulario.AUTOCOMPLETE);
		query.setParameter("concluido", CONCLUIDO);
		query.setParameter("publicado", PUBLICADO);
		query.setParameter("idLista", ListaValorItem.ID_VEICULO);
		query.setParameter("idSubtipoProducaoPeriodicos", SubtipoProducao.ARTIGO_EM_PERIODICO);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioProducaoIntelectualConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioProducaoIntelectualConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioProducaoIntelectualConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioProducaoIntelectualConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setAnoProducao(parseLong(resultado[i++]));
			registro.setIdProducao(parseLong(resultado[i++]));
			registro.setNomeProducao(parseString(resultado[i++]));
			registro.setVinculadoTCC(parseString(resultado[i++]));
			registro.setImportadoLattes(parseString(resultado[i++]));
			registro.setInconsistente(parseString(resultado[i++]));
			registro.setTipoProducao(parseString(resultado[i++]));
			registro.setSubtipoProducao(parseString(resultado[i++]));
			registro.setAreaConcentracao(parseString(resultado[i++]));
			registro.setLinhaPesquisa(parseString(resultado[i++]));
			registro.setProjeto(parseString(resultado[i++]));
			registro.setNomeAutorPrincipal(parseString(resultado[i++]));
			registro.setCategoriaAutorPrincipal(parseString(resultado[i++]));
			registro.setProducaoRelevante(parseString(resultado[i++]));
			registro.setIssn(parseString(resultado[i++]));
			registro.setTitulo(parseString(resultado[i++]));
			registro.setEstrato(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
