package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dao.TelefoneDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.Telefone;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.coletaonline.dao.ManualDao;
import br.gov.capes.sucupira.coletaonline.dominio.Manual;
import br.gov.capes.sucupira.coletaonline.dominio.TipoManual;
import br.gov.capes.sucupira.coletaonline.jsf.CadastrarPessoa;
import br.gov.capes.sucupira.gestaoppg.dao.CoordenadorProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.CoordenadorPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.ProReitor;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.PropostaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaIesTelefone;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.negocio.CalendarioPropostaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupira.publico.jsf.SolicitacoesMBean;
import br.gov.capes.sucupirabase.jsf.PortalPublicoMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.jsf.LoginMBean;

/**
 * Responsável por realizar as operações que envolve a solicitação de proposta de 
 * novo programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class SolicitacaoPropostaProgramaMBean extends PortalPublicoMBean<PropostaPrograma>{
	
	public final static String INDEX_PROPOSTA = "/public/solicitacoes/index";
	
	public final static String CADASTRAR = "/public/proposta/formProposta";
	
	public final static String COMPROVANTE_PARCIAL = "/public/proposta/comprovanteParcialProposta";
	
	public final static String LOGIN_PROPOSTA = "/restrito/solicitacoes/loginPublico.xhtml";
	
	public final static String FORM_ALTERAR_SENHA = "/public/proposta/alterarSenhaProposta";
	
	public final static String VISUALIZAR = "/public/proposta/viewProposta";
	
	public final static String MENU_PROPOSTA = "/public/proposta/menu_proposta";
	
	public final static String IMPRESSAO_COMPROVANTE_PARCIAL = "/public/proposta/comprovanteParcialImpressao";
	
	public final static String INDEX_SOLICITACAO = "/public/proposta/index_solicitacoes";
	
	public final static String LISTAGEM = "/public/proposta/listaPropostas";
	
	public final static String INDEX = "/public/index";
	
	/** Responsável pela as validações de regra de negócio referente a proposta de programa */
	@EJB
	private ProcessadorPropostaPrograma processador;
	
	@EJB
	private ProcessadorAvaliacaoHelper avaliacaoHelper;
	
	/** Valida as informações referente a CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pela consulta de proposta de programa */
	@Inject
	private PropostaProgramaDao dao;
	
	/** Representa as consultas às consultas gerais referentes as propostas */
	@Inject
	private PropostaMBean propostaMBean;
	
	/**  Responsável por realizar a autenticação do usuário */
	@Inject
	private LoginMBean loginMBean;
	
	/** Responsável pelo cadastro de pessoa */
	@Inject
	private CadastrarPessoa componente;
	
	@Inject
	private SolicitacoesMBean solicitacao;
	
	/** Responsável pelas ações de calendário */
	private CalendarioModalidadePrograma calendario;
	private CalendarioModalidadePrograma calendarioAcademico;
	private CalendarioModalidadePrograma calendarioProfissional;
	
	/** Indica o pró-reitor da instituição selecionada */
	private ProReitor proReitor;
	
	/** Indica se a proposta corresponde a um novo curso */
	private Boolean novoCurso;
	
	/** Indica os programas da instituição selecionada */
	private List<Programa> programas;
	
	/** Indica o título da operação */
	private String titulo;
	
	/** Indica as propostas do coordenador */
	private Map<InstituicaoEnsino, List<PropostaPrograma>> propostas;
	
	/** Indica as propostas de diligência */
	private Map<InstituicaoEnsino, List<AbstractDiligencia>> diligenciasProposta;
	
	private Manual manual;
	
	/**
	 * Construtor padrão
	 */
	public SolicitacaoPropostaProgramaMBean(){
		reset();
		manual = getManualAPCN();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = new PropostaPrograma();
		obj.inicializaDados();
		
		inicializaPessoa();
		
		titulo = "";
		
		novoCurso = null;
		
		proReitor = new ProReitor();
		proReitor.inicializaDados();
		
		calendario = new CalendarioModalidadePrograma();
		calendarioAcademico = new CalendarioModalidadePrograma();	
		calendarioProfissional = new CalendarioModalidadePrograma();
		
		programas = new ArrayList<Programa>();
		
		manual = new Manual();
	}
	
	/**
	 * Responsável por realizar o login nas propostas
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logon() throws Exception{
		loginMBean.logon();
		
		if(!ValidatorUtil.isEmpty(getUsuarioPublico()))
			return listarPropostas();
		else
			return null;
	}
	
	/**
	 * Responsável por realizar o logout das propostas
	 * 
	 * @return
	 * @throws Exception
	 */
	public String logout() throws Exception{
		loginMBean.logout();
		return INDEX_PROPOSTA;
	}
	
	/**
	 * Inicializa os dados da pessoa
	 */
	public void inicializaPessoa(){
		obj.setPessoa(new PessoaFisica());
		obj.getPessoa().setPais(new Pais());
		obj.getPessoa().setIdentificadorRegistrado(new IdentificadorRegistrado());
		obj.getPessoa().getIdentificadorRegistrado().setTipoIdentificadorRegistrado(
				new TipoIdentificadorRegistrado(TipoIdentificadorRegistrado.CPF));
		obj.getPessoa().setTelefone(new Telefone());
		obj.getPessoa().setCorreioEletronico(new CorreioEletronico());
	}
	
	/**
	 * Método que inicializa o componente pessoa para utilização na solicitação da proposta
	 */
	private void carregarComponentePessoa() throws DAOException{
		componente.reset();
		componente.setBuscarCorporativo(true);
		
	}
	
	public void carregaSubmissaoProposta() throws DAOException {
		String modalidade = getParameter("modalidade");
		if (modalidade != null) {
			if (modalidade.equalsIgnoreCase("academico") || modalidade.equalsIgnoreCase("academica")) {
				preCadastrarAcademico();
			} else if (modalidade.equalsIgnoreCase("profissional")) {
				preCadastrarProfissional();
			}
		}
		
	}
	
	/**
	 * Responsável por iniciar o cadastro de uma solicitação de proposta acadêmica
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preCadastrarAcademico() throws DAOException{
		reset();
		carregarComponentePessoa();
		calendario = (CalendarioModalidadePrograma) getCalendarioAcademicoVigenteProposta();
		manual = getDao(ManualDao.class).findUltimoManualByTipoManual(TipoManual.MANUAL_APCN);
		
		if(ValidatorUtil.isEmpty(calendario)){
			addMensagemErro("Não existe um calendário de proposta vigente.");
			return null;
		}
		
		if(CalendarUtil.descartarHoras(new Date()).after(calendario.getCalendario().getDataFinal())){
			addMensagemErro("O período para o cadastro de cursos novos já foi finalizado.");
			return redirect(INDEX_PROPOSTA);
		}
		
		iniciarOperacao();
		return redirect(CADASTRAR);
	}
	
	/**
	 * Responsável por iniciar o cadastro de uma solicitação de proposta profissional
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preCadastrarProfissional() throws DAOException{
		reset();
		carregarComponentePessoa();
		calendario = (CalendarioModalidadePrograma) getCalendarioProfissionalVigenteProposta();
		
		if(ValidatorUtil.isEmpty(calendario)){
			addMensagemErro("Não existe um calendário de proposta vigente.");
			return null;
		}
		
		if(CalendarUtil.descartarHoras(new Date()).after(calendario.getCalendario().getDataFinal())){
			addMensagemErro("O período para o cadastro de cursos novos já foi finalizado.");
			return redirect(INDEX_PROPOSTA);
		}
		
		iniciarOperacao();
		return redirect(CADASTRAR);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws Exception 
	 */
	private boolean validate() throws Exception{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getIntituicaoEnsino().getInstituicao(), "Instituição de Ensino", lista);
		
		if(novoCurso == null){
			lista.addErro("Proposta corresponde a um novo curso vinculado a programa: Selecione SIM ou NÃO.");
		}else{
			if(novoCurso){
				ValidatorUtil.validateRequired(obj.getPrograma(), "Programa", lista);
			}else{
				ValidatorUtil.validateRequired(obj.getNomePrograma(), "Programa", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado(), "Tipo do Documento", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), "Número do Documento", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getNmPessoa(), "Nome", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getDtNascimento(), "Data de Nascimento", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getTpGenero(), "Sexo", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getPais(), "Nacionalidade", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getTelefone().getCdArea(), "Telefone(DDD)", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getTelefone().getNrTelefone(), "Telefone(Número)", lista);
				ValidatorUtil.validateRequired(obj.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), "E-mail Institucional", lista);
				
				if(!ValidatorUtil.isEmpty(obj.getPessoa().getCorreioEletronico().getDsCorreioEletronico()))
					ValidatorUtil.validateEmail(obj.getPessoa().getCorreioEletronico().getDsCorreioEletronico(), lista);

				if(!ValidatorUtil.isEmpty(obj.getNomePrograma())){
					if(StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Mestrado")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Doutorado")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Programa")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Pós-Graduação")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Curso de")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Programa de")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Profissional")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Acadêmico")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Profissionalizante")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Doutorado acadêmico em")
						||StringUtil.containsIgnoreCase(obj.getNomePrograma(), "Mestrado acadêmico em") ) {
						lista.addErro("Não são permitidas propostas que contenham como parte do nome as seguintes palavras: "
								+ "'Mestrado', 'Doutorado', 'Programa', 'Pós-Graduação', 'Curso de', 'Programa de', 'Profissional', 'Acadêmico'" 
								+ "'Profissionalizante', 'Doutorado acadêmico em', 'Mestrado acadêmico em'.");
							
					}
				}
			}
			
			if(!lista.isEmpty()){
				addMensagens(lista);
				return false;
			}
			
			CoordenadorPrograma coordenador = getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(
					obj.getPrograma().getId(), obj.getIntituicaoEnsino().getInstituicao().getId());
			
			if(lista.isEmpty() && isCursoNovo())
				confirm.validate(coordenador.getPessoa(), lista);
			
		}
		addMensagens(lista);
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Método responsável por validar se o Coordenador possui propostas associadas no calendário em que o mesmo está tentando fazer uma submissão
	 * de curso novo.
	 * 
	 * @return
	 */
	public boolean mostrarContinuar() {
		if (getDao(PropostaProgramaDao.class).findQuantidadePropostasByPessoa(obj.getPessoa().getId(), calendario.getCalendario().getId()) > 0)
			return true;
		return false;
	}
	
	/**
	 * Responsável por cadastrar uma proposta de programa
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		try {
			if(!validate())
				return null;
			
			if(ValidatorUtil.isEmpty(obj)){
				obj.setCalendario(calendario.getCalendario());
				obj.setModalidade(calendario.getModalidade());
			}
			
			processador.cadastrar(obj);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Proposta de Programa");
			
			addMensagemAviso("Informamos a criação da Proposta " + obj.getNumero() + "/" + obj.getAno() + ". "
					+ "O preenchimento da proposta deve ser realizado pelo Módulo APCN >> Minhas Propostas.");
			
			addMensagemAviso("Este é o comprovante de sua proposta de solicitação de cursos novos. Guarde-o ou imprima-o, " +
					"pois ele contém os dados essenciais para sua proposta como o número e o ano, " +
					"os quais são necessários para alteração e acompanhamento da proposta. Uma cópia deste comprovante " +
					"foi enviada para o e-mail informado no cadastro.");
			
			if(ValidatorUtil.isNotEmpty(obj.getPrograma()))
				addMensagemAviso("A lista de docentes da proposta está sendo copiada. Aguarde você receberá um e-mail quando sua lista ficar pronta.");
			
			finalizarOperacao();
			
			return redirect(COMPROVANTE_PARCIAL);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Método responsável pela visualização do comprovante parcial
	 * 
	 * @return
	 */
	public String imprimirComprovanteParcial(){
		return redirect(IMPRESSAO_COMPROVANTE_PARCIAL);
	}
	
	/**
	 * Responsável por continuar o cadastro de uma solicitação de proposta
	 * 
	 * @return
	 * @throws ArqException 
	 */
	public String continuarCadastro() throws ArqException{
		if (ValidatorUtil.isNotEmpty(getUsuarioPublico())) {
			if (getUsuarioPublico().getPessoaFisica().getId() == obj.getPessoa().getId()) {
				iniciarOperacao();
				obj.inicializaListas();
				
				/* Carrega os dados das instituições de ensino. */
				obj.setInstituicoes(getGenericDao().findByField(PropostaInstituicaoEnsino.class, "proposta.id", obj.getId()));
				
				return propostaMBean.iniciar(obj);
			}
		}
		
		return solicitacao.iniciarPropostaAPCN();
	}
	
	/**
	 * Responsável por recuperar alguns dados pessoais dos docentes
	 * 
	 * @return
	 */
	public void recuperaDadosPessoaisDocentes(PropostaPrograma propPrograma){
		if(!ValidatorUtil.isEmpty(propPrograma.getDocentes())){
			Collection<Long> idsPessoa = new ArrayList<Long>();

			for(PropostaDocente d : propPrograma.getDocentes())
				idsPessoa.add(d.getPessoa().getId());

			Map<Long, IdentificadorRegistradoPre> identificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);
			Map<Long, List<NomeAbntPre>> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoas(idsPessoa);

			for(PropostaDocente d : propPrograma.getDocentes()){
				d.getPessoa().setIdentificador(identificadores.get(d.getPessoa().getId()));
				d.getPessoa().setNomesAbreviados(abreviaturas.get(d.getPessoa().getId()));
			}
		}
	}
	
	/**
	 * Responsável redirecionar para a página de autenticação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String iniciarListagem(){
		reset();
		titulo = "Minhas Propostas";
		return redirect(LOGIN_PROPOSTA);
	}
	
	/**
	 * Responsável por listar as propostas de um coordenador
	 * 
	 * @return
	 * @throws ArqException 
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	private String listarPropostas() throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{
		propostas = dao.findByPessoa(getUsuarioPublico().getId());
		
		diligenciasProposta = getDao(DiligenciaPropostaDao.class).findDiligenciasByCoordProposta(getUsuarioPublico().getId());
		
		if(ValidatorUtil.isEmpty(propostas) && ValidatorUtil.isEmpty(diligenciasProposta)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		}
		
		return redirect(INDEX_SOLICITACAO);
	}
	
	public void carregaPropostaUsuario(){
		propostas = dao.findByPessoa(getUsuarioPublico().getId());
	}
	
	public List<InstituicaoEnsino> getInstituicoesProposta(){
		if (ValidatorUtil.isNotEmpty(propostas)){
			return new ArrayList<InstituicaoEnsino>(propostas.keySet());
		}
		return new ArrayList<InstituicaoEnsino>();
	}
	
	public List<PropostaPrograma> getPropostasInstituicao(InstituicaoEnsino ies){
		if (propostas.containsKey(ies)){
			return propostas.get(ies);
		}
		return new ArrayList<PropostaPrograma>();
	}
	
	/**
	 * Responsável por redirecionar para o serviço do segurança para que altere a senha
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String getAlterarSenha() throws DAOException{
		return loginMBean.getEnderecoServicoAlterarSenha();
	}
	
	/**
	 * Responsável por selecionar uma proposta para continuar seu preenchimento
	 * 
	 * @param proposta
	 * @return
	 * @throws ArqException
	 * @throws ParseException 
	 */
	public String selecionarProposta(PropostaPrograma proposta) throws ArqException, ParseException{
		
		if(proposta.getSituacao().getTipo().isEnviada()){
			addMensagemAviso("Esta proposta já foi enviada anteriormente. " +
					"Aguarde a finalização do processo ou o seu retorno para reenvio.");
			return redirect(MENU_PROPOSTA);
		}
		
		if (proposta.getSituacao().getTipo().isEmDiligenciaTecnica() 
				&& !avaliacaoHelper.isPermiteResponderDiligenciaTecnica(proposta)){
			
			addMensagemErro("O prazo para resposta da diligência técnica solicitado a sua proposta foi expirado. " +
					"A plataforma automaticamente encaminhará seu caso para análise da CAPES.");
			return null;
		}
		
		titulo = "Continuar Cadastro de Novos Cursos";
		
		recuperaDadosProposta(CloneUtil.cloneCloneable(proposta));
		
		if(!validaCalendario(proposta))
			return null;
		
		return continuarCadastro();
	}
	
	/**
	 * Método que realiza validação relativa ao calendário na proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws ParseException 
	 * @throws DAOException 
	 */
	private boolean validaCalendario(PropostaPrograma proposta) throws DAOException {
		String msg = "Não é possível acessar a solicitação, pois o prazo de envio para a " +
				"proposta de cursos novos foi encerrada.";
		ListaMensagemNegocio erros = CalendarioPropostaHelper.
				validaPeriodoCalendarioSubmissaoProposta(proposta, msg);
		
		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return false;
		}
		return true;
	}
	/**
	 * Responsável por recuperar os dados necessários de uma proposta para continuar seu cadastro
	 * 
	 * @throws DAOException 
	 */
	private void recuperaDadosProposta(PropostaPrograma proposta) throws DAOException{
		obj = proposta;
		
		/* Recupera dados da instituição vinculada a proposta de programa. */
		obj.setIntituicaoEnsino(getDao(PropostaInstituicaoEnsinoDao.class).findPrincipalByProposta(obj.getId()));
		
		if(obj.getIntituicaoEnsino() != null){
			/* Recupera os dados do pró-reitor da instituição. */
			proReitor = getDao(ProReitorDao.class).findByIes(obj.getIntituicaoEnsino().getInstituicao().getId());
		}
		
		/* Indcia se é uma proposta de novo curso ou não. */
		novoCurso = ValidatorUtil.isEmpty(obj.getPrograma()) ? false : true;
		
		/* Recupera os dados do coordenador do prorgama. */
		obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findCPFouPassaporteByPessoa(obj.getPessoa().getId()));
		
		obj.getPessoa().setTelefone(getDao(TelefoneDao.class).findUltimoTelefoneByPessoa(obj.getPessoa().getId()));
		
		obj.getPessoa().setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(obj.getPessoa().getId()));
	}
	
	/**
	 * Método que verifica se existe pro-reitor para a instituicao
	 */
	public boolean isEmptyProReitor(){
		return ValidatorUtil.isEmpty(proReitor);
	}
	
	/**
	 * Responsável por carregar os dados da instituição de ensino selecionada
	 * 
	 * @param a
	 * @throws DAOException 
	 */
	public void selecionaIes(AjaxBehaviorEvent e) throws DAOException{
		obj.getIntituicaoEnsino().setInstituicao(getGenericDao().findByPrimaryKey(obj.getIntituicaoEnsino().getInstituicao()));
		
		obj.setPrograma(new Programa());
		programas = getDao(ProgramaDao.class).findByIesModalidade(obj.getIntituicaoEnsino().getInstituicao().getId(), calendario.getModalidade().getId());
		proReitor = getDao(ProReitorDao.class).findByIes(obj.getIntituicaoEnsino().getInstituicao().getId());
		
		obj.getIntituicaoEnsino().setEndereco(getDao(EnderecoFisicoDao.class).
				findEnderecoFisicoPrincipalByPessoa(obj.getIntituicaoEnsino().getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
		
		obj.getIntituicaoEnsino().setEmail(getDao(CorreioEletronicoDao.class).
				findProjetadoByPessoa(obj.getIntituicaoEnsino().getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));

		
		
		
		PropostaInstituicaoEnsino pie = ((PropostaInstituicaoEnsino)obj.getIntituicaoEnsino());
		
		if(ValidatorUtil.isEmpty( pie.getTelefoneIes()) ) {			
			pie.setTelefoneIes(new PropostaIesTelefone());			
		}
		
		pie.getTelefoneIes().setTelefone(getDao(TelefoneDao.class).
				findUltimoTelefoneByPessoa(obj.getIntituicaoEnsino().getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
		
		if(isEmptyProReitor()){
			addMensagemErroAjax(" Prezado(a) senhor(a), não foi possível criar uma proposta para esta IES, pois essa instituição não possui um pró-reitor cadastrado. " +
								"Encaminhe as informações descritas no Manual APCN para o endereço eletrônico " +
								"cadastroies@capes.gov.br para regularizar a situação e proceder com a submissão da proposta.", e.getComponent().getClientId());
			return;
		}
	}
	
	/**
	 * Responsável por carregar os programas de uma instituição de ensino caso seja 
	 * selecionado novo curso
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void selecionaNovoCurso(ValueChangeEvent e) throws DAOException{
		novoCurso = (Boolean)e.getNewValue();
		
		if(novoCurso == null)
			return;
		
		if(novoCurso){
			obj.setPrograma(new Programa());
			if(!ValidatorUtil.isEmpty(obj.getIntituicaoEnsino().getInstituicao()))
				programas = getDao(ProgramaDao.class).findByIesModalidade(obj.getIntituicaoEnsino().getInstituicao().getId(), calendario.getModalidade().getId());
			obj.setNomePrograma(new String());
		}else{
			obj.setNomePrograma(new String());
			obj.setPrograma(new Programa());
		}
		
		inicializaPessoa();
	}
	
	/**
	 * Responsável por carregar os dados do coordenador do programa selecionado
	 * 
	 * @throws DAOException
	 */
	public void selecionaPrograma(AjaxBehaviorEvent e) throws DAOException{
		inicializaPessoa();
		
		obj.setPrograma(getDao(ProgramaDao.class).findByPrimaryKey(obj.getPrograma()));
		
		if(ValidatorUtil.isEmpty(obj.getPrograma()))
			obj.setPrograma(new Programa());
		
		CoordenadorPrograma coordenador = getDao(CoordenadorProgramaDao.class).findCoordenadorVigenteByProgramaIes(
				obj.getPrograma().getId(), obj.getIntituicaoEnsino().getInstituicao().getId());
		
		if(!ValidatorUtil.isEmpty(coordenador)){
			obj.setPessoa(coordenador.getPessoaFisica());
			
			obj.getPessoa().setIdentificadorRegistrado(getDao(IdentificadorRegistradoDao.class).findCPFouPassaporteByPessoa(coordenador.getPessoa().getId()));
			
			obj.getPessoa().setTelefone(getDao(TelefoneDao.class).findUltimoTelefoneByPessoa(coordenador.getPessoa().getId()));
			
			obj.getPessoa().setEmail(getDao(CorreioEletronicoDao.class).findEmailPrincipal(coordenador.getPessoa().getId()));
			obj.getPessoa().setCorreioEletronico(new CorreioEletronico(obj.getPessoa().getEmail()));
		}
		else if(obj.getPrograma().getId() > 0){
			addMensagemErroAjax("O programa selecionado não possui coordenador.", e.getComponent().getClientId());
			return;
		}
	}
	
	@Override
	public String cancelar(){
		return INDEX;
	}
	
	public String minhasPropostas() throws Exception{
		finalizarOperacao();
		
		titulo = "Minhas Propostas";
		
		if(existeUsuarioPublicoLogado())
			return listarPropostas();
		else
			return redirect(LOGIN_PROPOSTA);
	}
	
	/**
	 * Responsável por selecionar o tipo do documento do coordenador a ser cadastrado
	 */
	public void selecionaTipoDocumento(){
		obj.getPessoa().setId(0);
		obj.getPessoa().getIdentificadorRegistrado().setNumeroIdentificadorRegistrado("");
		obj.getPessoa().setNmPessoa("");
		obj.getPessoa().setDtNascimento(null);
		obj.getPessoa().setTpGenero("");
		obj.getPessoa().setPais(new Pais());
	}
	
	/**
	 * Responsável por carregar os dados do coordenador caso exista uma pessoa com o 
	 * número do documento informado
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void carregaDadosPessoa(AjaxBehaviorEvent e) throws DAOException{
		PessoaFisica pessoa = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
				obj.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(), 
				obj.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
		
		if(!ValidatorUtil.isEmpty(pessoa)){
			obj.getPessoa().setId(pessoa.getId());
			obj.getPessoa().setNmPessoa(pessoa.getNmPessoa());
			obj.getPessoa().setDtNascimento(pessoa.getDtNascimento());
			obj.getPessoa().setTpGenero(pessoa.getTpGenero());
			obj.getPessoa().setPais(pessoa.getPais());
			obj.getPessoa().setEmail("");
		}else{
			obj.getPessoa().setId(0);
			obj.getPessoa().setNmPessoa("");
			obj.getPessoa().setDtNascimento(null);
			obj.getPessoa().setTpGenero("");
			obj.getPessoa().setPais(new Pais());
			obj.getPessoa().setEmail("");
		}
	}
	
	public Manual getManualAPCN(){
		return getDao(ManualDao.class).findUltimoManualByTipoManual(TipoManual.MANUAL_APCN);
	}
	
	/**
	 * Indica a descrição do calendário acadêmico que aparecerá apenas na página 
	 * inicial do portal público
	 * 
	 * @return
	 */
	public String getDescricaoCalendarioAcademico(){
		return "<b>" + calendarioAcademico.getCalendario().getDescricaoPeriodo() + "</b> <br/> " + 
				calendarioAcademico.getCalendario().getEvento().getDenominacao() + " (" + 
				calendarioAcademico.getModalidade().getNome() + ")";
	}
	
	/**
	 * Indica a descrição do calendário profissional que aparecerá apenas na página 
	 * inicial do portal público
	 * 
	 * @return
	 */
	public String getDescricaoCalendarioProfissional(){
		return "<b>" + calendarioProfissional.getCalendario().getDescricaoPeriodo() + "</b> <br/>  " + 
				calendarioProfissional.getCalendario().getEvento().getDenominacao() + " (" + 
				calendarioProfissional.getModalidade().getNome() + ")";
	}
	
	/**
	 * Indica se existe calendário vigente para abertura de proposta acadêmica
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean isCalendarioAcademicoVigente() throws DAOException{
		calendarioAcademico = (CalendarioModalidadePrograma) getCalendarioAcademicoVigenteProposta();
		return !ValidatorUtil.isEmpty(calendarioAcademico);
	}
	
	/**
	 * Indica se existe calendário vigente para abertura de proposta profissional
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean isCalendarioProfissionalVigente() throws DAOException{
		calendarioProfissional = (CalendarioModalidadePrograma) getCalendarioProfissionalVigenteProposta();
		return !ValidatorUtil.isEmpty(calendarioProfissional);
	}
	
	public boolean isMestradoAcademico(){
		return calendario.getModalidade().getId() == ProgramaModalidade.ACADEMICO;
	}
	
	/**
	 * Verifica se é a continuação do cadastro de uma proposta de programa
	 * 
	 * @return
	 */
	public boolean isContinuarCadastro(){
		return isAlterar();
	}
	
	/**
	 * Verifica se existe coordenador para o programa selecionado
	 * 
	 * @return
	 */
	public boolean isExisteCoordenador(){
		return !ValidatorUtil.isEmpty(obj.getPrograma()) && !ValidatorUtil.isEmpty(obj.getPessoa());
	}
	
	/**
	 * Verifica se uma instituição de ensino foi selecionada
	 * 
	 * @return
	 */
	public boolean isIesEmpty(){
		return ValidatorUtil.isEmpty(obj.getIntituicaoEnsino().getInstituicao());
	}
	
	/**
	 * Verifica se existe uma pessoa com o número do documento informado
	 * 
	 * @return
	 */
	public boolean isExistePessoa(){
		return !ValidatorUtil.isEmpty(obj.getPessoa());
	}
	
	/**
	 * Indica que o documento da pessoa é Cpf
	 * 
	 * @return
	 */
	public boolean isCpf(){
		if(!ValidatorUtil.isEmpty(obj.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado()))
			return obj.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF();
		return false;
	}
	
	/**
	 * Indica que o documento da pessoa é passaporte
	 * 
	 * @return
	 */
	public boolean isPassaporte(){
		if(!ValidatorUtil.isEmpty(obj.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado()))
			return obj.getPessoa().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isPassaporte();
		return false;
	}
	
	public Collection<SelectItem> getProgramas() throws Exception{
		return toSelectItens(programas, "id", "descricao");
	}
	
	public String getNomeUsuario(){
		return ValidatorUtil.isEmpty(getUsuarioPublico()) ? "" : getUsuarioPublico().getNome();
	}

	public void carregarEmail(AjaxBehaviorEvent e) {
		if (obj.getPessoa() != null){
			obj.getPessoa().setCorreioEletronico(new CorreioEletronico());
			if (ValidatorUtil.isNotEmpty(obj.getPessoa().getNmPessoa())){
				CorreioEletronico email = getDao(CorreioEletronicoDao.class).findProjetadoByPessoaFinalidade(obj.getPessoa().getId(), TipoFinalidadeEndereco.CONTATO);
				if (ValidatorUtil.isNotEmpty(email))
					obj.getPessoa().setCorreioEletronico(email);
				else
					addMensagemErroAjax("O usuário deve entrar em contato com a Central de Atendimento ao Usuário pelo telefone (61) 2022-6830 para realizar o cadastro do e-mail.",e.getComponent().getClientId());
			} else if (obj.getPessoa().getId() == 0 && ValidatorUtil.isNotEmpty(obj.getPessoa().getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
				addMensagemErroAjax("Não foi encontrado usuário para os dados informados.",e.getComponent().getClientId());
		} 
	}
	
	/**
	 * Método responsável por redirecionar o fluxo para a tela de login do portal público
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String continuarProposta() throws Exception {
		if(existeUsuarioPublicoLogado()) {
			if (getUsuarioPublico().getPessoaFisica().equals(obj.getPessoa())) {
				solicitacao.setTitulo("Minhas Propostas de Cursos Novos");
				return listarPropostas();
			} else
				solicitacao.logout();
		}
		return solicitacao.iniciarPropostaAPCN();
	}
	
	public ProReitor getProReitor() {
		return proReitor;
	}

	public void setProReitor(ProReitor proReitor) {
		this.proReitor = proReitor;
	}

	public Boolean getNovoCurso() {
		return novoCurso;
	}

	public void setNovoCurso(Boolean novoCurso) {
		this.novoCurso = novoCurso;
	}
	
	public boolean isCursoNovo(){
		return novoCurso != null && novoCurso;
	}
	
	public boolean isProgramaNovo(){
		return novoCurso != null && !novoCurso;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public CalendarioModalidadePrograma getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioModalidadePrograma calendario) {
		this.calendario = calendario;
	}

	public Map<InstituicaoEnsino, List<PropostaPrograma>> getPropostas() {
		return propostas;
	}

	public void setPropostas(
			Map<InstituicaoEnsino, List<PropostaPrograma>> propostas) {
		this.propostas = propostas;
	}

	public String getLogin() {
		return loginMBean.getLogin();
	}

	public void setLogin(String login) {
		loginMBean.setLogin(login);
	}

	public String getSenha() {
		return loginMBean.getSenha();
	}

	public void setSenha(String senha) {
		loginMBean.setSenha(senha);
	}

	public Map<InstituicaoEnsino, List<AbstractDiligencia>> getDiligenciasProposta() {
		return diligenciasProposta;
	}

	public void setDiligenciasProposta(
			Map<InstituicaoEnsino, List<AbstractDiligencia>> diligenciasProposta) {
		this.diligenciasProposta = diligenciasProposta;
	}

	public Manual getManual() {
		return manual;
	}

	public void setManual(Manual manual) {
		this.manual = manual;
	}

}