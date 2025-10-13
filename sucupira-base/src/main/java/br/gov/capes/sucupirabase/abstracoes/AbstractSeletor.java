package br.gov.capes.sucupirabase.abstracoes;

import java.util.List;

import javax.faces.model.SelectItem;

import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * Classe utilizada para indicar a abstração de um seletor de dados a ser utilizado em um 
 * combo box ou autocomplete
 * 
 * @author Mário Melo
 *
 */
public abstract class AbstractSeletor extends AbstractSucupiraMBean {
	
	public abstract List<SelectItem> listaItens(String valor) throws Exception;
	
	public abstract String getValor(String valor) throws Exception;
	
}
