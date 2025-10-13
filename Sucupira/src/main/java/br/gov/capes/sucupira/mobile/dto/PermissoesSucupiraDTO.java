package br.gov.capes.sucupira.mobile.dto;

public class PermissoesSucupiraDTO {

	private CoordenacaoAreaDTO coordenacaoAreaDto;
	
	private boolean coordenadorArea;
	
	private ProReitorUserDTO proReitorDto;
	
	private boolean proReitor;
	
	public PermissoesSucupiraDTO(){
		
	}
	
	public PermissoesSucupiraDTO(CoordenacaoAreaDTO coordenacaoAreaDto, boolean coordenadorArea,
			ProReitorUserDTO proReitorDto, boolean proReitor) {
		super();
		this.coordenacaoAreaDto = coordenacaoAreaDto;
		this.coordenadorArea = coordenadorArea;
		this.proReitorDto = proReitorDto;
		this.proReitor = proReitor;
	}


	public boolean isCoordenadorArea() {
		return coordenadorArea;
	}

	public void setCoordenadorArea(boolean coordenadorArea) {
		this.coordenadorArea = coordenadorArea;
	}

	public boolean isProReitor() {
		return proReitor;
	}

	public void setProReitor(boolean proReitor) {
		this.proReitor = proReitor;
	}

	public CoordenacaoAreaDTO getCoordenacaoAreaDto() {
		return coordenacaoAreaDto;
	}

	public void setCoordenacaoAreaDto(CoordenacaoAreaDTO coordenacaoAreaDto) {
		this.coordenacaoAreaDto = coordenacaoAreaDto;
	}

	public ProReitorUserDTO getProReitorDto() {
		return proReitorDto;
	}

	public void setProReitorDto(ProReitorUserDTO proReitorDto) {
		this.proReitorDto = proReitorDto;
	}

}
