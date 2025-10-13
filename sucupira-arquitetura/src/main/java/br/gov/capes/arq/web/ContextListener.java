package br.gov.capes.arq.web;

import javax.inject.Inject;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Listener do Contexto
 * 
 * @author Mário Melo
 *
 */
@WebListener
public class ContextListener implements ServletContextListener{
	
	/** Representa o container de contexto */
	@Inject
	private ContextContainer container;
	
	@Override
	public void contextInitialized(ServletContextEvent event) {
		container.setContext(event.getServletContext());
	}
	
	@Override
	public void contextDestroyed(ServletContextEvent event) {
	}
}
