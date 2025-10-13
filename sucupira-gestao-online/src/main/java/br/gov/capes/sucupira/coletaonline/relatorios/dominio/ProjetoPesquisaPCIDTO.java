package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;

public class ProjetoPesquisaPCIDTO implements Serializable {
	
	private String nomeDoProjeto;
	
	private String linhaPesquisa;
	
	private String areaConcentracao;
	
	private String naturezaProjeto;
	
	private String situacaoAno;
	
	private String situacaoAtual;

	public String getNomeDoProjeto() {
		return nomeDoProjeto;
	}

	public void setNomeDoProjeto(String nomeDoProjeto) {
		this.nomeDoProjeto = nomeDoProjeto;
	}

	public String getLinhaPesquisa() {
		return linhaPesquisa;
	}

	public void setLinhaPesquisa(String linhaPesquisa) {
		this.linhaPesquisa = linhaPesquisa;
	}

	public String getAreaConcentracao() {
		return areaConcentracao;
	}

	public void setAreaConcentracao(String areaConcentracao) {
		this.areaConcentracao = areaConcentracao;
	}

	public String getNaturezaProjeto() {
		return naturezaProjeto;
	}

	public void setNaturezaProjeto(String naturezaProjeto) {
		this.naturezaProjeto = naturezaProjeto;
	}

	public String getSituacaoAno() {
		return situacaoAno;
	}

	public void setSituacaoAno(String situacaoAno) {
		this.situacaoAno = situacaoAno;
	}

	public String getSituacaoAtual() {
		return situacaoAtual;
	}

	public void setSituacaoAtual(String situacaoAtual) {
		this.situacaoAtual = situacaoAtual;
	}
	
	

}
