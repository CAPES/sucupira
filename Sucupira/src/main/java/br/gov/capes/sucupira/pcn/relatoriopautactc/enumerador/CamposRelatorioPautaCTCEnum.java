package br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador;

import br.gov.capes.sucupira.pcn.relatoriogeral.dto.RegistroRelatorioGeralPropostaDTO;

/**
 * Enumerador dos campos do Relatório Geral de Propostas, contendo os 
 * dados para geração do relatório bem como para preenchimento da DTO
 * {@link RegistroRelatorioGeralPropostaDTO} e montagem da consulta.
 * 
 * @author Cayo Prado
 *
 */
public enum CamposRelatorioPautaCTCEnum {

	SEQUENCIAL ("Seq.", "sequencial", null, 
            null, 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET,
			null,
			Long.class),
	
	COLEGIO ("Colégio", "colegio", "COLEGIO", 
            " COLEGIO.NM_COLEGIO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_COLEGIO,
			String.class),
	
	AREA_AVALIACAO ("Área de Avaliação", "areaAvaliacao", "AREA_AVALIACAO", 
            " AREAAVALIACAO.NM_AREA_AVALIACAO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_AREA_AVALIACAO,
			String.class),
	
	PROPOSTA_ANO ("Nº/Ano", "numeroPropostaAno", "NUMERO_PROPOSTA", 
			null, 
			TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET,
			null,
			String.class),
	
	SITUACAO_PROPOSTA ("Situação", "situacaoProposta", "SITUACAO_PROPOSTA", 
            " TIPOSIT.NM_PROP_TP_SITUACAO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_TIPO_SITUACAO_PROPOSTA,
			String.class),
	
	ETAPA_AVALIACAO ("Etapa da Avaliação", "etapaAvaliacao", "ETAPA_AVALIACAO", 
            " ETAPA.NM_ETAPA_AVALIACAO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_ETAPA,
			String.class),
	
	CODIGO_PPG_VINCULADO ("Código do Curso", "codigoProgramaVinculado", "CODIGO_PROGRAMA_VINCULADO", 
            " PROG.CD_PROGRAMA_PPG ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROGRAMA_VINCULADO,
			String.class),
	
	SIGLA_INSTITUICAO_ENSINO ("Sigla", "siglaInstituicaoEnsino", "SIGLA_INSTITUICAO_ENSINO", 
            " INSTITUICAO.SG_INSTITUICAO_ENSINO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_IES,
			String.class),
	
	NOME_INSTITUICAO_ENSINO ("Instituição de Ensino", "instituicaoEnsino", "NOME_INSTITUICAO_ENSINO", 
            " PESSOAIES.NM_PESSOA ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PESSOA_IES,
			String.class),
	
	PROPOSTA_EM_ASSOCIACAO ("Proposta em associação?", "propostaEmAssociacao", "PROPOSTA_EM_ASSOCIACAO", 
            " CASE " + 
            "   WHEN (SELECT COUNT(PIES.ID_INSTITUICAO_ENSINO)  " + 
            "           FROM PPG_PCN.PROP_PROGRAMA_IES PIES " + 
            "          WHERE PIES.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA) > 1 " + 
            "   THEN 'SIM' " + 
            "   ELSE 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	SG_IES_ASSOCIADA("Sigla da Associada", "sgIesAssociada", "SG_IES_ASSOCIADA", 
            " CASE " + 
            "   WHEN (SELECT COUNT(PIES.ID_INSTITUICAO_ENSINO)  " + 
            "           FROM PPG_PCN.PROP_PROGRAMA_IES PIES " + 
            "          WHERE PIES.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA) > 1 " + 
            "   THEN iesAssociada.sg_instituicao_ensino  " + 
            "   ELSE null " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_IES_ASSOCIADAS,
			String.class),
	
	NOME_IES_ASSOCIADA("Associada", "iesAssociada", "NOME_IES_ASSOCIADA", 
            " CASE " + 
            "   WHEN (SELECT COUNT(PIES.ID_INSTITUICAO_ENSINO)  " + 
            "           FROM PPG_PCN.PROP_PROGRAMA_IES PIES " + 
            "          WHERE PIES.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA) > 1 " + 
            "   THEN pessoaIesAssociada.nm_pessoa  " + 
            "   ELSE null " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PESSOA_IES_ASSOCIADAS,
			String.class),
	
	NOME_CURSOS ("Nome do Curso", "nomeCursos", "NOME_CURSO", 
            " (SELECT LISTAGG(PROPOSTA_CURSO.NM_PROP_CURSO, '/') WITHIN GROUP (ORDER BY PROPOSTA_CURSO.ID_GRAU_ACADEMICO) " + 
            "    FROM PPG_PCN.PROP_CURSO PROPOSTA_CURSO " + 
            "   WHERE PROPOSTA_CURSO.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	NIVEL_CURSOS ("Nível", "nivelCursos", "NIVEL_CURSO", 
            " (SELECT LISTAGG(CASE " + 
            "				    WHEN PROPOSTA_CURSO.ID_GRAU_ACADEMICO = 27 THEN 'ME' " + 
            "				    WHEN PROPOSTA_CURSO.ID_GRAU_ACADEMICO = 28 THEN 'DO' " + 
            "				    WHEN PROPOSTA_CURSO.ID_GRAU_ACADEMICO = 30 THEN 'MP' " + 
            "				    WHEN PROPOSTA_CURSO.ID_GRAU_ACADEMICO = 31 THEN 'DP' " + 
            "				  END, '/') WITHIN GROUP (ORDER BY PROPOSTA_CURSO.ID_GRAU_ACADEMICO) " + 
            "    FROM PPG_PCN.PROP_CURSO PROPOSTA_CURSO " + 
            "   WHERE PROPOSTA_CURSO.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	MODALIDADE ("Modalidade", "modalidade", "MODALIDADE", 
            " MODALIDADE.NM_PROGRAMA_MODALIDADE ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_MODALIDADE,
			String.class),
	
	MODALIDADE_ENSINO ("Modalidade de Ensino", "modalidadeEnsino", "MODALIDADE_ENSINO", 
            " MODALIDADE_ENSINO.NM_MODALIDADE_ENSINO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_MODALIDADE_ENSINO,
			String.class),
	
	NOTA_MESTRADO ("Nota ME", "notaMestrado", "NOTA_MESTRADO", 
            " 	(SELECT "
            + "	(CASE "
            + "		WHEN PROPOSTA_CURSO.ID_GRAU_ACADEMICO IN (28, 31) "
            + "		THEN curso.FC_CURSO_CONCEITO_ANO(CURSO.ID_CURSO, EXTRACT (YEAR FROM sysdate)) "
            + "		ELSE null	"
            + "		END) "
            + "	FROM PPG_PCN.PROP_CURSO PROPOSTA_CURSO    WHERE PROPOSTA_CURSO.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA AND rownum < 2)  ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_CURSO_MESTRADO,
			String.class),
	
	NOTA_MESTRADO_DOUTORADO_ANALISE_AVALIACAO ("Nota Área - 1ª Análise", "notaAnaliseAvaliacaoMestradoDoutorado", null, 
            null, TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET, null, String.class),
	
	NOTA_MESTRADO_DOUTORADO_HOMOLOGACAO_AVALIACAO ("Nota CTC-ES - 1ª Análise", "notaHomologacaoAvaliacaoMestradoDoutorado", null, 
            null, TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET, null, String.class),
	
	NOTA_MESTRADO_DOUTORADO_ANALISE_RECONSIDERACAO ("Nota Área - Reconsideração", "notaAnaliseReconsideracaoMestradoDoutorado", null, 
            null, TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET, TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO, String.class),
	
	NOTA_MESTRADO_DOUTORADO_HOMOLOGACAO_RECONSIDERACAO ("CTC-ES - Reconsideração", "notaHomologacaoReconsideracaoMestradoDoutorado", null, 
            null, TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET, TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO, String.class),
	
	NOME_RELATOR_CTC_1A_ANALISE ("Relator CTC-ES - 1ª Análise", "nomeRelatorCTC1AAnalise", "NM_RELATOR_CTC_1A_ANALISE", 
            " SITUACAO_FICHA_AVALIACAO.NM_RELATOR_CTC ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	NOME_RELATOR_CTC_RECONSIDERACAO ("Relator CTC-ES - Reconsideração", "nomeRelatorCTCReconsideracao", "NM_RELATOR_CTC_RECONSIDERACAO", 
            " RECONSIDERACAO.NM_RELATOR_CTC ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	MUNICIPIO_INSTITUICAO_ENSINO ("Cidade", "municipioInstituicaoEnsino", "MUNICIPIO_IES", 
            " COALESCE(ENDERECO_FISICO_ASSOC.NM_MUNICIPIO, ENDERECO_FISICO.NM_MUNICIPIO) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_ENDERECO_IES_ASSOCIADA,
			String.class),
	
	UF_INSTITUICAO_ENSINO ("UF", "ufInstituicaoEnsino", "UF_IES", 
            " COALESCE(ENDERECO_FISICO_ASSOC.SG_UF, ENDERECO_FISICO.SG_UF) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_ENDERECO_IES_ASSOCIADA,
			String.class),
	
	REGIAO_INSTITUICAO_ENSINO ("Região", "regiaoInstituicaoEnsino", "REGIAO_IES", 
            " COALESCE(ENDERECO_FISICO_ASSOC.NM_REGIAO, ENDERECO_FISICO.NM_REGIAO) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_ENDERECO_IES,
			String.class),
	
	IDENTIFICADOR_PRO_REITOR ("Identificador - Pró-Reitor", "identificadorProReitor", "IDENTIFICADOR_PRO_REITOR", 
            " PRO_REITOR.DS_IDENTIFICADOR_REGISTRADO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PRO_REITOR,
			String.class),
	
	NOME_PRO_REITOR ("Pró-Reitor", "identificadorProReitor", "NOME_PRO_REITOR", 
            " PRO_REITOR.NOMEPROREITOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PRO_REITOR,
			String.class),
	
	DDD_TELEFONE_PRO_REITOR (null, "dddTelefoneProReitor", "DDD_TEL_PRO_REITOR", 
            " PRO_REITOR.CDTELPROREITOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
            TabelasRelatorioPautaCTCEnum.JOIN_PRO_REITOR,
			String.class),
	
	TELEFONE_PRO_REITOR (null, "numeroTelefoneProReitor", "TEL_PRO_REITOR", 
            " PRO_REITOR.TELPROREITOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
            TabelasRelatorioPautaCTCEnum.JOIN_PRO_REITOR,
			String.class),
	
	TELEFONE_PRO_REITOR_FORMATADO ("Telefone - Pró-Reitor", "telefoneProReitorFormatado", null, 
            null, 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET,
			null,
			String.class),
	
	EMAIL_PRO_REITOR ("Email - Pró-Reitor", "emailProReitor", "EMAIL_PRO_REITOR", 
            " PRO_REITOR.EMAILPROREITOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PRO_REITOR,
			String.class),
	

	NUMERO_PROPOSTA ("Número da Proposta", "numeroProposta", "NUMERO_PROPOSTA", 
			" PROPOSTA.NR_SOLICITACAO ", 
			TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			Long.class),
	
	ANO_PROPOSTA ("Ano da Proposta", "anoProposta", "ANO_PROPOSTA", 
            " PROPOSTA.AN_SOLICITACAO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			Long.class),
	
	NOME_PROGRAMA ("Programa", "nomePrograma", "NOME_PROGRAMA", 
            " CASE WHEN PROG.NM_PROGRAMA IS NOT NULL " +
            "      THEN PROG.NM_PROGRAMA || ' (' || PROG.CD_PROGRAMA_PPG || ')'  " +
            "      ELSE PROPOSTA.NM_PROGRAMA " +
            " END ",
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROGRAMA_VINCULADO,
			String.class),
	
	HISTORICO_CURSOS ("Histórico do curso na CAPES", "historicoCursos", "HISTORICO_CURSO", 
            " (SELECT LISTAGG(CASE " + 
            "				    WHEN PROPOSTA_CURSO.TP_ACAO = 1 THEN 'Desmembramento de Curso Existente' " + 
            "				    WHEN PROPOSTA_CURSO.TP_ACAO = 2 THEN 'Fusão de Curso Existente' " + 
            "				    WHEN PROPOSTA_CURSO.TP_ACAO = 3 THEN 'Nova Proposta de Curso' " + 
            "				    WHEN PROPOSTA_CURSO.TP_ACAO = 4 THEN 'Reapresentação da Proposta de Curso' " + 
            "				  END, '/') WITHIN GROUP (ORDER BY PROPOSTA_CURSO.ID_GRAU_ACADEMICO) " + 
            "    FROM PPG_PCN.PROP_CURSO PROPOSTA_CURSO  " + 
            "   WHERE PROPOSTA_CURSO.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	ASSOCIACAO_CURSO ("Associação com Curso Existente", "codigoCursoVinculado", "ASSOCIACAO_CURSO", 
            " (SELECT LISTAGG(CURSO_PROGRAMA.CD_CURSO_PPG, '/') WITHIN GROUP (ORDER BY PROPOSTA_CURSO.ID_GRAU_ACADEMICO) " + 
            "    FROM PPG_PCN.PROP_CURSO PROPOSTA_CURSO  " + 
            "         INNER JOIN PPG_PCN.PROP_CURSO_CURSO PROPOSTA_ASSOCIACAO ON PROPOSTA_ASSOCIACAO.ID_PROP_CURSO = PROPOSTA_CURSO.ID_PROP_CURSO " + 
            "         INNER JOIN CURSO.CURSO_PPG CURSO_PROGRAMA ON CURSO_PROGRAMA.ID_CURSO = PROPOSTA_ASSOCIACAO.ID_CURSO " + 
            "   WHERE PROPOSTA_CURSO.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	PROGRAMA_RECOMENDADO ("Proposta corresponde a um novo curso vinculado a programa recomendado pela CAPES?", "programaRecomendado", "PROGRAMA_RECOMENDADO", 
            " CASE WHEN PROG.ID_PROGRAMA IS NULL THEN 'NÃO' ELSE 'SIM' END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROGRAMA_VINCULADO,
			String.class),
	
	IDENTIFICADOR_COORDENADOR ("Identificador - Coordenador", "identificadorCoordenador", "IDENTIFICADOR_COORDENADOR", 
            " COORDENADOR.DS_IDENTIFICADOR_REGISTRADO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_COORDENADOR,
			String.class),
	
	NOME_COORDENADOR ("Coordenador", "identificadorCoordenador", "NOME_COORDENADOR", 
            " COORDENADOR.NOME_COORDENADOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_COORDENADOR,
			String.class),
	
	DDD_TELEFONE_COORDENADOR (null, "dddTelefoneCoordenador", "DDD_TEL_COORDENADOR", 
            " COORDENADOR.CDTEL_COORDENADOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_COORDENADOR,
			String.class),
	
	TELEFONE_COORDENADOR (null, "numeroTelefoneCoordenador", "TEL_COORDENADOR", 
            " COORDENADOR.TEL_COORDENADOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
            TabelasRelatorioPautaCTCEnum.JOIN_COORDENADOR,
			String.class),
	
	TELEFONE_COORDENADOR_FORMATADO ("Telefone - Coordenador", "telefoneCoordenadorFormatado", null, 
            null, 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET,
			null,
			String.class),
	
	EMAIL_COORDENADOR ("Email - Coordenador", "emailCoordenador", "EMAIL_COORDENADOR", 
            " COORDENADOR.EMAIL_COORDENADOR ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_COORDENADOR,
			String.class),
	
	AREA_BASICA ("Área Básica", "areaBasica", "AREA_CONHECIMENTO", 
            " AREACONHECIMENTO.NM_AREA_CONHECIMENTO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_AREA_CONHECIMENTO,
			String.class),
	
	GRANDE_AREA ("Grande Área", "grandeArea", "GRANDE_AREA", 
            " GRANDE_AREA.NM_AREA_CONHECIMENTO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_GRANDE_AREA,
			String.class),
	
	JUSTIFICATIVA_PRO_REITOR ("Justificativa do Pró-Reitor", "justificativaProReitor", "JUSTIFICATIVA_PRO_REITOR", 
            " CASE WHEN TIPOSIT.ID_PROP_TP_SITUACAO IN (3, 6, 11, 24, 28, 47)  " +
            "      THEN SITUACAO.DS_PROP_SITUACAO " +
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_SITUACAO_PROPOSTA,
			String.class),
		
	APROVADO_MESTRADO_ANALISE_AVALIACAO ("Aprovada (Mestrado)", "aprovadoAnaliseAvaliacaoMestrado", "APROV_MEST_ANALI_AVAL", 
            " CASE " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA = 1 THEN 'SIM' " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	NOTA_DOUTORADO_ANALISE_AVALIACAO ("Nota Atribuída à Ficha de Avaliação (Doutorado)", "notaAnaliseAvaliacaoDoutorado", "NOTA_DOUT_ANALI_AVAL", 
            " SITUACAO_FICHA_AVALIACAO.VL_NOTA_DOUTORADO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			Integer.class),
	
	APROVADO_DOUTORADO_ANALISE_AVALIACAO ("Aprovada (Doutorado)", "aprovadoAnaliseAvaliacaoDoutorado", "APROV_DOUT_ANALI_AVAL", 
            " CASE " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA_DOUTORADO = 1 THEN 'SIM' " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA_DOUTORADO = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	SITUACAO_FICHA_AVALIACAO ("Situação da Ficha", "situacaoFichaAvaliacao", "SIT_FICHA_AVALIACAO", 
            " SITUACAO_FICHA_AVALIACAO.DS_TP_SITUACAO_FICHA_PREENCHID ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	POSSUI_DILIGENCIA_ANALISE_AVALIACAO ("Diligência - Comissão de Avaliação", "possuiDiligenciaAnaliseAvaliacao", "DILIGENCIA_ANALI_AVAL", 
            " CASE " + 
            "    WHEN (SELECT COUNT(*) " + 
            "            FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "                 INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "           WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " + 
            "             AND DIL.ID_TP_ETAPA = 1 " +
            "             AND DIL.ID_SUBTP_ETAPA = 1) > 0 " +
            "         THEN 'SIM' " + 
            "         ELSE 'NÃO' " + 
            "       END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	SUBTIPOS_DILIGENCIA_ANALISE_AVALIACAO ("Subtipo de Diligência - Comissão de Avaliação", "subtiposDiligenciaAnaliseAvaliacao", "SUBTP_DILIG_ANALI_AVAL", 
            " (SELECT LISTAGG( " + 
            "			      (SELECT LISTAGG(UPPER(TPSUB.NM_TP_SUB_DILIGENCIA), ', ') WITHIN GROUP (ORDER BY SUBDIL.ID_SUB_DILIGENCIA) " + 
            "				     FROM PPG_AVALIACAO.SUB_DILIGENCIA SUBDIL " + 
            "				          LEFT JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA TPSUB ON SUBDIL.ID_TP_SUB_DILIGENCIA = TPSUB.ID_TP_SUB_DILIGENCIA " + 
            "				    WHERE DIL.ID_DILIGENCIA = SUBDIL.ID_DILIGENCIA) " + 
            "                 || ' (' || DIL.NR_DILIGENCIA " + 
            "                 || '/' || DIL.AN_DILIGENCIA || ')', ' / ') WITHIN GROUP (ORDER BY DIL.NR_DILIGENCIA) " + 
            "    FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "         INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "   WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "     AND DIL.ID_SUBTP_ETAPA = 1 " +
            "     AND DIL.ID_TP_ETAPA = 1) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	STATUS_DILIGENCIA_ANALISE_AVALIACAO ("Status da Diligência - Comissão de Avaliação", "statusDiligenciaAnaliseAvaliacao", "STATUS_DILIG_ANALI_AVAL", 
            " (SELECT LISTAGG(CASE " + 
            "				    WHEN DIL.ST_DILIGENCIA IS NULL " + 
            "				    THEN '-' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 1 " + 
            "				    THEN 'EM PROCESSO DE DILIGÊNCIA' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 2 " + 
            "				    THEN 'DILIGÊNCIA RESPONDIDA - HOMOLOGADA' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 3 " + 
            "				    THEN 'DILIGÊNCIA RESPONDIDA - RECUSADA' " + 
            "				  END  " + 
            "                 || ' (' || DIL.NR_DILIGENCIA " + 
            "                 || '/' || DIL.AN_DILIGENCIA || ')', ' / ') WITHIN GROUP (ORDER BY DIL.NR_DILIGENCIA) " + 
            "    FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "         INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "   WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "     AND DIL.ID_SUBTP_ETAPA = 1 " +
            "     AND DIL.ID_TP_ETAPA = 1) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	MUDANCA_AREA_ANALISE_AVALIACAO ("Mudança de Área - Comissão", "houveMudancaAreaAnaliseAvaliacao", "ALTER_AREA_ANALI_AVAL", 
            " CASE " + 
            "   WHEN MUDANCA_AREA_ANALISE.ID_PROP_MUDANCA_AREA IS NULL " + 
            "   THEN 'NÃO' " + 
            "   ELSE 'SIM' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_MUDANCA_AREA_AVALIACAO_ANALISE,
			String.class),
	
	NOTA_MESTRADO_HOMOLOGACAO_AVALIACAO ("Nota Atribuída à Ficha de Avaliação (Mestrado) - CTC", "notaHomologacaoAvaliacaoMestrado", "NOTA_MEST_HOMOL_AVAL", 
            " SITUACAO_FICHA_AVALIACAO.VL_NOTA_CTC ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			Integer.class),
	
	APROVADO_MESTRADO_HOMOLOGACAO_AVALIACAO ("Aprovada (Mestrado) - CTC", "aprovadoHomologacaoAvaliacaoMestrado", "APROV_MEST_HOMOL_AVAL", 
            " CASE " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA_CTC = 1 THEN 'SIM' " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA_CTC = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	NOTA_DOUTORADO_HOMOLOGACAO_AVALIACAO ("Nota Atribuída à Ficha de Avaliação (Doutorado) - CTC", "notaHomologacaoAvaliacaoDoutorado", "NOTA_DOUT_HOMOL_AVAL", 
            " SITUACAO_FICHA_AVALIACAO.VL_NOTA_DOUTORADO_CTC ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			Integer.class),
	
	APROVADO_DOUTORADO_HOMOLOGACAO_AVALIACAO ("Aprovada (Doutorado) - CTC", "aprovadoHomologacaoAvaliacaoDoutorado", "APROV_DOUT_HOMOL_AVAL", 
            " CASE " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA_DOUTORADO_CTC = 1 THEN 'SIM' " + 
            "   WHEN SITUACAO_FICHA_AVALIACAO.IN_APROVADA_DOUTORADO_CTC = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	POSSUI_DILIGENCIA_HOMOLOGACAO_AVALIACAO ("Diligência do CTC - Avaliação", "possuiDiligenciaHomologacaoAvaliacao", "DILIGENCIA_HOMOL_AVAL", 
			" CASE " + 
            "    WHEN (SELECT COUNT(*) " + 
            "            FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "                 INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "           WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "             AND DIL.ID_SUBTP_ETAPA = 1 " +
            "             AND DIL.ID_TP_ETAPA = 5) > 0 " + 
            "         THEN 'SIM' " + 
            "         ELSE 'NÃO' " + 
            "       END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	SUBTIPOS_DILIGENCIA_HOMOLOGACAO_AVALIACAO ("Subtipo de Diligência do CTC - Avaliação", "subtiposDiligenciaHomologacaoAvaliacao", "SUBTP_DILIG_HOMOL_AVAL", 
			" (SELECT LISTAGG( " + 
            "			      (SELECT LISTAGG(UPPER(TPSUB.NM_TP_SUB_DILIGENCIA), ', ') WITHIN GROUP (ORDER BY SUBDIL.ID_SUB_DILIGENCIA) " + 
            "				     FROM PPG_AVALIACAO.SUB_DILIGENCIA SUBDIL " + 
            "				          LEFT JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA TPSUB ON SUBDIL.ID_TP_SUB_DILIGENCIA = TPSUB.ID_TP_SUB_DILIGENCIA " + 
            "				    WHERE DIL.ID_DILIGENCIA = SUBDIL.ID_DILIGENCIA) " + 
            "                 || ' (' || DIL.NR_DILIGENCIA " + 
            "                 || '/' || DIL.AN_DILIGENCIA || ')', ' / ') WITHIN GROUP (ORDER BY DIL.NR_DILIGENCIA) " + 
            "    FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "         INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "   WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "     AND DIL.ID_SUBTP_ETAPA = 1 " +
            "     AND DIL.ID_TP_ETAPA = 5) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	STATUS_DILIGENCIA_HOMOLOGACAO_AVALIACAO ("Status da Diligência do CTC - Avaliação", "statusDiligenciaHomologacaoAvaliacao", "STATUS_DILIG_HOMOL_AVAL", 
			" (SELECT LISTAGG(CASE " + 
            "				    WHEN DIL.ST_DILIGENCIA IS NULL " + 
            "				    THEN '-' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 1 " + 
            "				    THEN 'EM PROCESSO DE DILIGÊNCIA' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 2 " + 
            "				    THEN 'DILIGÊNCIA RESPONDIDA - HOMOLOGADA' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 3 " + 
            "				    THEN 'DILIGÊNCIA RESPONDIDA - RECUSADA' " + 
            "				  END  " + 
            "                 || ' (' || DIL.NR_DILIGENCIA " + 
            "                 || '/' || DIL.AN_DILIGENCIA || ')', ' / ') WITHIN GROUP (ORDER BY DIL.NR_DILIGENCIA) " + 
            "    FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "         INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "   WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "     AND DIL.ID_SUBTP_ETAPA = 1 " +
            "     AND DIL.ID_TP_ETAPA = 5) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	MUDANCA_AREA_HOMOLOGACAO_AVALIACAO ("Mudança de Área - CTC - Avaliação", "houveMudancaAreaHomologacaoAvaliacao", "ALTER_AREA_HOMOL_AVAL", 
            " CASE " + 
            "   WHEN MUDANCA_AREA_HOM_ANALISE.ID_PROP_MUDANCA_AREA IS NULL " + 
            "   THEN 'NÃO' " + 
            "   ELSE 'SIM' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_MUDANCA_AREA_AVALIACAO_HOMOLOGACAO,
			String.class),
	
	DATA_RECOMENDACAO_HOMOLOGACAO_AVALIACAO ("Data de Recomendação pelo CTC - Avaliação", "dataRecomendacaoHomologacaoAvaliacao", "DT_RECOMEND_HOM_AVAL", 
            " TO_CHAR(SITUACAO_FICHA_AVALIACAO.DT_RECOMENDACAO, 'DD/MM/YYYY') ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	DATA_PUBLICACAO_HOMOLOGACAO_AVALIACAO ("Data de Publicação do resultado da Avaliação", "dataPublicacaoHomologacaoAvaliacao", "DT_PUBLIC_HOM_AVAL", 
            " TO_CHAR(SITUACAO_FICHA_AVALIACAO.DT_DISPONIVEL, 'DD/MM/YYYY') ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	RESULTADO_AVALIACAO ("Resultado da Avaliação", "aprovadaHomologacaoAvaliacao", "APROVADA_HOM_AVAL", 
            " CASE " + 
            "  WHEN SITUACAO_FICHA_AVALIACAO.DT_RECOMENDACAO IS NOT NULL AND (SITUACAO_FICHA_AVALIACAO.IN_APROVADA_CTC = 1 OR SITUACAO_FICHA_AVALIACAO.IN_APROVADA_DOUTORADO_CTC = 1)  " + 
            "  THEN 'Aprovado' " + 
            "  WHEN SITUACAO_FICHA_AVALIACAO.DT_RECOMENDACAO IS NOT NULL AND SITUACAO_FICHA_AVALIACAO.IN_APROVADA_CTC <> 1 AND SITUACAO_FICHA_AVALIACAO.IN_APROVADA_DOUTORADO_CTC <> 1  " + 
            "  THEN 'Reprovado' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	TEVE_RECONSIDERACAO ("Proposta teve Reconsideração?", "teveReconsideracao", "TEVE_RECONSIDERACAO", 
            " CASE WHEN RECONSIDERACAO.ID_RECONSIDERACAO IS NULL THEN 'NÃO' ELSE 'SIM' END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	NOTA_MESTRADO_ANALISE_RECONSIDERACAO ("Nota Atribuída à Ficha de Reconsideração (Mestrado)", "notaAnaliseReconsideracaoMestrado", "NOTA_MEST_ANALI_RECONS", 
            " RECONSIDERACAO.VL_NOTA_MESTRADO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			Integer.class),
	
	APROVADO_MESTRADO_ANALISE_RECONSIDERACAO ("Aprovada Reconsideração (Mestrado)", "aprovadoAnaliseReconsideracaoMestrado", "APROV_MEST_ANALI_RECONS", 
            " CASE " + 
            "   WHEN RECONSIDERACAO.IN_APROVADA_MESTRADO = 1 THEN 'SIM' " + 
            "	WHEN RECONSIDERACAO.IN_APROVADA_MESTRADO = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	NOTA_DOUTORADO_ANALISE_RECONSIDERACAO ("Nota Atribuída à Ficha de Reconsideração (Doutorado)", "notaAnaliseReconsideracaoDoutorado", "NOTA_DOUT_ANALI_RECONS", 
            " RECONSIDERACAO.VL_NOTA_DOUTORADO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			Integer.class),
	
	APROVADO_DOUTORADO_ANALISE_RECONSIDERACAO ("Aprovada Reconsideração (Doutorado)", "aprovadoAnaliseReconsideracaoDoutorado", "APROV_DOUT_ANALI_RECONS", 
            " CASE " + 
            "   WHEN RECONSIDERACAO.IN_APROVADA_DOUTORADO = 1 THEN 'SIM' " + 
            "	WHEN RECONSIDERACAO.IN_APROVADA_DOUTORADO = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	SITUACAO_FICHA_RECONSIDERACAO ("Situação da Ficha de Reconsideração", "situacaoFichaReconsideracao", "SIT_FICHA_RECONS", 
            " RECONSIDERACAO.DS_TP_SITUACAO_FICHA_PREENCHID ",
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
//	POSSUI_DILIGENCIA_ANALISE_RECONSIDERACAO ("Diligência - Comissão de Reconsideração", "possuiDiligenciaAnaliseReconsideracao", "DILIGENCIA_ANALI_RECONS", 
//            " CASE " + 
//            "   WHEN DILIGENCIA_AVALIACAO_RECONS.ID_DILIGENCIA_PROPOSTA IS NULL " + 
//            "   THEN 'NÃO' " + 
//            "   ELSE 'SIM' " + 
//            " END ", 
//            TipoOperacaoReflexaoRelatorioGeralPropostaEnum.GET_SET,
//			TabelasRelatorioGeralPropostaEnum.JOIN_DILIGENCIA_RECONSIDERACAO_ANALISE,
//			String.class),
	
//	SUBTIPOS_DILIGENCIA_ANALISE_RECONSIDERACAO ("Subtipo de Diligência - Comissão de Reconsideração", "subtiposDiligenciaAnaliseReconsideracao", "SUBTP_DILIG_ANALI_RECONS", 
//            " CASE " + 
//            "   WHEN DILIGENCIA_AVALIACAO_RECONS.SUB_DILIGENCIAS IS NULL " + 
//            "   THEN '-' " + 
//            "   ELSE UPPER(DILIGENCIA_AVALIACAO_RECONS.SUB_DILIGENCIAS) || ' (' || DILIGENCIA_AVALIACAO_RECONS.NR_DILIGENCIA || '/' || DILIGENCIA_AVALIACAO_RECONS.AN_DILIGENCIA || ')' " + 
//            " END ", 
//            TipoOperacaoReflexaoRelatorioGeralPropostaEnum.GET_SET,
//			TabelasRelatorioGeralPropostaEnum.JOIN_DILIGENCIA_RECONSIDERACAO_ANALISE,
//			String.class),
	
//	STATUS_DILIGENCIA_ANALISE_RECONSIDERACAO ("Status da Diligência - Comissão de Reconsideração", "statusDiligenciaAnaliseReconsideracao", "STATUS_DILIG_ANALI_RECONS", 
//            " CASE " + 
//            "   WHEN DILIGENCIA_AVALIACAO_RECONS.ST_DILIGENCIA IS NULL " + 
//            "   THEN '-' " + 
//            "   WHEN DILIGENCIA_AVALIACAO_RECONS.ST_DILIGENCIA = 1 " + 
//            "   THEN 'EM PROCESSO DE DILIGÊNCIA' " + 
//            "   WHEN DILIGENCIA_AVALIACAO_RECONS.ST_DILIGENCIA = 2 " + 
//            "   THEN 'DILIGÊNCIA RESPONDIDA - HOMOLOGADA' " + 
//            "   WHEN DILIGENCIA_AVALIACAO_RECONS.ST_DILIGENCIA = 3 " + 
//            "   THEN 'DILIGÊNCIA RESPONDIDA - RECUSADA' " + 
//            " END || " + 
//            " CASE " + 
//            "   WHEN DILIGENCIA_AVALIACAO_RECONS.ST_DILIGENCIA IS NOT NULL " + 
//            "   THEN ' (' || DILIGENCIA_AVALIACAO_RECONS.NR_DILIGENCIA || '/' || DILIGENCIA_AVALIACAO_RECONS.AN_DILIGENCIA || ')' " + 
//            "   ELSE '' " + 
//            " END ", 
//            TipoOperacaoReflexaoRelatorioGeralPropostaEnum.GET_SET,
//			TabelasRelatorioGeralPropostaEnum.JOIN_DILIGENCIA_RECONSIDERACAO_ANALISE,
//			String.class),
	
	MUDANCA_AREA_ANALISE_RECONSIDERACAO ("Mudança de Área - Comissão de Reconsideração", "houveMudancaAreaAnaliseReconsideracao", "ALTER_AREA_ANALI_RECONS", 
            " CASE " + 
            "   WHEN MUDANCA_AREA_RECONS.ID_PROP_MUDANCA_AREA IS NULL " + 
            "   THEN 'NÃO' " + 
            "   ELSE 'SIM' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_MUDANCA_AREA_RECONSIDERACAO_ANALISE,
			String.class),
	
	NOTA_MESTRADO_HOMOLOGACAO_RECONSIDERACAO ("Nota Atribuída à Ficha de Reconsideração (Mestrado) - CTC", "notaHomologacaoReconsideracaoMestrado", "NOTA_MEST_HOMOL_RECONS", 
            " RECONSIDERACAO.VL_NOTA_MESTRADO_CTC ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			Integer.class),
	
	APROVADO_MESTRADO_HOMOLOGACAO_RECONSIDERACAO ("Aprovada CTC (Mestrado) - Reconsideração", "aprovadoHomologacaoReconsideracaoMestrado", "APROV_MEST_HOMOL_RECONS", 
            " CASE " + 
            "   WHEN RECONSIDERACAO.IN_APROVADA_MESTRADO_CTC = 1 THEN 'SIM' " + 
            "   WHEN RECONSIDERACAO.IN_APROVADA_MESTRADO_CTC = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	NOTA_DOUTORADO_HOMOLOGACAO_RECONSIDERACAO ("Nota Atribuída à Ficha de Reconsideração (Doutorado)", "notaHomologacaoReconsideracaoDoutorado", "NOTA_DOUT_HOMOL_RECONS", 
            " RECONSIDERACAO.VL_NOTA_DOUTORADO_CTC ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			Integer.class),
	
	APROVADO_DOUTORADO_HOMOLOGACAO_RECONSIDERACAO ("Aprovada CTC (Doutorado) - Reconsideração", "aprovadoHomologacaoReconsideracaoDoutorado", "APROV_DOUT_HOMOL_RECONS", 
            " CASE " + 
            "   WHEN RECONSIDERACAO.IN_APROVADA_DOUTORADO_CTC = 1 THEN 'SIM' " + 
            "   WHEN RECONSIDERACAO.IN_APROVADA_DOUTORADO_CTC = 0 THEN 'NÃO' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	POSSUI_DILIGENCIA_HOMOLOGACAO_RECONSIDERACAO ("Diligência do CTC - Reconsideração", "possuiDiligenciaHomologacaoReconsideracao", "DILIGENCIA_HOMOL_RECONS", 
			" CASE " + 
            "    WHEN (SELECT COUNT(*) " + 
            "            FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "                 INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "           WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "             AND DIL.ID_SUBTP_ETAPA = 2 " +
            "             AND DIL.ID_TP_ETAPA = 5) > 0 " + 
            "         THEN 'SIM' " + 
            "         ELSE 'NÃO' " + 
            "       END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	SUBTIPOS_DILIGENCIA_HOMOLOGACAO_RECONSIDERACAO ("Subtipo de Diligência do CTC - Reconsideração", "subtiposDiligenciaHomologacaoReconsideracao", "SUBTP_DILIG_HOMOL_RECONS", 
			" (SELECT LISTAGG( " + 
            "			      (SELECT LISTAGG(UPPER(TPSUB.NM_TP_SUB_DILIGENCIA), ', ') WITHIN GROUP (ORDER BY SUBDIL.ID_SUB_DILIGENCIA) " + 
            "				     FROM PPG_AVALIACAO.SUB_DILIGENCIA SUBDIL " + 
            "				          LEFT JOIN PPG_AVALIACAO.TP_SUB_DILIGENCIA TPSUB ON SUBDIL.ID_TP_SUB_DILIGENCIA = TPSUB.ID_TP_SUB_DILIGENCIA " + 
            "				    WHERE DIL.ID_DILIGENCIA = SUBDIL.ID_DILIGENCIA) " + 
            "                 || ' (' || DIL.NR_DILIGENCIA " + 
            "                 || '/' || DIL.AN_DILIGENCIA || ')', ' / ') WITHIN GROUP (ORDER BY DIL.NR_DILIGENCIA) " + 
            "    FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "         INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "   WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "     AND DIL.ID_SUBTP_ETAPA = 2 " +
            "     AND DIL.ID_TP_ETAPA = 5) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	STATUS_DILIGENCIA_HOMOLOGACAO_RECONSIDERACAO ("Status da Diligência do CTC - Reconsideração", "statusDiligenciaHomologacaoReconsideracao", "STATUS_DILIG_HOMOL_RECONS", 
			" (SELECT LISTAGG(CASE " + 
            "				    WHEN DIL.ST_DILIGENCIA IS NULL " + 
            "				    THEN '-' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 1 " + 
            "				    THEN 'EM PROCESSO DE DILIGÊNCIA' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 2 " + 
            "				    THEN 'DILIGÊNCIA RESPONDIDA - HOMOLOGADA' " + 
            "				    WHEN DIL.ST_DILIGENCIA = 3 " + 
            "				    THEN 'DILIGÊNCIA RESPONDIDA - RECUSADA' " + 
            "				  END  " + 
            "                 || ' (' || DIL.NR_DILIGENCIA " + 
            "                 || '/' || DIL.AN_DILIGENCIA || ')', ' / ') WITHIN GROUP (ORDER BY DIL.NR_DILIGENCIA) " + 
            "    FROM PPG_AVALIACAO.DILIGENCIA_PROPOSTA DILPROP " + 
            "         INNER JOIN PPG_AVALIACAO.DILIGENCIA DIL ON DIL.ID_DILIGENCIA = DILPROP.ID_DILIGENCIA " + 
            "   WHERE DILPROP.ID_PROP_PROGRAMA = PROPOSTA.ID_PROP_PROGRAMA " +
            "     AND DIL.ID_SUBTP_ETAPA = 2 " +
            "     AND DIL.ID_TP_ETAPA = 5) ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_PROPOSTA,
			String.class),
	
	MUDANCA_AREA_HOMOLOGACAO_RECONSIDERACAO ("Mudança de Área - CTC - Reconsideração", "houveMudancaAreaHomologacaoReconsideracao", "ALTER_AREA_HOMOL_RECONS", 
            " CASE " + 
            "   WHEN MUDANCA_AREA_HOM_RECONS.ID_PROP_MUDANCA_AREA IS NULL " + 
            "   THEN 'NÃO' " + 
            "   ELSE 'SIM' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_MUDANCA_AREA_RECONSIDERACAO_HOMOLOGACAO,
			String.class),
	
	DATA_RECOMENDACAO_HOMOLOGACAO_RECONSIDERACAO ("Data de Recomendação pelo CTC - Reconsideração", "dataRecomendacaoHomologacaoReconsideracao", "DT_RECOMEND_HOM_RECONS", 
            " TO_CHAR(SITUACAO_FICHA_AVALIACAO.DT_RECOMENDACAO_RECON, 'DD/MM/YYYY') ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_FICHA_AVALIACAO,
			String.class),
	
	DATA_PUBLICACAO_HOMOLOGACAO_RECONSIDERACAO ("Data de Publicação do resultado da Reconsideração", "dataPublicacaoHomologacaoReconsideracao", "DT_PUBLIC_HOM_RECONS", 
            " TO_CHAR(RECONSIDERACAO.DT_DISPONIVEL, 'DD/MM/YYYY') ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	RESULTADO_RECONSIDERACAO ("Resultado da Reconsideração", "aprovadaHomologacaoReconsideracao", "APROVADA_HOM_RECONS", 
            " CASE " + 
            "  WHEN SITUACAO_FICHA_AVALIACAO.DT_RECOMENDACAO_RECON IS NOT NULL AND (RECONSIDERACAO.IN_APROVADA_MESTRADO_CTC = 1 OR RECONSIDERACAO.IN_APROVADA_DOUTORADO_CTC = 1)  " + 
            "  THEN 'Aprovado' " + 
            "  WHEN SITUACAO_FICHA_AVALIACAO.DT_RECOMENDACAO_RECON IS NOT NULL AND RECONSIDERACAO.IN_APROVADA_MESTRADO_CTC <> 1 AND RECONSIDERACAO.IN_APROVADA_DOUTORADO_CTC <> 1  " + 
            "  THEN 'Reprovado' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECONSIDERACAO,
			String.class),
	
	TEVE_RECURSO ("Proposta teve Recurso?", "teveRecurso", "TEVE_RECURSO", 
            " CASE WHEN RECURSO.ID_RECURSO_AVALIACAO_PROPOSTA IS NULL THEN 'NÃO' ELSE 'SIM' END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECURSOS,
			String.class),
	
	NOTA_MESTRADO_RECURSO ("Nota atribuída ao mestrado - Recurso", "notaRecursoMestrado", "NOTA_RECURSO_MESTRADO", 
            " RECURSO.VL_NOTA_MESTRADO_RECURSO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECURSOS,
			Integer.class),
	
	NOTA_DOUTORADO_RECURSO ("Nota atribuída ao doutorado - Recurso", "notaRecursoDoutorado", "NOTA_RECURSO_DOUTORADO", 
            " RECURSO.VL_NOTA_DOUTORADO_RECURSO ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_RECURSOS,
			Integer.class),
	
	DATA_CONCLUSAO_PROCESSO ("Data da conclusão do processo", "dataConclusaoProcesso", "DATA_CONCLUSAO_PROCESSO", 
            " CASE " + 
            "   WHEN SITUACAO.ID_PROP_TP_SITUACAO IN (29, 35) " + 
            "   THEN TO_CHAR(SITUACAO.DH_CADASTRO, 'DD/MM/YYYY') " + 
            "   ELSE '-' " + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_SITUACAO_PROPOSTA,
			String.class),
	
	RESULTADO_FINAL_APCN ("Resultado final do APCN", "resultadoFinalAPCN", "RESULTADO_FINAL_APCN", 
            " CASE " + 
            "   WHEN SITUACAO.ID_PROP_TP_SITUACAO = (29) " + 
            "   THEN 'Aprovado' " + 
            "   WHEN SITUACAO.ID_PROP_TP_SITUACAO = (35) " + 
            "   THEN 'Reprovado' " + 
            "   ELSE '-'" + 
            " END ", 
            TipoOperacaoReflexaoRelatorioPautaCTCEnum.GET_SET,
			TabelasRelatorioPautaCTCEnum.JOIN_SITUACAO_PROPOSTA,
			String.class);
	
	private String nomeColuna;
	private String campoDTO;
	private String nomeColunaSQL;
	private String sql;
	private TipoOperacaoReflexaoRelatorioPautaCTCEnum tipoOperacao;
	private TabelasRelatorioPautaCTCEnum tabelaReferente;
	
	@SuppressWarnings("rawtypes")
	private Class classeCampoDTO;

	@SuppressWarnings("rawtypes")
	private CamposRelatorioPautaCTCEnum(String nomeColuna, String campoDTO, String nomeColunaSQL,
			String sql, TipoOperacaoReflexaoRelatorioPautaCTCEnum tipoOperacao, TabelasRelatorioPautaCTCEnum tabelaReferente,
			Class classeCampoDTO) {
		this.nomeColuna = nomeColuna;
		this.campoDTO = campoDTO;
		this.nomeColunaSQL = nomeColunaSQL;
		this.sql = sql;
		this.tipoOperacao = tipoOperacao;
		this.tabelaReferente = tabelaReferente;
		this.classeCampoDTO = classeCampoDTO;
	}

	public String getNomeColuna() {
		return nomeColuna;
	}

	public String getCampoDTO() {
		return campoDTO;
	}

	public String getNomeColunaSQL() {
		return nomeColunaSQL;
	}

	public String getSql() {
		return sql;
	}

	public TipoOperacaoReflexaoRelatorioPautaCTCEnum getTipoOperacao() {
		return tipoOperacao;
	}

	public TabelasRelatorioPautaCTCEnum getTabelaReferente() {
		return tabelaReferente;
	}

	@SuppressWarnings("rawtypes")
	public Class getClasseCampoDTO() {
		return classeCampoDTO;
	}
	
}
