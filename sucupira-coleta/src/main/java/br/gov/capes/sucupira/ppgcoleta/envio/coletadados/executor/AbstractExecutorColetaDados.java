package br.gov.capes.sucupira.ppgcoleta.envio.coletadados.executor;

import java.util.HashMap;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

import br.gov.capes.sucupira.ppgcoleta.envio.coletadados.util.DadosPersistenciaEnvioColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.AbstractExecutorColeta;
import br.gov.capes.sucupira.ppgcoleta.envio.comum.ParametrosExecutorEnvioColeta;

/**
 * Executor abstrato para agrupar as operações comuns aos executores concretos
 * @author Jusabe Samuel
 */
public abstract class AbstractExecutorColetaDados extends AbstractExecutorColeta implements IExecutorColetaDados {
	
	@Inject
	protected BoundRequestContext context;
	
	private DadosPersistenciaEnvioColeta dadosEnvioColeta;
	
	@Override
	public void setParametros(ParametrosExecutorEnvioColeta parametros, DadosPersistenciaEnvioColeta dadosEnvioColeta){
		this.parametros = parametros;
		this.dadosEnvioColeta = dadosEnvioColeta;
	}
	
	/**
	 * Responsável por ser um template method
	 * chamado pelo executor para começar a coleta de dados
	 * @throws Exception 
	 */
	@Override
	public Boolean call() throws Exception {
		
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		try{
		
			context.associate(map);
			context.activate();
			
			executarColetaDados();
			
			return true;
			
		}finally{
			
			context.invalidate();
			context.deactivate();
			context.dissociate(map);
			
		}
		
	}

	public DadosPersistenciaEnvioColeta getDadosEnvioColeta() {
		return dadosEnvioColeta;
	}
	
}

