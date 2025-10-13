package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Responsável pelas mensagens de exceção nas consultas
 * 
 * @author Mário Melo
 *
 */
@ApplicationException(rollback=true)
public class DAOException extends ArqException {
	
	private static final long serialVersionUID = 1L;

	public DAOException(Exception e) {
		super(e);
	}

	public DAOException(String msg) {
		super(msg);		
	}

	public DAOException(String msg, Throwable e) {
		super(msg,e);		
	}

}
