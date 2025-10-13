package br.gov.capes.davi.dto;

public class SolicitacaoTipoAnaliseDTO {
	
	private long modeloTipoAnaliseId;
	private long tipoAnaliseId;
	
	public SolicitacaoTipoAnaliseDTO() { }

	public SolicitacaoTipoAnaliseDTO(long tipoAnaliseId) {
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