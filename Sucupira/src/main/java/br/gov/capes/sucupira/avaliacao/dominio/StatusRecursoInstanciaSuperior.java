package br.gov.capes.sucupira.avaliacao.dominio;

public enum StatusRecursoInstanciaSuperior {
	ENVIADO("Enviado a Pró-reitoria"),APROVADO("Aprovado pela Pró-reitoria"), RECUSADO("Recusado pela Pró-reitoria"),RETORNADO("Retornado pela Pró-reitoria");
	
	private String titulo;
	
	private StatusRecursoInstanciaSuperior(String titulo) {
		this.titulo = titulo;
	}
	
	public String getTitulo() {
		return titulo;
	}

	
}
