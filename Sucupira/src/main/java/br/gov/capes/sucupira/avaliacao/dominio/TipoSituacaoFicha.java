package br.gov.capes.sucupira.avaliacao.dominio;

import java.io.Serializable;

/**
 * Indica os tipos de situações da ficha
 * 
 * @author Thalisson Muriel
 *
 */
public class TipoSituacaoFicha implements Serializable{
	
	/** Indica que a situação está como cadastrada */
	public final static long CADASTRADA = 1;
	
	/** Indica que a situação está como homologada */
	public final static long HOMOLOGADA = 2;
	
	/** Indica que a situação está como recusada */
	public final static long RECUSADA = 3;
	
	/** Indica que os pesos de ficha foram chancelados */
	public final static long CHANCELADA_PESOS = 4;
	
	/** Indica os tipos de situação */
	private long tipo;
	
	public TipoSituacaoFicha(long tipo){
		this.tipo = tipo;
	}
	
	/**
	 * Retorna a Descrição da ficha
	 * 
	 * @return
	 */
	public String getDescricao(){
		if(tipo == CADASTRADA)
			return "Cadastrada";
		else if(tipo == HOMOLOGADA)
			return "Homologada";
		else if(tipo == RECUSADA)
			return "Recusada";
		else if(tipo == CHANCELADA_PESOS)
			return "Chancelada Pesos";
		else
			return "";
	}
	
	public boolean isCadastrada(){
		return tipo == CADASTRADA;
	}
	
	public boolean isHomologada(){
		return tipo == HOMOLOGADA;
	}
	
	public boolean isRecusada(){
		return tipo == RECUSADA;
	}
	
	public boolean isChanceladaPesos(){
		return tipo == CHANCELADA_PESOS;
	}

	public long getId() {
		return tipo;
	}

	public void setId(long id) {
		this.tipo = id;
	}

}