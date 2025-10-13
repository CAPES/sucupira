package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

import java.util.LinkedHashMap;
import java.util.List;

public class GrupoTextoProcessado {

	private int count;
	private LinkedHashMap processado;
	
	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public LinkedHashMap getProcessado() {
		return processado;
	}

	public void setProcessado(LinkedHashMap processado) {
		this.processado = processado;
	}

	public void add(String nome, List<TextoProcessado> lista) {
		if (processado == null)
			processado = new LinkedHashMap();
		
		if (lista != null) 
			count += lista.size();

		processado.put(nome, lista);
	}
	
	public void addGrupo(String nome, GrupoTextoProcessado grupo) {
		if (processado == null)
			processado = new LinkedHashMap();
		
		if (grupo != null) 
			count += grupo.count;

		if (!processado.containsKey(nome))
			processado.put(nome, grupo.processado);
		else
			((LinkedHashMap) processado.get(nome)).putAll(grupo.processado);
	}
	
}
