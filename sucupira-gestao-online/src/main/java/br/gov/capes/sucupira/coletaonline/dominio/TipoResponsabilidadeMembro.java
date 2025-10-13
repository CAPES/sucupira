package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.ArrayList;
import java.util.List;

import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;

/**
 * Representa o Tipo de Responsabilidade de um Membro
 * 
 * @author Thalisson Muriel
 *
 */
public class TipoResponsabilidadeMembro {
	
	/** Indica o tipo da responsabilidade do membro */
	private int tipo;
	
	public TipoResponsabilidadeMembro(int tipo){
		this.tipo = tipo;
	}
	
	/**
	 * Responsável por retornar todos os tipos de responsabilidades
	 * 
	 * @return
	 */
	public static List<StatusSolicitacao> getSituacoes(){
		List<StatusSolicitacao> situacoes = new ArrayList<StatusSolicitacao>();
		return situacoes;
	}
	
	/**
	 * Indica a descrição do tipo da responsabilidade
	 * 
	 * @return
	 */
	public String getDescricao() {
		switch (tipo) {
		default:
			return "";
		}
	}

	public int getTipo() {
		return tipo;
	}

	public void setTipo(int tipo) {
		this.tipo = tipo;
	}

}
