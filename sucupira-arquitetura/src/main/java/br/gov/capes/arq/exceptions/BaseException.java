package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Responsável pelas mensagens de exceção
 * 
 * @author Mário Melo
 *
 */
@ApplicationException(rollback=true)
public class BaseException extends RuntimeException{
	
	private static final long serialVersionUID = 1L;

	public BaseException(Exception e) {
		super(e);
	}

	public BaseException(String msg) {
		super(msg);		
	}

	public BaseException() {
		super("Erro de execução");		
	}
}
