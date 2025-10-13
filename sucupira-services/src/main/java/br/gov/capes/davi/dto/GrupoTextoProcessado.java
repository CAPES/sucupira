package br.gov.capes.davi.dto;

import java.util.LinkedHashMap;

public class GrupoTextoProcessado {

	private int count;
	private String entrada;
	private LinkedHashMap<String,Object> processado;
	private LinkedHashMap<String,Object> parametrizacao;
	
	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public String getEntrada() {
		return entrada;
	}
	
	public void setEntrada(String entrada) {
		this.entrada = entrada;
	}
	
	public LinkedHashMap<String,Object> getProcessado() {
		return processado;
	}

	public void setProcessado(LinkedHashMap<String,Object> processado) {
		this.processado = processado;
	}
	
	public LinkedHashMap<String, Object> getParametrizacao() {
		return parametrizacao;
	}
	
	public void setParametrizacao(LinkedHashMap<String, Object> parametrizacao) {
		this.parametrizacao = parametrizacao;
	}
}
