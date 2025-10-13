package br.gov.capes.sucupira.mobile.dto.detalhamento;

import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;

public class CursoPropostaProgramaDTO {

	private String nomeCurso;
	
	private String nivelCurso;
	
	private String situacaoCurso;
	
	private String historicoCapes;

	public void parseCursoDTO(PropostaCurso curso) {
		this.nomeCurso = curso.getNomeCurso();
		this.nivelCurso = curso.getGrauAcademico().getDenominacao();
		this.situacaoCurso = curso.getDenominacaoSituacao();
		this.historicoCapes = curso.getTipo().getDescricao();
	}
	
	public String getNomeCurso() {
		return nomeCurso;
	}


	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}


	public String getNivelCurso() {
		return nivelCurso;
	}


	public void setNivelCurso(String nivelCurso) {
		this.nivelCurso = nivelCurso;
	}


	public String getSituacaoCurso() {
		return situacaoCurso;
	}


	public void setSituacaoCurso(String situacaoCurso) {
		this.situacaoCurso = situacaoCurso;
	}


	public String getHistoricoCapes() {
		return historicoCapes;
	}


	public void setHistoricoCapes(String historicoCapes) {
		this.historicoCapes = historicoCapes;
	}
}
