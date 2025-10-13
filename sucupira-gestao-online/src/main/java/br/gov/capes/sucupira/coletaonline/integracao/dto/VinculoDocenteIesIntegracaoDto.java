package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class VinculoDocenteIesIntegracaoDto {
	private String id;
	private String tipoVinculoDocenteIesId;
	private String instituicaoEnsinoId;
	private String dataInicio;
	private String dataFim;
	private String cargaHoraria;
	
	public VinculoDocenteIesIntegracaoDto() {}
	
	public VinculoDocenteIesIntegracaoDto(String id) {
		this.id = id;
	}
	
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}

	public String getTipoVinculoDocenteIesId() {
		return tipoVinculoDocenteIesId;
	}

	public void setTipoVinculoDocenteIesId(String tipoVinculoDocenteIesId) {
		this.tipoVinculoDocenteIesId = tipoVinculoDocenteIesId;
	}

	public String getInstituicaoEnsinoId() {
		return instituicaoEnsinoId;
	}

	public void setInstituicaoEnsinoId(String instituicaoEnsinoId) {
		this.instituicaoEnsinoId = instituicaoEnsinoId;
	}

	public String getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(String dataInicio) {
		this.dataInicio = dataInicio;
	}

	public String getDataFim() {
		return dataFim;
	}

	public void setDataFim(String dataFim) {
		this.dataFim = dataFim;
	}

	public String getCargaHoraria() {
		return cargaHoraria;
	}

	public void setCargaHoraria(String cargaHoraria) {
		this.cargaHoraria = cargaHoraria;
	}

	@Override
	public String toString() {
		return "VinculoDocenteIesIntegracaoDto [id=" + id + ", tipoVinculoDocenteIesId=" + tipoVinculoDocenteIesId
				+ ", instituicaoEnsinoId=" + instituicaoEnsinoId + ", dataInicio=" + dataInicio + ", dataFim=" + dataFim
				+ ", cargaHoraria=" + cargaHoraria + "]";
	}
	
}
