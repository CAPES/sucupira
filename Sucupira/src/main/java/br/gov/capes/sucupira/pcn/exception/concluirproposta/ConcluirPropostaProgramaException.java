package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaProgramaException extends ConcluirPropostaException {

	private static final long serialVersionUID = 1L;
	
	public ConcluirPropostaProgramaException(PropostaPrograma propostaPrograma, Exception e) {
		super("Devido a problemas na criação do programa, não foi possível " +
				"continuar o processo de conclusão da proposta.",e.getCause());
		setPropostaPrograma(propostaPrograma);
	}
	
}
