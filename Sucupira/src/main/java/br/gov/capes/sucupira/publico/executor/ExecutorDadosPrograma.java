package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;

public class ExecutorDadosPrograma extends ExecutorQuantitativo {

	@Inject
	ProgramaInstituicaoEnsinoDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.DADOSPROGRAMA).resultado = dao.findQuantitativoPrograma(idPrograma, idIes);
		observer.getResultado(EQuantitativo.DADOSPROGRAMA).finalizado = true;
	}
}