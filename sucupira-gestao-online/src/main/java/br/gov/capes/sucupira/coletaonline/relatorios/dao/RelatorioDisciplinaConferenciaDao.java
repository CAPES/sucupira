package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioDisciplinaConferenciaDTO;

public class RelatorioDisciplinaConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 5173190994723341154L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			"SELECT P.ID_PROGRAMA, " + 
			"       P.CD_PROGRAMA_PPG, " + 
			"       P.NM_PROGRAMA, " + 
			"       AA.NM_AREA_AVALIACAO, " + 
			"       IES.SG_INSTITUICAO_ENSINO, " + 
			"       PES_IES.NM_PESSOA AS NOME_IES, " + 
			"       DISC.ID_DISCIPLINA, " + 
			"       DISC.NM_DISCIPLINA, " + 
			"       DISC.SG_DISCIPLINA, " + 
			"       DISC.NR_DISCIPLINA, " + 
			"       DISC.QT_CREDITO, " + 
			"       TO_CHAR(DISC.DH_INICIO, 'DD/MM/YYYY') AS DT_INICIO, " + 
			"       TO_CHAR(DISC.DH_FIM, 'DD/MM/YYYY') AS DT_FIM, " + 
			"       CASE " + 
			"         WHEN DISC.IN_OBRIGATORIA = 1 " + 
			"         THEN 'Sim' " + 
			"         ELSE 'Não' " + 
			"       END AS OBRIGATORIA, " + 
			"       CURSO_PPG.CD_CURSO_PPG, " + 
			"       CURSO_PPG.NM_CURSO, " + 
			"       GA.NM_GRAU_ACADEMICO, " + 
			"       DISC.QT_CREDITO * CURSO_PPG.QT_CREDITO_CARGA_HORARIA AS CARGA_HORARIA, " + 
			"       ACP.NM_AREA_CONCENTRACAO_PROGRAMA " + 
			"  FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"       INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"       INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES.IN_IES_PRINCIPAL = 1 " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN PPG_ONLINE.DISCIPLINA DISC ON DISC.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"       INNER JOIN PPG_ONLINE.DISCIPLINA_CURSO DC ON DC.ID_DISCIPLINA = DISC.ID_DISCIPLINA " + 
			"       INNER JOIN CURSO.CURSO_PPG CURSO_PPG ON CURSO_PPG.ID_CURSO = DC.ID_CURSO " + 
			"       INNER JOIN CORPORATIVO.GRAU_ACADEMICO GA ON GA.ID_GRAU_ACADEMICO = CURSO_PPG.ID_GRAU_ACADEMICO " + 
			"       LEFT JOIN PPG_ONLINE.DISCIPLINA_AREA_CONCEN DAC ON DAC.ID_DISCIPLINA = DISC.ID_DISCIPLINA " + 
			"       LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = DAC.ID_AREA_CONCENTRACAO_PROGRAMA " + 
			"	WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"   AND (:idPrograma > 0 " + 
			"         OR EXISTS (SELECT 1" + 
			"                      FROM PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES2" + 
			"                     WHERE PROG_IES2.ID_PROGRAMA = P.ID_PROGRAMA" + 
			"                       AND PROG_IES2.ID_INSTITUICAO_ENSINO = :idIes)) " + 
			"   AND EXTRACT(YEAR FROM DISC.DH_INICIO) <= :ano  " + 
			"   AND (EXTRACT(YEAR FROM DISC.DH_FIM) >= :ano OR DISC.DH_FIM IS NULL)  ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioDisciplinaConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		//Variáveis
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes); 
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioDisciplinaConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioDisciplinaConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioDisciplinaConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioDisciplinaConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdDisciplina(parseLong(resultado[i++]));
			registro.setNomeDisciplina(parseString(resultado[i++]));
			registro.setSiglaDisciplina(parseString(resultado[i++]));
			registro.setNumeroDisciplina(parseString(resultado[i++]));
			registro.setQuantidadeCreditos(parseLong(resultado[i++]));
			registro.setDataInicio(parseString(resultado[i++]));
			registro.setDataFim(parseString(resultado[i++]));
			registro.setObrigatoria(parseString(resultado[i++]));
			registro.setCodigoCurso(parseString(resultado[i++]));
			registro.setNomeCurso(parseString(resultado[i++]));
			registro.setNivelCurso(parseString(resultado[i++]));
			registro.setCargaHoraria(parseLong(resultado[i++]));
			registro.setAreaConcentracao(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
