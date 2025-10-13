package br.gov.capes.sucupira.coletaonline.producao.seletores.dominio;

public enum EOperadorComparacao {
	IGUAL("Igual a","="), MAIOR("Maior que",">"), MENOR("Menor que","<"), DIFERENTE("Diferente de","<>"),
	MENOR_IGUAL("Menor ou Igual a","<="), MAIOR_IGUAL("Maior ou Igual a",">="), SIMILAR("Similar a","LIKE");
	
	private final String titulo;
	private final String valor;
	
	private EOperadorComparacao(String titulo,String valor) {
		this.titulo = titulo;
		this.valor = valor;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getValor() {
		return valor;
	}
	
	@Override
	public String toString() {
		return titulo+" ("+valor+")";
	}
}
