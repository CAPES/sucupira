package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.inject.Inject;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.util.ProgramaUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.NomeAbntDao;
import br.gov.capes.corporativo.dao.TituloPessoaFisicaDao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.NomeAbnt;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.saclegado.dao.SicaBolsaDao;
import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
import br.gov.capes.sucupira.coletaonline.dao.MembroProjetoDao;
import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoParticipacaoParticipanteExternoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TurmaDisciplinaCursoDao;
import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
import br.gov.capes.sucupira.coletaonline.dominio.MembroProjeto;
import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
import br.gov.capes.sucupira.coletaonline.dominio.ParticipanteProgramaIes;
import br.gov.capes.sucupira.coletaonline.dominio.Producao;
import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoParticipacaoParticipanteExterno;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TurmaDisciplinaCurso;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorParticipanteExterno;
import br.gov.capes.sucupira.gestaoppg.dominio.SicaBolsaPessoa;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;

/**
 * 
 * @author taeko
 *
 */
@SucupiraScoped
public class ManutencaoParticipanteProgramaIesMBean extends ColetaOnlineMBean<ParticipanteProgramaIes> implements MantenedorParticipanteProgramaIes{

	private static final long serialVersionUID = 2830049834850910969L;

	private static final String LISTAGEM = "/coleta_online/participanteExterno/listaParticipanteProgramaIes";
	
	private static final String VISUALIZACAO = "/coleta_online/participanteExterno/viewParticipanteProgramaIes";
	
	private static final String TRANSACAO = "coletaOnline.participanteExterno.gerenciar";
	
	@EJB
	private ProcessadorParticipanteExterno processador;
	
	@Inject
    private MembroProjetoDao membroProjetoDao;
    
    @Inject
    private OrientacaoDao orientacaoDao;
	
	@Inject
	private ParticipanteProgramaIesMBean participanteMBean;
	
	@Inject
	private ControladorPaginacaoListagem controladorPaginacao;
	
	/** Indica o ano atual */
	private int ano, anoConsulta;
	
	/** Indica o nome de participante externo */
	private String nomeParticipante, nomeParticipanteConsulta;
	
	/** Indica a bolsa de produtividade */
	private String bolsaProdutividade, bolsaProdutividadeConsulta;
	
	/** Indica o filtro de participante externo para a consulta */
	private boolean filtroParticipante;
	
	/** Indica o filtro de bolsa de produtividade para a consulta */
	private boolean filtroBolsaProdutividade;
	
	/** Representa uma lista de tipos de participação para consulta */
	private List<TipoParticipacao> tiposParticiSelecConsulta;
	
	/** Representa um mapa dos tipos de participantes selecionados */
	private Map<TipoParticipacao, Boolean> mapTiposSelecionados;
	
	private List<ParticipanteProgramaIes> participantesPrograma;
	
	/** Variável usada para o ano da pesquisa */
	private int anoReferencias;
	
	/** Projetos de pesquisa associados ao participante externo */
	private List<ProjetoPesquisa> projetosPesquisa;
	
	/** Produções associadas ao participante externo */
	private List<Producao> producoes;
	
	/** Trabalhos de conclusão em que o paricipante possui associação como membro de banca */
	private List<TrabalhoConclusao> trabalhosConclusao;
	
	/** Orientações associadas ao participante externo */
	private List<Orientacao> orientacoes;
	
	/** Turmas associadas ao participante externo */
	private List<DocenteTurma> turmas;
	
	/** HashMap que indica a quantidade de orientação do nível de programa */
	HashMap<Long, HashMap<Long, Integer>> qtOrientacaoNivelPrograma;
	
	/** Data da desvinculação do participante */
	private Date dataVinculo;
	
	/** Tipo de participação selecionada para a funcionalidade de vincular */
	private TipoParticipacao tipoParticipacaoVinculo;
	
	/** Indica se a ação é de vincular ou de desvincular */
	private boolean vincular;
	
	private boolean checkAno,checkPeriodo;

	private Date dataInicial, dataFinal;
	
	private Map<Long, List<Date>> datasMembro = new HashMap<Long, List<Date>>();

	private boolean isProgramaAtivo;
	
	@PostConstruct
	private void init() throws DAOException, NegocioException {
		reset();
		
		if (isExisteParametro("acao")) {
			String acao = getParameter("acao");
			if (acao.equalsIgnoreCase("desvinculacao")) {
				preVinculo(false);
			}else if (acao.equalsIgnoreCase("vinculacao")) {
				preVinculo(true);
			}else if (acao.equalsIgnoreCase("referencias")) {
				preGerenciarReferencias();
			} else if (acao.equalsIgnoreCase("visualizacao")) {
				visualizar();
			} 
			return;
		} else {
			consulta();
		}
	}
	
	private void reset() {
		obj = new ParticipanteProgramaIes();
		
		ano = CalendarUtil.getAnoAtual();
		
		checkPeriodo = false;
		checkAno = true;
		dataInicial = null;
		dataFinal = null;


		filtroParticipante = false;
		filtroBolsaProdutividade = false;
		
		nomeParticipante = "";
		nomeParticipanteConsulta = null;
		
		bolsaProdutividade = "";
		bolsaProdutividadeConsulta = null;
		
		mapTiposSelecionados = new HashMap<TipoParticipacao,Boolean>();
		
		participantesPrograma = new ArrayList<ParticipanteProgramaIes>();
		
		dataVinculo = null;
		tipoParticipacaoVinculo = new TipoParticipacao();
	}
	
	public String consulta() throws DAOException {
		checkTransacao(TRANSACAO);
		
		anoConsulta = 0;
		nomeParticipanteConsulta = null;
		bolsaProdutividadeConsulta = null;
		tiposParticiSelecConsulta = null;
		participantesPrograma = new ArrayList<>();
		controladorPaginacao.setPaginacao(new PaginacaoListagem(1));
		
		erros = new ListaMensagens();
		
		if(checkPeriodo){
			ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "PerÃ­odo", erros );
		} else if (checkAno)
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", erros);


		if (ValidatorUtil.validateRequired(ano, "Ano", erros))
			anoConsulta = ano;
		
		if(filtroParticipante && ValidatorUtil.validateRequiredFiltroBusca(nomeParticipante, "Participante Externo", erros))
			nomeParticipanteConsulta = nomeParticipante;
		
		if(filtroBolsaProdutividade && ValidatorUtil.validateRequiredFiltroBusca(bolsaProdutividade, "Bolsa de Produtividade e Pesquisa", erros))
			bolsaProdutividadeConsulta = bolsaProdutividade;
		
		for (Entry<TipoParticipacao, Boolean> pares : mapTiposSelecionados.entrySet()) {
			if (pares.getValue()) {
				if (tiposParticiSelecConsulta == null)
					tiposParticiSelecConsulta = new ArrayList<>();
				
				tiposParticiSelecConsulta.add(pares.getKey());
			}
		}
		
		if (!erros.isEmpty()) {
			addMensagens(erros);
			return null;
		} else
			carregarDadosListagem();
		
		if (participantesPrograma.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{	
		Long idIes = getIdIesCoordenacao();	

		setIsProgramaAtivo();
		if(checkPeriodo){
			anoConsulta = 0;
		} else if(checkAno)
			anoConsulta = ano;

		participantesPrograma = getDao(ParticipanteExternoDao.class).findGeralListagem(	nomeParticipanteConsulta, 
				idIes,getProgramaAtual().getId(),tiposParticiSelecConsulta,anoConsulta,bolsaProdutividadeConsulta,
				controladorPaginacao.getPaginacao());
		
	}
	
	public String preCadastrar() throws DAOException {
		checkTransacao(TRANSACAO);
		
		participanteMBean.iniciarConversacao();
		return participanteMBean.iniciaCadastro(this);
	}
	
	public String finaliza(ParticipanteProgramaIes participante) throws NegocioException, DAOException {
		
		checkTransacao(TRANSACAO);
		
		try {
			processador.cadastro(participante);			
		} catch (NegocioException e) {
			throw e;
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao tentar cadastrar o participante externo.Por favor, verifique e tente novamente");
		}
		
		participanteMBean.finalizarConversacao();
		
		if (!isAlterar())
			addMensagemInformacao(String.format(MensagensArquitetura.CADASTRADO_COM_SUCESSO,"Participante Externo"));
		else
			addMensagemInformacao(String.format(MensagensArquitetura.ALTERADO_COM_SUCESSO,"Participante Externo"));
		
		return LISTAGEM;
	}
	
	public String desvincular() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO);
		
		processador.desvinculacao(obj, dataVinculo);
		
		addMensagemInformacao("O participante externo foi desvinculado com sucesso.");
		
		if(getDao(DocenteTurmaDao.class).findQtdParticipacaoByCategoriaPrograma(0, obj.getId(), 0, 0, 0, CalendarUtil.getAno(dataVinculo), true) > 0) 
			addMensagemAviso("ATENÇÃO! O participante externo possui referência(s) em turma(s) no ano da data informada.");
		
		return LISTAGEM;
	}
	
	public boolean isMostrarReferencia() throws NegocioException, DAOException {

		if (dataVinculo == null)
			return false;

		Date dataAtual = new Date();

		if (dataVinculo.after(dataAtual))
			return false;

		if(validaDataParticipacoesProjetoPesquisaOrientacao())
			return true;
		
		return false;
	}

	private boolean validaDataParticipacoesProjetoPesquisaOrientacao() throws NegocioException, DAOException {
		
		if (ValidatorUtil.isNotEmpty(obj)) {
			
			List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(obj.getRelacionamentoPessoa().getId(), 0, obj.getPrograma().getId());
			List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, 0, obj.getId(), 0, 0);

			return validatePeriodoConcomitanteProjeto(projetos) || validatePeriodoConcomitanteOrientacao(orientacoes);

		}
		
		return false;
	}
	
	public boolean validatePeriodoConcomitanteProjeto(List<MembroProjeto> projetos) throws NegocioException {
		
		ListaMensagens lista = new ListaMensagens();
		
		for (MembroProjeto m : projetos) {
			for (TipoParticipacaoParticipanteExterno participacoes : obj.getTiposParticipacao()) {
				if (ValidatorUtil.validaOrdemTemporalDatas(m.getDataInicio(), participacoes.getDataFim(), false, "Data fim", lista))
					return true;
			}
		}
		return false;
		
	}

	public boolean validatePeriodoConcomitanteOrientacao(List<Orientacao> orientacoes) throws NegocioException {

		ListaMensagens lista = new ListaMensagens();
		
		for (Orientacao orientacao : orientacoes) {
			for (TipoParticipacaoParticipanteExterno participacoes : obj.getTiposParticipacao()) {
				if (ValidatorUtil.validaOrdemTemporalDatas(orientacao.getInicio(), participacoes.getDataFim(), false, "Data fim", lista))
					return true;
			}
		}
		return false;
	}
	
	public String getAlertaReferencia() throws DAOException, NegocioException {

		if (ValidatorUtil.isNotEmpty(dataVinculo)) {
			
			List<Orientacao> orientacoes = orientacaoDao.findByRelacionamentoPrograma(obj.getRelacionamentoPessoa().getId(), 0, obj.getPrograma().getId());
			List<MembroProjeto> projetos = membroProjetoDao.findByCategoriaPrograma(0, 0, obj.getId(), 0, 0);

			boolean temProjetos = validatePeriodoConcomitanteProjeto(projetos);
			boolean temOrientacoes = validatePeriodoConcomitanteOrientacao(orientacoes);
			
			if(temProjetos && temOrientacoes)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do participante externo em projetos(s) de pesquisa e (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
			
			if (temProjetos)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do participante externo em projetos(s) de pesquisa será(ão) finalizado(s). Deseja realmente continuar?";

			if (temOrientacoes)
				return "ATENÇÃO! Ao concluir essa operação, o(s) vinculo(s) do participante externo em (co)orientação(ões) será(ão) finalizado(s). Deseja realmente continuar?";
		}
		return null;
	}
	
	public String vincular() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO);
		
		if(!validateVincular())
			return null;
		
		processador.vinculacao(obj, dataVinculo, tipoParticipacaoVinculo);
		
		ListaMensagemUtil.addMensagemSucesso("O participante externo foi vinculado com sucesso.");

		return redirect(LISTAGEM);
	}
	
	private boolean validateDesvincular(){
		
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(dataVinculo, lista, "Fim do Vínculo");
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	private boolean validateVincular() {
		
		ListaMensagens lista = new ListaMensagens();

		ValidatorUtil.validateRequired(tipoParticipacaoVinculo, "Tipo de Participação", lista);
		ValidatorUtil.validateRequired(dataVinculo, "Início do Vínculo", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
		
	}
	
	public String remove() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO);
		
		long idParticipanteProgramaIes = getParameterLong("id_participante");			
		
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipanteProgramaIes);
		
		processador.remocao(new ParticipanteProgramaIes(idParticipanteProgramaIes));
		
		ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Participante Externo"));
		
		return redirect(LISTAGEM);
	}
	
	@Override
	public String cancela() throws NegocioException {
		participanteMBean.finalizarConversacao();
		return LISTAGEM;
	}
	
	@Override
	public String preAlterar() throws Exception {
		checkTransacao(TRANSACAO);
		
		long idParticipante = 0;
		if (isExisteParametro("id_participante"))
			idParticipante = getParameterLong("id_participante");
		else if (getIdObj() != 0)
			idParticipante = getIdObj();
		
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipante);
		
		participanteMBean.iniciarConversacao();
		obj = new ParticipanteProgramaIes(idParticipante);
		
		return participanteMBean.iniciaAlteracao(this, obj);
	}
	
	private void preVinculo(boolean acaoVincular) throws DAOException, ContentNotFoundException{
		
		dataVinculo = null;
		
		long idParticipante = getParameterLong("id_participante");
		
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipante);
		
		obj = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		
		obj.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(idParticipante));
		
		obj.getRelacionamentoPessoa().setRelacionamentosOcorrencia(null);
		
		vincular = acaoVincular;
		
	}
	
	/**
	 * Responsável por inicializar a gerência de referências
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	private void preGerenciarReferencias() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		long idParticipante = getParameterLong("id_participante");			
		
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipante);
		
		obj = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		obj.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findProjetadoByPessoa(obj.getPessoa().getId()));
		
		obj.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(idParticipante));
		
		if (isExisteParametro("anoReferencia"))
			anoReferencias = getParameterInt("anoReferencia");
		else
			anoReferencias = getAnoAtual();
		
		datasMembro = new HashMap<Long, List<Date>>();
		
		atualizarReferencias();		
	}
	
	/**
	 * Método responsável pela atualização de referências
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String atualizarReferencias() throws DAOException, ConfiguracaoAmbienteException{
		
		if( ValidatorUtil.isEmpty(obj) ||  ValidatorUtil.isEmpty(obj.getRelacionamentoPessoa())
				|| ValidatorUtil.isEmpty(obj.getProgramaInstituicaoEnsino())
				|| ValidatorUtil.isEmpty(obj.getProgramaInstituicaoEnsino().getPrograma())
				) {
			addMensagemErro("Esta operação já havia sido processada, por favor, reinicie os procedimentos.");
			return getModuloObjAtual().getPagina();
		}
		
		if(checkPeriodo && validarPeriodo() ){
			anoConsulta = 0;
			anoReferencias = 0;
			projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaProgramaPeriodo(dataInicial, dataFinal, 0, 0, 0, obj.getId(), 0, 0);

			trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByMembroBanca(obj.getRelacionamentoPessoa().getId(),
																						obj.getProgramaInstituicaoEnsino().getPrograma().getId(), dataInicial,dataFinal);

			producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamentoPeriodo(0,	obj.getRelacionamentoPessoa().getId(),
																							obj.getProgramaInstituicaoEnsino().getPrograma().getId(), dataInicial, dataFinal);


			orientacoes = getDao(OrientacaoDao.class).findByProgramaPessoaTipoRelacionamentoAnoPeriodo(obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																					obj.getPessoa().getId(), TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO,
																					dataInicial, dataFinal);

			turmas = getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocentePeriodo(0, obj.getRelacionamentoPessoa().getId(), obj.getPrograma().getId(), dataInicial, dataFinal);
		} else if(checkAno) {
			anoConsulta = ano;
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(anoReferencias, 0, 0, obj.getId(), 0, 0);
		
		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByMembroBanca(	obj.getRelacionamentoPessoa().getId(), 
																					obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																					anoReferencias);
		
		producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,	obj.getRelacionamentoPessoa().getId(), 
																						obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																						anoReferencias);
		
		
		orientacoes = getDao(OrientacaoDao.class).findByProgramaPessoaTipoRelacionamentoAno(obj.getProgramaInstituicaoEnsino().getPrograma().getId(),
																				obj.getPessoa().getId(),
																				TipoRelacionamentoPessoa.TIPO_PARTICIPANTE_EXTERNO,
																				anoReferencias);
		
			turmas = getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(0, obj.getRelacionamentoPessoa().getId(), obj.getPrograma().getId(), anoReferencias);
		}

		List<MembroProjeto> vinculos = getDao(MembroProjetoDao.class).findByCategoriaPrograma(0, 0, obj.getId(), 0, 0);

		carregaDatasMembro(vinculos);
		
		// Se tiver turmas, verificar quais sao os seus cursos e entao o nivel de ensino da turma
		if (!ValidatorUtil.isEmpty(turmas)){
			long[] idsTurma = new long[turmas.size()];
			for (int i = 0 ; i < turmas.size() ; i++){
				idsTurma[i] = turmas.get(i).getTurma().getId();
			}
			Map<Long,List<TurmaDisciplinaCurso>> mapaTurmas = getDao(TurmaDisciplinaCursoDao.class).findByTurmas(idsTurma);
			
			for (DocenteTurma dt : turmas) {
				if (mapaTurmas.containsKey(dt.getTurma().getId()))
					dt.getTurma().setTurmaDisciplinaCurso(mapaTurmas.get(dt.getTurma().getId()));
			}
		}
		
		return null;
	}
	
	private void carregaDatasMembro(List<MembroProjeto> vinculos) {
		List<Date> periodo = null;
		for (MembroProjeto membroProjeto : vinculos) {
			periodo = new ArrayList<Date>();
			periodo.add(membroProjeto.getDataInicio());
			periodo.add(membroProjeto.getDataFim());
			datasMembro.put(membroProjeto.getProjeto().getId(), periodo);
		}
	}
	
	public Date getMembroDataInicio(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(0);
		else
			return null;
	}
	
	public Date getMembroDataFim(Long idProjetoPesquisa) {
		if(!datasMembro.isEmpty())
			return datasMembro.get(idProjetoPesquisa).get(1);
		else
			return null;
	}
	
	/**
	 * Método responsável pela visualização dos dados referentes ao participante externo
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO, "coletaOnline.consultaGeral.participanteExterno");
		
		long idParticipante = getParameterLong("id_participante");
		
		getGenericDao().checkExitencia(ParticipanteProgramaIes.class, idParticipante);
		
		objView = getGenericDao().findByPrimaryKey(ParticipanteProgramaIes.class, idParticipante);
		
		objView.setTiposParticipacao(getDao(TipoParticipacaoParticipanteExternoDao.class).findProjetadoByParticipanteProgIes(objView.getId()));
		
		objView.getPessoaFisica().setTituloPessoaFisica(getDao(TituloPessoaFisicaDao.class).findTituloMaisRecenteByPessoa(objView.getPessoa().getId()));
		objView.getPessoa().setCorreioEletronico(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(objView.getPessoa().getId()));
		objView.getPessoaFisica().setNomesAbreviados(getDao(NomeAbntDao.class).findAllByPessoaFisica(objView.getPessoa().getId()));
		
		objView.setSicaBolsaPessoa(new SicaBolsaPessoa());
		objView.getSicaBolsaPessoa().setPessoa(objView.getPessoaFisica());
		objView.getSicaBolsaPessoa().setSicaBolsa(getDao(SicaBolsaDao.class).findByDocumento(objView.getPessoa().getCPFouPassaporte().getNumeroIdentificadorRegistrado()));
		
		
		boolean existeAbreviaturaPrincipal = false;
		for(NomeAbnt n : objView.getPessoaFisica().getNomesAbreviados()){
			if(!existeAbreviaturaPrincipal && n.getInPrincipal().equals('S')){
				n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
				existeAbreviaturaPrincipal = true;
			}
			else{
				n.setNomeAbntPrincipal(false);
			}
		}
		
		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(0, 0, 0, objView.getId(), 0, 0);
		
		producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,	objView.getRelacionamentoPessoa().getId(), 
				objView.getPrograma().getId(),
																						0);		
	
		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByMembroBanca(	objView.getRelacionamentoPessoa().getId(), 
				objView.getPrograma().getId(),
																					0);
		
		
		qtOrientacaoNivelPrograma = getDao(OrientacaoDao.class).findOrientacoesParticipanteExternoAtivoByPrograma(	objView.getPrograma().getId(), 
																							true, 
																							objView.getPessoa().getId(), 
																							0, 
																							false);
		
		List<MembroProjeto> vinculos  = getDao(MembroProjetoDao.class).findByCategoriaPrograma(0, 0, idParticipante, 0, 0);

		carregaDatasMembro(vinculos);
	}
	
	/**
	 * Retorna a quantidade de orientações de mestrado do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesMestradoAcademico(){
		
		long idPrograma = objView.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.MESTRADO_ACADEMICO))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.MESTRADO_ACADEMICO);
	}
	
	/**
	 * Retorna a quantidade de orientações de mestrado profissional do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesMestradoProfissional(){
		
		long idPrograma = objView.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.MESTRADO_PROFISSIONAL))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.MESTRADO_PROFISSIONAL);
	}
	
	/**
	 * Retorna a quantidade de orientações de doutorado do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesDoutorado(){
		
		long idPrograma = objView.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.DOUTORADO))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.DOUTORADO);
	}
	
	/**
	 * Retorna a quantidade de orientações de doutorado profissional do participante externo
	 * 
	 * @return
	 */
	public int getQteOrientacoesDoutoradoProfissional(){
		
		long idPrograma = objView.getProgramaInstituicaoEnsino().getPrograma().getId();
		
		if(		qtOrientacaoNivelPrograma == null || 
				!qtOrientacaoNivelPrograma.containsKey(idPrograma) || 
				!qtOrientacaoNivelPrograma.get(idPrograma).containsKey(GrauAcademico.DOUTORADO_PROFISSIONAL))
			return 0;
		
		return qtOrientacaoNivelPrograma.get(idPrograma).get(GrauAcademico.DOUTORADO_PROFISSIONAL);
	}
	
	/**
	 * Verifica se o programa é em rede
	 * 
	 * @return
	 */
	public boolean isProgramaRede(){
		return ProgramaUtil.isProgramaEmAssociacao(getProgramaAtual());
	}
	
	public boolean isDesabilitarAlteracaoDadosOutrasIes(ParticipanteProgramaIes partProgIes) throws DAOException {		
		return  getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && 
				!getProgramaIesAtual().getPrincipal() && getProgramaIesAtual().getId() != partProgIes.getProgramaInstituicaoEnsino().getId() &&
				!isPermiteCoordLocalAlterarParticipantesOutrasIes();   		
	}
	
	public List<TipoParticipacao> getTiposParticipacaoConsulta() {
		List<TipoParticipacao> lista = getDao(TipoParticipacaoDao.class).findProjetadoAllAtivos();
		for (TipoParticipacao item : lista) {
			if (item.getId() == TipoParticipacao.POS_DOC)
				lista.remove(item);
		}
		return lista;
	}
	
	public List<ParticipanteProgramaIes> getParticipantesPrograma() {
		return participantesPrograma;
	}

	public ControladorPaginacaoListagem getControladorPaginacao() {
		return controladorPaginacao;
	}

	public void setControladorPaginacao(ControladorPaginacaoListagem controladorPaginacao) {
		this.controladorPaginacao = controladorPaginacao;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public String getNomeParticipante() {
		return nomeParticipante;
	}

	public void setNomeParticipante(String nomeParticipante) {
		this.nomeParticipante = nomeParticipante;
	}

	public String getBolsaProdutividade() {
		return bolsaProdutividade;
	}

	public void setBolsaProdutividade(String bolsaProdutividade) {
		this.bolsaProdutividade = bolsaProdutividade;
	}

	public boolean isFiltroParticipante() {
		return filtroParticipante;
	}

	public void setFiltroParticipante(boolean filtroParticipante) {
		this.filtroParticipante = filtroParticipante;
	}

	public boolean isFiltroBolsaProdutividade() {
		return filtroBolsaProdutividade;
	}

	public void setFiltroBolsaProdutividade(boolean filtroBolsaProdutividade) {
		this.filtroBolsaProdutividade = filtroBolsaProdutividade;
	}

	public Map<TipoParticipacao, Boolean> getMapTiposSelecionados() {
		return mapTiposSelecionados;
	}

	public void setMapTiposSelecionados(Map<TipoParticipacao, Boolean> mapTiposSelecionados) {
		this.mapTiposSelecionados = mapTiposSelecionados;
	}

	public TipoParticipacao getTipoParticipacaoVinculo() {
		return tipoParticipacaoVinculo;
	}

	public void setTipoParticipacaoVinculo(TipoParticipacao tipoParticipacaoVinculo) {
		this.tipoParticipacaoVinculo = tipoParticipacaoVinculo;
	}

	public Date getDataVinculo() {
		return dataVinculo;
	}

	public void setDataVinculo(Date dataVinculo) {
		this.dataVinculo = dataVinculo;
	}

	public boolean isVincular() {
		return vincular;
	}

	public void setVincular(boolean vincular) {
		this.vincular = vincular;
	}

	public int getAnoReferencias() {
		return anoReferencias;
	}

	public void setAnoReferencias(int anoReferencias) {
		this.anoReferencias = anoReferencias;
	}

	public List<ProjetoPesquisa> getProjetosPesquisa() {
		return projetosPesquisa;
	}

	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
		this.projetosPesquisa = projetosPesquisa;
	}

	public List<Producao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<Producao> producoes) {
		this.producoes = producoes;
	}

	public List<TrabalhoConclusao> getTrabalhosConclusao() {
		return trabalhosConclusao;
	}

	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
		this.trabalhosConclusao = trabalhosConclusao;
	}

	public List<Orientacao> getOrientacoes() {
		return orientacoes;
	}

	public void setOrientacoes(List<Orientacao> orientacoes) {
		this.orientacoes = orientacoes;
	}

	public List<DocenteTurma> getTurmas() {
		return turmas;
	}

	public void setTurmas(List<DocenteTurma> turmas) {
		this.turmas = turmas;
	}
	
	public IdentificadorRegistrado getOrcid() {
		for (IdentificadorRegistrado ir : objView.getPessoa().getIdentificadoresRegistrados()) {
			if (TipoIdentificadorRegistrado.ORCID == ir.getTipoIdentificadorRegistrado().getId()) {
				return ir;
			}
		}
		return null;
	}
	
	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkPeriodo = !checkAno;
		this.checkAno = checkAno;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkAno = !checkPeriodo;
		this.checkPeriodo = checkPeriodo;
	}

	public Date getDataInicial() {
		return dataInicial;
	}

	public void setDataInicial(Date dataInicial) {
		this.dataInicial = dataInicial;
	}

	public Date getDataFinal() {
		return dataFinal;
	}

	public void setDataFinal(Date dataFinal) {
		this.dataFinal = dataFinal;
	}

	public void limpaPeriodo(){
		dataInicial = null;
		dataFinal = null;
		anoReferencias = CalendarUtil.getAnoAtual();
	}

	private boolean validarPeriodo(){
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		if(ValidatorUtil.isEmpty(dataInicial) && ValidatorUtil.isEmpty(dataFinal))
			lista.addErro("Data de inicio e fim de período: campo selecionado deve ser de preenchimento obrigatório");
		addMensagemErro(lista);
		return lista.isEmpty();
	}
	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
}
