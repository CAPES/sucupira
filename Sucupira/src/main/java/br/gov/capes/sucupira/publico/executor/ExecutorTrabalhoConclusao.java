package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;

public class ExecutorTrabalhoConclusao extends ExecutorQuantitativo {

	@Inject
	TrabalhoConclusaoDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.TRABALHOCONCLUSAO).resultado = dao.findQuantitativoTrabalhoConclusao(ano, idPrograma, 0);
		observer.getResultado(EQuantitativo.TRABALHOCONCLUSAO).finalizado = true;
	}

}