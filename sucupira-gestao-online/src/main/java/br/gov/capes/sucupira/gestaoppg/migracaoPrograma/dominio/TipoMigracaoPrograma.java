package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio;

import br.gov.capes.arq.util.EnumPersistentValue;

public enum TipoMigracaoPrograma {

	DESMEMBRAMENTO(1,"Desmembramento de Cursos"),FUSAO(2,"Fusão de Programas"),NOVO_PROGRAMA(3,"Novo Programa");
	
	private int id;
	
	private String titulo;
	
	private TipoMigracaoPrograma(int id, String titulo) {
		this.id = id;
		this.titulo = titulo;
	}
	
	@EnumPersistentValue
	public int getId() {
		return id;
	}
	
	public String getTitulo() {
		return titulo;
	}
	
	@Override
	public String toString() {
		return this.titulo;
	}
}
