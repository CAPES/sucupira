package br.gov.capes.arq.mensagem;

import java.util.Iterator;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

public class ListaMensagemUtil {

	public static final String ID_MSG_GERAL_SISTEMA = "mensagensGeraisDoSistema";
	
	/**
	 * Get FacesContext
	 * 
	 * @return FacesContext
	 */
	private static FacesContext getFacesContext() {
		return FacesContext.getCurrentInstance();
	}
	
	private static void addFacesMessage(String clientId,FacesMessage fm){
		
		Iterator<FacesMessage> i = null;
		if (clientId != null)
			i = getFacesContext().getMessages(clientId);
		else 
			i = getFacesContext().getMessages();
		
		boolean exists = false;
		while (i.hasNext()){
			FacesMessage temp = i.next();
			if (temp.getSummary().equals(fm.getSummary()) && temp.getSeverity().equals(fm.getSeverity())){
				exists = true;
				break;
			}
		}
		if (!exists)
			getFacesContext().addMessage(clientId, fm);
	}
	
	/**
	 * Adiciona uma lista de mensagens na view
	 * 
	 * @param lista
	 */
	public static void addMensagens(ListaMensagens lista){
		if(lista != null && !lista.isEmpty()){
			for(FacesMessage m : lista.iterator()){
				addFacesMessage(null,m);
			}
		}
	}
	
	/**
	 * Adiciona uma lista de mensagens na view
	 * 
	 * @param lista
	 */
	public static void addMensagens(String id, ListaMensagens lista){
		if(lista != null && !lista.isEmpty()){
			for(FacesMessage m : lista.iterator()){
				addFacesMessage(id,m);
			}
		}
	}
	
	/**
	 * Add JSF warn message
	 * 
	 * @param msg
	 *            error message string
	 */
	public static void addMensagemAviso(String msg) {
		addFacesMessage(null,MensagemUtil.criarMensagemAviso(msg));
	}
	
	public static void addMensagemAviso(String id, String msg) {
		addFacesMessage(id,MensagemUtil.criarMensagemAviso(msg));
	}
	
	/**
	 * Add JSF error message
	 * 
	 * @param msg
	 *            error message string
	 */
	public static void addMensagemErro(String msg) {
		addFacesMessage(null,MensagemUtil.criarMensagemErro(msg));
	}
	
	/**
	 * Add JSF error message
	 * 
	 * @param msg
	 *            error message string
	 */
	public static void addMensagemErro(String id,String msg) {
		addFacesMessage(id,MensagemUtil.criarMensagemErro(msg));
	}
	
	/**
	 * Adiciona mensagem de sucesso
	 * @param id
	 * @param msg
	 */
	public static void addMensagemSucesso(String id,String msg) {
		addFacesMessage(id,MensagemUtil.criarMensagemInformacao(msg));
	}
	
	/**
	 * Adiciona mensagem de sucesso
	 * @param id
	 * @param msg
	 */
	public static void addMensagemSucesso(String msg) {
		addFacesMessage(null,MensagemUtil.criarMensagemInformacao(msg));
	}
}
