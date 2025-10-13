package br.gov.capes.sucupira.mobile.rs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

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
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.HistoricoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.mobile.dto.ConsultaSolicitacaoDTO;
import br.gov.capes.sucupira.mobile.dto.HistoricoDTO;
import br.gov.capes.sucupira.mobile.dto.SolicitacaoDTO;
import br.gov.capes.sucupira.mobile.dto.detalhamento.DetalheDesativacaoCursoProgramaDTO;
import br.gov.capes.sucupira.mobile.dto.detalhamento.DetalheInicioFuncionamentoCursoDTO;
import br.gov.capes.sucupira.mobile.dto.detalhamento.DetalheMudancaAreaBasicaDTO;
import br.gov.capes.sucupira.mobile.dto.detalhamento.DetalheMudancaDataInicioCurso;
import br.gov.capes.sucupira.mobile.dto.detalhamento.DetalheMudancaNomeCursoDTO;
import br.gov.capes.sucupira.mobile.dto.detalhamento.DetalhePropostaCursoNovoDTO;
import br.gov.capes.sucupira.mobile.util.JSONProcessor;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;

/**
 * 
 * @author Thiago Adelino
 *
 */

@Path("/solicitacoes")
public class SolicitacoesResource extends SucupiraResource{
	
	/** Responsável pelas consultas referentes as solicitações feitas pelo coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private ProReitorDao proReitorDao;
	
	/** Responsável pelas consultas referentes as propostas de programa */
	@Inject
	private PropostaProgramaDao propostaDao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	@Inject
	private CorreioEletronicoDao correioEletronicoDao;
	
	@Inject
	private TelefoneDao telefoneDao;
	
	/**
	 * Método responsável em recuperar as solicitações
	 * 
	 * @param solicitacao
	 * @return
	 * @throws Exception
	 */
	@POST
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public Response getSolicitacoes(ConsultaSolicitacaoDTO solicitacao) throws NegocioException, Exception{
		
		Response response = null;
		try{
			if (ValidatorUtil.isNotEmpty(solicitacao)){
				
				List<InstituicaoEnsino> ies = null;
				long[] situacoes = null;
				
				if (ValidatorUtil.isNotEmpty(solicitacao.getIdIes())){
					ies = new ArrayList<InstituicaoEnsino>();
					ies.add(new InstituicaoEnsino(solicitacao.getIdIes()));
				}
				
				if (ValidatorUtil.isNotEmpty(solicitacao.getIdTipoSit())){
					situacoes = new long[]{solicitacao.getIdTipoSit()};
				}
				
				if(solicitacao.getIdTipoSol() == 0){
					List<Long> idsIes = new ArrayList<Long>();
					idsIes.add(solicitacao.getIdIes());
					Integer[] situacaoCursosNovos = new Integer[]{(int) TipoSituacaoProposta.ENVIADA};
					long idArea = 0;
					
					if(!ValidatorUtil.isEmpty(solicitacao.getIdArea()))
						idArea = solicitacao.getIdArea();
					
					Map<InstituicaoEnsino, List<PropostaPrograma>> mapa =
							propostaDao.findGeral(				
								solicitacao.getNumero(), 
								solicitacao.getAno() !=null ? Long.parseLong(""+solicitacao.getAno()): null, 
								idsIes, 
								null, 
								null,
								solicitacao.getIdModalidade(), 
								null,
								null, 
								false,
								SucupiraUtil.getListFromArray(situacaoCursosNovos),
								null,
								idArea,
								null, 
								null, 
								false,
								true,
								false, 0, 0, null, 0,
								null, //22/10/21 - Parametro novo statusJuridico
								null);
					
					if(ValidatorUtil.isEmpty(mapa))
						return response;
					
					System.out.printf(mapa.toString());
					
					List<PropostaPrograma> propPrograma = new ArrayList<PropostaPrograma>();
					
					for(List<PropostaPrograma> props: mapa.values() ){
						propPrograma.addAll(props);
					}
					
					List<PropostaPrograma> propostasDistinct = new ArrayList<PropostaPrograma>();
					for(PropostaPrograma pp: propPrograma ){
						if(!propostasDistinct.contains(pp))
							propostasDistinct.add(pp);
					}
					List<Long> idsCoordenadores = new ArrayList<Long>();
					for(PropostaPrograma pp: propostasDistinct){
						idsCoordenadores.add(pp.getPessoa().getId());
					}
					Map<Long, String> mapaEmailsCoordenadores = null;
					Map<Long, String> mapaTelefonesCoordenadores = null;
					
					if(!ValidatorUtil.isEmpty(idsCoordenadores)){
						mapaEmailsCoordenadores = correioEletronicoDao.findByPessoa(idsCoordenadores);
						mapaTelefonesCoordenadores = telefoneDao.findMapaTelefonesByPessoa(idsCoordenadores, TipoFinalidadeEndereco.CONTATO);
					}
					response = Response.ok(JSONProcessor.toJSON(parserPropostaProgramaToSolicitacaoDTO(propostasDistinct, mapaEmailsCoordenadores, mapaTelefonesCoordenadores))).build();
					
				}else{
					
					Collection<SolicitacaoCoordenador> resultado = dao.findGeral(solicitacao.getNumero(), 
																		  solicitacao.getAno(), 
																		  ies, 
																		  solicitacao.getIdPrograma(), 
																		  solicitacao.getIdArea(), 
																		  solicitacao.getIdTipoSol(), 
																		  situacoes, 
																		  solicitacao.getInicio(), 
																		  solicitacao.getFim(), 
																		  solicitacao.getIdModalidade(), 
																		  null, 
																		  null, 
																		  null, 
																		  null,
																		  TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA,
																		  null,
																		  null);
					
					if(ValidatorUtil.isEmpty(resultado))
						return response;
					
					List<Long> idsCoordenadores = new ArrayList<Long>();
					for(SolicitacaoCoordenador soc: resultado){
						if(!ValidatorUtil.isEmpty(soc.getRelacionamento()))
							idsCoordenadores.add(soc.getRelacionamento().getPessoa().getId());
					}
					
					Map<Long, String> mapaEmailsCoordenadores = null;
					Map<Long, String> mapaTelefonesCoordenadores = null;
					
					if(!ValidatorUtil.isEmpty(idsCoordenadores)){
						mapaEmailsCoordenadores = correioEletronicoDao.findByPessoa(idsCoordenadores);
						mapaTelefonesCoordenadores = telefoneDao.findMapaTelefonesByPessoa(idsCoordenadores, TipoFinalidadeEndereco.CONTATO);
					}
					response = Response.ok(JSONProcessor.toJSON(parserSolicitacaoCoordToSolicitacaoDTO(resultado, mapaEmailsCoordenadores, mapaTelefonesCoordenadores))).build();
				}
			}
			
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		
		return response;
	}

	/**
	 * Método responsável em retornar o histórico referente as solicitações
	 * 
	 * @param idSolicitacao
	 * @return
	 * @throws JsonGenerationException
	 * @throws JsonMappingException
	 * @throws IOException
	 */
	@GET
	@Path("/historico/{idTipoSolicitacao}/{idSolicitacao}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getHistorico(@PathParam("idSolicitacao") long idSolicitacao, @PathParam("idTipoSolicitacao") long idTipoSolicitacao) throws JsonGenerationException, JsonMappingException, IOException{
		Response response = null;
		try{
			if(idTipoSolicitacao == 0){
				List<PropostaSituacao> historico =  propostaDao.findHistoricoProposta(idSolicitacao);
				response = Response.ok(JSONProcessor.toJSON(parserHistoricoPropostaToHistoricoDTO(historico))).build();
				
			}else{
				Collection<HistoricoSolicitacao> historico = historicoSolicitacaoDao.findHistorico(idSolicitacao);
				response = Response.ok(JSONProcessor.toJSON(parserHistoricoSolicitacaoToHistoricoDTO(historico))).build();
			}
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
		
	}
	
	/**
	 * Método responsável por recuperar detalhe referente as solicitações
	 * 
	 * @param idSolicitacao
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 * @throws JsonMappingException 
	 * @throws JsonGenerationException 
	 */
	@GET
	@Path("/detalhe/{idTipoSolicitacao}/{idSolicitacao}")
	@Produces(MediaType.APPLICATION_JSON)
	public Response getDetalhe(@PathParam("idSolicitacao") long idSolicitacao, @PathParam("idTipoSolicitacao") long idTipoSolicitacao) throws DAOException, JsonGenerationException, JsonMappingException, IOException, NegocioException, Exception {
		
		Response response = null;
		
		try{
			if(idTipoSolicitacao == 0){
				PropostaPrograma proposta = propostaDao.findByPrimaryKey(PropostaPrograma.class, idSolicitacao);
				
				if(proposta != null){
					proposta.setPropostasCurso(propostaDao.findPropostasCurso(proposta.getId()));
					for(PropostaCurso curso : proposta.getPropostasCurso()){
						curso.setTipo(new TipoHistoricoCurso(curso.getTipoHistorico()));
						//if(curso.getTipo().isDesmembramentoCurso() || curso.getTipo().isFusaoCurso())
							//curso.setAssociacoesCurso(propostaDao.findByField(AssociacaoCurso.class, "propostaCurso.id", curso.getId()));
					}
					
					response = Response.ok(JSONProcessor.toJSON(getDetalhePropostaCursoNovo(proposta))).build();
				}
			}else{
				SolicitacaoCoordenador sol = dao.findByPrimaryKey(SolicitacaoCoordenador.class, idSolicitacao);
				
				if(!ValidatorUtil.isEmpty(sol)){
					if (sol.getTipo().getId() == TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA) {
						sol.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(sol.getId()));
						
						for (SolicitacaoAlteracaoCurso solicitacao : sol.getSolicitacaoAlteracaoCurso()) {
							solicitacao.getCurso().setDataDesativacao(solicitacao.getAntigaDataFuncionamento());
							solicitacao.getCurso().setSituacao(new SituacaoCurso());
							solicitacao.getCurso().getSituacao().setDataAlteracaoSituacao(solicitacao.getAntigaDataFuncionamento());
						}
					
						response = Response.ok(JSONProcessor.toJSON(getDetalheDesativacaoCursoPrograma(sol))).build();
					}else if (sol.getTipo().getId() == TipoSolicitacao.MUDANCA_AREA_BASICA) {
						response = Response.ok(JSONProcessor.toJSON(getDetalheMudancaAreaBasica(sol))).build();
					}else if (sol.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO) {
						
						sol.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(sol.getId()));
						sol.setPrograma(new Programa());
						sol.getPrograma().setCursos(new ArrayList<Curso>());
						
						for(SolicitacaoAlteracaoCurso solAltCurso : sol.getSolicitacaoAlteracaoCurso()){
							Curso c = solAltCurso.getCurso();
							c.setSelecionado(true);
							c.setGrauAcademico(solAltCurso.getCurso().getGrauAcademico());
							c.setNovoNome(solAltCurso.getNomeNovoCurso());
							c.setNovaDataInicioFuncionamento(solAltCurso.getNovaDataFuncionamento());
							sol.getPrograma().getCursos().add(solAltCurso.getCurso());
						}
						
						response = Response.ok(JSONProcessor.toJSON(getDetalheMudancaNomeCurso(sol))).build();
					}else if (sol.getTipo().getId() == TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO) {
						sol.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(sol.getId()));
						sol.setPrograma(new Programa());
						sol.getPrograma().setCursos(new ArrayList<Curso>());
						
						for(SolicitacaoAlteracaoCurso solAltCurso : sol.getSolicitacaoAlteracaoCurso()){
							Curso c = solAltCurso.getCurso();
							c.setSelecionado(true);
							c.setGrauAcademico(solAltCurso.getCurso().getGrauAcademico());
							c.setInicioFuncionamento(solAltCurso.getNovaDataFuncionamento());
							
							sol.getPrograma().getCursos().add(solAltCurso.getCurso());
						}
						
						response = Response.ok(JSONProcessor.toJSON(getDetalheInicioFuncionamentoCurso(sol))).build();
						
					}else if (sol.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO) {
						
						sol.setSolicitacaoAlteracaoCurso(dao.findCursosBySolicitacao(sol.getId()));
						sol.setPrograma(new Programa());
						sol.getPrograma().setCursos(new ArrayList<Curso>());
						
						for(SolicitacaoAlteracaoCurso solAltCurso : sol.getSolicitacaoAlteracaoCurso()){
							Curso c = solAltCurso.getCurso();
							c.setSelecionado(true);
							c.setGrauAcademico(solAltCurso.getCurso().getGrauAcademico());
							c.setNovaDataInicioFuncionamento(solAltCurso.getNovaDataFuncionamento());
							c.setInicioFuncionamento(solAltCurso.getAntigaDataFuncionamento());
							sol.getPrograma().getCursos().add(solAltCurso.getCurso());
						}
						response = Response.ok(JSONProcessor.toJSON(getDetalheMudancaDataInicioCurso(sol))).build();						
					}
				}
			}
		}catch(Exception e){
			e.printStackTrace();
			response = Response.status(HttpStatus.SC_INTERNAL_SERVER_ERROR).build();
		}
		return response;
	}
	
	
	private DetalhePropostaCursoNovoDTO getDetalhePropostaCursoNovo(PropostaPrograma prop){
		DetalhePropostaCursoNovoDTO dto = new DetalhePropostaCursoNovoDTO();
		dto.parseDetalhe(prop);
		return dto;
	}
	
	
	/**
	 * Método que retorna os detalhes da solicitação de mudanca de data de início de curso.
	 * @param sol
	 * @return
	 */
	private DetalheMudancaDataInicioCurso getDetalheMudancaDataInicioCurso(SolicitacaoCoordenador sol){
		DetalheMudancaDataInicioCurso dto = new DetalheMudancaDataInicioCurso();
		dto.parseDetalhe(sol);
		return dto;
	}
	
	/**
	 * Método que retorna os detalhes da solicitação de inicio de funcionamento de curso.
	 * @param sol
	 * @return
	 */
	private DetalheInicioFuncionamentoCursoDTO getDetalheInicioFuncionamentoCurso(SolicitacaoCoordenador sol){
		DetalheInicioFuncionamentoCursoDTO dto = new DetalheInicioFuncionamentoCursoDTO();
		dto.parseDetalhe(sol);
		
		return dto;
	}
	
	/**
	 * Método que retorna os detalhes da solicitação de mudança de nome de curso.
	 * @param sol
	 * @return
	 */
	private DetalheMudancaNomeCursoDTO getDetalheMudancaNomeCurso(SolicitacaoCoordenador sol) {
		
		DetalheMudancaNomeCursoDTO dto = new DetalheMudancaNomeCursoDTO();
		dto.parseDetalhe(sol);
		
		return dto;
	}
	
	/**
	 * Método que retorna os detalhes da solicitação de Mudança de área básica.
	 * @param sol
	 * @return
	 */
	private DetalheMudancaAreaBasicaDTO getDetalheMudancaAreaBasica(SolicitacaoCoordenador sol) {
		
		DetalheMudancaAreaBasicaDTO dto = new DetalheMudancaAreaBasicaDTO();
		dto.parseDetalhe(sol);
		
		return dto;
	}
	
	/**
	 * Método que retorna os detalhes da solicitacao de desativação de curso/programa
	 * @param idSolicitacao
	 * @return
	 * @throws DAOException 
	 */
	private DetalheDesativacaoCursoProgramaDTO getDetalheDesativacaoCursoPrograma(SolicitacaoCoordenador sol) {
		
		DetalheDesativacaoCursoProgramaDTO dto = new DetalheDesativacaoCursoProgramaDTO();
		dto.parseDetalhe(sol);
		
		return dto;
	}
	
	/**
	 * Método responsável pela conversão de propostas programa referente a solicitação
	 * de programa
	 * 
	 * @param resultado
	 * @param mapaEmailsCoordenadores 
	 * @param mapaTelefonesCoordenadores 
	 * @return
	 */
	private List<SolicitacaoDTO> parserPropostaProgramaToSolicitacaoDTO(List<PropostaPrograma> resultado, Map<Long, String> mapaEmailsCoordenadores, Map<Long, String> mapaTelefonesCoordenadores){
		
		if (resultado != null && !resultado.isEmpty()){
			List<SolicitacaoDTO> solicitacoes = new ArrayList<SolicitacaoDTO>();
			
			List<Long> idsIes = new ArrayList<Long>();
			for(PropostaPrograma s: resultado)
				idsIes.add(s.getIntituicaoEnsino().getInstituicao().getId());
			
			Map<Long, String> mapa = proReitorDao.findByIes(idsIes);
			
			for (PropostaPrograma pp : resultado) {
				SolicitacaoDTO sol = new SolicitacaoDTO();
				sol.setIdSolicitacao(pp.getId());
				sol.setNumSolicitacao(pp.getNumero());
				sol.setAnoSolicitacao(pp.getAno());
				sol.setDataSolicitacao(pp.getDataCadastro());
				sol.setNomeInstituicaoEnsino(pp.getIntituicaoEnsino().getInstituicao().getNomeSigla());
				sol.setNomePrograma(pp.getNomePrograma());
				if(ValidatorUtil.isEmpty(sol.getNomePrograma()))
					sol.setNomePrograma(pp.getPrograma().getNome());
				
				sol.setProReitor(mapa.get(pp.getIntituicaoEnsino().getInstituicao().getId()));
				
				sol.setNomeModalidade(pp.getModalidade().getNome());
				sol.setIdTipoSituacao(pp.getSituacao().getTipo().getId());
				sol.setNomeSituacao(pp.getSituacao().getTipo().getNome());
				
				if(!ValidatorUtil.isEmpty(pp.getAreaAvaliacao()))
					sol.setAreaAvaliacao(pp.getAreaAvaliacao().getNome().trim());
				
				if(!ValidatorUtil.isEmpty(pp.getAreaConhecimento()))
					sol.setAreaBasica(pp.getAreaConhecimento().getNome().trim());
				
				if(!ValidatorUtil.isEmpty(pp.getPessoa())){
					sol.setCoordenador(pp.getPessoa().getNmPessoa());
					if(mapaEmailsCoordenadores!= null)
						sol.setEmailCoordenador(mapaEmailsCoordenadores.get(pp.getPessoa().getId()));
					if(mapaTelefonesCoordenadores!=null)
						sol.setTelefoneCoordenador(mapaTelefonesCoordenadores.get(pp.getPessoa().getId()));
				}
				sol.setJustificativa(pp.getJustificativa());
				
				solicitacoes.add(sol);

			}
			
			return solicitacoes;
		} else {
			return new ArrayList<SolicitacaoDTO>();
		}
	}
	
	/**
	 * Método responsável pela conversão de dados referente a solicitação de programas referente
	 * ao coordenador de área
	 * 
	 * @param resultado
	 * @param mapaEmailsCoordenadores 
	 * @param mapaTelefonesCoordenadores 
	 * @return
	 */
	private List<SolicitacaoDTO> parserSolicitacaoCoordToSolicitacaoDTO(Collection<SolicitacaoCoordenador> resultado, Map<Long, String> mapaEmailsCoordenadores, Map<Long, String> mapaTelefonesCoordenadores){
		
		if (resultado != null && !resultado.isEmpty()){
			List<SolicitacaoDTO> solicitacoes = new ArrayList<SolicitacaoDTO>();
			
			
			
			List<Long> idsIes = new ArrayList<Long>();
			for(SolicitacaoCoordenador s: resultado)
				idsIes.add(s.getIes().getId());
			
			Map<Long, String> mapa = proReitorDao.findByIes(idsIes);
			
			for (SolicitacaoCoordenador s : resultado) {
				SolicitacaoDTO sol = new SolicitacaoDTO();
				sol.setIdSolicitacao(s.getId());
				sol.setNumSolicitacao(s.getNumero());
				sol.setAnoSolicitacao(s.getAno());
				sol.setDataSolicitacao(s.getDataSolicitacao());
				sol.setNomeInstituicaoEnsino(s.getIes().getNomeSigla());
				sol.setNomePrograma(s.getPrograma().getNome());
				sol.setNomeModalidade(s.getPrograma().getModalidade().getNome());
				sol.setIdTipoSituacao(Long.parseLong(s.getStatus().getStatus()+""));
				sol.setNomeSituacao(s.getStatus().getDescricao());
				sol.setAreaAvaliacao(s.getPrograma().getAreaConhecimento().getAreaAvaliacao().getNome().trim());
				
				sol.setProReitor(mapa.get(s.getIes().getId()));
				
				if(!ValidatorUtil.isEmpty(s.getPrograma().getAreaConhecimento().getNome()))
					sol.setAreaBasica(s.getPrograma().getAreaConhecimento().getNome().trim());
				
				if(!ValidatorUtil.isEmpty(s.getRelacionamento()))
					sol.setCoordenador(s.getRelacionamento().getPessoa().getNmPessoa());
				
				if(mapaEmailsCoordenadores!=null)
					sol.setEmailCoordenador(mapaEmailsCoordenadores.get(s.getRelacionamento().getPessoa().getId()));
				
				if(mapaTelefonesCoordenadores!=null)
					sol.setTelefoneCoordenador(mapaTelefonesCoordenadores.get(s.getRelacionamento().getPessoa().getId()));
				
				sol.setJustificativa(s.getDescricao());
				
				solicitacoes.add(sol);
				
			}
			
			return solicitacoes;
		} else {
			return new ArrayList<SolicitacaoDTO>();
		}
		
	}
	
	/**
	 * Método responsável pela conversão de dados de solicitação de histórico
	 * 
	 * @param resultado
	 * @return
	 */
	private List<HistoricoDTO> parserHistoricoSolicitacaoToHistoricoDTO(Collection<HistoricoSolicitacao> resultado){
		
		if (resultado != null && !resultado.isEmpty()){
			List<HistoricoDTO> historico = new ArrayList<HistoricoDTO>();
			
			for (HistoricoSolicitacao h : resultado){
				HistoricoDTO hist = new HistoricoDTO();
				
				hist.setUsuario(h.getNomePessoa());
				hist.setDataCadastro(h.getDataCadastro());
				hist.setDescricao(h.getObservacao());
				hist.setIdTipoSituacao((long) h.getStatus());
				hist.setSituacao(h.getDescricaoStatus());
				
				historico.add(hist);
				
			}
			
			return historico;
		} else {
			return new ArrayList<HistoricoDTO>();
		}
	}
	
	/**
	 * Método responsável pela conversão de dados de solicitação de histórico
	 * 
	 * @param resultado
	 * @return
	 */
	private List<HistoricoDTO> parserHistoricoPropostaToHistoricoDTO(Collection<PropostaSituacao> resultado){
		
		if (resultado != null && !resultado.isEmpty()){
			List<HistoricoDTO> historico = new ArrayList<HistoricoDTO>();
			
			for (PropostaSituacao h : resultado){
				HistoricoDTO hist = new HistoricoDTO();
				
				hist.setDataCadastro(h.getDataCadastro());
				hist.setDescricao(h.getDescricao());
				hist.setSituacao(h.getTipo().getNome());
				hist.setIdTipoSituacao(h.getTipo().getId());
				historico.add(hist);
				
			}
			
			return historico;
		} else {
			return new ArrayList<HistoricoDTO>();
		}
	}

	
}
