package br.gov.capes.sucupira.mobile.dto;

import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;

/**
 * Entidade responsável pela manipulação de dados de Docente no mobile do Sucupira
 * 
 * @author Thiago Adelino
 *
 */
public class DocenteDTO {
	
	/** Identificador da entidade */
	private Long idDocente;
	
	/** Indica o nome do Docente */
	private String nomeDocente;

	/** Indica a categoria do docente. */
	private String nomeCategoriaDocente;
	
	public Long getIdDocente() {
		return idDocente;
	}

	public void setIdDocente(Long idDocente) {
		this.idDocente = idDocente;
	}

	public String getNomeDocente() {
		return nomeDocente;
	}

	public void setNomeDocente(String nomeDocente) {
		this.nomeDocente = nomeDocente;
	}

	/**
	 * Método responsável pela conversão de dados de Docente 
	 * 
	 * @param docente
	 */
	public void parseDocenteToDTO(DocenteRelacionamentoCategoria docente){
		
		setIdDocente(docente.getDocente().getId());
		setNomeDocente(docente.getDocente().getNome());
		setNomeCategoriaDocente(docente.getCategoriaDocente().getDenominacao());
	}

	public String getNomeCategoriaDocente() {
		return nomeCategoriaDocente;
	}

	public void setNomeCategoriaDocente(String nomeCategoriaDocente) {
		this.nomeCategoriaDocente = nomeCategoriaDocente;
	}

}
