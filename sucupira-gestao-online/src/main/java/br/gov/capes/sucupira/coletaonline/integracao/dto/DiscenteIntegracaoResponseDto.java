package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class DiscenteIntegracaoResponseDto {
	private String id;
	private String cursoId;
	private String situacaoMatriculaId;
	private String vinculoDiscenteIesId;
	
	public DiscenteIntegracaoResponseDto() {
		super();
	}

	public DiscenteIntegracaoResponseDto(String id, String cursoId, String situacaoMatriculaId,
			String vinculoDiscenteIesId) {
		super();
		this.id = id;
		this.cursoId = cursoId;
		this.situacaoMatriculaId = situacaoMatriculaId;
		this.vinculoDiscenteIesId = vinculoDiscenteIesId;
	}
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getCursoId() {
		return cursoId;
	}
	public void setCursoId(String cursoId) {
		this.cursoId = cursoId;
	}
	public String getSituacaoMatriculaId() {
		return situacaoMatriculaId;
	}
	public void setSituacaoMatriculaId(String situacaoMatriculaId) {
		this.situacaoMatriculaId = situacaoMatriculaId;
	}
	public String getVinculoDiscenteIesId() {
		return vinculoDiscenteIesId;
	}
	public void setVinculoDiscenteIesId(String vinculoDiscenteIesId) {
		this.vinculoDiscenteIesId = vinculoDiscenteIesId;
	}
	
}
