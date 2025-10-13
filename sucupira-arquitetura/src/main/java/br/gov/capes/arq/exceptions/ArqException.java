package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Responsável pelas mensagens de exceção
 * 
 * @author Mário Melo
 *
 */
@ApplicationException(rollback=true)
public class ArqException extends Exception {
	
	private static final long serialVersionUID = 1L;

	public ArqException(Exception e) {
		super(e);
	}

	public ArqException(String msg) {
		super(msg);		
	}

	public ArqException() {
		super("Erro de Daos");		
	}

	public ArqException(String message, Throwable cause) {
		super(message, cause);
	}

}
