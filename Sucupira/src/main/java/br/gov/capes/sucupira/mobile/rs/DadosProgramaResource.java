package br.gov.capes.sucupira.mobile.rs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.http.HttpStatus;
import org.codehaus.jackson.JsonGenerationException;
import org.codehaus.jackson.map.JsonMappingException;

import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.jsf.DiscenteHelper;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaTipoRegimeLetivoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaTipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoRegimeLetivo;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.mobile.dto.DetalhamentoProgramaDTO;
import br.gov.capes.sucupira.mobile.dto.InformacoesConsolidadasIESDTO;
import br.gov.capes.sucupira.mobile.dto.ProgramaDTO;
import br.gov.capes.sucupira.mobile.util.JSONProcessor;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * Entidade responsável pelas validações de dados referente a Dados de Programa no mobile
 * Sucupira
 * 
 * @author Thiago Adelino
 *
 */

@Path("/dadosPrograma")
public class DadosProgramaResource  extends SucupiraResource{

	/** Responsável pelas consultas de programa de pós-graduação */
	@Inject
	private ProgramaDao programaDao;
	
	@Inject
	private ProgramaTipoRegimeLetivoDao programaTipoRegimeLetivoDao;
	
	@Inject
	private CoordenadorProgramaDao coordenadorPpgDao;
	
	/**
	 * Método responsável por recuperar programas de pós-graduação de acordo com a 
	 * Instituição de Ensino
	 * 
	 * @param idIes
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/programas/{ies}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getProgramasByIes(@PathParam("ies") Long idIes) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		try{
			if(ValidatorUtil.isNotEmpty(idIes)){
				List<Programa> programas = programaDao.findByIES(idIes);
				Map<Long, List<Curso>> mapa = BeanUtil.getBean(CursoDao.class).buscarCursosConceitoByPrograma(programas);
				
				if(ValidatorUtil.isNotEmpty(programas)){
					List<ProgramaDTO> programasDTOs = new ArrayList<ProgramaDTO>();
					for(Programa p : programas){
						ProgramaDTO prog = new ProgramaDTO();
						prog.parseProgramaToDTO(p, mapa.get(p.getId()));
						programasDTOs.add(prog);
					}
					
					response = Response.ok(JSONProcessor.toJSON(programasDTOs)).build();
				}
			}
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	@GET
	@Path("/informacoesconsolidadas/{ies}/{ano}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getInformacoesConsolidadasByIes(@PathParam("ies") Long idIes, @PathParam("ano") int ano) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		try{
			
			if(ValidatorUtil.isNotEmpty(idIes)){
				InformacoesConsolidadasIESDTO dto = new InformacoesConsolidadasIESDTO();
				
				List<Long> idsProgramas = SucupiraUtil.getIdsObjetos(programaDao.findByIES(idIes));

				dto.setProgramas(((Integer)idsProgramas.size()).longValue());
				
				List<InstituicaoEnsino> listaIes = new ArrayList<InstituicaoEnsino>();
				InstituicaoEnsino ies = new InstituicaoEnsino();
				ies.setId(idIes);
				listaIes.add(ies);
				
				Long nrPendencias = 0L;
				
				nrPendencias += BeanUtil.getBean(PropostaProgramaDao.class).qtdSolicitacoesPropostaCursosNovos(true, listaIes, TipoSituacaoProposta.ENVIADA);
				nrPendencias += BeanUtil.getBean(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO, listaIes);
				nrPendencias += BeanUtil.getBean(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, listaIes);
				nrPendencias += BeanUtil.getBean(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_AREA_BASICA, listaIes);
				nrPendencias += BeanUtil.getBean(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, listaIes);
				nrPendencias += BeanUtil.getBean(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_CURSO, listaIes);
				nrPendencias += BeanUtil.getBean(SolicitacaoCoordenadorDao.class).qtdSolicitacoesPendentesHomologacaoProReitor(TipoSolicitacao.MUDANCA_NOME_PROGRAMA, listaIes);
				
				dto.setPendencias(nrPendencias);
				
				dto.setDiscentes(BeanUtil.getBean(DiscenteDao.class).getQuantidadeDiscenteByPrograma(idIes, idsProgramas, ano));
				dto.setDocentes(BeanUtil.getBean(DocenteRelacionamentoCategoriaDao.class).getQuantidadeDocentesByPrograma(idIes, idsProgramas, ano));

				
				response = Response.ok(JSONProcessor.toJSON(dto)).build();
			}
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	
	
	
	/**
	 * Método responsável por recuperar os dados de programa
	 * 
	 * @param idPrograma
	 * @param ano
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/detalhe/{idPrograma}/{ano}")
	public Response getDadosPrograma(@PathParam("idPrograma") Long idPrograma, @PathParam("ano") int ano) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		try{
			if(ValidatorUtil.isNotEmpty(idPrograma)&&ValidatorUtil.isNotEmpty(ano)){
				Programa p = programaDao.findByPrimaryKey(Programa.class, idPrograma);
				if(ValidatorUtil.isNotEmpty(p)){
					
					DiscenteHelper.gerarFluxoDiscente(p, ano);
					CoordenadorPrograma cp = coordenadorPpgDao.findCoordenadorProgramaVigenteByProgramaIes(idPrograma, 0, null);
					
					String nmTipoRegimeLetivo = getNmTipoRegimeLetivoPrograma(ano, p);
					
					Map<Long, String> conceitos = BeanUtil.getBean(CursoDao.class).findMapaCursoConceito(p.getCursos());
					
					DetalhamentoProgramaDTO dto = new DetalhamentoProgramaDTO();
					dto.parseProgramaToDetalhamentoDTO(p, nmTipoRegimeLetivo, conceitos);
					dto.setNomeCoordenador("");
					
					if(!ValidatorUtil.isEmpty(cp)){
						dto.setNomeCoordenador(cp.getPessoa().getNmPessoa());
					}
					
					response = Response.ok(JSONProcessor.toJSON(dto)).build();
				}
			}
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response; 
	}

	/**
	 * Retorna o nome to {@link TipoRegimeLetivo} do Programa
	 * @param ano
	 * @param p
	 * @return
	 */
	private String getNmTipoRegimeLetivoPrograma(int ano, Programa p) {
		if(ano <= 0){
			ano = CalendarUtil.getAnoAtual();
		}
		ProgramaTipoRegimeLetivo pt = programaTipoRegimeLetivoDao.findByProgramaAno(p.getId(), ano);
		if(pt != null){
			return pt.getTipoRegimeLetivo().getDenominacao();
		}
		return "";
	}
}