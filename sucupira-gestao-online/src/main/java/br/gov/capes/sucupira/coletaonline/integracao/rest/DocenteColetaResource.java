package br.gov.capes.sucupira.coletaonline.integracao.rest;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;
import javax.servlet.ServletContext;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.integracao.dto.DocenteIntegracaoDto;
import br.gov.capes.sucupira.coletaonline.integracao.dto.DocenteIntegracaoResponseDto;
import br.gov.capes.sucupira.coletaonline.integracao.dto.VinculoDocenteIesIntegracaoDto;
import br.gov.capes.sucupira.coletaonline.integracao.negocio.ProcessadorIntegracaoDocente;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorLogon;

@Path("/docentes")
public class DocenteColetaResource {
	
	private final Logger log = LoggerFactory.getLogger(getClass());
	
	@Context
	private ServletContext context;
	
	@Inject
	private UsuarioLogadoService usuarioLogadoService;
	
	@EJB
	private ProcessadorLogon processadorLogon;
	
	@EJB
	private ProcessadorIntegracaoDocente procesador;
	
	@PostConstruct
	public void init() {
		log.debug("Init");
	}
	
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response create(final DocenteIntegracaoDto dto) throws Exception{
		log.info("POST: /docentes");
		
		DocenteIntegracaoResponseDto result = procesador.create(dto);
		processadorLogon.realizarLogout(usuarioLogadoService.getUsuarioSucupira());
		return Response.status(Status.CREATED).entity(result).build();
	}

	@PUT
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response update(@PathParam("id") final String id, final DocenteIntegracaoDto dto) throws Exception{
		log.info("PUT: /docentes/{}", id);
				
		DocenteIntegracaoResponseDto result = procesador.update(id, dto);
		processadorLogon.realizarLogout(usuarioLogadoService.getUsuarioSucupira());
		return Response.status(Status.OK).entity(result).build();
	}
	
	@DELETE
	@Path("/{id}")
	public Response delete(@PathParam("id") final String id) throws Exception{
		log.info("DELETE: /docentes/{}", id);
				
		procesador.delete(id);
		processadorLogon.realizarLogout(usuarioLogadoService.getUsuarioSucupira());
		return Response.status(Status.OK).build();
	}

	@GET
	@Path("/types")
	@Produces(MediaType.APPLICATION_JSON)
	public Response types() throws Exception{
		log.info("GET: /docentes/types");
				
		DocenteIntegracaoDto dto = new DocenteIntegracaoDto();
		dto.setVinculoDocenteIes(new VinculoDocenteIesIntegracaoDto());
		return Response.status(Status.OK).entity(dto).build();
	}
}
