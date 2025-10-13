package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

public class TagDto implements Comparable<TagDto>{

	private String value;

	public TagDto() {
		
	}
	
	public TagDto(String value) {
		super();
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public int compareTo(TagDto o) {
		return this.value.compareTo(o.getValue());
	}
}
