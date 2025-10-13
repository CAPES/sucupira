package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

public enum TipoInconsistencia {
	GRAMATICAL_ORTOGRAFIA("Gramatical/Ortografico"), 
	PALAVRAS_IMPROPRIAS("Palavras impróprias"), 
	DIVERGENCIA_PARECER("Divergências no parecer");
	
	private String titulo;
	
	private TipoInconsistencia(String titulo) {
		this.titulo = titulo;
	}
	
	public String getTitulo() {
		return titulo;
	}
}