package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;

public class DiscenteParticipantePCIDTO implements Serializable {
	
	private String nomeDiscente;
	
	private String orientador;
	
	private String nivel;
	
	private String situacao;
	
	private String cpfDiscente;
	
	private Long idDiscente;

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}

	public String getOrientador() {
		return orientador;
	}

	public void setOrientador(String orientador) {
		this.orientador = orientador;
	}

	public String getNivel() {
		return nivel;
	}

	public void setNivel(String nivel) {
		this.nivel = nivel;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public String getCpfDiscente() {
		return cpfDiscente;
	}

	public void setCpfDiscente(String cpfDiscente) {
		this.cpfDiscente = cpfDiscente;
	}

	public Long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(Long idDiscente) {
		this.idDiscente = idDiscente;
	}
	
	

}
