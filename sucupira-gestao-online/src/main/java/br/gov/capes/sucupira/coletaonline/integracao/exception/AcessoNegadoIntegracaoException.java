package br.gov.capes.sucupira.coletaonline.integracao.exception;

import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorMessage;

public class AcessoNegadoIntegracaoException extends Exception{
	
	private IntegracaoColetaErrorMessage error;
	
	public AcessoNegadoIntegracaoException() {
		super("Acesso negado aos recursos de integração");
		this.error = new IntegracaoColetaErrorMessage("Acesso negado aos recursos de integração","BUSINESS");
	}

	public AcessoNegadoIntegracaoException(String error) {
		this();
		this.error = new IntegracaoColetaErrorMessage(error,"BUSINESS");;
	}

	public IntegracaoColetaErrorMessage getError() {
		return error;
	}

	@Override
	public String toString() {
		return "AcessoNegadoIntegracaoException [error=" + error + "]";
	}
	
}
