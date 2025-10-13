package br.gov.capes.arq.jsf.context;

import java.lang.annotation.Annotation;
import java.util.Map;

import javax.enterprise.context.spi.Context;
import javax.enterprise.context.spi.Contextual;
import javax.enterprise.context.spi.CreationalContext;
import javax.enterprise.inject.spi.Bean;
import javax.faces.component.UIViewRoot;
import javax.faces.context.FacesContext;

/**
 * Entidade responsável pelo contexto
 * 
 * @author Mário Melo
 *
 */
public class ViewContext implements Context {

	public Class<? extends Annotation> getScope() {
		return ViewScoped.class;
	}


	public boolean isActive() {
		return true;
	}

	@SuppressWarnings("unchecked")
	private <T> Map<String,T> getViewMap() {
		FacesContext fctx = FacesContext.getCurrentInstance();
		UIViewRoot viewRoot = fctx.getViewRoot();
		return (Map<String, T>) viewRoot.getViewMap(true);
	}

	@Override
	public <T> T get(Contextual<T> contextual) {
		Bean<T> bean = (Bean<T>) contextual;
		
		Map<String,T> viewMap = getViewMap();
		if(viewMap.containsKey(bean.getName())) {
			return (T) viewMap.get(bean.getName());
		} else {
			return null;
		}
	}


	@Override
	public <T> T get(Contextual<T> contextual, CreationalContext<T> creationalContext) {
		Bean<T> bean = (Bean<T>) contextual;
		Map<String,T> viewMap = getViewMap();
		if(viewMap.containsKey(bean.getName())) {
			return (T) viewMap.get(bean.getName());
		} else {
			T t = bean.create(creationalContext);
			viewMap.put(bean.getName(), t);
			return t;
		}
	}
}
