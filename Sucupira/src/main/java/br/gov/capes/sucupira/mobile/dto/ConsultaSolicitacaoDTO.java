package br.gov.capes.sucupira.mobile.dto;

import java.util.Date;

/**
 * Entidade responsável pela manipulação de dados referente a consulta de solicitação
 * 
 * @author Thiago Adelino
 *
 */
public class ConsultaSolicitacaoDTO {

	/** Indica o ano referente a solicitação */
	private Integer ano;
	
	/** Indica o número da solicitação */
	private long numero;
	
	/** Indica o identificador do tipo de solicitação */
	private long idTipoSol;
	
	/** Identificador de Instituição de Ensino */
	private long idIes;
	
	/** Identificador de programa de pós-graduação */
	private long idPrograma;
	
	/** Identificador do tipo de situação */
	private Integer idTipoSit;
	
	/** Identificador da área de avaliação */
	private long idArea;
	
	/** Indica a data de início da consulta */
	private Date inicio;
	
	/** Indica a data de fim da consulta */
	private Date fim;
	
	/** Indentificador da modalidade */
	private Long idModalidade;

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public long getIdTipoSol() {
		return idTipoSol;
	}

	public void setIdTipoSol(long idTipoSol) {
		this.idTipoSol = idTipoSol;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public Integer getIdTipoSit() {
		return idTipoSit;
	}

	public void setIdTipoSit(Integer idTipoSit) {
		this.idTipoSit = idTipoSit;
	}

	public long getIdArea() {
		return idArea;
	}

	public void setIdArea(long idArea) {
		this.idArea = idArea;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
	}

	public Long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(Long idModalidade) {
		this.idModalidade = idModalidade;
	}

}
