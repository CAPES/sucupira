package br.gov.capes.sucupira.indicadores.dominio;

import java.util.ArrayList;
import java.util.List;

import javax.faces.model.SelectItem;

public class FiltroParametroIndicadores {
		
	/** Armazena o parametro. */
	private ParametroInd parametro;

	/** Armazena os valores possíveis para o parametro. */
	private List<ValorParametro> valores;
		
	/**
	 * Responsável por inicializar os campos.
	 */
	public void init(){		
		parametro = new ParametroInd();
		valores = new ArrayList<ValorParametro>();
	}
	
	/**
	 * Retorna os valores do parametro em formato de combo.
	 * 
	 * @return
	 */
	public List<SelectItem> getValoresCombo(){
		List<SelectItem> v = new ArrayList<SelectItem>();
		
		for(ValorParametro valor: valores)
			v.add(new SelectItem(valor.getValor(), valor.getValor()));
				
		return v;
	}
		
	public ParametroInd getParametro() {
		return parametro;
	}

	public void setParametro(ParametroInd parametro) {
		this.parametro = parametro;
	}

	public List<ValorParametro> getValores() {
		return valores;
	}

	public void setValores(List<ValorParametro> valores) {
		this.valores = valores;
	}
	
}
