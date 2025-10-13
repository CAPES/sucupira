package br.gov.capes.davi.modelo;

import java.util.Objects;

public class TipoAnalise implements ModeloDaviAnalisador{

	private long id;
	private String nome;
	private ECategoriaAnalise categoriaAnalise;
	
	public TipoAnalise() {
	}
	
	public TipoAnalise(long id) {
		this.id = id;
	}
	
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
	public ECategoriaAnalise getCategoriaAnalise() {
		return categoriaAnalise;
	}
	public void setCategoriaAnalise(ECategoriaAnalise categoriaAnalise) {
		this.categoriaAnalise = categoriaAnalise;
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
		TipoAnalise other = (TipoAnalise) obj;
		return id == other.id;
	}
	
}
