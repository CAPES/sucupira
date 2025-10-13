package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.PosDocDao;

/**
 * 
 * @author Rafael Amorim
 *
 */
public class ExecutorPosDoc extends ExecutorQuantitativo {
	
	@Inject
	PosDocDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.POSDOC).resultado = dao.findQuantitativoPosDoc(ano, idIes, idPrograma);
		observer.getResultado(EQuantitativo.POSDOC).finalizado = true;
	}

}
