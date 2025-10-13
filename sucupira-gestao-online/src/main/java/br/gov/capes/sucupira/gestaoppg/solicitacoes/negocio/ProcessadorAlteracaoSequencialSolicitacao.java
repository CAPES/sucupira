package br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;

import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;

/**
 * Responsável por realizar as validações de regra de negócio em alterar a ordem na 
 * qual a solicitação é feita
 * 
 * @author Mário Melo
 *
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class ProcessadorAlteracaoSequencialSolicitacao {
	
	/** Resposável pelas consultas referentes a solicitação feita pelo coordenador */
	@Inject
	protected SolicitacaoCoordenadorDao dao;
	
	public long gerarProximoNumeroSequencial(TipoSolicitacao tipo){
		return dao.getNextNumeroSolicitacao(tipo);
	}
}
