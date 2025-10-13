package br.gov.capes.sucupira.curso.dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Indica o tipo de especialização do curso
 * 
 * @author Thalisson Muriel
 *
 */
public class TipoCurso {
	
	/** Constante que indica que o tipo do curso é Graduação */
	public final static char GRADUACAO = 'G';
	
	/** Constante que indica que o tipo do curso é Pós-Graduação */
	public final static char POS_GRADUACAO = 'P';
	
	/** Indica o tipo do curso: Graduação ou Pós-Graduação */
	private char tipo;
	
	public TipoCurso(char tipo){
		this.tipo = tipo;
	}
	
	/**
	 * Responsável por retornar todos os tipos de cursos
	 * 
	 * @return
	 */
	public static List<TipoCurso> getTipos(){
		List<TipoCurso> tipos = new ArrayList<TipoCurso>();
		tipos.add(new TipoCurso(GRADUACAO));
		tipos.add(new TipoCurso(POS_GRADUACAO));
		return tipos;
	}
	
	/**
	 * Indica a descrição do tipo do curso
	 * 
	 * @return
	 */
	public String getDescricao() {
		switch (tipo) {
		case GRADUACAO:
			return "Graduação";
		case POS_GRADUACAO:
			return "Pós-Graduação";
		default:
			return "";
		}
	}
	
	/**
	 * Indica que é do tipo Graduação
	 * 
	 * @return
	 */
	public boolean isGraduacao(){
		return tipo == GRADUACAO;
	}
	
	/**
	 * Indica que é do tipo Pós-Graduação
	 * 
	 * @return
	 */
	public boolean isPosGraduacao(){
		return tipo == POS_GRADUACAO;
	}

	public char getTipo() {
		return tipo;
	}

	public void setTipo(char tipo) {
		this.tipo = tipo;
	}

}
