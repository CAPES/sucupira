//package br.gov.capes.sucupira.coletaonline.jsf;
//
//import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;
//
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.HashSet;
//import java.util.LinkedHashMap;
//import java.util.List;
//
//import javax.ejb.EJB;
//import javax.enterprise.context.SessionScoped;
//import javax.faces.event.AjaxBehaviorEvent;
//import javax.faces.model.SelectItem;
//import javax.inject.Inject;
//import javax.inject.Named;
//
//import org.apache.commons.validator.routines.EmailValidator;
//
//import com.steadystate.css.parser.ParseException;
//
//import br.gov.capes.arq.exceptions.ArqException;
//import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
//import br.gov.capes.arq.exceptions.ContentNotFoundException;
//import br.gov.capes.arq.exceptions.DAOException;
//import br.gov.capes.arq.exceptions.NegocioException;
//import br.gov.capes.arq.exceptions.ServiceException;
//import br.gov.capes.arq.jsf.PaginacaoListagem;
//import br.gov.capes.arq.mensagem.ListaMensagens;
//import br.gov.capes.arq.mensagem.MensagensArquitetura;
//import br.gov.capes.arq.parametrizacao.ParametroHelper;
//import br.gov.capes.arq.parametrizacao.ParametrosGerais;
//import br.gov.capes.arq.util.CalendarUtil;
//import br.gov.capes.arq.util.CloneUtil;
//import br.gov.capes.arq.util.StringUtil;
//import br.gov.capes.arq.util.ValidatorUtil;
//import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
//import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
//import br.gov.capes.corporativo.dao.NomeAbntDao;
//import br.gov.capes.corporativo.dao.PapelPessoaDao;
//import br.gov.capes.corporativo.dao.PessoaDao;
//import br.gov.capes.corporativo.dominio.CorreioEletronico;
//import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;
//import br.gov.capes.corporativo.dominio.GrauAcademico;
//import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
//import br.gov.capes.corporativo.dominio.NomeAbnt;
//import br.gov.capes.corporativo.dominio.Pais;
//import br.gov.capes.corporativo.dominio.PapelPessoa;
//import br.gov.capes.corporativo.dominio.PessoaFisica;
//import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
//import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
//import br.gov.capes.discentelegado.dao.DiscenteLegadoDao;
//import br.gov.capes.discentelegado.dominio.DiscenteLegado;
//import br.gov.capes.discentelegado.dominio.PessoaBolsaLegado;
//import br.gov.capes.sucupira.coletaonline.dao.DiscenteDao;
//import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoCursoDao;
//import br.gov.capes.sucupira.coletaonline.dao.DiscenteSituacaoDao;
//import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
//import br.gov.capes.sucupira.coletaonline.dao.DocenteTurmaDao;
//import br.gov.capes.sucupira.coletaonline.dao.OrientacaoDao;
//import br.gov.capes.sucupira.coletaonline.dao.ParticipanteExternoDao;
//import br.gov.capes.sucupira.coletaonline.dao.ProducaoDao;
//import br.gov.capes.sucupira.coletaonline.dao.ProjetoPesquisaDao;
//import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
//import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoOrientadorDao;
//import br.gov.capes.sucupira.coletaonline.dominio.Discente;
//import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacao;
//import br.gov.capes.sucupira.coletaonline.dominio.DiscenteSituacaoCurso;
//import br.gov.capes.sucupira.coletaonline.dominio.DocenteTurma;
//import br.gov.capes.sucupira.coletaonline.dominio.Orientacao;
//import br.gov.capes.sucupira.coletaonline.dominio.Producao;
//import br.gov.capes.sucupira.coletaonline.dominio.ProjetoPesquisa;
//import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
//import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
//import br.gov.capes.sucupira.coletaonline.integracaodiscentelegado.ServicoDiscenteLegado;
//import br.gov.capes.sucupira.coletaonline.negocio.OrientacaoHelper;
//import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente;
//import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorDiscente2;
//import br.gov.capes.sucupira.curso.dao.CursoDao;
//import br.gov.capes.sucupira.curso.dominio.Curso;
//import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
//import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
//import br.gov.capes.sucupira.gestaoppg.dao.ProgramaMinterDinterDao;
//import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaMinterDinter;
//
///**
// * Responsável por realizar as operações que envolve Discentes
// * 
// * @author Jusabe Samuel
// *
// */
////@Named("discenteMBean")
////@SessionScoped
//public class DiscenteMBean extends AbstractCadastroPessoaMBean<Discente>{
//
//	/** Páginas usadas no caso de uso de discente */
//	public final static String CADASTRAR = "/coleta_online/discente/formDiscente";
//	public final static String LISTAGEM = "/coleta_online/discente/listaDiscente";
//	public final static String VIEW = "/coleta_online/discente/viewDiscente";
//	public final static String GERENCIAR_REFERENCIAS = "/coleta_online/discente/gerenciarReferencias";
//
//	private final static String TRANSACAO_REFERENCIAS = "coletaOnline_discentes_gerenciarReferencias";
//	private static final String TRANSACAO = "coletaOnline.discentes.gerenciar";
//
//	/** Responsável por realizar as validações de negócio referente a Discentes */
////	@EJB
//	private ProcessadorDiscente processador;
//	
//	@EJB
//	private ProcessadorDiscente2 processador2;
//
//	/** Responsável pela sincronização do Discente no Sucupira com o Discente no Legado */
//	@Inject
//	private ServicoDiscenteLegado servicoDiscenteLegado;
//
//	/** Responsável pelas consultas referentes a Discente */
//	@Inject
//	DiscenteDao discenteDao;
//
//
//	/** Booleanos que filtram os campos de busca dos Discentes */
//	private boolean checkDiscente, checkNivel, checkSituacao, checkMinterDinter, checkInstituicao;
//
//	/** Variáveis usadas nos filtros */
//	private List<SelectItem> comboIes;
//	private List<SelectItem> comboSituacao;
//	private List<SelectItem> comboMinterDinter;
//	private long idNivel, idSituacao, idMinterDinter, idIes;
//	private String nomeDiscente;
//	private int ano;
//
//	/** Variáveis usadas como parâmetro no método de consulta */
//	private long idNivelConsulta, idSituacaoConsulta, idMinterDinterConsulta, idIesConsulta;
//	private String nomeDiscenteConsulta;
//
//	private Long idNivelExcluir;
//
//	/** Map usado para montagem  */
//	private LinkedHashMap<Long, List<Discente>> mapDiscentes;
//
//	/** Combos usados no cadastro do Discente */
//	private List<SelectItem> comboSituacaoCadastro;
//
//	/** Variáveis para abreviatura */
//	private NomeAbnt abreviatura;
//	private List<NomeAbnt> abreviaturas;
//	private List<NomeAbnt> abreviaturasRemovidas;
//
//	/** Trabalho de conclusão do Discente*/
//	private TrabalhoConclusaoOrientador trabalhoOrientador;
//	
//	/** Trabalho de conclusão do Discente*/
//	private TrabalhoConclusaoOrientador trabalhoOrientadorView; 
//
//	/** Matrícula do Discente */
//	private DiscenteSituacaoCurso dscMatriculado;
//
//	/** Indica o Orientador a ser alterado ou cadastrado. */
//	private Orientacao orientador;
//
//	/** ID do nível do Discente antes da alteração */
//	private long idNivelAntigo;
//
//	/** informa se irá mostrar ou não o formulário do Orientador */
//	private boolean showFormOrientador;
//
//	/** Informa se o Discente pode receber complementação financeira ou atuar como Docente */
//	private boolean checkComplFinanceira;
//
//	/** Projetos de pesquisa associados ao Discente.*/
//	private List<ProjetoPesquisa> projetosPesquisa;
//
//	/** Produções intelecruais associadas ao Discente.*/
//	private List<Producao> producoes;
//
//	/** Trabalhos de Conclusão associados ao Discente */
//	private List<TrabalhoConclusao> trabalhosConclusao;
//
//	/** Turmas associadas ao Discente */
//	private List<DocenteTurma> turmas;
//
//	/** Mapa de turmas associadas ao Discente */
//	private HashMap<Long, String> mapaTurmas;
//	
//	/** Guarda o atual programa minter dinter do discente antes de ser alterado */
//	private ProgramaMinterDinter minterDinterAtual;
//	
//	/**
//	 * Objeto Necessidades Especiais selecionado em tela.
//	 */
//	private EPortadorNecessidadesEspeciais portadorNecessidadesEspeciais;
//
//	/**
//	 * Construtor da classe
//	 */
//	public DiscenteMBean() {
//		obj = new Discente();
//		obj.setIdentificador(new IdentificadorRegistrado());
//		obj.getIdentificador().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
//		obj.inicializarVariaveis();
//		setRenderizaAbreviatura(true);
//		setRenderizaEmail(true);
//	}
//
//	/**
//	 * Inicializa os dados da listagem dos Discentes
//	 */
//	private void resetDadosListagem(){
//
//		checkInstituicao = false;
//		checkDiscente = false;
//		checkNivel = false;
//		checkSituacao = false;
//		checkMinterDinter =  false;
//
//		ano = 0;
//		idIes = 0;
//		idNivel = 0;
//		idSituacao = 0;
//		idMinterDinter = 0;
//		nomeDiscente = "";
//
//		mapDiscentes = new LinkedHashMap<Long, List<Discente>>();
//
//		setPaginacao(new PaginacaoListagem(1));
//		setPaginaListagem(LISTAGEM);
//	}
//
//	/**
//	 * Limpa os dados para o cadastro do Discente
//	 */
//	private void resetDadosCadastro(){
//
//		obj = new Discente();
//		obj.setGrauAcademico(new GrauAcademico());
//		obj.setIdentificador(new IdentificadorRegistrado());
//		obj.getIdentificador().setTipoIdentificadorRegistrado(new TipoIdentificadorRegistrado());
//		obj.inicializarVariaveis();
//
//		portadorNecessidadesEspeciais = EPortadorNecessidadesEspeciais.NAO_INFORMADO;
//		
//		resetOrientador();
//
//		abreviatura = new NomeAbnt();
//		abreviaturas = new ArrayList<NomeAbnt>();
//		abreviaturasRemovidas = new ArrayList<NomeAbnt>();
//
//		showFormOrientador = false;
//		checkComplFinanceira = false;
//
//		trabalhoOrientador = null;
//		dscMatriculado = null;
//
//		idNivelAntigo = 0;
//		
//		minterDinterAtual = new ProgramaMinterDinter();
//
//		setAlterarPessoa(false);
//		setDisableDados(false);
//	}
//
//	/**
//	 * Responsável por redirecionar para a página de listagem
//	 * 
//	 * @return
//	 * @throws DAOException 
//	 * @throws Exception 
//	 */
//	public String entrarManutencaoDiscente() throws DAOException {
//		checkTransacao(TRANSACAO);		
//
//		resetDadosListagem();
//
//		Long idIesCombo = getIdIesCoordenacao();		
//		comboIes = toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(), idIesCombo, null), "id", "nmPessoa");
//		comboSituacao = toSelectItens(getDao(DiscenteSituacaoDao.class).getAllSituacoesDiscenteAtivas(), "id", "denominacao");
//		comboMinterDinter = toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId()), "id", "descricao");
//
//		Boolean permiteCoordenadorLocalVisualizarDadosOutrasIes = ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.PERMITE_COORD_LOCAL_VISUALIZAR_DADOS_OUTRAS_IES);				
//		if(getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && ! getProgramaIesAtual().getPrincipal() && ! permiteCoordenadorLocalVisualizarDadosOutrasIes) {
//			checkInstituicao = true;			
//			idIes = getIdIesCoordenacao();
//		}
//
//		ano = CalendarUtil.getAnoAtual();
//
//		return redirect(consultar());
//	}
//
//	/**
//	 * Método responsável por validar os filtros para a consulta do Discente
//	 * 
//	 * @return
//	 */
//	private boolean validateConsulta(){
//		ListaMensagens lista = new ListaMensagens();
//
//		ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
//
//		if(checkInstituicao)
//			ValidatorUtil.validateRequiredFiltroBusca(idIes, "Instituição de Ensino Superior", lista);
//		if(checkDiscente)
//			ValidatorUtil.validateRequiredFiltroBusca(nomeDiscente, "Discente", lista);
//		if(checkNivel)
//			ValidatorUtil.validateRequiredFiltroBusca(idNivel, "Nível", lista);
//		if(checkSituacao)
//			ValidatorUtil.validateRequiredFiltroBusca(idSituacao, "Situação", lista);
//		if(checkMinterDinter)
//			ValidatorUtil.validateRequiredFiltroBusca(idMinterDinter, "Proposta Minter/Dinter - Instituição Receptora" , lista);
//
//		addMensagens(lista);
//
//		return lista.isEmpty();
//	}
//
//	/**
//	 * Responsável por realizar a consulta dos Discentes
//	 * 
//	 * @return
//	 * @throws DAOException 
//	 */
//	public String consultar() throws DAOException{
//		checkTransacao(TRANSACAO);
//
//		if(!validateConsulta())
//			return null;
//
//		idIesConsulta = 0;
//		idNivelConsulta = 0;
//		idSituacaoConsulta = 0;
//		idMinterDinterConsulta = 0;
//		nomeDiscenteConsulta = null;
//
//		mapDiscentes = new LinkedHashMap<Long, List<Discente>>();
//
//		if(checkDiscente || checkMinterDinter || checkNivel || checkSituacao)
//			idNivelExcluir = null;
//		else
//			idNivelExcluir = GrauAcademico.BACHARELADO;
//
//		if(checkInstituicao)
//			idIesConsulta = idIes;
//
//		if(checkDiscente)
//			nomeDiscenteConsulta = nomeDiscente;
//
//		if(checkNivel) 
//			idNivelConsulta = idNivel;
//
//		if(checkSituacao)
//			idSituacaoConsulta = idSituacao;
//
//		if(checkMinterDinter)
//			idMinterDinterConsulta = idMinterDinter;
//
//		getPaginacao().setPaginaAtual(1);
//
//		carregarDadosListagem();
//
//		if(mapDiscentes.isEmpty())
//			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
//
//		return LISTAGEM;
//	}
//
//
//	/**
//	 * Método que carrega os dados da listagem na paginação
//	 * 
//	 * @throws DAOException 
//	 */
//	@Override
//	public void carregarDadosListagem() throws DAOException{
//
//		mapDiscentes = new LinkedHashMap<Long, List<Discente>>();
//
//		List<Discente> discentes = discenteDao.findGeral(	idIesConsulta, 
//				getProgramaAtual().getId(), 
//				nomeDiscenteConsulta, 
//				idNivelConsulta,
//				idNivelExcluir,
//				idSituacaoConsulta, 
//				idMinterDinterConsulta, 
//				ano, 
//				getPaginacao());
//
//		for(Discente d : discentes){
//			if(!mapDiscentes.containsKey(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()))
//				mapDiscentes.put(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), new ArrayList<Discente>());
//
//			mapDiscentes.get(d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId()).add(d);
//		}
//
//		if(!discentes.isEmpty())
//			getDao(OrientacaoDao.class).fillOrientadorPrincipalByDiscentes(discentes, ano);
//
//	}
//
//
//	/**
//	 * Responsável por visualizar os dados de um Discente
//	 * 
//	 * @return
//	 * @throws ContentNotFoundException 
//	 * @throws Exception 
//	 * @throws ConfiguracaoAmbienteException 
//	 */
//	public void visualizar() throws DAOException{
//		checkTransacao(TRANSACAO, "coletaOnline.discentes.visualizar", "coletaOnline.consultaGeral.discente");
//
//		long idDiscente = getParameterLong("idDiscente");
//		getGenericDao().checkExitencia(Discente.class, idDiscente);
//
//		objView = discenteDao.findByPrimaryKey(Discente.class, idDiscente);
//
//		if(objView.getPessoa().getPais()!= null && ValidatorUtil.isEmpty(objView.getPessoa().getPais().getNmNacionalidade())) {
//			objView.getPessoa().getPais().setNmNacionalidade(objView.getPessoa().getPais().getNmPais());
//		}		
//
//		objView.setDiscenteLegado(new DiscenteLegado());
//		if(!isEmpty(objView.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())){
//			objView.getDiscenteLegado().setBolsas(getDao(DiscenteLegadoDao.class).findBolsasDiscenteLegadoSituacao(	objView.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado(), true, null));
//
//			objView.getDiscenteLegado().setBolsasDeclaratorias(getDao(DiscenteLegadoDao.class).findBolsasDeclaratorias(	objView.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado(), true, null));
//		}
//
//		objView.getDiscenteLegado().setBolsasDiversas(getDao(DiscenteLegadoDao.class).findBolsasDiversas(objView.getPessoa().getId(),
//																										PessoaBolsaLegado.getIdNivelBolsaByNivelAcademico(objView.getGrauAcademico().getId()),
//																										objView.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
//																										objView.getDiscenteLegado().getBolsas(),
//																										objView.getDiscenteLegado().getBolsasDeclaratorias()));	
//
//		objView.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(objView.getId()));
//
//		objView.setCorreioDiscente(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(objView.getPessoa().getId()));
//
//		objView.setOrientadores(discenteDao.findOrientadores(objView.getId()));
//
//		objView.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(objView.getId()));
//
//		trabalhoOrientadorView = getDao(TrabalhoConclusaoOrientadorDao.class).findByDiscente(objView.getId());
//
//		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(ano, objView.getId(), 0, 0);
//
//		producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,objView.getRelacionamentoPessoa().getId(), objView.getPrograma().getId(), ano);
//
//		abreviaturas = getDao(NomeAbntDao.class).findProjetadoByPessoaFisica(objView.getPessoa().getId());
//
//		objView.getPrograma().setSelecionado(getDao(ProgramaDao.class).isProgramaEmAssociacao(objView.getPrograma().getId()));
//	}
//
//	/**
//	 * Método usado para preparar as variáveis necessárias para o cadastro do Discente
//	 * 
//	 * @return
//	 * @throws Exception
//	 */
//	public String preCadastrar() throws Exception {
//		checkTransacao(TRANSACAO);
//
//		if(getProgramaAtual().getSituacaoPrograma().getTipoSituacao().isEmDesativacao()){
//			addMensagemErro("Não é possível cadastrar discentes, pois o programa está em processo de desativação.");
//			return null;
//		}
//
//		iniciarOperacao();
//
//		resetDadosCadastro();
//
//		preencherCombosCadastro();
//
//		if(!isProgramaEmRede()){
//			obj.getAssociacaoIesDiscenteAtual().setInstituicaoEnsino(getProgramaIesAtual().getInstituicaoEnsino());
//			obj.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(getProgramaIesAtual());
//		}
//
//		obj.setAutorizaComplFinanceira(checkComplFinanceira);
//
//		obj.setPrograma(getProgramaAtual());
//
//		return redirect(CADASTRAR);
//	}
//
//	/**
//	 * Responsável por carregar os dados da pessoa ao digitar o CPF
//	 * 
//	 * @throws ConfiguracaoAmbienteException 
//	 * @throws DAOException 
//	 * @throws ArqException 
//	 */
//	@Override
//	public void atualizarValoresPessoaCPF(AjaxBehaviorEvent e) throws DAOException, ConfiguracaoAmbienteException{
//
//		List<IdentificadorRegistrado> identificadores = new ArrayList<>();
//		if(ValidatorUtil.isNotEmpty(obj.getIdentificador().getNumeroIdentificadorRegistrado())){
//			identificadores.addAll(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(	obj.getIdentificador().getTipoIdentificadorRegistrado().getId(),
//																									obj.getIdentificador().getNumeroIdentificadorRegistrado()));
//		}
//		
//		PessoaFisica p;
//		
//		if(!isEmpty(identificadores)){
//			obj.setIdentificador(identificadores.get(0));
//			p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(obj.getIdentificador().getPessoa().getId());
//			p.setPaisExpedidor(obj.getIdentificador().getPaisExpedidor());
//			p.setDsIdentificadorRegistrado(obj.getIdentificador().getNumeroIdentificadorRegistrado());
//			p.setTipoIdentificador(obj.getIdentificador().getTipoIdentificadorRegistrado());
//			
//		}else{
//			p = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
//					obj.getIdentificador().getNumeroIdentificadorRegistrado(), 
//					obj.getIdentificador().getTipoIdentificadorRegistrado().getId());
//		}
//		
//		if(!isEmpty(p)){
//
//			PapelPessoa pp = getDao(PapelPessoaDao.class).findPapelPessoaByPessoaTipoPapel(p.getId(), TipoPapelPessoa.TIPO_PAPEL_DISCENTE);
//
//			if(!isEmpty(pp))
//				obj.setPapelPessoa(pp);
//
//			CorreioEletronico correio =  getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(p.getId());
//			if (correio != null)
//				obj.setCorreioDiscente(CloneUtil.clone(correio));
//			else
//				obj.setCorreioDiscente(new CorreioEletronico());
//
//			abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(p.getId());
//
//			setDisableDados(true);
//
//			p.setEmails(getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(p.getId()));
//			
//			p.getPais();			
//			p.getPaisExpedidor();
//			obj.setPessoa(p);
//		}else{
//
//			abreviaturas = new ArrayList<NomeAbnt>();
//
//			obj.inicializaRelacionamento();
//
//			try {
//				if(obj.getIdentificador().getTipoIdentificadorRegistrado().isCPF()){
//					setDisableDados(true);
//
//					obj.getPessoa().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
//
//					//Se o identificador nao for vazio busca na receita
//					if(!isEmpty(obj.getIdentificador().getNumeroIdentificadorRegistrado()))
//						servicoPessoa.carregarPessoaFisica(obj.getIdentificador().getNumeroIdentificadorRegistrado(), (PessoaFisica)obj.getPessoa());
//
//				}else{
//
//					setDisableDados(false);
//					obj.getPessoa().setPaisExpedidor(new Pais());					
//				}
//
//			} catch (Exception e1) {
//				// Caso não encontre o cpf, significa que a pessoa não existe
//				addMensagemErroAjax("CPF informado é inválido e/ou não consta na base de dados da Receita Federal.", e.getComponent().getClientId());
//
//				e1.printStackTrace();
//				return;
//			}
//		}
//
//		if( ! ValidatorUtil.isEmpty(p)) {
//			PessoaHelper.preencherColecoesPessoa(p);
//		}
//
//		for(NomeAbnt n : abreviaturas)
//			n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
//
//		if(obj.getPessoa().getPais() == null) {
//			obj.getPessoa().setPais(new Pais(Pais.PAIS_BRASIL));
//		}
//
//		if(obj.getPessoa().getPaisExpedidor() == null) {
//			obj.getPessoa().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
//		}
//
//		atualizaAbreviatura();		
//	}
//
//	/**
//	 * Método responsável por inicializar a alteração do gerenciamento de referências
//	 * 
//	 * @return
//	 * @throws Exception
//	 */
//	public String preAlterarPorGerenciarReferencias() throws Exception{
//
//		entrarManutencaoDiscente();
//		preAlterar();
//
//		return CADASTRAR;
//	}
//
//	@Override
//	public String preAlterar() throws Exception  {
//		checkTransacao(TRANSACAO);
//
//		resetDadosCadastro();
//
//		long idDiscente = getParameterLong("id_discente");
//
//		if(isAlteracaoColeta()){
//			idDiscente = getIdObj();
//			entrarManutencaoDiscente();
//			setAlteracaoColeta(false);
//		}
//
//		iniciarOperacao();
//
//		obj = getGenericDao().findByPrimaryKey(Discente.class, idDiscente);
//		obj.setSituacaoAtual(getDao(DiscenteSituacaoCursoDao.class).findAtualByDiscente(idDiscente));
//		preencherCombosCadastro();
//
//		if(obj == null){
//			addMensagemErro("O discente não encontra-se mais na base de dados.");
//			return cancelar();
//		}
//
//		PessoaHelper.preencherColecoesPessoa(obj.getPessoa());			
//
//		obj.getPessoa().getPais();
//		//Devido o cache do hibernate
//		if( obj.getPessoa().getPais() != null ) {
//			obj.getPessoa().setPais(CloneUtil.clone(obj.getPessoa().getPais()));
//		}
//
//		if( obj.getPessoa().getPaisExpedidor() != null ) {
//			obj.getPessoa().setPaisExpedidor(CloneUtil.clone(obj.getPessoa().getPaisExpedidor()));
//		}
//
//		obj.getPessoa().setEmails(getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(obj.getPessoa().getId()));
//
//		obj.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getPessoa().getId()));
//		obj.setIdentificador(obj.getPessoa().getCPFouPassaporte());
//		
//		if( ValidatorUtil.isEmpty(obj.getPessoa().getPaisExpedidor()) && 
//				obj.getIdentificador().getTipoIdentificadorRegistrado().isCPF()) {
//			obj.getPessoa().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));
//		}
//
//		obj.setSituacao(CloneUtil.clone(obj.getSituacaoAtual().getDiscenteSituacao()));
//
//		obj.setDataAlteracaoSituacao(CloneUtil.clone(obj.getSituacaoAtual().getData()));
//		obj.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(obj.getId()));
//
//		if(isEmpty(obj.getMinterDinter()))
//			obj.setMinterDinter(new ProgramaMinterDinter());
//
//		minterDinterAtual = CloneUtil.clone(obj.getMinterDinter());
//		
//		dscMatriculado = getDao(DiscenteSituacaoCursoDao.class).findSituacaoMatricula(obj.getId());
//		trabalhoOrientador = getDao(TrabalhoConclusaoOrientadorDao.class).findByDiscente(obj.getId());
//
//		obj.setCorreioDiscente(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
//
//		if(obj.getCorreioDiscente() == null)
//			obj.setCorreioDiscente(new CorreioEletronico());
//
//		obj.setOrientadores(discenteDao.findOrientadores(obj.getId()));
//
//		abreviaturas = getDao(NomeAbntDao.class).findAllByPessoaFisica(obj.getPessoa().getId());
//
//		for(NomeAbnt n: abreviaturas)
//			n.setNomeAbntPrincipal(n.getInPrincipal().equals('S'));
//
//		obj.setHistoricoSituacao(getDao(DiscenteSituacaoCursoDao.class).findAllProjetadoByDiscente(obj.getId()));
//
//		idNivelAntigo = obj.getGrauAcademico().getId();
//
//		if(!isEmpty(obj.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado())){
//			obj.setDiscenteLegado(new DiscenteLegado());
//			obj.getDiscenteLegado().setBolsas(new ArrayList<PessoaBolsaLegado>());
//
//			obj.getDiscenteLegado().getBolsas().addAll(getDao(DiscenteLegadoDao.class).findBolsasDeclaratorias(obj.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado(), true, null));
//			obj.getDiscenteLegado().getBolsas().addAll(getDao(DiscenteLegadoDao.class).findBolsasDiscenteLegadoSituacao(obj.getAssociacaoIesDiscenteAtual().getIdDiscenteLegado(), true, null));
//		}
//
//		checkComplFinanceira = obj.isAutorizaComplFinanceira();
//
//		resetOrientador();
//
//		preencherCombosCadastro();
//
//		OrientacaoHelper.atualizaIndexColecaoOrientadores(obj.getOrientadores());
//
//		atualizaAbreviatura();
//
//		setAlterarPessoa(true);
//		
//		portadorNecessidadesEspeciais = EPortadorNecessidadesEspeciais.valueOf(((PessoaFisica)obj.getPessoa()).getNecessidadeEspecial());
//
//
//		if(ValidatorUtil.isEmpty(obj.getPessoa().getIdentificadoresRegistrados())) {
//			obj.getPessoa().setIdentificadoresRegistrados(null);
//		}
//
//		if(ValidatorUtil.isEmpty(obj.getPessoa().getTelefones())) {
//			obj.getPessoa().setTelefones(null);
//		}
//
//		if(ValidatorUtil.isEmpty(obj.getPessoa().getEnderecosFisicos())) {
//			obj.getPessoa().setEnderecosFisicos(null);
//		}
//
//		if(ValidatorUtil.isEmpty(obj.getPessoa().getEnderecosURL())) {
//			obj.getPessoa().setEnderecosURL(null);
//		}
//
//		return redirect(CADASTRAR);
//	}
//
//	/**
//	 * Método responsável por inicializar o gerenciamento de referências
//	 * 
//	 * @return
//	 * @throws DAOException
//	 */
//	public String preGerenciarReferencias() throws DAOException{
//		long idDiscente = getParameterLong("id_discente");
//
//		obj = getGenericDao().findByPrimaryKey(Discente.class, idDiscente);
//		obj.getPessoa().getPais();
//		obj.getPessoa().getPaisExpedidor();
//
//
//		obj.getPessoa().setIdentificadoresRegistrados(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(obj.getPessoa().getId()));
//		obj.setIdentificador(obj.getPessoa().getCPFouPassaporte());
//
//		obj.setCorreioDiscente(getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getPessoa().getId()));
//
//		obj.setDataMatricula(getDao(DiscenteSituacaoCursoDao.class).findDataMatriculaDiscente(obj.getId()));
//
//		atualizarReferencias();
//
//		return GERENCIAR_REFERENCIAS;
//	}
//
//	/**
//	 * Método responsável pela atualização dos dados de referências 
//	 * 
//	 * @return
//	 * @throws DAOException
//	 * @throws ConfiguracaoAmbienteException
//	 */
//	public String atualizarReferencias() throws DAOException, ConfiguracaoAmbienteException{
//		checkTransacao(TRANSACAO_REFERENCIAS);		
//
//		projetosPesquisa = getDao(ProjetoPesquisaDao.class).findByCategoriaPrograma(ano, obj.getId(), 0, 0);
//
//		producoes = getDao(ProducaoDao.class).findQuantitativoProducaoByRelacionamento(0,obj.getRelacionamentoPessoa().getId(), obj.getPrograma().getId(), ano);
//
//		trabalhosConclusao = getDao(TrabalhoConclusaoDao.class).findByDiscente(0,	obj.getRelacionamentoPessoa().getId(), 
//				obj.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getPrograma().getId(),
//				ano);
//
//		turmas = getDao(DocenteTurmaDao.class).findDocenteTurmaProjetadoByDocente(0,	obj.getRelacionamentoPessoa().getId(), 
//				obj.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino().getPrograma().getId(),
//				ano);
//
//		// Se tiver turmas, verificar quais sao os seus cursos e entao o nivel de ensino da turma
//		if (!ValidatorUtil.isEmpty(turmas)){
//			HashSet<Long> idsTurma = new HashSet<Long>();
//			for (DocenteTurma dt : turmas){
//				idsTurma.add(dt.getTurma().getId());
//			}
//			mapaTurmas = getDao(DocenteTurmaDao.class).findGrauAcademicoTurma(idsTurma);
//		}
//
//		return null;
//	}
//
//	/**
//	 * Responsável por cadastrar um Discente
//	 * 
//	 * @return
//	 * @throws DAOException 
//	 * @throws ServiceException 
//	 */
//	public String cadastrar() throws DAOException, ServiceException{
//		checkTransacao(TRANSACAO);
//
//		PessoaFisica pessoa = (PessoaFisica)obj.getPessoa();
//		pessoa.setNacionalidade(obj.getPessoa().getPais());
//
//		if(!validate())
//			return null;
//
//		pessoa.setNecessidadeEspecial(portadorNecessidadesEspeciais.getOpcao());
//		
////		try {
//			boolean isAlterar = isAlterar();
//
//			if( (obj.getSituacao().isEntrada() && obj.getSituacao().isInAssociadoMatricula()) || !isAlterar)
//				obj.setDataMatricula(CloneUtil.clone(obj.getDataAlteracaoSituacao()));
//
//			obj.setAutorizaComplFinanceira(checkComplFinanceira);
//
//
//			if(ValidatorUtil.isEmpty(pessoa.getIdentificadoresRegistrados())) {
//				pessoa.setIdentificadoresRegistrados(null);
//			}
//
//			if(ValidatorUtil.isEmpty(pessoa.getTelefones())) {
//				pessoa.setTelefones(null);
//			}
//
//			if(ValidatorUtil.isEmpty(pessoa.getEnderecosFisicos())) {
//				pessoa.setEnderecosFisicos(null);
//			}
//
//			if(ValidatorUtil.isEmpty(pessoa.getEnderecosURL())) {
//				pessoa.setEnderecosURL(null);
//			}
//
//			if(isProgramaEmRede()){
//				obj.getAssociacaoIesDiscenteAtual().setProgramaInstituicaoEnsino(getDao(ProgramaInstituicaoEnsinoDao.class).findByProgramaIntituicaoEnsino(obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId(), 
//						obj.getPrograma().getId()));
//			}
//
////			if(obj.getId()>0)
////				processador2.cadastra(obj, obj.getDataAlteracaoSituacao(), obj.getMinterDinter(), obj.getOrientadores());
////			else
////				processador2.altera(obj, obj.getDataAlteracaoSituacao(), obj.getSituacao(), obj.getMinterDinter(), obj.getOrientadores(), obj.getOrientadoresRemovidos());
//			
////			processador.cadastrarAlterar(	obj, 
////					abreviaturas, 
////					abreviaturasRemovidas, 
////					obj.getAssociacaoIesDiscenteAtual().getProgramaInstituicaoEnsino(), 
////					isAlterar);
//			
//			processador.asynchInsertIdentLattesSeNaoExistir(obj.getPessoa().getId(), getUsuarioLogado());
//
//			finalizarOperacao();
//
//			addMensagemInformacao(isAlterar ? MensagensArquitetura.ALTERADO_COM_SUCESSO : 
//				MensagensArquitetura.CADASTRADO_COM_SUCESSO + " ATENÇÃO: Caso o discente tenha "
//						+ "sido cadastrado com PASSAPORTE e na base de dados conste seu registro de CPF, este último será "
//						+ "considerado no cadastro." 
//						, "Discente");
//
//			setAlterarPessoa(false);
//
//			return redirect(validateConsulta() ? consultar() : entrarManutencaoDiscente());
//
////		} catch (NegocioException e) {
////			addMensagemErro(e.getListaMensagens());
////			obj.setPessoa(pessoa);
////			return null;
////		}
//	}
//
//	/**
//	 * Realiza a remoção do Discente do programa
//	 * 
//	 * @return
//	 * @throws DAOException
//	 */
//	public String remover() throws DAOException{
//		
//
//		try{
//			long idDiscente = getParameterLong("id_discente");
//
//			Discente discente = getGenericDao().findByPrimaryKey(Discente.class, idDiscente);
//
//			if(ValidatorUtil.isEmpty(discente)){
//				addMensagemErro("O discente selecionado não pode ser removido, pois o mesmo não existe.");
//				return null;
//			}
//
//			processador.removerDiscente(discente);
//
//			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Discente");
//			return consultar();
//
//		}catch(NegocioException e){
//			addMensagemErro(e.getListaMensagens());
//			return null;
//		}
//	}
//
//	/**
//	 * Verifica se os campos obrigatórios foram preenchidos
//	 * 
//	 * @return
//	 * @throws ConfiguracaoAmbienteException 
//	 * @throws DAOException 
//	 */
//	public boolean validate() throws DAOException, ConfiguracaoAmbienteException{
//		ListaMensagens lista = new ListaMensagens();
//
//		PessoaFisica pessoa = (PessoaFisica)obj.getPessoa();
//
//		for (Curso curso : getDao(CursoDao.class).findByPrograma(getProgramaAtual().getId())) {
//			if(curso.isEmDesativacao() && curso.getGrauAcademico().getId() == obj.getGrauAcademico().getId() && !isAlterar()){
//				lista.addErro("Não é possível inserir discentes para este nível, pois o curso está em desativação.");
//			}
//		}
//
//
//		if(obj.getPessoa()!= null && 
//				obj.getPessoa().getPais()!= null &&
//				obj.getIdentificador()!= null &&
//				obj.getIdentificador().getTipoIdentificadorRegistrado() != null) {
//
//			if(	obj.getPessoa().getPais().getId() == Pais.PAIS_BRASIL &&
//					!obj.getIdentificador().getTipoIdentificadorRegistrado().isCPF()) {
//				lista.addErro("Para discente com nacionalidade brasileira é obrigatório informar o CPF.");
//			}
//		}
//
//		if (portadorNecessidadesEspeciais.equals(EPortadorNecessidadesEspeciais.NAO_INFORMADO))
//			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Portador de Deficiência");
//		
//		ValidatorUtil.validateRequired(obj.getIdentificador().getNumeroIdentificadorRegistrado(), "Número do Documento", lista);
//		ValidatorUtil.validateRequired(pessoa.getNmPessoa(), "Nome", lista);
//		
//		if (pessoa.getRacaCor() == null)
//			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Raça/Cor");
//		
//		ValidatorUtil.validateRequiredData(pessoa.getDtNascimento(), "Data de Nascimento", lista);
//		ValidatorUtil.validaDataMaiorDataAtual(pessoa.getDtNascimento(), "Data de Nascimento", lista);
//		ValidatorUtil.validateRequired(pessoa.getTpGenero(), "Sexo", lista);
//		ValidatorUtil.validateRequired(pessoa.getPais(), "Nacionalidade", lista);
//		ValidatorUtil.validateRequired(pessoa.getPaisExpedidor(), "País do Documento", lista);
//
//		ValidatorUtil.validateRequired(obj.getCorreioDiscente().getDsCorreioEletronico(), "Email", lista);
//		ValidatorUtil.validateEmail(obj.getCorreioDiscente().getDsCorreioEletronico(), lista);
//
//		ValidatorUtil.validateRequired(abreviaturas, "Abreviatura", lista);
//
//		if(!abreviaturas.isEmpty()){
//			boolean existePrincipal = false;
//			for(NomeAbnt n: abreviaturas){
//				if(n.isNomeAbntPrincipal()){
//					existePrincipal = true;
//					break;
//				}
//			}
//
//			if(!existePrincipal)
//				lista.addErro("É necessário indicar uma abreviatura como principal.");
//		}
//		
//		if (obj.getMinterDinter() != null && minterDinterAtual != null && obj.getMinterDinter().getId() != minterDinterAtual.getId()){
//			Date dataAtual = CalendarUtil.descartarHoras(new Date());
//			ProgramaMinterDinter progMD = getGenericDao().findByPrimaryKey(obj.getMinterDinter());
//			if(progMD != null && progMD.getFim() != null &&  progMD.getFim().before(dataAtual))
//				lista.addErro("A Proposta Minter/Dinter selecionada já foi encerrada.");
//		}
//			
//
//		if (isEmpty(obj.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino()))
//			lista.addErro("É necessário indicar uma Instituição de Ensino Superior");
//
//		ValidatorUtil.validateRequired(obj.getGrauAcademico(), "Nível", lista);
//
//		if(!obj.getGrauAcademico().isGraduacao())
//			ValidatorUtil.validateRequired(obj.getCurso(), "Curso", lista);
//
//		ValidatorUtil.validateRequired(obj.getSituacao(), "Situação", lista);
//
//		String descricaoData = getDescricaoCampoDataSituacao();
//
//		ValidatorUtil.validateRequiredData(obj.getDataAlteracaoSituacao(), descricaoData, lista);
//		ValidatorUtil.validaDataMaiorDataAtual(obj.getDataAlteracaoSituacao(), descricaoData, lista);
//
//		if(!isEmpty(obj.getDataAlteracaoSituacao()) && !isEmpty(pessoa.getDtNascimento()))
//			if(obj.getDataAlteracaoSituacao().before(pessoa.getDtNascimento()))
//				lista.addErro(descricaoData+" deve ser posterior à Data de Nascimento.");
//		
//		
//		if(ValidatorUtil.isNotEmpty(obj.getPessoa()) && obj.getCorreioDiscente() != null && ValidatorUtil.isNotEmpty(obj.getCorreioDiscente().getDsCorreioEletronico())) {
//			
//			obj.getPessoa().setEmails(getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(obj.getPessoa().getId()));
//			if(obj.getPessoa().getEmails() != null){
//				for(CorreioEletronico ce : obj.getPessoa().getEmails()) {
//					if( ValidatorUtil.isNotEmpty(ce.getDsCorreioEletronico()) &&
//							! EmailValidator.getInstance().isValid(ce.getDsCorreioEletronico()) && 
//							! ce.getDsCorreioEletronico().equals(obj.getCorreioDiscente().getDsCorreioEletronico())
//					  ) {
//						lista.addErro("Está associado a esta pessoa um endereço de email inválido: " + ce.getDsCorreioEletronico()+". Entre em contato com a administração do sistema.");
//					}			
//				}
//			}
//			
//		}
//		
//
//		addMensagens(lista);
//
//		return lista.isEmpty();
//	}
//
//	/**
//	 * Método que preenche os combos para o cadastro do Discente
//	 * 
//	 * @throws DAOException 
//	 * @throws ConfiguracaoAmbienteException
//	 * @throws Exception
//	 */
//	private void preencherCombosCadastro() throws DAOException {		
//		Long idIes = getIdIesCoordenacao();
//		comboIes = toSelectItens(getDao(ProgramaInstituicaoEnsinoDao.class).findProjetadoByPrograma(getProgramaAtual().getId(),idIes, null), "id", "nmPessoa");
//		if (isAlterar())
//			comboMinterDinter = toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIesSemVigencia(getProgramaIesAtual().getId()), "id", "descricao");
//		else
//			comboMinterDinter = toSelectItens(getDao(ProgramaMinterDinterDao.class).findPropostasByProgramaIes(getProgramaIesAtual().getId()), "id", "descricao");
//		preencherComboSituacaoCadastro();
//	}
//
//	/**
//	 * Método responsável por preencher o combo das situações para o cadastro do Discente
//	 * 
//	 * @throws ConfiguracaoAmbienteException
//	 * @throws Exception
//	 */
//	private void preencherComboSituacaoCadastro()  {
//		List<DiscenteSituacao> situacoes = new ArrayList<DiscenteSituacao>();
//
//		if(!isEmpty(obj.getGrauAcademico())){
//
//			if(!isAlterar()){
//				situacoes = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(obj.getGrauAcademico().getId(), 
//																							true, 
//																							DiscenteSituacao.CHAR_MATRICULADO, 
//																							DiscenteSituacao.COD_ENTRADA);
//
//			}else if(obj.getGrauAcademico().isGraduacao()){
//				situacoes = getDao(DiscenteSituacaoDao.class).getPossiveisGraduacao() ;
//
//			}else{
//				situacoes = getDao(DiscenteSituacaoDao.class).findByGrauTipoSituacaoCodigo(obj.getGrauAcademico().getId(), 
//																							obj.getSituacaoAtual().getDiscenteSituacao().isInPossuiTrabalhoAssociado(), 
//																							DiscenteSituacao.CHAR_TITULADO, 
//																							null);
//			}
//
//			/*
//			 * Trecho de código responsável por remover as situações que possuem status de saída e que estão 
//			 * associadas à matrícula para programas que não tem curso de doutorado.
//			 */
//			Curso cDoutorado = getDao(CursoDao.class).findCursoNaoDesativado(getProgramaAtual().getId(), GrauAcademico.DOUTORADO);
//
//			if(cDoutorado == null){
//				for (int i=0; i<situacoes.size();i++) {
//					if(situacoes.get(i).isSaida() && situacoes.get(i).isInAssociadoMatricula()){
//						situacoes.remove(i);
//						i--;
//					}
//				}
//			}
//		}
//
//		comboSituacaoCadastro = toSelectItens(situacoes, "id", "denominacao");
//	}
//
//	/**
//	 * Responsável por carregar o curso e a situação de um determinado nível
//	 * 
//	 * @param e
//	 * @throws Exception 
//	 */
//	public void carregaCursoAndSituacao(AjaxBehaviorEvent e) throws Exception{
//
//		obj.setCurso(new Curso());
//
//		if(!isEmpty(obj.getGrauAcademico()) && !obj.getGrauAcademico().isGraduacao())
//			obj.setCurso(getDao(CursoDao.class).findCursoNaoDesativado(getProgramaAtual().getId(), obj.getGrauAcademico().getId()));
//
//		preencherComboSituacaoCadastro();
//
//		atualizarSituacao();
//	}
//
//	/**
//	 * Atualiza a situação quando o combo de situação muda
//	 */
//	public void atualizarSituacao(){
//		if(!isEmpty(obj.getSituacao())){
//
//			obj.setSituacao(getDao(DiscenteSituacaoDao.class).findProjetadoById(obj.getSituacao().getId()));
//			obj.setDataAlteracaoSituacao(null);
//
//			if(isAlterar()){
//
//				if(!isEmpty(idNivelAntigo) && !isEmpty(obj.getGrauAcademico())){
//					if(idNivelAntigo != obj.getGrauAcademico().getId()){
//						obj.setSituacao(CloneUtil.clone(dscMatriculado.getDiscenteSituacao()));
//					}
//				} 
//
//				if(obj.getSituacao().isEntrada() && obj.getSituacao().isInAssociadoMatricula()){
//					obj.setSituacao(CloneUtil.clone(dscMatriculado.getDiscenteSituacao()));
//					obj.setDataAlteracaoSituacao(CloneUtil.clone(dscMatriculado.getData()));
//				}
//			}	
//		}	
//
//
//		if(isEmpty(obj.getSituacao())) {			
//			obj.setSituacao(new DiscenteSituacao());			
//		}
//
//	}
//
//	/**
//	 * Método que adiciona uma abreviatura
//	 * 
//	 * @param e
//	 */
//	public void adicionarAbreviatura(AjaxBehaviorEvent e){
//
//		if(!validateAbreviatura(e))
//			return;
//
//		abreviatura.setNomeAbntPrincipal(abreviaturas.isEmpty());
//
//		abreviaturas.add(abreviatura);
//
//		abreviatura = new NomeAbnt();
//	}
//
//	/**
//	 * Método que remove uma abreviatura
//	 * 
//	 * @param e
//	 */
//	public void removerAbreviatura(AjaxBehaviorEvent e){
//		String 	nomeAbreviatura 	= getParameter("nome_abreviatura");
//		Long 	idAbreviatura 		= getParameterLong("id_abreviatura");
//
//		for(int i =0; i<abreviaturas.size(); i++){
//			if( abreviaturas.get(i).getNmAbreviadoAbntASCII().toLowerCase().equals(nomeAbreviatura.toLowerCase()) || (idAbreviatura!=null && idAbreviatura>0 && abreviaturas.get(i).getId() == idAbreviatura)  ){
//				abreviatura = abreviaturas.remove(i);
//				break;
//			}
//		}
//
//		if(abreviatura.getId() > 0)
//			abreviaturasRemovidas.add(abreviatura);
//
//		abreviatura = new NomeAbnt();
//	}
//
//	/**
//	 * Método que valida a abreviatura antes de ser inserida
//	 * 
//	 * @param e
//	 * @return
//	 */
//	private boolean validateAbreviatura(AjaxBehaviorEvent e) {
//
//		ListaMensagens lista = new ListaMensagens();
//
//		ValidatorUtil.validateRequired(abreviatura.getNmAbreviadoAbnt(), "Abreviatura", lista);
//		ValidatorUtil.validateMaxCaracteres(abreviatura.getNmAbreviadoAbnt(), 255, "Abreviatura", lista);
//
//		if(lista.isEmpty()){
//
//			abreviatura.setNmAbreviadoAbnt(abreviatura.getNmAbreviadoAbnt().trim());
//
//			for(NomeAbnt n : abreviaturas){
//				if(n.getNmAbreviadoAbnt().toLowerCase().equals(abreviatura.getNmAbreviadoAbnt().toLowerCase())){
//					lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Abrevitura");
//					break;
//				}
//			}
//		}
//
//		if(!lista.isEmpty())
//			addMensagensAjax(lista, e.getComponent().getClientId());
//
//		return lista.isEmpty();
//	}
//
//	/**
//	 * Responsável por atualizar a abreviatura do Discente
//	 */
//	public void atualizaAbreviatura(){
//		if(abreviaturas.isEmpty()){
//			if(isEmpty(abreviatura.getNmAbreviadoAbnt()) && !isEmpty(obj.getPessoa().getNmPessoa()))
//				abreviatura.setNmAbreviadoAbnt(StringUtil.geraAbreviaturaNome(obj.getPessoa().getNmPessoa()));
//		}
//	}
//
//	/**
//	 * Carrega os dados para alteração da orientação
//	 */
//	public void preAlterarOrientador(int indexColecao){
//		/*
//		checkTransacao(TRANSACAO);
//
//		orientador = CloneUtil.clone(obj.getOrientadores().get(indexColecao));
//		orientador.setRelacionamentoOrientador(orientador.getRelacionamentoOrientador().clone());
//
//		if(orientador.getRelacionamentoOrientador().isParticipanteExterno())
//			orientador.setTipoOrientador(Orientacao.PARTICIPANTE_EXTERNO);
//		else
//			orientador.setTipoOrientador(Orientacao.DOCENTE);
//
//		showFormOrientador = true;
//
//		OrientacaoHelper.atualizaIndexColecaoOrientadores(obj.getOrientadores());
//		*/
//	}
//
//	/**
//	 * Responsável por adiconar um novo orientador para o discente
//	 * 
//	 * @throws DAOException 
//	 * @throws java.text.ParseException 
//	 * @throws ParseException 
//	 */
//	public void adicionarOrientador(AjaxBehaviorEvent e) throws DAOException, ParseException, java.text.ParseException{
//		/*
//		checkTransacao(TRANSACAO);
//
//		if(orientador.getTipoOrientador() == Orientacao.PARTICIPANTE_EXTERNO) 
//			orientador.setInPrincipal(false);
//
//		if(!validateOrientador(e))
//			return;		
//
//		if(orientador.getIndexColecao() == -1)
//			obj.getOrientadores().add(0, orientador);
//		else{
//			obj.getOrientadores().remove(orientador.getIndexColecao());
//			obj.getOrientadores().add(orientador.getIndexColecao(), orientador);
//		}
//
//		resetOrientador();
//
//		OrientacaoHelper.atualizaIndexColecaoOrientadores(obj.getOrientadores());
//		*/
//	}	
//
//	/**
//	 * Responsável por remover um orientador para o Discente
//	 * 
//	 * @throws DAOException 
//	 */
//	public void removerOrientador(int indexColecao) throws DAOException{
//
//		Orientacao removido = obj.getOrientadores().remove(indexColecao);
//
//		if(removido.getId() > 0){
//			if(obj.getOrientadoresRemovidos() == null)
//				obj.setOrientadoresRemovidos(new ArrayList<Orientacao>());
//
//			obj.getOrientadoresRemovidos().add(removido);
//		}
//
//		resetOrientador();
//
//		OrientacaoHelper.atualizaIndexColecaoOrientadores(obj.getOrientadores());
//	}
//
//	/**
//	 * Valida os dados do orientador via ajax
//	 * 
//	 * @return
//	 * @throws DAOException 
//	 * @throws java.text.ParseException 
//	 * @throws ParseException 
//	 */
//	public boolean validateOrientador(AjaxBehaviorEvent e) throws DAOException{
//
//		ListaMensagens lista = OrientacaoHelper.validateOrientador(orientador, obj, dscMatriculado, getGenericDao()); 
//
//		if(isPossuiTrabalhoConclusao() && orientador.getId() == trabalhoOrientador.getOrientacao().getId()){
//			if(orientador.getInicio() != null && orientador.getInicio().after(obj.getDataAlteracaoSituacao()))
//				lista.addErro("Início da Orientação: Deve ser menor ou igual a data do trabalho de conclusão "+StringUtil.formataData(obj.getDataAlteracaoSituacao()));
//
//			if(orientador.getFim() != null && orientador.getFim().before(obj.getDataAlteracaoSituacao()))
//				lista.addErro("Fim da Orientação: Deve ser maior ou igual a data do trabalho de conclusão "+StringUtil.formataData(obj.getDataAlteracaoSituacao()));
//		}
//
//		if(!lista.isEmpty())
//			addMensagensAjax(lista, e.getComponent().getClientId());
//
//		return lista.isEmpty();
//	}
//
//	/**
//	 * Método que gera o autocomplete para adicionar o Orientador
//	 * 
//	 * @param cpfNome
//	 * @return
//	 * @throws ConfiguracaoAmbienteException
//	 * @throws Exception
//	 */
//	public List<SelectItem> autocompleteDocente(String cpfNome) throws ConfiguracaoAmbienteException, Exception{
//		return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaRelacionamentos(	cpfNome, 
//				getProgramaAtual().getId(), 
//				null), "relacionamentoPessoa.id", "pessoa.nmPessoa");
//	}
//
//	/**
//	 * Autocomplete dos participantes externos
//	 * 
//	 * @param cpfNome
//	 * @return
//	 * @throws ConfiguracaoAmbienteException
//	 * @throws Exception
//	 */
//	public List<SelectItem> autocompleteParticipanteExterno(String cpfNome) throws ConfiguracaoAmbienteException, Exception {
//		return toSelectItens(getDao(ParticipanteExternoDao.class).findByNomeCpfProgramaAno(	cpfNome, 
//																							getProgramaAtual().getId(), 
//																							0, null, 0, false), "relacionamentoPessoa.id", "pessoa.nmPessoa");
//	}
//
//	public List<SelectItem> getComboCategoriaOrientador() throws Exception{		
//		List<SelectItem> itens = new ArrayList<SelectItem>();
//		/*
//		itens.add(new SelectItem(Orientacao.DOCENTE, "Docente"));
//		itens.add(new SelectItem(Orientacao.PARTICIPANTE_EXTERNO, "Participante Externo"));
//		*/		
//		return itens;		
//	}
//
//	/**
//	 * Seleciona o tipo de orientador
//	 * 
//	 * @param e
//	 */
//	public void selecionaTipoOrientador(AjaxBehaviorEvent e) {		
//		/*
//		long idOrientacao = (orientador.getId() > 0 ? orientador.getId() : 0);
//		int tipoOrientador = orientador.getTipoOrientador().intValue();		
//		int index = orientador.getIndexColecao();
//
//		resetOrientador();
//
//		orientador.setId(idOrientacao);
//		orientador.setTipoOrientador(tipoOrientador);
//		orientador.setIndexColecao(index);
//		*/
//	}
//
//	/**
//	 * Limpa os dados do orientador
//	 */
//	public void resetOrientador(){
//		orientador = new Orientacao();
//		orientador.setIndexColecao(-1);
//		orientador.getRelacionamentoOrientador().setSubPapel(new PapelPessoa());
//		orientador.getRelacionamentoOrientador().getSubPapel().setPessoa(new PessoaFisica());
//	}
//
//	/**
//	 * Cancela as operações
//	 * 
//	 * @return
//	 * @throws DAOException 
//	 */
//	public String cancelarOperacao() throws DAOException{
//		super.cancelar();
//		return consultar();
//	}
//
//	/**
//	 * Método responsável pela exibição do formulário referente ao Orientador
//	 */
//	public void exibirFormOrientador(){
//		if(!showFormOrientador)
//			resetOrientador();
//
//		showFormOrientador = !showFormOrientador;
//	}
//
//	/**
//	 * Retorna a descrição do campo de data da situação do Discente
//	 * 
//	 * @return
//	 */
//	public String getDescricaoCampoDataSituacao(){
//		return "Data da Situação";
//	}
//
//	public boolean isPermiteAddOrientador(){
//
//		if(obj == null || isEmpty(obj.getGrauAcademico()))
//			return false;
//
//		return !obj.getGrauAcademico().isGraduacao(); 
//	}
//	
//	public boolean isDesabilitarAlteracaoDadosOutrasIes(Discente d) throws DAOException {		
//		return  getProgramaIesAtual()!=null && getProgramaIesAtual().getPrincipal() !=null && !getProgramaIesAtual().getPrincipal() && //É coordenador local 
//				getProgramaIesAtual().getInstituicaoEnsino().getId() != d.getAssociacaoIesDiscenteAtual().getInstituicaoEnsino().getId() && //Alterando docente que não é da Ies do Coordenador
//				!isPermiteCoordLocalAlterarDiscentesOutrasIes();
//	}
//
//	/**
//	 * Verifica se é permitido alterar o Discente
//	 * 
//	 * @return
//	 */
//	public boolean isPermiteMudarSituacao(){
//		return (idNivelAntigo == 0) || (!isPossuiTrabalhoConclusao() && idNivelAntigo == obj.getGrauAcademico().getId());
//	}
//
//	public boolean isSacFechado() throws NegocioException{
//		return servicoDiscenteLegado.isSacFechado(obj);
//	}
//	
//	/**
//	 * Verifica se é permitido alterar o nível do Discente
//	 * 
//	 * @return
//	 */
//	public boolean isPermiteMudarNivel(){
//		return !isAlterar();
//	}
//
//	/**
//	 * Verifica se o Discente possui bolsa
//	 * 
//	 * @return
//	 */
//	public boolean isPossuiBolsa(){
//		return (obj.getDiscenteLegado() != null && !isEmpty(obj.getDiscenteLegado().getBolsas()));
//	}
//
//	/**
//	 * Verfica se o discente possui trabalho de conclusão
//	 * 
//	 * @return
//	 */
//	public boolean isPossuiTrabalhoConclusao(){
//		return !isEmpty(trabalhoOrientador);
//	}
//
//	/**
//	 * Desabilitar se:
//	 * 1) Discente tem Trabalho de Conclusao cadastrado 
//	 * 2) Trabalho tem orientacao e esta é principal
//	 * 
//	 * @return
//	 * @throws DAOException
//	 */
//	public boolean isDesabilitarSelecaoOrientadorPrincipal() throws DAOException{		
//		return !isEmpty(trabalhoOrientador) && trabalhoOrientador.getOrientacao() != null	 &&				
//				trabalhoOrientador.getOrientacao().isInPrincipal() && 
//				(orientador!= null && orientador.getId() == trabalhoOrientador.getOrientacao().getId() );
//	}
//
//	/**
//	 * Verifica se existe pessoa
//	 * 
//	 * @return
//	 */
//	public boolean isExistePessoa(){
//		return (!isEmpty(obj.getPessoa()));
//	}
//
//	/**
//	 * Verifica se o programa é em rede
//	 */
//	public boolean isProgramaEmRede(){
//		return (comboIes!= null && comboIes.size() > 1);
//	}
//
//	public boolean isCheckDiscente() {
//		return checkDiscente;
//	}
//
//	public void setCheckDiscente(boolean checkDiscente) {
//		this.checkDiscente = checkDiscente;
//	}
//
//	public boolean isCheckNivel() {
//		return checkNivel;
//	}
//
//	public void setCheckNivel(boolean checkNivel) {
//		this.checkNivel = checkNivel;
//	}
//
//	public boolean isCheckSituacao() {
//		return checkSituacao;
//	}
//
//	public void setCheckSituacao(boolean checkSituacao) {
//		this.checkSituacao = checkSituacao;
//	}
//
//	public boolean isCheckMinterDinter() {
//		return checkMinterDinter;
//	}
//
//	public void setCheckMinterDinter(boolean checkMinterDinter) {
//		this.checkMinterDinter = checkMinterDinter;
//	}
//
//	public boolean isCheckInstituicao() {
//		return checkInstituicao;
//	}
//
//	public void setCheckInstituicao(boolean checkInstituicao) {
//		this.checkInstituicao = checkInstituicao;
//	}
//
//	public List<SelectItem> getComboIes() {
//		return comboIes;
//	}
//
//	public void setComboIes(List<SelectItem> comboIes) {
//		this.comboIes = comboIes;
//	}
//
//	public List<SelectItem> getComboSituacao() {
//		return comboSituacao;
//	}
//
//	public void setComboSituacao(List<SelectItem> comboSituacao) {
//		this.comboSituacao = comboSituacao;
//	}
//
//	public List<SelectItem> getComboMinterDinter() {
//		return comboMinterDinter;
//	}
//
//	public void setComboMinterDinter(List<SelectItem> comboMinterDinter) {
//		this.comboMinterDinter = comboMinterDinter;
//	}
//
//	public long getIdNivel() {
//		return idNivel;
//	}
//
//	public void setIdNivel(long idNivel) {
//		this.idNivel = idNivel;
//	}
//
//	public long getIdSituacao() {
//		return idSituacao;
//	}
//
//	public void setIdSituacao(long idSituacao) {
//		this.idSituacao = idSituacao;
//	}
//
//	public long getIdMinterDinter() {
//		return idMinterDinter;
//	}
//
//	public void setIdMinterDinter(long idMinterDinter) {
//		this.idMinterDinter = idMinterDinter;
//	}
//
//	public long getIdIes() {
//		return idIes;
//	}
//
//	public void setIdIes(long idIes) {
//		this.idIes = idIes;
//	}
//
//	public String getNomeDiscente() {
//		return nomeDiscente;
//	}
//
//	public void setNomeDiscente(String nomeDiscente) {
//		this.nomeDiscente = nomeDiscente;
//	}
//
//	public LinkedHashMap<Long, List<Discente>> getMapDiscentes() {
//		return mapDiscentes;
//	}
//
//	public void setMapDiscentes(LinkedHashMap<Long, List<Discente>> mapDiscentes) {
//		this.mapDiscentes = mapDiscentes;
//	}
//
//	public List<SelectItem> getComboSituacaoCadastro() {
//		return comboSituacaoCadastro;
//	}
//
//	public void setComboSituacaoCadastro(List<SelectItem> comboSituacaoCadastro) {
//		this.comboSituacaoCadastro = comboSituacaoCadastro;
//	}
//
//	public NomeAbnt getAbreviatura() {
//		return abreviatura;
//	}
//
//	public void setAbreviatura(NomeAbnt abreviatura) {
//		this.abreviatura = abreviatura;
//	}
//
//	public List<NomeAbnt> getAbreviaturas() {
//		return abreviaturas;
//	}
//
//	public void setAbreviaturas(List<NomeAbnt> abreviaturas) {
//		this.abreviaturas = abreviaturas;
//	}
//
//	public List<ProjetoPesquisa> getProjetosPesquisa() {
//		return projetosPesquisa;
//	}
//
//	public void setProjetosPesquisa(List<ProjetoPesquisa> projetosPesquisa) {
//		this.projetosPesquisa = projetosPesquisa;
//	}
//
//	public List<Producao> getProducoes() {
//		return producoes;
//	}
//
//	public void setProducoes(List<Producao> producoes) {
//		this.producoes = producoes;
//	}
//
//	public DiscenteSituacaoCurso getDscMatriculado() {
//		return dscMatriculado;
//	}
//
//	public void setDscMatriculado(DiscenteSituacaoCurso dscMatriculado) {
//		this.dscMatriculado = dscMatriculado;
//	}
//
//	public Orientacao getOrientador() {
//		return orientador;
//	}
//
//	public void setOrientador(Orientacao orientador) {
//		this.orientador = orientador;
//	}
//
//	public boolean isShowFormOrientador() {
//		return showFormOrientador;
//	}
//
//	public void setShowFormOrientador(boolean showFormOrientador) {
//		this.showFormOrientador = showFormOrientador;
//	}
//
//	public int getAno() {
//		return ano;
//	}
//
//	public void setAno(int ano) {
//		this.ano = ano;
//	}
//
//	public TrabalhoConclusaoOrientador getTrabalhoOrientador() {
//		return trabalhoOrientador;
//	}
//
//	public void setTrabalhoOrientador(TrabalhoConclusaoOrientador trabalhoOrientador) {
//		this.trabalhoOrientador = trabalhoOrientador;
//	}
//
//	public List<TrabalhoConclusao> getTrabalhosConclusao() {
//		return trabalhosConclusao;
//	}
//
//	public void setTrabalhosConclusao(List<TrabalhoConclusao> trabalhosConclusao) {
//		this.trabalhosConclusao = trabalhosConclusao;
//	}
//
//	public List<DocenteTurma> getTurmas() {
//		return turmas;
//	}
//
//	public void setTurmas(List<DocenteTurma> turmas) {
//		this.turmas = turmas;
//	}
//
//	public HashMap<Long, String> getMapaTurmas() {
//		return mapaTurmas;
//	}
//
//	public void setMapaTurmas(HashMap<Long, String> mapaTurmas) {
//		this.mapaTurmas = mapaTurmas;
//	}
//
//	public boolean isCheckComplFinanceira() {
//		return checkComplFinanceira;
//	}
//
//	public void setCheckComplFinanceira(boolean checkComplFinanceira) {
//		this.checkComplFinanceira = checkComplFinanceira;
//	}
//
//	public ProgramaMinterDinter getMinterDinterAtual() {
//		return minterDinterAtual;
//	}
//
//	public void setMinterDinterAtual(ProgramaMinterDinter minterDinterAtual) {
//		this.minterDinterAtual = minterDinterAtual;
//	}
//
//	public TrabalhoConclusaoOrientador getTrabalhoOrientadorView() {
//		return trabalhoOrientadorView;
//	}
//
//	public void setTrabalhoOrientadorView(
//			TrabalhoConclusaoOrientador trabalhoOrientadorView) {
//		this.trabalhoOrientadorView = trabalhoOrientadorView;
//	}
//
//	public EPortadorNecessidadesEspeciais getPortadorNecessidadesEspeciais() {
//		return portadorNecessidadesEspeciais;
//	}
//
//	public void setPortadorNecessidadesEspeciais(EPortadorNecessidadesEspeciais portadorNecessidadesEspeciais) {
//		this.portadorNecessidadesEspeciais = portadorNecessidadesEspeciais;
//	}
//
//}
