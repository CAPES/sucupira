package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;

public class TrabalhoConclusaoDiscentePCIDTO implements Serializable {
	
	private String titulo;
	
	private String autor;
	
	private String tipoTrabalhoConclusao;
	
	private String dataDefesa;

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public String getTipoTrabalhoConclusao() {
		return tipoTrabalhoConclusao;
	}

	public void setTipoTrabalhoConclusao(String tipoTrabalhoConclusao) {
		this.tipoTrabalhoConclusao = tipoTrabalhoConclusao;
	}

	public String getDataDefesa() {
		return dataDefesa;
	}

	public void setDataDefesa(String dataDefesa) {
		this.dataDefesa = dataDefesa;
	}
	
	

}
