package br.gov.capes.arq.mensagem;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Responsável por listar as mensagens de erro 
 * 
 * @author Mário Melo
 *
 */
public class ListaMensagemNegocio {
	/** Indica as mensagens que serão armazenadas */
	private LinkedHashSet<String> mensagens = null;

	public ListaMensagemNegocio() {
		mensagens = new LinkedHashSet<String>();
	}
	
	public ListaMensagemNegocio(ListaMensagens listaMensagem) {
		mensagens = new LinkedHashSet<String>();
		for(String m : listaMensagem.toListString()){
			mensagens.add(m);
		}
	}
	
	public void addErro(String msg){
		mensagens.add(msg);
	}
	
	public void addErro(String msg,String campo){
		mensagens.add(String.format(msg, campo));
	}
	
	public void addErro(String msg,Object... campo){
		mensagens.add(String.format(msg, campo));
	}
	
	/**
	 * Verifica se possui alguma mensagem armazenada
	 * 
	 * @return
	 */
	public boolean isEmpty(){
		return mensagens == null || mensagens.isEmpty();
	}
	
	public Set<String> getMensagens(){
		return this.mensagens;
	}
	
	/**
	 * Responsável por transferir as mensagens de uma lista para outra.
	 * 
	 * @param lista
	 */
	public void addAll(ListaMensagemNegocio lista){
		mensagens.addAll(lista.getMensagens());
	}
	
	@Override
	public String toString() {
		return mensagens.toString();
	}
}
