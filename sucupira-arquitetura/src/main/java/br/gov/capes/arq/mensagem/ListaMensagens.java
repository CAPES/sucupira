package br.gov.capes.arq.mensagem;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.faces.application.FacesMessage;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Responsável por armazenar as mensagens de erro, aviso ou de informação.
 * 
 * @author Thalisson Muriel
 *
 */
public class ListaMensagens {
	
	/** Indica as mensagens que serão armazenadas. */
	private Collection<FacesMessage> mensagens = null;

	public ListaMensagens() {
		mensagens = new ArrayList<FacesMessage>();
	}
	
	public void addInfo(String msg){
		mensagens.add(MensagemUtil.criarMensagemInformacao(msg));
	}
	
	public void addInfo(String msg, Object... campo){
		mensagens.add(MensagemUtil.criarMensagemInformacao(msg,campo));
	}
	
	public void addErro(String msg){
		mensagens.add(MensagemUtil.criarMensagemErro(msg));
	}

	public void addErro(Collection<String> msg){
		if(ValidatorUtil.isNotEmpty(msg)){
			for(String s : msg){
				mensagens.add(MensagemUtil.criarMensagemErro(s));
			}
		}
	}
	
	public void addErro(String msg, Object... campo){
		mensagens.add(MensagemUtil.criarMensagemErro(msg, campo));
	}
	
	public void addAllErro(Collection<String> msgs){
		for(String msg : msgs){
			mensagens.add(MensagemUtil.criarMensagemErro(msg));
		}
	}
	
	public void addWarning(String msg){
		mensagens.add(MensagemUtil.criarMensagemAviso(msg));
	}

	public void addWarning(String msg, Object... campo){
		mensagens.add(MensagemUtil.criarMensagemAviso(msg, campo));
	}
	
	/**
	 * Verifica se possui alguma mensagem armazenada.
	 * 
	 * @return
	 */
	public boolean isEmpty(){
		return mensagens == null || mensagens.isEmpty();
	}
	
	/**
	 * Retorna o tamanho da lista de mensagens
	 * @return
	 */
	public int size(){
		return mensagens != null ? mensagens.size() : 0;
	}
	
	/**
	 * Responsável por retornar as mensagens armazenadas.
	 * 
	 * @return
	 */
	public Collection<FacesMessage> iterator(){
		if(!isEmpty())
			return mensagens;
		else
			return new ArrayList<>();
	}
	
	/**
	 * Responsável por recuperar uma lista de string com as mensagens.
	 * 
	 * @return
	 */
	public List<String> toListString(){
		List<String> listaMensagens = new ArrayList<String>();
		for(FacesMessage f : iterator())
			listaMensagens.add(f.getSummary());
		return listaMensagens;
	}
	
	/**
	 * Responsável por transferir as mensagens de uma lista para outra.
	 * 
	 * @param lista
	 */
	public void addAll(ListaMensagens lista){
		mensagens.addAll(lista.iterator());
	}

}
