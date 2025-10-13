package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.Date;

public class FichaDestaqueAreaDto {
	
	private String nomeAreaAvaliacao;
	private String codigoAreaAvaliacao;
	private String siglaIES;
	private String codigoPPG;
	private String nomePPG;
	private String nivel;
	private String tituloProducao;
	private String situacaoFicha;
	private String fichaEstornada;
	private String responsavelPreenchimento;
	private Date dataPreenchimento;
	private String parecerPreenchimento;
	private String responsavelHomologacao;
	private Date dataHomologacao;
	private String parecerHomologacao;
	private String conceito;
	
	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}
	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}
	public String getCodigoAreaAvaliacao() {
		return codigoAreaAvaliacao;
	}
	public void setCodigoAreaAvaliacao(String codigoAreaAvaliacao) {
		this.codigoAreaAvaliacao = codigoAreaAvaliacao;
	}
	public String getSiglaIES() {
		return siglaIES;
	}
	public void setSiglaIES(String siglaIES) {
		this.siglaIES = siglaIES;
	}
	public String getCodigoPPG() {
		return codigoPPG;
	}
	public void setCodigoPPG(String codigoPPG) {
		this.codigoPPG = codigoPPG;
	}
	public String getNomePPG() {
		return nomePPG;
	}
	public void setNomePPG(String nomePPG) {
		this.nomePPG = nomePPG;
	}
	public String getNivel() {
		return nivel;
	}
	public void setNivel(String nivel) {
		this.nivel = nivel;
	}
	public String getTituloProducao() {
		return tituloProducao;
	}
	public void setTituloProducao(String tituloProducao) {
		this.tituloProducao = tituloProducao;
	}
	public String getSituacaoFicha() {
		return situacaoFicha;
	}
	public void setSituacaoFicha(String situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}
	public String getFichaEstornada() {
		return fichaEstornada;
	}
	public void setFichaEstornada(String fichaEstornada) {
		this.fichaEstornada = fichaEstornada;
	}
	public String getResponsavelPreenchimento() {
		return responsavelPreenchimento;
	}
	public void setResponsavelPreenchimento(String responsavelPreenchimento) {
		this.responsavelPreenchimento = responsavelPreenchimento;
	}
	public Date getDataPreenchimento() {
		return dataPreenchimento;
	}
	public void setDataPreenchimento(Date dataPreenchimento) {
		this.dataPreenchimento = dataPreenchimento;
	}
	public String getParecerPreenchimento() {
		return parecerPreenchimento;
	}
	public void setParecerPreenchimento(String parecerPreenchimento) {
		this.parecerPreenchimento = parecerPreenchimento;
	}
	public String getResponsavelHomologacao() {
		return responsavelHomologacao;
	}
	public void setResponsavelHomologacao(String responsavelHomologacao) {
		this.responsavelHomologacao = responsavelHomologacao;
	}
	public Date getDataHomologacao() {
		return dataHomologacao;
	}
	public void setDataHomologacao(Date dataHomologacao) {
		this.dataHomologacao = dataHomologacao;
	}
	public String getParecerHomologacao() {
		return parecerHomologacao;
	}
	public void setParecerHomologacao(String parecerHomologacao) {
		this.parecerHomologacao = parecerHomologacao;
	}
	public String getConceito() {
		return conceito;
	}
	public void setConceito(String conceito) {
		this.conceito = conceito;
	}
}