package br.gov.capes.sucupira.coletaonline.relatorios.util;

import java.util.Date;

public class AddBolsaDiscenteDto {
	
	/** Identificador da entidade */	
	private long id;	
	
	/** Identificador do Financiador */	
	private long idFinanciador;
	
	/** Indica o nome do Financiador */	
	private String nomeFinanciador;
	
	/** Identificador do Tipo de Documento */	
	private long idTipoDocumento;
	
	/** Indica o tipo de Documento */	
	private String tipoDocumento;
	
	/** Indica o número do Documento */	
	private String numeroDocumento;
	
	/** Identificador do Programa Capes */	
	private Long idProgramaCapes;
	
	/** Indica o nome do Programa Capes */	
	private String nmProgramaCapes;
	
	/** Indica a sigla do nome do Programa Capes */	
	private String sgProgramaCapes;
	
	/** Identificador da Instituição de Ensino */	
	private long idIes;
	
	/** Indica a sigla do nome de uma Instituição de Ensino */	
	private String sgIes;
	
	/** Indica o nome da Instituição de Ensino */	
	private String nmIes;
	
	/** Indica a situação do Discente */	
	private String situacao;
	
	/** Indica a data de início de vigência da bolsa */	
	private Date dataInicio;
	
	/** Indica a data de fim de vigência da bolsa */	
	private Date dataFim;	
	
	/** Indica o Discente */	
	private long idDiscente;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdFinanciador() {
		return idFinanciador;
	}

	public void setIdFinanciador(long idFinanciador) {
		this.idFinanciador = idFinanciador;
	}

	public String getNomeFinanciador() {
		return nomeFinanciador;
	}

	public void setNomeFinanciador(String nomeFinanciador) {
		this.nomeFinanciador = nomeFinanciador;
	}

	public long getIdTipoDocumento() {
		return idTipoDocumento;
	}

	public void setIdTipoDocumento(long idTipoDocumento) {
		this.idTipoDocumento = idTipoDocumento;
	}

	public String getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public String getNumeroDocumento() {
		return numeroDocumento;
	}

	public void setNumeroDocumento(String numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}

	public Long getIdProgramaCapes() {
		return idProgramaCapes;
	}

	public void setIdProgramaCapes(Long idProgramaCapes) {
		this.idProgramaCapes = idProgramaCapes;
	}

	public String getNmProgramaCapes() {
		return nmProgramaCapes;
	}

	public void setNmProgramaCapes(String nmProgramaCapes) {
		this.nmProgramaCapes = nmProgramaCapes;
	}

	public String getSgProgramaCapes() {
		return sgProgramaCapes;
	}

	public void setSgProgramaCapes(String sgProgramaCapes) {
		this.sgProgramaCapes = sgProgramaCapes;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public String getSgIes() {
		return sgIes;
	}

	public void setSgIes(String sgIes) {
		this.sgIes = sgIes;
	}

	public String getNmIes() {
		return nmIes;
	}

	public void setNmIes(String nmIes) {
		this.nmIes = nmIes;
	}

	public String getSituacao() {
		return situacao;
	}

	public void setSituacao(String situacao) {
		this.situacao = situacao;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}
	
	

}
