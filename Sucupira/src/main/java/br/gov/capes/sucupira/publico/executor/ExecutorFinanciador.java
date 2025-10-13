package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;

public class ExecutorFinanciador extends ExecutorQuantitativo {
	
	@Inject
	FinanciadorDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.FINANCIADOR).resultado = dao.findQuantitativoFinanciador(ano, idPrograma);
		observer.getResultado(EQuantitativo.FINANCIADOR).finalizado = true;
	}

}