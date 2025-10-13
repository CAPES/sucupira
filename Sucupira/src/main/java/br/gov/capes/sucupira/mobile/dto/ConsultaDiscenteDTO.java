package br.gov.capes.sucupira.mobile.dto;

/**
 * Entidade responsável pela manipulação de dados referente a Consulta de Discentes
 * 
 * @author Thiago Adelino
 *
 */
public class ConsultaDiscenteDTO {
	
	/** Indica o ano da consulta */
	private Long ano;

	/** Indica o nome do Discente */
	private String nome;
	
	/** Identificador de programa pós-graduação */
	private Long idPrograma;
	
	/** Identificador da Instituição de Ensino */
	private Long idIes;
	
	public Long getAno() {
		return ano;
	}

	public void setAno(Long ano) {
		this.ano = ano;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(Long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public Long getIdIes() {
		return idIes;
	}

	public void setIdIes(Long idIes) {
		this.idIes = idIes;
	}


}
