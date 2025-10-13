package br.gov.capes.sucupira.mobile.dto;

import br.gov.capes.corporativo.dominio.AreaAvaliacao;

public class AreaAvaliacaoDTO {

	private Long id;
	
	private String nome;
	public AreaAvaliacaoDTO(){
		
	}
	
	public AreaAvaliacaoDTO(AreaAvaliacao areaAvaliacao){
		this.id = areaAvaliacao.getId();
		this.nome = areaAvaliacao.getNome();		
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
}
