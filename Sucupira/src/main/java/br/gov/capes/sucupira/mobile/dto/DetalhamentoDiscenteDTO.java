package br.gov.capes.sucupira.mobile.dto;

import java.util.Date;
import java.util.List;

public class DetalhamentoDiscenteDTO {

	private long idDiscente;
	
	private String nomeDiscente;
	
	private String nomeIes;
	
	private String nomePrograma;
	
	private List<String> abreviaturas;
	
	private String nacionalidade;
	
	//Dados Institucionais
	private String nomeCurso;
	
	private long idNivel;
	private String nomeNivel;
	
	private long idSituacao;
	private String nomeSituacao;
	
	private Date dataMatricula;
	
	//Orientacao
	private String nomeOrientador;
	
	private String nomeCategoriaOrientador;
	
	private Date dataInicioOrientacao;
	
	private Date dataFimOrientacao;
	
	private boolean principal;

	public long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}

	public String getNomeIes() {
		return nomeIes;
	}

	public void setNomeIes(String nomeIes) {
		this.nomeIes = nomeIes;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public List<String> getAbreviaturas() {
		return abreviaturas;
	}

	public void setAbreviaturas(List<String> abreviaturas) {
		this.abreviaturas = abreviaturas;
	}

	public String getNacionalidade() {
		return nacionalidade;
	}

	public void setNacionalidade(String nacionalidade) {
		this.nacionalidade = nacionalidade;
	}

	public String getNomeCurso() {
		return nomeCurso;
	}

	public void setNomeCurso(String nomeCurso) {
		this.nomeCurso = nomeCurso;
	}

	public long getIdNivel() {
		return idNivel;
	}

	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}

	public String getNomeNivel() {
		return nomeNivel;
	}

	public void setNomeNivel(String nomeNivel) {
		this.nomeNivel = nomeNivel;
	}

	public long getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(long idSituacao) {
		this.idSituacao = idSituacao;
	}

	public String getNomeSituacao() {
		return nomeSituacao;
	}

	public void setNomeSituacao(String nomeSituacao) {
		this.nomeSituacao = nomeSituacao;
	}

	public Date getDataMatricula() {
		return dataMatricula;
	}

	public void setDataMatricula(Date dataMatricula) {
		this.dataMatricula = dataMatricula;
	}

	public String getNomeOrientador() {
		return nomeOrientador;
	}

	public void setNomeOrientador(String nomeOrientador) {
		this.nomeOrientador = nomeOrientador;
	}

	public String getNomeCategoriaOrientador() {
		return nomeCategoriaOrientador;
	}

	public void setNomeCategoriaOrientador(String nomeCategoriaOrientador) {
		this.nomeCategoriaOrientador = nomeCategoriaOrientador;
	}

	public Date getDataInicioOrientacao() {
		return dataInicioOrientacao;
	}

	public void setDataInicioOrientacao(Date dataInicioOrientacao) {
		this.dataInicioOrientacao = dataInicioOrientacao;
	}

	public Date getDataFimOrientacao() {
		return dataFimOrientacao;
	}

	public void setDataFimOrientacao(Date dataFimOrientacao) {
		this.dataFimOrientacao = dataFimOrientacao;
	}

	public boolean isPrincipal() {
		return principal;
	}

	public void setPrincipal(boolean principal) {
		this.principal = principal;
	}
}
