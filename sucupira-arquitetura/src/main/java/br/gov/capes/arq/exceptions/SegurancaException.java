package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Responsável pelas exceções em segurança
 * 
 * @author Mário Melo
 *
 */
@ApplicationException(rollback=true)
public class SegurancaException  extends RuntimeException{
	
	private static final long serialVersionUID = 1L;
	
	public SegurancaException(String msg) {
		super(msg);
	}

}
