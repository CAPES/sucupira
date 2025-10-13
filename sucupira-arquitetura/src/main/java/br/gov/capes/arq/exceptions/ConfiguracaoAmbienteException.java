package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Responsável pelas mensagens de exceção em Ambiente
 * 
 * @author Mário Melo
 *
 */
@ApplicationException(rollback = true)
public class ConfiguracaoAmbienteException extends RuntimeException {
	
	private static final long serialVersionUID = 1L;
	
	public ConfiguracaoAmbienteException(){
		super();
	}
	
	public ConfiguracaoAmbienteException(String msg){
		super(msg);
	}
	
	public ConfiguracaoAmbienteException(String msg, Throwable t){
		super(msg, t);
	}
	public ConfiguracaoAmbienteException(Throwable t){
		super(t);
	}
}
