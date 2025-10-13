package br.gov.capes.davi.dto;

public class ModeloAnaliseDTO {

	private String modelo;
	private String nome;
	private String tipoModelo;
	private String[] tags;
	
	public String getModelo() {
		return modelo;
	}
	public void setModelo(String modelo) {
		this.modelo = modelo;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getTipoModelo() {
		return tipoModelo;
	}
	public void setTipoModelo(String tipoModelo) {
		this.tipoModelo = tipoModelo;
	}
	public String[] getTags() {
		return tags;
	}
	public void setTags(String[] tags) {
		this.tags = tags;
	}
	
}
