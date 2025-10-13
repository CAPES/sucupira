package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaNegocioException extends ConcluirPropostaException {

	private static final long serialVersionUID = 1L;
	
	private ListaMensagemNegocio listaMensagens = new ListaMensagemNegocio();
	
	public ConcluirPropostaNegocioException(PropostaPrograma propostaPrograma, ListaMensagemNegocio listaMensagens) {
		super(propostaPrograma);
		this.listaMensagens = listaMensagens;
	}
	
	public ListaMensagemNegocio getListaMensagens() {
		return listaMensagens;
	}

	public void setListaMensagens(ListaMensagemNegocio listaMensagens) {
		this.listaMensagens = listaMensagens;
	}
	
}
