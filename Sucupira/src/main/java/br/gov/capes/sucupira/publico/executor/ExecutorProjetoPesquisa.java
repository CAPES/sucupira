package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;

public class ExecutorProjetoPesquisa extends ExecutorQuantitativo {

	@Inject
	ProjetoPesquisaDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.PROJETOPESQUISA).resultado = dao.findQuantitativoProjetoPesquisa(ano, idIes, idPrograma, 0);
		observer.getResultado(EQuantitativo.PROJETOPESQUISA).finalizado = true;
	}

}