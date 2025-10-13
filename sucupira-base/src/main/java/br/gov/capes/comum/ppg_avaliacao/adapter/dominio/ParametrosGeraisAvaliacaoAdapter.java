package br.gov.capes.comum.ppg_avaliacao.adapter.dominio;

/**
 * 
 * @author Rafael Amorim
 *
 */

public interface ParametrosGeraisAvaliacaoAdapter  {

	public static final String NR_DIAS_RECONSIDERACAO_APCN = "nr_dias_reconsideracao_apcn";
	public static final String NR_DIAS_RECONSIDERACAO_MINTER_DINTER = "nr_dias_reconsideracao_minter_dinter";
	public static final String NR_DIAS_RECONSIDERACAO_PROGRAMA = "nr_dias_reconsideracao_programa";
	public static final String NR_MAX_DIAS_DILIGENCIA_DOCUMENTAL = "nr_max_dias_diligencia_documental";
	public static final String NR_MAX_DIAS_DILIGENCIA_VISITA = "nr_max_dias_diligencia_visita";
	public static final String NR_MIN_DIAS_CADASTRODATA_DILIGENCIA_VISITA = "nr_min_dias_cadastroData_diligencia_visita";
	public static final String NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_APCN = "nr_dias_resposta_diligencia_tecnica_apcn";
	public static final String NR_DIAS_RESPOSTA_DILIGENCIA_TECNICA_MINTER_DINTER = "nr_dias_resposta_diligencia_tecnica_minter_dinter";
	public static final String NR_DIAS_RESPOSTA_DILIGENCIA_DOCUMENTAL_MINTER_DINTER = "nr_dias_resposta_diligencia_documental_minter_dinter";
	public static final String NR_MAX_PRODUCOES_ASSOCIADAS_DOCENTE_APCN = "nr_max_producoes_associadas_docente_apcn";
	public static final String IDS_AREAS_AVALIACAO_BLOQUEADAS_APCN = "ids_areas_avaliacao_bloqueadas_apcn";
	public static final String HABILITAR_NOTA_CTC = "cursosNovos_visibilidadeNotaCTC_gerenciar";
		
	/**
	 * Parametros para validação de preenchimento de ficha de avaliação
	 */
	public static final String MSG_INSUFICIENTE_QUESITO_1 = "msg_insuficiente_quesito_1";
	public static final String MSG_FRACO_QUESITO_1 = "msg_fraco_quesito_1";
	public static final String MSG_NOTA_4 = "msg_nota_4";
	public static final String MSG_NOTA_5 = "msg_nota_5";
	public static final String MSG_NOTA_6 = "msg_nota_6";
	public static final String MSG_NOTA_7 = "msg_nota_7";
	public static final String MSG_NOTA_6_7 = "msg_nota_6_7";

	/*
	 * Parametro utilizado para definir o intervalo, em segundos, de execução do salvamento automático no preenchimento da ficha.
	 */
	public static final String SALVAMENTO_AUTOMATICO_FICHA = "salvamento_automatico_preenchimento_ficha";
	
	public static final String TTL_TOKEN_ACESSO_FICHA = "ttl_token_acesso_ficha";
	public static final String HABILITA_TOKEN_ACESSO_FICHA = "habilita_token_acesso_ficha";
	
	public static final String SALVAMENTO_AUTOMATICO_FICHA_HOMOLOGACAO_CTC = "salvamento_automatico_homologacao_ctc";
	
	public static final String SALVAMENTO_AUTOMATICO_FICHA_HOMOLOGACAO_RECONSIDERACAO_CTC = "salvamento_automatico_homologacao_reconsideracao_ctc";

	/*
	 * DAVi-Analisador
	 */
	public static final String DAVI_HABILITA_ANALISE_FICHA = "habilita_analise_ficha";
	public static final String DAVI_SIMILARIDADE_CONTEUDO_ANALISE = "davi_percentual_similaridade_solicitacao";
}
