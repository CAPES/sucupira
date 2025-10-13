package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.DisciplinaDao;

public class ExecutorDisciplinas extends ExecutorQuantitativo {
	
	@Inject
	DisciplinaDao dao;

	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.DISCIPLINA).resultado = dao.findQuantitativoDisciplina(idPrograma);
		observer.getResultado(EQuantitativo.DISCIPLINA).finalizado = true;
	}
	
}