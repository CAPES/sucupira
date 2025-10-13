package br.gov.capes.sucupira.gestaoppg.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Indica o tipo de programa
 * 
 * @author Thalisson Muriel
 *
 */
public class TipoPrograma {
	
	/** Constante que indica que o tipo do programa é Regular. */
	public final static String REGULAR = "RE";
	
	/** Constante que indica que o tipo do programa é Associação(Em rede). */
	public final static String ASSOCIACAO = "AS";
	
	/** Constante que indica que o tipo do programa é Minter/Dinter(Em rede). */
	public final static String MINTER_DINTER = "MD";
	
	/** Indica o tipo do programa. */
	private String tipo;
	
	public TipoPrograma(String tipo){
		this.tipo = tipo;
	}
	
	/**
	 * Responsável por retornar todos os tipos de programas.
	 * 
	 * @return
	 */
	public static List<TipoPrograma> getTipos(){
		List<TipoPrograma> tipos = new ArrayList<TipoPrograma>();
		tipos.add(new TipoPrograma(REGULAR));
		tipos.add(new TipoPrograma(ASSOCIACAO));
		tipos.add(new TipoPrograma(MINTER_DINTER));
		return tipos;
	}
	
	/**
	 * Indica a descrição do tipo de programa.
	 * 
	 * @return
	 */
	public String getDescricao() {
		switch (tipo) {
		case REGULAR:
			return "Regular";
		case ASSOCIACAO:
			return "Associação(Em rede)";
		case MINTER_DINTER:
			return "Minter/Dinter(Em rede)";
		default:
			return "";
		}
	}
	
	/**
	 * Indica que é do tipo de programa é Regular.
	 * 
	 * @return
	 */
	public boolean isRegular(){
		return tipo.equals(REGULAR);
	}
	
	/**
	 * Indica que é do tipo de programa é Associação(em rede).
	 * 
	 * @return
	 */
	public boolean isAssociacao(){
		return tipo.equals(ASSOCIACAO);
	}
	
	/**
	 * Indica que é do tipo de programa é Minter/Dinter(em rede).
	 * 
	 * @return
	 */
	public boolean isMinterDinter(){
		return tipo.equals(MINTER_DINTER);
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

}
