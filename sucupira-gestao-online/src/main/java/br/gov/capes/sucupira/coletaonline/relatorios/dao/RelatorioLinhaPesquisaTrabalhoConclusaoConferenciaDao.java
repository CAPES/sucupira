package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO;

public class RelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 4497567760817676096L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			"SELECT P.ID_PROGRAMA,  " + 
			"       P.CD_PROGRAMA_PPG,  " + 
			"       P.NM_PROGRAMA,  " + 
			"       AA.NM_AREA_AVALIACAO,  " + 
			"       IES_PRINCIPAL.SG_INSTITUICAO_ENSINO, " + 
			"       PES_IES_PRINCIPAL.NM_PESSOA AS NOME_IES,  " + 
			"       LP.ID_LINHA_PESQUISA AS ID_LINHA_PESQUISA," + 
			"	    LP.NM_LINHA_PESQUISA AS NOME_LINHA_PESQUISA," + 
			"       ACP.ID_AREA_CONCENTRACAO_PROGRAMA," +
			"	    ACP.NM_AREA_CONCENTRACAO_PROGRAMA AS AREA_CONCENTRACAO," + 
			"	    TO_CHAR(LP.DH_INICIO, 'DD/MM/YYYY') AS DATA_INICIO_LINHA," + 
			"	    TO_CHAR(LP.DH_FIM, 'DD/MM/YYYY') AS DATA_FIM_LINHA," + 
			"       TCC.ID_TRABALHO_CONCLUSAO,  " + 
			"       PROD.NM_PRODUCAO,  " + 
			"       SUBTP.ID_TP_SUBTP_PRODUCAO,  " + 
			"       SUBTP.NM_TP_SUBTP_PRODUCAO,  " + 
			"       TO_CHAR(PROD.DT_PRODUCAO, 'DD/MM/YYYY') AS DT_DEFESA,  " + 
			"       PES_AUTOR.NM_PESSOA AS NM_AUTOR," + 
			"       GA.NM_GRAU_ACADEMICO" + 
			"  FROM PPG_GESTAO.PROGRAMA_PPG P  " + 
			"       INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL  " + 
			"       INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO  " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_PRINCIPAL ON IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES_PRINCIPAL ON PES_IES_PRINCIPAL.ID_PESSOA = IES_PRINCIPAL.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN PPG_ONLINE.TRABALHO_CONCLUSAO TCC ON TCC.ID_PROGRAMA = P.ID_PROGRAMA  " + 
			"       INNER JOIN PPG_ONLINE.PRODUCAO PROD ON PROD.ID_PRODUCAO_INTELECTUAL = TCC.ID_TRABALHO_CONCLUSAO   " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROD.ID_INSTITUICAO_ENSINO  " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO  " + 
			"       INNER JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PROD.ID_LINHA_PESQUISA  " + 
			"       INNER JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = LP.ID_AREA_CONCENTRACAO_PROGRAMA  " + 
			"       INNER JOIN PPG_ONLINE.AUTOR AUT ON AUT.ID_PRODUCAO_INTELECTUAL = PROD.ID_PRODUCAO_INTELECTUAL  " + 
			"       INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = AUT.ID_REL_AUTOR  " + 
			"       INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_AUTOR ON PP_AUTOR.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL  " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_AUTOR ON PES_AUTOR.ID_PESSOA = PP_AUTOR.ID_PESSOA  " + 
			"       INNER JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO SUBTP ON PROD.ID_TP_SUBTP_PRODUCAO = SUBTP.ID_TP_SUBTP_PRODUCAO" + 
			"       INNER JOIN PPG_ONLINE.EGRESSO E ON E.ID_TRABALHO_CONCLUSAO = TCC.ID_TRABALHO_CONCLUSAO" + 
			"       INNER JOIN PPG_ONLINE.DISCENTE D ON D.ID_DISCENTE = E.ID_DISCENTE" + 
			"       INNER JOIN CORPORATIVO.GRAU_ACADEMICO GA ON GA.ID_GRAU_ACADEMICO = D.ID_GRAU_ACADEMICO" + 
			" WHERE PROD.DH_EXCLUSAO IS NULL  " + 
			" 	AND (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma)  " + 
			"   AND (:idIes IS NULL  " + 
			"        OR :idIes = 0  " + 
			"        OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes  " + 
			"        OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"   AND EXTRACT(YEAR FROM PROD.DT_PRODUCAO) = :ano  " + 
			"   AND (EXTRACT(YEAR FROM LP.DH_INICIO) <= :ano" + 
			" 	     AND LP.DH_FIM IS NULL OR EXTRACT(YEAR FROM LP.DH_FIM) >= :ano)";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioLinhaPesquisaTrabalhoConclusaoConferenciaDTO();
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
			registro.setIdTrabalhoConclusao(parseLong(resultado[i++]));
			registro.setNomeTrabalhoConclusao(parseString(resultado[i++]));
			registro.setIdTipoTrabalho(parseLong(resultado[i++]));
			registro.setNomeTipoTrabalho(parseString(resultado[i++]));
			registro.setDataDefesa(parseString(resultado[i++]));
			registro.setNomeDiscente(parseString(resultado[i++]));
			registro.setNomeGrauAcademico(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
