package br.gov.capes.arq.dominio;

import java.io.Serializable;

/**
 * Interface responsável por indicar que será uma entidade persistivel em banco de dados.
 * 
 * @author Mário Melo
 *
 */
public interface PersistDB extends Serializable {

	public long getId();
	
	public void setId(long id);
	
	
}