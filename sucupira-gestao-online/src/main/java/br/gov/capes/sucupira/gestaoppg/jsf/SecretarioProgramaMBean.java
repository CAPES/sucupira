package br.gov.capes.sucupira.gestaoppg.jsf;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaAdapter;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.IdentificadorRegistradoDao;
import br.gov.capes.corporativo.dao.PessoaDao;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.IdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.PapelPessoa;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.service.ServicoPessoa;
import br.gov.capes.sucupira.coletaonline.dao.DocenteDao;
import br.gov.capes.sucupira.coletaonline.jsf.AbstractCadastroPessoaMBean;
import br.gov.capes.sucupira.coletaonline.jsf.AutocompleteMBean;
import br.gov.capes.sucupira.coletaonline.jsf.ComponenteCadastroPessoa;
import br.gov.capes.sucupira.coletaonline.jsf.ComponenteCadastroPessoaMBean;
import br.gov.capes.sucupira.coletaonline.jsf.PessoaHelper;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaInstituicaoEnsinoDao;
import br.gov.capes.sucupira.gestaoppg.dao.SecretarioProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsinoTelefone;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SecretarioPrograma;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoSituacao;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorSecretarioPrograma;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;

@Named
@ConversationScoped
public class SecretarioProgramaMBean extends AbstractCadastroPessoaMBean<SecretarioPrograma>
		implements Serializable, ComponenteCadastroPessoa {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	/** Componente cadastro de pessoas. */
	@Inject
	private ComponenteCadastroPessoaMBean componenteCadastroPessoas;

	/** Páginas referentes ao coordenador de programa */
	public final static String CADASTRAR = "/gestaoppg/secretarioPrograma/formSecretarioPrograma";
	public final static String LISTAGEM = "/gestaoppg/secretarioPrograma/listaSecretarioPrograma";
	public final static String VIEW = "/gestaoppg/secretarioPrograma/viewSecretarioPrograma";

	/** Indica o processador de coordenador de programa */
	@EJB
	private ProcessadorSecretarioPrograma processador;

	/** Indica as consultas em relação ao coordenador de programa */
	@Inject
	private SecretarioProgramaDao secretarioProgramaDao;

	@Inject
	private ServicoPessoa servicoPessoa;

	/** Indica os secretarios encontrados na consulta. */
	private List<SecretarioPrograma> secretarios;

	/** Marcadores para os filtros da consulta. */
	private boolean checkPrograma = true;

	private boolean checkInstituicao = true;

	private boolean checkSecretario, checkPeriodo;

	private boolean programaEmRede;

	private boolean isProgramaAtivo;
	
	private List<ProgramaInstituicaoEnsino> programasIes;

	/** Variáveis usadas como filtros para listagem dos secretarios */
	private InstituicaoEnsino iesConsulta;
	private List<SelectItem> programas;
	private List<SelectItem> comboIes;
	private ProgramaAdapter programaConsulta;
	private String nomeSecretario;

	private Date dataInicial, dataFinal;

	/**
	 * Atributo que é populado caso a consulta seja realizada apenas pelo filtro de
	 * programa, e o mesmo seja em rede
	 */
	private ProgramaInstituicaoEnsino piesPrincipalConsulta;

	/** Variáveis passadas para a consulta no DAO */
	private Long idIesConsulta;
	private Long idProgramaConsulta;
	private String nomeConsulta;
	private Date dataInicialConsulta;
	private Date dataFinalConsulta;

	private Long modalidade;

	/** Variáveis usadas no cadastro de um coordenador */
	private InstituicaoEnsino instituicaoEnsino;
	private List<SelectItem> programasCadastro;
	private SecretarioPrograma coordenadorAtual;
	private boolean usuarioProReitor;
	private ProgramaInstituicaoEnsinoTelefone faxProgramaIes;
	private LinkedHashMap<Long, List<SecretarioPrograma>> mapSecretarios;

	/** Map que agrupa os secretarios pelo programa */
	private HashMap<Long, List<SecretarioPrograma>> mapSecretariosByPrograma;

	/**
	 * Mapa indica se o programa deve ser exibido na tela, ou se ja tem alguma
	 * coordenação exibida para este programa
	 */
	private HashMap<Long, Boolean> mapMostrarPrograma;

	/** Variável criada para poder validar a data fim com formato inválido */
	private String dataFim;

	private List<HashMap<String, Object>> dadosInstituicoesVisualizar;

	private IdentificadorRegistrado identificadorRegistradoSecretario;

	private CorreioEletronico correioEletronicoSecretario;

	private boolean disableDados;

	private boolean isAlteracao;

	private int contador = 0;
	private boolean exibirBuscaPorEmail;

	/** Componente de paginação. */
	@Inject
	private ControladorPaginacaoListagem componentePaginacao;

	public ComponenteCadastroPessoaMBean getComponenteCadastroPessoas() {
		return componenteCadastroPessoas;
	}

	public void setComponenteCadastroPessoas(ComponenteCadastroPessoaMBean componenteCadastroPessoas) {
		this.componenteCadastroPessoas = componenteCadastroPessoas;
	}

	/**
	 * Construtor padrão do Secretario
	 */
	public SecretarioProgramaMBean() {
		obj = new SecretarioPrograma();
		instituicaoEnsino = new InstituicaoEnsino();
	}

	/**
	 * Reseta os dados referentes ao cadastro do coordenador
	 */
	private void resetDadosCadastro() {
		obj = new SecretarioPrograma();
		obj.getRelacionamento().setSuperPapel(new PapelPessoa());
		obj.getRelacionamento().getSuperPapel().setPessoa(new InstituicaoEnsino());
		obj.setPrograma(new Programa());
		obj.setProgramaIes(new ProgramaInstituicaoEnsino());

	}

	/**
	 * Método que inicializa os objetos necessários.
	 * 
	 * @throws Exception
	 */
	@PostConstruct
	private void init() throws Exception {
		exibirBuscaPorEmail = false;
		componenteCadastroPessoas.setRenderizaAbreviatura(false);
		componenteCadastroPessoas.setRenderizaEmail(true);
		componenteCadastroPessoas.setRenderizaPNE(false);
		componenteCadastroPessoas.setRenderizaRacaCor(false);
		componenteCadastroPessoas.setAlterarPessoa(false);
		componenteCadastroPessoas.setDisableDados(false);
		componenteCadastroPessoas.setRenderizalabelIdentificador(true);
		componenteCadastroPessoas.setRenderizalabelNumero(true);

		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
		instituicaoEnsino = getProgramaIesAtual().getInstituicaoEnsino();
		programaConsulta = getUsuarioLogado().getPrograma();
		programaEmRede = getUsuarioLogado().getPrograma().isRede();

		iniciaListagem();

	}

	private String iniciaListagem() throws ConfiguracaoAmbienteException, Exception {
		setIsProgramaAtivo();
		usuarioProReitor = getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)
				&& getModuloObjAtual().isPortalProReitor();
		if (usuarioProReitor) {
			iesConsulta = getUsuarioLogado().getIes();
			idIesConsulta = iesConsulta.getId();
			idProgramaConsulta = getUsuarioLogado().getPrograma().getId();

			if (ValidatorUtil.isEmpty(iesConsulta))
				iesConsulta = new InstituicaoEnsino();

		} else {
			programaEmRede = getUsuarioLogado().getPrograma().isRede();
			if (programaEmRede)
				programasIes = getDao(ProgramaInstituicaoEnsinoDao.class)
						.findByPrograma(getUsuarioLogado().getPrograma().getId(), null, true);

			if (!ValidatorUtil.isEmpty(programasIes) && programasIes.size() > 0) {
				programas = montaProgramas(programasIes);
				comboIes = montaIes(programasIes);
				if (comboIes.size() == 1) {
					idIesConsulta = (Long) comboIes.get(0).getValue();
				}
			}
			if (!programaEmRede) {
				iesConsulta = getUsuarioLogado().getIes();
				idIesConsulta = iesConsulta.getId();
				comboIes = new ArrayList<SelectItem>();
				SelectItem item = new SelectItem();
				item.setLabel(iesConsulta.getNmPessoa());
				item.setValue(iesConsulta.getId());
				comboIes.add(item);

				programas = BeanUtil.getBean(PortalColetaOnlineMBean.class).getProgramasCoordenador();
			}
			idProgramaConsulta = getUsuarioLogado().getPrograma().getId();
		}

		if (ValidatorUtil.isEmpty(instituicaoEnsino)) {
			instituicaoEnsino = getUsuarioLogado().getIes();
		}
		iniciarConversacao();

		consultar();

		return LISTAGEM;

	}

	/**
	 * Responsável por iniciar o cadastro de um Secretario
	 * 
	 * @return
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 */

	public String preCadastrar() throws ConfiguracaoAmbienteException, Exception {
		// checkTransacao("coletaOnline.docentes.gerenciar");
		isAlteracao = false;
		iniciarConversacao();
		componenteCadastroPessoas.init();
		iniciarOperacao();
		resetDadosCadastro();
		obj.setPrograma(getUsuarioLogado().getPrograma());
		instituicaoEnsino = getUsuarioLogado().getIes();
		obj.getRelacionamento().getSuperPapel().setPessoa(instituicaoEnsino);

		return redirect(CADASTRAR);
	}

	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES
	 * selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public void atualizarProgramasCadastro(AjaxBehaviorEvent a) throws Exception {
		if (instituicaoEnsino != null && instituicaoEnsino.getId() > 0)
			programasCadastro = toSelectItens(getDao(ProgramaDao.class).findByIES(instituicaoEnsino.getId()), "id",
					"descricao");
		else
			programasCadastro = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	/**
	 * Método utilizado por retorna a listagem de Programa associados a IES
	 * selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public void atualizarProgramasListagem(AjaxBehaviorEvent a) throws ConfiguracaoAmbienteException, Exception {
		checkInstituicao = true;
		if (iesConsulta != null && iesConsulta.getId() > 0)
			programas = toSelectItens(getDao(ProgramaDao.class).findByIES(iesConsulta.getId()), "id", "descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id", "descricao");
	}

	/**
	 * Limpa o programa da consulta
	 * 
	 * @param a
	 */
	public void limparProgramaConsulta(AjaxBehaviorEvent a) {
		programaConsulta = new Programa();
	}

	/**
	 * Responsável por cadastrar ou alterar um coordenador de programa
	 * 
	 * @return
	 * @throws Exception
	 */
	public String cadastrar() throws Exception {
		InstituicaoEnsino ies = null;
		
		if (obj.getId() == 0) {
			ies = getUsuarioLogado().getIes();
		} else {
			ies = (InstituicaoEnsino) obj.getRelacionamento().getSuperPapel().getPessoa();
		}

		if (programaEmRede && !ValidatorUtil.isEmpty(instituicaoEnsino)) {
			ies = instituicaoEnsino;
			obj.setPrograma(getUsuarioLogado().getCoordenador().getPrograma());
		}

		if (!isAlterar()) {
			PessoaFisica pessoa = componenteCadastroPessoas.getPessoaFisica();
			pessoa.setIdentificadorRegistrado(componenteCadastroPessoas.getIdentificadorRegistrado());

			pessoa.setCorreioEletronico(componenteCadastroPessoas.getCorreioEletronico());

			if (!ValidatorUtil.isEmpty(componenteCadastroPessoas.getPessoaFisica().getPais())) {
				pessoa.setPaisExpedidor(componenteCadastroPessoas.getPessoaFisica().getPais());
				pessoa.setPais(componenteCadastroPessoas.getPessoaFisica().getPais());
			} 

			obj.getRelacionamento().getSubPapel().setPessoaFisica(pessoa);

			obj.setPrograma(getProgramaAtual());

			try {
				processador.cadastrar(obj, ies);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO,
						"Apoio ao Preenchimento de Programa");
				finalizarOperacao();
				consultadorListagem(obj, ies);
				return LISTAGEM;

			} catch (NegocioException e) {
				addMensagens(e.getListaMensagens());
				return null;
			}
		} else {
			try {
				processador.alterar(obj, ies);

				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Apoio ao Preenchimento de Programa");
				finalizarOperacao();
				consultadorListagem(obj, ies);
				return LISTAGEM;

			} catch (NegocioException e) {
				addMensagens(e.getListaMensagens());
				return null;
			}
		}
	}

	/**
	 * Responsável pelo autocomplete de Programa de pós-graduação
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramas(String codigoNome) throws Exception {
		return getMBean(AutocompleteMBean.class).programas(codigoNome);
	}

	/**
	 * Método responsável pelo autocomplete do Programa em relação as Instituição de
	 * Ensino
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocompleteProgramasIes(String codigoNome) throws Exception {
		return getMBean(AutocompleteMBean.class).programas(codigoNome, instituicaoEnsino.getId());
	}

	public List<SelectItem> getInstituicoesProg() throws Exception {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0, "-- SELECIONE --"));

		if (ValidatorUtil.isEmpty(obj.getPrograma()) || obj.getPrograma().getId() == 0) {
			return itens;
		}

		List<ProgramaInstituicaoEnsino> progsIes = getDao(ProgramaInstituicaoEnsinoDao.class)
				.findInstituicoesPrograma(obj.getPrograma().getId());
		for (ProgramaInstituicaoEnsino pIes : progsIes) {
			if (!pIes.getPrincipal()) {
				SelectItem item = new SelectItem(pIes.getId(),
						pIes.getInstituicaoEnsino().getCodigoNome() + " ( REDE )");
				itens.add(item);
			} else {
				SelectItem item = new SelectItem(pIes.getId(), pIes.getInstituicaoEnsino().getCodigoNome());
				itens.add(item);
			}
		}

		return itens;

	}

	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 */
	public String listar() throws ConfiguracaoAmbienteException, Exception {
		// checkTransacao("gestaoppg.coordPrograma.gerenciar",
		// "portais.proReitor.coordPrograma.gerenciar",
		// "gestaoppg_coordPrograma_listarVisualizar");
		usuarioProReitor = getUsuarioLogado().isUsuarioInGrupo(Grupo.PRO_REITOR)
				&& getModuloObjAtual().isPortalProReitor();
		if (usuarioProReitor) {
			iesConsulta = getUsuarioLogado().getIes();
			idIesConsulta = iesConsulta.getId();
			idProgramaConsulta = getUsuarioLogado().getPrograma().getId();

			if (ValidatorUtil.isEmpty(iesConsulta))
				iesConsulta = new InstituicaoEnsino();

		} else {
			programaEmRede = getUsuarioLogado().getPrograma().isRede();
			if (programaEmRede)
				programasIes = getDao(ProgramaInstituicaoEnsinoDao.class)
						.findByPrograma(getUsuarioLogado().getPrograma().getId(), null, true);

			if (!ValidatorUtil.isEmpty(programasIes) && programasIes.size() > 0) {
				programas = montaProgramas(programasIes);
				comboIes = montaIes(programasIes);
				if (comboIes.size() == 1) {
					idIesConsulta = (Long) comboIes.get(0).getValue();
				}
			}
			if (!programaEmRede) {
				iesConsulta = getUsuarioLogado().getIes();
				idIesConsulta = iesConsulta.getId();
				comboIes = new ArrayList<SelectItem>();
				SelectItem item = new SelectItem();
				item.setLabel(iesConsulta.getNmPessoa());
				item.setValue(iesConsulta.getId());
				comboIes.add(item);

				programas = BeanUtil.getBean(PortalColetaOnlineMBean.class).getProgramasCoordenador();
			}
			idProgramaConsulta = getUsuarioLogado().getCoordenador().getPrograma().getId();
		}

		if (ValidatorUtil.isEmpty(instituicaoEnsino)) {
			instituicaoEnsino = getUsuarioLogado().getIes();
		}
		return redirect(LISTAGEM);
	}

	private List<SelectItem> montaIes(List<ProgramaInstituicaoEnsino> programasIes) {
		List<SelectItem> itens = new ArrayList<SelectItem>();

		for (ProgramaInstituicaoEnsino pies : programasIes) {
			SelectItem item = new SelectItem();
			if (isIesPrincipal()) {
				item.setLabel(pies.getInstituicaoEnsino().getNmPessoa() + " ("
						+ pies.getInstituicaoEnsino().getSgInstituicaoEnsino() + ")");
				item.setValue(pies.getInstituicaoEnsino().getId());
				itens.add(item);
			} else if (getUsuarioLogado().getCoordenador().getProgramaIes().getId() == pies.getId()) {
				item.setLabel(pies.getInstituicaoEnsino().getNmPessoa() + " ("
						+ pies.getInstituicaoEnsino().getSgInstituicaoEnsino() + ")");
				item.setValue(pies.getInstituicaoEnsino().getId());
				itens.add(item);
			}
		}
		return itens;
	}
	public void atualizaComponenteCadastroPessoas() {
		componenteCadastroPessoas.init();

		if (exibirBuscaPorEmail) {
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(true);
			componenteCadastroPessoas.setRenderizaEmail(false);
		} else {
			componenteCadastroPessoas.setRenderizaBuscaPorEmail(false);
			componenteCadastroPessoas.setRenderizaEmail(true);
		}
	}
	public void atualizarValoresPessoaPorEmail(AjaxBehaviorEvent e) throws DAOException {
		if (ValidatorUtil.isEmpty(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico()))
			return;

		List<CorreioEletronico> emails = getDao(CorreioEletronicoDao.class).findEmailByDescricao(componenteCadastroPessoas.getCorreioEletronico().getDsCorreioEletronico().trim());

		if (ValidatorUtil.isEmpty(emails)) {
			componenteCadastroPessoas.resetPessoa();
			addMensagemErro("Não foi possível encontrar o email na base de dados da Capes.");
		} else {
			PessoaFisica p = (PessoaFisica) servicoPessoa.recuperarPessoaServico(emails.get(0).getPessoa().getId());
			componenteCadastroPessoas.setIdentificadorRegistrado(p.getIdentificadorRegistrado());
			atualizarValoresPessoa(null);
		}
	}

	public boolean isIesPrincipal() {
		return getUsuarioLogado().getCoordenador().getProgramaIes().getPrincipal();
	}

	private List<SelectItem> montaProgramas(List<ProgramaInstituicaoEnsino> programasIes) {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		List<Long> ids = new ArrayList<Long>();
		for (ProgramaInstituicaoEnsino pies : programasIes) {
			SelectItem item = new SelectItem();
			item.setLabel(pies.getPrograma().getDescricao());
			item.setValue(pies.getPrograma().getId());
			if (!ids.contains(pies.getPrograma().getId()))
				itens.add(item);

			ids.add(pies.getPrograma().getId());
		}
		return itens;
	}

	/**
	 * Valida os filtros da consulta
	 * 
	 * @return
	 */
	private boolean validateConsulta() {
		ListaMensagens lista = new ListaMensagens();

		if (checkInstituicao)
			ValidatorUtil.validateRequiredFiltroBusca(instituicaoEnsino, "Instituição de Ensino", lista);

		if (checkPrograma)
			ValidatorUtil.validateRequiredFiltroBusca(programaConsulta, "Programa", lista);

		if (checkSecretario)
			ValidatorUtil.validateRequiredFiltroBusca(nomeSecretario, "Nome", lista);

		if (checkPeriodo) {
			ValidatorUtil.validateRequired(dataInicial, "Início da Vigência", lista);
			if (dataFinal != null) {
				ValidatorUtil.validaOrdemTemporalDatas(CalendarUtil.descartarHoras(dataInicial),
						CalendarUtil.descartarHoras(dataFinal), true, "Período de Vigência", lista);
			}
		}

		addMensagens(lista);

		return lista.isEmpty();
	}

	/**
	 * Responsável por realizar a consulta dos secretarios de programa após
	 * alteracao exclusao e cadastro
	 * 
	 * @return
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 */
	public String consultadorListagem(SecretarioPrograma secretario, InstituicaoEnsino ies)
			throws ConfiguracaoAmbienteException, Exception {
		// checkTransacao("gestaoppg.coordPrograma.gerenciar",
		// "portais.proReitor.coordPrograma.gerenciar",
		// "gestaoppg_coordPrograma_listarVisualizar");
		if (programaEmRede) {
			listar();
		}
		idIesConsulta = ies.getId();
		idProgramaConsulta = secretario.getIdPrograma();

		if (getPaginacao() == null) {
			setPaginacao(new PaginacaoListagem(1));
		} else {
			getPaginacao().setPaginaAtual(1);
		}

		carregarDadosListagem();
		return LISTAGEM;

	}

	/**
	 * Responsável por realizar a consulta dos secretarios de programa
	 * 
	 * @return
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 */
	public String consultar() throws ConfiguracaoAmbienteException, Exception {
		contador++;
		// checkTransacao("gestaoppg.coordPrograma.gerenciar",
		// "portais.proReitor.coordPrograma.gerenciar",
		// "gestaoppg_coordPrograma_listarVisualizar");
		if (programaEmRede) {
			listar();
		}

		if (!validateConsulta())
			return null;

		idIesConsulta = null;
		idProgramaConsulta = null;
		nomeConsulta = null;
		dataInicialConsulta = null;
		dataFinalConsulta = null;

		if (checkInstituicao)
			idIesConsulta = getInstituicaoEnsino().getId();

		if (checkPrograma)
			idProgramaConsulta = getProgramaConsulta().getId();

		if (checkSecretario)
			nomeConsulta = nomeSecretario;

		if (checkPeriodo)
			dataInicialConsulta = dataInicial;
		dataFinalConsulta = dataFinal;

		if (getPaginacao() == null) {
			setPaginacao(new PaginacaoListagem(1));
		} else {
			getPaginacao().setPaginaAtual(1);
		}

		carregarDadosListagem();
		// contador para garantir que só vai mostrar a mensagem de busca sem resultados
		// apenas uma vez
		if (contador > 1) {
			if (ValidatorUtil.isEmpty(secretarios)) {
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			}
		}
		return LISTAGEM;

	}

	/**
	 * Método responsável pelos dados da listagem
	 */
	public void carregarDadosListagem() {

		secretarios = secretarioProgramaDao.findGeral(idIesConsulta, idProgramaConsulta, nomeConsulta,
				dataInicialConsulta, dataFinalConsulta, getPaginacao());
		model = new ListDataModel<SecretarioPrograma>(secretarios);

		piesPrincipalConsulta = null;

		if (ValidatorUtil.isEmpty(idIesConsulta) && !ValidatorUtil.isEmpty(idProgramaConsulta)) {
			if (getDao(ProgramaDao.class).isProgramaEmAssociacao(idProgramaConsulta))
				piesPrincipalConsulta = getDao(ProgramaInstituicaoEnsinoDao.class)
						.findPrincipalProjetadoByPrograma(idProgramaConsulta);
		}

		if (!secretarios.isEmpty()) {
			mapSecretarios = new LinkedHashMap<Long, List<SecretarioPrograma>>();
			mapSecretariosByPrograma = new HashMap<Long, List<SecretarioPrograma>>();
			mapMostrarPrograma = new HashMap<Long, Boolean>();

			for (SecretarioPrograma c : secretarios) {
				if (!mapSecretarios.containsKey(c.getPessoaIes().getId()))
					mapSecretarios.put(c.getPessoaIes().getId(), new ArrayList<SecretarioPrograma>());

				mapSecretarios.get(c.getPessoaIes().getId()).add(c);
			}

			for (SecretarioPrograma c : secretarios) {
				if (!mapSecretariosByPrograma.containsKey(c.getPrograma().getId())) {
					mapSecretariosByPrograma.put(c.getPrograma().getId(), new ArrayList<SecretarioPrograma>());
					mapMostrarPrograma.put(c.getId(), true);
				} else {
					mapMostrarPrograma.put(c.getId(), false);
				}
				mapSecretariosByPrograma.get(c.getPrograma().getId()).add(c);
			}

		}
	}

	/**
	 * Responsável por visualizar os dados de um coordenador de programa
	 * 
	 * @return
	 */
	public void visualizar() throws Exception {
		// checkTransacao("gestaoppg.coordPrograma.gerenciar",
		// "portais.proReitor.coordPrograma.gerenciar",
		// "gestaoppg_coordPrograma_listarVisualizar");
		dadosInstituicoesVisualizar = new ArrayList<HashMap<String, Object>>();
		long idSecretarioPrograma = getParameterLong("idSecretarioPrograma");
		obj = getDao(SecretarioProgramaDao.class).findByPrimaryKey(idSecretarioPrograma);
		if (obj != null) {
			obj.getRelacionamento().getSubPapel().setPessoa(getGenericDao().findByPrimaryKey(PessoaFisica.class,
					obj.getRelacionamento().getSubPapel().getPessoa().getId()));

			CorreioEletronico email = getDao(CorreioEletronicoDao.class).findProjetadoByPessoaFinalidade(
					obj.getRelacionamento().getSubPapel().getPessoa().getId(), TipoFinalidadeEndereco.CONTATO);
			obj.getRelacionamento().getSubPapel().getPessoa().setCorreioEletronico(email);

			dadosInstituicoesVisualizar = getDao(ProgramaInstituicaoEnsinoDao.class)
					.findProgramasInstituicaoEnsinoByPrograma(obj.getPrograma().getId());
			if (programaEmRede) {
				List<HashMap<String, Object>> dados = new ArrayList<HashMap<String, Object>>();
				for (HashMap<String, Object> hashMap : dadosInstituicoesVisualizar) {
					if ((Long) hashMap.get("idIes") == obj.getRelacionamento().getSuperPapel().getPessoa().getId()) {
						dados.add(hashMap);
						break;
					}
				}
				dadosInstituicoesVisualizar = dados;
			}
		} else {
			addMensagemErro("O coordenador selecionado não existe.");
		}
	}

	/**
	 * Método que realiza a alteração do registro.
	 */
	public String preAlterar() throws Exception {
		// checkTransacao("gestaoppg.coordPrograma.gerenciar",
		// "portais.proReitor.coordPrograma.gerenciar",
		// "gestaoppg_coordPrograma_listarVisualizar");

		iniciarConversacao();
		isAlteracao = true;

		long idSecretario = getParameterLong("id_secretario");
		iniciarOperacao();

		obj = getDao(SecretarioProgramaDao.class).findByPrimaryKey(idSecretario);

		obj.setProgramaIes(getDao(ProgramaInstituicaoEnsinoDao.class)
				.findAtivoByProgramaInstituicaoEnsino(obj.getPessoaIes().getId(), obj.getPrograma().getId()));

		Pessoa secretario = obj.getRelacionamento().getSubPapel().getPessoa();

		if (secretario.getPais().getId() == Pais.PAIS_BRASIL) {
			identificadorRegistradoSecretario = getDao(IdentificadorRegistradoDao.class)
					.findByPessoaTipoIdentificador(secretario.getId(), TipoIdentificadorRegistrado.CPF);

		}

		if (ValidatorUtil.isEmpty(obj.getProgramaIes())) {
			addMensagemErro("Não possível achar um programa instituição de ensino para o secretario.");
			return null;
		}

		correioEletronicoSecretario = getDao(CorreioEletronicoDao.class)
				.findCorreioEletronicoByPessoa(secretario.getId());
		secretario.setCorreioEletronico(correioEletronicoSecretario);

		instituicaoEnsino = obj.getProgramaIes().getInstituicaoEnsino();

		return CADASTRAR;
	}

	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 */
	public String voltarListagem() {
		obj = new SecretarioPrograma();
		coordenadorAtual = new SecretarioPrograma();
		return LISTAGEM;
	}

	/**
	 * Método responsável pela remoção de um Coordenador de Programa
	 * 
	 * @return
	 * @throws Exception
	 * @throws ConfiguracaoAmbienteException
	 */
	public String removerSecretarioPrograma() throws ConfiguracaoAmbienteException, Exception {
		// checkTransacao("gestaoppg.coordPrograma.gerenciar",
		// "portais.proReitor.coordPrograma.gerenciar");

		long idSecretario = getParameterLong("id_secretario");
		iniciarOperacao();

		obj = getDao(SecretarioProgramaDao.class).findByPrimaryKey(idSecretario);
		processador.remove(obj);

		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Apoio ao Preenchimento de Programa");
		finalizarOperacao();
	     consultar();
		return LISTAGEM;
	}

	@Override
	public void atualizarValoresPessoa(AjaxBehaviorEvent e) throws DAOException {
		List<IdentificadorRegistrado> identificadores = new ArrayList<>();
		if (ValidatorUtil.isNotEmpty(
				componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado())) {
			identificadores.addAll(getDao(IdentificadorRegistradoDao.class).findAllIdentificadores(
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId(),
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()));
		}

		PessoaFisica p;

		if (!isEmpty(identificadores)) {
			componenteCadastroPessoas.setIdentificadorRegistrado(identificadores.get(0));
			p = (PessoaFisica) servicoPessoa
					.recuperarPessoaServico(componenteCadastroPessoas.getIdentificadorRegistrado().getPessoa().getId());
			p.setPaisExpedidor(componenteCadastroPessoas.getIdentificadorRegistrado().getPaisExpedidor());
			p.setDsIdentificadorRegistrado(
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado());
			p.setTipoIdentificador(
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado());

		} else {
			p = getDao(PessoaDao.class).findPessoaByIdentificadorRegistrado(
					componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado(),
					componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getId());
		}

		if (!isEmpty(p)) {

			CorreioEletronico correio = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(p.getId());
			p.setEmails(getDao(CorreioEletronicoDao.class).findAllCorreioEletronicoByPessoa(p.getId()));

			p.getPais();
			p.getPaisExpedidor();

			if (correio != null)
				componenteCadastroPessoas.setCorreioEletronico(CloneUtil.clone(correio));
			else
				componenteCadastroPessoas.setCorreioEletronico(new CorreioEletronico());

			componenteCadastroPessoas.setPessoaFisica(p);
			componenteCadastroPessoas.getPessoaFisica();
			componenteCadastroPessoas.setDisableDados(true);

		} else {

			componenteCadastroPessoas.resetPessoa();

			try {
				if (componenteCadastroPessoas.getIdentificadorRegistrado().getTipoIdentificadorRegistrado().isCPF()) {
					componenteCadastroPessoas.setDisableDados(true);

					componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais(Pais.PAIS_BRASIL));

					// Se o identificador nao for vazio busca na receita
					if (!isEmpty(
							componenteCadastroPessoas.getIdentificadorRegistrado().getNumeroIdentificadorRegistrado()))
						servicoPessoa.carregarPessoaFisica(
								componenteCadastroPessoas.getIdentificadorRegistrado()
										.getNumeroIdentificadorRegistrado(),
								componenteCadastroPessoas.getPessoaFisica(), getUsuarioLogado().getLogin());

				} else {

					componenteCadastroPessoas.setDisableDados(false);
					componenteCadastroPessoas.getPessoaFisica().setPaisExpedidor(new Pais());
				}

			} catch (Exception e1) {
				// Caso não encontre o cpf, significa que a pessoa não existe
				addMensagemErro("CPF informado é inválido e/ou não consta na base de dados da Receita Federal.");

				e1.printStackTrace();
				return;
			}
		}

		if (!ValidatorUtil.isEmpty(p)) {
			PessoaHelper.preencherColecoesPessoa(p);
		}

	}

	/**
	 * Autocomplete dos docentes de acordo com o nome/cpf e programa
	 * 
	 * @param cpfNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autoCompleteDocetes(String cpfNome) throws Exception {
		if (!ValidatorUtil.isEmpty(obj.getPrograma()))
			return toSelectItens(getDao(DocenteDao.class).findByPessoaProgramaAno(cpfNome, obj.getPrograma().getId(), 0,
					null, 0, 0, false), "relacionamentoPessoa.id", "pessoa.nomeCpf");
		else
			return new ArrayList<SelectItem>();
	}

	/**
	 * Verifica se o programa tem mais de uma IES associada
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public boolean isMaisDeUmaIes() throws ConfiguracaoAmbienteException, DAOException {
		return (secretarios.size() > 1);
	}

	/**
	 * Retorna o tipo de modalidade acadêmica
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadeAcademica() throws Exception {
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		itens.add(new SelectItem(0, "-- SELECIONE --"));
		itens.add(new SelectItem(ProgramaModalidade.ACADEMICO, "ACADÊMICO"));
		itens.add(new SelectItem(ProgramaModalidade.PROFISSIONAL, "PROFISSIONAL"));
		return itens;

	}

	public boolean isUsuarioSecretarioPrograma() {
		return getUsuarioLogado().isUsuarioInGrupo(Grupo.SECETARIO_PPG) && getModuloObjAtual().isPortalCoordenadorPpg();
	}

	/**
	 * Responsável por verificar se é permitido alterar o fim da vigência do
	 * coordenador de programa
	 * 
	 * @return
	 */
	public boolean isPermiteAlterarDataFim() {
		return true;
	}

	public List<SecretarioPrograma> getCoordenadores() {
		return secretarios;
	}

	public void setCoordenadores(List<SecretarioPrograma> secretarios) {
		this.secretarios = secretarios;
	}

	public boolean isCheckInstituicao() {
		return checkInstituicao;
	}

	public void setCheckInstituicao(boolean checkInstituicao) {
		this.checkInstituicao = checkInstituicao;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckSecretario() {
		return checkSecretario;
	}

	public void setCheckSecretario(boolean checkSecretario) {
		this.checkSecretario = checkSecretario;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isUsuarioProReitor() {
		return usuarioProReitor;
	}

	public void setUsuarioProReitor(boolean usuarioProReitor) {
		this.usuarioProReitor = usuarioProReitor;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public ProgramaAdapter getProgramaConsulta() {
		return programaConsulta;
	}

	public void setProgramaConsulta(ProgramaAdapter programaConsulta) {
		this.programaConsulta = programaConsulta;
	}

	public String getNomeSecretario() {
		return nomeSecretario;
	}

	public void setNomeSecretario(String nomeSecretario) {
		this.nomeSecretario = nomeSecretario;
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

	public List<SelectItem> getProgramasCadastro() {
		return programasCadastro;
	}

	public void setProgramasCadastro(List<SelectItem> programasCadastro) {
		this.programasCadastro = programasCadastro;
	}

	public ProgramaInstituicaoEnsinoTelefone getFaxProgramaIes() {
		return faxProgramaIes;
	}

	public void setFaxProgramaIes(ProgramaInstituicaoEnsinoTelefone faxProgramaIes) {
		this.faxProgramaIes = faxProgramaIes;
	}

	public InstituicaoEnsino getIesConsulta() {
		return iesConsulta;
	}

	public void setIesConsulta(InstituicaoEnsino iesConsulta) {
		this.iesConsulta = iesConsulta;
	}

	public InstituicaoEnsino getInstituicaoEnsino() {
		return instituicaoEnsino;
	}

	public void setInstituicaoEnsino(InstituicaoEnsino instituicaoEnsino) {
		this.instituicaoEnsino = instituicaoEnsino;
	}

	public SecretarioPrograma getCoordenadorAtual() {
		return coordenadorAtual;
	}

	public void setCoordenadorAtual(SecretarioPrograma coordenadorAtual) {
		this.coordenadorAtual = coordenadorAtual;
	}

	public LinkedHashMap<Long, List<SecretarioPrograma>> getMapSecretarios() {
		return mapSecretarios;
	}

	public void setMapSecretarios(LinkedHashMap<Long, List<SecretarioPrograma>> mapSecretarios) {
		this.mapSecretarios = mapSecretarios;
	}

	public String getDataFim() {
		return dataFim;
	}

	public void setDataFim(String dataFim) {
		this.dataFim = dataFim;
	}

	public HashMap<Long, List<SecretarioPrograma>> getMapSecretariosByPrograma() {
		return mapSecretariosByPrograma;
	}

	public void setMapSecretariosByPrograma(HashMap<Long, List<SecretarioPrograma>> mapSecretariosByPrograma) {
		this.mapSecretariosByPrograma = mapSecretariosByPrograma;
	}

	public HashMap<Long, Boolean> getMapMostrarPrograma() {
		return mapMostrarPrograma;
	}

	public void setMapMostrarPrograma(HashMap<Long, Boolean> mapMostrarPrograma) {
		this.mapMostrarPrograma = mapMostrarPrograma;
	}

	public Long getModalidade() {
		return modalidade;
	}

	public void setModalidade(Long modalidade) {
		this.modalidade = modalidade;
	}

	public List<HashMap<String, Object>> getDadosInstituicoesVisualizar() {
		return dadosInstituicoesVisualizar;
	}

	public void setDadosInstituicoesVisualizar(List<HashMap<String, Object>> dadosInstituicoesVisualizar) {
		this.dadosInstituicoesVisualizar = dadosInstituicoesVisualizar;
	}

	public ProgramaInstituicaoEnsino getPiesPrincipalConsulta() {
		return piesPrincipalConsulta;
	}

	public void setPiesPrincipalConsulta(ProgramaInstituicaoEnsino piesPrincipalConsulta) {
		this.piesPrincipalConsulta = piesPrincipalConsulta;
	}

	public List<SecretarioPrograma> getSecretarios() {
		return secretarios;
	}

	public void setSecretarios(List<SecretarioPrograma> secretarios) {
		this.secretarios = secretarios;
	}

	public boolean isRenderizaAbreviatura() {
		return false;
	}

	public boolean isRenderizaEmail() {
		return true;
	}

	public boolean isAlterarPessoa() {
		return false;
	}

	public Long getCpfId() {
		return TipoIdentificadorRegistrado.CPF;
	}

	public IdentificadorRegistrado getIdentificadorRegistradoSecretario() {
		return identificadorRegistradoSecretario;
	}

	public void setIdentificadorRegistradoSecretario(IdentificadorRegistrado identificadorRegistradoSecretario) {
		this.identificadorRegistradoSecretario = identificadorRegistradoSecretario;
	}

	public CorreioEletronico getCorreioEletronicoSecretario() {
		return correioEletronicoSecretario;
	}

	public void setCorreioEletronicoSecretario(CorreioEletronico correioEletronicoSecretario) {
		this.correioEletronicoSecretario = correioEletronicoSecretario;
	}

	public boolean isDisableDados() {
		return disableDados;
	}

	public void setDisableDados(boolean disableDados) {
		this.disableDados = disableDados;
	}

	public boolean isProgramaEmRede() {
		return programaEmRede;

	}

	public void setProgramaEmRede(boolean programaEmRede) {
		this.programaEmRede = programaEmRede;
	}

	public List<SelectItem> getComboIes() {
		return comboIes;
	}

	public void setComboIes(List<SelectItem> comboIes) {
		this.comboIes = comboIes;
	}

	public List<ProgramaInstituicaoEnsino> getProgramasIes() {
		return programasIes;
	}

	public void setProgramasIes(List<ProgramaInstituicaoEnsino> programasIes) {
		this.programasIes = programasIes;
	}

	public boolean isAlteracao() {
		return isAlteracao;

	}

	public void setAlteracao(boolean isAlteracao) {
		this.isAlteracao = isAlteracao;

	}

	public boolean isExibirBuscaPorEmail() {
		return exibirBuscaPorEmail;
	}

	public void setExibirBuscaPorEmail(boolean exibirBuscaPorEmail) {
		this.exibirBuscaPorEmail = exibirBuscaPorEmail;
	}

	private void setIsProgramaAtivo() {
		this.isProgramaAtivo = getProgramaAtual().getSituacaoPrograma().getTipoSituacao().getId() != TipoSituacao.DESATIVADO;
	}
	
	public boolean isProgramaAtivo() {
		return isProgramaAtivo;
	}
}
