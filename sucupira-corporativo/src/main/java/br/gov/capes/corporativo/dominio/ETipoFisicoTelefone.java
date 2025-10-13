package br.gov.capes.corporativo.dominio;

/**
 * Enum contendo todos os tipos físicos de telefone.
 */
public enum ETipoFisicoTelefone {

	FIXO('F', "Fixo"), 
	CELULAR('C', "Celular"), 
	FAX('X', "Fax");
	
	private final char codigo;
	
	private final String descricao;
	
	private ETipoFisicoTelefone(char codigo, String descricao){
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
