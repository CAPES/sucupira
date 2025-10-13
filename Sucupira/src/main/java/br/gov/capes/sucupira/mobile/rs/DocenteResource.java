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
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dao.VinculoEmpregoDao;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TituloPessoaFisica;
import br.gov.capes.sucupira.coletaonline.dao.CategoriaDocenteDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteRelacionamentoCategoriaDao;
import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteRelacionamentoCategoria;
import br.gov.capes.sucupira.coletaonline.dominio.QuantitativoDocente;
import br.gov.capes.sucupira.coletaonline.jsf.QuantitativoHelper;
import br.gov.capes.sucupira.mobile.dto.ConsultaDocenteDTO;
import br.gov.capes.sucupira.mobile.dto.DetalhamentoDocenteDTO;
import br.gov.capes.sucupira.mobile.dto.DocenteDTO;
import br.gov.capes.sucupira.mobile.util.JSONProcessor;

/**
 * Entidade responsável pelas validação de dados de Docente no mobile Sucupira
 * 
 * @author Thiago Adelino
 *
 */

@Path("/docentes")
public class DocenteResource extends SucupiraResource {

	/** Responsável pela consulta referente ao relacionamento categoria Docente */
	@Inject
	private DocenteRelacionamentoCategoriaDao docenteDao;
	@Inject
	private CategoriaDocenteDao daoCategoriaDocente;
	@Inject
	private VinculoEmpregoDao vinculoEmpregoDao;
	@Inject
	private CorreioEletronicoDao correioEletronicoDao;
	@Inject
	private NomeAbntDao nomeAbntDao;
	@Inject
	private TituloPessoaFisicaDao tituloPessoaFisicaDao;

	/**
	 * Método responsável em recuperar o Docente pelo programa de pós-graduação da Instituição
	 * Ensino
	 * 
	 * @param consultaDocenteDTO
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@POST
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response getDocentesByProgramaIes(ConsultaDocenteDTO consultaDocenteDTO) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		
		try{
			Long idPrograma = consultaDocenteDTO.getIdPrograma();
			Long idIes = consultaDocenteDTO.getIdIes();
			String nome = consultaDocenteDTO.getNome();
			Integer ano = Integer.parseInt(""+consultaDocenteDTO.getAno());
			
			if(ValidatorUtil.isNotEmpty(idPrograma)){
				
				List<DocenteRelacionamentoCategoria> docentes = docenteDao.buscaDocentesComProgramaInstituicao(	ano, 
						idPrograma, 
						nome, 
						0, 
						(idIes==null)?0:idIes, 
						null);
				if(ValidatorUtil.isNotEmpty(docentes)){
					
					List<DocenteDTO> docentesDTOs = new ArrayList<DocenteDTO>();
					for(DocenteRelacionamentoCategoria d : docentes){
						DocenteDTO doc = new DocenteDTO();
						doc.parseDocenteToDTO(d);
						docentesDTOs.add(doc);
					}
					
					response = Response.ok(JSONProcessor.toJSON(docentesDTOs)).build();
				}
			}
			
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	/**
	 * Método responsável por recuperar o detalhamento de Docente
	 * 
	 * @param idUsuario
	 * @param idDocente
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/detalheDocente/{idDocente}/{ano}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDetalhamentoDocenteById(@PathParam("ano") Long ano, @PathParam("idDocente") Long idDocente) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		try{
			DetalhamentoDocenteDTO dto  = preencherDetalhesDocente(idDocente, ano);
			response = Response.ok(JSONProcessor.toJSON(dto)).build();
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response; 
	}
	
	
	public DetalhamentoDocenteDTO preencherDetalhesDocente(long idDocente, long ano) throws DAOException{
		Docente obj = docenteDao.findByPrimaryKey(Docente.class, idDocente);
		
		obj.setPessoaFisica(new PessoaFisica());
		obj.setCategoriaDocente(daoCategoriaDocente.findByDocenteAno(obj.getId(), ano));	
		//obj.setCategorias(daoCategoriaDocente.findByField(DocenteRelacionamentoCategoria.class, "docente.id", obj.getId(), "dtInicio", "asc"));
		obj.setVinculoAtual(vinculoEmpregoDao.findByRelPessoaPrograma(obj.getRelacionamentoPessoa().getId(), obj.getProgramaInstituicaoEnsino().getPrograma().getId()));
		obj.getPessoa().setCorreioEletronico(correioEletronicoDao.findProjetadoByPessoa(obj.getPessoa().getId()));
		obj.getPessoaFisica().setTituloPessoaFisica(tituloPessoaFisicaDao.findProjetadoTituloMaisRecenteByPessoa(obj.getPessoa().getId()));
		
		 List<NomeAbnt> abreviaturas = new ArrayList<NomeAbnt>();
		 abreviaturas = nomeAbntDao.findProjetadoByPessoaFisica(obj.getPessoa().getId());
		 
		 boolean existeAbreviaturaPrincipal = false;
		 for(NomeAbnt n : abreviaturas){
			if(!existeAbreviaturaPrincipal && n.getInPrincipal().equals('S')){
				n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
				existeAbreviaturaPrincipal = true;
			}
			else{
				n.setNomeAbntPrincipal(false);
			}
		}
		
		obj.getPessoaFisica().setNomesAbreviados(abreviaturas);
		
		DetalhamentoDocenteDTO detalhes = new DetalhamentoDocenteDTO();
		detalhes.setIdDocente(obj.getId());
		detalhes.setNomeDocente(obj.getPessoa().getNmPessoa());
		detalhes.setNomeIes(obj.getProgramaInstituicaoEnsino().getInstituicaoEnsino().getNomeSigla());
		detalhes.setNomePrograma(obj.getProgramaInstituicaoEnsino().getPrograma().getDescricao());
		detalhes.setAbreviaturas(new ArrayList<String>());
		
		for(NomeAbnt nome: obj.getPessoaFisica().getNomesAbreviados()){
			detalhes.getAbreviaturas().add(nome.getNmAbreviadoAbnt());
		}
		TituloPessoaFisica tpf = obj.getPessoaFisica().getTituloPessoaFisica();
		detalhes.setNacionalidade(obj.getPessoa().getPais().getNmNacionalidade());
		if(tpf!=null){
			if(tpf.getGrauAcademico()!= null)
				detalhes.setNivelDocente(tpf.getGrauAcademico().getDenominacao());
			detalhes.setAnoTitulacao(""+
						CalendarUtil.getAno(tpf.getDataFimTitulo())
					);
			
			detalhes.setNomeAreaConhecimento(tpf.getAreaConhecimento().getNome());
			detalhes.setNomeIesTitulacao(tpf.getInstituicaoEnsino().getNmPessoa());
			if(tpf.getInstituicaoEnsino().getPais()!=null)
				detalhes.setNomePaisTitulacao(tpf.getInstituicaoEnsino().getPais().getNmPais());
		
		}
		
		if(obj.getVinculoAtual()!=null){
			detalhes.setNomeTipoVinculo(obj.getVinculoAtual().getDsTipoVinculo());
			detalhes.setNomeRegimeTrabalho(obj.getVinculoAtual().getDsTipoRegimeTrabalho());
		}else{
			detalhes.setNomeTipoVinculo("");
			detalhes.setNomeRegimeTrabalho("");
		}
		
		DocenteRelacionamentoCategoria drc = docenteDao.findProjetadoMaiorCategoriaByAnoDocente(obj.getId(), ano);
		
		detalhes.setInicioVinculoPrograma(CalendarUtil.setHoraMinutos(drc.getDtInicio(), "23:59"));
		detalhes.setIdCategoriaDocente(obj.getCategoriaDocente().getId());
		detalhes.setNomeCategoriaDocente(obj.getCategoriaDocente().getDenominacao());

		List<QuantitativoDocente> quant = QuantitativoHelper.getHistoricoQuantitativos(obj, obj.getProgramaInstituicaoEnsino().getPrograma(), Integer.parseInt(""+ano)+1, 1);
		
		if(!ValidatorUtil.isEmpty(quant)){
			for(QuantitativoDocente qd: quant){
				if(qd.getAno() == ano){
					QuantitativoDocente qtDocente = qd;
					detalhes.setAnoBase(ano);
					detalhes.setMestradoAcademico(qtDocente.getQtOrientandoMestrado());
					detalhes.setMestradoProfissional(qtDocente.getQtOrientandoMestradoProf());
					detalhes.setDoutorado(qtDocente.getQtOrientandoDoutorado());
					detalhes.setMonografiaEmGraduacao(qtDocente.getQtOrientandoProjetoFinal());
					detalhes.setDisciplinasGraduacao(qtDocente.getNrDisciplina());
					detalhes.setIniciacaoCientifica(qtDocente.getQtOrientandoIniciacaoCientifica());
					detalhes.setTutoria(qtDocente.getQtOrientandoTutoria());
					detalhes.setChAnualGraduacao(qtDocente.getQtCargaHorariaAnualGrad());
				}
			}
		}

		return detalhes;
	}
}