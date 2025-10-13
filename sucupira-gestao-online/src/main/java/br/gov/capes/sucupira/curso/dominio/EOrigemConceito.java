package br.gov.capes.sucupira.curso.dominio;

/**
 * Enum contendo as possibilidades de Oridem do Conceito
 * @author Jusabe Samuel
 */
public enum EOrigemConceito {

	SEM_PROPOSTA("SEM PROPOSTA"),
	COM_PROPOSTA("COM PROPOSTA"),
	AVALIACAO("AVALIACAO"),
	FUSAO_DE_PROGRAMAS("FUSAO"),
	NOVO_PROGRAMA("NOVO PROGRAMA");
	
	private final String descricao;
	
	private EOrigemConceito(String descricao){
		this.descricao = descricao;
	}
	
	public String getDescricao(){
		return this.descricao;
	}
	
}
