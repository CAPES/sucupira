package br.gov.capes.sucupira.lattes.exception;

import javax.ejb.ApplicationException;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@ApplicationException(rollback=true)
public class LeituraCurriculoLattesException extends Exception{
	
	private static final long serialVersionUID = 1L;

	public LeituraCurriculoLattesException(Exception e) {
		super(e);
	}

	public LeituraCurriculoLattesException(String msg) {
		super(msg);		
	}

	public LeituraCurriculoLattesException() {
		super("Erro na leitura do currículo lattes.");		
	}

	public LeituraCurriculoLattesException(String message, Throwable cause) {
		super(message, cause);
	}
	
}