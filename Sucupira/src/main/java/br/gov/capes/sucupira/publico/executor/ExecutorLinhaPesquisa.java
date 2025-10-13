package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.LinhaPesquisaDao;

public class ExecutorLinhaPesquisa extends ExecutorQuantitativo {

	@Inject
	LinhaPesquisaDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.LINHAPESQUISA).resultado = dao.findQuantitativoLinhaPesquisa(ano, idIes, idPrograma);
		observer.getResultado(EQuantitativo.LINHAPESQUISA).finalizado = true;
	}
	
}