package br.gov.capes.sucupira.coletaonline.integracao.exception;

import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorInfo;

public class DadosInvalidosIntegracaoException extends Exception {
	
	private IntegracaoColetaErrorInfo error;
	
	public DadosInvalidosIntegracaoException() {
		super("Dados inválidos para integração");
		this.error = new IntegracaoColetaErrorInfo("Dados inválidos para integração");
	}

	public DadosInvalidosIntegracaoException(String error) {
		this();
		this.error = new IntegracaoColetaErrorInfo(error);
	}

	public IntegracaoColetaErrorInfo getError() {
		return error;
	}

	@Override
	public String toString() {
		return "DadosInvalidosIntegracaoException [error=" + error + "]";
	}
	
}
