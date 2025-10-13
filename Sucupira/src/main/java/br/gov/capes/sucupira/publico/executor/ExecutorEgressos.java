package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.EgressoDao;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class ExecutorEgressos extends ExecutorQuantitativo {
	
	@Inject
	EgressoDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.EGRESSO).resultado = dao.findQuantitativoEgressos(ano, idIes, idPrograma, true);
		observer.getResultado(EQuantitativo.EGRESSO).finalizado = true;
	}

}
