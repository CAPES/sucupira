package br.gov.capes.sucupira.lattes.negocio;

import javax.xml.bind.Unmarshaller;

import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class PacoteAtualizacaoLattes {
	
	private UsuarioSucupira usuario;

	private String emailErro;

	private Unmarshaller unmarshaller;

	public UsuarioSucupira getUsuario() {
		return usuario;
	}

	public void setUsuario(UsuarioSucupira usuario) {
		this.usuario = usuario;
	}

	public String getEmailErro() {
		return emailErro;
	}

	public void setEmailErro(String emailErro) {
		this.emailErro = emailErro;
	}

	public Unmarshaller getUnmarshaller() {
		return unmarshaller;
	}

	public void setUnmarshaller(Unmarshaller unmarshaller) {
		this.unmarshaller = unmarshaller;
	}
	
}