package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioEgressoConferenciaDTO;

public class RelatorioEgressoConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 4256584142918393027L;

	private static final String SQL_RELATORIO_CONFERENCIA =
			"WITH IDENTIFICADORES AS (SELECT E.ID_EGRESSO," + 
			"                                TIR.ID_TIPO_IDENTIFICADOR," + 
			"                                TIR.DS_TIPO_IDENTIFICADOR," + 
			"                                IR.DS_IDENTIFICADOR_REGISTRADO" + 
			"   		                FROM PPG_ONLINE.EGRESSO E" + 
			"         					     INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = E.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = E.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                     INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = E.ID_RELACIONAMENTO  " + 
			"   	                         INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL  " + 
			"   	                         INNER JOIN CORPORATIVO.PESSOA PES ON PES.ID_PESSOA =  PP.ID_PESSOA" + 
			"   	                         INNER JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO IR ON IR.ID_PESSOA = PES.ID_PESSOA" + 
			"   	                         INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO TIR ON TIR.ID_TIPO_IDENTIFICADOR = IR.ID_TIPO_IDENTIFICADOR" + 
			"   		               WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR E.ID_PROGRAMA = :idPrograma)" + 
			"   		                 AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"   		                 AND TIR.ID_TIPO_IDENTIFICADOR IN (:tipoIdentificadorCPF, :tipoIdentificadorPassaporte, :tipoIdentificadorOrcid))," + 
			"        EMAIL_PRINCIPAL AS (SELECT E.ID_EGRESSO," + 
			" 		                            CE_PE.DS_CORREIO_ELETRONICO" + 
			" 		                      FROM PPG_ONLINE.EGRESSO E" + 
			"         						   INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = E.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						           INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = E.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                       INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = E.ID_RELACIONAMENTO  " + 
			"   	                           INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL" + 
			" 		                           INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP.ID_PESSOA" + 
			" 		  	                                                                      AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			" 	 	                     WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR E.ID_PROGRAMA = :idPrograma)" + 
			"   		                       AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			" 	 	                       AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			" 		                                                            FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			" 					                                               WHERE CE_PE2.ID_PESSOA = PP.ID_PESSOA" + 
			" 					  	                                             AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			" 					  	                                             AND CE_PE2.IN_PRINCIPAL_FINALIDADE = :indicadorPrincipal))," + 
			" 	  EMAIL_SECUNDARIO AS (SELECT E.ID_EGRESSO," + 
			" 			                      CE_PE.DS_CORREIO_ELETRONICO" + 
			" 			                 FROM PPG_ONLINE.EGRESSO E" + 
			"         						  INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = E.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						          INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = E.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                      INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = E.ID_RELACIONAMENTO  " + 
			"   	                          INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL" + 
			" 			                      INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP.ID_PESSOA" + 
			" 			  	                                                                 AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			" 			                WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR E.ID_PROGRAMA = :idPrograma)" + 
			"   		                  AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			" 			                  AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			" 			                                                       FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			" 			                                                      WHERE CE_PE2.ID_PESSOA = PP.ID_PESSOA" + 
			" 			  	                                                    AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato" + 
			" 			  	                                                    AND CE_PE2.IN_PRINCIPAL_FINALIDADE <> :indicadorPrincipal))," + 
			"       NOMES_ABNT AS (SELECT E.ID_EGRESSO," + 
			" 		                      ABNT_PIES.NM_ABREVIADO_ABNT" + 
			" 		                 FROM PPG_ONLINE.EGRESSO E" + 
			"         					  INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = E.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = E.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                  INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = E.ID_RELACIONAMENTO  " + 
			"   	                      INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL" + 
			" 		                      INNER JOIN CORPORATIVO.NOME_ABNT ABNT_PIES ON ABNT_PIES.ID_PESSOA_FISICA = PP.ID_PESSOA  " + 
			" 		                                                                AND ABNT_PIES.IN_PRINCIPAL = :indicadorPrincipal " + 
			" 		                WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR E.ID_PROGRAMA = :idPrograma)" + 
			" 		                  AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			" 		                  AND ABNT_PIES.NM_ABREVIADO_ABNT = (SELECT MIN(ABNT2.NM_ABREVIADO_ABNT) " + 
			" 				                                                    FROM CORPORATIVO.NOME_ABNT ABNT2 " + 
			" 				                                                   WHERE ABNT2.ID_PESSOA_FISICA = PP.ID_PESSOA" + 
			" 				                                                     AND ABNT2.IN_PRINCIPAL = :indicadorPrincipal)) " + 
			"SELECT P.ID_PROGRAMA, " + 
			"       P.CD_PROGRAMA_PPG, " + 
			"       P.NM_PROGRAMA, " + 
			"       AA.NM_AREA_AVALIACAO, " + 
			"       IES_PRINCIPAL.SG_INSTITUICAO_ENSINO, " + 
			"       PES_IES_PRINCIPAL.NM_PESSOA AS NOME_IES, " + 
			"       E.ID_EGRESSO, " + 
			"       PES_EGRESSO.ID_PESSOA AS ID_PESSOA_EGRESSO, " + 
			"       PES_EGRESSO.NM_PESSOA AS NM_EGRESSO, " + 
			"       COALESCE(CPF.DS_TIPO_IDENTIFICADOR, PASSAPORTE.DS_TIPO_IDENTIFICADOR) AS TIR_EGRESSO, " + 
			"       COALESCE(CPF.DS_IDENTIFICADOR_REGISTRADO, PASSAPORTE.DS_IDENTIFICADOR_REGISTRADO) AS NR_IR_EGRESSO,  " + 
			"       TO_CHAR(PES_FIS_EGRESSO.DT_NASCIMENTO, 'DD/MM/YYYY') AS DT_NASCIMENTO_EGRESSO, " + 
			"       CASE  " + 
			"         WHEN PES_FIS_EGRESSO.TP_GENERO = 'M' " + 
			"         THEN 'Masculino' " + 
			"         WHEN PES_FIS_EGRESSO.TP_GENERO = 'F' " + 
			"         THEN 'Feminino' " + 
			"         WHEN PES_FIS_EGRESSO.TP_GENERO = 'X' " + 
			"         THEN 'Não Informado' " + 
			"       END AS GENERO, " + 
			"       PAIS_EGRESSO.NM_PAIS, " + 
			"       PAIS_EGRESSO.NM_NACIONALIDADE, " + 
			"       ORCID.DS_IDENTIFICADOR_REGISTRADO AS NR_ORCID, " + 
			"       NOME_ABNT.NM_ABREVIADO_ABNT, " + 
			"       COALESCE(EMAIL_PRINCIPAL.DS_CORREIO_ELETRONICO, EMAIL_SECUNDARIO.DS_CORREIO_ELETRONICO) AS EMAIL_EGRESSO, " + 
			"       GRAU.NM_GRAU_ACADEMICO,  " + 
			"       E.AN_EGRESSO,  " + 
			"       AREACONHECIMENTO.NM_AREA_CONHECIMENTO AS AREA_CONHECIMENTO_TITULO,  " + 
			"       PAIS_IES_TITULACAO.NM_PAIS AS PAIS_TITULO,  " + 
			"       IES_TITULACAO.SG_INSTITUICAO_ENSINO AS SG_IES_TITULO,  " + 
			"       PES_IES_TITULACAO.NM_PESSOA AS NM_IES_TITULO " + 
			"  FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"       INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"       INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" +
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_PRINCIPAL ON IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES_PRINCIPAL ON PES_IES_PRINCIPAL.ID_PESSOA = IES_PRINCIPAL.ID_INSTITUICAO_ENSINO " +
			"       INNER JOIN PPG_ONLINE.EGRESSO E ON E.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = E.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL_EGRESSO ON REL_EGRESSO.ID_RELACIONAMENTO = E.ID_RELACIONAMENTO  " + 
			"	    INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_EGRESSO ON PP_EGRESSO.ID_PAPEL_PESSOA = REL_EGRESSO.ID_SUB_PAPEL  " + 
			"	    INNER JOIN CORPORATIVO.PESSOA PES_EGRESSO ON PES_EGRESSO.ID_PESSOA =  PP_EGRESSO.ID_PESSOA  " + 
			"	    INNER JOIN CORPORATIVO.PESSOA_FISICA PES_FIS_EGRESSO ON PES_FIS_EGRESSO.ID_PESSOA_FISICA =  PP_EGRESSO.ID_PESSOA  " + 
			"	    LEFT JOIN CORPORATIVO.PAIS PAIS_EGRESSO ON PAIS_EGRESSO.ID_PAIS = PES_EGRESSO.ID_PAIS " + 
			"		INNER JOIN PPG_ONLINE.DISCENTE DISCENTE ON DISCENTE.ID_DISCENTE = E.ID_DISCENTE " + 
			" 		INNER JOIN CORPORATIVO.GRAU_ACADEMICO GRAU ON GRAU.ID_GRAU_ACADEMICO = DISCENTE.ID_GRAU_ACADEMICO " + 
			"		INNER JOIN PPG_GESTAO.PROGRAMA_PPG_AREA_CONHECIMENTO pac ON P.ID_PROGRAMA = PAC.ID_PROGRAMA " + 
			"		INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AREACONHECIMENTO ON AREACONHECIMENTO.ID_AREA_CONHECIMENTO = PAC.ID_AREA_CONHECIMENTO " + 
			" 		INNER JOIN PPG_ONLINE.DISCENTE_IES DISCENTEIESTITULACAO ON DISCENTEIESTITULACAO.ID_DISCENTE = E.ID_DISCENTE " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_TITULACAO ON IES_TITULACAO.ID_INSTITUICAO_ENSINO = DISCENTEIESTITULACAO.ID_INSTITUICAO_ENSINO " + 
			"	    INNER JOIN CORPORATIVO.PESSOA PES_IES_TITULACAO ON PES_IES_TITULACAO.ID_PESSOA =  IES_TITULACAO.ID_INSTITUICAO_ENSINO " + 
			"	    LEFT JOIN CORPORATIVO.PAIS PAIS_IES_TITULACAO ON PAIS_IES_TITULACAO.ID_PAIS = PES_IES_TITULACAO.ID_PAIS" + 
			"	    LEFT JOIN IDENTIFICADORES CPF ON CPF.ID_EGRESSO = E.ID_EGRESSO " + 
			"  		                             AND CPF.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorCPF" + 
			"  		LEFT JOIN IDENTIFICADORES PASSAPORTE ON PASSAPORTE.ID_EGRESSO = E.ID_EGRESSO " + 
			"  		                                    AND PASSAPORTE.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorPassaporte" + 
			"       LEFT JOIN IDENTIFICADORES ORCID ON ORCID.ID_EGRESSO = E.ID_EGRESSO " + 
			"  		                               AND ORCID.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorOrcid" + 
			"  		LEFT JOIN EMAIL_PRINCIPAL EMAIL_PRINCIPAL ON EMAIL_PRINCIPAL.ID_EGRESSO = E.ID_EGRESSO" + 
			"       LEFT JOIN EMAIL_SECUNDARIO EMAIL_SECUNDARIO ON EMAIL_SECUNDARIO.ID_EGRESSO = E.ID_EGRESSO" + 
			"       LEFT JOIN NOMES_ABNT NOME_ABNT ON NOME_ABNT.ID_EGRESSO = E.ID_EGRESSO" + 
			" WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"   AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"	AND PAC.DH_INICIO = (SELECT MAX(PAC2.DH_INICIO) " + 
			"                          FROM PPG_GESTAO.PROGRAMA_PPG_AREA_CONHECIMENTO PAC2 " + 
			"		                  WHERE EXTRACT (YEAR FROM PAC2.DH_INICIO) <= :ano " + 
			"                           AND (PAC2.DH_FIM IS NULL OR EXTRACT (YEAR FROM PAC2.DH_FIM) >= :ano) " + 
			"		                    AND PAC2.ID_PROGRAMA = P.ID_PROGRAMA) " + 
			"	AND DISCENTEIESTITULACAO.DH_INICIO = (SELECT MAX(DI.DH_INICIO) " + 
			"		                                    FROM PPG_ONLINE.DISCENTE_IES DI " + 
			"                                          WHERE DI.ID_DISCENTE = E.ID_DISCENTE " + 
			"		                                     AND EXTRACT (YEAR FROM DI.DH_INICIO) <= E.AN_EGRESSO " + 
			"                                            AND (DI.DH_FIM IS NULL OR EXTRACT (YEAR FROM DI.DH_FIM) >= E.AN_EGRESSO)) " ;

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioEgressoConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		//Variáveis
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		//Constantes
		query.setParameter("finalidadeEnderecoContato", TipoFinalidadeEndereco.CONTATO);
		query.setParameter("indicadorPrincipal", "S");
		query.setParameter("tipoIdentificadorPassaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		query.setParameter("tipoIdentificadorCPF", TipoIdentificadorRegistrado.CPF);
		query.setParameter("tipoIdentificadorOrcid", TipoIdentificadorRegistrado.ORCID);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioEgressoConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioEgressoConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioEgressoConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioEgressoConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdEgresso(parseLong(resultado[i++]));
			registro.setIdPessoa(parseLong(resultado[i++]));
			registro.setNomeEgresso(parseString(resultado[i++]));
			registro.setTipoDocumento(parseString(resultado[i++]));
			registro.setNumeroDocumento(parseString(resultado[i++]));
			registro.setDataNascimento(parseString(resultado[i++]));
			registro.setGenero(parseString(resultado[i++]));
			registro.setPais(parseString(resultado[i++]));
			String nacionalidade = parseString(resultado[i++]);
			registro.setNacionalidade(nacionalidade != null ? nacionalidade : "Estrangeiro");
			registro.setOrcid(parseString(resultado[i++]));
			registro.setAbreviatura(parseString(resultado[i++]));
			registro.setEmail(parseString(resultado[i++]));
			registro.setTitulacao(parseString(resultado[i++]));
			registro.setAnoTitulacao(parseLong(resultado[i++]));
			registro.setAreaConhecimentoTitulacao(parseString(resultado[i++]));
			registro.setPaisTitulacao(parseString(resultado[i++]));
			registro.setSiglaIesTitulacao(parseString(resultado[i++]));
			registro.setNomeIesTitulacao(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
