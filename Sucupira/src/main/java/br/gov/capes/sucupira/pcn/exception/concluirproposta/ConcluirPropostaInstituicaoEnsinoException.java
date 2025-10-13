package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaInstituicaoEnsinoException extends ConcluirPropostaException {

	private static final long serialVersionUID = 1L;

	public ConcluirPropostaInstituicaoEnsinoException(PropostaPrograma propostaPrograma, Exception e) {
		super("Devido a problemas no cadastro de associações entre as instituições de ensino e o " +
				"programa criado ou vinculado a proposta, não foi possível continuar o processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propostaPrograma);
	}
	
	public ConcluirPropostaInstituicaoEnsinoException(PropostaInstituicaoEnsino propostaIes,Exception e){
		super("Devido a problemas no cadastro da associação entre a instituição de ensino '"+propostaIes.getInstituicao().getNomeSigla()+"' " +
					"e o programa criado ou vinculado a proposta, não foi possível continuar o processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propostaIes.getProposta());
	}
}
