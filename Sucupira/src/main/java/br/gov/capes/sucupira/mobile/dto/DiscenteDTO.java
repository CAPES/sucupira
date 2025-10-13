package br.gov.capes.sucupira.mobile.dto;

import br.gov.capes.sucupira.coletaonline.dominio.Discente;

/**
 * Entidade responsável pela manipulação de dados referente a Discente no mobile Sucupira
 * 
 * @author Thiago Adelino
 *
 */
public class DiscenteDTO {

	/** Identificador da entidade */
	private Long idDiscente;
	
	/** Indica o nome de Discente */
	private String nomeDiscente;

	/** Situação Atual do Discente */
	private String nomeSituacaoDiscente;
	
	public Long getIdDiscente() {
		return idDiscente;
	}

	public void setIdDiscente(Long idDiscente) {
		this.idDiscente = idDiscente;
	}

	public String getNomeDiscente() {
		return nomeDiscente;
	}

	public void setNomeDiscente(String nomeDiscente) {
		this.nomeDiscente = nomeDiscente;
	}
	
	/**
	 * Método responsável pela conversão de dados referente a Discente
	 * 
	 * @param discente
	 */
	public void parseDiscenteToDTO(Discente discente){
		
		setIdDiscente(discente.getId());
		setNomeDiscente(discente.getPessoa().getNmPessoa());
		
		if(discente.getSituacaoAtual()!=null){
			setNomeSituacaoDiscente(discente.getSituacaoAtual().getDiscenteSituacao().getDenominacao());
		}else{
			setNomeSituacaoDiscente("");
		}
	}

	public String getNomeSituacaoDiscente() {
		return nomeSituacaoDiscente;
	}

	public void setNomeSituacaoDiscente(String nomeSituacaoDiscente) {
		this.nomeSituacaoDiscente = nomeSituacaoDiscente;
	}
}
