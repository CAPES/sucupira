package br.gov.capes.sucupira.gestaoppg.dominio;

import java.io.Serializable;

/**
 * Classe que indica a finalidade do tipo da situação
 * 
 * @author Igor Linnik
 *
 */
public enum TipoSituacaoFinalidade implements Serializable{

	AMBOS("A"), PROGRAMA("P"), CURSO ("C");

	private String id;

	TipoSituacaoFinalidade(String id) { 
		this.id = id; 
	}    

	public String getValor (){ 
		return id; 
	}


}