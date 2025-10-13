package br.gov.capes.sucupira.mobile.rs;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Context;

import br.gov.capes.arq.seguranca.cliente.ServicoAutenticacao;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;

/**
 * 
 * @author Thiago Adelino
 *
 */
public class SucupiraResource {

	@Context
	protected HttpServletRequest request;

	@Inject
	protected ServicoAutenticacao servico;

	@Inject
	protected UsuarioLogadoService usuarioLogado;
	
	public SucupiraResource(){
		
	}
}
