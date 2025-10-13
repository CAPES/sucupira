package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;

public class ExecutorDocentes extends ExecutorQuantitativo {
	
	@Inject
	DocenteDao dao;

	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.DOCENTE).resultado = dao.findQuantitativoDocente(ano, idIes, idPrograma);
		observer.getResultado(EQuantitativo.DOCENTE).finalizado = true;
	}

}