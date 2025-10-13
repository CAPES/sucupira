package br.gov.capes.sucupira.mobile.exception;

import java.io.PrintWriter;
import java.io.StringWriter;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.WebServiceException;

/**
 * 
 * @author Thiago Adelino
 *
 */
public class DefaultExceptionMapper implements ExceptionMapper<Exception> {

	public Response toResponse(Exception e) {
		
		StringWriter errors = new StringWriter();
		e.printStackTrace(new PrintWriter(errors));

		if(e instanceof WebServiceException){
			return Response.status(Status.INTERNAL_SERVER_ERROR).entity(errors.toString()).build();
		} else if (e instanceof NegocioException)
			return Response.serverError().entity(e.getMessage()).build();
		
		return Response.status(Status.FORBIDDEN).entity(errors.toString()).build();
	}

}