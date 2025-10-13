package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.DadosPersistenciaEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.ParametrosExecutorEnvioColeta;

/**
 * Executor que dispara os coletadores de dados do coleta. 
 * @author Jusabe Samuel
 */
public class ExecutorColetaDados {

	HashSet<Class<? extends IExecutorColetaDados>> executores;
	
	{
		executores = new HashSet<Class<? extends IExecutorColetaDados>>();
		executores.add(ExecutorColetaDadosDiscente.class);
		executores.add(ExecutorColetaDadosDisciplina.class);
		executores.add(ExecutorColetaDadosDocente.class);
		executores.add(ExecutorColetaDadosFinanciador.class);
		executores.add(ExecutorColetaDadosLinhaPesquisa.class);
		executores.add(ExecutorColetaDadosMinterDinter.class);
		executores.add(ExecutorColetaDadosParticipanteExterno.class);
		executores.add(ExecutorColetaDadosProducaoIntelectual.class);
		executores.add(ExecutorColetaDadosProducaoRelevante.class);
		executores.add(ExecutorColetaDadosPrograma.class);
		executores.add(ExecutorColetaDadosProjetoPesquisa.class);
		executores.add(ExecutorColetaDadosProposta.class);
		executores.add(ExecutorColetaDadosTrabalhoConclusao.class);
		executores.add(ExecutorColetaDadosTurma.class);
		executores.add(ExecutorColetaDadosPosDoc.class);
        executores.add(ExecutorColetaDadosEgresso.class);
	}
	
	/**
	 * Start da execução de coleta de dados
	 * @param parametros
	 * @param dadosEnvioColeta
	 * @throws InterruptedException
	 * @throws ExecutionException
	 */
	public synchronized void coletar(ParametrosExecutorEnvioColeta parametros, DadosPersistenciaEnvioColeta dadosEnvioColeta) throws InterruptedException, ExecutionException {

		ExecutorService executorService = Executors.newCachedThreadPool();
		
		List<Future<?>> listaFuture = new ArrayList<Future<?>>();
		
		for(Class<? extends IExecutorColetaDados> executorClass : executores){
			IExecutorColetaDados executor = BeanUtil.getBean(executorClass);
			executor.setParametros(parametros, dadosEnvioColeta);
			listaFuture.add(executorService.submit(executor));
		}
		
		executorService.shutdown();
		
		/**
		 * O future.get() espera a execução da thread terminar. Caso aconteça alguma exceção, o .get() irá lançar.
		 * Isso garante que o start só termine de forma normal caso todos os executores terminem sem erros.
		 */
		for(Future<?> future : listaFuture){
			future.get();
		}
		
	}
	
}
