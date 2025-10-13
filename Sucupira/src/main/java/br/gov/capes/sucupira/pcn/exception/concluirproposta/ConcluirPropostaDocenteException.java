package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaDocenteException extends ConcluirPropostaException {

	private static final long serialVersionUID = 1L;

	public ConcluirPropostaDocenteException(PropostaPrograma propostaPrograma, Exception e) {
		super("Devido a inconsistência nos dados de docentes, não foi possível " +
				"continuar o processo de conclusão da proposta.\n EXCEÇÃO:" + e.getMessage(), e.getCause());
		setPropostaPrograma(propostaPrograma);
	}

	public ConcluirPropostaDocenteException(PropostaDocente propostaDocente, Exception e) {
		super("Devido a inconsistência nos dados do docente "+propostaDocente.getPessoa().getNome().toUpperCase()+", " +
				"não foi possível continuar o processo de conclusão da proposta.\n EXCEÇÃO:" + e.getMessage(), e.getCause());
		setPropostaPrograma(propostaDocente.getPropostaPrograma());
	}
	
}
