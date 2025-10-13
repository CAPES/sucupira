package br.gov.capes.corporativo.dominio;

/**
 * Enum contendo os tipos de finalidade principal
 */
public enum EPrincipalFinalidade {

	SIM('S', "Sim"), 
	NAO('N', "Não");
	
	private final char codigo;
	
	private final String descricao;
	
	private EPrincipalFinalidade(char codigo, String descricao){
		this.codigo = codigo;
		this.descricao = descricao;
	}
	
	public char getCodigo() {
		return codigo;
	}

	public String getDescricao() {
		return descricao;
	}
	
}
