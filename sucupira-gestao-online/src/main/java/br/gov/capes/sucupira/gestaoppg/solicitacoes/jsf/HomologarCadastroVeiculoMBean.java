package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dao.facade.FacadeFabricaDao;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.comum.ppg_pcn.adapter.dominio.PropostaProgramaAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.IdentificadorVeiculoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.TipoIdentificadorVeiculoPublicacaoAdapter;
import br.gov.capes.comum.ppg_qualis.adapter.dominio.VeiculoPublicacaoAdapter;
import br.gov.capes.corporativo.dao.InstituicaoEnsinoDao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.IdentificadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.InteressadoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.HistoricoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.InteressadoSolicitacaoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCadastroVeiculoDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.negocio.ProcessadorSolicitacaoCadastroVeiculo;
import br.gov.capes.sucupira.webservice.ServicoPeriodicos;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Responsável por realizar a homologação da solicitação de início de funcionamento de curso
 * 
 * @author Bernardo Souza
 *
 */
@Named
@SessionScoped
public class HomologarCadastroVeiculoMBean extends SucupiraMBean<SolicitacaoCoordenador> implements ConsultadorSolicitacaoCoordenador{
	
	private static final String TRANSACAO_DAV = "gestaoppg.homologacoes.veiculo";

	private final static String HOMOLOGACAO = "/portais/coord_programa/veiculo/formHomologar";
	
	private final static String COMPROVANTE = "/portais/coord_programa/veiculo/comprovanteHomologacao";
	
	private final static String CONSULTA_PUBLICO = "/portais/coord_programa/veiculo/consultaSolicitacoesVeiculoPublico";
	
	private final static int OPERACAO_HOMOLOGAR = 1;
	
	private final static int OPERACAO_RECUSAR = 2;
	
	private final static int OPERACAO_RETORNAR = 3;
	
	/** Indica a alteração de dados de solicitação de funcionamento de curso */
	private boolean alterarDadosSolicitacao;
	
	/** Indica a exibição de dados do veículo */
	private boolean mostrarDadosVeiculoPublicado;
	
	/** Representa a solicitação de cadastro de veículo */
	private SolicitacaoCadastroVeiculo solicitacaoAlteracao;
	
	/** Títulos já cadastrados com determinado ISSN */
	private List<String> titulosSugeridos; 
	
	/** Título sugerido a ser usado */
	private String tituloSugerido;
	
	/** Responsável pelas consultas de solicitação do coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	@Inject
	private HistoricoSolicitacaoDao historicoSolicitacaoDao;
	
	/** Responsável pelas consultas de solicitação de cadastro de veículo */
	@Inject
	private SolicitacaoCadastroVeiculoDao solVeiculoDao;
	
	/** Responsável pelas validações de regra de solicitação de cadastro de veículo */
	@Inject 
	private ProcessadorSolicitacaoCadastroVeiculo processador;
	
	/** Representa a validação de CPF/Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável por um consulta geral das solicitações de coordenador */
	@Inject
	private ConsultadorSolicitacaoMBean consultador;

	/** Componente de paginação */
	@Inject
	private ControladorPaginacaoListagem componentePaginacao;

	/** Indica se será usado o título sugerido pelo ISSN Register ou não */
	private boolean usarTituloSugerido;

	/**
	 * Indica se o campo de consulta para a Instituição de ensino será desabilitado
	 */
	private boolean disabledIes;

	/** Indica se as consultas serão com as solicitações vindas do portal público */
	private boolean publico;

	/** Indica as instituição de ensino associadas ao pro-reitor */
	private List<InstituicaoEnsino> instituicoesEnsino;

	private boolean botaoVisualizar;
	
	// Variáveis para a consulta de solicitações vindas do portal público, quando nao usa o consultador
	/** Indica quais filtros serão usados na consulta de solicitações vindas do portal público */
	private boolean checkNumAno, checkNumAnoProp, checkIes, checkPrograma, checkPeriodo, checkModalidade, checkSituacao;
	
	/** Boolean que indica se o filtro de título periódico estará habilitado */
	private boolean checkTituloPeriodico;
	/** Boolean que indica se o filtro de identificador de periódico estará habilitado */
	private boolean checkIdentificadorPeriodico;
	/** Atributo que indica o título do periódico */
	private String tituloPeriodico = null;
	/** Atributo que indica o identificador do periódico */
	private String identificadorPeriodico = null;
	
	/** Filtro de número da solicitação */ 
	private long numeroConsulta;
	
	/** Filtro do ano da solicitação */
	private int anoConsulta;
	
	/** Filtro de número da proposta */
	private long numeroPropConsulta;
	
	/** Filtro do ano da solicitação */
	private int anoPropConsulta;
	
	/** Filtro da Ies */
	private InstituicaoEnsino ies;
	
	/** Filtro do nome do programa */
	private String nomeProgramaConsulta;
	
	/** Filtro do periodo da solicitação */
	private Date dataInicio, dataFim;
	
	/** Filtro da modalidade */
	private Long modalidade;
	
	/** Indica se esta em homologar */
	private boolean homologar;
	
	/** Filtro da consulta */
	private int situacaoConsulta;

	private List<InstituicaoEnsino> listaIdIes = null;

	private long numero;
	private int ano;
	private long numeroProp;
	private int anoProp;
	private long idIes;
	private String nmProg;
	private Date dataI;
	private Date dataF;
	private long idModalidade;
	private String nmPeriodico;
	List<Integer> idsSituacao;
	private String identPeriodico;
	List<Map<String, Object>> solicitacoesPublico;
	
	/**
	 * Construtor padrão
	 */
	public HomologarCadastroVeiculoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SolicitacaoCoordenador();
		solicitacaoAlteracao = new SolicitacaoCadastroVeiculo();
		alterarDadosSolicitacao = false;
		nmProg = null;
		titulosSugeridos = new ArrayList<String>();
		instituicoesEnsino = new ArrayList<InstituicaoEnsino>();
		tituloSugerido = "";
		usarTituloSugerido = false;
		publico = false;
		solicitacoesPublico = new ArrayList<Map<String, Object>>();
		botaoVisualizar = false;
		componentePaginacao = new ControladorPaginacaoListagem(new PaginacaoListagem(1));
	}
	
	/**
	 * Retorna a quantidade de solicitações pendentes de homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesPendentes() {
		return dao.qtdSolicitacoesCadastroVeiculoPendentesHomologacaoCapes(false);
	}
	
	/**
	 * Retorna a quantidade de solicitações vindas do portal público pendentes de homomologação pela CAPES
	 * 
	 * @return
	 */
	public long getHomologacoesPendentesPublico() {
		return dao.qtdSolicitacoesCadastroVeiculoPendentesHomologacaoCapes(true);
	}
	
	/**
	 * Realiza a consulta solicitação de cadastro
	 */
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO_DAV, "gestaoppg_homologacoes_veiculo_listar");
		
		reset();
		
		Boolean retorn = getParameterBoolean("retorno");
		obj.setTipo(TipoSolicitacao.CADASTRO_VEICULO);
		
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setListaStatus(getSituacoesCadastroVeiculo());
		consultador.verificaHomologacao();
		
		if(retorn!=null){
			consultador.setRetorno(retorn);
		}
		if(consultador.isHomologacao()){
			consultador.setRenderedSituacao(false);
			consultador.setCheckSituacao(true);
		}
		
		if(consultador.isHomologacao()){
			consultador.setSituacao(StatusSolicitacao.AUTORIZADA);
		}
		
		consultador.setCheckTipo(true);
		consultador.setTipo(obj.getTipo().getId());
		consultador.setDisabledTipo(true);
		
		if(consultador.isHomologacao())
			return consultador.consultar();
		else
			return consultador.redirectConsulta();
	}
	
	/**
	 * Realiza a consulta de solicitação de cadastro de veículo vindo do portal público
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsultaPublico() throws Exception{
		checkTransacao(TRANSACAO_DAV, "gestaoppg_homologacoes_veiculo_listar");
		Boolean homolog = getParameterBoolean("homologar");
		
		reset();
		consultador.reset();
		
		Boolean retorn = getParameterBoolean("retorno");
		
		if(retorn!=null)
			consultador.setRetorno(retorn);
		
		consultador.setListaStatus(getSituacoesCadastroVeiculo());
		consultador.setHomologacao(homolog != null && homolog);
		publico = true;
		checkNumAno = false;
		checkNumAnoProp = false;
		checkIes = false;
		checkPrograma = false;
		checkPeriodo = false;
		checkModalidade = false;
		checkSituacao = false;
		checkTituloPeriodico = false;
		checkIdentificadorPeriodico = false;
		numeroConsulta = 0;
		anoConsulta = CalendarUtil.getAnoAtual();
		numeroPropConsulta = 0;
		anoPropConsulta = CalendarUtil.getAnoAtual();
		ies = new InstituicaoEnsino();
		nomeProgramaConsulta = "";
		situacaoConsulta = 0;
		dataInicio = null;
		dataFim = null;
		modalidade = new Long(0);
		
		tituloPeriodico = null;
		identificadorPeriodico = null;
		
		obj.setTipo(TipoSolicitacao.CADASTRO_VEICULO);

		if (consultador.isHomologacao())
			return consultarSolicitacoesPublicas();
		else
			return CONSULTA_PUBLICO;
	}
	
	public String consultarSolicitacoesPublicas() throws Exception {
		checkTransacao(TRANSACAO_DAV, "gestaoppg_homologacoes_veiculo_listar");
		
		ListaMensagens lista = new ListaMensagens();
		
		numero = 0;
		ano = 0;
		numeroProp = 0;
		anoProp = 0;
		idIes = 0;
		nmProg = "";
		dataI = null;
		dataF = null;
		idModalidade = 0;
		idsSituacao = new ArrayList<Integer>();
		nmPeriodico = null;
		identPeriodico = null;
		listaIdIes = new ArrayList<InstituicaoEnsino>();
		
		
		if(checkNumAno) {
			if (ValidatorUtil.isEmpty(numeroConsulta) && ValidatorUtil.isEmpty(anoConsulta))
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número/Ano da Solicitação");
			else {
				if(ValidatorUtil.isNotEmpty(numeroConsulta))
					numero = numeroConsulta;
				if(ValidatorUtil.isNotEmpty(anoConsulta))
					ano = anoConsulta;
			}
		}
		
		if(checkNumAnoProp) {
			if(ValidatorUtil.isEmpty(numeroPropConsulta) && ValidatorUtil.isEmpty(anoPropConsulta))
				lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número/Ano da Solicitação");
			else {
				if(ValidatorUtil.isNotEmpty(numeroPropConsulta))
					numeroProp = numeroPropConsulta;
				if(ValidatorUtil.isNotEmpty(anoPropConsulta))
					anoProp = anoPropConsulta;
			}
		}
		
		if (checkIes) {
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		} else {
			listaIdIes.addAll(instituicoesEnsino);
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(nomeProgramaConsulta, "Programa", lista);
			nmProg = nomeProgramaConsulta;
		}
		
		if(checkTituloPeriodico){
			ValidatorUtil.validateRequiredFiltroBusca(tituloPeriodico, "Título do periódico", lista);
			nmPeriodico = tituloPeriodico;
		}
		if(checkIdentificadorPeriodico){
			ValidatorUtil.validateRequiredFiltroBusca(identificadorPeriodico, "Identificador do periódico", lista);
			identPeriodico = identificadorPeriodico;
		}
		
		
		boolean checkData = true;
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		sdf.setLenient(false);
		Date inicio = null;
		
		try {
			inicio = sdf.parse("02/01/1900");
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		if(dataInicio != null && dataInicio.before(inicio)){
			checkData = false;
			dataInicio = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
		}
		
		if(dataFim != null && dataFim.before(inicio)){
			checkData = false;
			dataFim = null;
			lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
		}
		
		if(checkPeriodo && checkData){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período da Solicitação", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Período da Solicitação", lista);
			dataI = dataInicio;
			dataF = dataFim;
		}
		
		if (checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade;
		}
		
		if (checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacaoConsulta, "Situação", lista);
			idsSituacao.add(situacaoConsulta);
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return CONSULTA_PUBLICO;
		}
		
		if (consultador.isHomologacao()) {
			idsSituacao.add(StatusSolicitacao.AUTORIZADA);
		}
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		if(solicitacoesPublico.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(CONSULTA_PUBLICO);
	}

	@Override
	public void carregarDadosListagem() throws Exception {
		solicitacoesPublico = dao.findSolicitacoesCadastroVeiculo(numero, ano, numeroProp, anoProp, idIes, nmProg,
				nmPeriodico, identPeriodico, dataI, dataF, idModalidade, idsSituacao,
				componentePaginacao.getPaginacao());
	}

	@Override
	public void setSolicitacaoSelecionada(SolicitacaoCoordenador solicitacao) {
		obj = solicitacao;
		
		solicitacaoAlteracao = obj.getSolicitacaoCadastroVeiculo();
	}

	/**
	 * Encerra a consulta
	 */
	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO_DAV, "gestaoppg_homologacoes_veiculo_listar");
		
		iniciarOperacao();
		
		Boolean botao = getParameterBoolean("botaoVisualizar");
		if(botao!=null)
			botaoVisualizar = botao;
		
		boolean temValor = solVeiculoDao.temValor(obj.getId());
		
		try {
			if (temValor){
				obj.setSolicitacaoCadastroVeiculo(solVeiculoDao.findBySolicitacaoCoordenador(obj.getId()));
				obj.setDescricao(obj.getSolicitacaoCadastroVeiculo().getDescricao());
				titulosSugeridos = new ArrayList<String>();
				ServicoPeriodicos servico = new ServicoPeriodicos();
				String titulo = servico.buscarTitulo(obj.getSolicitacaoCadastroVeiculo().getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado());
				if (titulo != null && !titulo.equals(""))
					titulosSugeridos.add(titulo);
				titulosSugeridos.addAll(servico.buscarTitulosAlternativos(obj.getSolicitacaoCadastroVeiculo().getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado()));
			}
			else {
				obj.setSolicitacaoCadastroVeiculo(solVeiculoDao.findBySolicitacaoCoordenadorIdentNull(obj.getId()));
				titulosSugeridos = new ArrayList<String>();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		preAlterarInformacao();
		
		alterarDadosSolicitacao = false;
		mostrarDadosVeiculoPublicado = false;
		
		long idPropProg = 0;
		for (Map<String, Object> sol : solicitacoesPublico){
			if ((Long)sol.get("idSolicitacao") == obj.getId()){
				idPropProg = (long) sol.get("idPropostaPrograma");
			}
		}
		if (idPropProg > 0){
			
			PropostaProgramaAdapter prop = FacadeFabricaDominio.getFabricaPcn().newPropostaPrograma();			
			obj.getSolicitacaoCadastroVeiculo().setPropostaPrograma(dao.findByPrimaryKey( prop.getClass()  , idPropProg));
			obj.getSolicitacaoCadastroVeiculo().setIdPropostaPrograma(obj.getSolicitacaoCadastroVeiculo().getPropostaPrograma().getId());
			if (!ValidatorUtil.isEmpty(solicitacoesPublico)){
				for (Map<String, Object> sol : solicitacoesPublico){
					if ((Long)sol.get("idSolicitacao") == obj.getId()){
						obj.getSolicitacaoCadastroVeiculo().getPropostaPrograma().inicializaIntituicaoEnsino();
						obj.getSolicitacaoCadastroVeiculo().getPropostaPrograma().getIntituicaoEnsino().setInstituicao(new InstituicaoEnsino());
						obj.getSolicitacaoCadastroVeiculo().getPropostaPrograma().getIntituicaoEnsino().getInstituicao().setNmPessoa((String) sol.get("nmIes"));
						
						obj.getSolicitacaoCadastroVeiculo().getPropostaPrograma().setNomePrograma((String) sol.get("nmPrograma"));
						obj.setStatus(new StatusSolicitacao((int) sol.get("idStatus")));
					}
				}
			}
				
		}
		
		
		
		
		obj.getSolicitacaoCadastroVeiculo().setProgramasInteressados(getDao(InteressadoSolicitacaoDao.class).findInteressados(obj.getSolicitacaoCadastroVeiculo().getSolicitacao().getId(),TipoPapelPessoa.TIPO_PAPEL_COORDENADOR_PROGRAMA));
		obj.getSolicitacaoCadastroVeiculo().setInstituicoesInteressadas(getDao(InteressadoSolicitacaoDao.class).findInteressados(obj.getSolicitacaoCadastroVeiculo().getSolicitacao().getId(),TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR));
		obj.getSolicitacaoCadastroVeiculo().setInteressados(new ArrayList<InteressadoSolicitacao>());
		obj.getSolicitacaoCadastroVeiculo().getInteressados().addAll(obj.getSolicitacaoCadastroVeiculo().getProgramasInteressados());
		obj.getSolicitacaoCadastroVeiculo().getInteressados().addAll(obj.getSolicitacaoCadastroVeiculo().getInstituicoesInteressadas());
		
		
		
		if (obj.getPrograma() != null && obj.getPrograma().getId() > 0){
			obj.setPrograma(getGenericDao().findByPrimaryKey(obj.getPrograma()));
			obj.getPrograma().setCoordenadorPrograma(getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(obj.getPrograma().getId(), obj.getIes().getId()));
			
			
			
			if(!ValidatorUtil.isEmpty(obj.getPrograma().getCoordenadorPrograma())){
				obj.getPrograma().getCoordenadorPrograma().setProgramaIes(getDao(ProgramaInstituicaoEnsinoDao.class).findAtivoByProgramaInstituicaoEnsino(obj.getPrograma().getCoordenadorPrograma().getPessoaIes().getId(), obj.getPrograma().getId()));
				obj.setIes(obj.getPrograma().getCoordenadorPrograma().getProgramaIes().getInstituicaoEnsino());
			}
		} 
		
//		if(ValidatorUtil.isNotEmpty(obj.getRelacionamento()))
//			if(obj.getRelacionamento().getSubPapel().getTipoPapel().getId() == TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR) 
//				obj.setIes((getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(obj.getIes().getId())));

		if(ValidatorUtil.isNotEmpty(obj.getRelacionamento()))
			if (obj.getRelacionamento().getSubPapel().getTipoPapel().getId() == TipoPapelPessoa.TIPO_PAPEL_PRO_REITOR) 
				obj.setIes((getDao(InstituicaoEnsinoDao.class).findByIdInstituicaoEnsino(obj.getIes().getId())));
			
		obj.setHistoricoSolicitacao(historicoSolicitacaoDao.findHistorico(obj.getId()));
		
		obj.setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		obj.getSolicitacaoCadastroVeiculo().setUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
		
		obj.getSolicitacaoCadastroVeiculo().setSolicitacao(obj);
		
		if(ValidatorUtil.isNotEmpty(obj.getSolicitacaoCadastroVeiculo().getVeiculoPublicacao())){
			
			VeiculoPublicacaoAdapter veiculo = FacadeFabricaDominio.getFabricaQualis().newVeiculoPublicacao();
			veiculo = getGenericDao().findByPrimaryKey(veiculo.getClass(), obj.getSolicitacaoCadastroVeiculo().getVeiculoPublicacao().getId());
			
			IdentificadorVeiculoAdapter identificador = FacadeFabricaDao.getFabricaQualis().getVeiculoPublicacaoDao().findIdentificadorByVeiculo(veiculo.getId());
			veiculo.setIdentificador(identificador);
			
			solicitacaoAlteracao = new SolicitacaoCadastroVeiculo();
			solicitacaoAlteracao.setNmVeiculo(veiculo.getTitulo());
			solicitacaoAlteracao.setSubtipoProducao((SubtipoProducao)veiculo.getSubtipoProducao());
			solicitacaoAlteracao.setTipoProducaoQualis(veiculo.getSubtipoProducao().getTipoProducaoQualis());
			solicitacaoAlteracao.setIdentificadorSolicitacaoCadastroVeiculo(new IdentificadorSolicitacaoCadastroVeiculo());
			solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setTipoIdentificadorVeiculo(identificador.getTipo());
			solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(veiculo.getIdentificador().getCodigo());
			
		}else{
			solicitacaoAlteracao.setNmVeiculo(obj.getSolicitacaoCadastroVeiculo().getNmVeiculo());		
			solicitacaoAlteracao.setSubtipoProducao(obj.getSolicitacaoCadastroVeiculo().getSubtipoProducao().clone());		
			solicitacaoAlteracao.setIdentificadorSolicitacaoCadastroVeiculo(CloneUtil.cloneCloneable(obj.getSolicitacaoCadastroVeiculo().getIdentificadorSolicitacaoCadastroVeiculo()));
			solicitacaoAlteracao.setTipoProducaoQualis(obj.getSolicitacaoCadastroVeiculo().getTipoProducaoQualis().clone());
		}
		
		SolicitacaoCadastroVeiculo solicitacaoCadastroVeiculo = obj.getSolicitacaoCadastroVeiculo();
		if( !solicitacaoCadastroVeiculo.getNmVeiculo().equalsIgnoreCase(solicitacaoAlteracao.getNmVeiculo()) ||
			!solicitacaoCadastroVeiculo.getSubtipoProducao().equals(solicitacaoAlteracao.getSubtipoProducao()) ||
			!solicitacaoCadastroVeiculo.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().equals(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo()) || 
			!solicitacaoCadastroVeiculo.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado().equalsIgnoreCase(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado())	
		  ) {
			
			mostrarDadosVeiculoPublicado = true;
			
		}
		
		if(ValidatorUtil.isNotEmpty(obj.getIes()) && ValidatorUtil.isNotEmpty(obj.getIes().getNmPessoa()) && ValidatorUtil.isEmpty(obj.getIes().getSgInstituicaoEnsino()))
			obj.setIes(getDao(InstituicaoEnsinoDao.class).findByNome(obj.getIes().getNmPessoa()));
		
		return redirect(HOMOLOGACAO);
	}
	
	public String visualizar() throws ArqException{
		
		long idSolicitacao = getParameterLong("idSolicitacao");
		obj = dao.findByPrimaryKey(SolicitacaoCoordenador.class, idSolicitacao);
		
		return finalizarConsulta();
	}
	
	public String selecionar() throws ArqException{
		long idSolicitacao = getParameterLong("idSolicitacao");
		long idSolCadVei = 0;
		long idPropProg = 0;
		obj = dao.findByPrimaryKey(SolicitacaoCoordenador.class, idSolicitacao);
		for (Map<String, Object> sol : solicitacoesPublico){
			if ((Long)sol.get("idSolicitacao") == idSolicitacao){
				obj.setStatus(new StatusSolicitacao((int) sol.get("idStatus")));
				idSolCadVei = (long) sol.get("idSolCadVei");
				obj.setPrograma(new Programa());
				obj.getPrograma().setNome((String) sol.get("nmPrograma"));
				obj.setIes(new InstituicaoEnsino());
				obj.getIes().setNmPessoa((String) sol.get("nmIes"));
				obj.getIes().setSgInstituicaoEnsino((String) sol.get("sgIes"));
				idPropProg = (long) sol.get("idPropostaPrograma");
			}
		}
		
		obj.setSolicitacaoCadastroVeiculo(dao.findByPrimaryKey(SolicitacaoCadastroVeiculo.class, idSolCadVei));
		PropostaProgramaAdapter prop = FacadeFabricaDominio.getFabricaPcn().newPropostaPrograma();
		obj.getSolicitacaoCadastroVeiculo().setPropostaPrograma(dao.findByPrimaryKey(prop.getClass(), idPropProg));
		obj.getSolicitacaoCadastroVeiculo().setIdPropostaPrograma(obj.getSolicitacaoCadastroVeiculo().getPropostaPrograma().getId());
		solicitacaoAlteracao = obj.getSolicitacaoCadastroVeiculo();
		
		return finalizarConsulta();
	}

	public void escolherTitulo(){
		
		if (usarTituloSugerido)
			usarTituloSugerido();
		
	}
	
	public boolean isSitRetornado(int idSituacao){
		return StatusSolicitacao.RETORNADA == idSituacao;
	}
	
	/**
	 * Seleciona o título sugerido
	 * 
	 * @return
	 */
	public String usarTituloSugerido(){
		if (tituloSugerido != "")
			solicitacaoAlteracao.setNmVeiculo(tituloSugerido);
		return null;
	}
	

	/**
	 * Responsável realizar a homologação da solicitação de alteração do curso/programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String homologar() throws NegocioException, DAOException{
		
		if(!alterarDadosSolicitacao){
			obj.getSolicitacaoCadastroVeiculo().setNmVeiculo(solicitacaoAlteracao.getNmVeiculo());
			obj.getSolicitacaoCadastroVeiculo().setSubtipoProducao(getDao(SubtipoProducaoDao.class).findByPrimaryKey(solicitacaoAlteracao.getSubtipoProducao()));
			obj.getSolicitacaoCadastroVeiculo().setTipoProducaoQualis(solicitacaoAlteracao.getTipoProducaoQualis());

			TipoIdentificadorVeiculoPublicacaoAdapter aux = FacadeFabricaDominio.getFabricaQualis().newTipoIdentificadorVeiculoPublicacao();			
			IdentificadorSolicitacaoCadastroVeiculo identificador = obj.getSolicitacaoCadastroVeiculo().getIdentificadorSolicitacaoCadastroVeiculo();
			identificador.setTipoIdentificadorVeiculo(getGenericDao().findByPrimaryKey(aux.getClass(), solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().getId()));
			identificador.setIdTipoIdentificadorVeiculo(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().getId());
			identificador.setCdIdentificadorRegistrado(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado());
			identificador.setTipoProducaoQualis(solicitacaoAlteracao.getTipoProducaoQualis());
			obj.getSolicitacaoCadastroVeiculo().setIdentificadorSolicitacaoCadastroVeiculo(identificador);
		} else {
			String valIdentificador = solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado();
			if (valIdentificador.length() == 10 && valIdentificador.substring(9,10).equals("x"))
				solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(valIdentificador.replace('x', 'X'));
			if (valIdentificador.length() == 9 && valIdentificador.substring(8,9).equals("x"))
				solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(valIdentificador.replace('x', 'X'));
		}
		
		try {
			checkTransacao(TRANSACAO_DAV);
			
			if(!validate())
				return null;

			obj.getSolicitacaoCadastroVeiculo().setParecerGestorDavHomologacao(obj.getObservacao());
			
			processador.homologar(obj.getSolicitacaoCadastroVeiculo());
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() + " foi homologada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por retornar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 */
	public String retornar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO_DAV);
			
			if(!validate())
				return null;
			
			obj.getSolicitacaoCadastroVeiculo().setParecerGestorDavHomologacao(obj.getObservacao());
			
			processador.retornar(obj.getSolicitacaoCadastroVeiculo());
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi retornada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por recusar uma solicitação de alteração do curso/programa
	 * 
	 * @return
	 */
	public String recusar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO_DAV);
			
			if(!validate())
				return null;
			
			obj.getSolicitacaoCadastroVeiculo().setParecerGestorDavHomologacao(obj.getObservacao());
			
			processador.recusar(obj.getSolicitacaoCadastroVeiculo());
			
			addMensagemInformacao("A solicitação de " + obj.getTipo().getDescricao().toLowerCase() +
					" foi recusada com sucesso.");
			
			finalizarOperacao();
			
			return gerarComprovante();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Carrega os dados anteriores para alteração
	 */
	public void preAlterarInformacao(){
		usarTituloSugerido = false;
		solicitacaoAlteracao = CloneUtil.clone(obj.getSolicitacaoCadastroVeiculo());
		solicitacaoAlteracao.setVeiculoPublicacao(CloneUtil.clone(solicitacaoAlteracao.getVeiculoPublicacao()));
		solicitacaoAlteracao.setTipoProducaoQualis(CloneUtil.clone(solicitacaoAlteracao.getTipoProducaoQualis()));
		solicitacaoAlteracao.setSubtipoProducao(CloneUtil.clone(solicitacaoAlteracao.getSubtipoProducao()));
		solicitacaoAlteracao.setIdentificadorSolicitacaoCadastroVeiculo(CloneUtil.cloneCloneable(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo()));
	}

	/**
	 * Atualiza a Solicitacao de Cadastro de Veiculo de acordo com os novos dados informados
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws NegocioException
	 */
	public String confirmarAlteracaoInformacao() throws DAOException, ConfiguracaoAmbienteException, NegocioException{
		if(!validarNovasinformacoes())
			return null;
		
		// Caso o identificador seja um ISBN de tamanho 10, é possível que o último dígito seja 'x' ou 'X'. 
		// Por convenção, sempre manteremos esse dígito maiúsculo.
		String valIdentificador = solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado();
		if (valIdentificador.length() == 10 && valIdentificador.substring(9,10).equals("x"))
			solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(valIdentificador.replace('x', 'X'));
		if (valIdentificador.length() == 9 && valIdentificador.substring(8,9).equals("x"))
			solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setCdIdentificadorRegistrado(valIdentificador.replace('x', 'X'));
		
		
		if( ! ValidatorUtil.isEmpty(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo())) {
			solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setTipoIdentificadorVeiculo(getGenericDao().findByPrimaryKey(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo()));
			solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().setIdTipoIdentificadorVeiculo(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo().getId());
		}
		
		if( ! ValidatorUtil.isEmpty(solicitacaoAlteracao.getSubtipoProducao())) {
			SubtipoProducao subtipo = getGenericDao().findByPrimaryKey(solicitacaoAlteracao.getSubtipoProducao());
			solicitacaoAlteracao.setSubtipoProducao(subtipo);
			solicitacaoAlteracao.setTipoProducaoQualis(subtipo.getTipoProducaoQualis());
		}
		
		alterarDadosSolicitacao = false;
		
		return HOMOLOGACAO;
	}
	
	/**
	 * Método que desfaz as alterações feitas na homologação do veículo e volta 
	 * para os valores anteriores
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String desfazerAlteracoes() throws ArqException{
		preAlterarInformacao();
		return HOMOLOGACAO;
		
	}
	
	/**
	 * Verifica se um ISBN-10 é válido
	 * Fonte: http://en.wikipedia.org/wiki/International_Standard_Book_Number
	 * 
	 * @param isbn
	 * @return
	 */
	private static boolean isISBN10Valid(String isbn) {	    
	    int sum = 0;
	    if (isbn.length() == 10){
	    	for(int i = 2; i <= 10; i++){
	    		sum += i * Integer.valueOf(isbn.substring(10-i, 10-i + 1));
	    	}
	    	int checkDigit = 11-(sum % 11);
	    	String lastDigit = isbn.substring(9, 10);
	    	if (checkDigit == 10)
	    		if (lastDigit.toLowerCase().equals("x"))
	    			return true;
	    		else 
	    			return false;
	    	else{
	    		if (lastDigit.toLowerCase().equals("x"))
	    			return false;
	    		else return Integer.valueOf(lastDigit).equals(checkDigit);
	    	}
	    		
	    }
	    else return false;
	}
	
	/**
	 * Verifica se um ISBN-13 é válido
	 * Fonte: http://en.wikipedia.org/wiki/International_Standard_Book_Number
	 * 
	 * @param isbn
	 * @return
	 */
	private static boolean isISBN13Valid(String isbn) {
	    int check = 0;
	    for (int i = 0; i < 12; i += 2) {
	        check += Integer.valueOf(isbn.substring(i, i + 1));
	    }
	    for (int i = 1; i < 12; i += 2) {
	        check += Integer.valueOf(isbn.substring(i, i + 1)) * 3;
	    }
	    check += Integer.valueOf(isbn.substring(12));
	    return check % 10 == 0;
	}
	
	/**
	 * Valida as informações passadas depois da alteração de solicitação
	 * 
	 * @return
	 */
	private boolean validarNovasinformacoes(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(solicitacaoAlteracao.getNmVeiculo(), "Título", lista);
		ValidatorUtil.validateMaxCaracteres(solicitacaoAlteracao.getNmVeiculo(), 255, "Título", lista);
		ValidatorUtil.validateRequired(solicitacaoAlteracao.getSubtipoProducao(), "Subtipo de Produção - Tipo de Veículo", lista);
		
		if (ValidatorUtil.validateRequired(solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo(), "Tipo do Identificador", lista)){
			String cdIR = solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getCdIdentificadorRegistrado();
			if (ValidatorUtil.isNotEmpty(cdIR)){
				TipoIdentificadorVeiculoPublicacaoAdapter tipoIdent = solicitacaoAlteracao.getIdentificadorSolicitacaoCadastroVeiculo().getTipoIdentificadorVeiculo();
				
				if(tipoIdent.isIssn()){
					if(!StringUtil.isIssn(cdIR)){
						lista.addErro("O formato do ISSN informado não é válido.");
					}
				} else if(tipoIdent.isIsbn()) {
					if(!StringUtil.isIsbn(cdIR)) {
						lista.addErro("O formato do ISBN informado não é válido. O ISBN deve ter 10 ou 13 dígitos numéricos. O ISBN-10 pode terminar com dígito 'X'.");
					}
				}
			}
		}
		
		if(!ValidatorUtil.isEmpty(solicitacaoAlteracao.getDescricao())){
			ValidatorUtil.validateMaxCaracteres(solicitacaoAlteracao.getDescricao(), 4000, "Justificativa", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!isModuloGestaoPPG())
			ValidatorUtil.validateRequired(obj.getObservacao(), "Descrição", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getObservacao()))
			ValidatorUtil.validateMaxCaracteres(obj.getObservacao(), 4000, "Descrição", lista);
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por gerar o comprovante da homologação
	 * 
	 * @return
	 */
	private String gerarComprovante(){
		return redirect(COMPROVANTE);
	}
	
	public boolean isApenasVisualizar(){
		if(!consultador.isHomologacao() && botaoVisualizar)
			return true;
		if(isModuloCoordenadorPrograma() 
			&& getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_PROGRAMA) 
			&& obj.getStatus().isRetornada())
			return false;
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) && (obj.getStatus().isAutorizado() || obj.getStatus().isRetornada())) 
			return false;
		else
			return true;
	}
	
	/**
	 * Retorna a descrição do link localizado abaixo do comprovante de homologação
	 * 
	 * @return
	 */
	public String getDescricaoLink() {
		if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
			return "Gestão de Programas";
		else
			return "";
	}
	
	/**
	 * Retorna a operação de homologar
	 * 
	 * @return
	 */
	public int getOperacaoHomologar(){
		return OPERACAO_HOMOLOGAR;
	}
	
	/**
	 * Retorna a operação de recusar
	 * 
	 * @return
	 */
	public int getOperacaoRecusar(){
		return OPERACAO_RECUSAR;
	}
	
	/**
	 * Retorna a operação de retornar
	 * 
	 * @return
	 */
	public int getOperacaoRetornar(){
		return OPERACAO_RETORNAR;
	}
	
	public boolean isSolicitacaoRetornada() {
		if (obj.getTipo().getId() == TipoSolicitacao.CADASTRO_VEICULO && obj.getStatus().isRetornada())
			return true;
		return false;
	}

	/**
	 * Verifica a alteração de dados de solicitação
	 * 
	 * @return
	 */
	public boolean isAlterarDadosSolicitacao() {
		return alterarDadosSolicitacao;
	}
	
	public void setAlterarDadosSolicitacao(boolean alterarDadosSolicitacao) {
		this.alterarDadosSolicitacao = alterarDadosSolicitacao;
	}

	public SolicitacaoCadastroVeiculo getSolicitacaoAlteracao() {
		return solicitacaoAlteracao;
	}

	public void setSolicitacaoAlteracao(SolicitacaoCadastroVeiculo solicitacaoAlteracao) {
		this.solicitacaoAlteracao = solicitacaoAlteracao;
	}
	
	/**
	 * Retorna os veículos de acordo com o sub tipo de produção
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public List<SelectItem> getTiposIdentificadorVeiculosBySubTipoProducao() throws DAOException, Exception{
		if(!ValidatorUtil.isEmpty(solicitacaoAlteracao.getSubtipoProducao())) {
			TipoProducaoQualis  tipoProducaoQualis = getGenericDao().findByPrimaryKey(solicitacaoAlteracao.getSubtipoProducao()).getTipoProducaoQualis();
			return toSelectItens(FacadeFabricaDao.getFabricaQualis().getITipoIdentificadorVeiculoPublicacaoDao().findByTipoProducao(tipoProducaoQualis.getId()), "id", "sigla");
		}
		return new ArrayList<SelectItem>();
	}

	/**
	 * Responsável por retornar todas as situações das solicitações do tipo CADASTRO DE VEÍCULO
	 * 
	 * @return
	 */
	private static List<StatusSolicitacao> getSituacoesCadastroVeiculo(){
		List<StatusSolicitacao> situacoes = new ArrayList<StatusSolicitacao>();
		situacoes.add(new StatusSolicitacao(StatusSolicitacao.AUTORIZADA));
		situacoes.add(new StatusSolicitacao(StatusSolicitacao.HOMOLOGADA));
		situacoes.add(new StatusSolicitacao(StatusSolicitacao.RETORNADA));
		situacoes.add(new StatusSolicitacao(StatusSolicitacao.RECUSADA));
		return situacoes;
	}
	
	public boolean isMostrarDadosVeiculoPublicado() {
		return mostrarDadosVeiculoPublicado;
	}

	public void setMostrarDadosVeiculoPublicado(boolean mostrarDadosVeiculoPublicado) {
		this.mostrarDadosVeiculoPublicado = mostrarDadosVeiculoPublicado;
	}

	public List<String> getTitulosSugeridos() {
		return titulosSugeridos;
	}

	public void setTitulosSugeridos(List<String> titulosSugeridos) {
		this.titulosSugeridos = titulosSugeridos;
	}

	public boolean isUsarTituloSugerido() {
		return usarTituloSugerido;
	}

	public void setUsarTituloSugerido(boolean usarTituloSugerido) {
		this.usarTituloSugerido = usarTituloSugerido;
	}

	public String getTituloSugerido() {
		return tituloSugerido;
	}

	public void setTituloSugerido(String tituloSugerido) {
		this.tituloSugerido = tituloSugerido;
	}

	public boolean isPublico() {
		return publico;
	}

	public void setPublico(boolean publico) {
		this.publico = publico;
	}

	public boolean isCheckNumAno() {
		return checkNumAno;
	}

	public void setCheckNumAno(boolean checkNumAno) {
		this.checkNumAno = checkNumAno;
	}

	public boolean isCheckNumProp() {
		return checkNumAnoProp;
	}

	public void setCheckNumProp(boolean checkNumProp) {
		this.checkNumAnoProp = checkNumProp;
	}

	public boolean isCheckIes() {
		return checkIes;
	}

	public void setCheckIes(boolean checkIes) {
		this.checkIes = checkIes;
	}

	public boolean isCheckProg() {
		return checkPrograma;
	}

	public void setCheckProg(boolean checkProg) {
		this.checkPrograma = checkProg;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public boolean isCheckNumAnoProp() {
		return checkNumAnoProp;
	}

	public void setCheckNumAnoProp(boolean checkNumAnoProp) {
		this.checkNumAnoProp = checkNumAnoProp;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public long getNumeroConsulta() {
		return numeroConsulta;
	}

	public void setNumeroConsulta(long numeroConsulta) {
		this.numeroConsulta = numeroConsulta;
	}

	public int getAnoConsulta() {
		return anoConsulta;
	}

	public void setAnoConsulta(int anoConsulta) {
		this.anoConsulta = anoConsulta;
	}

	public long getNumeroPropConsulta() {
		return numeroPropConsulta;
	}

	public void setNumeroPropConsulta(long numeroPropConsulta) {
		this.numeroPropConsulta = numeroPropConsulta;
	}

	public int getAnoPropConsulta() {
		return anoPropConsulta;
	}

	public void setAnoPropConsulta(int anoPropConsulta) {
		this.anoPropConsulta = anoPropConsulta;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public boolean isDisabledIes() {
		return disabledIes;
	}

	public void setDisabledIes(boolean disabledIes) {
		this.disabledIes = disabledIes;
	}

	public String getNomeProgramaConsulta() {
		return nomeProgramaConsulta;
	}

	public void setNomeProgramaConsulta(String nomeProgramaConsulta) {
		this.nomeProgramaConsulta = nomeProgramaConsulta;
	}

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public Long getModalidade() {
		return modalidade;
	}

	public void setModalidade(Long modalidade) {
		this.modalidade = modalidade;
	}

	public List<Map<String, Object>> getSolicitacoesPublico() {
		return solicitacoesPublico;
	}

	public void setSolicitacoesPublico(List<Map<String, Object>> solicitacoesPublico) {
		this.solicitacoesPublico = solicitacoesPublico;
	}

	public boolean isHomologar() {
		return homologar;
	}

	public void setHomologar(boolean homologar) {
		this.homologar = homologar;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public int getSituacaoConsulta() {
		return situacaoConsulta;
	}

	public void setSituacaoConsulta(int situacaoConsulta) {
		this.situacaoConsulta = situacaoConsulta;
	}
	
	public boolean isCheckTituloPeriodico() {
		return checkTituloPeriodico;
	}

	public void setCheckTituloPeriodico(boolean checkTituloPeriodico) {
		this.checkTituloPeriodico = checkTituloPeriodico;
	}

	public boolean isCheckIdentificadorPeriodico() {
		return checkIdentificadorPeriodico;
	}

	public void setCheckIdentificadorPeriodico(boolean checkIdentificadorPeriodico) {
		this.checkIdentificadorPeriodico = checkIdentificadorPeriodico;
	}

	public String getTituloPeriodico() {
		return tituloPeriodico;
	}

	public void setTituloPeriodico(String tituloPeriodico) {
		this.tituloPeriodico = tituloPeriodico;
	}

	public String getIdentificadorPeriodico() {
		return identificadorPeriodico;
	}

	public void setIdentificadorPeriodico(String identificadorPeriodico) {
		this.identificadorPeriodico = identificadorPeriodico;
	}

	public boolean isBotaoVisualizar() {
		return botaoVisualizar;
	}

	public void setBotaoVisualizar(boolean botaoVisualizar) {
		this.botaoVisualizar = botaoVisualizar;
	}
	
	public ControladorPaginacaoListagem getComponentePaginacao() {
		return componentePaginacao;
	}

	public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
		this.componentePaginacao = componentePaginacao;
	}


	@Override
	public String visualizacao() throws ArqException {
		// TODO Auto-generated method stub
		return null;
	}
}