package br.gov.capes.sucupirabase.seguranca.jsf;

import java.io.Serializable;

import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.jsf.UsuarioMBean;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.acesso.DadosAcesso;

/**
 * Bean responsável pelas ações referentes ao InfoUsuario
 * 
 * @author Mário Melo
 *
 */
@Named("infoUsuario")
@SessionScoped
public class InfoUsuarioBean implements Serializable{
	
	@Inject
	private UsuarioMBean usuarioMBean;
	
	private UsuarioMBean getInfoUsuario(){
		if(usuarioMBean == null)
			usuarioMBean = BeanUtil.getBean(UsuarioMBean.class);
		
		return usuarioMBean;
	}
	
	private HttpSession getCurrentSession() {
		return getInfoUsuario().getCurrentSession();
	}
	
	public void newUsuario(UsuarioSucupira usuario){
		getInfoUsuario().setUsuario(usuario);
	}
	
	public void newUsuarioPublico(UsuarioSucupira usuario){
		getInfoUsuario().setUsuarioPublico(usuario);
	}
	
	public UsuarioSucupira getUsuario() {
		return (UsuarioSucupira) getInfoUsuario().getUsuario();
	}
	
	public UsuarioSucupira getUsuarioPublico() {
		return (UsuarioSucupira) getInfoUsuario().getUsuarioPublico();
	}
	
	public boolean existeUsuarioPublicoLogado(){
		return getInfoUsuario().existeUsuarioPublicoLogado();
	}
	
	public DadosAcesso getAcesso() {
		return (DadosAcesso) getCurrentSession().getAttribute("dados");
	}
	
	public void setAcesso(DadosAcesso acesso) {
		getCurrentSession().setAttribute("dados", acesso);
	}
	
	public void setUsuarioMBean(UsuarioMBean usuarioMBean) {
		this.usuarioMBean = usuarioMBean;
	}

	public UsuarioMBean getUsuarioMBean() {
		return usuarioMBean;
	}
	
	public boolean isUsuarioLogadoComo(){
		return (getUsuario().getUsuarioLogado() != null 
				&& !getUsuario().getId().equals(getUsuario().getUsuarioLogado().getId()));
	}
}