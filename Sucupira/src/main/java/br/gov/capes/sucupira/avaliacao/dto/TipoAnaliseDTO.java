package br.gov.capes.sucupira.avaliacao.dto;

public class TipoAnaliseDTO {
	
	private int modeloTipoAnaliseId;
	private int tipoAnaliseId;

	public TipoAnaliseDTO() { }
	
	public TipoAnaliseDTO(int tipoAnaliseId) {
		this.tipoAnaliseId = tipoAnaliseId;
	}
	
	public int getModeloTipoAnaliseId() {
		return modeloTipoAnaliseId;
	}
	
	public void setModeloTipoAnaliseId(int modeloTipoAnaliseId) {
		this.modeloTipoAnaliseId = modeloTipoAnaliseId;
	}

	public int getTipoAnaliseId() {
		return tipoAnaliseId;
	}

	public void setTipoAnaliseId(int tipoAnaliseId) {
		this.tipoAnaliseId = tipoAnaliseId;
	}
	
}