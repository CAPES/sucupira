package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;

public class RegistroRelatorioSintetizadoMinterDinterTFSDTO implements Serializable {

	private static final long serialVersionUID = -8055794637333624361L;

	private String areaAvaliacao;
	
	private String siglaIESPromotora;
	
	private String nomeIESPromotora;
	
	private String nomePrograma;
	
	private String codigoPrograma;
	
	private String notaPrograma;
	
	private String siglaIESReceptora;
	
	private String nomeIESReceptora;
	
	private String tipoProjeto;
	
	private String dataInicio;
	
	private String dataFim;
	
	private Long numeroVagas;
	
	private String cidadeProjeto;
	
	private String ufIesPromotora;
	
	private String ufIesReceptora;

	public String getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(String areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getSiglaIESPromotora() {
		return siglaIESPromotora;
	}

	public void setSiglaIESPromotora(String siglaIESPromotora) {
		this.siglaIESPromotora = siglaIESPromotora;
	}

	public String getNomeIESPromotora() {
		return nomeIESPromotora;
	}

	public void setNomeIESPromotora(String nomeIESPromotora) {
		this.nomeIESPromotora = nomeIESPromotora;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public String getCodigoPrograma() {
		return codigoPrograma;
	}

	public void setCodigoPrograma(String codigoPrograma) {
		this.codigoPrograma = codigoPrograma;
	}

	public String getNotaPrograma() {
		return notaPrograma;
	}

	public void setNotaPrograma(String notaPrograma) {
		this.notaPrograma = notaPrograma;
	}

	public String getSiglaIESReceptora() {
		return siglaIESReceptora;
	}

	public void setSiglaIESReceptora(String siglaIESReceptora) {
		this.siglaIESReceptora = siglaIESReceptora;
	}

	public String getNomeIESReceptora() {
		return nomeIESReceptora;
	}

	public void setNomeIESReceptora(String nomeIESReceptora) {
		this.nomeIESReceptora = nomeIESReceptora;
	}

	public String getTipoProjeto() {
		return tipoProjeto;
	}

	public void setTipoProjeto(String tipoProjeto) {
		this.tipoProjeto = tipoProjeto;
	}

	public String getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(String dataInicio) {
		this.dataInicio = dataInicio;
	}

	public String getDataFim() {
		return dataFim;
	}

	public void setDataFim(String dataFim) {
		this.dataFim = dataFim;
	}

	public Long getNumeroVagas() {
		return numeroVagas;
	}

	public void setNumeroVagas(Long numeroVagas) {
		this.numeroVagas = numeroVagas;
	}

	public String getCidadeProjeto() {
		return cidadeProjeto;
	}

	public void setCidadeProjeto(String cidadeProjeto) {
		this.cidadeProjeto = cidadeProjeto;
	}
	
	public static String[] getCabecalhoRelatorio() {
		return new String[] {
				"Área de Avaliação", 
				"Sigla IES", 
				"IES Promotora",
				"Programa", 
				"Código do PPG", 
				"Nota do PPG", 
				"Sigla IES Receptora", 
				"IES Receptora", 
				"Cidade de execução do projeto",
				"Tipo de projeto", 
				"Data de início", 
				"Data fim", 
				"Nº de Vagas"};
	}

	public String[] getLinhaParaRelatorio() {
		return new String[] { 
				getAreaAvaliacao(), 
				getSiglaIESPromotora(),
				getNomeIESPromotora(), 
				getNomePrograma(), 
				getCodigoPrograma(),
				getNotaPrograma(),
				getSiglaIESReceptora(),
				getNomeIESReceptora(), 
				getCidadeProjeto(),
				getTipoProjeto(), 
				getDataInicio(),
				getDataFim(),
				getNumeroVagas() != null ? getNumeroVagas().toString() : null};
	}
	
}
