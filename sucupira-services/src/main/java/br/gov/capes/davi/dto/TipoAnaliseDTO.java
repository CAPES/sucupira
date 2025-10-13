package br.gov.capes.davi.dto;

public class TipoAnaliseDTO {
	
	private long modeloTipoAnaliseId;
	private long tipoAnaliseId;

	public TipoAnaliseDTO() { }

	public TipoAnaliseDTO(long tipoAnaliseId) {
		super();
		this.tipoAnaliseId = tipoAnaliseId;
	}

	public long getModeloTipoAnaliseId() {
		return modeloTipoAnaliseId;
	}

	public void setModeloTipoAnaliseId(long modeloTipoAnaliseId) {
		this.modeloTipoAnaliseId = modeloTipoAnaliseId;
	}

	public long getTipoAnaliseId() {
		return tipoAnaliseId;
	}

	public void setTipoAnaliseId(long tipoAnaliseId) {
		this.tipoAnaliseId = tipoAnaliseId;
	}
	
}