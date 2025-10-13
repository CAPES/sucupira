package br.gov.capes.davi.modelo;

import java.util.Date;
import java.util.List;
import java.util.Objects;

public class ModeloAnalise implements ModeloDaviAnalisador{
	
	private long id;
	private String nome;
	private String modelo;
	private List<String> tags;
	private String etipoModelo;
	private Date dataUltimaAlteracao;
	private String usuarioUltimaAlteracao;
	
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public String getModelo() {
		return modelo;
	}
	public void setModelo(String modelo) {
		this.modelo = modelo;
	}
	public String getEtipoModelo() {
		return etipoModelo;
	}
	public void setEtipoModelo(String etipoModelo) {
		this.etipoModelo = etipoModelo;
	}
	public List<String> getTags() {
		return tags;
	}
	public void setTags(List<String> tags) {
		this.tags = tags;
	}
	
	public Date getDataUltimaAlteracao() {
		return dataUltimaAlteracao;
	}
	public void setDataUltimaAlteracao(Date dataUltimaAlteracao) {
		this.dataUltimaAlteracao = dataUltimaAlteracao;
	}
	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}
	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}
	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ModeloAnalise other = (ModeloAnalise) obj;
		return id == other.id;
	}
	
}
