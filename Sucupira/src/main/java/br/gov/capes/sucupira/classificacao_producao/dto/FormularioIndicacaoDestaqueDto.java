package br.gov.capes.sucupira.classificacao_producao.dto;

import java.util.Date;

public class FormularioIndicacaoDestaqueDto {

	private String nome;
	
	private String autor;
	
	private String orientador;
	
	private Long subtipoProducaoId;
	
	private Long areaConcentracaoId;
	
	private Long linhaPesquisaId;
	
	private Long projetoPesquisaId;
	
	private Date inicioPeriodo;
	
	private Date fimPeriodo;

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getAutor() {
		return autor;
	}

	public void setAutor(String autor) {
		this.autor = autor;
	}

	public String getOrientador() {
		return orientador;
	}

	public void setOrientador(String orientador) {
		this.orientador = orientador;
	}

	public Long getSubtipoProducaoId() {
		return subtipoProducaoId;
	}

	public void setSubtipoProducaoId(Long subtipoProducaoId) {
		this.subtipoProducaoId = subtipoProducaoId;
	}

	public Long getAreaConcentracaoId() {
		return areaConcentracaoId;
	}

	public void setAreaConcentracaoId(Long areaConcentracaoId) {
		this.areaConcentracaoId = areaConcentracaoId;
	}

	public Long getLinhaPesquisaId() {
		return linhaPesquisaId;
	}

	public void setLinhaPesquisaId(Long linhaPesquisaId) {
		this.linhaPesquisaId = linhaPesquisaId;
	}

	public Long getProjetoPesquisaId() {
		return projetoPesquisaId;
	}

	public void setProjetoPesquisaId(Long projetoPesquisaId) {
		this.projetoPesquisaId = projetoPesquisaId;
	}

	public Date getInicioPeriodo() {
		return inicioPeriodo;
	}

	public void setInicioPeriodo(Date inicioPeriodo) {
		this.inicioPeriodo = inicioPeriodo;
	}

	public Date getFimPeriodo() {
		return fimPeriodo;
	}

	public void setFimPeriodo(Date fimPeriodo) {
		this.fimPeriodo = fimPeriodo;
	}
	
	
}
