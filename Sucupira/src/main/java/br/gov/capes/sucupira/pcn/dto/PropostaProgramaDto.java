package br.gov.capes.sucupira.pcn.dto;

import java.util.Date;

public class PropostaProgramaDto {
	
	private long idProposta;
	private long idIes;
	private String nomeIes;
	private String siglaIes;
	private String nomeCoordenador;
	private long numeroProposta;
	private int anoProposta;
	private String modalidade;
	private String nomePrograma;
	private long idAreaAvaliacao;
	private String nomeAreaAvaliacao;
	private String tpSituacao;
	private boolean selecionado;
	private Date dtSuspensao;
	private String justificativaSuspensao;
	
	public String getNumeroAno(){
		return numeroProposta + "/" + anoProposta;
	}
	
	public String getNomeSiglaIes(){
		return nomeIes + " (" + siglaIes + ")";
	}
	
	public long getIdProposta() {
		return idProposta;
	}
	public void setIdProposta(long idProposta) {
		this.idProposta = idProposta;
	}
	public long getIdIes() {
		return idIes;
	}
	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}
	public String getNomeIes() {
		return nomeIes;
	}
	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}
	public String getSiglaIes() {
		return siglaIes;
	}
	public void setSiglaIes(String siglaIes) {
		this.siglaIes = siglaIes;
	}
	public String getNomeCoordenador() {
		return nomeCoordenador;
	}
	public void setNomeCoordenador(String nomeCoordenador) {
		this.nomeCoordenador = nomeCoordenador;
	}
	public long getNumeroProposta() {
		return numeroProposta;
	}
	public void setNumeroProposta(long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}
	public int getAnoProposta() {
		return anoProposta;
	}
	public void setAnoProposta(int anoProposta) {
		this.anoProposta = anoProposta;
	}
	public String getModalidade() {
		return modalidade;
	}
	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}
	public String getNomePrograma() {
		return nomePrograma;
	}
	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}
	public long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}
	public void setIdAreaAvaliacao(long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}
	public String getNomeAreaAvaliacao() {
		return nomeAreaAvaliacao;
	}
	public void setNomeAreaAvaliacao(String nomeAreaAvaliacao) {
		this.nomeAreaAvaliacao = nomeAreaAvaliacao;
	}
	public String getTpSituacao() {
		return tpSituacao;
	}
	public void setTpSituacao(String tpSituacao) {
		this.tpSituacao = tpSituacao;
	}

	public boolean isSelecionado() {
		return selecionado;
	}

	public void setSelecionado(boolean selecionado) {
		this.selecionado = selecionado;
	}

	public Date getDtSuspensao() {
		return dtSuspensao;
	}

	public void setDtSuspensao(Date dtSuspensao) {
		this.dtSuspensao = dtSuspensao;
	}

	public String getJustificativaSuspensao() {
		return justificativaSuspensao;
	}

	public void setJustificativaSuspensao(String justificativaSuspensao) {
		this.justificativaSuspensao = justificativaSuspensao;
	}

	
}
