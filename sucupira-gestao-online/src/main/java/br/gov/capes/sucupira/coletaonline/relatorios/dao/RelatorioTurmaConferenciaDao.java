package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioTurmaConferenciaDTO;

public class RelatorioTurmaConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 1400438093333800967L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			"SELECT P.ID_PROGRAMA, " + 
			"       P.CD_PROGRAMA_PPG, " + 
			"       P.NM_PROGRAMA, " + 
			"       AA.NM_AREA_AVALIACAO, " + 
			"       IES.SG_INSTITUICAO_ENSINO, " + 
			"       PES_IES.NM_PESSOA AS NOME_IES, " + 
			"       TURMA.ID_TURMA, " + 
			"       TURMA.TX_SUB_TITULO, " + 
			"       TURMA.CD_REGIME_LETIVO || '/' || TURMA.AN_TURMA AS PERIODO_ANO, " + 
			"       D.ID_DISCIPLINA, " + 
			"       D.NM_DISCIPLINA, " +
			"       D.QT_CREDITO, " +
			"       CPPG.QT_CREDITO_CARGA_HORARIA * D.QT_CREDITO AS CARGA_HORARIA_TOTAL, " + 
			"       CPPG.CD_CURSO_PPG, " + 
			"       CPPG.NM_CURSO, " + 
			"       GA.NM_GRAU_ACADEMICO, " + 
			"       PES_RESP.ID_PESSOA, " + 
			"       PES_RESP.NM_PESSOA, " + 
			"       CASE " + 
			"         WHEN DT.ID_DISCENTE IS NOT NULL " + 
			"         THEN 'Discente' " + 
			"         WHEN DT.ID_DOCENTE IS NOT NULL " + 
			"         THEN 'Docente' " + 
			"         WHEN DT.ID_EGRESSO IS NOT NULL " + 
			"         THEN 'Egresso' " + 
			"         WHEN DT.ID_PARTICIPANTE_PPG_IES IS NOT NULL " + 
			"         THEN 'Participante Externo' " + 
			"         WHEN DT.ID_POS_DOC IS NOT NULL " + 
			"         THEN 'Pós-Doc' " + 
			"       END AS TIPO_RESPONSAVEL, " + 
			"       CASE " + 
			"         WHEN DT.IN_RESPONSAVEL = 1 " + 
			"         THEN 'Sim' " + 
			"         ELSE 'Não' " + 
			"       END AS RESPONSAVEL, " + 
			"       DT.QT_CARGA_HORARIA " + 
			"  FROM PPG_GESTAO.PROGRAMA_PPG P " +
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
			"       INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"       INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"       INNER JOIN PPG_ONLINE.TURMA TURMA ON TURMA.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = TURMA.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN PPG_ONLINE.TURMA_DISCIPLINA_CURSO TDC ON TDC.ID_TURMA = TURMA.ID_TURMA " + 
			"       LEFT JOIN PPG_ONLINE.DISCIPLINA_CURSO DC ON DC.ID_DISCIPLINA_CURSO = TDC.ID_DISCIPLINA_CURSO " + 
			"       LEFT JOIN PPG_ONLINE.DISCIPLINA D ON D.ID_DISCIPLINA = TDC.ID_DISCIPLINA " + 
			"       LEFT JOIN CURSO.CURSO_PPG CPPG ON CPPG.ID_CURSO = DC.ID_CURSO " + 
			"       LEFT JOIN CORPORATIVO.GRAU_ACADEMICO GA ON GA.ID_GRAU_ACADEMICO = CPPG.ID_GRAU_ACADEMICO " + 
			"       LEFT JOIN PPG_ONLINE.DOCENTE_TURMA DT ON DT.ID_TURMA = TURMA.ID_TURMA " + 
			"       LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP_RESP ON RP_RESP.ID_RELACIONAMENTO = DT.ID_RELACIONAMENTO " + 
			"       LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_RESP ON PP_RESP.ID_PAPEL_PESSOA = RP_RESP.ID_SUB_PAPEL " + 
			"       LEFT JOIN CORPORATIVO.PESSOA PES_RESP ON PES_RESP.ID_PESSOA = PP_RESP.ID_PESSOA " + 
			" WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " +
			"   AND (:idIes IS NULL " +
			"         OR :idIes = 0 " +
			"         OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " +
			"         OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"   AND TURMA.AN_TURMA = :ano ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioTurmaConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		//Variáveis
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioTurmaConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioTurmaConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioTurmaConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioTurmaConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdTurma(parseLong(resultado[i++]));
			registro.setNomeTurma(parseString(resultado[i++]));
			registro.setPeriodoAno(parseString(resultado[i++]));
			registro.setIdDisciplina(parseLong(resultado[i++]));
			registro.setNomeDisciplina(parseString(resultado[i++]));
			registro.setQuantidadeCreditos(parseString(resultado[i++]));
			registro.setCargaHorariaTotal(parseString(resultado[i++]));
			registro.setCodigoCurso(parseString(resultado[i++]));
			registro.setNomeCurso(parseString(resultado[i++]));
			registro.setNivelCurso(parseString(resultado[i++]));
			registro.setIdPessoaResponsavel(parseLong(resultado[i++]));
			registro.setNomePessoaResponsavel(parseString(resultado[i++]));
			registro.setTipoResponsavel(parseString(resultado[i++]));
			registro.setIndicadorResponsavel(parseString(resultado[i++]));
			registro.setCargaHorariaDocente(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
