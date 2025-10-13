package br.gov.capes.sucupira.publico.executor;

import java.util.HashMap;

import javax.inject.Inject;

import org.jboss.weld.context.bound.BoundRequestContext;

public abstract class ExecutorQuantitativo implements Runnable {
	
	@Inject
	protected BoundRequestContext context;
	
	long ano;
	long idIes;
	long idPrograma;
	
	ObserverQuantitativo observer;

	@Override
	public void run() {
		HashMap<String, Object> map = new HashMap<String, Object>();
		
		try {
			context.associate(map);
			context.activate();
			executaConsulta();
		} finally {
			context.invalidate();
			context.deactivate();
			context.dissociate(map);
		}
	}
	
	public abstract void executaConsulta();

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
	}

	public long getIdIes() {
		return idIes;
	}

	public void setIdIes(long idIes) {
		this.idIes = idIes;
	}

	public long getIdPrograma() {
		return idPrograma;
	}

	public void setIdPrograma(long idPrograma) {
		this.idPrograma = idPrograma;
	}

	public ObserverQuantitativo getObserver() {
		return observer;
	}

	public void setObserver(ObserverQuantitativo observer) {
		this.observer = observer;
	}
		
}
