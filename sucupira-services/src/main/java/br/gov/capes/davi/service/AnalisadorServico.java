package br.gov.capes.davi.service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import org.jboss.resteasy.annotations.providers.multipart.MultipartForm;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataOutput;

import br.gov.capes.davi.dto.ModeloAnaliseDTO;
import br.gov.capes.davi.dto.ModeloTipoAnaliseDTO;
import br.gov.capes.davi.dto.SolicitacaoAnaliseFichaDTO;
import br.gov.capes.davi.dto.SolicitacaoNovaPerguntaDTO;

public interface AnalisadorServico {
	
	@GET
	@Path("/base-conhecimento/list")
	@Produces(MediaType.APPLICATION_JSON)
	public List<Map<String, Object>> getAllBaseConhecimento(@HeaderParam("Authorization") String token);
	
	@GET
	@Path("/base-conhecimento/{id}/arquivos")
	@Produces(MediaType.APPLICATION_JSON)
	public List<Map<String, Object>> getArquivosBaseConhecimento(@PathParam("id") long id, @HeaderParam("Authorization") String token);
	
	@PUT
	@Path("/base-conhecimento/{id}/arquivos")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	public void addArquivosBaseConhecimento(@PathParam("id") long id, @QueryParam("tipoDocumentoId") long tipoDocumentoId, @MultipartForm MultipartFormDataOutput arquivo, @HeaderParam("Authorization") String token);
	
	@DELETE
	@Path("/base-conhecimento/{id}/arquivos/{documentoId}")
	public void deleteArquivosBaseConhecimento(@PathParam("id") long id, @PathParam("documentoId") long documentoId, @HeaderParam("Authorization") String token);
	
	@GET
	@Path("/base-conhecimento/{id}/arquivos/{documentoId}/download")
	@Produces(MediaType.APPLICATION_OCTET_STREAM)
	public InputStream downloadArquivosBaseConhecimento(@PathParam("id") long id, @PathParam("documentoId") long documentoId, @HeaderParam("Authorization") String token);
	
	@GET
	@Path("/modelos-tipo-analise/modelos-analise/{modeloAnaliseId}/tipos-analise/{tipoAnaliseId}/bases-conhecimento")
	@Produces(MediaType.APPLICATION_JSON)
	public Map<String, Object> getBaseConhecimentoModeloTipoAnalise(@PathParam("modeloAnaliseId") long modeloAnaliseId, @PathParam("tipoAnaliseId") long tipoAnaliseId, @HeaderParam("Authorization") String token);
	
	@PUT
	@Path("/modelos-tipo-analise/modelos-analise/{modeloAnaliseId}/tipos-analise/{tipoAnaliseId}/bases-conhecimento/{id}/vincula")
	public void vinculaBaseConhecimentoModeloTipoAnalise(@PathParam("id") long id, @PathParam("modeloAnaliseId") long modeloAnaliseId, @PathParam("tipoAnaliseId") long tipoAnaliseId, @HeaderParam("Authorization") String token);
	
	@PUT
	@Path("/modelos-tipo-analise/modelos-analise/{modeloAnaliseId}/tipos-analise/{tipoAnaliseId}/bases-conhecimento/{id}/desvincula")
	public void desvinculaBaseConhecimentoModeloTipoAnalise(@PathParam("id") long id, @PathParam("modeloAnaliseId") long modeloAnaliseId, @PathParam("tipoAnaliseId") long tipoAnaliseId, @HeaderParam("Authorization") String token);
	
	@POST
	@Path("/solicitacoes-analise/{id}/modelo-tipo-analise/{modeloTipoId}/chat")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Map<String, Object> solicitarNovaPergunta(@PathParam("id") long id, @PathParam("modeloTipoId") long modeloTipoId, SolicitacaoNovaPerguntaDTO novaPergunta, @HeaderParam("Authorization") String token);
	
	@POST
	@Path("/solicitacoes-analise/arquivo")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	public Map<String, Object> solicitarAnaliseArquivo(@MultipartForm MultipartFormDataOutput solicitacao, @HeaderParam("Authorization") String token);
	
	@POST
	@Path("/solicitacoes-analise")
	@Produces("application/json")
	@Consumes("application/json")
	public Map<String, Object> solicitarAnalise(SolicitacaoAnaliseFichaDTO analiseFichaDTO, @HeaderParam("Authorization") String token);
	
	@PUT
	@Path("/solicitacoes-analise/{id}")
	@Produces("application/json")
	@Consumes("application/json")
	public Map<String, Object> atualizaSolicitacaoAnalise(@PathParam("id") long id, SolicitacaoAnaliseFichaDTO analiseFichaDTO, @HeaderParam("Authorization") String token);
	
	@GET
	@Path("/solicitacoes-analise/{id}/possivel-atualizacao")
	@Produces("application/json")
	public Map<String, Object> possivelAtualizaSolicitacaoAnalise(@PathParam("id") long id, @HeaderParam("Authorization") String token);
	
	@GET
	@Path("/dados-analise/list")
	@Produces("application/json")
	@Consumes("application/json")
	public List<Map<String, Object>> dadosAnalise(@QueryParam("query") String query);
	
	@GET
	@Path("/tipos-analise/list")
	@Produces("application/json")
	@Consumes("application/json")
	public List<Map<String, Object>> tiposAnalise(@QueryParam("query") String query, @HeaderParam("Authorization") String token);
	
	@GET
	@Path("/modelos-analise/{id}")
	@Produces("application/json")
	@Consumes("application/json")
	public Map<String, Object> getOneModeloAnalise(@PathParam("id") long id, @HeaderParam("Authorization") String token);
	
	@PUT
	@Path("/modelos-analise/{id}")
	@Produces("application/json")
	@Consumes("application/json")
	public Map<String, Object> alteraModeloAnalise(@PathParam("id") long id, @HeaderParam("Authorization") String token, ModeloAnaliseDTO dto);
	
	@PUT
	@Path("/modelos-analise/{id}/adiciona-sentenca-modelo")
	@Produces("application/json")
	@Consumes("application/json")
	public Map<String, Object> adicionaSentencaModelo(@PathParam("id") long id, @HeaderParam("Authorization") String token, Map<String,List<String>> dto);
	
	@POST
	@Path("/modelos-analise")
	@Produces("application/json")
	@Consumes("application/json")
	public Map<String, Object> criaModeloAnalise(@HeaderParam("Authorization") String token, ModeloAnaliseDTO dto);
	
	@GET
	@Path("/modelos-analise/list")
	@Produces("application/json")
	@Consumes("application/json")
	public List<Map<String, Object>> modelosAnaliseList(@QueryParam("query") String query, @HeaderParam("Authorization") String token);
	
	@GET
	@Path("/modelos-tipo-analise/list")
	@Produces("application/json")
	@Consumes("application/json")
	public List<Map<String, Object>> modelosTipoAnaliseList(@QueryParam("query") String query, @HeaderParam("Authorization") String token);
	
	@POST
	@Path("/modelos-tipo-analise")
	@Produces("application/json")
	@Consumes("application/json")
	public Map<String, Object> criaModelosTipoAnalise(@HeaderParam("Authorization") String token, ModeloTipoAnaliseDTO dto);
}