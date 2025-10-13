package br.gov.capes.sucupira.coletaonline.integracao.rest;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import br.gov.capes.sucupira.coletaonline.integracao.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.sucupira.coletaonline.integracao.negocio.ProcessadorIntegracaoPosDoc;
import br.gov.capes.sucupirabase.jsf.UsuarioLogadoService;
import br.gov.capes.sucupirabase.seguranca.negocio.ProcessadorLogon;

@Path("/posdocs")
public class PosDocColetaResource {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Inject
    private UsuarioLogadoService usuarioLogadoService;

    @EJB
    private ProcessadorLogon processadorLogon;

    @EJB
    private ProcessadorIntegracaoPosDoc processador;

    @PostConstruct
    public void init() {
        log.debug("Init PosDocColetaResource");
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(final PosDocIntegracaoResquest dto) throws Exception {
        log.info("POST: /posdocs");

        PosDocIntegracaoResponseDto result = processador.create(dto);
        processadorLogon.realizarLogout(usuarioLogadoService.getUsuarioSucupira());
        return Response.status(Status.CREATED).entity(result).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(@PathParam("id") final String id, final PosDocIntegracaoResquest dto) throws Exception {
        log.info("PUT: /posdocs/{}", id);

        PosDocIntegracaoResponseDto result = processador.update(id, dto);
        processadorLogon.realizarLogout(usuarioLogadoService.getUsuarioSucupira());
        return Response.status(Status.OK).entity(result).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") final String id) throws Exception {
        log.info("DELETE: /posdocs/{}", id);

        processador.delete(id);
        processadorLogon.realizarLogout(usuarioLogadoService.getUsuarioSucupira());
        return Response.status(Status.OK).build();
    }

    @GET
    @Path("/types")
    @Produces(MediaType.APPLICATION_JSON)
    public Response types() throws Exception {
        log.info("GET: /posdocs/types");

        PosDocIntegracaoResquest dto = new PosDocIntegracaoResquest();
        return Response.status(Status.OK).entity(dto).build();
    }
}
