package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

import java.io.Serializable;

public class DisciplinaDocentePCIDTO implements Serializable{
	
	private String periodoAno;
	
	private String disciplina;
	
	private String docente;
	
	private String curso;

	public String getPeriodoAno() {
		return periodoAno;
	}

	public void setPeriodoAno(String periodoAno) {
		this.periodoAno = periodoAno;
	}

	public String getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(String disciplina) {
		this.disciplina = disciplina;
	}

	public String getDocente() {
		return docente;
	}

	public void setDocente(String docente) {
		this.docente = docente;
	}

	public String getCurso() {
		return curso;
	}

	public void setCurso(String curso) {
		this.curso = curso;
	}
	
	

}
