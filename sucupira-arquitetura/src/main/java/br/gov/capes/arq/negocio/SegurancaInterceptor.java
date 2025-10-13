package br.gov.capes.arq.negocio;

import java.io.Serializable;

import javax.inject.Inject;
import javax.interceptor.AroundInvoke;
import javax.interceptor.Interceptor;
import javax.interceptor.InvocationContext;

import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.jsf.UsuarioMBean;

/**
 * Entidade responsável pelo segurança de acesso do usuário no Sucupira
 * 
 * @author Mário Melo
 *
 */
@AcessoPermitido
@Interceptor
public class SegurancaInterceptor implements Serializable{

	/** Responsável pelas operações de informação do usuário */
	@Inject
	private UsuarioMBean info;
	
	
	@AroundInvoke
	public Object intercept(InvocationContext ctx) throws Exception {
		
		ctx.getTarget();
		
		Object obj = ctx.proceed();
		
		if(info.getUsuario() != null && info.getUsuario().getUsuarioLogado() != null)
			throw new SegurancaException("Não é possível realizar operações de alteração de dados como usuário logado.");
		
		return obj;
	}
}