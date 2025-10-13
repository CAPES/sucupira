package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaDisciplinaException extends ConcluirPropostaException {

	private static final long serialVersionUID = 1L;

	public ConcluirPropostaDisciplinaException(PropostaPrograma propostaPrograma, Exception e) {
		super("Devido a problemas no cadastro de disciplinas, não foi possível continuar " +
				"o processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propostaPrograma);
	}
	
	public ConcluirPropostaDisciplinaException(PropostaDisciplina propostaDisciplina, Exception e) {
		super("Devido a problemas no cadastro da disciplina '"+propostaDisciplina.getNome()+"', " +
				"não foi possível continuar o processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propostaDisciplina.getPropostaCurso().getPropostaPrograma());
	}

}
