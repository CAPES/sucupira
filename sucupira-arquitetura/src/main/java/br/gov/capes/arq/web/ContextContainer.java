package br.gov.capes.arq.web;

import javax.enterprise.context.ApplicationScoped;
import javax.servlet.ServletContext;

/**
 * Container do Contexto
 * 
 * @author Mário Melo
 *
 */
@ApplicationScoped
public class ContextContainer {

	private ServletContext context;

	public ServletContext getContext() {
		return context;
	}

	public void setContext(ServletContext context) {
		this.context = context;
	}
	
	
}
