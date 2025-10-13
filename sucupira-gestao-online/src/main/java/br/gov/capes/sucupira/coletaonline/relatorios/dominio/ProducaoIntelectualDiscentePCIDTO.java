package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;

public class ProducaoIntelectualDiscentePCIDTO implements Serializable {
	
	private String titulo;
	
	private String discente;
	
	private String tipoProducao;
	
	private String subTipoProducao;
	
	private String anoPublicacao;

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDiscente() {
		return discente;
	}

	public void setDiscente(String discente) {
		this.discente = discente;
	}

	public String getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(String tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public String getSubTipoProducao() {
		return subTipoProducao;
	}

	public void setSubTipoProducao(String subTipoProducao) {
		this.subTipoProducao = subTipoProducao;
	}

	public String getAnoPublicacao() {
		return anoPublicacao;
	}

	public void setAnoPublicacao(String anoPublicacao) {
		this.anoPublicacao = anoPublicacao;
	}
	
	

}
