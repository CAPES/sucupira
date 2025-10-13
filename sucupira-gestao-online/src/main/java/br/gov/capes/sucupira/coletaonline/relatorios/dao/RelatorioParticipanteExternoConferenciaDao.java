package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioParticipanteExternoConferenciaDTO;

public class RelatorioParticipanteExternoConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = 5160171842731777604L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			" WITH PARTICIPACOES AS (SELECT DISTINCT TIPO.NM_TP_PARTICIPACAO," + 
			"                               TIPOPARTEXT.ID_PARTICIPANTE_PPG_IES " + 
			"  		                   FROM PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE TIPOPARTEXT " + 
			"  		                        INNER JOIN PPG_ONLINE.TP_PARTICIPACAO TIPO ON TIPOPARTEXT.ID_TP_PARTICIPACAO = TIPO.ID_TP_PARTICIPACAO" + 
			"  		                        INNER JOIN PPG_ONLINE.PARTICIPANTE_PPG_IES PIES ON PIES.ID_PARTICIPANTE_PPG_IES = TIPOPARTEXT.ID_PARTICIPANTE_PPG_IES" + 
			"  		                        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PIES.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"  		                        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PIES.ID_PROGRAMA_INSTITUICAO_ENSINO = PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"  		                  WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR PIES.ID_PROGRAMA = :idPrograma) " + 
			"                           AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"  		                    AND EXTRACT(YEAR FROM TIPOPARTEXT.DH_INICIO) <= :ano " + 
			"  			                AND (TIPOPARTEXT.DH_FIM IS NULL OR EXTRACT(YEAR FROM TIPOPARTEXT.DH_FIM) >= :ano))," + 
			"      IDENTIFICADORES AS (SELECT PIES.ID_PARTICIPANTE_PPG_IES," + 
			"                                 TIR.ID_TIPO_IDENTIFICADOR," + 
			"                                 TIR.DS_TIPO_IDENTIFICADOR," + 
			"                                 IR.DS_IDENTIFICADOR_REGISTRADO" + 
			"  		                    FROM PPG_ONLINE.PARTICIPANTE_PPG_IES PIES" + 
			"  		                         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PIES.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"  		                         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PIES.ID_PROGRAMA_INSTITUICAO_ENSINO = PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
			"  		                         INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL_PE ON REL_PE.ID_RELACIONAMENTO = PIES.ID_RELACIONAMENTO  " + 
			"  	                             INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_PE ON PP_PE.ID_PAPEL_PESSOA = REL_PE.ID_SUB_PAPEL  " + 
			"  	                             INNER JOIN CORPORATIVO.PESSOA PES_PE ON PES_PE.ID_PESSOA =  PP_PE.ID_PESSOA" + 
			"  	                             INNER JOIN CORPORATIVO.IDENTIFICADOR_REGISTRADO IR ON IR.ID_PESSOA = PES_PE.ID_PESSOA" + 
			"  	                             INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO TIR ON TIR.ID_TIPO_IDENTIFICADOR = IR.ID_TIPO_IDENTIFICADOR" + 
			"  		                  WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR PIES.ID_PROGRAMA = :idPrograma) " + 
			"                           AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"  		                    AND TIR.ID_TIPO_IDENTIFICADOR IN (:tipoIdentificadorCPF, :tipoIdentificadorPassaporte, :tipoIdentificadorOrcid, :tipoIdentificadorCapes))," + 
			"      EMAIL_PRINCIPAL AS (SELECT PIES.ID_PARTICIPANTE_PPG_IES," + 
			"		                         CE_PE.DS_CORREIO_ELETRONICO" + 
			"		                    FROM PPG_ONLINE.PARTICIPANTE_PPG_IES PIES" + 
			"		                         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PIES.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"		                         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PIES.ID_PROGRAMA_INSTITUICAO_ENSINO = PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
			"		                         INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL_PE ON REL_PE.ID_RELACIONAMENTO = PIES.ID_RELACIONAMENTO  " + 
			"		                         INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_PE ON PP_PE.ID_PAPEL_PESSOA = REL_PE.ID_SUB_PAPEL" + 
			"		                         INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP_PE.ID_PESSOA" + 
			"		  	                                                                    AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			"	 	                   WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR PIES.ID_PROGRAMA = :idPrograma) " + 
			"                            AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"	 	                     AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			"		                                                          FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			"					                                             WHERE CE_PE2.ID_PESSOA = PP_PE.ID_PESSOA" + 
			"					  	                                           AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			"					  	                                           AND CE_PE2.IN_PRINCIPAL_FINALIDADE = :indicadorPrincipal))," + 
			"	  EMAIL_SECUNDARIO AS (SELECT PIES.ID_PARTICIPANTE_PPG_IES," + 
			"			                      CE_PE.DS_CORREIO_ELETRONICO" + 
			"			                 FROM PPG_ONLINE.PARTICIPANTE_PPG_IES PIES" + 
			"			                      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PIES.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"			                      INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PIES.ID_PROGRAMA_INSTITUICAO_ENSINO = PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
			"			                      INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL_PE ON REL_PE.ID_RELACIONAMENTO = PIES.ID_RELACIONAMENTO  " + 
			"			                      INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_PE ON PP_PE.ID_PAPEL_PESSOA = REL_PE.ID_SUB_PAPEL" + 
			"			                      INNER JOIN CORPORATIVO.CORREIO_ELETRONICO CE_PE ON CE_PE.ID_PESSOA = PP_PE.ID_PESSOA" + 
			"			  	                                                                 AND CE_PE.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato " + 
			"			                WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR PIES.ID_PROGRAMA = :idPrograma) " + 
			"                             AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"			                  AND CE_PE.ID_CORREIO_ELETRONICO = (SELECT MAX(CE_PE2.ID_CORREIO_ELETRONICO)" + 
			"			                                                       FROM CORPORATIVO.CORREIO_ELETRONICO CE_PE2" + 
			"			                                                      WHERE CE_PE2.ID_PESSOA = PP_PE.ID_PESSOA" + 
			"			  	                                                    AND CE_PE2.ID_FINALIDADE_ENDERECO = :finalidadeEnderecoContato" + 
			"			  	                                                    AND CE_PE2.IN_PRINCIPAL_FINALIDADE <> :indicadorPrincipal))," + 
			"      NOMES_ABNT AS (SELECT PIES.ID_PARTICIPANTE_PPG_IES," + 
			"		                    ABNT_PIES.NM_ABREVIADO_ABNT" + 
			"		               FROM PPG_ONLINE.PARTICIPANTE_PPG_IES PIES" + 
			"		                    INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = PIES.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"		                    INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PIES.ID_PROGRAMA_INSTITUICAO_ENSINO = PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
			"		                    INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL_PE ON REL_PE.ID_RELACIONAMENTO = PIES.ID_RELACIONAMENTO  " + 
			"		                    INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_PE ON PP_PE.ID_PAPEL_PESSOA = REL_PE.ID_SUB_PAPEL" + 
			"		                    INNER JOIN CORPORATIVO.NOME_ABNT ABNT_PIES ON ABNT_PIES.ID_PESSOA_FISICA = PP_PE.ID_PESSOA  " + 
			"		                                                              AND ABNT_PIES.IN_PRINCIPAL = :indicadorPrincipal " + 
			"		              WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR PIES.ID_PROGRAMA = :idPrograma) " + 
			"                       AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"		                AND ABNT_PIES.NM_ABREVIADO_ABNT = (SELECT MIN(ABNT2.NM_ABREVIADO_ABNT) " + 
			"				                                                  FROM CORPORATIVO.NOME_ABNT ABNT2 " + 
			"				                                                 WHERE ABNT2.ID_PESSOA_FISICA = PP_PE.ID_PESSOA" + 
			"				                                                   AND ABNT2.IN_PRINCIPAL = :indicadorPrincipal))" + 
			"  SELECT P.ID_PROGRAMA, " + 
			"         P.CD_PROGRAMA_PPG, " + 
			"         P.NM_PROGRAMA, " + 
			"         AA.NM_AREA_AVALIACAO, " + 
			"         IES.SG_INSTITUICAO_ENSINO, " + 
			"         PES_IES.NM_PESSOA AS NOME_IES, " + 
			"         PES_PE.ID_PESSOA AS ID_PESSOA_PE, " + 
			"         PE.ID_PARTICIPANTE_PPG_IES, " + 
			"         PES_PE.NM_PESSOA AS NM_PE, " + 
			"         COALESCE(CPF.DS_TIPO_IDENTIFICADOR, PASSAPORTE.DS_TIPO_IDENTIFICADOR, IDENTIFICADOR_CAPES.DS_TIPO_IDENTIFICADOR, orcid.ds_tipo_identificador) AS TIR_PE, " + 
			"         COALESCE(CPF.DS_IDENTIFICADOR_REGISTRADO, PASSAPORTE.DS_IDENTIFICADOR_REGISTRADO, IDENTIFICADOR_CAPES.DS_IDENTIFICADOR_REGISTRADO, orcid.ds_tipo_identificador) AS NR_IR_PE, " + 
			"         ORCID.DS_IDENTIFICADOR_REGISTRADO AS ORCID, " + 
			"         COALESCE(EMAIL_PRINCIPAL.DS_CORREIO_ELETRONICO, EMAIL_SECUNDARIO.DS_CORREIO_ELETRONICO) AS EMAIL_PE, " + 
			"         ABNT_PE.NM_ABREVIADO_ABNT, " + 
			"         TO_CHAR(PES_FIS_PE.DT_NASCIMENTO, 'DD/MM/YYYY') AS DT_NASCIMENTO_PE, " + 
			"         CASE  " + 
			"           WHEN PES_FIS_PE.TP_GENERO = 'M' " + 
			"           THEN 'Masculino' " + 
			"           WHEN PES_FIS_PE.TP_GENERO = 'F' " + 
			"           THEN 'Feminino' " + 
			"           WHEN PES_FIS_PE.TP_GENERO = 'X' " + 
			"           THEN 'Indefinido' " + 
			"         END AS GENERO, " +
			"         PAIS_PE.NM_PAIS AS NM_PAIS, " +
			"         PAIS_PE.NM_NACIONALIDADE AS NM_NACIONALIDADE, " + 
			"         PAIS_IES_ORIGEM.NM_PAIS AS PAIS_INSTITUICAO_ORIGEM, " + 
			"         PES_IES_ORIGEM.NM_PESSOA AS INSTITUICAO_ORIGEM, " + 
			"         (SELECT LISTAGG(X.NM_TP_PARTICIPACAO, ', ') WITHIN GROUP (ORDER BY X.NM_TP_PARTICIPACAO) " + 
			"            FROM PARTICIPACOES X " + 
			"  		  WHERE PE.ID_PARTICIPANTE_PPG_IES = X.ID_PARTICIPANTE_PPG_IES) AS TIPOS_PARTICIPACAO, " + 
			"         GRAUTITULO.NM_GRAU_ACADEMICO, " + 
			"         AREATITULO.NM_AREA_CONHECIMENTO AS AREA_CONHECIMENTO_TITULO, " + 
			"         CASE " + 
			" 		 	WHEN TITULO.ID_INSTITUICAO_ENSINO IS NOT NULL " + 
			" 			THEN PESSOAIESTITULO.NM_PESSOA " + 
			" 			ELSE TITULO.NM_INSTITUICAO_EXTERIOR " + 
			"         END AS NOME_IES_TITULO, " + 
			"         EXTRACT(YEAR FROM TITULO.DT_FIM_TITULO) AS AN_TITULO,  " + 
			"         CASE " + 
			" 		 	WHEN TITULO.ID_INSTITUICAO_ENSINO  IS NOT NULL " + 
			" 			THEN PAISIESTITULO.NM_PAIS " + 
			" 			ELSE PAISIESTITULOEXTERIOR.NM_PAIS " + 
			"         END AS NOME_PAIS_IES_TITULO" + 
			"    FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"         INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"         INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"         INNER JOIN PPG_ONLINE.PARTICIPANTE_PPG_IES PE ON PE.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PE.ID_PROGRAMA_INSTITUICAO_ENSINO = PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO " + 
			"         INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO " + 
			"         INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"         INNER JOIN CORPORATIVO.RELACIONAMENTO_PESSOA REL_PE ON REL_PE.ID_RELACIONAMENTO = PE.ID_RELACIONAMENTO  " + 
			"  	      INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_PE ON PP_PE.ID_PAPEL_PESSOA = REL_PE.ID_SUB_PAPEL  " + 
			"  	      INNER JOIN CORPORATIVO.PESSOA PES_PE ON PES_PE.ID_PESSOA =  PP_PE.ID_PESSOA  " + 
			"  	      INNER JOIN CORPORATIVO.PESSOA_FISICA PES_FIS_PE ON PES_FIS_PE.ID_PESSOA_FISICA =  PP_PE.ID_PESSOA  " + 
			"  	      LEFT JOIN CORPORATIVO.PAIS PAIS_PE ON PAIS_PE.ID_PAIS = PES_PE.ID_PAIS" + 
			"         LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_ORIGEM ON IES_ORIGEM.ID_INSTITUICAO_ENSINO = PE.ID_INSTITUICAO_ENSINO_ORIGEM " + 
			"         LEFT JOIN CORPORATIVO.PESSOA PES_IES_ORIGEM ON PES_IES_ORIGEM.ID_PESSOA = IES_ORIGEM.ID_INSTITUICAO_ENSINO" + 
			"         LEFT JOIN CORPORATIVO.PAIS PAIS_IES_ORIGEM ON PAIS_IES_ORIGEM.ID_PAIS = PES_IES_ORIGEM.ID_PAIS" + 
			"         LEFT JOIN CORPORATIVO.TITULO_PESSOA TITULO ON TITULO.ID_PESSOA_FISICA = PES_PE.ID_PESSOA" + 
			" 		  LEFT JOIN CORPORATIVO.GRAU_ACADEMICO GRAUTITULO ON TITULO.ID_GRAU_ACADEMICO = GRAUTITULO.ID_GRAU_ACADEMICO " + 
			" 		  LEFT JOIN CORPORATIVO.AREA_CONHECIMENTO AREATITULO ON AREATITULO.ID_AREA_CONHECIMENTO = TITULO.ID_AREA_CONHECIMENTO" + 
			" 		  LEFT JOIN CORPORATIVO.PESSOA PESSOAIESTITULO ON PESSOAIESTITULO.ID_PESSOA = TITULO.ID_INSTITUICAO_ENSINO  " + 
			" 		  LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO IESTITULO ON IESTITULO.ID_INSTITUICAO_ENSINO = TITULO.ID_INSTITUICAO_ENSINO  " + 
			" 		  LEFT JOIN CORPORATIVO.PAIS PAISIESTITULO ON PESSOAIESTITULO.ID_PAIS = PAISIESTITULO.ID_PAIS " + 
			" 		  LEFT JOIN CORPORATIVO.PAIS PAISIESTITULOEXTERIOR ON PAISIESTITULOEXTERIOR.ID_PAIS = TITULO.ID_PAIS_INSTITUICAO_EXTERIOR" + 
			" 		  LEFT JOIN IDENTIFICADORES CPF ON CPF.ID_PARTICIPANTE_PPG_IES = PE.ID_PARTICIPANTE_PPG_IES " + 
			" 		                               AND CPF.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorCPF" + 
			" 		  LEFT JOIN IDENTIFICADORES PASSAPORTE ON PASSAPORTE.ID_PARTICIPANTE_PPG_IES = PE.ID_PARTICIPANTE_PPG_IES " + 
			" 		                                      AND PASSAPORTE.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorPassaporte" + 
			"          LEFT JOIN IDENTIFICADORES ORCID ON ORCID.ID_PARTICIPANTE_PPG_IES = PE.ID_PARTICIPANTE_PPG_IES " + 
			" 		                                 AND ORCID.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorOrcid" + 
			"		  LEFT JOIN IDENTIFICADORES IDENTIFICADOR_CAPES ON IDENTIFICADOR_CAPES.ID_PARTICIPANTE_PPG_IES = PE.ID_PARTICIPANTE_PPG_IES " + 
			" 		                                      AND IDENTIFICADOR_CAPES.ID_TIPO_IDENTIFICADOR = :tipoIdentificadorCapes" + 
			" 		  LEFT JOIN EMAIL_PRINCIPAL EMAIL_PRINCIPAL ON EMAIL_PRINCIPAL.ID_PARTICIPANTE_PPG_IES = PE.ID_PARTICIPANTE_PPG_IES" + 
			"          LEFT JOIN EMAIL_SECUNDARIO EMAIL_SECUNDARIO ON EMAIL_SECUNDARIO.ID_PARTICIPANTE_PPG_IES = PE.ID_PARTICIPANTE_PPG_IES" + 
			"          LEFT JOIN NOMES_ABNT ABNT_PE ON ABNT_PE.ID_PARTICIPANTE_PPG_IES = PE.ID_PARTICIPANTE_PPG_IES" + 
			"   WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"     AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"     AND (EXISTS (SELECT 1 " + 
			"                    FROM PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE TIPOPARTEXT " + 
			"                   WHERE PE.ID_PARTICIPANTE_PPG_IES = TIPOPARTEXT.ID_PARTICIPANTE_PPG_IES " + 
			"                     AND EXTRACT(YEAR FROM TIPOPARTEXT.DH_INICIO) <= :ano " + 
			"                     AND (TIPOPARTEXT.DH_FIM IS NULL OR EXTRACT(YEAR FROM TIPOPARTEXT.DH_FIM) >= :ano))  " + 
			"   	     OR PE.ID_PARTICIPANTE_PPG_IES NOT IN (SELECT TIPOPARTEXT2.ID_PARTICIPANTE_PPG_IES  " + 
			"                                                 FROM PPG_ONLINE.TP_PARTICIPACAO_PARTICIPANTE TIPOPARTEXT2))  " + 
			"     AND (TITULO.ID_TITULO_PESSOA IS NULL " + 
			"  	      OR TITULO.ID_TITULO_PESSOA = (SELECT MAX(tp2.ID_TITULO_PESSOA) " + 
			"  	                                      FROM CORPORATIVO.TITULO_PESSOA TP2 " + 
			"                                                INNER JOIN CORPORATIVO.GRAU_ACADEMICO GTP2 ON TP2.ID_GRAU_ACADEMICO = GTP2.ID_GRAU_ACADEMICO " + 
			"  		                                 WHERE GTP2.NR_ORDEM_HIERARQUIA = (SELECT MIN(GTP.NR_ORDEM_HIERARQUIA) " + 
			"  		                                                                     FROM CORPORATIVO.TITULO_PESSOA TP1 " + 
			"                                                                                 INNER JOIN CORPORATIVO.GRAU_ACADEMICO GTP ON TP1.ID_GRAU_ACADEMICO = GTP.ID_GRAU_ACADEMICO " + 
			"                                                                           WHERE TP1.ID_PESSOA_FISICA = PES_PE.ID_PESSOA " + 
			"                                                                             AND TP1.DT_FIM_TITULO IS NOT NULL" + 
			"   			                                                              AND TP1.ID_INSTITUICAO_ENSINO IS NOT NULL)" + 
			" 											 AND TP2.DT_FIM_TITULO IS NOT NULL " + 
			" 											 AND TP2.ID_INSTITUICAO_ENSINO IS NOT NULL " + 
			"                                            AND TP2.ID_PESSOA_FISICA = PES_PE.ID_PESSOA))";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioParticipanteExternoConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		//Variáveis
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		//Constantes
		query.setParameter("finalidadeEnderecoContato", TipoFinalidadeEndereco.CONTATO);
		query.setParameter("indicadorPrincipal", "S");
		query.setParameter("tipoIdentificadorCPF", TipoIdentificadorRegistrado.CPF);
		query.setParameter("tipoIdentificadorPassaporte", TipoIdentificadorRegistrado.PASSAPORTE);
		query.setParameter("tipoIdentificadorOrcid", TipoIdentificadorRegistrado.ORCID);
		query.setParameter("tipoIdentificadorCapes", TipoIdentificadorRegistrado.IDENTIFICADOR_CAPES);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioParticipanteExternoConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioParticipanteExternoConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioParticipanteExternoConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioParticipanteExternoConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdPessoa(parseLong(resultado[i++]));
			registro.setIdParticipanteExterno(parseLong(resultado[i++]));
			registro.setNomeParticipanteExterno(parseString(resultado[i++]));
			registro.setTipoDocumento(parseString(resultado[i++]));
			registro.setNumeroDocumento(parseString(resultado[i++]));
			registro.setOrcid(parseString(resultado[i++]));
			registro.setEmail(parseString(resultado[i++]));
			registro.setAbreviatura(parseString(resultado[i++]));
			registro.setDataNascimento(parseString(resultado[i++]));
			registro.setGenero(parseString(resultado[i++]));
			registro.setPais(parseString(resultado[i++]));
			String nacionalidade = parseString(resultado[i++]);
			registro.setNacionalidade(nacionalidade != null ? nacionalidade : "Estrangeiro");
			registro.setPaisInstituicaoOrigem(parseString(resultado[i++]));
			registro.setNomeInstituicaoOrigem(parseString(resultado[i++]));
			registro.setTiposParticipacao(parseString(resultado[i++]));
			registro.setTitulacao(parseString(resultado[i++]));
			registro.setAreaConhecimentoTitulacao(parseString(resultado[i++]));
			registro.setNomeIesTitulacao(parseString(resultado[i++]));
			String anoTitulacao = parseString(resultado[i++]);
			if (ValidatorUtil.isNotEmpty(anoTitulacao)) {
				registro.setAnoTitulacao(new Long(anoTitulacao));
			}
			registro.setPaisTitulacao(parseString(resultado[i++]));
			registros.add(registro);
		}
		return registros;
	}

}
