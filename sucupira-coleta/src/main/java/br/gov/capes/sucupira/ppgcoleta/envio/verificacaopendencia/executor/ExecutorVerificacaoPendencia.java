package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.executor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ECategoriaVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ParametrosExecutorVerificacaoPendencia;
import br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util.ResultadoVerificacaoPendenciaObserver;

@Stateless
public class ExecutorVerificacaoPendencia{

	@TransactionAttribute(TransactionAttributeType.NEVER)
	public void start(ParametrosExecutorVerificacaoPendencia parametros, ResultadoVerificacaoPendenciaObserver observer) {

		ExecutorService executorService = Executors.newCachedThreadPool();
		
		for(ECategoriaVerificacaoPendencia categoria : parametros.getCategorias()){
			IExecutorVerificacaoPendencia verificadorPendencia = BeanUtil.getBean(categoria.getExecutor());
			verificadorPendencia.setParametros(parametros, observer);
			executorService.submit(verificadorPendencia);
		}
		
		executorService.shutdown();
	}

}
