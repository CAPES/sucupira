package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.io.Serializable;

public class EventoIndicacaoSubtipoId implements Serializable{

	private static final long serialVersionUID = 2936153266967316741L;

	private long eventoDestaqueId;
	
	private long tipoProducaoId;
	
	private long subtipoProducaoId;
	
	public EventoIndicacaoSubtipoId() {
	}
	
	public EventoIndicacaoSubtipoId(long eventoDestaqueId, long tipoProducaoId, long subtipoProducaoId) {
		this.eventoDestaqueId = eventoDestaqueId;
		this.tipoProducaoId = tipoProducaoId;
		this.subtipoProducaoId = subtipoProducaoId;
	}

	public long getEventoDestaqueId() {
		return eventoDestaqueId;
	}

	public void setEventoDestaqueId(long eventoDestaqueId) {
		this.eventoDestaqueId = eventoDestaqueId;
	}

	public long getTipoProducaoId() {
		return tipoProducaoId;
	}

	public void setTipoProducaoId(long tipoProducaoId) {
		this.tipoProducaoId = tipoProducaoId;
	}

	public long getSubtipoProducaoId() {
		return subtipoProducaoId;
	}

	public void setSubtipoProducaoId(long subtipoProducaoId) {
		this.subtipoProducaoId = subtipoProducaoId;
	}
	
}
