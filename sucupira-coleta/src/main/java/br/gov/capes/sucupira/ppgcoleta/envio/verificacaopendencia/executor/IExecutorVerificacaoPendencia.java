package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

/**
 * Interface contendo os métodos necessários para execução da verificação de pendências 
 * @author Jusabe Samuel
 */
public interface IExecutorVerificacaoPendencia extends Runnable {

	public void setParametros(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer);
	
	public void executarVerificacao() throws Exception;
	
}
