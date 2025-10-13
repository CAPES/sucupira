package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class SituacaoMatriculaIntegracaoDto {
	private String id;
	private String tipoSituacaoMatricula;
	private String dataSituacaoMatricula;
	
	public SituacaoMatriculaIntegracaoDto() {}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTipoSituacaoMatricula() {
		return tipoSituacaoMatricula;
	}

	public void setTipoSituacaoMatricula(String tipoSituacaoMatricula) {
		this.tipoSituacaoMatricula = tipoSituacaoMatricula;
	}

	public String getDataSituacaoMatricula() {
		return dataSituacaoMatricula;
	}

	public void setDataSituacaoMatricula(String dataSituacaoMatricula) {
		this.dataSituacaoMatricula = dataSituacaoMatricula;
	}

	@Override
	public String toString() {
		return "SituacaoMatriculaIntegracaoDto [id=" + id + ", tipoSituacaoMatricula=" + tipoSituacaoMatricula
				+ ", dataSituacaoMatricula=" + dataSituacaoMatricula + "]";
	}
	
}
