package br.gov.capes.sucupira.coletaonline.relatorios.dao;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Query;

import br.gov.capes.sucupira.coletaonline.dao.ConsultaGeralDao;
import br.gov.capes.sucupira.coletaonline.relatorios.dto.RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO;

public class RelatorioTrabalhoConclusaoFinanciadorConferenciaDao extends ConsultaGeralDao {

	private static final long serialVersionUID = -2314357845740308853L;

	private static final String SQL_RELATORIO_CONFERENCIA = 
			"WITH CATEGORIAS AS (SELECT DISTINCT DOCENTE.ID_DOCENTE," + 
			"  		                    CD.NM_CATEGORIA_DOCENTE" + 
			"  		               FROM PPG_ONLINE.DOCENTE DOCENTE " + 
			"              		        INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = DOCENTE.ID_PROGRAMA" + 
			"      		                INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA_INSTITUICAO_ENSINO = DOCENTE.ID_PROGRAMA_INSTITUICAO_ENSINO" + 
			"					        INNER JOIN PPG_ONLINE.DOCENTE_CATEGORIA DC ON DC.ID_DOCENTE = DOCENTE.ID_DOCENTE" + 
			"					        INNER JOIN PPG_ONLINE.CATEGORIA_DOCENTE CD ON CD.ID_CATEGORIA_DOCENTE = DC.ID_CATEGORIA_DOCENTE" + 
			"	                  WHERE (:idPrograma IS NULL OR :idPrograma = 0 OR DOCENTE.ID_PROGRAMA = :idPrograma)" + 
			"  		                AND (:idIes IS NULL OR :idIes = 0 OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)" + 
			"  		                AND DC.DT_INICIO = (SELECT MAX(DC2.DT_INICIO) " + 
			"				 	                          FROM PPG_ONLINE.DOCENTE_CATEGORIA DC2" + 
			"				 		                     WHERE EXTRACT (YEAR FROM DC2.DT_INICIO) <= :ano " + 
			"				                               AND (DC2.DT_FIM IS NULL OR EXTRACT (YEAR FROM DC2.DT_FIM) >= :ano) " + 
			"				                               AND DC2.ID_DOCENTE = DOCENTE.ID_DOCENTE))," + 
			"       FINANCIADORES AS (SELECT DISTINCT TCC.ID_TRABALHO_CONCLUSAO," + 
			"						         PES_FIN.DS_IDENTIFICADOR_REGISTRADO AS IDENTIFICADOR_FIN, " + 
			"							     TIR_FIN.DS_TIPO_IDENTIFICADOR AS TIPO_IDENTIFICADOR_FIN, " + 
			"							     PES_FIN.NM_PESSOA AS NM_FINANCIADOR, " + 
			"							     TCCAF.QT_MES, " +
			"								 COALESCE(pc.nm_programa_capes, pfe.nm_programa_externo) AS nm_programa_fomento " +
			"						    FROM PPG_ONLINE.TRABALHO_CONCLUSAO TCC" + 
			"						         INNER JOIN PPG_ONLINE.PRODUCAO PROD ON PROD.ID_PRODUCAO_INTELECTUAL = TCC.ID_TRABALHO_CONCLUSAO  " + 
			"						         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA = TCC.ID_PROGRAMA AND PROD.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO" + 
			"						         INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = TCC.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"						         INNER JOIN PPG_ONLINE.TRABALHO_CONCLUSAO_AG_FOMENTO TCCAF ON TCCAF.ID_TRABALHO_CONCLUSAO =  TCC.ID_TRABALHO_CONCLUSAO" + 
			"						         INNER JOIN PPG_ONLINE.AGENCIA_FOMENTO_PROGRAMA AFP ON AFP.ID_PROGRAMA_FINANCIADOR = TCCAF.ID_PROGRAMA_FINANCIADOR  " + 
			"						         INNER JOIN PPG_GESTAO.AGENCIA_FOMENTO AF ON AF.ID_AGENCIA_FOMENTO = AFP.ID_AGENCIA_FOMENTO " + 
			"						         INNER JOIN CORPORATIVO.PAPEL_PESSOA PP_FIN ON PP_FIN.ID_PAPEL_PESSOA = AF.ID_AGENCIA_FOMENTO " + 
			"						         INNER JOIN CORPORATIVO.PESSOA PES_FIN ON PES_FIN.ID_PESSOA = PP_FIN.ID_PESSOA " + 
			"						         INNER JOIN CORPORATIVO.TIPO_IDENTIFICADOR_REGISTRADO TIR_FIN ON TIR_FIN.ID_TIPO_IDENTIFICADOR = PES_FIN.ID_TIPO_IDENTIFICADOR " +
			" 								 LEFT JOIN ppg_gestao.programa_fomento_externo pfe ON pfe.id_programa_externo = afp.id_programa_externo " + 
			"								 LEFT JOIN corporativo.programa_capes pc ON pc.id_programa_capes = afp.id_programa_capes " +
			"						   WHERE PROD.DH_EXCLUSAO IS NULL " + 
			"						     AND (:idPrograma IS NULL OR :idPrograma = 0 OR TCC.ID_PROGRAMA = :idPrograma) " + 
			"						     AND (:idIes IS NULL " + 
			"						          OR :idIes = 0 " + 
			"						          OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " + 
			"						          OR PROG_IES.ID_INSTITUICAO_ENSINO = :idIes)) " + 
			"SELECT P.ID_PROGRAMA, " + 
			"       P.CD_PROGRAMA_PPG, " + 
			"       P.NM_PROGRAMA, " + 
			"       AA.NM_AREA_AVALIACAO, " + 
			"       IES_PRINCIPAL.SG_INSTITUICAO_ENSINO, " + 
			"       PES_IES_PRINCIPAL.NM_PESSOA AS NOME_IES,  " + 
			"       TCC.ID_TRABALHO_CONCLUSAO, " + 
			"       PROD.NM_PRODUCAO, " + 
			"       COALESCE(ACP.NM_AREA_CONCENTRACAO_PROGRAMA, 'Não informada') AS NM_AREA_CONCENTRACAO_PROGRAMA,  " + 
			"       COALESCE(LP.NM_LINHA_PESQUISA, 'Não informada') AS NM_LINHA_PESQUISA,	  " + 
			"       COALESCE(PP.NM_PROJETO, 'Não informado') AS NM_PROJETO,	  " + 
			"       PES_AUTOR.ID_PESSOA AS ID_PES_AUTOR, " + 
			"       PES_AUTOR.NM_PESSOA AS NM_AUTOR, " + 
			"       IES_AUTOR.SG_INSTITUICAO_ENSINO AS SG_IES_AUTOR, " + 
			"       PES_IES_AUTOR.NM_PESSOA AS NM_IES_AUTOR, " + 
			"       SUBTP.NM_TP_SUBTP_PRODUCAO, " + 
			"       TO_CHAR(PROD.DT_PRODUCAO, 'DD/MM/YYYY') AS DT_DEFESA, " + 
			"       CASE  " + 
			"       	WHEN TCC.IN_ORIEN_PRINCIPAL_PART_BANCA = 1 " + 
			"       	THEN 'Sim' " + 
			"         	ELSE 'Não' " + 
			"		END, " + 
			"       PES_ORIENT.ID_PESSOA AS ID_PES_ORIENTADOR, " + 
			"       PES_ORIENT.NM_PESSOA AS NM_PES_ORIENTADOR, " + 
			"       PAIS_ORIENT.NM_PAIS AS PAIS_ORIENTADOR, " + 
			"       CASE  " + 
			"         WHEN ORIENT.IN_PRINCIPAL = 1 " + 
			"         THEN 'Sim' " + 
			"         ELSE 'Não' " + 
			"       END AS IN_PRINCIPAL, " + 
			"       CASE " + 
			"	     WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 3 " + 
			"	     THEN 'Docente' " + 
			"	     WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 60 " + 
			"	     THEN 'Egresso' " + 
			"	     WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 45 " + 
			"	     THEN 'Participante Externo' " + 
			"	     WHEN RP_ORIENT.ID_TIPO_RELACIONAMENTO = 59 " + 
			"	     THEN 'Pós-Doc' " + 
			"	   END AS TIPO_ORIENTADOR, " + 
			"	   CAT_DOCENTE.NM_CATEGORIA_DOCENTE, " + 
			"	   TO_CHAR(ORIENT.DT_INICIO_ORIENTACAO, 'DD/MM/YYYY') AS DT_INICIO_ORIENTACAO, " + 
			"	   TO_CHAR(ORIENT.DT_FIM_ORIENTACAO, 'DD/MM/YYYY') AS DT_FIM_ORIENTACAO, " + 
			"	   FINANC.IDENTIFICADOR_FIN, " + 
			"	   FINANC.TIPO_IDENTIFICADOR_FIN, " + 
			"	   FINANC.NM_FINANCIADOR, " + 
			"	   FINANC.QT_MES, " + 
			" 	   financ.nm_programa_fomento, " +
			"	   CASE  " + 
			"	     WHEN PROD.IN_CONSISTENCIA = 1 " + 
			"	     THEN 'Sim' " + 
			"	     ELSE 'Não' " + 
			"	   END AS IN_CONSISTENCIA, " +
			"	   (SELECT COUNT(*)  " + 
			"	      FROM PPG_ONLINE.BANCA_EXAMINADORA BE  " + 
			"	     WHERE BE.ID_TRABALHO_CONCLUSAO = TCC.ID_TRABALHO_CONCLUSAO) AS QTD_MEMBROS_BANCA,  " +
			" 		pes_banca.id_pessoa AS id_pes_banca," + 
			"       pes_banca.nm_pessoa AS nm_pes_banca," + 
			"       tir_banca.ds_tipo_identificador AS tipo_identificador_banca," + 
			"       pes_banca.ds_identificador_registrado AS identificador_banca," + 
			"       pais_banca.nm_pais," + 
			"       CASE" + 
			"        WHEN be.id_discente IS NOT NULL THEN" + 
			"         'Discente'" + 
			"        WHEN be.id_docente IS NOT NULL THEN" + 
			"         'Docente'" + 
			"        WHEN be.id_egresso IS NOT NULL THEN" + 
			"         'Egresso'" + 
			"        WHEN be.id_participante_ppg_ies IS NOT NULL THEN" + 
			"         'Participante Externo'" + 
			"        WHEN be.id_pos_doc IS NOT NULL THEN" + 
			"         'Pós-Doc'" + 
			"       END AS tipo_papel_banca," + 
			"       cat_docente_banca.nm_categoria_docente AS categoria_docente_banca," + 
			"       ies_banca.sg_instituicao_ensino AS sg_ies_banca," + 
			"       pes_ies_banca.nm_pessoa AS nm_ies_banca	"+
			"  FROM PPG_GESTAO.PROGRAMA_PPG P " + 
			"       INNER JOIN CORPORATIVO.AREA_CONHECIMENTO AC ON AC.ID_AREA_CONHECIMENTO = P.ID_AREA_CONHECIMENTO_ATUAL " + 
			"       INNER JOIN CORPORATIVO.AREA_AVALIACAO AA ON AA.ID_AREA_AVALIACAO = AC.ID_AREA_AVALIACAO " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES_PRINCIPAL ON PROG_IES_PRINCIPAL.ID_PROGRAMA = P.ID_PROGRAMA AND PROG_IES_PRINCIPAL.IN_IES_PRINCIPAL = 1" + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_PRINCIPAL ON IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES_PRINCIPAL ON PES_IES_PRINCIPAL.ID_PESSOA = IES_PRINCIPAL.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN PPG_ONLINE.TRABALHO_CONCLUSAO TCC ON TCC.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"       INNER JOIN PPG_ONLINE.PRODUCAO PROD ON PROD.ID_PRODUCAO_INTELECTUAL = TCC.ID_TRABALHO_CONCLUSAO  " + 
			"       INNER JOIN PPG_GESTAO.PROGRAMA_INSTITUICAO_ENSINO PROG_IES ON PROG_IES.ID_PROGRAMA = P.ID_PROGRAMA AND PROD.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.INSTITUICAO_ENSINO IES ON IES.ID_INSTITUICAO_ENSINO = PROG_IES.ID_INSTITUICAO_ENSINO " + 
			"       INNER JOIN CORPORATIVO.PESSOA PES_IES ON PES_IES.ID_PESSOA = IES.ID_INSTITUICAO_ENSINO " + 
			"       LEFT JOIN PPG_ONLINE.LINHA_PESQUISA LP ON LP.ID_LINHA_PESQUISA = PROD.ID_LINHA_PESQUISA " + 
			"       LEFT JOIN PPG_ONLINE.AREA_CONCENTRACAO_PROGRAMA ACP ON ACP.ID_AREA_CONCENTRACAO_PROGRAMA = PROD.ID_AREA_CONCENTRACAO_PROGRAMA " + 
			"       LEFT JOIN PPG_ONLINE.PROJETO_PESQUISA PP ON PP.ID_PROJETO_PESQUISA = PROD.ID_PROJETO_PESQUISA " + 
			"       LEFT JOIN PPG_ONLINE.AUTOR AUT ON AUT.ID_PRODUCAO_INTELECTUAL = PROD.ID_PRODUCAO_INTELECTUAL " + 
			"       LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP ON RP.ID_RELACIONAMENTO = AUT.ID_REL_AUTOR " + 
			"       LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_AUTOR ON PP_AUTOR.ID_PAPEL_PESSOA = RP.ID_SUB_PAPEL " + 
			"       LEFT JOIN CORPORATIVO.PESSOA PES_AUTOR ON PES_AUTOR.ID_PESSOA = PP_AUTOR.ID_PESSOA " + 
			"       LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_IES_AUTOR ON PP_IES_AUTOR.ID_PAPEL_PESSOA = RP.ID_SUPER_PAPEL " + 
			"       LEFT JOIN CORPORATIVO.INSTITUICAO_ENSINO IES_AUTOR ON IES_AUTOR.ID_INSTITUICAO_ENSINO = PP_IES_AUTOR.ID_PESSOA " + 
			"       LEFT JOIN CORPORATIVO.PESSOA PES_IES_AUTOR ON PES_IES_AUTOR.ID_PESSOA = PP_IES_AUTOR.ID_PESSOA " + 
			"       LEFT JOIN PPG_ONLINE.TP_SUBTP_PRODUCAO SUBTP ON PROD.ID_TP_SUBTP_PRODUCAO = SUBTP.ID_TP_SUBTP_PRODUCAO " + 
			"       LEFT JOIN PPG_ONLINE.TRABALHO_CONCLUSAO_ORIENTACAO TCCO ON TCCO.ID_TRABALHO_CONCLUSAO = TCC.ID_TRABALHO_CONCLUSAO " + 
			"       LEFT JOIN PPG_ONLINE.ORIENTACAO ORIENT ON ORIENT.ID_ORIENTACAO = TCCO.ID_ORIENTACAO AND ORIENT.DH_EXCLUSAO IS NULL " + 
			"       LEFT JOIN CORPORATIVO.RELACIONAMENTO_PESSOA RP_ORIENT ON RP_ORIENT.ID_RELACIONAMENTO = ORIENT.ID_REL_ORIENTADOR " + 
			"       LEFT JOIN CORPORATIVO.PAPEL_PESSOA PP_ORIENT ON PP_ORIENT.ID_PAPEL_PESSOA = RP_ORIENT.ID_SUB_PAPEL " + 
			"       LEFT JOIN CORPORATIVO.PESSOA PES_ORIENT ON PES_ORIENT.ID_PESSOA = PP_ORIENT.ID_PESSOA " + 
			"       LEFT JOIN PPG_ONLINE.DOCENTE DOCENTE ON DOCENTE.ID_RELACIONAMENTO = RP_ORIENT.ID_RELACIONAMENTO AND DOCENTE.ID_PROGRAMA = P.ID_PROGRAMA " + 
			"       LEFT JOIN CATEGORIAS CAT_DOCENTE ON CAT_DOCENTE.ID_DOCENTE = DOCENTE.ID_DOCENTE " + 
			"       LEFT JOIN CORPORATIVO.PAIS PAIS_ORIENT ON PAIS_ORIENT.ID_PAIS = PES_ORIENT.ID_PAIS " + 
			"       LEFT JOIN FINANCIADORES FINANC ON FINANC.ID_TRABALHO_CONCLUSAO = TCC.ID_TRABALHO_CONCLUSAO " + 
			" 		LEFT JOIN ppg_online.banca_examinadora be ON be.id_trabalho_conclusao = tcc.id_trabalho_conclusao" + 
			"		LEFT JOIN corporativo.relacionamento_pessoa rp_banca ON rp_banca.id_relacionamento = be.id_rel_membro" + 
			"		LEFT JOIN corporativo.papel_pessoa pp_banca ON pp_banca.id_papel_pessoa = rp_banca.id_sub_papel" + 
			"		LEFT JOIN corporativo.pessoa pes_banca ON pes_banca.id_pessoa = pp_banca.id_pessoa" + 
			"		LEFT JOIN corporativo.tipo_identificador_registrado tir_banca ON tir_banca.id_tipo_identificador = pes_banca.id_tipo_identificador" + 
			"		LEFT JOIN corporativo.pais pais_banca ON pais_banca.id_pais = pes_banca.id_pais" + 
			"		LEFT JOIN ppg_online.docente docente_banca ON docente_banca.id_relacionamento = rp_banca.id_relacionamento " + 
			"		AND docente_banca.id_programa = p.id_programa " + 
			"		AND docente_banca.dh_exclusao IS NULL" + 
			"		LEFT JOIN categorias cat_docente_banca ON cat_docente_banca.id_docente = docente_banca.id_docente" + 
			"		LEFT JOIN corporativo.papel_pessoa pp_ies_banca ON pp_ies_banca.id_papel_pessoa = rp_banca.id_super_papel" + 
			" 		LEFT JOIN ppg_online.participante_ppg_ies pe_banca ON pe_banca.id_participante_ppg_ies = be.id_participante_ppg_ies" + 
			" 		LEFT JOIN corporativo.instituicao_ensino ies_banca ON pe_banca.id_participante_ppg_ies IS NOT NULL " + 
			"		AND ies_banca.id_instituicao_ensino = pe_banca.id_instituicao_ensino_origem " + 
			"		OR pe_banca.id_participante_ppg_ies IS NULL " + 
			"		AND ies_banca.id_instituicao_ensino = pp_ies_banca.id_pessoa" + 
			"		LEFT JOIN corporativo.pessoa pes_ies_banca ON pes_ies_banca.id_pessoa = ies_banca.id_instituicao_ensino " +
			" WHERE PROD.DH_EXCLUSAO IS NULL " + 
			" 	AND (:idPrograma IS NULL OR :idPrograma = 0 OR P.ID_PROGRAMA = :idPrograma) " + 
			"   AND (:idIes IS NULL " + 
			"        OR :idIes = 0 " + 
			"        OR PROG_IES_PRINCIPAL.ID_INSTITUICAO_ENSINO = :idIes " + 
			"        OR IES.ID_INSTITUICAO_ENSINO = :idIes) " + 
			"   AND EXTRACT(YEAR FROM PROD.DT_PRODUCAO) = :ano ";

	@SuppressWarnings("unchecked")
	public List<RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO> consultarDadosParaRelatorioDeConferencia(Integer ano, Long idPrograma, Long idIes) {
		Query query = getEntityManager().createNativeQuery(SQL_RELATORIO_CONFERENCIA);
		query.setParameter("ano", ano);
		query.setParameter("idPrograma", idPrograma);
		query.setParameter("idIes", idIes);
		return converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(query.getResultList());
	}
	
	private List<RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO> converterResultadoDeConsultaEmRegistrosDeRelatorioGeral(List<Object[]> resultados) {
		List<RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO> registros = new ArrayList<>();
		RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO registro = null;
		for (Object[] resultado : resultados) {
			int i = 0;
			registro = new RegistroRelatorioTrabalhoConclusaoFinanciadorConferenciaDTO();
			registro.setIdPrograma(parseLong(resultado[i++]));
			registro.setCodigoPrograma(parseString(resultado[i++]));
			registro.setNomePrograma(parseString(resultado[i++]));
			registro.setAreaAvaliacao(parseString(resultado[i++]));
			registro.setSiglaIes(parseString(resultado[i++]));
			registro.setNomeIes(parseString(resultado[i++]));
			registro.setIdTrabalhoConclusao(parseLong(resultado[i++]));
			registro.setNomeTrabalhoConclusao(parseString(resultado[i++]));
			registro.setAreaConcentracao(parseString(resultado[i++]));
			registro.setLinhaPesquisa(parseString(resultado[i++]));
			registro.setNomeProjeto(parseString(resultado[i++]));
			registro.setIdPessoaAutor(parseLong(resultado[i++]));
			registro.setNomeAutor(parseString(resultado[i++]));
			registro.setSiglaIesAutor(parseString(resultado[i++]));
			registro.setNomeIesAutor(parseString(resultado[i++]));
			registro.setTipoTrabalhoConclusao(parseString(resultado[i++]));
			registro.setDataDefesa(parseString(resultado[i++]));
			registro.setOrientadorParticipouBanca(parseString(resultado[i++]));
			registro.setIdPessoaOrientador(parseLong(resultado[i++]));
			registro.setNomeOrientador(parseString(resultado[i++]));
			registro.setPaisOrientador(parseString(resultado[i++]));
			registro.setOrientadorPrincipal(parseString(resultado[i++]));
			registro.setTipoOrientador(parseString(resultado[i++]));
			registro.setCategoriaOrientadorDocente(parseString(resultado[i++]));
			registro.setInicioOrientacao(parseString(resultado[i++]));
			registro.setFimOrientacao(parseString(resultado[i++]));
			registro.setNumeroDocumentoFinanciador(parseString(resultado[i++]));
			registro.setTipoDocumentoFinanciador(parseString(resultado[i++]));
			registro.setNomeFinanciador(parseString(resultado[i++]));
			registro.setQuantidadeMesesFomento(parseString(resultado[i++]));
			registro.setNomeProgramaFomento(parseString(resultado[i++]));
			registro.setConsistente(parseString(resultado[i++]));
			registro.setQtdMembrosBanca(parseInteger(resultado[i++]));
			registro.setIdentificadorPessoaBanca(parseLong(resultado[i++]));
			registro.setNomePessoaBanca(parseString(resultado[i++]));
			registro.setTpDocPessoaBanca(parseString(resultado[i++]));
			registro.setNrDocPessoaBanca(parseString(resultado[i++]));
			registro.setPaisPessoaBanca(parseString(resultado[i++]));
			registro.setTpPapelPessoaBanca(parseString(resultado[i++]));
			registro.setCategoriaPessoaBanca(parseString(resultado[i++]));
			registro.setSiglaIesPessoaBanca(parseString(resultado[i++]));
			registro.setIesPessoaBanca(parseString(resultado[i++]));
			
			registros.add(registro);
		}
		return registros;
	}

}
