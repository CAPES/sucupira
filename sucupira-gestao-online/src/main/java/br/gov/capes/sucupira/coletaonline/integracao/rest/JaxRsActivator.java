package br.gov.capes.sucupira.coletaonline.integracao.rest;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import br.gov.capes.sucupira.coletaonline.integracao.exception.ColetaExceptionMapper;

@ApplicationPath("/rest/coleta")
public class JaxRsActivator extends Application{
	
	@Override
	public Set<Class<?>> getClasses() {
		Set<Class<?>> impls = new HashSet<>();

		impls.add(DocenteColetaResource.class);
		impls.add(DiscenteColetaResource.class);
		impls.add(PosDocColetaResource.class);
		impls.add(ColetaExceptionMapper.class);
		return impls;
	}

}