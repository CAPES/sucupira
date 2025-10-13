package br.gov.capes.sae.dominio;

import java.io.Serializable;

/**
 * Entidade que representa a situação do pagamento em uma SAE
 * (Sistema de Auxílio Educacional)
 * 
 * @author Taeko Elias
 *
 */

/*@Table(name="situacao_pagamento", schema="sae")*/
public class SituacaoPagamentoSAE implements Serializable{

	public static final long PENDENTE = 5;
	public static final long CANCELADA = 6;
	public static final long DEVOLVIDO = 7;
	public static final long SUPLENTE = 16;
	public static final long NAO_INDICADO = 17;
	
	/** Identificador da entidade */
	/*@Column(name="id_situacao_pagamento")*/
	private long id;
	
	/** Indica a descrição sobre a situação */
	/*@Column(name="ds_situacao_pagamento")*/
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