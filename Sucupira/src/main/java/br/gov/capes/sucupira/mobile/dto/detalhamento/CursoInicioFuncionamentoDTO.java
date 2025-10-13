package br.gov.capes.sucupira.mobile.dto.detalhamento;

import java.util.Date;

import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;

public class CursoInicioFuncionamentoDTO {
	
	private Date dataInicioFuncionamento;
	
	private Date dataRecomendacao;
	
	private String nomeCurso;
	
	private String grauAcademicoCurso;

	public void parseCursoDTO(Curso curso) {
		this.dataInicioFuncionamento = CalendarUtil.setHoraMinutos(curso.getInicioFuncionamento(), "23:59");
		this.dataRecomendacao = curso.getDataRecomendacao();
		this.nomeCurso = curso.getNome();
		this.grauAcademicoCurso = curso.getGrauAcademico().getDenominacao();
	}
	
	public Date getDataInicioFuncionamento() {
		return dataInicioFuncionamento;
	}

	public void setDataInicioFuncionamento(Date dataInicioFuncionamento) {
		this.dataInicioFuncionamento = dataInicioFuncionamento;
	}

	public Date getDataRecomendacao() {
		return dataRecomendacao;
	}

	public void setDataRecomendacao(Date dataRecomendacao) {
		this.dataRecomendacao = dataRecomendacao;
	}

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public String getGrauAcademicoCurso() {
		return grauAcademicoCurso;
	}

	public void setGrauAcademicoCurso(String grauAcademicoCurso) {
		this.grauAcademicoCurso = grauAcademicoCurso;
	}

}
