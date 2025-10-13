package br.gov.capes.sucupira.qualis.negocio;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Callable;

import javax.ejb.Stateless;
import javax.transaction.UserTransaction;

import org.jboss.weld.context.bound.BoundSessionContext;

import br.gov.capes.sucupira.qualis.dominio.MovimentoAcessoVeiculo;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ThreadAcessoClassificacoes implements Callable<String>{
	
    private BoundSessionContext sessionContext;
    
	private UserTransaction userTransaction;
	
	private ProcessadorAcessoVeiculoPublicacao processador;
	
	private List<MovimentoAcessoVeiculo> movimentos;
	
	@Override
	public String call(){
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		try {
			userTransaction.setTransactionTimeout(2*60*60);
			sessionContext.associate(map);
			sessionContext.activate();
			executar();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			sessionContext.invalidate();
			sessionContext.deactivate();
			sessionContext.dissociate(map);
		}
		
		return Thread.currentThread().getName();
	}
	
	private void executar() throws Exception{
		for(MovimentoAcessoVeiculo movimento : movimentos)
			processador.iniciarProcessamento(movimento);
	}
	
	public void setSessionContext(BoundSessionContext sessionContext) {
		this.sessionContext = sessionContext;
	}

	public void setProcessador(ProcessadorAcessoVeiculoPublicacao processador) {
		this.processador = processador;
	}

	public void setMovimentos(List<MovimentoAcessoVeiculo> movimentos) {
		this.movimentos = movimentos;
	}

	public void setUserTransaction(UserTransaction userTransaction) {
		this.userTransaction = userTransaction;
	}
	
}