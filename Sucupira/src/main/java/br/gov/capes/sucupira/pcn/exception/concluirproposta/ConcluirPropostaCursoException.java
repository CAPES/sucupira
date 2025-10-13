package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaCursoException extends ConcluirPropostaException {

	private static final long serialVersionUID = 1L;

	public ConcluirPropostaCursoException(PropostaPrograma propostaPrograma, Exception e) {
		super("Devido a problemas no cadastro dos cursos, não foi possível continuar o processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propostaPrograma);
	}

	public ConcluirPropostaCursoException(PropostaCurso propostaCurso, Exception e) {
		super("Devido a problemas no cadastro do curso '"+propostaCurso.getNomeCurso()+"', não foi possível continuar o " +
				"processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propostaCurso.getPropostaPrograma());
	}
}
