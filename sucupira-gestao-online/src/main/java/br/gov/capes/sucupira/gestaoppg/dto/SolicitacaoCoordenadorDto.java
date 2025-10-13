package br.gov.capes.sucupira.gestaoppg.dto;

import java.util.Date;

public class SolicitacaoCoordenadorDto {
	
	private long id;
	
	private Date dataSolicitacao;
	
	private long tipoSolicitacao;
	
	private long situacao;

	private int anoSituacao;
	
	private long idAreaAntiga;
	
	private long idModalidadeAntiga;
	
	private String nomeProgramaCursoAntigo;
	
	private int tipoEntidade;
	
	private long idEntidade;
	
	private Date dataInicioCursoAntiga;
	
	private Date dataInicioCursoOrigem;
	
	private long idCursoAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Date getDataSolicitacao() {
		return dataSolicitacao;
	}

	public void setDataSolicitacao(Date dataSolicitacao) {
		this.dataSolicitacao = dataSolicitacao;
	}

	public long getTipoSolicitacao() {
		return tipoSolicitacao;
	}

	public void setTipoSolicitacao(long tipoSolicitacao) {
		this.tipoSolicitacao = tipoSolicitacao;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}

	public long getIdAreaAntiga() {
		return idAreaAntiga;
	}

	public void setIdAreaAntiga(long idAreaAntiga) {
		this.idAreaAntiga = idAreaAntiga;
	}

	public long getIdModalidadeAntiga() {
		return idModalidadeAntiga;
	}

	public void setIdModalidadeAntiga(long idModalidadeAntiga) {
		this.idModalidadeAntiga = idModalidadeAntiga;
	}

	public int getTipoEntidade() {
		return tipoEntidade;
	}

	public void setTipoEntidade(int tipoEntidade) {
		this.tipoEntidade = tipoEntidade;
	}

	public long getIdEntidade() {
		return idEntidade;
	}

	public void setIdEntidade(long idEntidade) {
		this.idEntidade = idEntidade;
	}

	public int getAnoSituacao() {
		return anoSituacao;
	}

	public void setAnoSituacao(int anoSituacao) {
		this.anoSituacao = anoSituacao;
	}

	public String getNomeProgramaCursoAntigo() {
		return nomeProgramaCursoAntigo;
	}

	public void setNomeProgramaCursoAntigo(String nomeProgramaCursoAntigo) {
		this.nomeProgramaCursoAntigo = nomeProgramaCursoAntigo;
	}

	public Date getDataInicioCursoAntiga() {
		return dataInicioCursoAntiga;
	}

	public void setDataInicioCursoAntiga(Date dataInicioCursoAntiga) {
		this.dataInicioCursoAntiga = dataInicioCursoAntiga;
	}

	public Date getDataInicioCursoOrigem() {
		return dataInicioCursoOrigem;
	}

	public void setDataInicioCursoOrigem(Date dataInicioCursoOrigem) {
		this.dataInicioCursoOrigem = dataInicioCursoOrigem;
	}

	public long getIdCursoAlteracao() {
		return idCursoAlteracao;
	}

	public void setIdCursoAlteracao(long idCursoAlteracao) {
		this.idCursoAlteracao = idCursoAlteracao;
	}
	
}
