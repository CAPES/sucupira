package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class DocenteIntegracaoDto {
	private String id;
	private String pessoaId;
	private String programaId;
	private String instituicaoEnsinoId;
	private String tipoVinculoDocenteId;
	private String dataInicioVinculo;
	private String dataFimVinculo;
	private VinculoDocenteIesIntegracaoDto vinculoDocenteIes;

	public DocenteIntegracaoDto() {}
	
	public DocenteIntegracaoDto(String id) {
		this.id = id;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPessoaId() {
		return pessoaId;
	}

	public void setPessoaId(String pessoaId) {
		this.pessoaId = pessoaId;
	}

	public String getProgramaId() {
		return programaId;
	}

	public void setProgramaId(String programaId) {
		this.programaId = programaId;
	}

	public String getInstituicaoEnsinoId() {
		return instituicaoEnsinoId;
	}

	public void setInstituicaoEnsinoId(String instituicaoEnsinoId) {
		this.instituicaoEnsinoId = instituicaoEnsinoId;
	}

	public String getTipoVinculoDocenteId() {
		return tipoVinculoDocenteId;
	}

	public void setTipoVinculoDocenteId(String tipoVinculoDocenteId) {
		this.tipoVinculoDocenteId = tipoVinculoDocenteId;
	}

	public String getDataInicioVinculo() {
		return dataInicioVinculo;
	}

	public void setDataInicioVinculo(String dataInicioVinculo) {
		this.dataInicioVinculo = dataInicioVinculo;
	}

	public String getDataFimVinculo() {
		return dataFimVinculo;
	}

	public void setDataFimVinculo(String dataFimVinculo) {
		this.dataFimVinculo = dataFimVinculo;
	}

	public VinculoDocenteIesIntegracaoDto getVinculoDocenteIes() {
		return vinculoDocenteIes;
	}

	public void setVinculoDocenteIes(VinculoDocenteIesIntegracaoDto vinculoDocenteIes) {
		this.vinculoDocenteIes = vinculoDocenteIes;
	}

	@Override
	public String toString() {
		return "DocenteIntegracaoDto [id=" + id + ", pessoaId=" + pessoaId + ", programaId=" + programaId
				+ ", instituicaoEnsinoId=" + instituicaoEnsinoId + ", tipoVinculoDocenteId=" + tipoVinculoDocenteId
				+ ", dataInicioVinculo=" + dataInicioVinculo + ", dataFimVinculo=" + dataFimVinculo
				+ ", vinculoDocenteIes=" + vinculoDocenteIes + "]";
	}
	
}
