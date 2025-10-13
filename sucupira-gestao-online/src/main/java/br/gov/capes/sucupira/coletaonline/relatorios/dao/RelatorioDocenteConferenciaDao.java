package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRegimeTrabalho;
import br.gov.capes.corporativo.dominio.TipoVinculo;
import br.gov.capes.saclegado.dominio.SicaBolsa;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioDocenteConferenciaDTO;

public class RelatorioDocenteConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = -250358191705913505L;
	
	private static final String SQL_RELATORIO_CONFERENCIA = 
			"WITH ORIENTACOES AS (SELECT DOCENTE.ID_DOCENTE," + 
			"                            PP.ID_PESSOA, " + 
			"  				 	         COUNT(DISCENTEORIENTADO.ID_DISCENTE) AS QUANTIDADE,  " + 
			"  				             DISCENTEORIENTADO.ID_GRAU_ACADEMICO, " + 
			" 						     DISCENTEORIENTADO.ID_PROGRAMA," +
			"							 ORIENTACAODOCENTE.IN_PRINCIPAL " + 
			"  				        FROM PPG_ONLINE.DOCENTE DOCENTE  " + 
			" 	 				         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = DOCENTE.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 	 				         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = DOCENTE.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"  				             INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = DOCENTE.ID_RELACIONAMENTO " + 
			"  			                 INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL " + 
			"  				             INNER JOIN PPG_ONLINE.ORIENTACAO ORIENTACAODOCENTE ON ORIENTACAODOCENTE.ID_REL_ORIENTADOR = DOCENTE.ID_RELACIONAMENTO  " + 
			"  				             INNER JOIN PPG_ONLINE.DISCENTE DISCENTEORIENTADO ON DISCENTEORIENTADO.ID_DISCENTE = ORIENTACAODOCENTE.ID_DISCENTE  " + 
			"  				       WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR DOCENTE.ID_PROGRAMA = :idPrograma)" + 
			"  				         AND (:idIes IS NULL OR :idIes = 0  OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"  				         AND (EXTRACT(YEAR FROM ORIENTACAODOCENTE.DT_INICIO_ORIENTACAO) <= :ano " + 
			"  						      AND (ORIENTACAODOCENTE.DT_FIM_ORIENTACAO IS NULL OR EXTRACT(YEAR FROM ORIENTACAODOCENTE.DT_FIM_ORIENTACAO) >= :ano)  " + 
			"  						      OR EXTRACT(YEAR FROM ORIENTACAODOCENTE.DT_INICIO_ORIENTACAO) = :ano " + 
			"  						      OR EXTRACT(YEAR FROM ORIENTACAODOCENTE.DT_FIM_ORIENTACAO) = :ano)  " + 
			"  					     AND DISCENTEORIENTADO.ID_GRAU_ACADEMICO IN (27, 28, 30, 31) " + 
			"  				    GROUP BY DISCENTEORIENTADO.ID_GRAU_ACADEMICO,  " + 
			" 						     DISCENTEORIENTADO.ID_PROGRAMA, " + 
			"  				             DOCENTE.ID_DOCENTE, " + 
			"  				             PP.ID_PESSOA," +
			"							 ORIENTACAODOCENTE.IN_PRINCIPAL)," + 
			"       IDENTIFICADORES AS (SELECT D.ID_DOCENTE," + 
			"                                  TIR.ID_TIPO_IDENTIFICADOR," + 
			"                                  TIR.DS_TIPO_IDENTIFICADOR," + 
			"                                  IR.DS_IDENTIFICADOR_REGISTRADO" + 
			"   		                  FROM PPG_ONLINE.DOCENTE D" + 
			"         						   INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						           INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = D.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                       INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = D.ID_RELACIONAMENTO  " + 
			"   	                           INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL  " + 
			"   	                           INNER JOIN CORPORATIVO.PESSOA PES ON PES.ID_PESSOA =  PP.ID_PESSOA" + 
			"   	                           INNER JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO IR ON IR.ID_PESSOA = PES.ID_PESSOA" + 
			"   	                           INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO TIR ON TIR.ID_TIPO_IDENTIFICADOR = IR.ID_TIPO_IDENTIFICADOR" + 
			"   		                 WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"   		                   AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"   		                   AND TIR.ID_TIPO_IDENTIFICADOR IN (:tipoIdentificadorCPF, :tipoIdentificadorPassaporte, :tipoIdentificadorOrcid, :tipoIdentificadorLattes))," + 
			"       EMAIL_PRINCIPAL AS (SELECT D.ID_DOCENTE," + 
			" 		                           CE_PE.DS_CORREIO_ELETRONICO" + 
			" 		                      FROM PPG_ONLINE.DOCENTE D" + 
			"         						   INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						           INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = D.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                       INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = D.ID_RELACIONAMENTO  " + 
			"   	                           INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL" + 
			" 		                           INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP.ID_PESSOA" + 
			" 		  	                                                                      AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			" 	 	                     WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"   		                   AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			" 	 	                       AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			" 		                                                            FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			" 					                                               WHERE CE_PE2.ID_PESSOA = PP.ID_PESSOA" + 
			" 					  	                                             AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			" 					  	                                             AND CE_PE2.IN_PRINCIPAL_FINALIDADE = :indicadorPrincipal))," + 
			" 	  EMAIL_SECUNDARIO AS (SELECT D.ID_DOCENTE," + 
			" 			                      CE_PE.DS_CORREIO_ELETRONICO" + 
			" 			                 FROM PPG_ONLINE.DOCENTE D" + 
			"         						  INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						          INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = D.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                      INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = D.ID_RELACIONAMENTO  " + 
			"   	                          INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL" + 
			" 			                      INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP.ID_PESSOA" + 
			" 			  	                                                                 AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			" 			                WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"   		                      AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			" 			                  AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			" 			                                                       FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			" 			                                                      WHERE CE_PE2.ID_PESSOA = PP.ID_PESSOA" + 
			" 			  	                                                    AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato" + 
			" 			  	                                                    AND CE_PE2.IN_PRINCIPAL_FINALIDADE <> :indicadorPrincipal))," + 
			"       NOMES_ABNT AS (SELECT D.ID_DOCENTE," + 
			" 		                      ABNT_PIES.NM_ABREVIADO_ABNT" + 
			" 		                 FROM PPG_ONLINE.DOCENTE D" + 
			"         					  INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			" 						      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = D.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"   		                  INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL ON REL.ID_RELACIONAMENTO = D.ID_RELACIONAMENTO  " + 
			"   	                      INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = REL.ID_SUB_PAPEL" + 
			" 		                      INNER JOIN CORPORATIVO.NOME_ABNT ABNT_PIES ON ABNT_PIES.ID_PESSOA_FISICA = PP.ID_PESSOA  " + 
			" 		                                                                AND ABNT_PIES.IN_PRINCIPAL = :indicadorPrincipal " + 
			" 		                WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			" 		                  AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			" 		                  AND ABNT_PIES.NM_ABREVIADO_ABNT = (SELECT MIN(ABNT2.NM_ABREVIADO_ABNT) " + 
			" 				                                                    FROM CORPORATIVO.NOME_ABNT ABNT2 " + 
			" 				                                                   WHERE ABNT2.ID_PESSOA_FISICA = PP.ID_PESSOA" + 
			" 				                                                     AND ABNT2.IN_PRINCIPAL = :indicadorPrincipal)), " +
			"		TOTAL_AFASTAMENTO AS ( " +
			"			SELECT ID_DOCENTE, COUNT(ID_DOCENTE_AFASTAMENTO) AS qtd_afastamento " +
			"			FROM PPG_ONLINE.DOCENTE_AFASTAMENTO " +
			"			WHERE EXTRACT(YEAR FROM DT_INICIO_AFASTAMENTO) <= :ano " +
            "			AND (DT_FIM_AFASTAMENTO                      IS NULL " +
            "			OR EXTRACT(YEAR FROM DT_FIM_AFASTAMENTO)     >= :ano) " +
			"			GROUP BY ID_DOCENTE )	" +
			"  SELECT P.ID_PROGRAMA, " + 
			"         P.CD_PROGRAMA_PPG, " + 
			"         P.NM_PROGRAMA, " + 
			"         AA.NM_AREA_AVALIACAO, " + 
			"         IES_PRINCIPAL.SG_INSTITUICAO_ENSINO, " + 
			"         PES_IES_PRINCIPAL.NM_PESSOA AS NOME_IES, " + 
			"         D.ID_DOCENTE, " + 
			"         PES_DOCENTE.ID_PESSOA AS ID_PESSOA_DOCENTE, " + 
			"         PES_DOCENTE.NM_PESSOA AS NOME_DOCENTE, " + 
			"         COALESCE(CPF.DS_TIPO_IDENTIFICADOR, PASSAPORTE.DS_TIPO_IDENTIFICADOR) AS TIR_DOCENTE, " + 
			"         COALESCE(CPF.DS_IDENTIFICADOR_REGISTRADO, PASSAPORTE.DS_IDENTIFICADOR_REGISTRADO) AS NR_IR_DOCENTE, " + 
			"         LATTES.DS_IDENTIFICADOR_REGISTRADO AS ID_CURRICULO_LATTES, " + 
			"		  VE.ID_VINCULO_EMPREGO as ID_VINCULO, " + 
			"         VE.TP_VINCULO AS DS_TIPO_VINCULO, " + 
			"         VE.TP_REGIME_TRABALHO AS DS_REGIME_TRABALHO, " + 
			"         TO_CHAR(VE.DT_ADMISSAO, 'DD/MM/YYYY') AS DT_ADMISSAO, " + 
			"         TO_CHAR(VE.DT_DESLIGAMENTO, 'DD/MM/YYYY') AS DT_DESLIGAMENTO, " + 
			"         CD.NM_CATEGORIA_DOCENTE, " + 
			"         TO_CHAR(DC.DT_INICIO, 'DD/MM/YYYY') AS DT_INICIO_CATEGORIA, " + 
			"         TO_CHAR(DC.DT_FIM, 'DD/MM/YYYY') AS DT_FIM_CATEGORIA, " + 
			"         DC.QT_CARGA_HORARIA_SEM, " + 
			"         IES_DOCENTE.SG_INSTITUICAO_ENSINO AS SG_IES_DOCENTE, " + 
			"         PES_IES_DOCENTE.NM_PESSOA AS NM_IES_DOCENTE, " + 
			"         BOLSA.TIPOBOLSA AS TIPO_BOLSA, " + 
			"         BOLSA.MODALIDADE AS MODALIDADE_BOLSA, " + 
			"         BOLSA.CATEGORIA AS CATEGORIA_BOLSA, " + 
			"         PAIS.NM_PAIS AS PAIS_DOCENTE, " + 
			"         PAIS.NM_NACIONALIDADE AS NACIONALIDADE_DOCENTE, " + 
			"         TO_CHAR(PES_FIS_DOCENTE.DT_NASCIMENTO, 'DD/MM/YYYY') AS DT_NASCIMENTO_DOCENTE, " + 
			"         COALESCE(EMAIL_PRINCIPAL.DS_CORREIO_ELETRONICO, EMAIL_SECUNDARIO.DS_CORREIO_ELETRONICO) AS EMAIL_DOCENTE, " + 
			"         ORCID.DS_IDENTIFICADOR_REGISTRADO AS NR_ORCID, " + 
			"         NOME_ABNT.NM_ABREVIADO_ABNT, " + 
			"         GRAUTITULO.NM_GRAU_ACADEMICO, " + 
			"         EXTRACT (YEAR FROM TITULO.DT_FIM_TITULO) , " + 
			"         AREATITULO.NM_AREA_CONHECIMENTO AS AREA_CONHECIMENTO_TITULO, " + 
			"  		  CASE " + 
			" 		 	WHEN TITULO.ID_INSTITUICAO_ENSINO  IS NOT NULL " + 
			" 			THEN PAISIESTITULO.NM_PAIS " + 
			" 			ELSE PAISIESTITULOEXTERIOR.NM_PAIS " + 
			"         END AS NOME_PAIS_IES_TITULO, " + 
			"         IESTITULO.SG_INSTITUICAO_ENSINO AS SG_IES_TITULO, " + 
			"  		  CASE " + 
			" 		 	WHEN TITULO.ID_INSTITUICAO_ENSINO IS NOT NULL " + 
			" 			THEN PESSOAIESTITULO.NM_PESSOA " + 
			" 			ELSE TITULO.NM_INSTITUICAO_EXTERIOR " + 
			"         END AS NOME_IES_TITULO, " + 
			"         (SELECT SUM(O.QUANTIDADE) " + 
			"            FROM ORIENTACOES O " + 
			"           WHERE O.ID_DOCENTE = D.ID_DOCENTE " + 
			"    	        AND O.ID_PROGRAMA = P.ID_PROGRAMA " +
			"				AND O.IN_PRINCIPAL = 1" + 
			"             AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoMestrado, :grauMestradoProfissional)) AS QTD_ORIENTACOES_MESTRADO, " + 
			"         (SELECT SUM(O.QUANTIDADE) " + 
			"            FROM ORIENTACOES O " + 
			"           WHERE O.ID_DOCENTE = D.ID_DOCENTE " + 
			" 				AND O.ID_PROGRAMA = P.ID_PROGRAMA " +
			"				AND O.IN_PRINCIPAL = 1" + 
			"             AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoDoutorado, :grauDoutoradoProfissional)) AS QTD_ORIENTACOES_DOUTORADO, " +
			"		  (SELECT SUM(O.QUANTIDADE)   " + 
			"			 FROM ORIENTACOES O   " + 
			"		    WHERE O.ID_DOCENTE = D.ID_DOCENTE" + 
			"		   		AND O.ID_PROGRAMA = P.ID_PROGRAMA" + 
			"          		AND O.IN_PRINCIPAL = 0" + 
			"		      AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoMestrado, :grauMestradoProfissional)) AS QTD_COORIENTACOES_MESTRADO," + 
			"          (SELECT SUM(O.QUANTIDADE)   " + 
			"			  FROM ORIENTACOES O   " + 
			"			WHERE O.ID_DOCENTE = D.ID_DOCENTE " + 
			"           	AND O.IN_PRINCIPAL = 0" + 
			"           	AND O.ID_PROGRAMA = P.ID_PROGRAMA   " + 
			"			  AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoDoutorado, :grauDoutoradoProfissional)) AS QTD_COORIENTACOES_DOUTORADO," + 
			"         DQ.QT_ORIENTANDO_PROJETO_FINAL AS ORIENTACOES_MONOGRAFIA, " + 
			"         DQ.NR_DISCIPLINA, " + 
			"         DQ.QT_ORIENTANDO_INICIACAO_CIENTI, " + 
			"         DQ.QT_ORIENTANDO_TUTORIA, " + 
			"         DQ.QT_CARGA_HORARIA_ANUAL_GRAD, " + 
			"         (SELECT SUM(O.QUANTIDADE) " + 
			"            FROM ORIENTACOES O " + 
			"           WHERE O.ID_DOCENTE = D.ID_DOCENTE " + 
			" 			AND O.ID_PROGRAMA != P.ID_PROGRAMA " + 
			"             AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA " +
			"             AND O.IN_PRINCIPAL = 1" + 
			"             AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoMestrado)) AS QTD_ORIENT_MESTRADO_EXT, " + 
			"         (SELECT SUM(O.QUANTIDADE) " + 
			"            FROM ORIENTACOES O " + 
			"           WHERE O.ID_DOCENTE = D.ID_DOCENTE " + 
			" 			AND O.ID_PROGRAMA != P.ID_PROGRAMA " + 
			"             AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA " +
			"			  AND O.IN_PRINCIPAL = 1	" + 
			"             AND O.ID_GRAU_ACADEMICO IN (:grauMestradoProfissional)) AS QTD_ORIENT_MESTRADO_PROF_EXT, " + 
			"         (SELECT SUM(O.QUANTIDADE) " + 
			"            FROM ORIENTACOES O " + 
			"           WHERE O.ID_DOCENTE = D.ID_DOCENTE " + 
			" 			AND O.ID_PROGRAMA != P.ID_PROGRAMA " + 
			"             AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA " +
			"			  AND O.IN_PRINCIPAL = 1" + 
			"             AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoDoutorado)) AS QTD_ORIENT_DOUTORADO_EXT, " + 
			"         (SELECT SUM(O.QUANTIDADE) " + 
			"            FROM ORIENTACOES O " + 
			"           WHERE O.ID_DOCENTE = D.ID_DOCENTE " + 
			" 			AND O.ID_PROGRAMA != P.ID_PROGRAMA " + 
			"             AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA" +
			"			  AND O.IN_PRINCIPAL = 1 " + 
			"             AND O.ID_GRAU_ACADEMICO IN (:grauDoutoradoProfissional)) AS QTD_ORIENT_DOUTORADO_PROF_EXT, " +
			"		  (SELECT SUM(O.QUANTIDADE)   " + 
			"			 FROM ORIENTACOES O   " + 
			"			WHERE O.ID_DOCENTE = D.ID_DOCENTE   " + 
			"			AND O.ID_PROGRAMA != P.ID_PROGRAMA   " + 
			"			AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA   " + 
			"           AND O.IN_PRINCIPAL = 0" + 
			"			AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoMestrado)) AS QTD_COORIENT_MESTRADO_EXT,   " + 
			"		  (SELECT SUM(O.QUANTIDADE)   " + 
			"			 FROM ORIENTACOES O   " + 
			"			WHERE O.ID_DOCENTE = D.ID_DOCENTE   " + 
			"			AND O.ID_PROGRAMA != P.ID_PROGRAMA   " + 
			"			AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA   " + 
			"           AND O.IN_PRINCIPAL = 0" + 
			"			AND O.ID_GRAU_ACADEMICO IN (:grauMestradoProfissional)) AS QTD_COORIENT_MESTRADO_PROF_EXT,   " + 
			"		  (SELECT SUM(O.QUANTIDADE)   " + 
			"			 FROM ORIENTACOES O   " + 
			"			WHERE O.ID_DOCENTE = D.ID_DOCENTE   " + 
			"			AND O.ID_PROGRAMA != P.ID_PROGRAMA   " + 
			"			AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA   " + 
			"           AND O.IN_PRINCIPAL = 0" + 
			"			AND O.ID_GRAU_ACADEMICO IN (:grauAcademicoDoutorado)) AS QTD_COORIENT_DOUTORADO_EXT,   " + 
			"		  (SELECT SUM(O.QUANTIDADE)   " + 
			"			 FROM ORIENTACOES O   " + 
			"		    WHERE O.ID_DOCENTE = D.ID_DOCENTE   " + 
			"			AND O.ID_PROGRAMA != P.ID_PROGRAMA   " + 
			"		    AND O.ID_PESSOA = PES_DOCENTE.ID_PESSOA   " + 
			"           AND O.IN_PRINCIPAL = 0" + 
			"			AND O.ID_GRAU_ACADEMICO IN (:grauDoutoradoProfissional)) AS QTD_COOR_DOUTORADO_PROF_EXT,"+
			"		  TOTAL_AFASTAMENTO.qtd_afastamento, " +
			"         MOT_AFAST.NM_MOTIVO_AFASTAMENTO, " + 
			"         TO_CHAR(AFAST.DT_INICIO_AFASTAMENTO, 'DD/MM/YYYY') AS DT_INICIO_AFASTAMENTO, " + 
			"         TO_CHAR(AFAST.DT_FIM_AFASTAMENTO, 'DD/MM/YYYY') AS DT_FIM_AFASTAMENTO, " + 
			" 		  CASE " + 
			"           WHEN EXISTS (SELECT 1 " + 
			"                          FROM PPG_ONLINE.DOCENTE_MINTER_DINTER DMD " + 
			"                         WHERE DMD.ID_DOCENTE = D.ID_DOCENTE " + 
			"                           AND EXTRACT(YEAR FROM DMD.DT_INICIO) >= :ano " + 
			"                           AND (DMD.DT_FIM IS NULL OR EXTRACT(YEAR FROM DMD.DT_FIM) <= :ano)) " + 
			"           THEN 'Sim' " + 
			"           ELSE 'Não' " + 
			"         END AS IN_VINCULO_PCI" + 
			"    FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"         INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"         INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"         INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_PRINCIPAL ON IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO " + 
			"         INNER JOIN CORPORATIVO.PESSOA PES_IES_PRINCIPAL ON PES_IES_PRINCIPAL.ID_PESSOA = IES_PRINCIPAL.ID_INSTITUICAO_ENSINO" + 
			"         INNER JOIN PPG_ONLINE.DOCENTE D ON D.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = D.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"         INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO " + 
			"         INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"         INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = D.ID_RELACIONAMENTO " + 
			"         INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL " + 
			"         INNER JOIN CORPORATIVO.PESSOA_FISICA PES_FIS_DOCENTE ON PES_FIS_DOCENTE.ID_PESSOA_FISICA = PP.ID_PESSOA " + 
			"         INNER JOIN CORPORATIVO.PESSOA PES_DOCENTE ON PES_DOCENTE.ID_PESSOA = PP.ID_PESSOA " + 
			"         INNER JOIN CORPORATIVO.PAPEL_PESSOA PPIES ON PPIES.ID_PAPEL_PESSOA = RP.ID_SUPER_PAPEL " + 
			"         INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_DOCENTE ON IES_DOCENTE.ID_INSTITUICAO_ENSINO = PPIES.ID_PESSOA " + 
			"         INNER JOIN CORPORATIVO.PESSOA PES_IES_DOCENTE ON PES_IES_DOCENTE.ID_PESSOA = IES_DOCENTE.ID_INSTITUICAO_ENSINO " + 
			"         LEFT JOIN CORPORATIVO.VINCULO_EMPREGO VE ON VE.ID_PROGRAMA_SNPG = P.ID_PROGRAMA AND VE.ID_RELACIONAMENTO = RP.ID_RELACIONAMENTO " + 
			"         INNER JOIN PPG_ONLINE.DOCENTE_CATEGORIA DC ON DC.ID_DOCENTE = D.ID_DOCENTE " + 
			"         INNER JOIN PPG_ONLINE.CATEGORIA_DOCENTE CD ON CD.ID_CATEGORIA_DOCENTE = DC.ID_CATEGORIA_DOCENTE " + 
			"		  LEFT JOIN ( " + 
			"                  SELECT * " + 
			"                  FROM SAC_LEGADO.SICA_BOLSA sb " + 
			"                  JOIN SAC_LEGADO.SICA_DADOS_PESSOAIS sd ON sb.IDENTIFICADOR = sd.IDENTIFICADOR " + 
			"                  WHERE sb.MODALIDADE = :tipoBolsaCNPq " + 
			"               ) BOLSA ON BOLSA.DOCUMENTO = PES_DOCENTE.DS_IDENTIFICADOR_REGISTRADO " + 
			"         LEFT JOIN CORPORATIVO.PAIS PAIS ON PAIS.ID_PAIS = PES_DOCENTE.ID_PAIS " + 
			"         LEFT JOIN CORPORATIVO.TITULO_PESSOA TITULO ON TITULO.ID_PESSOA_FISICA = PES_FIS_DOCENTE.ID_PESSOA_FISICA " + 
			" 		  LEFT JOIN CORPORATIVO.GRAU_ACADEMICO GRAUTITULO ON TITULO.ID_GRAU_ACADEMICO = GRAUTITULO.ID_GRAU_ACADEMICO " + 
			" 		  LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO AREATITULO ON AREATITULO.ID_AREA_CONHECIMENTO = TITULO.ID_AREA_CONHECIMENTO" + 
			" 		  LEFT JOIN CORPORATIVO.PESSOA PESSOAIESTITULO ON PESSOAIESTITULO.ID_PESSOA = TITULO.ID_INSTITUICAO_ENSINO  " + 
			" 		  LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO IESTITULO ON IESTITULO.ID_INSTITUICAO_ENSINO = TITULO.ID_INSTITUICAO_ENSINO  " + 
			" 		  LEFT JOIN CORPORATIVO.PAIS PAISIESTITULO ON PESSOAIESTITULO.ID_PAIS = PAISIESTITULO.ID_PAIS " + 
			" 		  LEFT JOIN CORPORATIVO.PAIS PAISIESTITULOEXTERIOR ON PAISIESTITULOEXTERIOR.ID_PAIS = TITULO.ID_PAIS_INSTITUICAO_EXTERIOR " + 
			"         LEFT JOIN PPG_ONLINE.DOCENTE_QUANTITATIVO DQ ON DQ.ID_DOCENTE = D.ID_DOCENTE AND DQ.AN_DOCENTE_QUANTITATIVO = :ano" +
			"		  LEFT JOIN TOTAL_AFASTAMENTO TOTAL_AFASTAMENTO ON D.ID_DOCENTE = TOTAL_AFASTAMENTO.ID_DOCENTE " +
			"         LEFT JOIN PPG_ONLINE.DOCENTE_AFASTAMENTO AFAST ON AFAST.ID_DOCENTE = D.ID_DOCENTE " + 
			"                                                       AND EXTRACT(YEAR FROM AFAST.DT_INICIO_AFASTAMENTO) <= :ano" + 
			"                                                       AND (AFAST.DT_FIM_AFASTAMENTO IS NULL OR EXTRACT(YEAR FROM AFAST.DT_FIM_AFASTAMENTO) >= :ano)" + 
			"         LEFT JOIN PPG_ONLINE.MOTIVO_AFASTAMENTO MOT_AFAST ON AFAST.ID_MOTIVO_AFASTAMENTO = MOT_AFAST.ID_MOTIVO_AFASTAMENTO " + 
			"   	  LEFT JOIN IDENTIFICADORES CPF ON CPF.ID_DOCENTE = D.ID_DOCENTE " + 
			"  		                               AND CPF.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorCPF" + 
			"  		  LEFT JOIN IDENTIFICADORES PASSAPORTE ON PASSAPORTE.ID_DOCENTE = D.ID_DOCENTE " + 
			"  		                                      AND PASSAPORTE.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorPassaporte" + 
			"         LEFT JOIN IDENTIFICADORES ORCID ON ORCID.ID_DOCENTE = D.ID_DOCENTE " + 
			"  		                                 AND ORCID.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorOrcid" + 
			"  		  LEFT JOIN IDENTIFICADORES LATTES ON LATTES.ID_DOCENTE = D.ID_DOCENTE " + 
			"  		                                  AND LATTES.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorLattes" + 
			"  		  LEFT JOIN EMAIL_PRINCIPAL EMAIL_PRINCIPAL ON EMAIL_PRINCIPAL.ID_DOCENTE = D.ID_DOCENTE" + 
			"         LEFT JOIN EMAIL_SECUNDARIO EMAIL_SECUNDARIO ON EMAIL_SECUNDARIO.ID_DOCENTE = D.ID_DOCENTE" + 
			"         LEFT JOIN NOMES_ABNT NOME_ABNT ON NOME_ABNT.ID_DOCENTE = D.ID_DOCENTE" + 
			"   WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"     AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			" 	  AND DC.DT_INICIO = (SELECT MAX(DC2.DT_INICIO) " + 
			" 		                    FROM PPG_ONLINE.DOCENTE_CATEGORIA DC2" + 
			" 		                   WHERE EXTRACT (YEAR FROM DC2.DT_INICIO) <= :ano " + 
			"                            AND (DC2.DT_FIM IS NULL OR EXTRACT (YEAR FROM DC2.DT_FIM) >= :ano) " + 
			"                            AND DC2.ID_DOCENTE = D.ID_DOCENTE) " + 
			"  	 AND (TITULO.ID_TITULO_PESSOA IS NULL " + 
			"  	      OR TITULO.ID_TITULO_PESSOA = (SELECT MAX(tp2.ID_TITULO_PESSOA) " + 
			"  	                                      FROM CORPORATIVO.TITULO_PESSOA TP2 " + 
			"                                              INNER JOIN CORPORATIVO.GRAU_ACADEMICO GTP2 ON TP2.ID_GRAU_ACADEMICO = GTP2.ID_GRAU_ACADEMICO " + 
			"  		                                 WHERE GTP2.NR_ORDEM_HIERARQUIA = (SELECT MIN(GTP.NR_ORDEM_HIERARQUIA) " + 
			"  		                                                                     FROM CORPORATIVO.TITULO_PESSOA TP1 " + 
			"                                                                                 INNER JOIN CORPORATIVO.GRAU_ACADEMICO GTP ON TP1.ID_GRAU_ACADEMICO = GTP.ID_GRAU_ACADEMICO " + 
			"                                                                            WHERE TP1.ID_PESSOA_FISICA = PES_DOCENTE.ID_PESSOA " + 
			"                                                                              AND TP1.DT_FIM_TITULO IS NOT NULL" + 
			"   		                                                                   AND TP1.ID_INSTITUICAO_ENSINO IS NOT NULL)" + 
			"  										   AND TP2.DT_FIM_TITULO IS NOT NULL " + 
			"  										   AND TP2.ID_INSTITUICAO_ENSINO IS NOT NULL " + 
			"                                          AND TP2.ID_PESSOA_FISICA = PES_DOCENTE.ID_PESSOA))" + 
			"      AND (AFAST.ID_DOCENTE_AFASTAMENTO IS NULL" + 
			"           OR AFAST.DT_INICIO_AFASTAMENTO = (SELECT MAX(A2.DT_INICIO_AFASTAMENTO) " + 
			"                                               FROM PPG_ONLINE.DOCENTE_AFASTAMENTO A2 " + 
			"  			                                   WHERE D.ID_DOCENTE = A2.ID_DOCENTE" + 
			"  			                                     AND EXTRACT(YEAR FROM A2.DT_INICIO_AFASTAMENTO) <= :ano" + 
			"                                                 AND (A2.DT_FIM_AFASTAMENTO IS NULL OR EXTRACT(YEAR FROM A2.DT_FIM_AFASTAMENTO) >= :ano))) ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioDocenteConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		// Variável
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		// Fixo
		query.setParameter("finalidadeEnderecoContato", TipoFinalidadeEndereco.CONTATO);
		query.setParameter("indicadorPrincipal", "S");
		query.setParameter("tipoBolsaCNPq", SicaBolsa.MODALIDADE_PRODUTIVIDADE_PESQUISA);
		query.setParameter("tipoIdentificadorPassaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		query.setParameter("tipoIdentificadorCPF", TipoIdentificadorRegistrado.CPF);
		query.setParameter("tipoIdentificadorLattes", TipoIdentificadorRegistrado.LATTES);
		query.setParameter("tipoIdentificadorOrcid", TipoIdentificadorRegistrado.ORCID);
		query.setParameter("grauAcademicoMestrado", GrauAcademico.MESTRADO_ACADEMICO);
		query.setParameter("grauMestradoProfissional", GrauAcademico.MESTRADO_PROFISSIONAL);
		query.setParameter("grauAcademicoDoutorado", GrauAcademico.DOUTORADO);
		query.setParameter("grauDoutoradoProfissional", GrauAcademico.DOUTORADO_PROFISSIONAL);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioDocenteConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioDocenteConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioDocenteConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {

			int i = 0;
			
			registro = new RegistroRelatorioDocenteConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdDocente(parseLong(resultado[i++]));
			registro.setIdPessoa(parseLong(resultado[i++]));
			registro.setNomeDocente(parseString(resultado[i++]));
			registro.setTipoDocumento(parseString(resultado[i++]));
			registro.setNumeroDocumento(parseString(resultado[i++]));
			registro.setNumeroCurriculoLattes(parseString(resultado[i++]));
			Long idVinculo = parseLong(resultado[i++]);
			String tipoVinculo = parseString(resultado[i++]);
			if (idVinculo != null && idVinculo > 0)
				registro.setTipoVinculoEmpregaticio(TipoVinculo.getDenominacaoById(tipoVinculo != null ? new Long(tipoVinculo) : Character.getNumericValue(TipoVinculo.NENHUM.getId())));
			
			String regimeTrabalho = parseString(resultado[i++]);
			if (regimeTrabalho != null) {
				registro.setRegimeTrabalho(TipoRegimeTrabalho.getDenominacaoById(new Long(regimeTrabalho)));				
			}
			registro.setDataAdmissao(parseString(resultado[i++]));
			registro.setDataDesligamento(parseString(resultado[i++]));
			registro.setCategoria(parseString(resultado[i++]));
			registro.setInicioCategoria(parseString(resultado[i++]));
			registro.setFimCategoria(parseString(resultado[i++]));
			registro.setCargaHorariaSemanalPrograma(parseLong(resultado[i++]));
			registro.setSiglaIesDocente(parseString(resultado[i++]));
			registro.setNomeIesDocente(parseString(resultado[i++]));
			registro.setTipoBolsaCNPq(parseString(resultado[i++]));
			registro.setModalidadeBolsaCNPq(parseString(resultado[i++]));
			registro.setCategoriaBolsaCNPq(parseString(resultado[i++]));
			registro.setPais(parseString(resultado[i++]));
			String nacionalidade = parseString(resultado[i++]);
			registro.setNacionalidade(nacionalidade != null ? nacionalidade : "Estrangeiro");
			registro.setDataNascimento(parseString(resultado[i++]));
			registro.setEmail(parseString(resultado[i++]));
			registro.setOrcid(parseString(resultado[i++]));
			registro.setAbreviatura(parseString(resultado[i++]));
			registro.setTitulacao(parseString(resultado[i++]));
			registro.setAnoTitulacao(parseLong(resultado[i++]));
			registro.setAreaConhecimentoTitulacao(parseString(resultado[i++]));
			registro.setPaisTitulacao(parseString(resultado[i++]));
			registro.setSiglaIesTitulacao(parseString(resultado[i++]));
			registro.setNomeIesTitulacao(parseString(resultado[i++]));
			registro.setQuantidadeOrientacoesMestrado(parseLong(resultado[i++]));
			registro.setQuantidadeOrientacoesDoutorado(parseLong(resultado[i++]));	
			registro.setQuantidadeCoorientacoesMestrado(parseLong(resultado[i++]));
			registro.setQuantidadeCoorientacoesDoutorado(parseLong(resultado[i++]));
			registro.setQuantidadeOrientacoesMonografia(parseLong(resultado[i++]));
			registro.setNumeroDisciplinasGraduacao(parseLong(resultado[i++]));
			registro.setQuantidadeOrientacoesIniciacaoCientifica(parseLong(resultado[i++]));			
			registro.setQuantidadeOrientacoesTutoria(parseLong(resultado[i++]));
			registro.setCargaHorariaAnualGraduacao(parseLong(resultado[i++]));
			registro.setQuantidadeOrientacoesExternasMestrado(parseLong(resultado[i++]));
			registro.setQuantidadeOrientacoesExternasMestradoProfissional(parseLong(resultado[i++]));
			registro.setQuantidadeOrientacoesExternasDoutorado(parseLong(resultado[i++]));
			registro.setQuantidadeOrientacoesExternasDoutoradoProfissional(parseLong(resultado[i++]));
			registro.setQuantidadeCoorientacoesExternasMestrado(parseLong(resultado[i++]));
			registro.setQuantidadeCoorientacoesExternasMestradoProfissional(parseLong(resultado[i++]));
			registro.setQuantidadeCoorientacoesExternasDoutorado(parseLong(resultado[i++]));
			registro.setQuantidadeCoorientacoesExternasDoutoradoProfissional(parseLong(resultado[i++]));
			registro.setQuantidadeAfastamento(parseLong(resultado[i++]));
			registro.setMotivoAfastamento(parseString(resultado[i++]));
			registro.setDataInicioAfastamento(parseString(resultado[i++]));
			registro.setDataFimAfastamento(parseString(resultado[i++]));
			registro.setPossuiVinculoPCI(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
