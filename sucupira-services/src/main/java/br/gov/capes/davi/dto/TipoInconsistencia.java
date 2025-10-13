package br.gov.capes.davi.dto;

public enum TipoInconsistencia {
	GRAMATICAL_ORTOGRAFIA(1,"Gramatical/Ortografico"), 
	PALAVRAS_IMPROPRIAS(2,"Palavras impróprias"),
	ANALISE_COM_IA(9,"Análise com IA");
	
	private long id;
	private String titulo;
	
	private TipoInconsistencia(long id, String titulo) {
		this.id = id;
		this.titulo = titulo;
	}
	
	public long getId() {
		return id;
	}

	public String getTitulo() {
		return titulo;
	}
}