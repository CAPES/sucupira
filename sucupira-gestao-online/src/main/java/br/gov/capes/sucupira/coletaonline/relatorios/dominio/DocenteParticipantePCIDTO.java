package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;

public class DocenteParticipantePCIDTO implements Serializable {

	private String nomeDocente;
	
	private String categoriaDocente;
	
	private String periodoAtuacao;
	
	private String cpfDocente;

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	public String getCategoriaDocente() {
		return categoriaDocente;
	}

	public void setCategoriaDocente(String categoriaDocente) {
		this.categoriaDocente = categoriaDocente;
	}

	public String getPeriodoAtuacao() {
		return periodoAtuacao;
	}

	public void setPeriodoAtuacao(String periodoAtuacao) {
		this.periodoAtuacao = periodoAtuacao;
	}

	public String getCpfDocente() {
		return cpfDocente;
	}

	public void setCpfDocente(String cpfDocente) {
		this.cpfDocente = cpfDocente;
	}

}
