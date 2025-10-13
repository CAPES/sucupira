package br.gov.capes.sae.dominio;

import java.io.Serializable;

/**
 * Entidade que representa a situação em um evento SAE
 *  
 * @author Taeko Elias
 *
 */
/*@Table(name="situacao_evento",schema="sae")*/
public class SituacaoEventoSAE implements Serializable{

	public static final long CANCELADO = 5;
	
	/** Identificador da entidade */
	/*@Column(name="id_situacao_evento")*/
	private long id;
	
	/** Indica a descriação da situação */
	/*@Column(name="ds_situacao_evento")*/
	private String descricao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	
}