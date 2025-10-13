package br.gov.capes.arq.componente.dominio;

import java.util.ArrayList;
import java.util.List;

public enum ETipoExportacao {

	HTML("HTML"),
	XLS("XLS"),
	PDF("PDF");
	
	private String nome;
	
	private ETipoExportacao(String nome){
		this.nome = nome;
	}
	
	public static List<ETipoExportacao> valuesAsList(){
		List<ETipoExportacao> lista = new ArrayList<>();
		for (ETipoExportacao e : ETipoExportacao.values()){
			lista.add(e);
		}
		
		return lista;
	}

	public String getNome() {
		return nome;
	}
}
