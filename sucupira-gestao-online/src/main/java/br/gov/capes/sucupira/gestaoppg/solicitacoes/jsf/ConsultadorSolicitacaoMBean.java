package br.gov.capes.sucupira.gestaoppg.solicitacoes.jsf;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_online.adapter.mbean.IConsultadorSolicitacao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SolicitacaoCoordenador;
import br.gov.capes.sucupira.gestaoppg.dominio.StatusSolicitacao;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSolicitacao;
import br.gov.capes.sucupira.gestaoppg.solicitacoes.dao.SolicitacaoCoordenadorDao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar uma consulta geral das solicitações de coordenador
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ConsultadorSolicitacaoMBean extends SucupiraMBean<SolicitacaoCoordenador> {
	
	private final static String CONSULTA = "/portais/coord_programa/consultaSolicitacoes";
	
	/** Responsável pelas consultas de alteração de curso/programa feitas pelo coordenador */
	@Inject
	private SolicitacaoCoordenadorDao dao;
	
	/** Indica as consultas de solicitação do coordenador */
	private IConsultadorSolicitacao<SolicitacaoCoordenador> consultador;
	
	/** Indica se a consulta é pelo número/ano da solicitação */
	private boolean checkNumeroAno;
	
	/** Indica se a consulta é pelo tipo da solicitação */
	private boolean checkTipo;
	
	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;
	
	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;
	
	/** Indica se a consulta é pela área de avaliação do programa */
	private boolean checkAreaAvaliacao;
	
	/** Indica se a consulta é pela situação da solicitação */
	private boolean checkSituacao;
	
	/** Indica se a consulta é pelo período da solicitação */
	private boolean checkPeriodo;
	
	/** Indica se a consulta é pela modalidade */
	private boolean checkModalidade;
	
	/** Indica se a consulta é pelo nome do financiador */
	private boolean checkFinanciador;
	
	private boolean checkTituloPeriodico;
	
	private boolean checkIdentificadorPeriodico;
	
	/** Indica se a consulta é pelo nome do programa de fomento externo */
	private boolean checkProgFomento;
	
	/** Indica se o campo de consulta para a Instituição de ensino será desabilitado */
	private boolean renderedIes;
	
	/** Indica se o campo de consulta para o programa será renderizado */
	private boolean renderedPrograma;
	
	/** Indica se o campo de consulta para a situação atual da solicitação será renderizado */
	private boolean renderedSituacao;

	/** Indica se o campo de consulta para a tipo da solicitação será renderizado */
	private boolean renderedTipoSolicitacao;

	/** Indica se o campo de consulta para a modalidade da solicitação será renderizado */
	private boolean renderedModalidade;

	/** Indica se o campo de consulta para o tipo da solicitação será desabilitado */
	private boolean disabledTipo;
	
	/** Indica se o campo de consulta para a Instituição de ensino será desabilitado */
	private boolean disabledIes;
	
	/** Indica se o campo de consulta para a Área de Avaliação será desabilitado */
	private boolean disabledArea;
	
	/** Armazena o número da solicitação utilizado na consulta */
	private Long numero;
	
	/** Armazena o id da modalidade utilizado na consulta */
	private Long modalidade;
	
	/** Armazena o ano da solicitação utilizado na consulta */
	private Integer ano;
	
	/** Armazena o tipo da solicitação utilizado na consulta */
	private Long tipo;
	
	/** Armazena o programa utilizado na consulta */
	private Programa programa;
	
	/** Armazena a AreaAvaliacao utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;
	
	/** Armazena a situação da solicitação utilizada na consulta */
	private Integer situacao;
	
	/** Armazena outra situação da solicitação para ser utilizada na consulta */
	private Integer situacaoAux;
	
	/** Indica o período inicial utilizado na consulta */
	private Date dataInicial;
	
	/** Indica o período final utilizado na consulta */
	private Date dataFinal;
	
	/** Indica as solicitações encontradas na consulta */
	private Collection<SolicitacaoCoordenador> solicitacoes;
	
	/** Indica o caso de uso de homologar */
	private boolean homologacao;
	
	private boolean retorno;
	
	/** Indica o caso de uso de homologar */
	private boolean view;
	
	/** Indica os programas da instituição de ensino escolhida*/
	private List<SelectItem> programas;
	
	/** Indica as instituição de ensino associadas ao pro-reitor */
	private List<InstituicaoEnsino> instituicoesEnsino;
	
	/** Armazena o financiador utilizado na consulta */
	private String financiador;
	
	/** Armazena o programa de fomento utilizado na consulta */
	private String programaFomento;
	
	/**Armazena o tipo do Financiador*/
	private String tipoFinanciador;
	
	private Long idModalidade = null;
	private Long numSol = null;
	private Integer anoSol = null;
	private Long idTipo = null;
	private List<InstituicaoEnsino> listaIdIes = null;
	private Long idPrograma = null;
	private Long idAreaAvaliacao = null;
	private Integer idSituacao = 0;
	private Date periodoInicial = null;
	private Date periodoFinal = null;
	private long[] situacoes;
	private String financiadorBusca = null;
	private String progFomentoBusca = null;
	
	private String tituloPeriodico = null;
	private String identificadorPeriodico = null;
	
	private List<StatusSolicitacao> listaStatus;
	
	/**
	 * Construtor padrão
	 */
	public ConsultadorSolicitacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os campos utilizados na consulta
	 */
	public void reset(){
		solicitacoes = new ArrayList<SolicitacaoCoordenador>();
		
		checkNumeroAno = false;
		checkTipo = false;
		checkIes = false;
		checkPrograma = false;
		checkAreaAvaliacao = false;
		checkSituacao = false;
		checkPeriodo = false;
		checkModalidade = false;
		checkFinanciador = false;
		checkProgFomento = false;
		
		checkTituloPeriodico = false;
		checkIdentificadorPeriodico = false;
		
		renderedIes = true;
		renderedPrograma = true;
		renderedSituacao = true;
		renderedTipoSolicitacao = true;
		renderedModalidade = true;
		disabledTipo = false;
		disabledArea = false;
		
		numero = null;
		ano = CalendarUtil.getAnoAtual();
		tipo = null;
		programa = new Programa();
		areaAvaliacao = new AreaAvaliacao();
		programas = new ArrayList<SelectItem>();
		ies = new InstituicaoEnsino();
		situacao = 0;
		situacaoAux = 0;
		dataInicial = null;
		dataFinal = null;
		modalidade = null;
		financiador = null;
		programaFomento = null;
		tipoFinanciador = null;
		homologacao = false;
		retorno = false;
		view = false;
		
		tituloPeriodico = null;
		identificadorPeriodico = null;
		
		instituicoesEnsino = new ArrayList<InstituicaoEnsino>();
		
		listaStatus = new ArrayList<>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Responsável por redirecionar para a página da consulta
	 * 
	 * @return
	 */
	public String redirectConsulta(){
		return redirect(CONSULTA);
	}
	
	/**
	 * Responsável por selecionar uma solicitação
	 * 
	 * @param solicitacao
	 * @throws ArqException
	 */
	public String selecionar(SolicitacaoCoordenador solicitacao) throws ArqException{
		consultador.setSolicitacaoSelecionada(solicitacao);
		return consultador.finalizarConsulta();
	}
	
	public String botaoSitRetornadaAtivo(SolicitacaoCoordenador solicitacao) throws ArqException{
		if (!getDao(CalendarioEventoDao.class).existeCalendarioAtivoSolicitacoes(Evento.CADASTRO_VEICULO)){
			addMensagemErro("Não existe um calendário ativo para a solicitação de cadastro de veículos.");
			return null;
		}

		solicitacao.setBotaoRetornado(true);
		return selecionar(solicitacao);	
	}
	
	public String botaoVisualizarAtivo(SolicitacaoCoordenador solicitacao) throws ArqException{
		solicitacao.setBotaoRetornado(false);
		return selecionar(solicitacao);	
	}
	
	/**
	 * Método que seleciona a solicitação a partir da aba de solicitações do portal do coordenador
	 * 
	 * @param solicitacao
	 * @return
	 * @throws ArqException 
	 */
	public String selecionarPortalCoordenador(SolicitacaoCoordenador solicitacao) throws ArqException{
		reset();
		solicitacao.setBotaoRetornado(true);
		consultador = getMBean(SolicitacaoHelper.getSolicitacao(solicitacao.getTipo().getId()));
		consultador.setSolicitacaoSelecionada(solicitacao);
		
		return consultador.finalizarConsulta();
	}
	
	/**
	 * Responsável por visualizar uma solicitação
	 * 
	 * @param solicitacao
	 * @throws Exception 
	 */
	public String visualizar(SolicitacaoCoordenador solicitacao) throws Exception{
		try {
			if(homologacao){
				homologacao = false;
				getMBean(SolicitacaoHelper.getHomologacao(solicitacao.getTipo().getId())).iniciarConsulta();
			}
			else{
				getMBean(SolicitacaoHelper.getSolicitacao(solicitacao.getTipo().getId())).iniciarConsulta();
				view = true;
			}
		} catch (Exception e) {
			throw new Exception("Não existe este tipo de solicitação.",e);
		}
		
		consultador.setSolicitacaoSelecionada(solicitacao);
		
		return consultador.finalizarConsulta();
	}
	
	/**
	 * Responsável por iniciar a homologação de uma solicitação
	 * 
	 * @param solicitacao
	 * @throws Exception 
	 */
	public String homologar(SolicitacaoCoordenador solicitacao) throws Exception{
		try {
			getMBean(SolicitacaoHelper.getHomologacao(solicitacao.getTipo().getId())).iniciarConsulta();
		} catch (Exception e) {
			throw new Exception("Não existe este tipo de solicitação.");
		}
		
		consultador.setSolicitacaoSelecionada(solicitacao);
		homologacao = true;
		
		return consultador.finalizarConsulta();
	}
	
	/**
	 * Responsável por consultar as solicitações
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String consultar() throws Exception{
		numSol = null;
		anoSol = null;
		idTipo = null;
		listaIdIes = new ArrayList<InstituicaoEnsino>();
		idPrograma = null;
		idAreaAvaliacao = null;
		idSituacao = 0;
		periodoInicial = null;
		periodoFinal = null;
		idModalidade = null;
		financiadorBusca = null;
		progFomentoBusca = null;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNumeroAno) {
			if(ValidatorUtil.isEmpty(ano))
				ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
			
			numSol = numero;
			anoSol = ano;
		}
		
		if(checkTipo){
			ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo da Solicitação", lista);
			idTipo = tipo;
			if(idTipo == TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES || idTipo == TipoSolicitacao.FIM_MINTER_DINTER) {
				disabledTipo = false;
			}
		}
		
		if(checkIes){
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			listaIdIes.add(ies);
		} else {
			listaIdIes.addAll(instituicoesEnsino);
		}
		
		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			idPrograma = programa.getId();
		}
		
		if(checkTituloPeriodico){
			ValidatorUtil.validateRequiredFiltroBusca(tituloPeriodico, "Título do periódico", lista);
		}else{
			tituloPeriodico = null;
		}
		
		if(checkIdentificadorPeriodico){
			ValidatorUtil.validateRequiredFiltroBusca(identificadorPeriodico, "Identificador do periódico", lista);
		}else{
			identificadorPeriodico = null;
		}
		
		if(checkFinanciador){
			ValidatorUtil.validateRequiredFiltroBusca(financiador, "Financiador", lista);
			financiadorBusca = financiador;
		}
		
		if(checkProgFomento){
			ValidatorUtil.validateRequiredFiltroBusca(programaFomento, "Programa de Fomento Externo", lista);
			progFomentoBusca = programaFomento;
		}
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
			idAreaAvaliacao = areaAvaliacao.getId();
		}
		
		situacoes = new long[]{};
		if(checkSituacao){
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", lista);
			idSituacao = situacao;			
			situacoes = new long[]{idSituacao, situacaoAux};			
		}
		
		if( checkModalidade ) {
			ValidatorUtil.validateRequiredIdCampoBusca(this.modalidade, "Modalidade", lista);
			idModalidade = this.modalidade;			
		}

		if(checkPeriodo){
			if(!ValidatorUtil.validaDate(dataInicial)) {
				dataInicial =  null;	
				lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
			}
			
			if(!ValidatorUtil.validaDate(dataFinal)) {
				dataFinal =  null;
				lista.addErro(MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
			}
			
			if(dataInicial != null && dataFinal!= null) {
				ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, false, "Período da Solicitação", lista);
				ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período da Solicitação", lista);
			}
			
			periodoInicial = dataInicial;
			periodoFinal = dataFinal;
			
			
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return CONSULTA;
		}
		
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		
		if(solicitacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(CONSULTA);
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	@Override
	public void carregarDadosListagem() throws Exception{
		
		
		if (
				(getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO) || getUsuarioLogado().isUsuarioInGrupo(Grupo.COORDENADOR_AREA_AVALIACAO_LEGADO)) && 
				(situacao == StatusSolicitacao.HOMOLOGAR_COORD_AREA_DESTINO || situacao == StatusSolicitacao.HOMOLOGAR_COORD_AREA_ORIGEM) ){
			
			solicitacoes = dao.mudancasAreaHomologacaoCoordenadorArea(	getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 
																		situacao, 
																		numSol, 
																		anoSol, 
																		listaIdIes, 
																		idTipo, 
																		idPrograma,
																		periodoInicial, periodoFinal, 
																		idModalidade, 
																		null, 
																		getPaginacao());
			
		} else{
			
			if(idTipo == null)
				return;
			
			String tipoFinanciadorConsult = null;
			if(idTipo.longValue() == TipoSolicitacao.CADASTRO_FINANCIADOR)
				tipoFinanciadorConsult = tipoFinanciador;
			
			String identificadorPeriodicoConsult = null;
			String tituloPeriodicoConsult = null;
			if(idTipo.longValue() == TipoSolicitacao.CADASTRO_VEICULO){
				if (identificadorPeriodico != null) {
					identificadorPeriodicoConsult = identificadorPeriodico.replace("-", "");
					if(identificadorPeriodicoConsult.length() == 8 && identificadorPeriodicoConsult.substring(7,8).equals("x"))
						identificadorPeriodicoConsult = identificadorPeriodicoConsult.replace('x', 'X');
				}
				
				tituloPeriodicoConsult = tituloPeriodico;
			}
				
			solicitacoes = dao.findGeralPaginacao(	numSol,
											anoSol, 
											listaIdIes, 
											idPrograma, 
											idAreaAvaliacao, 
											idTipo, 
											situacoes, 
											periodoInicial, periodoFinal, 
											idModalidade, 
											financiadorBusca, 
											progFomentoBusca, 
											getPaginacao(), 
											tipoFinanciadorConsult,
											null, 
											identificadorPeriodicoConsult, 
											tituloPeriodicoConsult);
			
		}
	}
	
	/**
	 * Responsável por recuperar as últimas solicitações cadastradas
	 *
	 * @throws SQLException 
	 * @throws Exception 
	 */
	public void getUltimasSolicitacoes() throws Exception{
		Long idIes = null;
		Long idPrograma = null;
		Integer idSituacao = null;
		
		if(isModuloCoordenadorPrograma()){
			idIes = getUsuarioLogado().getProgramaIes().getInstituicaoEnsino().getId();
			idPrograma = getUsuarioLogado().getPrograma().getId();
		}
		else if(isModuloProReitor() && getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)){
			idSituacao = StatusSolicitacao.ENVIADA;
			idIes = getUsuarioLogado().getProReitor().getIesAtual().getId();
		}
		else if(getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()))
			idSituacao = StatusSolicitacao.AUTORIZADA;
		
		solicitacoes = dao.findUltimasSolicitacoes(idIes, idPrograma, idSituacao, 10);
	}
	
	/**
	 * Verifica se o caso de uso é de homologação
	 */
	public void verificaHomologacao(){
		Boolean homologar = getParameterBoolean("homologar");
		if(homologar != null && homologar)
			homologacao = true;
		else
			homologacao = false;
	}
	
	/**
	 * Autocomplete de programas
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> autocompletePrograma(String codigoNome) throws Exception{
		try {
			if(!ValidatorUtil.isEmpty(ies))
				return toSelectItens(getDao(ProgramaDao.class).
					findByCodigoNomeIES(codigoNome, ies.getId()), "id", "descricao");
			else
				return toSelectItens(getDao(ProgramaDao.class).findCodigoNome(codigoNome, true), "id", "descricao");
		} catch (Exception e) {
			throw new Exception();
		}
	}
	
	/**
	 * Inicializa o programa ao selecionar uma Instituição de Ensino
	 * 
	 * @param e
	 */
	public void inicializaPrograma(AjaxBehaviorEvent e){
		if(ies.getId() > 0 && ies.getNmPessoa().isEmpty())
			ies = new InstituicaoEnsino();
		programa = new Programa();
	}
	
	/**
	 * Recupera todos os tipos de solicitações
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTipos() throws Exception {
		
		if(tipo == TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES || tipo == TipoSolicitacao.FIM_MINTER_DINTER)
			return toSelectItens(dao.findTipoSolicitacaoFimMinterDinterPci(), "id", "descricao");
		else			
			return toSelectItens(getGenericDao().findAll(TipoSolicitacao.class), "id", "descricao");
	}
	
	/**
	 * Recupera todas as situações das solicitações
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		if (ValidatorUtil.isEmpty(listaStatus))
			return toSelectItens(StatusSolicitacao.getSituacoes(), "status", "descricao");
		
		return toSelectItens(listaStatus, "status", "descricao");
	}

	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
		checkIes = true;
		
		if(ies != null && ies.getId() != 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(ies.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	public List<SelectItem> getComboProgramas() throws Exception{
		return programas;
	}
	
	public List<SelectItem> getIesCombo() throws Exception{
		return toSelectItens(instituicoesEnsino, "id", "nmPessoa");
	}
	
	/**
	 * Retora a modalidade acadêmica
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadeAcademica() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(ProgramaModalidade.ACADEMICO, "ACADÊMICO"));
		itens.add(new SelectItem(ProgramaModalidade.PROFISSIONAL, "PROFISSIONAL"));
		return itens;
		
	}	
	
	/**
	 * Verifica se é para mostrar a data de homologação da pró-reitoria
	 * @return
	 */
	public boolean isMostrarHomologacaoProReitor(){
		
		if(ValidatorUtil.isEmpty(tipo) || !isHomologacao() || !isModuloGestaoPPG())
			return false;
		
		TipoSolicitacao tpSolicitacao = new TipoSolicitacao();
		tpSolicitacao.setId(tipo.longValue());
		
		return tpSolicitacao.isMudancaNomeCurso() || tpSolicitacao.isMudancaNomePrograma() ||
				tpSolicitacao.isInicioFuncionamentoCurso() || tpSolicitacao.isDescredenciamento() || 
				tpSolicitacao.isInicioMinterDinter() || tpSolicitacao.isFimMinterDinter() ||
				tpSolicitacao.isMudancaDataCurso() || tpSolicitacao.isFimPCI() ||
				tpSolicitacao.isMudancaArea();
	}
	
	/**
	 * Indica o tipo de veículo cadastrado
	 * 
	 * @return
	 */
	public boolean isTipoCadastroVeiculo(){
		if(tipo == null)
			return false;
		return tipo == TipoSolicitacao.CADASTRO_VEICULO;
	}
	
	/**
	 * Verifica se o tipo é mudança de nome de curso
	 * @return
	 */
	public boolean isTipoMudancaNomeCurso(){
		if(tipo == null)
			return false;
		return tipo == TipoSolicitacao.MUDANCA_NOME_CURSO;
	}
	
	/**
	 * Verifica se o tipo é mudança de nome de programa
	 * @return
	 */
	public boolean isTipoMudancaNomePrograma(){
		if(tipo == null)
			return false;
		return tipo == TipoSolicitacao.MUDANCA_NOME_PROGRAMA;
	}
	
	/**
	 * Indica o tipo de financiador cadastrado
	 * 
	 * @return
	 */
	public boolean isTipoCadastroFinanciador(){
		if(tipo == null)
			return false;
		return tipo == TipoSolicitacao.CADASTRO_FINANCIADOR;
	}
	
	/**
	 * Indica o tipo de programa de fomento cadastrado
	 * 
	 * @return
	 */
	public boolean isTipoCadastroProgramaFomentoExterno(){
		if(tipo == null)
			return false;
		return tipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO;
	}
	
	public String getDescricaoTipoSolicitacao() {
		
		if(tipo == TipoSolicitacao.DESATIVACAO_CURSO_PROGRAMA)
			return "Desativação de Curso ou Programa";
		
		if(tipo == TipoSolicitacao.MUDANCA_AREA_BASICA)
			return "Mudança de Área Básica";
		
		if(tipo == TipoSolicitacao.MUDANCA_NOME_PROGRAMA)
			return "Mudança de Nome de Programa";
		
		if(tipo == TipoSolicitacao.MUDANCA_NOME_CURSO)
			return "Mudança de Nome de Curso";
		
		if(tipo == TipoSolicitacao.MUDANCA_DATA_INICIO_CURSO)
			return "Mudança de Data de Início de Curso";
		
		if(tipo == TipoSolicitacao.CADASTRO_FINANCIADOR)
			return "Cadastro de Financiador";
		
		if(tipo == TipoSolicitacao.CADASTRO_VEICULO)
			return "Cadastro de Veículo";
		
		if(tipo == TipoSolicitacao.CADASTRO_PROGRAMA_FOMENTO_EXTERNO)
			return "Cadastro de Programa Fomento Externo";
		
		if(tipo == TipoSolicitacao.INICIO_FUNCIONAMENTO_CURSO)
			return "Início De Funcionamento De Curso";
		
		if(tipo == TipoSolicitacao.INICIO_MINTER_DINTER)
			return "Início De Minter/Dinter";
		
		if(tipo == TipoSolicitacao.FIM_MINTER_DINTER)
			return "Fim De Minter/Dinter";
		
		if(tipo == TipoSolicitacao.MUDANCA_MODALIDADE)
			return "Mudança De Modalidade";
		
		if(tipo == TipoSolicitacao.MINTER_DINTER_TURMA_FORA_SEDE)
			return "Minter/Dinter/Turma Fora De Sede";
		
		if(tipo == TipoSolicitacao.MUDANCA_NOME)
			return "Mudança De Nome De Programa/Curso";
		
		if(tipo == TipoSolicitacao.PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES)
			return "Projeto De Cooperação Entre Instituições";
		
		if(tipo == TipoSolicitacao.FIM_DE_PROJETOS_DE_COOPERACAO_ENTRE_INSTITUICOES)
			return "Fim De Projeto De Cooperação Entre Instituições";
		
		return null;
	}
	
	public IConsultadorSolicitacao<SolicitacaoCoordenador> getConsultador() {
		return consultador;
	}

	public void setConsultador(IConsultadorSolicitacao<SolicitacaoCoordenador> consultador) {
		this.consultador = consultador;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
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

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public Long getNumero() {
		return numero;
	}

	public void setNumero(Long numero) {
		this.numero = numero;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public Long getTipo() {
		return tipo;
	}

	public void setTipo(Long tipo) {
		this.tipo = tipo;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
	}

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public Integer getSituacao() {
		return situacao;
	}

	public void setSituacao(Integer situacao) {
		this.situacao = situacao;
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

	public Collection<SolicitacaoCoordenador> getSolicitacoes() {
		return solicitacoes;
	}

	public void setSolicitacoes(Collection<SolicitacaoCoordenador> solicitacoes) {
		this.solicitacoes = solicitacoes;
	}

	public boolean isDisabledTipo() {
		return disabledTipo;
	}

	public void setDisabledTipo(boolean disabledTipo) {
		this.disabledTipo = disabledTipo;
	}

	public boolean isRenderedSituacao() {
		return renderedSituacao;
	}

	public void setRenderedSituacao(boolean renderedSituacao) {
		this.renderedSituacao = renderedSituacao;
	}

	public boolean isRenderedIes() {
		return renderedIes;
	}

	public void setRenderedIes(boolean renderedIes) {
		this.renderedIes = renderedIes;
	}

	public boolean isRenderedPrograma() {
		return renderedPrograma;
	}

	public void setRenderedPrograma(boolean renderedPrograma) {
		this.renderedPrograma = renderedPrograma;
	}

	public boolean isRenderedTipoSolicitacao() {
		return renderedTipoSolicitacao;
	}

	public void setRenderedTipoSolicitacao(boolean renderedTipoSolicitacao) {this.renderedTipoSolicitacao = renderedTipoSolicitacao;}

	public boolean isRenderedModalidade() {return renderedModalidade;}

	public void setRenderedModalidade(boolean renderedModalidade) {
		this.renderedModalidade = renderedModalidade;
	}

	public boolean isHomologacao() {
		return homologacao;
	}

	public void setHomologacao(boolean homologacao) {
		this.homologacao = homologacao;
	}

	public boolean isView() {
		return view;
	}

	public void setView(boolean view) {
		this.view = view;
	}

	public Integer getSituacaoAux() {
		return situacaoAux;
	}

	public void setSituacaoAux(Integer situacaoAux) {
		this.situacaoAux = situacaoAux;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public List<InstituicaoEnsino> getInstituicoesEnsino() {
		return instituicoesEnsino;
	}

	public void setInstituicoesEnsino(List<InstituicaoEnsino> instituicoesEnsino) {
		this.instituicoesEnsino = instituicoesEnsino;
	}

	public boolean isDisabledIes() {
		return disabledIes;
	}

	public void setDisabledIes(boolean disabledIes) {
		this.disabledIes = disabledIes;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public Long getModalidade() {
		return modalidade;
	}

	public void setModalidade(Long modalidade) {
		this.modalidade = modalidade;
	}

	public boolean isDisabledArea() {
		return disabledArea;
	}

	public void setDisabledArea(boolean disabledArea) {
		this.disabledArea = disabledArea;
	}

	public boolean isCheckFinanciador() {
		return checkFinanciador;
	}

	public void setCheckFinanciador(boolean checkFinanciador) {
		this.checkFinanciador = checkFinanciador;
	}

	public String getFinanciador() {
		return financiador;
	}

	public void setFinanciador(String financiador) {
		this.financiador = financiador;
	}

	public boolean isCheckProgFomento() {
		return checkProgFomento;
	}

	public void setCheckProgFomento(boolean checkProgFomento) {
		this.checkProgFomento = checkProgFomento;
	}

	public String getProgramaFomento() {
		return programaFomento;
	}

	public void setProgramaFomento(String programaFomento) {
		this.programaFomento = programaFomento;
	}

	public String getProgFomentoBusca() {
		return progFomentoBusca;
	}

	public void setProgFomentoBusca(String progFomentoBusca) {
		this.progFomentoBusca = progFomentoBusca;
	}
	
	public String getTipoFinanciador() {
		return tipoFinanciador;
	}

	public void setTipoFinanciador(String tipoFinanciador) {
		this.tipoFinanciador = tipoFinanciador;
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

	public List<StatusSolicitacao> getListaStatus() {
		return listaStatus;
	}

	public void setListaStatus(List<StatusSolicitacao> listaStatus) {
		this.listaStatus = listaStatus;
	}

	public boolean isRetorno() {
		return retorno;
	}

	public void setRetorno(boolean retorno) {
		this.retorno = retorno;
	}
	
}
