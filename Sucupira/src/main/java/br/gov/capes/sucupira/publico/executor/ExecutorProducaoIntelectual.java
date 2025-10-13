package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;

public class ExecutorProducaoIntelectual extends ExecutorQuantitativo {

	public static final String PRODUCAO_INTELECTUAL = "producaoIntelectual";
	
	@Inject
	ProducaoDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.PRODUCAOINTELECTUAL).resultado = dao.findQuantitativoProducao(ano, idPrograma);
		observer.getResultado(EQuantitativo.PRODUCAOINTELECTUAL).finalizado = true;
	}

}