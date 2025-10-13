package br.gov.capes.arq.exceptions;

import java.util.Collection;

import javax.ejb.ApplicationException;

import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Responsável pelas mensagens de exceção em Negócio
 * 
 * @author Mário Melo
 *
 */
@ApplicationException(rollback=true)
public class NegocioException extends ArqException {
	
	private static final long serialVersionUID = 1L;
	
	private ListaMensagemNegocio listaMensagens = new ListaMensagemNegocio();

	public NegocioException(Exception e) {
		super(e);
	}

	public NegocioException(String msg) {
		super(msg);
		listaMensagens.addErro(msg);
	}
	
	public NegocioException(String msg, String campo) {
		super(msg);
		listaMensagens.addErro(msg, campo);
	}
	
	public NegocioException(ListaMensagemNegocio lista) {
		super();
		listaMensagens = lista;
	}
	
	public NegocioException(ListaMensagens lista) {
		super();
		listaMensagens = new ListaMensagemNegocio(lista);
	}
	
	public NegocioException(Collection<String> lista) {
		super();
		listaMensagens = new ListaMensagemNegocio();
		if (ValidatorUtil.isNotEmpty(lista))
			for (String msg : lista)
				listaMensagens.addErro(msg);
	}
	
	public NegocioException() {
		super("Erro de Negócio");		
	}
	
	public NegocioException(String message, Throwable cause) {
		super(message, cause);
		listaMensagens.addErro(message);
	}

	public ListaMensagemNegocio getListaMensagens() {
		return listaMensagens;
	}

	public void setListaMensagens(ListaMensagemNegocio listaMensagens) {
		this.listaMensagens = listaMensagens;
	}

	@Override
	public String toString() {
		return "NegocioException [ listaMensagens=" + listaMensagens + "]";
	}

}