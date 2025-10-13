package br.gov.capes.sucupira.mobile.rs;

import java.util.HashSet;
import java.util.Set;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

import br.gov.capes.sucupira.mobile.exception.DefaultExceptionMapper;

/**
 * 
 * @author Thiago Adelino
 *
 */

@ApplicationPath("/rest")
public class JaxRsActivator extends Application{
	
	@Override
	public Set<Class<?>> getClasses() {
		Set<Class<?>> impls = new HashSet<>();

		impls.add(PerfilUsuarioResource.class);
		impls.add(LogonResource.class);
		impls.add(SolicitacoesResource.class);
		impls.add(DadosGeraisSolicitacaoResource.class);
		impls.add(PropostaProgramaResource.class);
		impls.add(DadosProgramaResource.class);
		impls.add(DocenteResource.class);
		impls.add(DiscenteResource.class);
		impls.add(DefaultExceptionMapper.class);
		return impls;
	}

}
