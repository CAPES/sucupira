package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class DiscenteIntegracaoDto {
	private String id;
	private String pessoaId;
	private String nivelEnsinoId;
	private String programaId;
	private String instituicaoEnsinoId;
	private String dataIngresso;
	private SituacaoMatriculaIntegracaoDto situacaoMatricula;
	private String dataInicioVinculoDiscenteIes;
	
	public DiscenteIntegracaoDto() {}

	public DiscenteIntegracaoDto(String id) {
		super();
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

	public String getNivelEnsinoId() {
		return nivelEnsinoId;
	}

	public void setNivelEnsinoId(String nivelEnsinoId) {
		this.nivelEnsinoId = nivelEnsinoId;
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

	public String getDataIngresso() {
		return dataIngresso;
	}

	public void setDataIngresso(String dataIngresso) {
		this.dataIngresso = dataIngresso;
	}

	public SituacaoMatriculaIntegracaoDto getSituacaoMatricula() {
		return situacaoMatricula;
	}

	public void setSituacaoMatricula(SituacaoMatriculaIntegracaoDto situacaoMatricula) {
		this.situacaoMatricula = situacaoMatricula;
	}

	public String getDataInicioVinculoDiscenteIes() {
		return dataInicioVinculoDiscenteIes;
	}

	public void setDataInicioVinculoDiscenteIes(String dataInicioVinculoDiscenteIes) {
		this.dataInicioVinculoDiscenteIes = dataInicioVinculoDiscenteIes;
	}

	@Override
	public String toString() {
		return "DiscenteIntegracaoDto [id=" + id + ", pessoaId=" + pessoaId + ", nivelEnsinoId=" + nivelEnsinoId
				+ ", programaId=" + programaId + ", instituicaoEnsinoId=" + instituicaoEnsinoId + ", dataIngresso="
				+ dataIngresso + ", situacaoMatricula=" + situacaoMatricula + ", dataInicioVinculoDiscenteIes=" + dataInicioVinculoDiscenteIes + "]";
	}
	
}
