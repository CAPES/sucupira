package br.gov.capes.sucupira.publico.executor;

import javax.inject.Inject;

import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;

public class ExecutorParticipanteExterno extends ExecutorQuantitativo {

	@Inject
	ParticipanteExternoDao dao;
	
	@Override
	public void executaConsulta() {
		observer.getResultado(EQuantitativo.PARTICIPANTEEXTERNO).resultado = dao.findQuantitativoParticipanteExterno(ano, idIes, idPrograma);
		observer.getResultado(EQuantitativo.PARTICIPANTEEXTERNO).finalizado = true;
	}
	
}