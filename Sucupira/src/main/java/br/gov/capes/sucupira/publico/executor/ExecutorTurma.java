package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.TurmaDao;

public class ExecutorTurma extends ExecutorQuantitativo {

	public static final String TURMA = "turma";
	
	@Inject
	TurmaDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.TURMA).resultado = dao.findQuantitativoTurma((int) ano, idIes, idPrograma);
		observer.getResultado(EQuantitativo.TURMA).finalizado = true;
	}

}