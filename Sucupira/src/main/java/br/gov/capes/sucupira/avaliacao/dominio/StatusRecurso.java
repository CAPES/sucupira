package br.gov.capes.sucupira.avaliacao.dominio;

public enum StatusRecurso {

	PUBLICADO("PUBLICADO"),CONSISTENTE("CONSISTENTE"),INCONSISTENTE("INCONSISTENTE");
	
	private String titulo;
	
	private StatusRecurso(String titulo) {
		this.titulo = titulo;
	}
	
	public String getTitulo() {
		return titulo;
	}
}
