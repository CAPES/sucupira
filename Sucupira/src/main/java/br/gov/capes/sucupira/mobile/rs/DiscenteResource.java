package br.gov.capes.sucupira.mobile.rs;

import java.io.IOException;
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
import org.codehaus.jackson.JsonGenerationException;
import org.codehaus.jackson.map.JsonMappingException;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.Discente;
import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.mobile.dto.ConsultaDiscenteDTO;
import br.gov.capes.sucupira.mobile.dto.DetalhamentoDiscenteDTO;
import br.gov.capes.sucupira.mobile.dto.DiscenteDTO;
import br.gov.capes.sucupira.mobile.util.JSONProcessor;

/**
 * Entidade responsável pelas validações de dados referente a Discente no mobile Sucupira
 * 
 * @author Thiago Adelino
 *
 */
@Path("/discentes")
public class DiscenteResource extends SucupiraResource {
	
	private static final long GRADUACAO = 1L;
	private static final long MESTRADO_ACADEMICO = 3L;
	private static final long DOUTORADO = 4L;
	private static final long MESTRADO_PROFISSIONAL = 6L;
	
	/** Responsável pelas consultas de Discente */
	@Inject
	private DiscenteDao discenteDao;
	
	@Inject
	private DiscenteSituacaoCursoDao discenteSitCursoDao;
	
	@Inject
	private NomeAbntDao nomeAbntDao;
	/**
	 * Método responsável por recuperar os Discentes pelo programa de Instituição de Ensino
	 * 
	 * @param consultaDiscenteDTO
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@POST
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response getDiscentesByProgramaIes(ConsultaDiscenteDTO consultaDiscenteDTO) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		try{
			Long idPrograma = consultaDiscenteDTO.getIdPrograma();
			Long idIes = consultaDiscenteDTO.getIdIes();
			String nome = consultaDiscenteDTO.getNome();
			Integer ano = Integer.parseInt(""+consultaDiscenteDTO.getAno());
			if(ValidatorUtil.isNotEmpty(idIes) && ValidatorUtil.isNotEmpty(idPrograma)){
				List<Discente> discentes = discenteDao.findGeral
						
						(idIes, idPrograma, nome, null, null, null, null, ano,null, null, null, null);
				if(ValidatorUtil.isNotEmpty(discentes)){
					
					List<DiscenteDTO> discentesDTOs = new ArrayList<DiscenteDTO>();
					for(Discente d : discentes){
						DiscenteDTO dis = new DiscenteDTO();
						dis.parseDiscenteToDTO(d);
						discentesDTOs.add(dis);
					}
					
					response = Response.ok(JSONProcessor.toJSON(discentesDTOs)).build();
				}else{
					response = Response.noContent().build();
				}
			}
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	/**
	 * Método responsável por recuperar o detalhamento de Discente
	 * 
	 * @param idUsuario
	 * @param idDiscente
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/detalheDiscente/{idDiscente}/{ano}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDetalhamentoDiscenteById(@PathParam("idDiscente") Long idDiscente, @PathParam("ano") Long ano) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		try{
			
			if(ano == null)
				ano = Long.parseLong(""+CalendarUtil.getAnoAtual());
			DetalhamentoDiscenteDTO detalhamento = preencherDadosDiscente(idDiscente, ano);
			if(detalhamento == null)
				response = Response.status(HttpStatus.SC_NO_CONTENT).build();
			else
				response = Response.ok(JSONProcessor.toJSON(detalhamento)).build();
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response; 
	}
	
	/**
	 * Método que faz o de-para com os identificadores antigos, para manter a compatibilidade com o módulo Mobile
	 * @param idGrau
	 * @return
	 */
	private Long grauToNivel(Long idGrau){
		
		//Graduação-Bacharelado
		if(idGrau == GrauAcademico.BACHARELADO)
			return GRADUACAO;
		//Mestrado
		if(idGrau == GrauAcademico.MESTRADO_ACADEMICO)
			return MESTRADO_ACADEMICO;
		//Doutorado
		if(idGrau == GrauAcademico.DOUTORADO)
			return DOUTORADO;
		//Mestrado Profissional
		if(idGrau == GrauAcademico.MESTRADO_PROFISSIONAL)
			return MESTRADO_PROFISSIONAL;
		return idGrau;
	}
	
	/**
	 * Método que realiza o preenchimento dos dados do discente com base no identificador e ano
	 * @param idDiscente
	 * @param ano
	 * @return
	 * @throws DAOException
	 */
	private DetalhamentoDiscenteDTO preencherDadosDiscente(long idDiscente, long ano) throws DAOException{
		Discente obj = null;
		obj = discenteDao.findByPrimaryKey(Discente.class, idDiscente);
		if(obj == null)
			return null;
		if(obj.getPessoa().getPais()!= null &&  
				ValidatorUtil.isEmpty(obj.getPessoa().getPais().getNmNacionalidade())) {
			obj.getPessoa().getPais().setNmNacionalidade(obj.getPessoa().getPais().getNmPais());
		}		
		
		obj.setDataMatricula(CalendarUtil.setHoraMinutos(discenteSitCursoDao.findDataMatriculaDiscente(obj.getId()), "00:00"));
		
		//TrabalhoConclusaoOrientador trab = trabConcDao.findByDiscente(obj.getId());
		List<NomeAbnt> abreviaturas = nomeAbntDao.findProjetadoByPessoaFisica(obj.getPessoa().getId());
		
		DetalhamentoDiscenteDTO dto = new DetalhamentoDiscenteDTO();
		dto.setIdDiscente(obj.getId());
		dto.setNomeDiscente(obj.getNome());
		dto.setNomeIes(obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getNomeSigla());
		dto.setNomePrograma(obj.getPrograma().getDescricao());
		dto.setAbreviaturas(new ArrayList<String>());
		
		for(NomeAbnt nome: abreviaturas){
			dto.getAbreviaturas().add(nome.getNmAbreviadoAbnt());
		}
		if(obj.getPessoa().getPais()!= null)
			dto.setNacionalidade(obj.getPessoa().getPais().getNmNacionalidade());
		
		//DADOS INSTITUCIONAIS
		if(obj.getCurso()!= null){
			dto.setNomeCurso(obj.getCurso().getNome());
			dto.setIdNivel(grauToNivel(obj.getCurso().getGrauAcademico().getId()));
			dto.setNomeNivel(obj.getCurso().getGrauAcademico().getDenominacao());
		}
		
		DiscenteSituacaoCurso dsc = discenteSitCursoDao.findByDiscenteAno(idDiscente, ano);
		dto.setIdSituacao(dsc.getDiscenteSituacao().getId());
		dto.setNomeSituacao(dsc.getDiscenteSituacao().getDenominacao());
		dto.setDataMatricula(CalendarUtil.setHoraMinutos(obj.getDataMatricula(), "00:00"));
		obj.setOrientadores(discenteDao.findOrientadores(obj.getId()));
		for(Orientacao o: obj.getOrientadores()){
			if(o.isInPrincipal()){
				dto.setNomeOrientador(o.getPessoaOrientador().getNmPessoa());
				dto.setNomeCategoriaOrientador(TipoRelacionamentoPessoa.getTipoDescricao(o.getRelacionamentoOrientador().getTipoRelacionamento().getId()));
				
				if(o.getInicio()!=null)
					dto.setDataInicioOrientacao(CalendarUtil.setHoraMinutos(o.getInicio(), "00:00"));
				if(o.getFim()!=null)
					dto.setDataFimOrientacao(CalendarUtil.setHoraMinutos(o.getFim(), "00:00"));
				dto.setPrincipal(o.isInPrincipal());
				break;
			}
		}
		return dto;
	}
}