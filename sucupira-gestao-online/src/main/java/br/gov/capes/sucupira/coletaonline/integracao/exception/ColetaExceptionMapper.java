package br.gov.capes.sucupira.coletaonline.integracao.exception;

import javax.ejb.EJBException;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaError;
import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorInfo;
import br.gov.capes.sucupira.coletaonline.integracao.dto.IntegracaoColetaErrorMessage;

@Provider
public class ColetaExceptionMapper implements ExceptionMapper<Exception> {
	
	private final Logger log = LoggerFactory.getLogger(getClass());
	
	@Context
	private HttpServletRequest request;
	
	public Response toResponse(Exception e) {
		
		log.error("Erro na integração", e);
		
		if (e instanceof AcessoNegadoIntegracaoException) {
			IntegracaoColetaError error = new IntegracaoColetaError("Acesso negado", Status.FORBIDDEN.getStatusCode(), request.getRequestURI());
			error.setErrors(new IntegracaoColetaErrorInfo(e.getMessage()));
			error.getErrors().getErrors().add(((AcessoNegadoIntegracaoException) e).getError());

			return Response.status(Status.FORBIDDEN).type(MediaType.APPLICATION_JSON).entity(error).build();
		}
		
		if (e instanceof NaoEncontradaIntegracaoException) {
			IntegracaoColetaError error = new IntegracaoColetaError("Não encontrado", Status.NOT_FOUND.getStatusCode(), request.getRequestURI());
			error.setErrors(new IntegracaoColetaErrorInfo(e.getMessage()));
			error.getErrors().getErrors().add(((NaoEncontradaIntegracaoException) e).getError());

			return Response.status(Status.NOT_FOUND).type(MediaType.APPLICATION_JSON).entity(error).build();
		}
		
		if (e instanceof DadosInvalidosIntegracaoException) {
			IntegracaoColetaError error = new IntegracaoColetaError("Dados inválidos para integração", Status.BAD_REQUEST.getStatusCode(), request.getRequestURI());
			error.setErrors(((DadosInvalidosIntegracaoException) e).getError());
			return Response.status(Status.BAD_REQUEST).type(MediaType.APPLICATION_JSON).entity(error).build();
		}
		
		if (e instanceof NegocioException) {
			IntegracaoColetaError error = new IntegracaoColetaError("Erro no processo de integração", Status.BAD_REQUEST.getStatusCode(), request.getRequestURI());
			error.setErrors(new IntegracaoColetaErrorInfo(e.getMessage()));
			for (String erro : ((NegocioException) e).getListaMensagens().getMensagens()) {
				error.getErrors().getErrors().add(new IntegracaoColetaErrorMessage(erro, "BUSINESS"));
			}
			return Response.status(Status.BAD_REQUEST).type(MediaType.APPLICATION_JSON).entity(error).build();
		}
		
		if (e instanceof NotFoundException) {
			IntegracaoColetaError error = new IntegracaoColetaError("Não encontrado", Status.NOT_FOUND.getStatusCode(), request.getRequestURI());
			error.setErrors(new IntegracaoColetaErrorInfo("Recurso de integração não encontrado"));
			error.getErrors().getErrors().add(new IntegracaoColetaErrorMessage(e.getMessage()));

			return Response.status(Status.NOT_FOUND).type(MediaType.APPLICATION_JSON).entity(error).build();
		}
		
		if (EJBException.class.isAssignableFrom(e.getClass())) {
			IntegracaoColetaError error = new IntegracaoColetaError("Erro interno da integração", Status.INTERNAL_SERVER_ERROR.getStatusCode(), request.getRequestURI());
			EJBException ex = (EJBException) e; 
			error.setErrors(new IntegracaoColetaErrorInfo(ex.getCausedByException().getMessage()));
			error.getErrors().getErrors().add(new IntegracaoColetaErrorMessage(ex.getCausedByException().toString(), "GLOBAL"));
			return Response.status(Status.INTERNAL_SERVER_ERROR).type(MediaType.APPLICATION_JSON).entity(error).build();
		}
		
		IntegracaoColetaError error = new IntegracaoColetaError("Erro interno da integração", Status.INTERNAL_SERVER_ERROR.getStatusCode(), request.getRequestURI());
		error.setErrors(new IntegracaoColetaErrorInfo(e.getMessage()));
		error.getErrors().getErrors().add(new IntegracaoColetaErrorMessage(e.toString(), "GLOBAL"));
		
		return Response.status(Status.INTERNAL_SERVER_ERROR).type(MediaType.APPLICATION_JSON).entity(error).build();
	}

}