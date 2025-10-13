package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Exceção que é lançada quando algum conteúdo não é encontrado na base de dados
 * 
 * @author Jusabe Samuel
 *
 */
@ApplicationException(rollback=true)
public class ContentNotFoundException extends RuntimeException{

	private static final long serialVersionUID = 1L;

	public ContentNotFoundException(Exception e) {
		super(e);
	}

	public ContentNotFoundException(String msg) {
		super(msg);
	}
	
}
