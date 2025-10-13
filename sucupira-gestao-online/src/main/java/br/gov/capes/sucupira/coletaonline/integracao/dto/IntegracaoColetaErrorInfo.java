package br.gov.capes.sucupira.coletaonline.integracao.dto;

import java.util.ArrayList;
import java.util.List;

public class IntegracaoColetaErrorInfo {
	private String titulo;
	private List<IntegracaoColetaErrorMessage> errors;
	
	public IntegracaoColetaErrorInfo() {}
	
	public IntegracaoColetaErrorInfo(String titulo) {
		this.titulo = titulo;
		this.errors = new ArrayList<>();
	}
	
	public String getTitulo() {
		return titulo;
	}
	
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
	
	public List<IntegracaoColetaErrorMessage> getErrors() {
		return errors;
	}
	
	public void setErrors(List<IntegracaoColetaErrorMessage> errors) {
		this.errors = errors;
	}

	@Override
	public String toString() {
		return "IntegracaoColetaErrorInfo [titulo=" + titulo + ", errors=" + errors + "]";
	}
	
}
