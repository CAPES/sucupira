package br.gov.capes.sucupira.mobile.dto;

import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

public class PropostaProgramaDTO {

	private Long id;
	
	private String justificativa;
	
	public PropostaProgramaDTO(){
		
	}
	
	public PropostaProgramaDTO(PropostaPrograma proposta){
		this.id = proposta.getId();
		this.justificativa = proposta.getJustificativa();
	}
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
}