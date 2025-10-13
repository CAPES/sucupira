package br.gov.capes.sucupira.mobile.rs;

import java.util.List;

import javax.ejb.EJB;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.http.HttpStatus;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.exceptions.SegurancaException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.mobile.dto.PropostaProgramaDTO;
import br.gov.capes.sucupira.mobile.exception.ExceptionMensagem;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;

@Path("/propostaPrograma")
public class PropostaProgramaResource extends SucupiraResource {

	@EJB
	private ProcessadorPropostaPrograma processadorPropostaPrograma;
	
	@Inject
	private PropostaProgramaDao propostaProgramaDao;
	
	@Inject
	private PropostaInstituicaoEnsinoDao propostaInstituicaoEnsinoDao;
	
	@Inject
	private ProReitorDao proReitorDao;
	
	
	@PUT
	@Path("/homologacao/")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response homologar(PropostaProgramaDTO proposta) throws NegocioException, Exception {
		Response response = null; 
		
		String transacao = "portais.proReitor.homologarSolicitacaoCursosNovos";
		
		UsuarioSucupira u = usuarioLogado.getUsuarioSucupira();
		
		try {
			
			if(proposta == null || proposta.getId() == null)
				throw new NegocioException("É necessário informar uma proposta.");
			
			SegurancaUtil.checkTransaction(transacao, u);
			
			List<InstituicaoEnsino> ies = proReitorDao.findInstituicoes(u.getId());
			
			PropostaPrograma pp = propostaProgramaDao.findProjetadoByPrimaryKey(proposta.getId());
			
			if(ValidatorUtil.isEmpty(pp))
				throw new NegocioException("A Proposta não foi encontrada.");
			
			PropostaInstituicaoEnsino pies = propostaInstituicaoEnsinoDao.findPrincipalByProposta(proposta.getId());
			
			if(ValidatorUtil.isEmpty(pies))
				throw new NegocioException("Não foi encontrada Instituição da Proposta.");
			
			if(!ies.contains(pies.getInstituicao()))
				throw new NegocioException("O usuário não possui permissão de realizar a operação.");
			
			PropostaPrograma propostaPrograma = propostaProgramaDao.findProjetadoByPrimaryKey(proposta.getId());
			propostaPrograma.setJustificativa(proposta.getJustificativa());

			processadorPropostaPrograma.homologarProposta(propostaPrograma);
			response = Response.ok().build();
		} catch(SegurancaException se){
			se.printStackTrace();
			response = Response.serverError().entity(new ExceptionMensagem(se.getMessage())).status(HttpStatus.SC_FORBIDDEN).build();
		} catch (NegocioException ne) {
			ne.printStackTrace();
			response = Response.serverError().entity(new ExceptionMensagem(ne.getMessage())).status(HttpStatus.SC_PRECONDITION_FAILED).build();
		} catch (Exception e) {
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}	
	
	
	@PUT
	@Path("/recusar/")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response recursar(PropostaProgramaDTO proposta) throws NegocioException, Exception {
		Response response = null; 
		
		String transacao = "portais.proReitor.homologarSolicitacaoCursosNovos";
		
		UsuarioSucupira u = usuarioLogado.getUsuarioSucupira();
		
		try {
			
			if(proposta == null || proposta.getId() == null)
				throw new NegocioException("É necessário informar uma proposta.");
			
			SegurancaUtil.checkTransaction(transacao, u);
			
			List<InstituicaoEnsino> ies = proReitorDao.findInstituicoes(u.getId());
			
			PropostaPrograma pp = propostaProgramaDao.findProjetadoByPrimaryKey(proposta.getId());
			
			if(ValidatorUtil.isEmpty(pp))
				throw new NegocioException("A Proposta não foi encontrada.");
			
			PropostaInstituicaoEnsino pies = propostaInstituicaoEnsinoDao.findPrincipalByProposta(proposta.getId());
			
			if(ValidatorUtil.isEmpty(pies))
				throw new NegocioException("Não foi encontrada Instituição da Proposta.");
			
			if(!ies.contains(pies.getInstituicao()))
				throw new NegocioException("O usuário não possui permissão de realizar a operação.");
			
			PropostaPrograma propostaPrograma = propostaProgramaDao.findProjetadoByPrimaryKey(proposta.getId());
			propostaPrograma.setJustificativa(proposta.getJustificativa());

			processadorPropostaPrograma.recusarProposta(propostaPrograma);
			response = Response.ok().build();
		} catch(SegurancaException se){
			se.printStackTrace();
			response = Response.serverError().entity(new ExceptionMensagem(se.getMessage())).status(HttpStatus.SC_FORBIDDEN).build();
		} catch (NegocioException ne) {
			ne.printStackTrace();
			response = Response.serverError().entity(new ExceptionMensagem(ne.getMessage())).status(HttpStatus.SC_PRECONDITION_FAILED).build();
		} catch (Exception e) {
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	@PUT
	@Path("/retornar/")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response retornar(PropostaProgramaDTO proposta) throws NegocioException, Exception {
		Response response = null; 
		
		String transacao = "portais.proReitor.homologarSolicitacaoCursosNovos";
		
		UsuarioSucupira u = usuarioLogado.getUsuarioSucupira();
		
		try {
			
			if(proposta == null || proposta.getId() == null)
				throw new NegocioException("É necessário informar uma proposta.");
			
			SegurancaUtil.checkTransaction(transacao, u);
			
			List<InstituicaoEnsino> ies = proReitorDao.findInstituicoes(u.getId());
			
			PropostaPrograma pp = propostaProgramaDao.findProjetadoByPrimaryKey(proposta.getId());
			
			if(ValidatorUtil.isEmpty(pp))
				throw new NegocioException("A Proposta não foi encontrada.");
			
			PropostaInstituicaoEnsino pies = propostaInstituicaoEnsinoDao.findPrincipalByProposta(proposta.getId());
			
			if(ValidatorUtil.isEmpty(pies))
				throw new NegocioException("Não foi encontrada Instituição da Proposta.");
			
			if(!ies.contains(pies.getInstituicao()))
				throw new NegocioException("O usuário não possui permissão de realizar a operação.");
			
			PropostaPrograma propostaPrograma = propostaProgramaDao.findProjetadoByPrimaryKey(proposta.getId());
			propostaPrograma.setJustificativa(proposta.getJustificativa());

			processadorPropostaPrograma.retornarProposta(propostaPrograma);
			response = Response.ok().build();
		} catch(SegurancaException se){
			se.printStackTrace();
			response = Response.serverError().entity(new ExceptionMensagem(se.getMessage())).status(HttpStatus.SC_FORBIDDEN).build();
		} catch (NegocioException ne) {
			ne.printStackTrace();
			response = Response.serverError().entity(new ExceptionMensagem(ne.getMessage())).status(HttpStatus.SC_PRECONDITION_FAILED).build();
		} catch (Exception e) {
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
}
