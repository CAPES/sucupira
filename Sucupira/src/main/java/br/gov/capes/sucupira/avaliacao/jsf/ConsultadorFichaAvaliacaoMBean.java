package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.ContextoRelacionamentoDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dto.FiltroFichaAvaliacaoPreenchimentoDTO;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar uma consulta geral das fichas de avaliações
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ConsultadorFichaAvaliacaoMBean extends AbstractPreenchimentoFichaMBean{
	
	protected final static String LISTAGEM = "/avaliacao/preenchimentoFichaAvaliacao/listaPreenchimentoFicha";
	
	/** Responsável pelas validações de regra de negócio referente ao preenchimento de ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processador;
	
	/** Responsável pelas consultas referente a ficha de avaliação */
	@Inject
	private FichaAvaliacaoDao dao;
	
	/** Representa o consultador de ficha */
	private ConsultadorPreenchimentoFicha consultador;
	
	/** Indica se a consulta é pelo número da proposta */
	private boolean checkNumeroProposta;
	
	/** Indica o filtro do número da proposta */
	private Long numeroProposta;
	
	/** Indica o filtro do ano da proposta */
	private Integer anoProposta;
			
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

	/** Indica uma ficha de avaliação */
	private String fichaAvaliacao;
	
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
	
	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;
	
	/** Indica a situação do objeto de avaliação */
	private long situacao;
	
	/** Indica às fichas de avaliações recuperadas na consulta */
	private List<AbstractFichaAvaliacao> fichasAvaliacao;
	
	/** Indica a situação do preenchimento da ficha de avaliação */
	private List<TipoSituacaoFichaPreenchida> situacoesFicha;
	
	/** Indica a situação atual do objeto de avaliação (Proposta, Programa, Minter/Dinter) */
	private List<SelectItem> situacoesAvaliacao;
	
	/** Indica a situação atual do objeto de avaliação (Proposta, Programa, Minter/Dinter) */
	private List<Long> situacoesAvaliacaoConsulta;
	
	/** Indica a descrição da operação realizada pelo consultador */
	private String descricao;
	
	/** Verifica se é possível chancelar */
	private boolean chancelar;
	
	/** Verifica se é permitido a homologação do CTC */
	private boolean homologarCtc;
	
	/** Verifica se é listagem de Fichas Avaliadas*/
	private boolean listarAvaliadas;
	
	/** Descrição do botão */
	private String descricaoBotaoSelecionar;
	
	/** Verifica uma possível Diligência */
	private boolean diligencia;
	
	/** Exibe asituação */
	private boolean exibirSituacao;
	
	/** Exibe modalidade */
	private boolean exibirModalidade;
	
	/** Indica se irá exibir o filtro de situação da ficha de avaliação */
	private boolean exibirSituacaoFicha;
	
	/** Exibir o campo situação de ficha na consulta */
	private boolean bloquearSituacaoFicha;
	
	/** Indica se o campo de consulta para o tipo de avaliação será desabilitado */
	private boolean disabledTipo;
	
	/** Indica se o campo de consulta para área de avaliação será desabilitado */
	private boolean disabledArea;
	
	/** Responsável pelas fichas não preenchidas */
	private boolean trazerNaoPreenchidas;
	
	/** Responsável pelas fichas em uso pelo CTC*/
	private boolean trazerFichaEmUsoPeloCtc;
	
	/** Indica seleção */
	private boolean bloqueioSelecionar;
	
	/** Indica a publicação de resultado da consulta */
	private boolean publicarResultado;
	
	private boolean checkPeriodoClientela;
	
	/** Pessoa contiga na proposta */
	private Long idPessoaCoord;
	
	/** Indica se é pra trazer apenas as fichas disponíveis */
	private Boolean disponivel;
	
	/** Indica se é pra trazer apenas as fichas publicadas */
	private Boolean publicados;
	
	/** Indica se está lidando com resultados MinterDinter */
	private boolean resultadoMinterDinter;
	
	/** Indica se está lidando com o estorno de uma proposta */
	private boolean estorno;
	
	/** Indica se está tratando do parecer adicional da ficha */
	private boolean parecerAdicionalFicha;
	
	/** Indica se está lidando com a reconsideração de uma ficha */
	private boolean reconsideracao;
	
	/** Indica se será desconsiderado as situações da ficha */
	private boolean desconsiderarSituacoesFicha;
	
	/** Indica a exbição de histórico referente a ficha */
	private boolean exibirHistoricoFicha;
	
	/** Indica a consideração referente ao período */
	private boolean considerarPeriodo;
	
	private boolean exibirBtnVoltar;
	
	private boolean exibirIesCombo;
	
	private boolean disableIes;
	
	private boolean considerarSituacaoProposta;
	
	private List<InstituicaoEnsino> listaIes;

	private boolean disableCheckPeriodo;
	
	private boolean disableCheckArea;
	
	private boolean existeReconsideracao;
	
	private boolean desabilitarJustificativa;
	
	private boolean disableSituacao;
	
	private boolean proReitor;
	
	private boolean listagemHomologacaoReconsideracao;
	
	private SucupiraTempFile arquivo;
	
	@Inject
	private ArquivoMBean arquivoMBean;

	public boolean isConsultaReconsideracao() {
		return isConsultaReconsideracao;
	}

	public void setConsultaReconsideracao(boolean consultaReconsideracao) {
		isConsultaReconsideracao = consultaReconsideracao;
	}

	private boolean isConsultaReconsideracao;
	
	/** 
	 * Parametros utilizados nas consultas
	 * */
	private ArrayList<Long> idIesConsulta;
	private String nomeProgramaConsulta;
	private long idAreaConsulta;
	private long idPeriodoConsulta;
	private long idEtapaConsulta;
	private long idProgramaConsulta;
	private long idModalidadeConsulta;
	private ArrayList<Long> idsSituacaoAvaliacaoConsulta;
	private ArrayList<Long> idsSituacaoFichaConsulta;
	private boolean naoPreenchidasConsulta;
	private boolean considerarPeriodoClientelaConsulta;
	private long idConsultorConsulta;
	private long numPropostaConsulta;
	private long anoPropostaConsulta;
	private long idTipoConsulta;
	private ArrayList<Long> idsAreaConsulta;
	
	
	private boolean exibeFiltroAreaAvaliacaoSubmissao;
	private boolean exibeResultadoAreaAvaliacaoSubmissao;
	private boolean exibeResultadoAreaAvaliacao;
	
	/**
	 * Construtor padrão
	 */
	public ConsultadorFichaAvaliacaoMBean(){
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
		checkNumeroProposta = false;
		disabledTipo = false;
		
		disableCheckPeriodo = false;
		
		if(getUsuarioLogado() != null && getUsuarioLogado().getCoordenadorArea() != null && !isModuloProReitor()) {
			disabledArea = true;
			disableCheckArea = true;
			checkArea = true;
		}else {
			disabledArea = false;
			disableCheckArea = false;
			checkArea = false;
		}
		if(getUsuarioLogado() != null && getUsuarioLogado().consultor() && isModuloConsultor()){
			List<AreaAvaliacao> areas = getDao(ContextoRelacionamentoDao.class).findAreasConsultor(getUsuarioLogado().getConsultor().getId());
			if(areas!=null && areas.size() > 1 ) {
				getUsuarioLogado().getConsultor().setAreasAvaliacao(areas);
				disabledArea = false;
				disableCheckArea = false;
				checkArea = false;
			}	
		}
		
		numeroProposta = null;
		anoProposta = null;
		fichaAvaliacao = new String();
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();

		if(getUsuarioLogado() != null && getUsuarioLogado().getCoordenadorArea() != null && !isModuloProReitor()) {
			areaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
		}
		tipo = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		situacaoFicha = new TipoSituacaoFichaPreenchida();
		situacao = 0;
		
		situacoesFicha = new ArrayList<TipoSituacaoFichaPreenchida>();
		descricao = null;
		chancelar = false;
		homologarCtc = false;
		diligencia = false;
		listarAvaliadas = false;
		trazerNaoPreenchidas = true;
		trazerFichaEmUsoPeloCtc=false;
		checkPeriodoClientela = false;
		
		bloqueioSelecionar = false;
		
		exibirHistoricoFicha = true;
		exibirSituacao = false;
		exibirModalidade = true;
		exibirSituacaoFicha = true;
		bloquearSituacaoFicha = false;
		publicarResultado = false;
		resultadoMinterDinter  = false;
		estorno = false;
		parecerAdicionalFicha = false;
		reconsideracao = false;
		desconsiderarSituacoesFicha = false;
		considerarPeriodo = true;
		
		publicados = null;
		disponivel = null;
		idPessoaCoord = null;
		
		descricaoBotaoSelecionar = "Selecionar";
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		situacoesAvaliacao = new ArrayList<SelectItem>();
		situacoesAvaliacaoConsulta = new ArrayList<Long>(); 
		
		exibirBtnVoltar = true;
		
		exibirIesCombo = false;
		disableIes = false;
		considerarSituacaoProposta = true;
		listaIes = new ArrayList<InstituicaoEnsino>();
		
		disableSituacao = false;
		proReitor = false;
		isConsultaReconsideracao = false;
		
		exibeFiltroAreaAvaliacaoSubmissao = false;
		exibeResultadoAreaAvaliacaoSubmissao = false;
		exibeResultadoAreaAvaliacao = true;
		
		listagemHomologacaoReconsideracao = false;
		
		setPaginaListagem(LISTAGEM);
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	protected String visualizar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		chancelar = false;
		homologarCtc = false;
		return super.visualizar(abstractFicha);
	}
	
	/**
	 * Método responsável pela visualização de histórico
	 * 
	 * @param abstractFicha
	 * @param exibirHistorico
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	protected String visualizar(AbstractFichaAvaliacao abstractFicha,boolean exibirHistorico) throws ConfiguracaoAmbienteException, Exception{
		chancelar = false;
		homologarCtc = false;
		this.exibirHistoricoFicha = exibirHistorico;
		return super.visualizar(abstractFicha);
	}
	
	protected String visualizarExterno(AbstractFichaAvaliacao abstractFicha, boolean exibirHistorico) throws ConfiguracaoAmbienteException, Exception{
		chancelar = false;
		homologarCtc = false;
		this.exibirHistoricoFicha = exibirHistorico;
		exibirBtnVoltar = false;
		return super.visualizar(abstractFicha);
	}
	/**
	 * Responsável por selecionar uma ficha de avaliação para iniciar preenchimento
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		return consultador.selecionar(abstractFicha);
	}
	
	/**
	 * Método responsável por redirecionar para a página da listagem
	 * 
	 * @return
	 */
	public String voltarListagem(){
		
		if(resultadoMinterDinter)
			return redirect(RESULTADO_MINTER_DINTER);
		
		if(isModuloGestaoCursosNovos())
			estorno = false;
		
		return redirect(LISTAGEM);
	}
	
	public String redirectConsulta(){
		return redirect(LISTAGEM);
	}
	
	/**
	 * Método responsável pela listagem de fichas avaliadas
	 * S
	 * @return
	 * @throws DAOException 
	 */
	public String listarFichasAvaliadas() throws DAOException{
		reset();
		setDescricao("Fichas Avaliadas");
		setBloqueioSelecionar(true);
		
		setDisabledTipo(true);
		setCheckTipo(true);
		
		setDisableCheckArea(false);
		setCheckArea(false);
		setDisabledArea(false);
		
		
		setExibirSituacaoFicha(false);
		setConsiderarPeriodo(false);
		setListarAvaliadas(true);
		
		iniciarSituacaoFicha();
		setSituacaoFichaAvaliadas();
		setSituacaoPropostaAvaliadas();
		
		setObj(new FichaAvaliacaoProposta());
		setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável pela listagem das fichas avaliadas minter/dinter.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String listarFichasAvaliadasMinterDinter() throws DAOException{
		reset();
		setDescricao("Fichas Avaliadas");
		setBloqueioSelecionar(true);
		
		setDisabledTipo(true);
		setCheckTipo(true);
		
		setExibirModalidade(false);
		setCheckModalidade(true);
		setModalidade(new ProgramaModalidade(ProgramaModalidade.ACADEMICO));
		
		setExibirSituacaoFicha(false);
		setConsiderarPeriodo(false);
		setListarAvaliadas(true);
		
		iniciarSituacaoFicha();
		setSituacaoFichaAvaliadas();
		setSituacaoPropostaAvaliadas();
		
		setObj(new FichaAvaliacaoMinterDinter());
		setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável pelas consultas das fichas de avaliação
	 * 
	 * @return
	 * @throws NegocioException 
	 * @throws DAOException 
	 * @throws Exception 
	 */
	public String consultar() throws NegocioException, DAOException{
	
		resetaFiltrosConsulta();
		
		if(obj instanceof FichaAvaliacaoPrograma && !filtrosConsultaFichasAvaliacaoProgramas())
			return null;
		else if(obj instanceof FichaAvaliacaoProposta && !filtrosConsultaFichasAvaliacaoCursosNovos())
			return null;
		else if(obj instanceof FichaAvaliacaoMinterDinter && !filtrosConsultaFichasAvaliacaoMinterDinter())
			return null;
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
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

	private void resetaFiltrosConsulta() {
		numPropostaConsulta = 0;
		anoPropostaConsulta = 0;
		idTipoConsulta = 0;
		idIesConsulta = new ArrayList<Long>();
		nomeProgramaConsulta = "";
		idAreaConsulta = 0;
		idsAreaConsulta = new ArrayList<Long>();
		idPeriodoConsulta = 0;
		idEtapaConsulta = 0;
		idProgramaConsulta = 0;
		idModalidadeConsulta = 0;
		idsSituacaoAvaliacaoConsulta = new ArrayList<Long>();
		idsSituacaoFichaConsulta = new ArrayList<Long>();
		naoPreenchidasConsulta = false;
		considerarPeriodoClientelaConsulta = false;
		idConsultorConsulta = 0;
		trazerNaoPreenchidas=false;
	}
	
	@Override
	public void carregarDadosListagem() throws Exception {
	
		if(obj instanceof FichaAvaliacaoProposta){
			List<Long> idsAreaAvaliacaoConsulta = new ArrayList<>();
			List<Long> idsAreaSubmissaoConsulta = new ArrayList<>();
			if (exibeFiltroAreaAvaliacaoSubmissao)
				idsAreaSubmissaoConsulta = idsAreaConsulta;
			else
				idsAreaAvaliacaoConsulta = idsAreaConsulta;
			
			FiltroFichaAvaliacaoPreenchimentoDTO filtro = new FiltroFichaAvaliacaoPreenchimentoDTO();
			filtro.setIdIes(idIesConsulta);
			filtro.setNomePrograma(nomeProgramaConsulta);
			filtro.setIdModalidade(idModalidadeConsulta);
			filtro.setIdsArea(idsAreaAvaliacaoConsulta);
			filtro.setIdsAreaSubmissao(idsAreaSubmissaoConsulta);
			filtro.setIdTipo(idTipoConsulta);
			filtro.setIdPeriodo(idPeriodoConsulta);
			filtro.setIdEtapa(idEtapaConsulta);
			filtro.setIdPessoaCoord(idPessoaCoord);
			filtro.setDisponivel(disponivel);
			filtro.setPublicados(publicados);
			filtro.setIdsSituacaoPreenchimento(idsSituacaoFichaConsulta);
			filtro.setIdsSituacaoAvaliacao(idsSituacaoAvaliacaoConsulta);
			filtro.setIdConsultor(idConsultorConsulta);
			filtro.setTrazerNaoPreenchidas(naoPreenchidasConsulta);
			filtro.setConsiderarPeriodo(considerarPeriodoClientelaConsulta);
			filtro.setNumProposta(numPropostaConsulta);
			filtro.setAnoProposta(anoPropostaConsulta);
			filtro.setTrazerFichaEmUsoPeloCtc(trazerFichaEmUsoPeloCtc);
			
			if(isPublicarResultado())   
				filtro.setSuspensa(false);   
			
			filtro.setPaginacao(getPaginacao());
			
			fichasAvaliacao = dao.buscarFichasDeAvaliacaoParaPreenchimento(filtro);
		} else if(obj instanceof FichaAvaliacaoPrograma){
			//08/10/21 
			//idAreaConsulta = getAreaAvaliacao().getId();
			if(isConsultaReconsideracao())
				fichasAvaliacao = getDao(FichaAvaliacaoProgramaDao.class).findGeralReconsideradas(idIesConsulta, nomeProgramaConsulta, idModalidadeConsulta, idPeriodoConsulta, idProgramaConsulta, idConsultorConsulta,
						idEtapaConsulta, idsSituacaoFichaConsulta, idsSituacaoAvaliacaoConsulta, idAreaConsulta, naoPreenchidasConsulta, considerarPeriodoClientelaConsulta, publicarResultado, proReitor, getPaginacao());
			else
				fichasAvaliacao = getDao(FichaAvaliacaoProgramaDao.class).findGeral(idIesConsulta, nomeProgramaConsulta, idModalidadeConsulta, idPeriodoConsulta, idProgramaConsulta, idConsultorConsulta,
						idEtapaConsulta, idsSituacaoFichaConsulta, idsSituacaoAvaliacaoConsulta, idAreaConsulta, naoPreenchidasConsulta, considerarPeriodoClientelaConsulta, publicarResultado, proReitor, getPaginacao());
		} else if(obj instanceof FichaAvaliacaoMinterDinter){
			fichasAvaliacao = dao.findFichasMinterDinter(idIesConsulta, null, nomeProgramaConsulta, idModalidadeConsulta, idTipoConsulta, idPeriodoConsulta, idEtapaConsulta, 
					disponivel, publicados, idsSituacaoFichaConsulta, idsSituacaoAvaliacaoConsulta, naoPreenchidasConsulta,considerarPeriodoClientelaConsulta,
					idAreaConsulta,numPropostaConsulta,anoPropostaConsulta,getPaginacao(),idProgramaConsulta,idConsultorConsulta, false);

		}
		
	}
	
	public Long carregarDadosQtdPrograma() throws Exception {
		List<AbstractFichaAvaliacao> listaFichasAvaliacao = new ArrayList<>();
		if(obj instanceof FichaAvaliacaoProposta){
			List<Long> idsAreaAvaliacaoConsulta = new ArrayList<>();
			List<Long> idsAreaSubmissaoConsulta = new ArrayList<>();
			if (exibeFiltroAreaAvaliacaoSubmissao)
				idsAreaSubmissaoConsulta = idsAreaConsulta;
			else
				idsAreaAvaliacaoConsulta = idsAreaConsulta;
			
			FiltroFichaAvaliacaoPreenchimentoDTO filtro = new FiltroFichaAvaliacaoPreenchimentoDTO();
			filtro.setIdIes(idIesConsulta);
			filtro.setNomePrograma(nomeProgramaConsulta);
			filtro.setIdModalidade(idModalidadeConsulta);
			filtro.setIdsArea(idsAreaAvaliacaoConsulta);
			filtro.setIdsAreaSubmissao(idsAreaSubmissaoConsulta);
			filtro.setIdTipo(idTipoConsulta);
			filtro.setIdPeriodo(idPeriodoConsulta);
			filtro.setIdEtapa(idEtapaConsulta);
			filtro.setIdPessoaCoord(idPessoaCoord);
			filtro.setDisponivel(disponivel);
			filtro.setPublicados(publicados);
			filtro.setIdsSituacaoPreenchimento(idsSituacaoFichaConsulta);
			filtro.setIdsSituacaoAvaliacao(idsSituacaoAvaliacaoConsulta);
			filtro.setIdConsultor(idConsultorConsulta);
			filtro.setTrazerNaoPreenchidas(naoPreenchidasConsulta);
			filtro.setConsiderarPeriodo(considerarPeriodoClientelaConsulta);
			filtro.setNumProposta(numPropostaConsulta);
			filtro.setAnoProposta(anoPropostaConsulta);
			filtro.setTrazerFichaEmUsoPeloCtc(trazerFichaEmUsoPeloCtc);
			
			if(isPublicarResultado())   
				filtro.setSuspensa(false);   
			
			listaFichasAvaliacao = dao.buscarFichasDeAvaliacaoParaPreenchimento(filtro);
		} else if(obj instanceof FichaAvaliacaoPrograma){
			//08/10/21 
			//idAreaConsulta = getAreaAvaliacao().getId();
			listaFichasAvaliacao = getDao(FichaAvaliacaoProgramaDao.class).findGeral(idIesConsulta, nomeProgramaConsulta, idModalidadeConsulta, idPeriodoConsulta, idProgramaConsulta, idConsultorConsulta, 
					idEtapaConsulta, idsSituacaoFichaConsulta, idsSituacaoAvaliacaoConsulta, idAreaConsulta, naoPreenchidasConsulta, considerarPeriodoClientelaConsulta, publicarResultado, proReitor, getPaginacao());
		} else if(obj instanceof FichaAvaliacaoMinterDinter){
			listaFichasAvaliacao = dao.findFichasMinterDinter(idIesConsulta, null, nomeProgramaConsulta, idModalidadeConsulta, idTipoConsulta, idPeriodoConsulta, idEtapaConsulta, 
					disponivel, publicados, idsSituacaoFichaConsulta, idsSituacaoAvaliacaoConsulta, naoPreenchidasConsulta,considerarPeriodoClientelaConsulta,
					idAreaConsulta,numPropostaConsulta,anoPropostaConsulta,getPaginacao(),idProgramaConsulta,idConsultorConsulta, false);

		}
		
		return (long) listaFichasAvaliacao.size();
		
	}
	
	/**
	 * Informa a quantidade de fichas de avaliacao de programas disponiveis
	 * @return
	 * @throws DAOException 
	 */
	public long getQtdFichasAvaliacao() throws DAOException{
		return getDao(FichaAvaliacaoProgramaDao.class).findQtdGeral(SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas()), TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
	}
	/**
	 * Informa a quantidade de fichas de avaliacao de programas disponiveis
	 * @return
	 */
	public long getQtdMinterDinter(){
		return getDao(FichaAvaliacaoProgramaDao.class).findQtdGeral(SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas()), TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
	}
	
	/**
	 * Informa a quantidade de fichas de avaliacao de programas disponiveis
	 * @return
	 */
	public long getQtdAvaliacaoCursosNovos(){
		
		resetaFiltrosConsulta();
		try {
			if(obj instanceof FichaAvaliacaoPrograma && !filtrosConsultaFichasAvaliacaoProgramas())
				return 0;
			else if(obj instanceof FichaAvaliacaoProposta && !filtrosConsultaFichasAvaliacaoCursosNovos())
				return 0;
			else if(obj instanceof FichaAvaliacaoMinterDinter && !filtrosConsultaFichasAvaliacaoMinterDinter())
				return 0;
			
			fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
			setPaginacao(new PaginacaoListagem(1));
			carregarDadosListagem();
		} catch (Exception e) {
			return 0;		}
		
		try {
			filtrosConsultaFichasAvaliacaoCursosNovos();
			carregarDadosListagem();
			return fichasAvaliacao.size();
		} catch (Exception e) {
			return 0;
		}
	}
	
	/**
	 * Informa a quantidade de fichas de avaliacao disponiveis
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public long getQtdFichasProposta() throws DAOException{
		List<Long> idsArea = new ArrayList<Long>();
		List<Long> idEventosSAE = null;
		iniciarSituacaoFicha();
		
		if(isModuloConsultor() || getUsuarioLogado().consultor()){
			idEventosSAE = getUsuarioLogado().getConsultor().getEventosSAE();
			if (getUsuarioLogado().getConsultor().getAreasAvaliacao() != null) {
				for (AreaAvaliacao area : getUsuarioLogado().getConsultor().getAreasAvaliacao())
					idsArea.add(area.getId());
			}
		}
		
		if (idsArea.isEmpty())
			return 0;
		else
			return dao.qtdFichasAvaliacaoProposta(idsArea,idEventosSAE,SucupiraUtil.getIdsObjetos(situacoesFicha));
	}
	
	/**
	 * Verifica se existe ficha de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public long getQtdFichasMinterDinter() throws DAOException{
		iniciarSituacaoFicha();
		
		Long idConsultor = null;
		
		if(isModuloConsultor() || getUsuarioLogado().consultor())
			idConsultor = getUsuarioLogado().getConsultor().getId();
		
		return dao.qtdFichasAvaliacaoMinterDinter(idConsultor,SucupiraUtil.getIdsObjetos(situacoesFicha), null);
	}
	
	public long getQtdFichasChancelaMinterDinter() throws DAOException {
		return dao.getQtdFichasAvaliacaoMinterDinterChancela(Arrays.asList(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE), 
					Arrays.asList(getAreaAvaliacao().getId()));
	}
	
	/**
	 * Verifica se existe ficha de avaliação
	 * 
	 * @return
     */
	public long getQtdFichasPrograma() {
		reset();
		if (isModuloConsultor() && getUsuarioLogado().consultor()) {
			List<AbstractFichaAvaliacao> listaFichasAvaliacao = new ArrayList<>();
			PaginacaoListagem paginacao = getPaginacao();
			paginacao.setQuantidadeRegistrosPagina(500000000);
			paginacao.setPaginaAtual(0);
			List<Long> idIes = new ArrayList<>();
			String nomePrograma = null;
			Long idModalidade = null;
			Long idPeriodo = null;
			Long idPrograma = null;
			Long idConsultor = getUsuarioLogado().getConsultor().getId();
			Long idEtapa = null;
			List<Long> idsSituacaoFicha = new ArrayList<>();
			List<Long> idsSituacaoAvaliacao = new ArrayList<>();
			Long idArea = getAreaAvaliacao().getId();
			idsSituacaoFicha.add(TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
			idsSituacaoFicha.add(TipoSituacaoFichaPreenchida.EM_USO);
			idsSituacaoFicha.add(TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE);
			idsSituacaoFicha.add(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
			listaFichasAvaliacao = getDao(FichaAvaliacaoProgramaDao.class).findGeral(idIes, nomePrograma, idModalidade,
					idPeriodo, idPrograma, idConsultor, idEtapa, idsSituacaoFicha, idsSituacaoAvaliacao, idArea, true,
					true, false, false, paginacao);
			return (long) listaFichasAvaliacao.size();
		} else if ((isModuloCoordenadorArea() && getUsuarioLogado().coordenadorArea())
				&& (ValidatorUtil.isNotEmpty(getUsuarioLogado().getConsultor().getAreasAvaliacao()))) {
			List<AbstractFichaAvaliacao> listaFichasAvaliacao = new ArrayList<>();
			List<PeriodoAvaliacao> item = getDao(PeriodoAvaliacaoDao.class)
					.findPeriodoByTipoAvalTipoEtapaSubEtapaVigente(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0,
							SubtipoEtapa.ANALISE);
			Long idPeriodo = null;
			idPeriodo = item != null ? item.get(0).getId() : 0;
			PaginacaoListagem paginacao = getPaginacao();
			paginacao.setQuantidadeRegistrosPagina(500000000);
			paginacao.setPaginaAtual(0);
			List<Long> idIes = new ArrayList<>();
			String nomePrograma = null;
			Long idModalidade = null;
			Long idPrograma = null;
			Long idConsultor = (long) 0;
			Long idEtapa = null;
			List<Long> idsSituacaoFicha = new ArrayList<>();
			List<Long> idsSituacaoAvaliacao = new ArrayList<>();
			Long idArea = getAreaAvaliacao().getId();
			idsSituacaoFicha.add(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);
			idsSituacaoAvaliacao.add(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
			listaFichasAvaliacao = getDao(FichaAvaliacaoProgramaDao.class).findGeral(idIes, nomePrograma, idModalidade,
					idPeriodo, idPrograma, idConsultor, idEtapa, idsSituacaoFicha, idsSituacaoAvaliacao, idArea, false,
					false, false, false, paginacao);
			return (long) listaFichasAvaliacao.size();
		} else {
			return 0;
		}

	}
	
	/**
	 * Verifica se ficha responsável pelo consultor
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public boolean existeFichaConsultor() throws DAOException{
		return getQtdFichasProposta() > 0 || getQtdFichasMinterDinter() > 0;
	}
	
	/**
	 * Responsável por realizar a consulta das fichas de avaliação de propostas de 
	 * novos cursos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean filtrosConsultaFichasAvaliacaoCursosNovos() throws DAOException{

		ListaMensagens lista = new ListaMensagens();
		
		if (checkNumeroProposta){
			ValidatorUtil.validateRequired(numeroProposta, "Número da Proposta", lista);
			ValidatorUtil.validateRequired(anoProposta, "Ano da Proposta", lista);
			numPropostaConsulta = numeroProposta;
			anoPropostaConsulta = anoProposta;
		}

		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIesConsulta.add(ies.getId());
		} else if (exibirIesCombo) {
			idIesConsulta.addAll(SucupiraUtil.getIdsObjetos(listaIes));
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nomeProgramaConsulta = programa.getNome();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidadeConsulta = modalidade.getId();
		}
		
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idsAreaConsulta.add(areaAvaliacao.getId());
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
			idTipoConsulta = tipo.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodoConsulta = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapaConsulta = etapa.getId();
		}
		
		if(checkSituacaoFicha){
			ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", lista);
						
			naoPreenchidasConsulta = (situacaoFicha.getId() == TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
			idsSituacaoFichaConsulta.add(situacaoFicha.getId());
		} else{
			if (situacoesFicha.isEmpty())
				iniciarSituacaoFicha();
			
			idsSituacaoFichaConsulta.addAll(SucupiraUtil.getIdsObjetos(situacoesFicha));
			naoPreenchidasConsulta = true;
		}
		
		if(desconsiderarSituacoesFicha)
			idsSituacaoFichaConsulta.clear();
		
		if (considerarSituacaoProposta){		
			if(getSituacaoProposta() == null || getSituacaoProposta().size() == 0)
				idsSituacaoAvaliacaoConsulta.addAll(situacoesAvaliacaoConsulta);
			else 
				idsSituacaoAvaliacaoConsulta.addAll(getSituacaoProposta());
		}

		setTrazerNaoPreenchidas(chancelar ? Boolean.FALSE : isTrazerNaoPreenchidas());
		
		if(isModuloConsultor()){
			idConsultorConsulta = getUsuarioLogado().getConsultor().getId();
		} else if(isModuloCoordenadorArea() && !checkArea)
			idsAreaConsulta.addAll(SucupiraUtil.getIdsObjetos(getUsuarioLogado().getCoordenadorArea().getAreas()));
		
		if (disponivel != null && disponivel)
			considerarPeriodoClientelaConsulta = false;
			
		if(isModuloGestaoCursosNovos())
			considerarPeriodoClientelaConsulta = false;
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
		
	}
	
	/**
	 * Responsável por realizar a consultar das fichas de avaliação de programas
	 * 
	 * @return
	 */
	private boolean filtrosConsultaFichasAvaliacaoProgramas(){
		
		ListaMensagens lista = new ListaMensagens();
				
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIesConsulta.add(ies.getId());
		} else if (exibirIesCombo) {
			idIesConsulta.addAll(SucupiraUtil.getIdsObjetos(listaIes));
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nomeProgramaConsulta = programa.getNome();
		}
		
		if(checkPrograma && programa != null && programa.getId() > 0){
			idProgramaConsulta = programa.getId();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidadeConsulta = modalidade.getId();
		}
		
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idAreaConsulta = areaAvaliacao.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodoConsulta = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapaConsulta = etapa.getId();
		}
		
		if(checkSituacaoFicha){
			ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", lista);
			idsSituacaoFichaConsulta.add(situacaoFicha.getId());
			if (situacaoFicha.isNaoPreenchida())
				naoPreenchidasConsulta = true;
		} else {
			idsSituacaoFichaConsulta.addAll(SucupiraUtil.getIdsObjetos(situacoesFicha));
			if (!(getModuloAtual() == Modulo.PORTAL_PRO_REITOR && getUsuarioLogado().proReitor()))
				naoPreenchidasConsulta = true;
		}
		
		if (considerarSituacaoProposta){
			if(ValidatorUtil.isNotEmpty(getSituacao()))
				idsSituacaoAvaliacaoConsulta.add(getSituacao());
		}
		if (considerarSituacaoProposta){		
			if(getSituacao() == 0)
				idsSituacaoAvaliacaoConsulta.addAll(situacoesAvaliacaoConsulta);
			else 
				idsSituacaoAvaliacaoConsulta.add(getSituacao());
		}
		
		if(isModuloConsultor()){
			idConsultorConsulta = getUsuarioLogado().getConsultor().getId();
			considerarPeriodoClientelaConsulta = true;
		}
		
		if(isModuloProReitor())
			proReitor = true;
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}

		return true;
	}
	
	/**
	 * Responsável por realizar a consultar das fichas de avaliação de minter/dinter
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean filtrosConsultaFichasAvaliacaoMinterDinter() throws DAOException{
		
		ListaMensagens lista = new ListaMensagens();
		
		if (checkNumeroProposta){
			ValidatorUtil.validateRequired(numeroProposta, "Número da Proposta", lista);
			ValidatorUtil.validateRequired(this.anoProposta, "Ano da Proposta", lista);
			numPropostaConsulta = numeroProposta;
			anoPropostaConsulta = anoProposta;
		}
				
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIesConsulta.add(ies.getId());
		} else if (exibirIesCombo) {
			idIesConsulta.addAll(SucupiraUtil.getIdsObjetos(listaIes));
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa.getNome(), "Programa", lista);
			nomeProgramaConsulta = programa.getNome();
		}
		
		if(checkPrograma && programa != null && programa.getId() > 0){
			idProgramaConsulta = programa.getId();
		}
		
		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidadeConsulta = modalidade.getId();
		}
		
		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idAreaConsulta = areaAvaliacao.getId();
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Avaliação", lista);
			idTipoConsulta = tipo.getId();
		}
		
		if(checkPeriodo){
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodoConsulta = periodo.getId();
		}
		
		if(checkEtapa){
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapaConsulta = etapa.getId();
		}
		
		if(checkSituacaoFicha){
			ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação da Ficha", lista);
						
			naoPreenchidasConsulta = (situacaoFicha.getId() == TipoSituacaoFichaPreenchida.NAO_PREENCHIDA);
			
			idsSituacaoFichaConsulta.add(situacaoFicha.getId());
		} else{
			if (situacoesFicha.isEmpty())
				iniciarSituacaoFicha();
			
			idsSituacaoFichaConsulta.addAll(SucupiraUtil.getIdsObjetos(situacoesFicha));
			naoPreenchidasConsulta = true;
		}
		
		if(desconsiderarSituacoesFicha)
			idsSituacaoFichaConsulta.clear();
		
		if (considerarSituacaoProposta) {
			if(getSituacaoProposta() == null || getSituacaoProposta().size() == 0){
				idsSituacaoAvaliacaoConsulta.addAll(situacoesAvaliacaoConsulta);
			}else{
				idsSituacaoAvaliacaoConsulta.addAll(getSituacaoProposta());
			}
		}
		
		setTrazerNaoPreenchidas(chancelar ? Boolean.FALSE : isTrazerNaoPreenchidas());
		
		if(isModuloConsultor()){
			idConsultorConsulta = getUsuarioLogado().getConsultor().getId();
			
			if(consultador instanceof PreenchimentoFichaAvaliacaoMBean && isAvaliacaoMinterDinter()) {
				idsSituacaoAvaliacaoConsulta.add(TipoSituacaoProjeto.EM_DILIGENCIA_DOCUMENTAL);
				idsSituacaoAvaliacaoConsulta.add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA);
				idsSituacaoAvaliacaoConsulta.add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA);
				idsSituacaoAvaliacaoConsulta.add(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_RETORNADA);
				idsSituacaoAvaliacaoConsulta.add(TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO);
			}
				
		}
		
		if (disponivel != null && disponivel)
			considerarPeriodoClientelaConsulta = false;
		
		if(isModuloGestaoMinterDinter() || checkPeriodoClientela)
			considerarPeriodoClientelaConsulta = false;
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;		
	}
	
	/**
	 * Recupera a situação em que a proposta se encontra
	 * 
	 * @return
	 */
	private List<Long> getSituacaoProposta(){
		List<Long> situacaoProposta = new ArrayList<>();
		
		if(!isModuloGestaoCursosNovos() && !isModuloGestaoMinterDinter() && !isModuloAvaliacaoPrograma() && !isPortalGestorCapes()){
			if (!exibirSituacao){
				if(isHomologarCtc())
					situacaoProposta.add(TipoSituacaoProposta.PENDENTE_ANALISE_CTC);
				else
					situacaoProposta.add(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO_APOS_DILIGENCIA);
					situacaoProposta.add(TipoSituacaoProposta.PENDENTE_ANALISE_MERITO);
			} else {
				if (situacao != 0)
					situacaoProposta.add(situacao);
			}
		}else{
			if (situacao != 0)
				situacaoProposta.add(situacao);
		}
		
		return situacaoProposta;
	}
	
	/**
	 * Verifica se alguma ficha foi selecionada para ficar dispoível
	 * 
	 * @return
	 */
	public boolean isPossuiDisponivel(){
		
		if(fichasAvaliacao != null && !fichasAvaliacao.isEmpty()){
			for(AbstractFichaAvaliacao af : fichasAvaliacao){
				if(af.getPreenchimentoFicha().isSelecionado())
					return true;
			}
		}
		
		return false;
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
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		if(getUsuarioLogado().consultor() && isModuloConsultor()){			
			if(tipo.getId() == TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS){
				
				if(situacoesAvaliacaoConsulta.isEmpty())
					situacoesAvaliacaoConsulta.addAll(getSituacaoProposta());
				
				List<AreaAvaliacao> areasCombo = getDao(FichaAvaliacaoDao.class).areasAvaliacaoConsultorPropostaCursosNovosCombo(ies.getId(), programa.getNome(),modalidade.getId() , areaAvaliacao.getId(), 
						tipo.getId(), periodo.getId(), etapa.getId(), idPessoaCoord, disponivel, publicados, SucupiraUtil.getIdsObjetos(situacoesFicha), situacoesAvaliacaoConsulta ,  
						getUsuarioLogado().getConsultor().getEventosSAE(), trazerNaoPreenchidas, considerarPeriodo, getUsuarioLogado().getConsultor().getAreasAvaliacao() , 
						numeroProposta, anoProposta);											
				return toSelectItens(areasCombo, "id", "nome");
				
			} else if(tipo.getId() == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER){
				
				List<AreaAvaliacao> areasCombo = getDao(FichaAvaliacaoDao.class).areasAvaliacaoConsultorMinterDinterCombo(ies.getId(), programa.getNome(), areaAvaliacao.getId(), tipo.getId(),
						periodo.getId(), etapa.getId(), disponivel, publicados, SucupiraUtil.getIdsObjetos(situacoesFicha), situacoesAvaliacaoConsulta, getModuloAtual(), getUsuarioLogado().getConsultor().getEventosSAE(),
						trazerNaoPreenchidas, considerarPeriodo, getUsuarioLogado().getConsultor().getAreasAvaliacao(), numeroProposta, anoProposta, programa.getId());											
				return toSelectItens(areasCombo, "id", "nome");
				
			} else if(tipo.getId() == TipoAvaliacao.AVALIACAO_DE_PROGRAMAS){
				return toSelectItens(getUsuarioLogado().getConsultor().getAreasAvaliacao(), "id", "nome");
			} 
		}
						
		if(getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea())
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		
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
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(getTipo().getId(), 0, SubtipoEtapa.ANALISE), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(getTipo().getId(), SubtipoEtapa.ANALISE, 0), "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Responsável por recuperar as situações das fichas preenchidas dependendo do módulo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSituacoesFichas() throws DAOException{		 
		if (ValidatorUtil.isNotEmpty(situacoesFicha))
			return toSelectItens(situacoesFicha, "id", "descricao");
		 //return toSelectItens(getDao(TipoSituacaoFichaPreenchidaDao.class).findTipoSituacaoByModulo(isModuloGestaoCursosNovos() || isModuloGestaoMinterDinter()), "id", "descricao");
		return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaPreenchida.class,"descricao","ASC"), "id", "descricao");
	}
	
	public Collection<SelectItem> getComboIes() throws DAOException{		 
		 return toSelectItens(listaIes, "id", "nmPessoa");
	}
	
	/**
	 * Responsável por popular a lista com os valores referentes aos tipos de situação 
	 * de fichas
	 * @throws DAOException 
	 */
	public void iniciarSituacaoFicha() throws DAOException{
		situacoesFicha.clear();
		
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.NAO_PREENCHIDA,TipoSituacaoFichaPreenchida.NAO_PREENCHIDA_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.EM_USO,TipoSituacaoFichaPreenchida.EM_USO_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE,TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE,TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE_DESC));
		
		if(isModuloGestaoCursosNovos() || isModuloGestaoMinterDinter() || isModuloAvaliacaoPrograma() || isPortalGestorCapes()){
			situacoesFicha.clear();
			situacoesFicha.addAll(getGenericDao().findAll(TipoSituacaoFichaPreenchida.class,"id","ASC"));
		}
		
		if(isEstorno() && isAvaliacaoMinterDinter()) {
			situacoesFicha.clear();
			situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO,TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
		}
	}
	
	/**
	 * Responsável por popular a lista com valores referentes aos tipos de situação 
	 * de fichas avaliadas
	 */
	public void setSituacaoFichaAvaliadas(){
		situacoesFicha.clear();
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO,TipoSituacaoFichaPreenchida.CHANCELADA_AVALIACAO_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO, TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO_DESC));
		situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA,TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA_DESC));
		if(isAvaliacaoCursosNovos() || isAvaliacaoProgramas())
			situacoesFicha.add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC, TipoSituacaoFichaPreenchida.HOMOLOGADA_CTC_DESC));
	}
	
	/**
	 * Responsável por popular a lista com valores referentes aos tipos de situação
	 * de propostas avaliadas
	 */
	public void setSituacaoPropostaAvaliadas(){
		situacoesAvaliacaoConsulta.clear();
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.ANALISADA_AREA_AVALIACAO);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.ANALISADA_CTC);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.EM_DILIGENCIA);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.ANALISADA_MUDANCA_AREA_AVALIACAO);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.EM_DILIGENCIA_A_AREA);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.ANALISADA_COORDENACAO_AREA_REAVALIACAO_CTC);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
		situacoesAvaliacaoConsulta.add(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO);
	}
	
	/**
	 * Método que direciona para a próxima página da consulta paginada
	 * 
	 * @return
	 */
	public String nextPage() throws Exception{
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		return null;
	}

	/**
	 * Método que direciona para a página anterior da consulta paginada
	 * 
	 * @return
	 */
	public String previousPage() throws Exception{
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		return null;
	}

	/**
	 * Método que direciona para a primeira página da consulta paginada
	 * 
	 * @return
	 */
	public String firstPage() throws Exception{
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		return null;
	}

	/**
	 * Método que direciona para a última página da consulta paginada
	 * 
	 * @return
	 */
	public String lastPage() throws Exception{
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		return null;
	}

	/**
	 * Método que atualiza a listagem no momento em que o usuário 
	 * seleciona a página no combobox
	 * 
	 * @return
	 * @throws Exception
	 */
	public String mudarPagina() throws Exception{
		
		fichasAvaliacao = new ArrayList<AbstractFichaAvaliacao>();
		return super.mudarPagina();
	}
	
	public boolean isExibirRecibo() {
		return isAvaliacaoPrograma() && isConsultaReconsideracao()
				&& isModuloProReitor() && consultador instanceof HomologarReconsideracaoAvaliacaoProgramaMBean
					&& isListagemHomologacaoReconsideracao();
	}
	
	public boolean isPermiteGerarRecibo(long idTipoSituacao){
		return isAvaliacaoPrograma() && idTipoSituacao != TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA;
	}
	
	public void gerarReciboHomologacao(AbstractFichaAvaliacao ficha) throws Exception {
		((HomologarReconsideracaoAvaliacaoProgramaMBean) this.consultador).gerarReciboComprovateHomolgacao((FichaAvaliacaoPrograma) ficha, false);
	}
	
	public TipoSituacaoFichaPreenchida getSituacaoFicha() {
		return situacaoFicha;
	}

	public void setSituacaoFicha(TipoSituacaoFichaPreenchida situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}
	
	/**
	 * Responsável por recuperar a situação que se encontra a avaliação
	 *  
	 * @return
	 */
	public Collection<SelectItem> getSituacoes(){
		return situacoesAvaliacao;
	}
	
	/**
	 * Responsável em verificar se é um curso novo em avaliação
	 * 
	 */
	public boolean isAvaliacaoCursosNovos(){
		return obj instanceof FichaAvaliacaoProposta;
	}
	
	/**
	 * Verifica se é um prograna em avaliação
	 * 
	 * @return
	 */
	public boolean isAvaliacaoProgramas(){
		return obj instanceof FichaAvaliacaoPrograma;
	}
	
	/**
	 * Veerifica se é uma proposta Minter/Dinter em ficha de avaliação
	 * 
	 */
	public boolean isAvaliacaoMinterDinter(){
		return obj instanceof FichaAvaliacaoMinterDinter;
	}
	
	public boolean isFichaEmDiligenciaDocumental(AbstractFichaAvaliacao abstractFicha) {
		if(isAvaliacaoMinterDinter()) {
			return ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getSituacao().getTipo().isEmDiligenciaDocumental()
						|| ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria()
						|| ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getSituacao().getTipo().isDiligenciaDocumentalHomologadaProReitoria()
						|| ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getSituacao().getTipo().isDiligenciaDocumentalRetornada()
						|| ((FichaAvaliacaoMinterDinter) abstractFicha).getProposta().getSituacao().getTipo().isPrazoRespostaDiligenciaDocumentalExpirado();
		}
		
		return false;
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

	public String getFichaAvaliacao() {
		return fichaAvaliacao;
	}

	public void setFichaAvaliacao(String fichaAvaliacao) {
		this.fichaAvaliacao = fichaAvaliacao;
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

	public ConsultadorPreenchimentoFicha getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorPreenchimentoFicha consultador) {
		this.consultador = consultador;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public List<TipoSituacaoFichaPreenchida> getSituacoesFicha() {
		return situacoesFicha;
	}

	public void setSituacoesFicha(List<TipoSituacaoFichaPreenchida> situacoes) {
		this.situacoesFicha = situacoes;
	}

	public boolean isChancelar() {
		return chancelar;
	}

	public void setChancelar(boolean chancelar) {
		this.chancelar = chancelar;
	}

	public boolean isHomologarCtc() {
		return homologarCtc;
	}

	public void setHomologarCtc(boolean homologarCtc) {
		this.homologarCtc = homologarCtc;
	}

	public String getDescricaoBotaoSelecionar() {
		return descricaoBotaoSelecionar;
	}

	public void setDescricaoBotaoSelecionar(String descricaoBotaoSelecionar) {
		this.descricaoBotaoSelecionar = descricaoBotaoSelecionar;
	}

	public boolean isDiligencia() {
		return diligencia;
	}

	public void setDiligencia(boolean diligencia) {
		this.diligencia = diligencia;
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}

	public List<SelectItem> getSituacoesAvaliacao() {
		return situacoesAvaliacao;
	}

	public void setSituacoesAvaliacao(List<SelectItem> situacoesAvaliacao) {
		this.situacoesAvaliacao = situacoesAvaliacao;
	}

	public boolean isExibirSituacao() {
		return exibirSituacao;
	}

	public void setExibirSituacao(boolean exibirSituacao) {
		this.exibirSituacao = exibirSituacao;
	}

	public boolean isDisabledTipo() {
		return disabledTipo;
	}

	public void setDisabledTipo(boolean disabledTipo) {
		this.disabledTipo = disabledTipo;
	}

	public boolean isTrazerNaoPreenchidas() {
		return trazerNaoPreenchidas;
	}

	public void setTrazerNaoPreenchidas(boolean trazerNaoPreenchidas) {
		this.trazerNaoPreenchidas = trazerNaoPreenchidas;
	}

	public boolean isDisabledArea() {
		return disabledArea;
	}

	public void setDisabledArea(boolean disabledArea) {
		this.disabledArea = disabledArea;
	}

	public boolean isBloqueioSelecionar() {
		return bloqueioSelecionar;
	}

	public void setBloqueioSelecionar(boolean bloqueioSelecionar) {
		this.bloqueioSelecionar = bloqueioSelecionar;
	}

	public boolean isPublicarResultado() {
		return publicarResultado;
	}

	public void setPublicarResultado(boolean publicarResultado) {
		this.publicarResultado = publicarResultado;
	}

	public Long getIdPessoaCoord() {
		return idPessoaCoord;
	}

	public void setIdPessoaCoord(Long idPessoaCoord) {
		this.idPessoaCoord = idPessoaCoord;
	}

	public Boolean getDisponivel() {
		return disponivel;
	}

	public void setDisponivel(Boolean disponivel) {
		this.disponivel = disponivel;
	}

	public boolean getResultadoMinterDinter() {
		return resultadoMinterDinter;
	}

	public void setResultadoMinterDinter(boolean resultadoMinterDinter) {
		this.resultadoMinterDinter = resultadoMinterDinter;
	}

	public Boolean getPublicados() {
		return publicados;
	}

	public void setPublicados(Boolean publicados) {
		this.publicados = publicados;
	}

	public boolean getExibirDiligenciaListagem(){
		return (getModuloObjAtual().isPortalConsultor() && isAvaliacaoCursosNovos());
	}
	public boolean isEstorno() {
		return estorno;
	}

	public void setEstorno(boolean estorno) {
		this.estorno = estorno;
	}

	public List<Long> getSituacoesAvaliacaoConsulta() {
		return situacoesAvaliacaoConsulta;
	}

	public void setSituacoesAvaliacaoConsulta(List<Long> situacoesAvaliacaoConsulta) {
		this.situacoesAvaliacaoConsulta = situacoesAvaliacaoConsulta;
	}

	public boolean isParecerAdicionalFicha() {
		return parecerAdicionalFicha;
	}

	public void setParecerAdicionalFicha(boolean parecerAdicionalFicha) {
		this.parecerAdicionalFicha = parecerAdicionalFicha;
	}
	

	public boolean isReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(boolean reconsideracao) {
		this.reconsideracao = reconsideracao;
	}

	public boolean isDesconsiderarSituacoesFicha() {
		return desconsiderarSituacoesFicha;
	}

	public void setDesconsiderarSituacoesFicha(boolean desconsiderarSituacoesFicha) {
		this.desconsiderarSituacoesFicha = desconsiderarSituacoesFicha;
	}

	public boolean isBloquearSituacaoFicha() {
		return bloquearSituacaoFicha;
	}

	public void setBloquearSituacaoFicha(boolean bloquearSituacaoFicha) {
		this.bloquearSituacaoFicha = bloquearSituacaoFicha;
	}

	public boolean isCheckNumeroProposta() {
		return checkNumeroProposta;
	}

	public void setCheckNumeroProposta(boolean checkNumeroProposta) {
		this.checkNumeroProposta = checkNumeroProposta;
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

	public boolean isExibirHistoricoFicha() {
		return exibirHistoricoFicha;
	}

	public void setExibirHistoricoFicha(boolean exibirHistoricoFicha) {
		this.exibirHistoricoFicha = exibirHistoricoFicha;
	}

	public boolean isCheckPeriodoClientela() {
		return checkPeriodoClientela;
	}

	public void setCheckPeriodoClientela(boolean checkPeriodoClientela) {
		this.checkPeriodoClientela = checkPeriodoClientela;
	}

	public boolean isExibirSituacaoFicha() {
		return exibirSituacaoFicha;
	}

	public void setExibirSituacaoFicha(boolean exibirSituacaoFicha) {
		this.exibirSituacaoFicha = exibirSituacaoFicha;
	}

	public boolean isConsiderarPeriodo() {
		return considerarPeriodo;
	}

	public void setConsiderarPeriodo(boolean considerarPeriodo) {
		this.considerarPeriodo = considerarPeriodo;
	}
	
	public boolean isListarAvaliadas() {
		return listarAvaliadas;
	}

	public void setListarAvaliadas(boolean listarAvaliadas) {
		this.listarAvaliadas = listarAvaliadas;
	}

	public String getTitulo() {
		
		if(isEstorno())
			return "Realizar Estorno";
		else if(isReconsideracao()){
			return "Reconsideração";
		}
		else return "Visualização do Preenchimento da Ficha de Avaliação";
	}

	public boolean isExibirBtnVoltar() {
		return exibirBtnVoltar;
	}

	public void setExibirBtnVoltar(boolean exibirBtnVoltar) {
		this.exibirBtnVoltar = exibirBtnVoltar;
	}

	public boolean isExibirIesCombo() {
		return exibirIesCombo;
	}

	public void setExibirIesCombo(boolean exibirIesCombo) {
		this.exibirIesCombo = exibirIesCombo;
	}

	public boolean isDisableIes() {
		return disableIes;
	}

	public void setDisableIes(boolean disableIes) {
		this.disableIes = disableIes;
	}

	public List<InstituicaoEnsino> getListaIes() {
		return listaIes;
	}

	public void setListaIes(List<InstituicaoEnsino> listaIes) {
		this.listaIes = listaIes;
	}

	public boolean isConsiderarSituacaoProposta() {
		return considerarSituacaoProposta;
	}

	public void setConsiderarSituacaoProposta(boolean considerarSituacaoProposta) {
		this.considerarSituacaoProposta = considerarSituacaoProposta;
	}

	public boolean isExibirModalidade() {
		return exibirModalidade;
	}

	public void setExibirModalidade(boolean exibirModalidade) {
		this.exibirModalidade = exibirModalidade;
	}

	public boolean isDisableCheckPeriodo() {
		return disableCheckPeriodo;
	}

	public void setDisableCheckPeriodo(boolean disableCheckPeriodo) {
		this.disableCheckPeriodo = disableCheckPeriodo;
	}

	public boolean isDisableCheckArea() {
		return disableCheckArea;
	}

	public void setDisableCheckArea(boolean disableCheckArea) {
		this.disableCheckArea = disableCheckArea;
	}

	public boolean isExisteReconsideracao() {
		return existeReconsideracao;
	}

	public void setExisteReconsideracao(boolean existeReconsideracao) {
		this.existeReconsideracao = existeReconsideracao;
	}

	public boolean isDesabilitarJustificativa() {
		return desabilitarJustificativa;
	}

	public void setDesabilitarJustificativa(boolean desabilitarJustificativa) {
		this.desabilitarJustificativa = desabilitarJustificativa;
	}

	public boolean isDisableSituacao() {
		return disableSituacao;
	}

	public void setDisableSituacao(boolean disableSituacao) {
		this.disableSituacao = disableSituacao;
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

	public boolean isTrazerFichaEmUsoPeloCtc() {
		return trazerFichaEmUsoPeloCtc;
	}

	public void setTrazerFichaEmUsoPeloCtc(boolean trazerFichaEmUsoPeloCtc) {
		this.trazerFichaEmUsoPeloCtc = trazerFichaEmUsoPeloCtc;
	}
	
	public boolean isDesabilitarDataPublicacao() {
		return isAvaliacaoMinterDinter();
	}

	public boolean isListagemHomologacaoReconsideracao() {
		return listagemHomologacaoReconsideracao;
	}

	public void setListagemHomologacaoReconsideracao(boolean listagemHomologacaoReconsideracao) {
		this.listagemHomologacaoReconsideracao = listagemHomologacaoReconsideracao;
	}

}