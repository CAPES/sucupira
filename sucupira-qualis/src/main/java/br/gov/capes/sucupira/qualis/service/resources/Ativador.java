package br.gov.capes.sucupira.qualis.service.resources;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@ApplicationPath("/rest/qualis")
public class Ativador extends Application{
	
	@Override
	public Set<Class<?>> getClasses() {
		Set<Class<?>> impls = new HashSet<>();
		
		impls.add(QualisPeriodicosResource.class);
		
		return impls;
	}
	
}