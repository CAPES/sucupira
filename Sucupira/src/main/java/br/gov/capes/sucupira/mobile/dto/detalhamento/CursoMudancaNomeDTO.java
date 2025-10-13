package br.gov.capes.sucupira.mobile.dto.detalhamento;

import br.gov.capes.sucupira.curso.dominio.Curso;

public class CursoMudancaNomeDTO {

	private String nomeAtual;
	
	private String novoNome;
	
	private String grauAcademicoCurso;
	
	
	public void parseCursoDTO(Curso curso) {
		this.nomeAtual = curso.getNome();
		this.novoNome = curso.getNovoNome();
		this.grauAcademicoCurso = curso.getGrauAcademico().getDenominacao();
	}

	public String getNomeAtual() {
		return nomeAtual;
	}
	public void setNomeAtual(String nomeAtual) {
		this.nomeAtual = nomeAtual;
	}
	public String getNovoNome() {
		return novoNome;
	}
	public void setNovoNome(String novoNome) {
		this.novoNome = novoNome;
	}

	public String getGrauAcademicoCurso() {
		return grauAcademicoCurso;
	}

	public void setGrauAcademicoCurso(String grauAcademicoCurso) {
		this.grauAcademicoCurso = grauAcademicoCurso;
	}

}
