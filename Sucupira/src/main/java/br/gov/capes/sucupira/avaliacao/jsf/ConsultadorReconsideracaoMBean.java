package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.TipoSituacaoFichaPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFichaReconsideracao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRelatorioFichaRecomendacao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar consultas sobre o processo de reconsideração 
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ConsultadorReconsideracaoMBean extends AbstractPreenchimentoFichaMBean {

	private final static String LISTAGEM = "/avaliacao/reconsideracao/listaPreenchimentoReconsideracao";

	private final static String VISUALIZAR = "/avaliacao/reconsideracao/viewPreenchimentoFicha";

	private final static String VISUALIZAR_PUBLICO = "/public/avaliacao/reconsideracao/viewPreenchimentoFicha";

	private final static String RELATORIO = "/avaliacao/reconsideracao/relatorio/gerarRelatorio";

	private final static String RELATORIO_PUBLICO = "/public/avaliacao/reconsideracao/gerarRelatorio";


	/** Responsável pelas validações de regra de negócio referente ao preenchimento de ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processador;

	/** Responsável pelas validações de regra de negócio referente ao relatório de ficha de
	 * recomendação */
	@EJB
	private ProcessadorRelatorioFichaRecomendacao processadorRelatorio;

	@EJB
	private ProcessadorPreenchimentoFichaReconsideracao processadorReconsideracao;

	/** Responsável pelas consultas referentes a Reconsideração de Proposta */
	@Inject
	private ReconsideracaoDao dao;
	
	
	//29/01/25 - Testes para recuperar o idRelacionamento correto dos consultores.
	@Inject
	private RelacionamentoPessoaDao relacionamentoDao;
	
	/** Representa o consultador de reconsideração */
	private ConsultadorReconsideracao consultador;

	/** Indica se a consulta é pelo número da proposta */
	private boolean checkNumeroProposta;

	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;

	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;

	/** Indica se a consulta é pela modalidade do programa */
	private boolean checkModalidade;

	/** Indica se a consulta é pela área de avaliação */
	private boolean checkArea;

	/** Indica se a consulta é pelo tipo da avaliação */
	private boolean checkTipo;

	/** Indica se a consulta é pelo período da avaliação */
	private boolean checkPeriodo;

	/** Indica se a consulta é pela etapa de avaliação */
	private boolean checkEtapa;

	/**Indica se a consulta é pela situação da ficha de avaliação */
	private boolean checkSituacaoFicha;

	/**Indica se a consulta é pela situação da proposta */
	private boolean checkSituacao;

	/** Indica a lista de Instituições de Ensino que devem ser exibidas no combo da consulta*/ 
	private List<InstituicaoEnsino> listaIes;

	/** Indica a lista de situações de proposta que devem ser exibidas no combo da consulta*/ 
	private List<Long> listaSituacoes;

	/** Indica a lista de situações de preenchimento de ficha que devem ser exibidas no combo da consulta*/ 
	private List<TipoSituacaoFichaPreenchida> listaSituacoesFicha;

	/** Indica a lista de áreas de avaliação que devem ser exibidas no combo da consulta*/ 
	private List<AreaAvaliacao> listaAreaAvaliacao;

	/** Indica o filtro do número da proposta */
	private Long numeroProposta;

	/** Indica o filtro do ano da proposta */
	private Integer anoProposta;

	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;

	/** Armazena o programa utilizado na consulta */
	private Programa programa;

	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;

	/** Armazena a AreaAvaliacao utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;

	/** Indica o tipo da avaliação utilizado na consulta */
	private TipoAvaliacao tipo;

	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;

	/** Indica o tipo de situação da ficha utilizado na consulta */
	private TipoSituacaoFichaPreenchida situacaoFicha;

	/** Indica o tipo de situação da ficha utilizado na consulta */
	private long situacao;

	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;

	/** Indica às fichas de avaliações recuperadas na consulta */
	private List<AbstractFichaAvaliacao> fichasAvaliacao;

	/** Indica a descrição da operação realizada pelo consultador */
	private String descricao;

	/** Descrição do botão */
	private String descricaoBotaoSelecionar;

	/** Indica se o campo de consulta para o tipo de avaliação será desabilitado */
	private boolean disabledTipo;

	/** Indica se o campo de consulta para área de avaliação será desabilitado */
	private boolean disabledArea;

	private boolean disableIes;

	private boolean disableSituacaoFicha;

	private boolean disableSituacao;

	private boolean disableCheckPeriodo;

	private boolean exibirIesCombo;

	private boolean exibirNumeroAno;

	private boolean exibirSituacaoFicha;

	private boolean exibirSituacao;

	private boolean bloqueioSelecionar;

	private boolean exibirDiligenciaListagem;

	/** Indica a exbição de histórico referente a ficha */
	private boolean exibirHistoricoFicha;

	private boolean exibirBtnVoltar;

	private boolean exibirCheckListagem;

	private boolean exibirPaginacao;

	private Future<SucupiraTempFile> result;

	/** Representa o arquivo do relatorio gerado */
	private SucupiraTempFile arquivo;

	/** Indica se houve algum erro na geração do relatório */
	private boolean erro;

	/**Indica se existe menssagem de alerta*/
	private boolean aviso;

	private boolean considerarValidadeClientela;

	private boolean homologacaoCTC;
	
	//Novo filtro listar propostas
	private boolean habilitarRelator;
	
	private boolean publicarResultado;

	private boolean exibirPeriodoEtapa;

	private boolean exibirTipo;

	private boolean apenasResultadosPublicados;

	private List<SelectItem> comboSituacaoAvaliacao;

	private boolean chancelaReconsideracao;

	private boolean disabledCheckArea;

	private FichaAvaliacaoProposta informacoesFichaProposta;

	/** Variáveis globais utilizadas na consulta para passar os parametros **/
	private long numProposta;
	private long anoPropostaConsulta;
	private String nomePrograma;
	private long idModalidade;
	private long idTipo;
	private long idPeriodo;
	private long idEtapa;
	private long idRelacionamento;
	private List<Long> idIes;
	private List<Long> idArea;
	private List<Long> idSituacaoFicha;
	private List<Long> idSituacao;

	/** Seleciona as fichas de avaliação para a consulta */
	private Map<AbstractFichaAvaliacao, Boolean> checkedFichas;

	private boolean exibeFiltroAreaAvaliacaoSubmissao;
	private boolean exibeResultadoAreaAvaliacaoSubmissao;
	private boolean exibeResultadoAreaAvaliacao;

	private boolean existeDiligenciaAvaliacao;

	private boolean listagemCtcMinterDinter;

	/**
	 * Construtor padrão
	 */
	public ConsultadorReconsideracaoMBean(){
		reset();
	}

	/**
	 * Inicializa os objetos
	 */
	public void reset(){

		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkArea = false;
		checkTipo = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkSituacaoFicha = false;
		checkSituacao = false;
		checkNumeroProposta = false;
		disabledTipo = false;
		disabledArea = false;
		disableIes = false;
		disableSituacao = false;
		disableSituacaoFicha = false;
		disableCheckPeriodo = false;
		disabledCheckArea = false;

		numeroProposta = null;
		anoProposta = null;
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		tipo = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		situacaoFicha = new TipoSituacaoFichaPreenchida();
		situacao = 0;
		considerarValidadeClientela = false;

		descricao = null;
		descricaoBotaoSelecionar = "Selecionar";
		bloqueioSelecionar = false;

		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();

		exibirIesCombo = false;
		exibirSituacao = false;
		exibirSituacaoFicha = false;
		exibirDiligenciaListagem = false;
		exibirPeriodoEtapa = true;
		exibirTipo = true;
		exibirNumeroAno = true;
		exibirPaginacao = false;

		exibirHistoricoFicha = false;
		exibirBtnVoltar = true;
		exibirCheckListagem = false;

		listaIes = new ArrayList<InstituicaoEnsino>();
		listaSituacoes = new ArrayList<Long>();
		listaSituacoesFicha = new ArrayList<TipoSituacaoFichaPreenchida>();
		listaAreaAvaliacao = new ArrayList<AreaAvaliacao>();
		comboSituacaoAvaliacao = new ArrayList<SelectItem>();

		result = null;
		arquivo = null;
		erro = false;
		aviso = false;

		homologacaoCTC = false;
		publicarResultado = false;
		apenasResultadosPublicados = false;
		chancelaReconsideracao = false;

		informacoesFichaProposta = new FichaAvaliacaoProposta();
		checkedFichas = new HashMap<AbstractFichaAvaliacao, Boolean>();

		exibeFiltroAreaAvaliacaoSubmissao = false;
		exibeResultadoAreaAvaliacaoSubmissao = false;
		exibeResultadoAreaAvaliacao = true;

		listagemCtcMinterDinter = false;

		setPaginacao(new PaginacaoListagem(1));
	}

	private void resetaFiltrosConsulta() {
		numProposta = 0;
		anoPropostaConsulta = 0;
		nomePrograma = null;
		idModalidade = 0;
		idTipo = 0;
		idPeriodo = 0;
		idEtapa = 0;
		idRelacionamento = 0;
		idIes = new ArrayList<Long>();
		idArea = new ArrayList<Long>();
		idSituacaoFicha = new ArrayList<Long>();
		idSituacao = new ArrayList<Long>();
		listaSituacoesFicha = new ArrayList<>();

	}

	/**
	 * Responsável por selecionar uma ficha de avaliação para iniciar preenchimento
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String selecionarFicha(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		try {
			processador.validarDiligenciaEmAndamento(abstractFicha);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}

		if(!(consultador instanceof ChancelarPreenchimentoFichaReconsideracaoMBean) 
				&& !(consultador instanceof HomologarPreenchimentoReconsideracaoMBean)
				&& !(consultador instanceof EstornoReconsideracaoMBean)) {
			try {
				processador.verificaPermissaoPreenchimento(abstractFicha);
			} catch (NegocioException e) {
				addMensagens(e.getListaMensagens());
				return null;
			}
		} else if(consultador instanceof HomologarPreenchimentoReconsideracaoMBean)
			processadorReconsideracao.verificaPermissaoPreenchimento(abstractFicha, getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA, getModuloAtual() == Modulo.PORTAL_CTC);

		if(consultador instanceof HomologarPreenchimentoReconsideracaoMBean && getModuloAtual() == Modulo.PORTAL_CTC
				&& isAvaliacaoMinterDinter()) {
			abstractFicha.getPreenchimentoFicha().setInUsoFichaCtc(true);
			processadorReconsideracao.atualizarUsoCtc(abstractFicha);
		}

		if (abstractFicha.isAvaliacaoPrograma()) {
			informacoesFichaProposta = getDao(FichaAvaliacaoPropostaDao.class).findByIdPrograma(abstractFicha.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(informacoesFichaProposta))
				informacoesFichaProposta.setProposta(getGenericDao().findByPrimaryKey(PropostaPrograma.class, informacoesFichaProposta.getProposta().getId()));
		}

		if(abstractFicha.isAvaliacaoCursosNovos()){
			List<AbstractDiligencia> diligencias = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(abstractFicha.getPreenchimentoFicha().getId(), 
					Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, null, SubtipoEtapa.ANALISE, null);

			existeDiligenciaAvaliacao = ValidatorUtil.isNotEmpty(diligencias);
		}

		if(abstractFicha instanceof FichaAvaliacaoProposta || abstractFicha instanceof FichaAvaliacaoPrograma || abstractFicha instanceof FichaAvaliacaoMinterDinter){
			return consultador.selecionarFicha(abstractFicha);
		}

		return null;
	}

	/**
	 * Responsável por selecionar uma ficha de avaliação para iniciar preenchimento
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String selecionarReconsideracao(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{

		return consultador.selecionar(dao.findReconsideracao(abstractFicha));
	}

	/**
	 * Responsável pelas consultas das fichas de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws Exception 
	 */
	public String consultar() throws DAOException, NegocioException {

		resetaFiltrosConsulta();
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		checkedFichas = new HashMap<AbstractFichaAvaliacao, Boolean>();

		if (publicarResultado  || apenasResultadosPublicados) {
			if (isModuloGestaoMinterDinter() || isModuloCTC()) {
				listaSituacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
				listaSituacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
			}
			consultarPublicarResultado();
			return redirect(LISTAGEM);
		} else if(!filtrosConsultaFichasAvaliacao())
			return null;

		setPaginacao(new PaginacaoListagem(1));

		try {
			carregarDadosListagem();
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao realizar a consulta de fichas de avaliação.", e);
		}

		if(fichasAvaliacao.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return redirect(LISTAGEM);
	}

	/**
	 * Responsável pelas consultas das fichas de reconsideração disponiveis para publicação
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws Exception 
	 */
	private void consultarPublicarResultado() throws DAOException {

		ListaMensagens lista = new ListaMensagens();
		aviso=false;

		if (checkNumeroProposta){
			ValidatorUtil.validateRequired(numeroProposta, "Número da Proposta", lista);
			ValidatorUtil.validateRequired(this.anoProposta, "Ano da Proposta", lista);
			numProposta = numeroProposta;
			anoPropostaConsulta = this.anoProposta;
		}

		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes.add(ies.getId());
		} else if (exibirIesCombo) {
			idIes.addAll(SucupiraUtil.getIdsObjetos(listaIes));
		}

		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nomePrograma = programa.getNome();
		}

		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade.getId();
		}

		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
			idTipo = tipo.getId();
		}

//		if(checkSituacaoFicha){
//			ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", lista);
//			idSituacaoFicha.add(situacaoFicha.getId());
//		} else if (ValidatorUtil.isNotEmpty(listaSituacoesFicha)){
//			ValidatorUtil.validateRequiredFiltroBusca(listaSituacoesFicha, "Situação da Ficha", lista);
//			idSituacaoFicha.addAll(SucupiraUtil.getIdsObjetos(listaSituacoesFicha));
//		}
		if(checkSituacaoFicha){
			if (ValidatorUtil.isNotEmpty(listaSituacoesFicha)){
				ValidatorUtil.validateRequiredFiltroBusca(listaSituacoesFicha, "Situação da Ficha", lista);
				idSituacaoFicha.addAll(SucupiraUtil.getIdsObjetos(listaSituacoesFicha));
			}else {
				ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", lista);
				idSituacaoFicha.add(situacaoFicha.getId());
				
			}
		}


		long idAreaConsulta = 0;
		long idAreaSubmissao = 0;
		if (apenasResultadosPublicados){
			if (checkArea){
				ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
				if (exibeFiltroAreaAvaliacaoSubmissao && isAvaliacaoCursosNovos())
					idAreaSubmissao = areaAvaliacao.getId();
				else
					idAreaConsulta = areaAvaliacao.getId();
			}
		} else {
			idAreaConsulta = areaAvaliacao.getId();
		}


		if(!lista.isEmpty()){
			addMensagens(lista);
			aviso=true;
			return;
		}

		fichasAvaliacao = dao.findFichaReconsideracaoPossivelPublicacao(numProposta,anoProposta,nomePrograma,idModalidade,idTipo,idIes,
				idAreaConsulta, idAreaSubmissao,apenasResultadosPublicados, idSituacaoFicha);

		if(fichasAvaliacao.isEmpty() && !aviso)
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	@Override
	public String visualizar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException, IOException, SQLException {
		this.exibirHistoricoFicha = true;
		super.carregaDadosFichaAreaAvaliacao(abstractFicha);
		super.carregarDadosComplementares(false);
		return redirect(VISUALIZAR);
	}

	/**
	 * Responsável por visualização de histórico de ficha
	 * 
	 * @param abstractFicha
	 * @param exibirHistorico
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String visualizar(AbstractFichaAvaliacao abstractFicha,boolean exibirHistorico) throws ConfiguracaoAmbienteException, Exception {

		this.exibirHistoricoFicha = exibirHistorico;
		super.carregaDadosFichaAreaAvaliacao(abstractFicha);
		super.carregarDadosComplementares(false);
		return redirect(VISUALIZAR);
	}

	/**
	 * Responsável por visualizar histórico de ficha do perfil público
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String visualizarPublico(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{

		this.exibirHistoricoFicha = false;
		super.carregaDadosFichaAreaAvaliacao(abstractFicha);
		super.carregarDadosComplementares(true);
		return redirect(VISUALIZAR_PUBLICO);
	}

	/**
	 * Responsável por visualizar o preenchimento da ficha em formato popup
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ContentNotFoundException 
	 * @throws Exception
	 */
	public void visualizar() throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException, IOException, SQLException, ContentNotFoundException{

		Long idFicha = getParameterLong("idFicha");
		Long idTipoAvaliacao = getParameterLong("idTipoAvaliacao");

		if (ValidatorUtil.isNotEmpty(idTipoAvaliacao)){

			getGenericDao().checkExitencia(TipoAvaliacao.class, idTipoAvaliacao);

			TipoAvaliacao tipoAval = new TipoAvaliacao(idTipoAvaliacao);
			AbstractFichaAvaliacao abstractFicha = null;
			if (tipoAval.isCursosNovos()){
				getGenericDao().checkExitencia(FichaAvaliacaoProposta.class,idFicha);
				abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoProposta.class, idFicha);
			} else if (tipoAval.isMinterDinter()) {
				getGenericDao().checkExitencia(FichaAvaliacaoMinterDinter.class,idFicha);
				abstractFicha = getGenericDao().findByPrimaryKey(FichaAvaliacaoMinterDinter.class, idFicha);
			} else if (tipoAval.isPrograma())
				getGenericDao().checkExitencia(FichaAvaliacaoPrograma.class,idFicha);

			this.exibirHistoricoFicha = true;
			super.carregaDadosFichaAreaAvaliacao(abstractFicha);
			super.carregarDadosComplementares(false);
		}
	}

	/**
	 * Método responsável pela geração de relatório de ficha de avaliação
	 * 
	 * @param abstractFicha
	 * @param publico
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorio(AbstractFichaAvaliacao abstractFicha, boolean publico) throws Exception{
		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}

		arquivo = null;
		obj = abstractFicha;

		if (!isHabilitaNotaCTC() && (ValidatorUtil.isNotEmpty(getUsuarioPublico()) || ValidatorUtil.isNotEmpty(getUsuarioLogado().getProReitor())))
			result = processadorRelatorio.gerarRelatorioReconsideracaoProponenteProReitor(abstractFicha, publico, getUsuarioRequisicao(publico));
		else
			result = processadorRelatorio.gerarRelatorioReconsideracao(abstractFicha, publico, getUsuarioRequisicao(publico));

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");
		if(publico)
			return redirect(RELATORIO_PUBLICO);

		return redirect(RELATORIO);
	}

	/**
	 * Verifica se o relatório ja está pronto
	 * 
	 * @return
	 * @throws Exception
	 */
	public boolean isRelatorioPronto() throws Exception{
		if(arquivo != null )
			return true;

		if(result != null && result.isDone()){

			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				erro = true;
				result = null;
				throw new Exception(e);
			}

			erro = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}

	/**
	 * Realiza o download para o usuário
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out = getCurrentResponse().getOutputStream();

		byte[] buf = new byte[8192];

		try(InputStream is = new FileInputStream(arquivo)) {

			int c = 0;

			while((c = is.read(buf, 0, buf.length)) > 0){
				out.write(buf, 0, c);
				out.flush();
			}
		}

		String nome = "relatorio_recomendacao_reconsideracao_"+obj.getNumeroAno();

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".pdf\""); 

		getFacesContext().responseComplete();

		return null;
	}

	/**
	 * Responsável por realizar a consulta das fichas de avaliação de propostas de 
	 * novos cursos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean filtrosConsultaFichasAvaliacao() throws DAOException{

		ListaMensagens lista = new ListaMensagens();

		if (checkNumeroProposta) {
			ValidatorUtil.validateRequired(numeroProposta, "Número da Proposta", lista);
			ValidatorUtil.validateRequired(this.anoProposta, "Ano da Proposta", lista);
			numProposta = numeroProposta;
			anoPropostaConsulta = this.anoProposta;
		}

		if (checkIes) {
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes.add(ies.getId());
		} else if (exibirIesCombo) {
			ValidatorUtil.validateRequiredFiltroBusca(listaIes, "Instituição de Ensino", lista);
			idIes.addAll(SucupiraUtil.getIdsObjetos(listaIes));
		}

		if (checkPrograma) {
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nomePrograma = programa.getNome();
		}

		if (checkModalidade) {
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade.getId();
		}

		if (checkArea) {
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idArea.add(areaAvaliacao.getId());
		} else if (ValidatorUtil.isNotEmpty(listaAreaAvaliacao)){
			ValidatorUtil.validateRequiredFiltroBusca(listaAreaAvaliacao, "Área de Avaliação", lista);
			idArea.addAll(SucupiraUtil.getIdsObjetos(listaAreaAvaliacao));
		}

		if (checkTipo) {
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
			idTipo = tipo.getId();
		}

		if (checkPeriodo) {
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodo = periodo.getId();
		}

		if (checkEtapa) {
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapa = etapa.getId();
		}

		if (exibirSituacaoFicha){
			if(checkSituacaoFicha){
				ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", lista);
				idSituacaoFicha.add(situacaoFicha.getId());
			} else if (ValidatorUtil.isNotEmpty(listaSituacoesFicha)){
				ValidatorUtil.validateRequiredFiltroBusca(listaSituacoesFicha, "Situação da Ficha", lista);
				idSituacaoFicha.addAll(SucupiraUtil.getIdsObjetos(listaSituacoesFicha));
			}
		}

		if (exibirSituacao){
			if(checkSituacao){
				ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação da Avaliação", lista);
				idSituacao.add(situacao);
			} else if (ValidatorUtil.isNotEmpty(listaSituacoes)){
					ValidatorUtil.validateRequiredFiltroBusca(listaSituacoes, "Situação da Avaliação", lista);
				idSituacao.addAll(listaSituacoes);
			}
		}

		if(!lista.isEmpty()){
			addMensagens(lista);
			aviso = true;
			return false;
		}

		// Redmine 68552 - Ajuste para evitar recuperar o id de relacioamento diferente do cadastro de clientela.
//		int etapaReconsideracao = (int) getEtapa().getId();
//		long[] idEtapa = new long[etapaReconsideracao];
//		long idConsultor = getUsuarioLogado().getConsultorCtc() != null  ? getUsuarioLogado().getConsultorCtc().getPessoa().getId() : getUsuarioLogado().getConsultor().getPessoa().getId();
//		RelacionamentoPessoa  contexto = getDao(ContextoRelacionamentoDao.class).findConsultorCTCReconsideracao(idConsultor,idEtapa);
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR)
			idRelacionamento = getUsuarioLogado().getConsultor().getId();
		else if(getModuloAtual() == Modulo.PORTAL_CTC) {
			int etapaReconsideracao = (int) getEtapa().getId();
			long[] idEtapa = new long[etapaReconsideracao];
			long idConsultor = getUsuarioLogado().getConsultorCtc() != null  ? getUsuarioLogado().getConsultorCtc().getPessoa().getId() : getUsuarioLogado().getConsultor().getPessoa().getId();
			RelacionamentoPessoa  contexto = getDao(ContextoRelacionamentoDao.class).findConsultorCTCReconsideracao(idConsultor,idEtapa);
			idRelacionamento = contexto.getId();
		}else if(getModuloAtual() == Modulo.PORTAL_CTC && getUsuarioLogado().consultorCtc())
			idRelacionamento = getUsuarioLogado().getConsultorCtc().getId();

		return true;
	}

	@Override
	public void carregarDadosListagem() throws DAOException {
		if (obj instanceof FichaAvaliacaoProposta) {
//			idSituacaoFicha.add(TipoSituacaoFichaPreenchida.EM_USO);
			fichasAvaliacao = dao.findFichasAvaliacaoReconsideracaoGeral(numProposta, anoProposta, nomePrograma, idModalidade, 
					idPeriodo, idEtapa, idTipo, idRelacionamento, idIes, idArea, idSituacaoFicha, idSituacao, considerarValidadeClientela, homologacaoCTC,  getPaginacao(), false);
			isPropostaSuspensa(fichasAvaliacao);
		} else if (obj instanceof FichaAvaliacaoPrograma) {
			fichasAvaliacao = dao.findFichasAvaliacaoProgramaGeral(nomePrograma, idModalidade, idPeriodo, idEtapa, idRelacionamento, idIes, 
					idArea, idSituacaoFicha, idSituacao, considerarValidadeClientela, homologacaoCTC, getPaginacao());
		} else if (obj instanceof FichaAvaliacaoMinterDinter) {
			fichasAvaliacao = dao.findFichasAvaliacaoReconsideracaoMinterDinterGeral(numProposta, anoProposta, nomePrograma, idModalidade, 
					idPeriodo, idEtapa, idTipo, idRelacionamento, idIes, idArea, idSituacaoFicha, idSituacao, considerarValidadeClientela, homologacaoCTC, getPaginacao(), listagemCtcMinterDinter,habilitarRelator);
		}

	}

	public List<AbstractFichaAvaliacao> getAllFichasSelecionadas() {
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();

		for (Entry<AbstractFichaAvaliacao, Boolean> par : checkedFichas.entrySet()) {
			if (par.getValue())
				listaFichas.add(par.getKey());
		}

		return listaFichas;
	}

	public List<Integer> getAnosCursoConceito(){
		List<Integer> anos = new ArrayList<Integer>();
		if(ValidatorUtil.isNotEmpty(getFichaPrograma().getPrograma().getCursos())){
			for (Curso c : getFichaPrograma().getPrograma().getCursos())
				for (Entry<Integer,CursoConceito> par : c.getAnoConceito().entrySet())
					if (!anos.contains(par.getKey()))
						anos.add(par.getKey());
		}
		Collections.sort(anos);
		return anos;
	}

	public String calculaTendenciaDominanteQualidade() throws DAOException, NegocioException{
		if (isExibirTentenciaDominante()){
			return helper.calculaTendenciaDominanteQualidadeReconsideracao(obj.getPreenchimentoFicha().getPreenchimentoQualidade());
		}
		return " - ";
	}

	public boolean isExibirTentenciaDominante() throws DAOException{
		if(obj.isAvaliacaoCursosNovos())
			return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.TENDENCIA_DOMINANTE_PROPOSTA);
		else if(obj.isAvaliacaoMinterDinter())
			return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.TENDENCIA_DOMINANTE_MINTER_DINTER);
		else if(obj.isAvaliacaoPrograma())
			return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.TENDENCIA_DOMINANTE_PROGRAMA);
		else
			return false;
	}

	/**
	 * Método responsável para redirecionar para a página de listagem
	 * 
	 * @return
	 */
	public String voltarListagem(){
		return redirect(LISTAGEM);
	}
	/**
	 * Responável por recuperar a quantidade de fichas referentes a cursos novos
	 * 
	 * @return
	 * @throws DAOException
	 */
	public long getQntFichasCursosNovos() throws DAOException{
		resetaFiltrosConsulta();
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		checkedFichas = new HashMap<AbstractFichaAvaliacao, Boolean>();

		if (publicarResultado  || apenasResultadosPublicados) {
			consultarPublicarResultado();
			return fichasAvaliacao.size();
		} else if(!filtrosConsultaFichasAvaliacao())
			return 0;

		try {
			carregarDadosListagem();
			return fichasAvaliacao.size();
		} catch (Exception e) {
			return 0;
		}
	}

	public long getQtdReconsideracaoCursosNovos() throws DAOException{
		return dao.qntFichasReconsideracaoCursoNovo(
				getUsuarioLogado().getPessoaFisica().getId(), 
				TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);

	}



	public long getQtdReconsideracaoProgramas() throws DAOException, NegocioException{
		resetaFiltrosConsulta();

		if (publicarResultado  || apenasResultadosPublicados) {
			if (isModuloGestaoMinterDinter() || isModuloCTC()) {
				listaSituacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO, TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
				listaSituacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
			}
			consultarPublicarResultado();
			if(fichasAvaliacao.isEmpty() && !aviso)
				return 0L;
		} else if(!filtrosConsultaFichasAvaliacao())
			return 0L;

		setPaginacao(new PaginacaoListagem(1));

		try {
			carregarDadosListagem();
			
		} catch (Exception e) {
			throw new NegocioException("Ocorreu um erro ao realizar a consulta de fichas de avaliação.", e);
		}
		return fichasAvaliacao.size();

	}
	
	/**
	 * Responável por recuperar a quantidade de fichas referentes a programas
	 * @return
	 * @throws DAOException
	 */
	public long getQntFichasProgramas() throws DAOException{
		return dao.qntFichasReconsideracao(getUsuarioLogado().getPessoaFisica().getId(), TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
	}

	/**
	 * Método responsável por recuperar o número de fichas referentes ao Minter/Dinter
	 * 
	 * @return
	 * @throws DAOException
	 */
	public long getQntFichasMinterDinter() throws DAOException{
		return dao.qntFichasReconsideracao(getUsuarioLogado().getPessoaFisica().getId(), TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
	}

	/**
	 * Recupera todas as modalidades existentes
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}

	/**
	 * Recupera todas as áreas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		if (ValidatorUtil.isNotEmpty(listaAreaAvaliacao))
			return toSelectItens(listaAreaAvaliacao, "id", "nome"); 
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}

	/**
	 * Responsável por recuperar todos os tipos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class, "nmTipoAvaliacao", "ASC"), "id", "nmTipoAvaliacao");
	}

	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		if(isListagemCtcMinterDinter())
			return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(getTipo().getId(), TipoEtapa.HOMOLOGACAO_RECONSIDERACAO, 0), "id", "nmPeriodoAvaliacao");

		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(getTipo().getId(), 0, SubtipoEtapa.RECONSIDERACAO), "id", "nmPeriodoAvaliacao");
	}

	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(getTipo().getId(), SubtipoEtapa.RECONSIDERACAO, 0), "id", "nmEtapaAvaliacao");
	}

	/**
	 * Responsável por recuperar as situações das fichas preenchidas
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSituacoesFichas() throws DAOException{

		if (ValidatorUtil.isNotEmpty(listaSituacoesFicha))
			return toSelectItens(listaSituacoesFicha, "id", "descricao");

		return toSelectItens(getDao(TipoSituacaoFichaPreenchidaDao.class).findTipoSituacaoByModulo(isModuloGestaoCursosNovos() || isModuloGestaoMinterDinter()), "id", "descricao");
	}

	public Collection<SelectItem> getComboIes() throws DAOException{		 
		return toSelectItens(listaIes, "id", "nmPessoa");
	}

	/**
	 * Método responsável por recuperar as situações de proposta
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSituacoes() throws DAOException{
		return comboSituacaoAvaliacao;
	}

	public boolean isDesabilitarDataPublicacao() {
		return isAvaliacaoMinterDinter();
	}

	public ConsultadorReconsideracao getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorReconsideracao consultador) {
		this.consultador = consultador;
	}

	public boolean isCheckNumeroProposta() {
		return checkNumeroProposta;
	}

	public void setCheckNumeroProposta(boolean checkNumeroProposta) {
		this.checkNumeroProposta = checkNumeroProposta;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckEtapa() {
		return checkEtapa;
	}

	public void setCheckEtapa(boolean checkEtapa) {
		this.checkEtapa = checkEtapa;
	}

	public boolean isCheckSituacaoFicha() {
		return checkSituacaoFicha;
	}

	public void setCheckSituacaoFicha(boolean checkSituacaoFicha) {
		this.checkSituacaoFicha = checkSituacaoFicha;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public List<InstituicaoEnsino> getListaIes() {
		return listaIes;
	}

	public void setListaIes(List<InstituicaoEnsino> listaIes) {
		this.listaIes = listaIes;
	}

	public List<Long> getListaSituacoes() {
		return listaSituacoes;
	}

	public void setListaSituacoes(List<Long> listaSituacoes) {
		this.listaSituacoes = listaSituacoes;
	}

	public List<TipoSituacaoFichaPreenchida> getListaSituacoesFicha() {
		return listaSituacoesFicha;
	}

	public void setListaSituacoesFicha(
			List<TipoSituacaoFichaPreenchida> listaSituacoesFicha) {
		this.listaSituacoesFicha = listaSituacoesFicha;
	}

	public List<AreaAvaliacao> getListaAreaAvaliacao() {
		return listaAreaAvaliacao;
	}

	public void setListaAreaAvaliacao(List<AreaAvaliacao> listaAreaAvaliacao) {
		this.listaAreaAvaliacao = listaAreaAvaliacao;
	}

	public Long getNumeroProposta() {
		return numeroProposta;
	}

	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}

	public Integer getAnoProposta() {
		return anoProposta;
	}

	public void setAnoProposta(Integer anoProposta) {
		this.anoProposta = anoProposta;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public TipoAvaliacao getTipo() {
		return tipo;
	}

	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}

	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}

	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}

	public TipoSituacaoFichaPreenchida getSituacaoFicha() {
		return situacaoFicha;
	}

	public void setSituacaoFicha(TipoSituacaoFichaPreenchida situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public List<AbstractFichaAvaliacao> getFichasAvaliacao() {
		return fichasAvaliacao;
	}

	public void setFichasAvaliacao(List<AbstractFichaAvaliacao> fichasAvaliacao) {
		this.fichasAvaliacao = fichasAvaliacao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getDescricaoBotaoSelecionar() {
		return descricaoBotaoSelecionar;
	}

	public void setDescricaoBotaoSelecionar(String descricaoBotaoSelecionar) {
		this.descricaoBotaoSelecionar = descricaoBotaoSelecionar;
	}

	public boolean isDisabledTipo() {
		return disabledTipo;
	}

	public void setDisabledTipo(boolean disabledTipo) {
		this.disabledTipo = disabledTipo;
	}

	public boolean isDisabledArea() {
		return disabledArea;
	}

	public void setDisabledArea(boolean disabledArea) {
		this.disabledArea = disabledArea;
	}

	public boolean isDisableIes() {
		return disableIes;
	}

	public void setDisableIes(boolean disableIes) {
		this.disableIes = disableIes;
	}

	public boolean isDisableSituacaoFicha() {
		return disableSituacaoFicha;
	}

	public void setDisableSituacaoFicha(boolean disableSituacaoFicha) {
		this.disableSituacaoFicha = disableSituacaoFicha;
	}

	public boolean isDisableSituacao() {
		return disableSituacao;
	}

	public void setDisableSituacao(boolean disableSituacao) {
		this.disableSituacao = disableSituacao;
	}

	public boolean isExibirIesCombo() {
		return exibirIesCombo;
	}

	public void setExibirIesCombo(boolean exibirIesCombo) {
		this.exibirIesCombo = exibirIesCombo;
	}

	public boolean isExibirSituacaoFicha() {
		return exibirSituacaoFicha;
	}

	public void setExibirSituacaoFicha(boolean exibirSituacaoFicha) {
		this.exibirSituacaoFicha = exibirSituacaoFicha;
	}

	public boolean isExibirSituacao() {
		return exibirSituacao;
	}

	public void setExibirSituacao(boolean exibirSituacao) {
		this.exibirSituacao = exibirSituacao;
	}

	public boolean isBloqueioSelecionar() {
		return bloqueioSelecionar;
	}

	public void setBloqueioSelecionar(boolean bloqueioSelecionar) {
		this.bloqueioSelecionar = bloqueioSelecionar;
	}

	public boolean isExibirDiligenciaListagem() {
		return exibirDiligenciaListagem;
	}

	public void setExibirDiligenciaListagem(boolean exibirDiligenciaListagem) {
		this.exibirDiligenciaListagem = exibirDiligenciaListagem;
	}

	public boolean isExibirHistoricoFicha() {
		return exibirHistoricoFicha;
	}

	public void setExibirHistoricoFicha(boolean exibirHistoricoFicha) {
		this.exibirHistoricoFicha = exibirHistoricoFicha;
	}

	public boolean isExibirBtnVoltar() {
		return exibirBtnVoltar;
	}

	public void setExibirBtnVoltar(boolean exibirBtnVoltar) {
		this.exibirBtnVoltar = exibirBtnVoltar;
	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}

	public boolean isConsiderarValidadeClientela() {
		return considerarValidadeClientela;
	}

	public void setConsiderarValidadeClientela(boolean considerarValidadeClientela) {
		this.considerarValidadeClientela = considerarValidadeClientela;
	}

	public boolean isHomologacaoCTC() {
		return homologacaoCTC;
	}

	public void setHomologacaoCTC(boolean homologacaoCTC) {
		this.homologacaoCTC = homologacaoCTC;
	}

	public boolean isPublicarResultado() {
		return publicarResultado;
	}

	public void setPublicarResultado(boolean publicarResultado) {
		this.publicarResultado = publicarResultado;
	}

	public boolean isExibirPeriodoEtapa() {
		return exibirPeriodoEtapa;
	}

	public void setExibirPeriodoEtapa(boolean exibirPeriodoEtapa) {
		this.exibirPeriodoEtapa = exibirPeriodoEtapa;
	}

	public boolean isExibirTipo() {
		return exibirTipo;
	}

	public void setExibirTipo(boolean exibirTipo) {
		this.exibirTipo = exibirTipo;
	}

	public boolean isApenasResultadosPublicados() {
		return apenasResultadosPublicados;
	}

	public void setApenasResultadosPublicados(boolean apenasResultadosPublicados) {
		this.apenasResultadosPublicados = apenasResultadosPublicados;
		this.publicarResultado = !apenasResultadosPublicados;
	}

	public void setComboSituacaoAvaliacao(List<SelectItem> comboSituacaoAvaliacao) {
		this.comboSituacaoAvaliacao = comboSituacaoAvaliacao;
	}

	public boolean isExibirNumeroAno() {
		return exibirNumeroAno;
	}

	public void setExibirNumeroAno(boolean exibirNumeroAno) {
		this.exibirNumeroAno = exibirNumeroAno;
	}

	public boolean isDisableCheckPeriodo() {
		return disableCheckPeriodo;
	}

	public void setDisableCheckPeriodo(boolean disableCheckPeriodo) {
		this.disableCheckPeriodo = disableCheckPeriodo;
	}

	public boolean isExibirCheckListagem() {
		return exibirCheckListagem;
	}

	public void setExibirCheckListagem(boolean exibirCheckListagem) {
		this.exibirCheckListagem = exibirCheckListagem;
	}

	public boolean isChancelaReconsideracao() {
		return chancelaReconsideracao;
	}

	public void setChancelaReconsideracao(boolean chancelaReconsideracao) {
		this.chancelaReconsideracao = chancelaReconsideracao;
	}

	public boolean isDisabledCheckArea() {
		return disabledCheckArea;
	}

	public void setDisabledCheckArea(boolean disabledCheckArea) {
		this.disabledCheckArea = disabledCheckArea;
	}

	public FichaAvaliacaoProposta getInformacoesFichaProposta() {
		return informacoesFichaProposta;
	}

	public void setInformacoesFichaProposta(FichaAvaliacaoProposta informacoesFichaProposta) {
		this.informacoesFichaProposta = informacoesFichaProposta;
	}

	public long getNumProposta() {
		return numProposta;
	}

	public void setNumProposta(long numProposta) {
		this.numProposta = numProposta;
	}

	public long getAnoPropostaConsulta() {
		return anoPropostaConsulta;
	}

	public void setAnoPropostaConsulta(long anoPropostaConsulta) {
		this.anoPropostaConsulta = anoPropostaConsulta;
	}

	public String getNomePrograma() {
		return nomePrograma;
	}

	public void setNomePrograma(String nomePrograma) {
		this.nomePrograma = nomePrograma;
	}

	public long getIdModalidade() {
		return idModalidade;
	}

	public void setIdModalidade(long idModalidade) {
		this.idModalidade = idModalidade;
	}

	public long getIdTipo() {
		return idTipo;
	}

	public void setIdTipo(long idTipo) {
		this.idTipo = idTipo;
	}

	public long getIdPeriodo() {
		return idPeriodo;
	}

	public void setIdPeriodo(long idPeriodo) {
		this.idPeriodo = idPeriodo;
	}

	public long getIdEtapa() {
		return idEtapa;
	}

	public void setIdEtapa(long idEtapa) {
		this.idEtapa = idEtapa;
	}

	public long getIdRelacionamento() {
		return idRelacionamento;
	}

	public void setIdRelacionamento(long idRelacionamento) {
		this.idRelacionamento = idRelacionamento;
	}

	public List<Long> getIdIes() {
		return idIes;
	}

	public void setIdIes(List<Long> idIes) {
		this.idIes = idIes;
	}

	public List<Long> getIdArea() {
		return idArea;
	}

	public void setIdArea(List<Long> idArea) {
		this.idArea = idArea;
	}

	public List<Long> getIdSituacaoFicha() {
		return idSituacaoFicha;
	}

	public void setIdSituacaoFicha(List<Long> idSituacaoFicha) {
		this.idSituacaoFicha = idSituacaoFicha;
	}

	public List<Long> getIdSituacao() {
		return idSituacao;
	}

	public void setIdSituacao(List<Long> idSituacao) {
		this.idSituacao = idSituacao;
	}

	public boolean isExibirPaginacao() {
		return exibirPaginacao;
	}

	public void setExibirPaginacao(boolean exibirPaginacao) {
		this.exibirPaginacao = exibirPaginacao;
	}

	public Map<AbstractFichaAvaliacao, Boolean> getCheckedFichas() {
		return checkedFichas;
	}

	public void setCheckedFichas(Map<AbstractFichaAvaliacao, Boolean> checkedFichas) {
		this.checkedFichas = checkedFichas;
	}

	public boolean isExibeFiltroAreaAvaliacaoSubmissao() {
		return exibeFiltroAreaAvaliacaoSubmissao;
	}

	public void setExibeFiltroAreaAvaliacaoSubmissao(boolean exibeFiltroAreaAvaliacaoSubmissao) {
		this.exibeFiltroAreaAvaliacaoSubmissao = exibeFiltroAreaAvaliacaoSubmissao;
	}

	public boolean isExibeResultadoAreaAvaliacaoSubmissao() {
		return exibeResultadoAreaAvaliacaoSubmissao;
	}

	public void setExibeResultadoAreaAvaliacaoSubmissao(boolean exibeResultadoAreaAvaliacaoSubmissao) {
		this.exibeResultadoAreaAvaliacaoSubmissao = exibeResultadoAreaAvaliacaoSubmissao;
	}

	public boolean isExibeResultadoAreaAvaliacao() {
		return exibeResultadoAreaAvaliacao;
	}

	public void setExibeResultadoAreaAvaliacao(boolean exibeResultadoAreaAvaliacao) {
		this.exibeResultadoAreaAvaliacao = exibeResultadoAreaAvaliacao;
	}

	public boolean isExisteDiligenciaAvaliacao() {
		return existeDiligenciaAvaliacao;
	}

	public void setExisteDiligenciaAvaliacao(boolean existeDiligenciaAvaliacao) {
		this.existeDiligenciaAvaliacao = existeDiligenciaAvaliacao;
	}

	public boolean isListagemCtcMinterDinter() {
		return listagemCtcMinterDinter;
	}

	public void setListagemCtcMinterDinter(boolean listagemCtcMinterDinter) {
		this.listagemCtcMinterDinter = listagemCtcMinterDinter;
	}

	/**
	 * Método responsável por verificar se uma proposta esta suspensa
	 * 
	 * @return
	 */
	public void isPropostaSuspensa(List<AbstractFichaAvaliacao> fichas) {
		for(AbstractFichaAvaliacao ficha : fichas) {
			if(dao.verificaSuspensaoAvaliacaoReconsideracaoGeral(((FichaAvaliacaoProposta) ficha).getId())) {
				((FichaAvaliacaoProposta) ficha).getProposta().setSuspensa(true);
			}
		}		
	}

	public boolean isPortalCTC() {
		return getModuloAtual() == Modulo.PORTAL_CTC;
	}

	public boolean isHabilitarRelator() {
		return habilitarRelator;
	}

	public void setHabilitarRelator(boolean habilitarRelator) {
		this.habilitarRelator = habilitarRelator;
	}

	
}
