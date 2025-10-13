package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class DocenteIntegracaoResponseDto {
	private String id;
	private String vinculoPpgIesId;
	private String vinculoDocenteId;
	private String vinculoDocenteIesId;
	
	public DocenteIntegracaoResponseDto() {
		super();
	}

	public DocenteIntegracaoResponseDto(String id, String vinculoPpgIesId, String vinculoDocenteId,
			String vinculoDocenteIesId) {
		super();
		this.id = id;
		this.vinculoPpgIesId = vinculoPpgIesId;
		this.vinculoDocenteId = vinculoDocenteId;
		this.vinculoDocenteIesId = vinculoDocenteIesId;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getVinculoPpgIesId() {
		return vinculoPpgIesId;
	}

	public void setVinculoPpgIesId(String vinculoPpgIesId) {
		this.vinculoPpgIesId = vinculoPpgIesId;
	}

	public String getVinculoDocenteId() {
		return vinculoDocenteId;
	}

	public void setVinculoDocenteId(String vinculoDocenteId) {
		this.vinculoDocenteId = vinculoDocenteId;
	}

	public String getVinculoDocenteIesId() {
		return vinculoDocenteIesId;
	}

	public void setVinculoDocenteIesId(String vinculoDocenteIesId) {
		this.vinculoDocenteIesId = vinculoDocenteIesId;
	}
	
}
