package br.gov.capes.sucupira.mobile.arq;

import javax.enterprise.context.RequestScoped;

import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

@RequestScoped
public class UsuarioLogadoService {
	
	private UsuarioSucupira usuarioSucupira;

	public UsuarioLogadoService(){
		
	}

	public UsuarioSucupira getUsuarioSucupira() {
		return usuarioSucupira;
	}

	public void setUsuarioSucupira(UsuarioSucupira usuarioSucupira) {
		this.usuarioSucupira = usuarioSucupira;
	}
	
}
