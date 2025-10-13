package br.gov.capes.sucupira.pcn.relatoriogeral.enumerador;

public enum AgrupadoresCamposRelatorioGeralPropostaEnum {

    DADOS_PROPOSTA("Dados Básicos da Proposta",
            new CamposRelatorioGeralPropostaEnum[]{
                    // Proposta
                    CamposRelatorioGeralPropostaEnum.NUMERO_PROPOSTA,
                    CamposRelatorioGeralPropostaEnum.ANO_PROPOSTA,
                    CamposRelatorioGeralPropostaEnum.PROPOSTA_ANO,
                    CamposRelatorioGeralPropostaEnum.ETAPA_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.MODALIDADE,
                    CamposRelatorioGeralPropostaEnum.MODALIDADE_ENSINO,
                    CamposRelatorioGeralPropostaEnum.SITUACAO_PROPOSTA,
                    CamposRelatorioGeralPropostaEnum.PROPOSTA_SUSPENSA,
                    CamposRelatorioGeralPropostaEnum.JUSTIFICATIVA_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.PROPOSTA_EM_ASSOCIACAO,

                    // IES
                    CamposRelatorioGeralPropostaEnum.NOME_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.SIGLA_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.MUNICIPIO_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.UF_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.REGIAO_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.CS_STATUS_JURIDICO,

                    // CURSOS
                    CamposRelatorioGeralPropostaEnum.NOME_PROGRAMA,
                    CamposRelatorioGeralPropostaEnum.NOME_CURSOS,
                    CamposRelatorioGeralPropostaEnum.NIVEL_CURSOS,

                    // PROCESSO
                    CamposRelatorioGeralPropostaEnum.SITUACAO_FICHA_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.CONCEITO_MESTRADO_POS_DILIGENCIA,
                    CamposRelatorioGeralPropostaEnum.CONCEITO_DOUTORADO_POS_DILIGENCIA,
                    CamposRelatorioGeralPropostaEnum.MUNICIPIO_DA_OFERTA,
                    CamposRelatorioGeralPropostaEnum.UF_MUNICIPIO_DA_OFERTA,
                    CamposRelatorioGeralPropostaEnum.RESULTADO_AVALIACAO_MESTRADO,
                    CamposRelatorioGeralPropostaEnum.RESULTADO_AVALIACAO_DOUTORADO,
                    CamposRelatorioGeralPropostaEnum.SITUACAO_FICHA_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.RESULTADO_RECONSIDERACAO_MESTRADO,
                    CamposRelatorioGeralPropostaEnum.RESULTADO_RECONSIDERACAO_DOUTORADO,
                    CamposRelatorioGeralPropostaEnum.TEVE_RECURSO,
                    CamposRelatorioGeralPropostaEnum.NOTA_MESTRATO_RECURSO,
                    CamposRelatorioGeralPropostaEnum.NOTA_DOUTORADO_RECURSO,
                    CamposRelatorioGeralPropostaEnum.DATA_CONCLUSAO_PROCESSO,
                    CamposRelatorioGeralPropostaEnum.RESULTADO_FINAL_APCN_MESTRADO,
                    CamposRelatorioGeralPropostaEnum.RESULTADO_FINAL_APCN_DOUTORADO,
            }),

    DETALHES_CURSOS("Detalhes dos Cursos",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.HISTORICO_CURSOS,
                    CamposRelatorioGeralPropostaEnum.ASSOCIACAO_CURSO
            }),

    PROGRAMA_VINCULADO("Programa Vinculado",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.PROGRAMA_RECOMENDADO,
                    CamposRelatorioGeralPropostaEnum.CODIGO_PPG_VINCULADO,
                    CamposRelatorioGeralPropostaEnum.NOTA_PROGRAMA
            }),

    PRO_REITOR("Dados do Pró-Reitor",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.IDENTIFICADOR_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.NOME_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.DDD_TELEFONE_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_PRO_REITOR_FORMATADO,
                    CamposRelatorioGeralPropostaEnum.EMAIL_PRO_REITOR,
            }),

    COORDENADOR("Dados do Coordenador",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.IDENTIFICADOR_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.NOME_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.DDD_TELEFONE_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_COORDENADOR_FORMATADO,
                    CamposRelatorioGeralPropostaEnum.EMAIL_COORDENADOR,
            }),

    AREA_AVALIACAO("Dados da Área de Avaliação e Conhecimento",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.AREA_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.AREA_BASICA,
                    CamposRelatorioGeralPropostaEnum.GRANDE_AREA,
                    CamposRelatorioGeralPropostaEnum.COLEGIO_AREA_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.CALENDARIO_PROPOSTA
            }),

    //    Usado para o relatório de diligências.
    DADOS_PROPOSTA_DILIGENCIA("Dados da Proposta de Diligencias",
            new CamposRelatorioGeralPropostaEnum[]{
                    // Proposta
                    CamposRelatorioGeralPropostaEnum.NUMERO_PROPOSTA,
                    CamposRelatorioGeralPropostaEnum.ANO_PROPOSTA,
                    CamposRelatorioGeralPropostaEnum.PROPOSTA_ANO,
                    CamposRelatorioGeralPropostaEnum.ETAPA_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.MODALIDADE,
                    CamposRelatorioGeralPropostaEnum.MODALIDADE_ENSINO,
                    CamposRelatorioGeralPropostaEnum.SITUACAO_PROPOSTA,
                    CamposRelatorioGeralPropostaEnum.JUSTIFICATIVA_PRO_REITOR,
                    // IES
                    CamposRelatorioGeralPropostaEnum.NOME_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.SIGLA_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.MUNICIPIO_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.UF_INSTITUICAO_ENSINO,
                    CamposRelatorioGeralPropostaEnum.REGIAO_INSTITUICAO_ENSINO,
                    // CURSOS
                    CamposRelatorioGeralPropostaEnum.NOME_CURSOS,
                    CamposRelatorioGeralPropostaEnum.NIVEL_CURSOS,
                    CamposRelatorioGeralPropostaEnum.COLEGIO_AREA_AVALIACAO,
                    // PROCESSO
                    CamposRelatorioGeralPropostaEnum.SITUACAO_FICHA_AVALIACAO,
                    //Programa Recomendado
                    CamposRelatorioGeralPropostaEnum.PROGRAMA_RECOMENDADO,
                    CamposRelatorioGeralPropostaEnum.CODIGO_PPG_VINCULADO,
                    CamposRelatorioGeralPropostaEnum.NOTA_PROGRAMA,
                    //Dados do pro reitor
                    CamposRelatorioGeralPropostaEnum.IDENTIFICADOR_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.NOME_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.DDD_TELEFONE_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_PRO_REITOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_PRO_REITOR_FORMATADO,
                    CamposRelatorioGeralPropostaEnum.EMAIL_PRO_REITOR,
                    //coordenador
                    CamposRelatorioGeralPropostaEnum.IDENTIFICADOR_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.NOME_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.DDD_TELEFONE_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_COORDENADOR,
                    CamposRelatorioGeralPropostaEnum.TELEFONE_COORDENADOR_FORMATADO,
                    CamposRelatorioGeralPropostaEnum.EMAIL_COORDENADOR
            }),
    DADOS_AVALIACAO("Etapa de Avaliação",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.NOTA_MESTRATO_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_MESTRATO_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.NOTA_DOUTORADO_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_DOUTORADO_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.NOTA_MESTRATO_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_MESTRATO_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.NOTA_DOUTORADO_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_DOUTORADO_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.DATA_RECOMENDACAO_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.DATA_PUBLICACAO_HOMOLOGACAO_AVALIACAO
            }),

    DADOS_RECONSIDERACAO("Etapa de Reconsideração",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.TEVE_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.NOTA_MESTRATO_ANALISE_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_MESTRATO_ANALISE_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.NOTA_DOUTORADO_ANALISE_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_DOUTORADO_ANALISE_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.NOTA_MESTRATO_HOMOLOGACAO_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_MESTRATO_HOMOLOGACAO_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.NOTA_DOUTORADO_HOMOLOGACAO_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.APROVADO_DOUTORADO_HOMOLOGACAO_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.DATA_RECOMENDACAO_HOMOLOGACAO_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.DATA_PUBLICACAO_HOMOLOGACAO_RECONSIDERACAO
            }),

    DILIGENCIAS("Diligências",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.POSSUI_DILIGENCIA_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.SUBTIPOS_DILIGENCIA_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.STATUS_DILIGENCIA_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.POSSUI_DILIGENCIA_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.SUBTIPOS_DILIGENCIA_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.STATUS_DILIGENCIA_HOMOLOGACAO_AVALIACAO,
//					CamposRelatorioGeralPropostaEnum.POSSUI_DILIGENCIA_ANALISE_RECONSIDERACAO,
//					CamposRelatorioGeralPropostaEnum.SUBTIPOS_DILIGENCIA_ANALISE_RECONSIDERACAO,
//					CamposRelatorioGeralPropostaEnum.STATUS_DILIGENCIA_ANALISE_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.POSSUI_DILIGENCIA_HOMOLOGACAO_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.SUBTIPOS_DILIGENCIA_HOMOLOGACAO_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.STATUS_DILIGENCIA_HOMOLOGACAO_RECONSIDERACAO
            }),

    MUDANCA_AREA("Mudanças de Área",
            new CamposRelatorioGeralPropostaEnum[]{
                    CamposRelatorioGeralPropostaEnum.MUDANCA_AREA_ANALISE_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.MUDANCA_AREA_HOMOLOGACAO_AVALIACAO,
                    CamposRelatorioGeralPropostaEnum.MUDANCA_AREA_ANALISE_RECONSIDERACAO,
                    CamposRelatorioGeralPropostaEnum.MUDANCA_AREA_HOMOLOGACAO_RECONSIDERACAO
            });

    private String nomeAgrupador;
    private CamposRelatorioGeralPropostaEnum[] campos;

    private AgrupadoresCamposRelatorioGeralPropostaEnum(String nomeAgrupador, CamposRelatorioGeralPropostaEnum[] campos) {
        this.nomeAgrupador = nomeAgrupador;
        this.campos = campos;
    }

    public String getNomeAgrupador() {
        return nomeAgrupador;
    }

    public CamposRelatorioGeralPropostaEnum[] getCampos() {
        return campos;
    }

}
