package br.gov.capes.arq.dominio;

/**
 * Interface pasa assinar os objetos que são clonáveis.
 * Não foi usado o {@link Cloneable} do java porque essa interface é muito bugada.
 * 
 * @author Jusabe Samuel
 *
 * @param <T>
 */
public interface ICloneable<T> {

	/**
	 * Método para que o objeto seja clonado.
	 * Fica a cargo da implementação se será um deepClone ou não
	 * @return T
	 */
	public T clone();
	
}
