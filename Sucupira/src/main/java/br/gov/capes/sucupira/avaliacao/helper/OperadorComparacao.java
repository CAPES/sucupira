package br.gov.capes.sucupira.avaliacao.helper;

public enum OperadorComparacao {
	
	IGUAL("Igual a","="), MAIOR("Maior que",">"), MENOR("Menor que","<"), DIFERENTE("Diferente de","<>"),
	MENOR_IGUAL("Menor ou Igual a","<="), MAIOR_IGUAL("Maior ou Igual a",">=");
	
	private final String titulo;
	private final String valor;
	
	private OperadorComparacao(String titulo,String valor) {
		this.titulo = titulo;
		this.valor = valor;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getValor() {
		return valor;
	}
	
	public static OperadorComparacao getOperacaoOposta(OperadorComparacao operacao){
		if (operacao.equals(IGUAL))
			return DIFERENTE;
		else if (operacao.equals(MAIOR))
			return MENOR_IGUAL;
		else if (operacao.equals(MENOR))
			return MAIOR_IGUAL;
		else if (operacao.equals(DIFERENTE))
			return IGUAL;
		else if (operacao.equals(MENOR_IGUAL))
			return MAIOR;
		else if (operacao.equals(MAIOR_IGUAL))
			return MENOR;
		
		return null;
	}

}
