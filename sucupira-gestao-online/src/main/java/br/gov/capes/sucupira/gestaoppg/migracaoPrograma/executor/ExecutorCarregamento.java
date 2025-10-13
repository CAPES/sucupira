package br.gov.capes.sucupira.gestaoppg.migracaoPrograma.executor;

import java.util.concurrent.Callable;

import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.DadosMigradosDto;
import br.gov.capes.sucupira.gestaoppg.migracaoPrograma.dominio.MigracaoPrograma;

public interface ExecutorCarregamento extends Callable<Boolean>{

	public void setDados(DadosMigradosDto dados);
	
	public void setMigracao(MigracaoPrograma migracao);
	
}
