package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;

public class ExecutorDiscentes extends ExecutorQuantitativo {

	@Inject
	DiscenteDao dao;

	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.DISCENTE).resultado = dao.findQuantitativoDiscente(ano, idIes, idPrograma);
		observer.getResultado(EQuantitativo.DISCENTE).finalizado = true;
	}
	
}
