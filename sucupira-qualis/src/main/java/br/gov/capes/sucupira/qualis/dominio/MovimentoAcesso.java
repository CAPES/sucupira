package br.gov.capes.sucupira.qualis.dominio;

import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public abstract class MovimentoAcesso {
	
	protected EventoClassificacao evento;
	
	protected AreaAvaliacao area;
	
	protected FaseEventoArea fase;
	
	protected boolean marcarTodos;
	
	protected UsuarioSucupira usuario;

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public FaseEventoArea getFase() {
		return fase;
	}

	public void setFase(FaseEventoArea fase) {
		this.fase = fase;
	}

	public boolean isMarcarTodos() {
		return marcarTodos;
	}

	public void setMarcarTodos(boolean marcarTodos) {
		this.marcarTodos = marcarTodos;
	}

	public UsuarioSucupira getUsuario() {
		return usuario;
	}

	public void setUsuario(UsuarioSucupira usuario) {
		this.usuario = usuario;
	}
	
}