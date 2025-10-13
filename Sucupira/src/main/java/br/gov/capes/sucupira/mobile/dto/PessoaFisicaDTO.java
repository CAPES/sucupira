package br.gov.capes.sucupira.mobile.dto;

/**
 * Entidade responsável pela manipulação de dados referente a pessoa física
 * 
 * @author Thiago Adelino
 *
 */
public class PessoaFisicaDTO {
	
	/** Identificador da entidade */
	private long id;
	
	/** Indica o nome referente a pessoa física */
	private String nome;

	/** Indica o tipo de documento referente a pessoa física */
	private long tipoIdentificador;
	
	/** Indica o documento de pessoa física */
	private String dsIdentificadorRegistrado;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public long getTipoIdentificador() {
		return tipoIdentificador;
	}

	public void setTipoIdentificador(long tipoIdentificador) {
		this.tipoIdentificador = tipoIdentificador;
	}

	public String getDsIdentificadorRegistrado() {
		return dsIdentificadorRegistrado;
	}

	public void setDsIdentificadorRegistrado(String dsIdentificadorRegistrado) {
		this.dsIdentificadorRegistrado = dsIdentificadorRegistrado;
	}

}
