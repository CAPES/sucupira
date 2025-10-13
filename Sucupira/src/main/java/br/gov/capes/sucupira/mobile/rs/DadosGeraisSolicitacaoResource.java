package br.gov.capes.sucupira.mobile.rs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.codehaus.jackson.JsonGenerationException;
import org.codehaus.jackson.map.JsonMappingException;

import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.mobile.dto.QuantitativoSolPendenteDTO;
import br.gov.capes.sucupira.mobile.util.JSONProcessor;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Entidade responsável pelas validações de dados de solicitações de Dados Gerais
 * 
 * @author Thiago Adelino
 *
 */
@Path("/dadosGeraisSolicitacao")
public class DadosGeraisSolicitacaoResource extends SucupiraResource{

	protected static final long SOLICITACAO_CURSOS_NOVOS = 0;
	
	/** Responsável pelas consultas de propostas de programa de pós-graduação */
	@Inject
	private PropostaProgramaDao propostaDao;
	
	/** Responsável pela consulta de solicitações de coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	/** Responsável pelas consultas referente a Instituição de Ensino */
	@Inject
	private InstituicaoEnsinoDao daoIes;
	
	/**
	 * Método responsável em recuperar os quantitativos de homologação
	 * 
	 * @param idUsuario
	 * @param idIes
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/quantitativosHomologacao/{usuario}/{ies}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getQuantitativosHomologacao (@PathParam("usuario") Long idUsuario, @PathParam("ies") Long idIes) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		
		Map<Long,Long> quantitativos = new HashMap<Long,Long>();
		
		InstituicaoEnsino ies = daoIes.findByIdInstituicaoEnsino(idIes);
		
		if (ValidatorUtil.isNotEmpty(ies)){
		
			List<InstituicaoEnsino> listaIes = new ArrayList<InstituicaoEnsino>();
			listaIes.add(ies);
			
			quantitativos.put(SOLICITACAO_CURSOS_NOVOS, propostaDao.qtdSolicitacoesPropostaCursosNovos(true, listaIes, TipoSituacaoProposta.ENVIADA));
			quantitativos.put(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, listaIes));
			quantitativos.put(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_AREA_BASICA, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_AREA_BASICA, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_NOME_CURSO, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_CURSO, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, listaIes));
			
			response = Response.ok(JSONProcessor.toJSON(quantitativos)).build();
		} else {
			response = Response.serverError().entity("A Instituição de Ensino informada não existe.").status(Status.INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	
	/**
	 * Método responsável em recuperar os quantitativos de homologação
	 * 
	 * @param idUsuario
	 * @param idIes
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/quantitativosSolicitacoesPendentes/{usuario}/{ies}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getQuantitativosSolicitacoesPendentes (@PathParam("usuario") Long idUsuario, @PathParam("ies") Long idIes) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		
		List<QuantitativoSolPendenteDTO> qts = new ArrayList<QuantitativoSolPendenteDTO>();
		Map<Long, Long> quantitativos = new HashMap<Long, Long>();
		InstituicaoEnsino ies = daoIes.findByIdInstituicaoEnsino(idIes);
		
		if (ValidatorUtil.isNotEmpty(ies)){
		
			List<InstituicaoEnsino> listaIes = new ArrayList<InstituicaoEnsino>();
			listaIes.add(ies);
			
			quantitativos.put(SOLICITACAO_CURSOS_NOVOS, propostaDao.qtdSolicitacoesPropostaCursosNovos(true, listaIes, TipoSituacaoProposta.ENVIADA));
			quantitativos.put(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, listaIes));
			quantitativos.put(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_AREA_BASICA, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_AREA_BASICA, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_NOME_CURSO, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_CURSO, listaIes));
			quantitativos.put(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, dao.qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, listaIes));
			
			for(Long l: quantitativos.keySet()){
				
				QuantitativoSolPendenteDTO qtSol = new QuantitativoSolPendenteDTO();
				qtSol.setCodigo(l);
				qtSol.setQuantitativo(quantitativos.get(l));
				
				qts.add(qtSol);
			}
			
			response = Response.ok(JSONProcessor.toJSON(qts)).build();
		} else {
			response = Response.serverError().entity("A Instituição de Ensino informada não existe.").status(Status.INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	/**
	 * Método responsável por recuperar os tipos de solicitação de programa
	 * 
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/tiposSolicitacao")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getTiposSoliciatacao () throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		
		Map<Long,String> tipos = new HashMap<Long,String>();
		
		tipos.put(SOLICITACAO_CURSOS_NOVOS, "SOLICITAÇÃO DE CURSOS NOVOS");
		tipos.put(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, "INÍCIO DE FUNCIONAMENTO DE CURSO");
		tipos.put(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, "DESATIVAÇÃO DE CURSO OU PROGRAMA");
		tipos.put(TipoSolicitacao.MUDANCA_AREA_BASICA, "MUDANÇA DE ÁREA BÁSICA");
		tipos.put(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, "MUDANÇA DE DATA DE INÍCIO DE CURSO");
		tipos.put(TipoSolicitacao.MUDANCA_NOME_CURSO, "MUDANÇA DE NOME DE CURSO");
		tipos.put(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, "MUDANÇA DE NOME DE PROGRAMA");
		
		response = Response.ok(JSONProcessor.toJSON(tipos)).build();
		
		return response;
	}
}
