package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO;

public class RelatorioLinhaPesquisaProducaoConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 3383234050827839342L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			" SELECT P.ID_PROGRAMA, " + 
			"        P.CD_PROGRAMA_PPG, " + 
			"        P.NM_PROGRAMA, " + 
			"        AA.NM_AREA_AVALIACAO, " + 
			"        IES.SG_INSTITUICAO_ENSINO, " + 
			"        PES_IES.NM_PESSOA AS NOME_IES, " + 
			"        LP.ID_LINHA_PESQUISA AS ID_LINHA_PESQUISA," + 
			"	     LP.NM_LINHA_PESQUISA AS NOME_LINHA_PESQUISA," + 
			"        ACP.ID_AREA_CONCENTRACAO_PROGRAMA," +
			"	     ACP.NM_AREA_CONCENTRACAO_PROGRAMA AS AREA_CONCENTRACAO," + 
			"	     TO_CHAR(LP.DH_INICIO, 'DD/MM/YYYY') AS DATA_INICIO_LINHA," + 
			"	     TO_CHAR(LP.DH_FIM, 'DD/MM/YYYY') AS DATA_FIM_LINHA," + 
			"        PROD.ID_PRODUCAO_INTELECTUAL, " + 
			"        PROD.NM_PRODUCAO, " + 
			"        TP_PROD.ID_TP_PRODUCAO," + 
			"        TP_PROD.NM_TP_PRODUCAO, " + 
			"        STP_PROD.ID_TP_SUBTP_PRODUCAO," + 
			"        STP_PROD.NM_TP_SUBTP_PRODUCAO" + 
			"   FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"        INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"        INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"        INNER JOIN PPG_ONLINE.PRODUCAO PROD ON PROD.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"        INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROD.ID_INSTITUICAO_ENSINO " + 
			"        INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"        INNER JOIN PPG_ONLINE.TP_PRODUCAO TP_PROD ON TP_PROD.ID_TP_PRODUCAO = PROD.ID_TP_PRODUCAO  " + 
			"        INNER JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO STP_PROD ON STP_PROD.ID_TP_SUBTP_PRODUCAO = PROD.ID_TP_SUBTP_PRODUCAO " + 
			"        INNER JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PROD.ID_LINHA_PESQUISA " + 
			"        INNER JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = LP.ID_AREA_CONCENTRACAO_PROGRAMA" + 
			"  WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"    AND (:idIes IS NULL " + 
			"         OR :idIes = 0 " + 
			"         OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " + 
			"         OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"    AND EXTRACT(YEAR FROM PROD.DT_PRODUCAO) = :ano " + 
			"    AND (EXTRACT(YEAR FROM LP.DH_INICIO) <= :ano" + 
			" 	     AND LP.DH_FIM IS NULL OR EXTRACT(YEAR FROM LP.DH_FIM) >= :ano) " + 
			"    AND PROD.DH_EXCLUSAO IS NULL " +
			" 	 AND TP_PROD.ID_TP_PRODUCAO != :trabalhoConclusao ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		query.setParameter("trabalhoConclusao", TipoProducao.TRABALHO_CONCLUSAO);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioLinhaPesquisaProducaoConferenciaDTO();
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
			registro.setIdProducao(parseLong(resultado[i++]));
			registro.setNomeProducao(parseString(resultado[i++]));
			registro.setIdTipoProducao(parseLong(resultado[i++]));
			registro.setNomeTipoProducao(parseString(resultado[i++]));
			registro.setIdSubtipoProducao(parseLong(resultado[i++]));
			registro.setNomeSubtipoProducao(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
