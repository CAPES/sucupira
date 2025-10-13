package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;

/**
 * Responsável pelas mensagens de exceção dos webservices.
 * 
 * @author Thalisson Muriel
 *
 */
@ApplicationException(rollback=true)
public class ServiceException extends ArqException {
	
	private static final long serialVersionUID = 1L;
	
	private ListaMensagemNegocio listaMensagens = new ListaMensagemNegocio();

	public ServiceException(Exception e) {
		super(e);
	}

	public ServiceException(String msg) {
		super(msg);
		listaMensagens.addErro(msg);
	}
	
	public ServiceException(String msg, String campo) {
		super(msg);
		listaMensagens.addErro(msg, campo);
	}
	
	public ServiceException(ListaMensagemNegocio lista) {
		super();
		listaMensagens = lista;
	}
	
	public ServiceException(ListaMensagens lista) {
		super();
		listaMensagens = new ListaMensagemNegocio(lista);
	}
	
	public ServiceException() {
		super("Erro no serviço chamado");		
	}
	
	public ServiceException(String message, Throwable cause) {
		super(message, cause);
		listaMensagens.addErro(message);
	}

	public ListaMensagemNegocio getListaMensagens() {
		return listaMensagens;
	}

	public void setListaMensagens(ListaMensagemNegocio listaMensagens) {
		this.listaMensagens = listaMensagens;
	}

}