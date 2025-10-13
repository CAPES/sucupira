package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.concurrent.Callable;

import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.DadosPersistenciaEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.ParametrosExecutorEnvioColeta;

public interface IExecutorColetaDados extends Callable<Boolean>{

	public void setParametros(ParametrosExecutorEnvioColeta parametros, DadosPersistenciaEnvioColeta dadosEnvioColeta);
	
	public void executarColetaDados() throws Exception;
	
}
