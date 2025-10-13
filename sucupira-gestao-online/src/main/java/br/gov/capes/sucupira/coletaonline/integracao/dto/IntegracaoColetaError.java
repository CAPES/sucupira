package br.gov.capes.sucupira.coletaonline.integracao.dto;

import java.text.SimpleDateFormat;
import java.util.Date;

public class IntegracaoColetaError {
	private String title;
	private int status;
	private String instance;
	private String timestamp;
	private IntegracaoColetaErrorInfo errors;
	
	public IntegracaoColetaError() {}
	
	public IntegracaoColetaError(String title, int status, String instance) {
		this.title = title;
		this.status = status;
		this.instance = instance;
		this.timestamp = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
		this.errors = new IntegracaoColetaErrorInfo();
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public String getInstance() {
		return instance;
	}

	public void setInstance(String instance) {
		this.instance = instance;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	public IntegracaoColetaErrorInfo getErrors() {
		return errors;
	}

	public void setErrors(IntegracaoColetaErrorInfo errors) {
		this.errors = errors;
	}
	
}
