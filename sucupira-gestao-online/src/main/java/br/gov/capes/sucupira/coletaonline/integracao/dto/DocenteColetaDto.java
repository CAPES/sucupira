package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class DocenteColetaDto {
	private String id;
	private String pessoaId;
	private String vinculoProgramaIesId;
	private String tipoVinculoDocenteId;
	private String dataInicioVinculo;
	private String dataFimVinculo;
	private Integer cargaHoraria;

	public DocenteColetaDto() {
		super();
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

	public String getVinculoProgramaIesId() {
		return vinculoProgramaIesId;
	}

	public void setVinculoProgramaIesId(String vinculoProgramaIesId) {
		this.vinculoProgramaIesId = vinculoProgramaIesId;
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

	public Integer getCargaHoraria() {
		return cargaHoraria;
	}

	public void setCargaHoraria(Integer cargaHoraria) {
		this.cargaHoraria = cargaHoraria;
	}
	
}
