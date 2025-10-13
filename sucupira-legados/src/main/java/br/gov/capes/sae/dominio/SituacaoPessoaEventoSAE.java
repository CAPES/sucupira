package br.gov.capes.sae.dominio;

import java.io.Serializable;

/**
 * Entidade que representa a situação de uma pessoa no evento SAE
 *
 * @author Thalisson Muriel
 *
 */

/*@Table(name="situacao_pessoa_evento",schema="sae")*/
public class SituacaoPessoaEventoSAE implements Serializable{
	
	public static final long CANCELADO = 3;
	
	/** Identificador da entidade */
	/*@Column(name="id_situacao_pessoa_evento")*/
	private long id;
	
	/** Indica a descrição da situação */
	/*@Column(name="ds_situacao_pessoa_evento")*/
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