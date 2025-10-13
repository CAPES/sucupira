package br.gov.capes.davi.dto;

public class ModeloTipoAnaliseDTO {

	private long modeloAnaliseId;
	private long tipoAnaliseId;
	private boolean padrao;
	
	public long getModeloAnaliseId() {
		return modeloAnaliseId;
	}
	public void setModeloAnaliseId(long modeloAnaliseId) {
		this.modeloAnaliseId = modeloAnaliseId;
	}
	public long getTipoAnaliseId() {
		return tipoAnaliseId;
	}
	public void setTipoAnaliseId(long tipoAnaliseId) {
		this.tipoAnaliseId = tipoAnaliseId;
	}
	public boolean isPadrao() {
		return padrao;
	}
	public void setPadrao(boolean padrao) {
		this.padrao = padrao;
	}
	
}
