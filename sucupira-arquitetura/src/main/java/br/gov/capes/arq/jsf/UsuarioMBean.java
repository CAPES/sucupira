package br.gov.capes.arq.jsf;

import java.io.Serializable;

import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.seguranca.dominio.Usuario;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class UsuarioMBean implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private Usuario usuario;
	
	public HttpSession getCurrentSession() {
		FacesContext currentInstance = FacesContext.getCurrentInstance();
		if(currentInstance == null)
			return null;
		return ((HttpServletRequest) currentInstance.getExternalContext().getRequest()).getSession();
	}
	
	/**
	 * Responsável por retornar o usuário que está logado no Sucupira
	 * 
	 * @return
	 */
	public Usuario getUsuario(){
		if(getCurrentSession() == null)
			return usuario;
		
		return (Usuario) getCurrentSession().getAttribute("usuarioLogado");
	}
	
	public void setUsuario(Usuario usuario){
		if(getCurrentSession() != null)
			getCurrentSession().setAttribute("usuarioLogado", usuario);
		else
			this.usuario = usuario;
	}
	
	/**
	 * Método responsável por retornar o usuário no porta público
	 * 
	 * @return
	 */
	public Usuario getUsuarioPublico(){
		if(!existeUsuarioPublicoLogado())
			return null;
		
		return (Usuario) getCurrentSession().getAttribute("usuarioPublico");
	}
	
	public void setUsuarioPublico(Usuario usuario){
		getCurrentSession().setAttribute("usuarioPublico", usuario);
	}
	
	public boolean existeUsuarioPublicoLogado(){
		return getCurrentSession() != null && getCurrentSession().getAttribute("usuarioPublico") != null;
	}
	
}