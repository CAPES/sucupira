package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Responsável pelas exceções na transação
 * 
 * @author Mário Melo
 *
 */
@ApplicationException(rollback=true)
public class TransacaoException extends BaseException{
	
	private static final long serialVersionUID = 1L;
	
	public TransacaoException(String msg) {
		super(msg);
	}
	
	public TransacaoException(Exception e) {
		super(e);
	}
}
