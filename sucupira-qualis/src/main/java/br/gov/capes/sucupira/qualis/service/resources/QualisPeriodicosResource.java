package br.gov.capes.sucupira.qualis.service.resources;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.http.HttpStatus;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.service.dao.ClassificacaoVeiculoServiceDao;
import br.gov.capes.sucupira.qualis.service.dto.ClassificacaoVeiculoDTO;

/**
 * 
 *
 * @author Thalisson Muriel
 *
 */
@Path("/periodicos")
public class QualisPeriodicosResource{
	
	@Inject
	private ClassificacaoVeiculoServiceDao dao;
	
	@GET
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Path("/classificacoes/producoes/{idProducao}")
	public Response getClassificacoesByProducao(@PathParam("idProducao") Long idProducao) throws Exception{
		Response response = null;
		
		try {
			List<Long> idsProducao = new ArrayList<Long>();
			idsProducao.add(idProducao);
			
			List<ClassificacaoVeiculoDTO> lista = dao.findClassificacoesByProducoes(idsProducao);
			
			if(ValidatorUtil.isNotEmpty(lista))
				response = Response.ok(lista).type(MediaType.APPLICATION_JSON).build();
			else
				response = Response.noContent().build();
		} catch(Exception e) {
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		
		return response;
	}
	
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Path("/classificacoes/producoes")
	public Response getClassificacoesByProducoes(List<Long> idsProducao) throws Exception{
		Response response = null;
		
		try {
			List<ClassificacaoVeiculoDTO> classificacoes = dao.findClassificacoesByProducoes(idsProducao);
			
			if(ValidatorUtil.isNotEmpty(classificacoes))
				response = Response.ok(classificacoes).type(MediaType.APPLICATION_JSON).build();
			else
				response = Response.noContent().build();
		} catch(Exception e) {
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		
		return response;
	}
	
}