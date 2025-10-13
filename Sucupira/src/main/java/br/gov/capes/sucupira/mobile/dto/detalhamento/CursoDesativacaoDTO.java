package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.Date;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;

public class CursoDesativacaoDTO {

	private Date dataInicio;
	
	private Date dataDesativacao;

	private String nomeCurso;
	
	private String grauAcademicoCurso;
	
	public void parseCursoDTO(Curso curso) {
		this.setDataInicio(CalendarUtil.setHoraMinutos(curso.getInicioFuncionamento(), "00:00"));
		this.setDataDesativacao(CalendarUtil.setHoraMinutos(curso.getDataDesativacao(), "00:00"));
		this.setGrauAcademicoCurso(curso.getGrauAcademico().getDenominacao());;
		this.setNomeCurso(curso.getNome());
	}
	
	public Date getDataInicio() {
		return dataInicio;
	}
	
	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}
	
	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public Date getDataDesativacao() {
		return dataDesativacao;
	}

	public void setDataDesativacao(Date dataDesativacao) {
		this.dataDesativacao = dataDesativacao;
	}

	public String getGrauAcademicoCurso() {
		return grauAcademicoCurso;
	}

	public void setGrauAcademicoCurso(String grauAcademicoCurso) {
		this.grauAcademicoCurso = grauAcademicoCurso;
	}

	
}
