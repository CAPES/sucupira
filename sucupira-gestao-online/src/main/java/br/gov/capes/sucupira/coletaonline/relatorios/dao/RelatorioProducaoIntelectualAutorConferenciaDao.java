package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioProducaoIntelectualAutorConferenciaDTO;

public class RelatorioProducaoIntelectualAutorConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 9167547501838107247L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			"SELECT P.ID_PROGRAMA, " + 
			"       P.CD_PROGRAMA_PPG, " + 
			"       P.NM_PROGRAMA, " + 
			"       AA.NM_AREA_AVALIACAO, " + 
			"       IES.SG_INSTITUICAO_ENSINO, " + 
			"       PES_IES.NM_PESSOA AS NOME_IES, " + 
			"       EXTRACT(YEAR FROM PROD.DT_PRODUCAO) AS ANO_PRODUCAO, " + 
			"       PROD.ID_PRODUCAO_INTELECTUAL, " + 
			"       PROD.NM_PRODUCAO, " + 
			"       CASE " + 
			"         WHEN PROD.IN_TRAB_VINCULADO = 1 " + 
			"         THEN 'Sim' " + 
			"         ELSE 'Não' " + 
			"       END AS VINCULADO_TCC_CONCLUIDO, " + 
			"       CASE " + 
			"         WHEN PROD.IN_IMPORTADA_LATTES = 1 " + 
			"         THEN 'Sim' " + 
			"         ELSE 'Não' " + 
			"       END AS IMPORTADO_LATTES, " + 
			"       CASE " + 
			"         WHEN PROD.IN_CONSISTENCIA = 1 " + 
			"         THEN 'Não' " + 
			"         ELSE 'Sim' " + 
			"       END AS INCONSISTENTE, " + 
			"       TP_PROD.NM_TP_PRODUCAO, " + 
			"       STP_PROD.NM_TP_SUBTP_PRODUCAO, " + 
			"       ACP.NM_AREA_CONCENTRACAO_PROGRAMA, " + 
			"       LP.NM_LINHA_PESQUISA, " + 
			"       PP.NM_PROJETO, " + 
			"       CASE " + 
			"         WHEN A.ID_REL_AUTOR IS NOT NULL " + 
			"         THEN PES_AUTOR.ID_PESSOA " + 
			"       END AS ID_PESSOA_AUTOR, " + 
			"       CASE " + 
			"         WHEN A.ID_REL_AUTOR IS NOT NULL " + 
			"         THEN PES_AUTOR.NM_PESSOA " + 
			"         ELSE A.NM_AUTOR " + 
			"       END AS NM_AUTOR, " + 
			"       A.NR_ORDEM, " + 
			"       CASE " + 
			"         WHEN A.ID_REL_AUTOR IS NOT NULL " + 
			"         THEN (CASE WHEN TPP_AUTOR.ID_TIPO_PAPEL = :tipoPapelPosDoc THEN 'Pós-Doc' ELSE TPP_AUTOR.DS_TIPO_PAPEL END) " + 
			"         ELSE 'Sem categoria' " + 
			"       END AS CATEGORIA, " + 
			"       CASE " + 
			"         WHEN RELEV.NR_ORDEM IS NULL OR RELEV.NR_ORDEM > 5 " + 
			"         THEN 'Não' " + 
			"         ELSE 'Sim' " + 
			"       END AS PROD_RELEVANTE " + 
			"  FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"       INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"       INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " +
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
			"       INNER JOIN PPG_ONLINE.PRODUCAO PROD ON PROD.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROD.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN PPG_ONLINE.TP_PRODUCAO TP_PROD ON TP_PROD.ID_TP_PRODUCAO = PROD.ID_TP_PRODUCAO  " + 
			"       INNER JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO STP_PROD ON STP_PROD.ID_TP_SUBTP_PRODUCAO = PROD.ID_TP_SUBTP_PRODUCAO " + 
			"       LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = PROD.ID_AREA_CONCENTRACAO_PROGRAMA " + 
			"       LEFT JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PROD.ID_LINHA_PESQUISA " + 
			"       LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA PP ON PP.ID_PROJETO_PESQUISA = PROD.ID_PROJETO_PESQUISA " + 
			"       INNER JOIN PPG_ONLINE.AUTOR A ON A.ID_PRODUCAO_INTELECTUAL = PROD.ID_PRODUCAO_INTELECTUAL " + 
			"       LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP_AUTOR ON RP_AUTOR.ID_RELACIONAMENTO = A.ID_REL_AUTOR " + 
			"       LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_AUTOR ON PP_AUTOR.ID_PAPEL_PESSOA = RP_AUTOR.ID_SUB_PAPEL " + 
			"       LEFT JOIN CORPORATIVO.PESSOA PES_AUTOR ON PES_AUTOR.ID_PESSOA = PP_AUTOR.ID_PESSOA " + 
			"       LEFT JOIN CORPORATIVO.TIPO_PAPEL_PESSOA TPP_AUTOR ON TPP_AUTOR.ID_TIPO_PAPEL = PP_AUTOR.ID_TIPO_PAPEL " + 
			"       LEFT JOIN PPG_ONLINE.RELEVANCIA_PRODUCAO RELEV ON RELEV.ID_PRODUCAO_INTELECTUAL = PROD.ID_PRODUCAO_INTELECTUAL " + 
			"	 WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " +
			"    AND (:idIes IS NULL " +
			"         OR :idIes = 0 " +
			"         OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
			"         OR IES.ID_INSTITUICAO_ENSINO = :idIes) " +
			"   AND EXTRACT(YEAR FROM PROD.DT_PRODUCAO) = :ano " + 
			"   AND TP_PROD.ID_TP_PRODUCAO <> :tipoProducaoTCC " + 
			"   AND PROD.DH_EXCLUSAO IS NULL " + 
			"   AND (:idTipoProducao IS NULL OR :idTipoProducao = 0 OR :idTipoProducao = TP_PROD.ID_TP_PRODUCAO) " +
			"   AND (:idSubTipoProducao IS NULL OR :idSubTipoProducao = 0 OR :idSubTipoProducao = STP_PROD.ID_TP_SUBTP_PRODUCAO) ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idTipoProducao, Long idSubTipoProducao, Long idIes) {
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
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioProducaoIntelectualAutorConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioProducaoIntelectualAutorConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioProducaoIntelectualAutorConferenciaDTO();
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
			registro.setIdPessoaAutor(parseLong(resultado[i++]));
			registro.setNomeAutor(parseString(resultado[i++]));
			registro.setNumeroOrdem(parseLong(resultado[i++]));
			registro.setCategoriaAutor(parseString(resultado[i++]));
			registro.setProducaoRelevante(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
