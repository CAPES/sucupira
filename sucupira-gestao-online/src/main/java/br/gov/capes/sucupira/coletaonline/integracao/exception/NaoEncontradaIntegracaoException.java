package br.gov.capes.sucupira.coletaonline.integracao.exception;

import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorMessage;

public class NaoEncontradaIntegracaoException extends Exception {
	
	private IntegracaoColetaErrorMessage error;
	
	public NaoEncontradaIntegracaoException() {
		super("Recurso não encontrado na integração");
		this.error = new IntegracaoColetaErrorMessage("Recurso não encontrado na integração","BUSINESS");
	}

	public NaoEncontradaIntegracaoException(String error) {
		this();
		this.error = new IntegracaoColetaErrorMessage(error,"BUSINESS");;
	}

	public IntegracaoColetaErrorMessage getError() {
		return error;
	}

	@Override
	public String toString() {
		return "NaoEncontradaIntegracaoException [error=" + error + "]";
	}
	
}
