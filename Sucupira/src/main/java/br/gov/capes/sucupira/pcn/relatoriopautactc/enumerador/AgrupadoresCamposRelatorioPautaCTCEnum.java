package br.gov.capes.sucupira.pcn.relatoriopautactc.enumerador;

public enum AgrupadoresCamposRelatorioPautaCTCEnum {

	DADOS_PROPOSTA ("Dados Básicos da Proposta", 
			new CamposRelatorioPautaCTCEnum[] {
					// Proposta
					CamposRelatorioPautaCTCEnum.SEQUENCIAL,
					CamposRelatorioPautaCTCEnum.COLEGIO,
					CamposRelatorioPautaCTCEnum.AREA_AVALIACAO,
					CamposRelatorioPautaCTCEnum.NUMERO_PROPOSTA,
					CamposRelatorioPautaCTCEnum.ANO_PROPOSTA,
					CamposRelatorioPautaCTCEnum.PROPOSTA_ANO,
					CamposRelatorioPautaCTCEnum.SITUACAO_PROPOSTA,
					CamposRelatorioPautaCTCEnum.ETAPA_AVALIACAO,
					CamposRelatorioPautaCTCEnum.CODIGO_PPG_VINCULADO,
					CamposRelatorioPautaCTCEnum.SIGLA_INSTITUICAO_ENSINO,
					CamposRelatorioPautaCTCEnum.NOME_INSTITUICAO_ENSINO,
					CamposRelatorioPautaCTCEnum.PROPOSTA_EM_ASSOCIACAO,
					CamposRelatorioPautaCTCEnum.SG_IES_ASSOCIADA,
					CamposRelatorioPautaCTCEnum.NOME_IES_ASSOCIADA,
					CamposRelatorioPautaCTCEnum.NOME_CURSOS,
					CamposRelatorioPautaCTCEnum.NIVEL_CURSOS,
					CamposRelatorioPautaCTCEnum.MODALIDADE,
					CamposRelatorioPautaCTCEnum.MODALIDADE_ENSINO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO_HOMOLOGACAO_AVALIACAO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO_ANALISE_RECONSIDERACAO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO_HOMOLOGACAO_RECONSIDERACAO,
					CamposRelatorioPautaCTCEnum.NOTA_DOUTORADO_ANALISE_AVALIACAO,
					CamposRelatorioPautaCTCEnum.NOTA_DOUTORADO_HOMOLOGACAO_AVALIACAO,
					CamposRelatorioPautaCTCEnum.NOTA_DOUTORADO_ANALISE_RECONSIDERACAO,
					CamposRelatorioPautaCTCEnum.NOTA_DOUTORADO_HOMOLOGACAO_RECONSIDERACAO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO_DOUTORADO_ANALISE_AVALIACAO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO_DOUTORADO_HOMOLOGACAO_AVALIACAO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO_DOUTORADO_ANALISE_RECONSIDERACAO,
					CamposRelatorioPautaCTCEnum.NOTA_MESTRADO_DOUTORADO_HOMOLOGACAO_RECONSIDERACAO,
					// NOTA COLÉGIO 1ª ANÁLISE
					// RELATOR 1 COLÉGIO - 1ª ANÁLISE
					// RELATOR 2 COLÉGIO - 1ª ANÁLISE
					// RELATOR 1 COLÉGIO - RECONSIDERAÇÃO
					// RELATOR 2 COLÉGIO - RECONSIDERAÇÃO
					CamposRelatorioPautaCTCEnum.NOME_RELATOR_CTC_1A_ANALISE,
					CamposRelatorioPautaCTCEnum.NOME_RELATOR_CTC_RECONSIDERACAO,
					CamposRelatorioPautaCTCEnum.MUNICIPIO_INSTITUICAO_ENSINO,
					CamposRelatorioPautaCTCEnum.UF_INSTITUICAO_ENSINO,
					CamposRelatorioPautaCTCEnum.REGIAO_INSTITUICAO_ENSINO
			});
		
	private String nomeAgrupador;
	private CamposRelatorioPautaCTCEnum[] campos;

	private AgrupadoresCamposRelatorioPautaCTCEnum(String nomeAgrupador, CamposRelatorioPautaCTCEnum[] campos) {
		this.nomeAgrupador = nomeAgrupador;
		this.campos = campos;
	}

	public String getNomeAgrupador() {
		return nomeAgrupador;
	}

	public CamposRelatorioPautaCTCEnum[] getCampos() {
		return campos;
	}
	
}
