package br.gov.capes.sucupira.pcn.exception.concluirproposta;

import javax.ejb.ApplicationException;

import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

@ApplicationException(rollback=true)
public class ConcluirPropostaLinhaPesquisaException extends ConcluirPropostaException {

	private static final long serialVersionUID = 1L;

	public ConcluirPropostaLinhaPesquisaException(PropostaPrograma propostaPrograma, Exception e) {
		super("Devido a problemas no cadastro de linhas de pesquisa, " +
				"não foi possível continuar o processo de conclusão da proposta.",e.getCause());
		setPropostaPrograma(propostaPrograma);
	}
	
	public ConcluirPropostaLinhaPesquisaException(PropostaLinhaPesquisa propLinhaAtual, Exception e) {
		super("Devido a problemas no cadastro da linha de pesquisa '"+propLinhaAtual.getNome()+"', " +
				"não foi possível continuar o processo de conclusão da proposta.", e.getCause());
		setPropostaPrograma(propLinhaAtual.getPropostaPrograma());
	}

}
