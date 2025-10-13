package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioDiscenteOrientadorConferenciaDTO;

public class RelatorioDiscenteOrientadorConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 6557711091156416825L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			" WITH IDENTIFICADORES AS (SELECT DISTINCT D.ID_DISCENTE," + 
			"                                 TIR.ID_TIPO_IDENTIFICADOR," + 
			"                                 TIR.DS_TIPO_IDENTIFICADOR," + 
			"                                 IR.DS_IDENTIFICADOR_REGISTRADO" + 
			"    		                 FROM PPG_ONLINE.DISCENTE D" + 
			"          					      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"  							 	  INNER JOIN PPG_ONLINE.DISCENTE_IES DIES ON DIES.ID_DISCENTE = D.ID_DISCENTE " + 
			" 						          INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = DIES.ID_RELACIONAMENTO " + 
			" 						          INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL  " + 
			"    	                          INNER JOIN CORPORATIVO.PESSOA PES ON PES.ID_PESSOA =  PP.ID_PESSOA" + 
			"    	                          INNER JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO IR ON IR.ID_PESSOA = PES.ID_PESSOA" + 
			"    	                          INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO TIR ON TIR.ID_TIPO_IDENTIFICADOR = IR.ID_TIPO_IDENTIFICADOR" + 
			"    		                WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"    		                  AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR DIES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"    		                  AND TIR.ID_TIPO_IDENTIFICADOR IN (:tipoIdentificadorCPF, :tipoIdentificadorPassaporte, :tipoIdentificadorOrcid))," + 
			"         EMAIL_PRINCIPAL AS (SELECT DISTINCT D.ID_DISCENTE," + 
			"  		                             CE_PE.DS_CORREIO_ELETRONICO" + 
			"  		                        FROM PPG_ONLINE.DISCENTE D" + 
			"          					         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"  								     INNER JOIN PPG_ONLINE.DISCENTE_IES DIES ON DIES.ID_DISCENTE = D.ID_DISCENTE " + 
			" 						             INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = DIES.ID_RELACIONAMENTO " + 
			" 						             INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL " + 
			"  		                             INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP.ID_PESSOA" + 
			"  		  	                                                                        AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			"  	 	                       WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"    		                     AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR DIES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"  	 	                         AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			"  		                                                              FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			"  					                                                 WHERE CE_PE2.ID_PESSOA = PP.ID_PESSOA" + 
			"  					  	                                               AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			"  					  	                                               AND CE_PE2.IN_PRINCIPAL_FINALIDADE = :indicadorPrincipal))," + 
			"  	  EMAIL_SECUNDARIO AS (SELECT DISTINCT D.ID_DISCENTE," + 
			"  			                      CE_PE.DS_CORREIO_ELETRONICO" + 
			"  			                 FROM PPG_ONLINE.DISCENTE D" + 
			"          					      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"  								  INNER JOIN PPG_ONLINE.DISCENTE_IES DIES ON DIES.ID_DISCENTE = D.ID_DISCENTE " + 
			" 						          INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = DIES.ID_RELACIONAMENTO " + 
			" 						          INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL" + 
			"  			                      INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP.ID_PESSOA" + 
			"  			  	                                                                 AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			"  			                WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"    		                  AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR DIES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"  			                  AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			"  			                                                       FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			"  			                                                      WHERE CE_PE2.ID_PESSOA = PP.ID_PESSOA" + 
			"  			  	                                                    AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato" + 
			"  			  	                                                    AND CE_PE2.IN_PRINCIPAL_FINALIDADE <> :indicadorPrincipal))," + 
			"        NOMES_ABNT AS (SELECT DISTINCT D.ID_DISCENTE," + 
			"  		                       ABNT_PIES.NM_ABREVIADO_ABNT" + 
			"  		                  FROM PPG_ONLINE.DISCENTE D" + 
			"          					   INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"  							   INNER JOIN PPG_ONLINE.DISCENTE_IES DIES ON DIES.ID_DISCENTE = D.ID_DISCENTE " + 
			" 						       INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = DIES.ID_RELACIONAMENTO " + 
			" 						       INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL" + 
			"  		                       INNER JOIN CORPORATIVO.NOME_ABNT ABNT_PIES ON ABNT_PIES.ID_PESSOA_FISICA = PP.ID_PESSOA  " + 
			"  		                                                                 AND ABNT_PIES.IN_PRINCIPAL = :indicadorPrincipal " + 
			"  		                 WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"  		                   AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR DIES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"  		                   AND ABNT_PIES.NM_ABREVIADO_ABNT = (SELECT MIN(ABNT2.NM_ABREVIADO_ABNT) " + 
			"  				                                                     FROM CORPORATIVO.NOME_ABNT ABNT2 " + 
			"  				                                                    WHERE ABNT2.ID_PESSOA_FISICA = PP.ID_PESSOA" + 
			"  				                                                      AND ABNT2.IN_PRINCIPAL = :indicadorPrincipal)), " +
			"           CATEGORIAS AS (SELECT DISTINCT DOCENTE.ID_DOCENTE," + 
			"   		                      CD.NM_CATEGORIA_DOCENTE" + 
			"   		                 FROM PPG_ONLINE.DISCENTE D" + 
			"           				      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = D.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"   							  INNER JOIN PPG_ONLINE.DISCENTE_IES DIES ON DIES.ID_DISCENTE = D.ID_DISCENTE " + 
			"   							  INNER JOIN PPG_ONLINE.ORIENTACAO ORIENT ON ORIENT.ID_DISCENTE = D.ID_DISCENTE " + 
			"                                                                        AND EXTRACT(YEAR FROM ORIENT.DT_INICIO_ORIENTACAO) <= :ano" + 
			" 	                                                                     AND (ORIENT.DT_FIM_ORIENTACAO IS NULL OR EXTRACT (YEAR FROM ORIENT.DT_FIM_ORIENTACAO) >= :ano)" + 
			"                                 INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP_ORIENT ON RP_ORIENT.ID_RELACIONAMENTO = ORIENT.ID_REL_ORIENTADOR" + 
			" 					              INNER JOIN PPG_ONLINE.DOCENTE DOCENTE ON DOCENTE.ID_RELACIONAMENTO = RP_ORIENT.ID_RELACIONAMENTO AND DOCENTE.ID_PROGRAMA = D.ID_PROGRAMA " + 
			" 					              INNER JOIN PPG_ONLINE.DOCENTE_CATEGORIA DC ON DC.ID_DOCENTE = DOCENTE.ID_DOCENTE" + 
			" 					              INNER JOIN PPG_ONLINE.CATEGORIA_DOCENTE CD ON CD.ID_CATEGORIA_DOCENTE = DC.ID_CATEGORIA_DOCENTE" + 
			" 	                        WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR D.ID_PROGRAMA = :idPrograma)" + 
			"   		                  AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR DIES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"   		                  AND DC.DT_INICIO = (SELECT MAX(DC2.DT_INICIO) " + 
			" 				 	                                FROM PPG_ONLINE.DOCENTE_CATEGORIA DC2" + 
			" 				 		                           WHERE EXTRACT (YEAR FROM DC2.DT_INICIO) <= :ano " + 
			" 				                                     AND (DC2.DT_FIM IS NULL OR EXTRACT (YEAR FROM DC2.DT_FIM) >= :ano) " + 
			" 				                                     AND DC2.ID_DOCENTE = DOCENTE.ID_DOCENTE))" + 
			" SELECT P.ID_PROGRAMA, " + 
			"        P.CD_PROGRAMA_PPG," + 
			"        P.NM_PROGRAMA," + 
			"        AA.NM_AREA_AVALIACAO," + 
			"        IES.SG_INSTITUICAO_ENSINO ," + 
			"        PES_IES.NM_PESSOA AS NOME_IES," + 
			"        IES_DISCENTE.SG_INSTITUICAO_ENSINO AS SG_IES_DISCENTE," + 
			"        PES_IES_DISCENTE.NM_PESSOA AS NOME_IES_DISCENTE," + 
			"        D.ID_DISCENTE," + 
			"        PES_DISCENTE.ID_PESSOA AS ID_PESSOA_DISCENTE," + 
			"        COALESCE(CPF.DS_TIPO_IDENTIFICADOR, PASSAPORTE.DS_TIPO_IDENTIFICADOR) AS TIR_DISCENTE, " + 
			"        COALESCE(CPF.DS_IDENTIFICADOR_REGISTRADO, PASSAPORTE.DS_IDENTIFICADOR_REGISTRADO) AS NR_IR_DISCENTE,  " + 
			"        PES_DISCENTE.NM_PESSOA AS NM_DISCENTE," + 
			"        CASE WHEN PES_FIS_DISCENTE.TP_GENERO = 'M'" + 
			"             THEN 'Masculino'" + 
			"             WHEN PES_FIS_DISCENTE.TP_GENERO = 'F'" + 
			"             THEN 'Feminino'" + 
			"             WHEN PES_FIS_DISCENTE.TP_GENERO = 'X'" + 
			"             THEN 'Não Informado'" + 
			"        END AS SEXO," + 
			"        TO_CHAR(PES_FIS_DISCENTE.DT_NASCIMENTO, 'DD/MM/YYYY') AS DT_NASCIMENTO," + 
			"        RC.NM_COR," + 
			"        CASE WHEN PES_FIS_DISCENTE.IN_NECESSIDADE_ESPECIAL = 0" + 
			"             THEN 'Não'" + 
			"             WHEN PES_FIS_DISCENTE.IN_NECESSIDADE_ESPECIAL = 1" + 
			"             THEN 'Sim'" + 
			"        END AS IN_NECESSIDADE_ESPECIAL," + 
			"        PAIS.NM_PAIS," + 
			"        PAIS.NM_NACIONALIDADE," + 
			"        COALESCE(EMAIL_PRINCIPAL.DS_CORREIO_ELETRONICO, EMAIL_SECUNDARIO.DS_CORREIO_ELETRONICO) AS EMAIL_DISCENTE, " + 
			"        ORCID.DS_IDENTIFICADOR_REGISTRADO AS NR_ORCID, " + 
			"        NOME_ABNT.NM_ABREVIADO_ABNT, " + 
			"        GA.NM_GRAU_ACADEMICO," + 
			"        TSD.NM_TP_DISCENTE_SITUACAO," + 
			"        TO_CHAR(DSC_MATRICULA.DT_SITUACAO, 'DD/MM/YYYY') AS DT_MATRICULA," + 
			"        TO_CHAR(dsc_ano.DT_SITUACAO, 'DD/MM/YYYY') AS DT_SITUACAO, " + 
			"        PES_ORIENT.ID_PESSOA AS ID_PESSOA_ORIENTADOR," + 
			"        PES_ORIENT.NM_PESSOA AS NOME_ORIENTADOR," + 
			"        CASE " + 
			"          WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 3" + 
			"          THEN 'Docente'" + 
			"          WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 45" + 
			"          THEN 'Participante Externo'" + 
			"          WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 59" + 
			"          THEN 'Pós-Doc'" + 
			"          WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 60" + 
			"          THEN 'Egresso'" + 
			"          ELSE TRP_ORIENT.DS_TIPO_RELACIONAMENTO" + 
			"        END AS TIPO_ORIENTADOR," + 
			"        TO_CHAR(ORIENT.DT_INICIO_ORIENTACAO, 'DD/MM/YYYY')," + 
			"        TO_CHAR(ORIENT.DT_FIM_ORIENTACAO, 'DD/MM/YYYY')," + 
			"        CASE" + 
			"          WHEN ORIENT.IN_PRINCIPAL = 1" + 
			"          THEN 'Sim'" + 
			"          WHEN ORIENT.IN_PRINCIPAL = 0" + 
			"          THEN 'Não'" + 
			"        END AS ORIENTADOR_PRINCIPAL," + 
			"        CAT_DOCENTE.NM_CATEGORIA_DOCENTE" + 
			"   FROM PPG_GESTAO.PROGRAMA_PPG P" + 
			"        INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL" + 
			"        INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO" + 
			"        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES.IN_IES_PRINCIPAL = 1" + 
			"        INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO" + 
			"        INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO" + 
			"        INNER JOIN PPG_ONLINE.DISCENTE D ON D.ID_PROGRAMA = P.ID_PROGRAMA" + 
			"        INNER JOIN PPG_ONLINE.DISCENTE_IES DIES ON DIES.ID_DISCENTE = D.ID_DISCENTE" + 
			"        INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_DISCENTE ON IES_DISCENTE.ID_INSTITUICAO_ENSINO = DIES.ID_INSTITUICAO_ENSINO" + 
			"        INNER JOIN CORPORATIVO.PESSOA PES_IES_DISCENTE ON PES_IES_DISCENTE.ID_PESSOA = IES_DISCENTE.ID_INSTITUICAO_ENSINO" + 
			"        INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = DIES.ID_RELACIONAMENTO" + 
			"        INNER JOIN CORPORATIVO.PAPEL_PESSOA PP ON PP.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL" + 
			"        INNER JOIN CORPORATIVO.PESSOA_FISICA PES_FIS_DISCENTE ON PES_FIS_DISCENTE.ID_PESSOA_FISICA = PP.ID_PESSOA" + 
			"        INNER JOIN CORPORATIVO.PESSOA PES_DISCENTE ON PES_DISCENTE.ID_PESSOA = PP.ID_PESSOA" + 
			"        INNER JOIN CORPORATIVO.GRAU_ACADEMICO GA ON GA.ID_GRAU_ACADEMICO = D.ID_GRAU_ACADEMICO" + 
			"        INNER JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO DSC_MATRICULA ON DSC_MATRICULA.ID_DISCENTE = D.ID_DISCENTE AND DSC_MATRICULA.ID_TP_DISCENTE_SITUACAO = :tipoSituacaoDiscenteMatriculado " + 
			" 		 INNER JOIN PPG_ONLINE.DISCENTE_SITUACAO_CURSO DSC_ANO ON DSC_ANO.ID_DISCENTE = D.ID_DISCENTE" + 
			" 		 INNER JOIN PPG_ONLINE.TP_SITUACAO_DISCENTE TSD ON TSD.ID_TP_DISCENTE_SITUACAO = DSC_ANO.ID_TP_DISCENTE_SITUACAO " + 
			"        LEFT JOIN CORPORATIVO.RACA_COR RC ON RC.ID_RACA_COR = PES_FIS_DISCENTE.ID_RACA_COR" + 
			"        LEFT JOIN CORPORATIVO.PAIS PAIS ON PAIS.ID_PAIS = PES_DISCENTE.ID_PAIS" + 
			"        LEFT JOIN PPG_ONLINE.ORIENTACAO ORIENT ON ORIENT.ID_DISCENTE = D.ID_DISCENTE" +
			"                                              AND EXTRACT(YEAR FROM ORIENT.DT_INICIO_ORIENTACAO) <= :ano " +
            "                                              AND (ORIENT.DT_FIM_ORIENTACAO IS NULL OR EXTRACT (YEAR FROM ORIENT.DT_FIM_ORIENTACAO) >= :ano) " +
			"        LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP_ORIENT ON RP_ORIENT.ID_RELACIONAMENTO = ORIENT.ID_REL_ORIENTADOR" + 
			"        LEFT JOIN CORPORATIVO.TIPO_RELACIONAMENTO_PESSOA TRP_ORIENT ON TRP_ORIENT.ID_TIPO_RELACIONAMENTO = RP_ORIENT.ID_TIPO_RELACIONAMENTO" + 
			"        LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_ORIENT ON PP_ORIENT.ID_PAPEL_PESSOA = RP_ORIENT.ID_SUB_PAPEL" + 
			"        LEFT JOIN CORPORATIVO.PESSOA PES_ORIENT ON PES_ORIENT.ID_PESSOA = PP_ORIENT.ID_PESSOA" + 
			"        LEFT JOIN PPG_ONLINE.DOCENTE DOCENTE ON DOCENTE.ID_RELACIONAMENTO = RP_ORIENT.ID_RELACIONAMENTO AND DOCENTE.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"        LEFT JOIN CATEGORIAS CAT_DOCENTE ON CAT_DOCENTE.ID_DOCENTE = DOCENTE.ID_DOCENTE " + 
			"        LEFT JOIN IDENTIFICADORES CPF ON CPF.ID_DISCENTE = D.ID_DISCENTE " + 
			"   	                              AND CPF.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorCPF" + 
			"   	 LEFT JOIN IDENTIFICADORES PASSAPORTE ON PASSAPORTE.ID_DISCENTE = D.ID_DISCENTE " + 
			"   	                                     AND PASSAPORTE.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorPassaporte" + 
			"        LEFT JOIN IDENTIFICADORES ORCID ON ORCID.ID_DISCENTE = D.ID_DISCENTE " + 
			"   	                                AND ORCID.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorOrcid" + 
			"   	 LEFT JOIN EMAIL_PRINCIPAL EMAIL_PRINCIPAL ON EMAIL_PRINCIPAL.ID_DISCENTE = D.ID_DISCENTE" + 
			"        LEFT JOIN EMAIL_SECUNDARIO EMAIL_SECUNDARIO ON EMAIL_SECUNDARIO.ID_DISCENTE = D.ID_DISCENTE" + 
			"        LEFT JOIN NOMES_ABNT NOME_ABNT ON NOME_ABNT.ID_DISCENTE = D.ID_DISCENTE" + 
			"  WHERE D.DH_EXCLUSAO IS NULL" + 
			"    AND (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"    AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes OR IES_DISCENTE.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"    AND DSC_MATRICULA.DH_CADASTRO = (SELECT MAX(SIT_ANO_MATRICULA.DH_CADASTRO) AS MAX_DH_CADASTRO_MATRI " + 
			"                                       FROM PPG_ONLINE.DISCENTE_SITUACAO_CURSO SIT_ANO_MATRICULA  " + 
			"                                      WHERE EXTRACT(YEAR FROM SIT_ANO_MATRICULA.DT_SITUACAO) <= :ano " + 
			"                                        AND SIT_ANO_MATRICULA.ID_TP_DISCENTE_SITUACAO = :tipoSituacaoDiscenteMatriculado " + 
			"   	                                 AND D.ID_DISCENTE = SIT_ANO_MATRICULA.ID_DISCENTE) " + 
			" 	AND DSC_ANO.DH_CADASTRO = (SELECT MAX(SIT_ANO.DH_CADASTRO) AS MAX_DH_CADASTRO " + 
			"	 	                         FROM PPG_ONLINE.DISCENTE_SITUACAO_CURSO SIT_ANO  " + 
			" 		                        WHERE EXTRACT(YEAR FROM SIT_ANO.DT_SITUACAO) <= :ano " + 
			" 		                          AND D.ID_DISCENTE = SIT_ANO.ID_DISCENTE) " + 
			" 	AND (EXTRACT(YEAR FROM DSC_ANO.DT_SITUACAO) = :ano " + 
			"		 OR (TSD.CD_VALOR <> :codSaida AND EXTRACT(YEAR FROM DSC_ANO.DT_SITUACAO) <= :ano))" + 
			"   AND DIES.DH_INICIO = (SELECT MAX(SIT_ANO_IES.DH_INICIO) AS MAX_DH_INICIO_IES " + 
			"                           FROM PPG_ONLINE.DISCENTE_IES SIT_ANO_IES " + 
			"                          WHERE EXTRACT(YEAR FROM SIT_ANO_IES.DH_INICIO) <= :ano " + 
			"                            AND D.ID_DISCENTE = SIT_ANO_IES.ID_DISCENTE) ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioDiscenteOrientadorConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		// Variável
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		// Fixo
		query.setParameter("indicadorPrincipal", "S");
		query.setParameter("tipoIdentificadorCPF", TipoIdentificadorRegistrado.CPF);
		query.setParameter("tipoIdentificadorPassaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		query.setParameter("tipoIdentificadorOrcid", TipoIdentificadorRegistrado.ORCID);
		query.setParameter("tipoSituacaoDiscenteMatriculado", DiscenteSituacao.MATRICULADO);
		query.setParameter("codSaida", DiscenteSituacao.COD_SAIDA);
		query.setParameter("finalidadeEnderecoContato", TipoFinalidadeEndereco.CONTATO);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioDiscenteOrientadorConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioDiscenteOrientadorConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioDiscenteOrientadorConferenciaDTO registro = null;
		
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioDiscenteOrientadorConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setSiglaIesDiscente(parseString(resultado[i++]));
			registro.setNomeIesDiscente(parseString(resultado[i++]));
			registro.setIdDiscente(parseLong(resultado[i++]));
			registro.setIdPessoa(parseLong(resultado[i++]));
			registro.setTipoDocumento(parseString(resultado[i++]));
			registro.setNumeroDocumento(parseString(resultado[i++]));
			registro.setNomeDiscente(parseString(resultado[i++]));
			registro.setGenero(parseString(resultado[i++]));
			registro.setDataNascimento(parseString(resultado[i++]));
			registro.setRacaCor(parseString(resultado[i++]));
			registro.setPortadorDeficiencia(parseString(resultado[i++]));
			registro.setPais(parseString(resultado[i++]));
			String nacionalidade = parseString(resultado[i++]);
			registro.setNacionalidade(nacionalidade != null ? nacionalidade : "Estrangeiro");
			registro.setEmail(parseString(resultado[i++]));
			registro.setOrcid(parseString(resultado[i++]));
			registro.setAbreviatura(parseString(resultado[i++]));
			registro.setNivel(parseString(resultado[i++]));
			registro.setSituacao(parseString(resultado[i++]));
			registro.setDataMatricula(parseString(resultado[i++]));
			registro.setDataTitulacao(parseString(resultado[i++]));
			Long idOrientador = parseLong(resultado[i++]);
			if (ValidatorUtil.isNotEmpty(idOrientador)) {
				registro.setIdPessoaOrientador(idOrientador);				
			}
			registro.setNomeOrientador(parseString(resultado[i++]));
			registro.setTipoOrientador(parseString(resultado[i++]));
			registro.setInicioOrientacao(parseString(resultado[i++]));
			registro.setFimOrientacao(parseString(resultado[i++]));
			registro.setOrientadorPrincipal(parseString(resultado[i++]));
			registro.setCategoriaDocenteOrientador(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
