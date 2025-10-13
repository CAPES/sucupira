package br.gov.capes.sucupirabase.jsf.componente;

import br.gov.capes.arq.exceptions.ArqException;

public interface TabButtonController<T> {

	public void operacaoAvancar();
	
	public void operacaoSalvar(T obj) throws ArqException;
	
	public String operacaoCancelar();

	public String operacaoConcluir(T obj) throws ArqException;
}
