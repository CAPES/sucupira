package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.io.Serializable;

import javax.validation.constraints.Min;

public class EventoIndicacaoAnoId implements Serializable {

	private static final long serialVersionUID = 7861805753123909634L;

	private long eventoDestaqueId;
	
	@Min(value=1900, message = "O ano-base deve possuir valor superior a 1900.")
	private int anoBase;
	
	public EventoIndicacaoAnoId() {
	}
	
	public EventoIndicacaoAnoId(long eventoDestaqueId, int anoBase) {
		this.eventoDestaqueId = eventoDestaqueId;
		this.anoBase = anoBase;
	}

	public long getEventoDestaqueId() {
		return eventoDestaqueId;
	}

	public void setEventoDestaqueId(long eventoDestaqueId) {
		this.eventoDestaqueId = eventoDestaqueId;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}
	
}
