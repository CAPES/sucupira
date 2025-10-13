package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.Date;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;

public class CursoMudancaDataInicioDTO {

	private String nomeCurso;
	
	private String grauAcademicoCurso;
	
	private Date dataInicioAtual;
	
	private Date novaDataInicio;

	public void parseCursoDTO(Curso curso) {
		this.nomeCurso = curso.getNome();
		this.grauAcademicoCurso = curso.getGrauAcademico().getDenominacao();
		this.dataInicioAtual = CalendarUtil.setHoraMinutos(curso.getInicioFuncionamento(), "23:59");
		this.novaDataInicio = CalendarUtil.setHoraMinutos(curso.getNovaDataInicioFuncionamento(), "23:59");
	}

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public Date getDataInicioAtual() {
		return dataInicioAtual;
	}

	public void setDataInicioAtual(Date dataInicioAtual) {
		this.dataInicioAtual = dataInicioAtual;
	}

	public Date getNovaDataInicio() {
		return novaDataInicio;
	}

	public void setNovaDataInicio(Date novaDataInicio) {
		this.novaDataInicio = novaDataInicio;
	}

	public String getGrauAcademicoCurso() {
		return grauAcademicoCurso;
	}

	public void setGrauAcademicoCurso(String grauAcademicoCurso) {
		this.grauAcademicoCurso = grauAcademicoCurso;
	}

	
}
