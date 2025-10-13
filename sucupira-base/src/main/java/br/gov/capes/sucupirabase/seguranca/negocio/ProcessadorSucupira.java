package br.gov.capes.sucupirabase.seguranca.negocio;

import javax.ejb.Stateless;
import javax.inject.Inject;

import br.gov.capes.arq.negocio.ProcessadorCadastro;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;


/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Stateless
public class ProcessadorSucupira extends ProcessadorCadastro{
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private UsuarioLogadoService usuarioService;
	
	/**
	 * Responsável por recuperar o usuário logado
	 * 
	 * @return
	 */
	protected UsuarioSucupira getUsuarioLogado(){
		return getInfoUsuario().getUsuario() != null ? getInfoUsuario().getUsuario() : usuarioService.getUsuarioSucupira();
	}
	
	/**
	 * Responsável por recuperar o usuário logado (Público)
	 * 
	 * @return
	 */
	protected UsuarioSucupira getUsuarioPublico(){
		return getInfoUsuario().getUsuarioPublico();
	}
	
	protected InfoUsuarioBean getInfoUsuario(){
		if(infoUsuario == null)
			infoUsuario = BeanUtil.getBean(InfoUsuarioBean.class);
		
		return infoUsuario;
	}
	
}