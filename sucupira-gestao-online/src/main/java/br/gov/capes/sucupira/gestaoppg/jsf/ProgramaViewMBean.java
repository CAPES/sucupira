package br.gov.capes.sucupira.gestaoppg.jsf;

import java.sql.SQLException;
import java.util.*;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.coletaonline.dao.AreaConcentracaoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.AreaConcentracaoPrograma;
import br.gov.capes.sucupira.curso.dao.CursoDao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.PortariaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaIdiomaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
import br.gov.capes.sucupira.gestaoppg.dao.SituacaoCursoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.Portaria;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaIdioma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoAlteracaoCurso;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCadastroAlteracao;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoEntidadeSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dto.HistoricoProgramaDTO;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.util.SolicitacaoCoordenadorUtil;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@RequestScoped
public class ProgramaViewMBean extends SucupiraMBean<Programa> {

	private static final long serialVersionUID = 1511709192398990607L;

	private final String TRANSACAO = "gestaoppg_programas_listarVisualizar";
	
	/** Programas Minter/Dinter relacionados ao programa da view */
	private List<ProgramaMinterDinter> progsMinterDinter;
	
	private List<HistoricoProgramaDTO> historico;

	private Map<TipoSolicitacao, List<SolicitacaoCoordenador>> mapaSolicitacao;
	
	public void visualizar() throws ContentNotFoundException, DAOException, ConfiguracaoAmbienteException, SQLException{
		checkTransacao(TRANSACAO);
		
		long idPrograma = getParameterLong("id_programa");
		getGenericDao().checkExitencia(Programa.class, idPrograma);
		
		long idIes = 0;
		if(isExisteParametro("id_ies")){
			idIes = getParameterLong("id_ies");
			getGenericDao().checkExitencia(InstituicaoEnsino.class, idIes);
		}
		
		objView = getGenericDao().findByPrimaryKey(Programa.class, idPrograma);
		
		ProgramaIdioma progIdioma = getDao(ProgramaIdiomaDao.class).findProgramaIdiomaByIdPrograma(objView.getId());
		if( ! ValidatorUtil.isEmpty(progIdioma)) 
			objView.setNomeIngles(progIdioma.getNomeIngles());
		
		progsMinterDinter = getDao(ProgramaMinterDinterDao.class).findByPrograma(idPrograma, null);
		
		carregarDadosCurso(objView);
		
		carregarDadosProgramaIes(objView, idIes);
		
		carregarDadosSolicitacoes(idPrograma);
		
		carregarDadosHistoricoAlteracao(idPrograma);
	}

	private void carregarDadosSolicitacoes(long idPrograma) {
		long[] idsTipoSolicitacao = {
					TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA, TipoSolicitacao.MUDANCA_AREA_BASICA,
					TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO, TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO,
					TipoSolicitacao.MUDANCA_MODALIDADE, TipoSolicitacao.MUDANCA_MODALIDADE_ENSINO
				};
		mapaSolicitacao = getDao(SolicitacaoCoordenadorDao.class).findByPrograma(idPrograma, idsTipoSolicitacao);
		mapaSolicitacao.putAll( getDao(SolicitacaoCoordenadorDao.class).findSolicitacaoMudancaDataInicioByPrograma(idPrograma) );
				
		carregarSolicitacoesMudancaNomeProgramaCurso(idPrograma);
	}
	
	private void carregarSolicitacoesMudancaNomeProgramaCurso(long idPrograma) {
		
		List<SolicitacaoCadastroAlteracao> mudancaNomePrograma = getGenericDao().findByFields(	SolicitacaoCadastroAlteracao.class, 
				new String[] {"codigoTipoEntidade", "idEntidade"}, 
				new Object[] {TipoEntidadeSolicitacao.PROGRAMA, idPrograma});

		List<Long> idsCursos = new ArrayList<>();
		for (Curso c : objView.getCursos())
			idsCursos.add(c.getId());
		
		List<SolicitacaoCadastroAlteracao> mudancaNome = getGenericDao().findByField (SolicitacaoCadastroAlteracao.class, "idEntidade", idsCursos);
		List<SolicitacaoCadastroAlteracao> mudancaNomeCurso = new ArrayList<>();
		
		for (SolicitacaoCadastroAlteracao sca : mudancaNome) {
			mudancaNomeCurso.add(sca);
		}
	
		if (ValidatorUtil.isNotEmpty(mudancaNomePrograma) || ValidatorUtil.isNotEmpty(mudancaNomeCurso)) {
			Map<Long, SolicitacaoCoordenador> mapa = new HashMap<Long, SolicitacaoCoordenador>();
			TipoSolicitacao tp = getGenericDao().findByPrimaryKey(TipoSolicitacao.class, TipoSolicitacao.MUDANCA_NOME);
			
			for (SolicitacaoCadastroAlteracao sca : mudancaNomePrograma) {
				if (!mapa.containsKey(sca.getSolicitacao().getId())) {
					mapa.put(sca.getSolicitacao().getId(), sca.getSolicitacao());
					mapa.get(sca.getSolicitacao().getId()).setSolicitacaoCadastroAlteracoes(new ArrayList<SolicitacaoCadastroAlteracao>());
				}
			
				mapa.get(sca.getSolicitacao().getId()).getSolicitacaoCadastroAlteracoes().add(sca);
				mapaSolicitacao.put(tp, new ArrayList<SolicitacaoCoordenador>());
			}
			
			for (SolicitacaoCadastroAlteracao sca : mudancaNomeCurso) {
				if (!mapa.containsKey(sca.getSolicitacao().getId())) {
					mapa.put(sca.getSolicitacao().getId(), sca.getSolicitacao());
					mapa.get(sca.getSolicitacao().getId()).setSolicitacaoCadastroAlteracoes(new ArrayList<SolicitacaoCadastroAlteracao>());
				}
			
				mapa.get(sca.getSolicitacao().getId()).getSolicitacaoCadastroAlteracoes().add(sca);
				mapaSolicitacao.put(tp, new ArrayList<SolicitacaoCoordenador>());
			}
			
			List<SolicitacaoCoordenador> solicitacoes = (List<SolicitacaoCoordenador>) CloneUtil.clone(mapa.values());
			for (int i = 0; i<mapa.values().size(); i++) {
				SolicitacaoCoordenador proxSol = null;
				for (SolicitacaoCoordenador sol : solicitacoes) {
					if (proxSol == null || sol.getDataSolicitacao().after(proxSol.getDataSolicitacao()))
						proxSol = sol;
				}
				if (proxSol != null) {
					for (SolicitacaoCoordenador sol : solicitacoes) {
						if (sol == proxSol)
							mapaSolicitacao.get(tp).add(sol);
					}
					solicitacoes.remove(proxSol);
				}
			}
		}
	}

	/**
	 * Carrega os dados do histórico
	 * @param idPrograma
	 */
	private void carregarDadosHistoricoAlteracao(long idPrograma) {
		
		List<AreaConcentracaoPrograma> areasConcentracaoExcluidas = getDao(AreaConcentracaoProgramaDao.class).findExcluidasByPrograma(idPrograma);
		
		preencherHistorico(areasConcentracaoExcluidas);
		
		ordenarHistorico();
	}

	/**
	 * Preenche o histórico do programa
	 * @param solicitacoesMudancaHomologadas
	 * @param areasConcentracaoExcluidas
	 */
	private void preencherHistorico(List<AreaConcentracaoPrograma> areasConcentracaoExcluidas) {
		
		historico = new ArrayList<HistoricoProgramaDTO>();
		
		Map<String, Pessoa> mapaIdentificadorPessoa = getMapaIdentificadorPessoa(objView, areasConcentracaoExcluidas);
		
		if(ValidatorUtil.isNotEmpty(objView.getSituacoesPrograma())){
			for(SituacaoPrograma sit : objView.getSituacoesPrograma()) {
				HistoricoProgramaDTO h = new HistoricoProgramaDTO();
//				h.setData(sit.getDataCadastro());
				h.setDataSituacao(sit.getDataAlteracaoSituacao());
				h.setDescricao(sit.getTipoSituacao().getDenominacao());
				h.setMovimentacao("Situação do Programa");
				
				if(mapaIdentificadorPessoa.containsKey(sit.getDsUsuarioUltimaAlteracao()))
					h.setNomeResponsavel(mapaIdentificadorPessoa.get(sit.getDsUsuarioUltimaAlteracao()).getNmPessoa());
				else
					h.setNomeResponsavel("NÃO DEFINIDO");
				
				historico.add(h);
			}
		}
		
		if(ValidatorUtil.isNotEmpty(objView.getCursos())){
			for(Curso c : objView.getCursos()) {
				if(ValidatorUtil.isNotEmpty(c.getSituacoesCurso())){
					for(SituacaoCurso sit : c.getSituacoesCurso()) {
						HistoricoProgramaDTO h = new HistoricoProgramaDTO();
//						h.setData(sit.getDataCadastro());
						h.setDataSituacao(sit.getDataAlteracaoSituacao());
						h.setDescricao(sit.getTipoSituacao().getDenominacao());
						h.setMovimentacao("Situação de Curso: " + c.getDescricao());
						
						if(mapaIdentificadorPessoa.containsKey(sit.getDsUsuarioUltimaAlteracao()))
							h.setNomeResponsavel(mapaIdentificadorPessoa.get(sit.getDsUsuarioUltimaAlteracao()).getNmPessoa());
						else
							h.setNomeResponsavel("NÃO DEFINIDO");
						
						setDataSolicitacao(c, sit, h);
						
						historico.add(h);
					}
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(areasConcentracaoExcluidas)){
			for(AreaConcentracaoPrograma area : areasConcentracaoExcluidas) {
				HistoricoProgramaDTO h = new HistoricoProgramaDTO();
				//h.setData(area.getDataExclusao());
				h.setDataSituacao(area.getDataExclusao());
				h.setDescricao("Remoção da Área: " + area.getNome());
				h.setMovimentacao("Área de Concentração do Programa");
				
				if(mapaIdentificadorPessoa.containsKey(area.getDsUsuarioUltimaAlteracao()))
					h.setNomeResponsavel(mapaIdentificadorPessoa.get(area.getDsUsuarioUltimaAlteracao()).getNmPessoa());
				else
					h.setNomeResponsavel("NÃO DEFINIDO");
				
				historico.add(h);
			}
		}
		
	}

	private void setDataSolicitacao(Curso c, SituacaoCurso sit, HistoricoProgramaDTO h) {
		if(ValidatorUtil.isNotEmpty(mapaSolicitacao) 
				&&  mapaSolicitacao.containsKey(new TipoSolicitacao(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO))
					&& sit.getTipoSituacao().isEmFuncionamento()) {
			for(SolicitacaoCoordenador s : mapaSolicitacao.get(new TipoSolicitacao(TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO))) {
				if(s.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGADA) {
					for(SolicitacaoAlteracaoCurso sc : s.getSolicitacaoAlteracaoCurso()) {
						if(c.getId() == sc.getCurso().getId())
							h.setData(s.getSituacao().getDataCadastro());
					}
				}
			}
				
		}
		
		if(ValidatorUtil.isNotEmpty(mapaSolicitacao) 
				&&  mapaSolicitacao.containsKey(new TipoSolicitacao(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA))
					&& sit.getTipoSituacao().isEmDesativacao()) {
			for(SolicitacaoCoordenador s : mapaSolicitacao.get(new TipoSolicitacao(TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA))) {
				if(s.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGADA) {
					for(SolicitacaoAlteracaoCurso sc : s.getSolicitacaoAlteracaoCurso()) {
						if(c.getId() == sc.getCurso().getId())
							h.setData(s.getSituacao().getDataCadastro());
					}
				}
			}
				
		}
		
		if(sit.getTipoSituacao().isEmProjeto())
			h.setData(c.getDataRecomendacao());
	}

	/**
	 * Retorna um map com o identificador registrado e a pessoa
	 * @param programa
	 * @param areasConcentracaoExcluidas
	 * @return
	 */
	private Map<String, Pessoa> getMapaIdentificadorPessoa(Programa programa, List<AreaConcentracaoPrograma> areasConcentracaoExcluidas) {
		List<String> identificadoresRegistrados = new ArrayList<String>();
		
		if(ValidatorUtil.isNotEmpty(programa.getSituacoesPrograma())){
			for(SituacaoPrograma sit : programa.getSituacoesPrograma()) 
				identificadoresRegistrados.add(sit.getDsUsuarioUltimaAlteracao());
		}
	
		if(ValidatorUtil.isNotEmpty(programa.getCursos())){
			for(Curso c : programa.getCursos()){
				if(ValidatorUtil.isNotEmpty(c.getSituacoesCurso())){
					for(SituacaoCurso sit : c.getSituacoesCurso()) 
						identificadoresRegistrados.add(sit.getDsUsuarioUltimaAlteracao());
				}
			}
		}
		
		if(ValidatorUtil.isNotEmpty(areasConcentracaoExcluidas)){
			for(AreaConcentracaoPrograma area : areasConcentracaoExcluidas)
				identificadoresRegistrados.add(area.getDsUsuarioUltimaAlteracao());
		}
		
		Map<String, Pessoa> map = new HashMap<String, Pessoa>();
		if(!identificadoresRegistrados.isEmpty())
			map = getDao(PessoaDao.class).findMapPessoaByIdentificadorRegistrado(identificadoresRegistrados, TipoIdentificadorRegistrado.CPF);
		
		return map;
	}

	/**
	 * Carrega os dados dos programa instituição ensino
	 * @param programa
	 * @throws DAOException
	 */
	private void carregarDadosProgramaIes(Programa programa, long idIes) throws DAOException {
		
		programa.setProgramasInstituicaoEnsino(getDao(ProgramaInstituicaoEnsinoDao.class).findByPrograma(programa.getId()));

		if(idIes == 0){
			for(ProgramaInstituicaoEnsino pIes : objView.getProgramasInstituicaoEnsino()) {
				if(pIes.getPrincipal()) {
					CoordenadorPrograma coordenador = getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(objView.getId(), pIes.getInstituicaoEnsino().getId());
					if(coordenador != null)
						objView.setCoordenadorPrograma(coordenador);
				}
			}
		}
		else
			objView.setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(objView.getId(), idIes));

	}

	/**
	 * Carrega os dados do curso
	 * @param programa
	 * @throws ConfiguracaoAmbienteException
	 * @throws SQLException
	 */
	private void carregarDadosCurso(Programa programa) throws ConfiguracaoAmbienteException, SQLException {
		
		programa.setCursos(getDao(CursoDao.class).findByProgramaProjetado(programa.getId()));
		
		HashMap<Long, ArrayList<Portaria>> mapPortarias = getDao(PortariaDao.class).findByCurso(SucupiraUtil.getIdsObjetos(programa.getCursos()));
		HashMap<Long, List<SituacaoCurso>> mapSituacao = getDao(SituacaoCursoDao.class).findByCurso(SucupiraUtil.getIdsObjetos(programa.getCursos()));
		
		for(Curso c : programa.getCursos()){
			c.setPortarias(mapPortarias.get(c.getId()));
			c.setSituacoesCurso(mapSituacao.get(c.getId()));
			c.setListaNumerosProcessoSei(getDao(CursoDao.class).findListaNumeroSEIRecursoByIdProgramaAndProposta(programa.getId(), c.getIdProposta()));
			
			if(ValidatorUtil.isNotEmpty(c.getIdProposta())) {
				c.setNumeroProcessoSei(getDao(CursoDao.class).findNumeroSEIRecursoByIdProgramaAndProposta(programa.getId(), c.getIdProposta()));
				c.setDataPublicacaoRecurso(getDao(CursoDao.class).findDataPublicacaoRecursoByIdPropostaPrograma(c.getIdProposta()));
			}
			String numProcessoAtualizado = getDao(CursoDao.class).findNumeroProcessoSeiAtualizadoByProgramaAndProposta(programa.getId(), c.getIdProposta());
			if(ValidatorUtil.isNotEmpty(numProcessoAtualizado))
				c.setListaNumerosProcessoSei(Arrays.asList(numProcessoAtualizado));
		}		
	}
	
	/**
	 * Ordena o histórico pela data
	 */
	private void ordenarHistorico() {
		Collections.sort(historico, new Comparator<HistoricoProgramaDTO>() {
			@Override
			public int compare(HistoricoProgramaDTO obj1, HistoricoProgramaDTO obj2) {
				return obj1.getDataSituacao().compareTo(obj2.getDataSituacao());
			}
		});
	}
	
	/**
	 * Método responsável por retornar a Movimentação solicitada
	 * 
	 * @param obj
	 * @return
	 */
	public String getMovimentacao(Object obj) {
		
		String movimentacao = "NÃO DEFINIDA";
		
		if(obj instanceof SolicitacaoCoordenador) {
			
			SolicitacaoCoordenador solCoord = (SolicitacaoCoordenador) obj;
			
			if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_PROGRAMA) {
				movimentacao = "Nome do Programa";
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO) {
				movimentacao = "Nome de Curso";
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO) {
				movimentacao = "Data Início de Curso";
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_AREA_BASICA) {
				movimentacao = "Área do Programa";
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA) {
				movimentacao = "Descredenciamento de Curso";
			} 
		}
		
		return movimentacao;
	}
	
	/**
	 * Método responsável por retornar a descrição solicitada
	 * 
	 * @param obj
	 * @return
	 */
	public String getDescricao(Object obj) {

		String alteracao = "";
		
		if(obj instanceof SolicitacaoCoordenador) {
			
			SolicitacaoCoordenador solCoord = (SolicitacaoCoordenador) obj;
			
			if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_PROGRAMA) {
				alteracao = "<b>Nome Anterior:</b> " + solCoord.getSolicitacaoAlteracaoPrograma().getNomeAntigoPrograma() + "<br/>";
				alteracao+= "<b>Novo Nome:</b> " + solCoord.getSolicitacaoAlteracaoPrograma().getNomeNovoPrograma();
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_NOME_CURSO) {
				
				Integer contador = 1;
				for(SolicitacaoAlteracaoCurso solAltCurso : solCoord.getSolicitacaoAlteracaoCurso()) {
					alteracao+= "<b>Curso:</b> " + solAltCurso.getCurso().getDescricao() + "<br/>";
					alteracao+= "<b>Nome Anterior:</b> " + solAltCurso.getNomeAntigoCurso() + "<br/>";
					alteracao+= "<b>Novo Nome:</b> " + solAltCurso.getNomeNovoCurso()+ "<br/>";
					contador++;
					
					if(contador <= solCoord.getSolicitacaoAlteracaoCurso().size()) {
						alteracao+="<br/>";
					}
					
					
				}
				
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO) {
				
				Integer contador = 1;
				for(SolicitacaoAlteracaoCurso solAltCurso : solCoord.getSolicitacaoAlteracaoCurso()) {
					alteracao+= "<b>Curso:</b> " + solAltCurso.getCurso().getDescricao() + "<br/>";
					String antigaData = solAltCurso.getAntigaDataFuncionamento() != null ? CalendarUtil.format(solAltCurso.getAntigaDataFuncionamento(), "dd/MM/yyyy") : "Não Definida";
					alteracao+= "<b>Data Anterior:</b> " + antigaData  + "<br/>";
					alteracao+= "<b>Nova Data:</b> " + CalendarUtil.format(solAltCurso.getNovaDataFuncionamento(), "dd/MM/yyyy") + "<br/>";
					
					contador++;
					
					if(contador <= solCoord.getSolicitacaoAlteracaoCurso().size()) {
						alteracao+="<br/>";
					}
					
				}
				
				
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.MUDANCA_AREA_BASICA) {
				alteracao = "Área do Programa";
			} else if(solCoord.getTipo().getId() == TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA) {
				alteracao = "Descredenciamento de Curso";
			} 
		}
		
		return alteracao;
	}
	
	/**
	 * Retorma a descrição da operação de uma solicitação
	 * @param solicitacao
	 * @return
	 */
	public String getDescricaoOperacaoHtml(SolicitacaoCoordenador solicitacao){
		return SolicitacaoCoordenadorUtil.getDescricaoOperacaoHtml(solicitacao);
	}
	
	public List<ProgramaMinterDinter> getProgsMinterDinter() {
		return progsMinterDinter;
	}

	public void setProgsMinterDinter(List<ProgramaMinterDinter> progsMinterDinter) {
		this.progsMinterDinter = progsMinterDinter;
	}

	public List<HistoricoProgramaDTO> getHistorico() {
		return historico;
	}

	public void setHistorico(List<HistoricoProgramaDTO> historico) {
		this.historico = historico;
	}

	public Map<TipoSolicitacao, List<SolicitacaoCoordenador>> getMapaSolicitacao() {
		return mapaSolicitacao;
	}

	public void setMapaSolicitacao(
			Map<TipoSolicitacao, List<SolicitacaoCoordenador>> mapaSolicitacao) {
		this.mapaSolicitacao = mapaSolicitacao;
	}

	public Date getDataPrevista() {
		Date dataPrevista = null;
		if (objView.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.PROJETO) {
			for (TipoSolicitacao tipoSolicitacao : mapaSolicitacao.keySet()) {
				if (tipoSolicitacao.getId() == TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO) {
					for (SolicitacaoCoordenador solicitacao : mapaSolicitacao.get(tipoSolicitacao)) {
						if (solicitacao.getSituacao().getStatus() == StatusSolicitacao.HOMOLOGADA) {
							for(SolicitacaoAlteracaoCurso solCurso : solicitacao.getSolicitacaoAlteracaoCurso()){
								if (dataPrevista == null || dataPrevista.after(solCurso.getNovaDataFuncionamento())) {
									dataPrevista = solCurso.getNovaDataFuncionamento();
								}
							}
							
						}
					}
				}
			}
		}
		return dataPrevista;
	}

}
