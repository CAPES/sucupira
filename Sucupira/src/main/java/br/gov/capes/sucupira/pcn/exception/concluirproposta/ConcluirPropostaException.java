package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaException extends Exception {

	private static final long serialVersionUID = 1L;
	
	private PropostaPrograma propostaPrograma;
	
	public ConcluirPropostaException() {
		super("Erro no processo de finalização de propostas.");
	}
	
	public ConcluirPropostaException(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public ConcluirPropostaException(PropostaPrograma propostaPrograma, Exception e) {
		super(e);
	}

	public ConcluirPropostaException(String msg) {
		super(msg);
	}

	public ConcluirPropostaException(String message, Throwable cause) {
		super(message, cause);
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}
	
}
