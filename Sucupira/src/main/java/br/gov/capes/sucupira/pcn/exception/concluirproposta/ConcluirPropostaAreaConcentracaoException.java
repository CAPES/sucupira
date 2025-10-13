package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaAreaConcentracaoException extends
		ConcluirPropostaException {

	private static final long serialVersionUID = 1L;

	public ConcluirPropostaAreaConcentracaoException(PropostaPrograma propostaPrograma, Exception e) {
		super("Devido a problemas no cadastro de áreas de concentração, não foi possível continuar o processo de conclusão da proposta.",e.getCause());
		setPropostaPrograma(propostaPrograma);
	}
	
	public ConcluirPropostaAreaConcentracaoException(PropostaAreaConcentracao propAreaAtual, Exception e) {
		super("Devido a problemas no cadastro da área de concentração '"+propAreaAtual.getNome()+"', não foi possível continuar o processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propAreaAtual.getPropostaPrograma());
	}

}
