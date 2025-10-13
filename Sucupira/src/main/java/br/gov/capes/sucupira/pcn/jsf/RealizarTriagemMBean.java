package br.gov.capes.sucupira.pcn.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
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
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.EntidadeAvaliativaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.PendenciaChancelaTriagemDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PendenciaChancelaTriagem;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoTriagem;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorChancelaTriagem;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorRealizarTriagem;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaMBean;

/**
 * MBean responsável pelas consultas gerais referentes a realização de triagem
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class RealizarTriagemMBean extends SucupiraMBean<PropostaPrograma> {

	private final static String FORM = "/cursos_novos/proposta/triagem/formRealizarTriagem";

	private final static String CONSULTA = "/cursos_novos/proposta/triagem/listaTriagem";

	private final static String TRANSACAO = "portais_consultor_realizarTriagem";

	/** Responsável em realizar as validações de regra de negócio referente a triagem */
	@EJB
	private ProcessadorRealizarTriagem processadorTriagem;

	/** Responsável em realizar as validações de regra de negócio referente a 
	 * chancela e triagem */
	@EJB
	private ProcessadorChancelaTriagem processadorChancela;

	/** Responsável em validar as informações de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;

	/** Representa a árvore de área de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;

	/** Responsável pelas consulta geral de propostas de cursos novos */
	@Inject
	private ConsultadorPropostaMBean consultador;

	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;

	/** Armazena o programa utilizado na consulta */
	private Programa programa;

	/** Indica a modalidade do programa utilizada na consulta */
	private ProgramaModalidade modalidade;

	/** Indica o período da avaliação utilizado na consulta */
	private PeriodoAvaliacao periodo;

	/** Indica a etapa da avaliação utilizada na consulta */
	private EtapaAvaliacao etapa;

	/** Indica se a consulta é pelo número/ano da proposta */
	private boolean checkNumeroAno;
	
	/** Armazena o número da proposta utilizado na consulta */
	private Long numero;

	/** Armazena o ano da proposta utilizado na consulta */
	private Integer ano;
	
	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;

	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;

	/** Indica se a consulta é pela modalidade do programa */
	private boolean checkModalidade;

	/** Indica se a consulta é pelo período da avaliação */
	private boolean checkPeriodo;

	/** Indica se a consulta é pela etapa de avaliação */
	private boolean checkEtapa;
	
	/** Indica se a consulta é pela situação da proposta */
	private long situacao;

	/** Indica as propostas encontradas na consulta */
	private Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas;

	/** Indica as propostas encontradas na consulta */
	private Map<InstituicaoEnsino, List<PendenciaChancelaTriagem>> mapaPendencia;

	/** Responsável por armazenar as propostas que foram marcadas no procedimento
	 * de chancela */
	private Map<PendenciaChancelaTriagem, Boolean> checkedPendencia;

	/** Representa uma lista de programas de pós-graduação */
	private List<SelectItem> programas;

	/** Representa uma área de avaliação alterada */
	private AreaAvaliacao areaAlteracao;

	/** Representa a área de conhecimento alterada */
	private AreaConhecimento areaConhecimentoAlteracao;

	/** Indica alteração de área de conhecimento */
	private boolean alterarArea;

	private boolean marcarTodas;

	/** Indica a quantidade total de propostas */
	private int qteTotalPropostas;
	
	/** Representa a chancela e triagem */
	private PendenciaChancelaTriagem pendenciaChancela;

	/**
	 * Construtor padrão
	 */
	public RealizarTriagemMBean() {
		reset();
	}

	/**
	 * Responsável por inicializar os dados
	 */
	public void reset() {
		obj = new PropostaPrograma();
		areaAlteracao = new AreaAvaliacao();
		areaConhecimentoAlteracao = new AreaConhecimento();
		alterarArea = false;

		mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();
		mapaPendencia = new HashMap<InstituicaoEnsino, List<PendenciaChancelaTriagem>>();
		checkedPendencia = new HashMap<PendenciaChancelaTriagem, Boolean>();
		programas = new ArrayList<SelectItem>();

		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkPeriodo = false;
		checkEtapa = false;

		setCheckNumeroAno(false);
		numero = null;
		ano = null;
		
		ies = new InstituicaoEnsino();
		programa = new Programa();
		modalidade = new ProgramaModalidade();
		periodo = new PeriodoAvaliacao();
		etapa = new EtapaAvaliacao();
		situacao = TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA;

		pendenciaChancela = null;
		
		marcarTodas = false;
	}
	
	/**
	 * Responsável por iniciar a consulta
	 * 
	 * @return
	 * @throws IOException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String iniciarConsulta() throws IOException, ConfiguracaoAmbienteException, SQLException{
		reset();
		return consultar();
	}
	
	/**
	 * Método responsável por iniciar a consulta referente ao coordenador
	 * 
	 * @return
	 * @throws IOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws SQLException
	 */
	public String iniciarConsultaCoordenador() throws IOException, ConfiguracaoAmbienteException, SQLException{
		reset();
		situacao = 0;
		return consultarChancela();
	}
	
	/**
	 * Método responsável pela consulta triagem
	 * 
	 * @return
	 * @throws IOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws SQLException
	 */
	public String consultar() throws IOException, ConfiguracaoAmbienteException, SQLException{
		if(isPendenteChancela())
			return consultarChancela();
		else if(isPendenteEnquadramentoArea() || isEnquadramentoRealizado())
			return consultarTriagem();
		else {
			addMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Situação");
			return null;
		}
	}
	
	/**
	 * Responsável pela consulta de triagem
	 * 
	 * @return
	 * @throws IOException
	 */
	private String consultarTriagem() throws IOException {
		Long numSol = null;
		Long anoSol = null;
		Long idIes = null;
		String nomePrograma = null;
		Long idModalidade = null;
		Long idPeriodo = null;
		Long idEtapa = null;

		ListaMensagens lista = new ListaMensagens();

		if(isCheckNumeroAno()) {
			if(ValidatorUtil.isEmpty(getNumero()))
				ValidatorUtil.validateRequiredFiltroBusca(getNumero(), "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(getAno()))
				ValidatorUtil.validateRequiredFiltroBusca(getAno(), "Número/Ano", lista);
			numSol = getNumero();
			anoSol = getAno().longValue();
		}
		
		if (checkIes) {
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		}

		if (checkPrograma) {
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			programa = getDao(ProgramaDao.class).findNomePrograma(programa.getId());
			nomePrograma = programa.getNome();
		}

		if (checkModalidade) {
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade.getId();
		}

		if (checkPeriodo) {
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodo = periodo.getId();
		}

		if (checkEtapa) {
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapa = etapa.getId();
		}

		if (!lista.isEmpty()) {
			addMensagens(lista);
			return CONSULTA;
		}

		List<Long> situacoes = new ArrayList<Long>();
		situacoes.add(situacao);

		if(getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA){
			List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
			areas.addAll(getUsuarioLogado().getCoordenadorArea().getAreas());

			mapaPropostas = getDao(EntidadeAvaliativaPropostaDao.class)
					.findGeralByConsultor(numSol, anoSol, idEtapa, areas, idModalidade,
							idPeriodo, nomePrograma, idIes, situacoes, null);
		}else if(getModuloAtual() == Modulo.PORTAL_CONSULTOR){
			if (getUsuarioLogado().getConsultor().getAreasAvaliacao() != null){
				mapaPropostas = getDao(EntidadeAvaliativaPropostaDao.class).findGeralByConsultor(	numSol, 
																									anoSol,
																									idEtapa,
																									new ArrayList<AreaAvaliacao>(getUsuarioLogado().getConsultor().getAreasAvaliacao()),
																									idModalidade,
																									idPeriodo,
																									nomePrograma,
																									idIes,
																									situacoes,
																									getUsuarioLogado().getConsultor().getEventosSAE());
			}
		}

		qteTotalPropostas = 0;
		if (mapaPropostas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else {
			for (InstituicaoEnsino keyIes : mapaPropostas.keySet()) {
				qteTotalPropostas += mapaPropostas.get(keyIes).size();
			}
		}

		return redirect(CONSULTA);
	}

	/**
	 * Responsável por consultar as propostas
	 * 
	 * @return
	 * @throws IOException
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	private String consultarChancela() throws IOException, ConfiguracaoAmbienteException, SQLException {
		Long numSol = null;
		Long anoSol = null;
		Long idIes = null;
		String nomePrograma = null;
		Long idModalidade = null;
		Long idPeriodo = null;
		Long idEtapa = null;

		ListaMensagens lista = new ListaMensagens();

		if(isCheckNumeroAno()) {
			if(ValidatorUtil.isEmpty(getNumero()))
				ValidatorUtil.validateRequiredFiltroBusca(getNumero(), "Número/Ano", lista);
			else if(ValidatorUtil.isEmpty(getAno()))
				ValidatorUtil.validateRequiredFiltroBusca(getAno(), "Número/Ano", lista);
			numSol = getNumero();
			anoSol = getAno().longValue();
		}
		
		if (checkIes) {
			ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", lista);
			idIes = ies.getId();
		}

		if (checkPrograma) {
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", lista);
			programa = getDao(ProgramaDao.class).findNomePrograma(programa.getId());
			nomePrograma = programa.getNome();
		}

		if (checkModalidade) {
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista);
			idModalidade = modalidade.getId();
		}

		if (checkPeriodo) {
			ValidatorUtil.validateRequiredFiltroBusca(periodo, "Período da Avaliação", lista);
			idPeriodo = periodo.getId();
		}

		if (checkEtapa) {
			ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa da Avaliação", lista);
			idEtapa = etapa.getId();
		}

		if (!lista.isEmpty()) {
			addMensagens(lista);
			return CONSULTA;
		}

		if(getUsuarioLogado().coordenadorArea()){
			List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
			areas.addAll(getUsuarioLogado().getCoordenadorArea().getAreas());

			mapaPendencia = getDao(PendenciaChancelaTriagemDao.class)
					.findGeralByPendenteChancela(numSol, anoSol, idEtapa, areas, idModalidade,
							idPeriodo, nomePrograma, idIes);
		}

		qteTotalPropostas = 0;
		if (mapaPendencia.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else {
			for (InstituicaoEnsino keyIes : mapaPendencia.keySet()) {
				qteTotalPropostas += mapaPendencia.get(keyIes).size();
			}
		}

		return redirect(CONSULTA);
	}

	/**
	 * Método responsável pela inicialização de triagem
	 * 
	 * @param proposta
	 * @return
	 * @throws IOException
	 * @throws ArqException
	 */
	public String iniciarRealizarTriagem(PropostaPrograma proposta) throws IOException, ArqException {
		processadorTriagem.atualizaSituacaoTriagem(proposta, TipoSituacaoTriagem.EM_USO);
		
		reset();
		arvore.reset();

		consultador.reset();

		consultador.visualizar(proposta);

		obj = consultador.getObj();
		obj.setSituacao(getGenericDao().findByPrimaryKey(proposta.getSituacao()));
		
		if ((isChancelar() && obj.getSituacao().getTipo().isPendenteChancelaEnquadramento()) 
				|| !obj.getSituacao().isInclusoClientelaTriagemAtualmente()) {
			
			pendenciaChancela = getGenericDao().findByExactField(PendenciaChancelaTriagem.class, "proposta.id", obj.getId());
			
			if (pendenciaChancela != null){
			
				obj.setJustificativa(pendenciaChancela.getJustificativa());
				areaAlteracao = CloneUtil.clone(pendenciaChancela.getAreaConhecimentoNova().getAreaAvaliacao());
				areaConhecimentoAlteracao = CloneUtil.clone(pendenciaChancela.getAreaConhecimentoNova());
				
				if ((areaAlteracao != null && !areaAlteracao.equals(obj.getAreaAvaliacao()))
						|| (areaConhecimentoAlteracao != null && !areaConhecimentoAlteracao.equals(obj.getAreaConhecimento())))
					setAlterarArea(true);
				else
					setAlterarArea(false);
			} else {
				obj.setJustificativa(obj.getSituacao().getDescricao());
				pendenciaChancela = new PendenciaChancelaTriagem();
				areaAlteracao = CloneUtil.clone(obj.getAreaAvaliacao());
				areaConhecimentoAlteracao = CloneUtil.clone(obj.getAreaConhecimento());
			}
		} else {
			pendenciaChancela = new PendenciaChancelaTriagem();
			areaAlteracao = CloneUtil.clone(obj.getAreaAvaliacao());
			areaConhecimentoAlteracao = CloneUtil.clone(obj.getAreaConhecimento());
		}
		
		arvore.setAreaSelecionada(areaConhecimentoAlteracao);
		arvore.setAreaAutocomplete(areaConhecimentoAlteracao);
		arvore.setObj(areaConhecimentoAlteracao);

		return redirect(FORM);
	}
	
	/**
	 * Responsável por apenas salvar o parecer dos consultores
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 * @throws NegocioException 
	 * @throws SQLException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String salvar() throws DAOException, IOException, NegocioException, ConfiguracaoAmbienteException, SQLException {
		iniciarOperacao();
		
		if (!validate())
			return null;

		pendenciaChancela.setProposta(obj);
		pendenciaChancela.setAreaConhecimentoNova(areaConhecimentoAlteracao);
		pendenciaChancela.setJustificativa(obj.getJustificativa());
		processadorTriagem.salvar(pendenciaChancela);
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Parecer");

		finalizarOperacao();
		
		if(isPendenteEnquadramentoArea())
			return consultarTriagem();
		else if(isPendenteChancela())
			return consultarChancela();
		else
			return null;
	}

	/**
	 * Método responsável pela confirmação de realização de triagem
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws SQLException
	 */
	public String confirmar() throws DAOException, IOException, ConfiguracaoAmbienteException, SQLException {
		iniciarOperacao();

		if (!validate())
			return null;

		if (alterarArea) {
			obj.setAreaAvaliacao(areaAlteracao);
			obj.setAreaConhecimento(areaConhecimentoAlteracao);
		}
		try {

			processadorTriagem.cadastrar(obj);

			addMensagemInformacao("Triagem Realizada com Sucesso!");

			finalizarOperacao();

		} catch (NegocioException e) {
			addMensagemErro(e.getMessage());
			return null;
		}
		
		if(isPendenteEnquadramentoArea())
			return consultarTriagem();
		else if(isPendenteChancela())
			return consultarChancela();
		else
			return null;
	}

	/**
	 * Método responsável em confirmar a solicitação de triagem feita pelo consultor
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 */
	public String confirmarConsultor() throws DAOException, IOException {
		iniciarOperacao();

		if (!validate())
			return null;

		if (alterarArea) {
			obj.setAreaAvaliacao(areaAlteracao);
			obj.setAreaConhecimento(areaConhecimentoAlteracao);
		}
		try {

			processadorTriagem.cadastrarPendenciaChancela(obj);

			addMensagemInformacao("Triagem Solicitada com Sucesso!");

			finalizarOperacao();

		} catch (NegocioException e) {
			addMensagemErro(e.getMessage());
		}
		return consultarTriagem();
	}

	/**
	 * Método responsável em realizar a chancela
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws SQLException
	 */
	public String chancelarMarcadas() throws IOException, DAOException, ConfiguracaoAmbienteException, SQLException {

		ListaMensagens lista = new ListaMensagens();
		
		if (!existePendeciaMarcada()) {
			addMensagemAviso("Nenhuma pendência de triagem foi selecionada.");
		} else {
			
			if (confirm.validate(lista)){
			
				List<PendenciaChancelaTriagem> pendencias = new ArrayList<PendenciaChancelaTriagem>();
	
				for (PendenciaChancelaTriagem pend : checkedPendencia.keySet()) {
	
					if (checkedPendencia.get(pend) && !pendencias.contains(pend)) {
						pendencias.add(pend);
						PropostaPrograma prop = pend.getProposta();
						try {
							prop.setAreaAvaliacao(pend.getAreaConhecimentoNova().getAreaAvaliacao());
							prop.setAreaConhecimento(pend.getAreaConhecimentoNova());
							prop.setJustificativa(pend.getJustificativa());
							processadorTriagem.cadastrar(prop);
							lista.addInfo("A triagem da proposta "
									+ prop.getNumeroAno()
									+ " foi chancelada com sucesso.");
						} catch (NegocioException e) {
							lista.addErro("Erro ao realizar a chancela para proposta "
									+ prop.getNumeroAno() + ".");
						}
					}
	
				}
			}

		}
		addMensagens(lista);
		return consultarChancela();
	}

	/**
	 * Método responsável por retornar se existe pendência marcada
	 * 
	 * @return
	 */
	public boolean existePendeciaMarcada(){
		
		boolean existe = false;
		
		for (PendenciaChancelaTriagem pend : checkedPendencia.keySet()) {
			if (checkedPendencia.get(pend)){
				existe = true;
				break;
			}
				
		}
		return existe;
	}
	
	/**
	 * Método responsável na busca de área de avaliação
	 * 
	 * @throws DAOException
	 */
	public void buscarAreaAvaliacao() throws DAOException {
		areaConhecimentoAlteracao = getGenericDao().findByPrimaryKey(
				arvore.getAreaSelecionada());
		areaAlteracao = areaConhecimentoAlteracao.getAreaAvaliacao();
	}

	/**
	 * Método responsável pela alteração de exibição
	 * 
	 * @param event
	 */
	public void alterarExibicao(ValueChangeEvent event) {
		setAlterarArea((boolean) event.getNewValue());
		if (!isAlterarArea()) {
			areaAlteracao = CloneUtil.clone(obj.getAreaAvaliacao());
			areaConhecimentoAlteracao = CloneUtil.clone(obj.getAreaConhecimento());
			arvore.setAreaSelecionada(areaConhecimentoAlteracao);
			arvore.setAreaAutocomplete(areaConhecimentoAlteracao);
			arvore.setObj(areaConhecimentoAlteracao);
		} else if (isChancelar() && ValidatorUtil.isNotEmpty(pendenciaChancela)){
			areaAlteracao = CloneUtil.clone(pendenciaChancela.getAreaConhecimentoNova().getAreaAvaliacao());
			areaConhecimentoAlteracao = CloneUtil.clone(pendenciaChancela.getAreaConhecimentoNova());
			arvore.setAreaSelecionada(areaConhecimentoAlteracao);
			arvore.setAreaAutocomplete(areaConhecimentoAlteracao);
			arvore.setObj(areaConhecimentoAlteracao);
		}

	}

	/**
	 * Responsável por confirmar os campos obrigatórios
	 * 
	 * @return
	 */
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();

		if (!alterarArea) {
			if (!areaAlteracao.equals(obj.getAreaAvaliacao()) || !areaConhecimentoAlteracao.equals(obj.getAreaConhecimento()))
				lista.addErro("Foi detectado que houve alteração na área de avaliação e/ou área de conheciemnto, porém foi selecionado que a proposta não necessita de mudança de área.");
		} else {
			if (areaAlteracao.equals(obj.getAreaAvaliacao()) && areaConhecimentoAlteracao.equals(obj.getAreaConhecimento()))
				lista.addErro("Foi detectado que não houve alteração na área de avaliação nem área de conhecimento, porém foi selecionado que a proposta necessita de mudança de área.");
		}

		ValidatorUtil.validateRequired(obj.getJustificativa(), "Parecer", lista);

		if(!ValidatorUtil.isEmpty(obj.getJustificativa()))
			ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 4000, "Parecer", lista);

		confirm.validate(lista);

		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
	}

	/**
	 * Método utilizado por retorna a listagem de Programa associados a Instituição de Ensino
	 * selecionada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public void atualizarProgramas(AjaxBehaviorEvent a)
			throws ConfiguracaoAmbienteException, Exception {
		checkIes = true;
		if (ies != null && ies.getId() != 0)
			programas = toSelectItens(
					getDao(ProgramaDao.class).findByIES(ies.getId()), "id",
					"descricao");
		else
			programas = toSelectItens(new ArrayList<Programa>(), "id",
					"descricao");
	}

	/**
	 * Método responsável em marcar as propostas de chancela
	 * 
	 * @param e
	 */
	public void marcarPropostas(ValueChangeEvent e) {
		marcarTodas = (boolean) e.getNewValue();
		if (marcarTodas) {
			for (List<PendenciaChancelaTriagem> props : mapaPendencia.values()) {
				for (PendenciaChancelaTriagem pend : props) {
					checkedPendencia.put(pend, Boolean.TRUE);
				}
			}
		} else {
			for (List<PendenciaChancelaTriagem> props : mapaPendencia.values()) {
				for (PendenciaChancelaTriagem pend : props) {
					checkedPendencia.put(pend, Boolean.FALSE);
				}
			}
		}

	}

	/**
	 * Recupera todas as modalidades existentes
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(
				getGenericDao()
						.findAll(ProgramaModalidade.class, "nome", "ASC"),
				"id", "nome");
	}

	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		if (isCoordenadorArea()) {
			areas.add(getUsuarioLogado().getCoordenadorArea()
					.getAreaAvaliacao());
		} else if (getModuloAtual() == Modulo.PORTAL_CONSULTOR
				&& getUsuarioLogado().getConsultor().getAreasAvaliacao() != null) {
			areas.addAll(getUsuarioLogado().getConsultor().getAreasAvaliacao());
		}
		return toSelectItens(areas, "id", "nome");
	}

	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(
				getGenericDao().findAll(PeriodoAvaliacao.class,
						"nmPeriodoAvaliacao", "ASC"), "id",
				"nmPeriodoAvaliacao");
	}

	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(
				getGenericDao().findAll(EtapaAvaliacao.class,
						"nmEtapaAvaliacao", "ASC"), "id", "nmEtapaAvaliacao");
	}
	
	/**
	 * Recupera a situação da proposta selecionada
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSituacoes() throws Exception {
		List<SelectItem> situacoes = new ArrayList<SelectItem>();
		situacoes.add(new SelectItem(0, "--Selecione--"));
		situacoes.add(new SelectItem(TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA, TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA_DESC));
		situacoes.add(new SelectItem(TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO, TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO_DESC));
		situacoes.add(new SelectItem(TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO, TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO_DESC));
		return situacoes;
	}

	/**
	 * Recupera a quantidade de propostas de triagem
	 * 
	 * @return
	 */
	public long getQntPropostasRealizarTriagem() {
		List<Long> idsArea = new ArrayList<Long>();
		List<Long> idsEventos = null;
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR) {
			
			idsEventos = getUsuarioLogado().getConsultor().getEventosSAE();
			
			if (getUsuarioLogado().getConsultor().getAreasAvaliacao() != null) {
				for (AreaAvaliacao area : getUsuarioLogado().getConsultor()
						.getAreasAvaliacao())
					idsArea.add(area.getId());
			} else {
				return 0;
			}
		} else if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA) {
			idsArea.add(getUsuarioLogado().getCoordenadorArea()
					.getAreaAvaliacao().getId());
		}

		if (idsArea.isEmpty())
			return 0;
		else
			return getDao(ContextoAvaliacaoDao.class)
				.qtdSolicitacoesPropostaTriagem(idsArea,
						TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA,
						idsEventos);
	}
	
	/**
	 * Responsável por retornar a quantidade de propostas de consultores relacionados a 
	 * triagem
	 * 
	 * @return
	 */
	public long getQntPropostasConsultorRelTriagem(){
		List<Long> idsArea = new ArrayList<Long>();
		
		if(getUsuarioLogado().getConsultor() == null)
			return 0;
		if (getUsuarioLogado().getConsultor().getAreasAvaliacao() != null) {
			for (AreaAvaliacao area : getUsuarioLogado().getConsultor()
					.getAreasAvaliacao())
				idsArea.add(area.getId());
		}
		
		if (idsArea.isEmpty())
			return 0;
		else
			return getDao(ContextoAvaliacaoDao.class)
				.qtdSolicitacoesPropostaTriagem(idsArea,
						TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA,
						getUsuarioLogado().getConsultor().getEventosSAE());
	}
	
	/**
	 * Verifica se existe proposta relaciondao ao consultor
	 * 
	 * @return
	 */
	public boolean existePropostasConsultor(){
		return getQntPropostasConsultorRelTriagem() > 0;
	}
	
	/**
	 * Recupera a quantidade de propostas pendentes em relação a triagem
	 * 
	 * @return
	 */
	public long getQntPropostasPendenteTriagem() {
		List<Long> idsArea = new ArrayList<Long>();
		if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA) {
			idsArea.add(getUsuarioLogado().getCoordenadorArea()
					.getAreaAvaliacao().getId());
		}

		if (idsArea.isEmpty())
			return 0;
		else
			return getDao(ContextoAvaliacaoDao.class)
				.qtdSolicitacoesPropostaTriagem(idsArea,
						TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO,
						null);
	}
	
	/**
	 * Verifica se a situação da proposta está pendente em triagem
	 * 
	 * @return
	 */
	public boolean isPendenteEnquadramentoArea(){
		return situacao == TipoSituacaoProposta.PENDENTE_ENQUADRAMENTO_AREA;
	}
	
	/**
	 * Verifica se a situação da proposta foi realizada a triagem
	 * 
	 * @return
	 */
	public boolean isEnquadramentoRealizado(){
		return situacao == TipoSituacaoProposta.ENQUADRAMENTO_REALIZADO;
	}
	
	/**
	 * Verifica se a situação da proposta está pendente de chancela
	 * 
	 * @return
	 */
	public boolean isPendenteChancela(){
		return situacao == TipoSituacaoProposta.PENDENTE_CHANCELA_COORD_AREA_ENQUADRAMENTO;
	}
	
	public boolean isAutorizado(){
		return getMBean(SegurancaMBean.class).isAutorizado(TRANSACAO);
	}

	public AreaAvaliacao getAreaAlteracao() {
		return areaAlteracao;
	}

	public void setAreaAlteracao(AreaAvaliacao areaAlteracao) {
		this.areaAlteracao = areaAlteracao;
	}

	public boolean isAlterarArea() {
		return alterarArea;
	}

	public void setAlterarArea(boolean alterarArea) {
		this.alterarArea = alterarArea;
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

	public Map<InstituicaoEnsino, List<PropostaPrograma>> getMapaPropostas() {
		return mapaPropostas;
	}

	public void setMapaPropostas(
			Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas) {
		this.mapaPropostas = mapaPropostas;
	}

	public List<SelectItem> getProgramas() {
		return programas;
	}

	public void setProgramas(List<SelectItem> programas) {
		this.programas = programas;
	}

	public int getQteTotalPropostas() {
		return qteTotalPropostas;
	}

	public void setQteTotalPropostas(int qteTotalPropostas) {
		this.qteTotalPropostas = qteTotalPropostas;
	}

	public Map<PendenciaChancelaTriagem, Boolean> getCheckedPendencias() {
		return checkedPendencia;
	}

	public void setCheckedPendencias(
			Map<PendenciaChancelaTriagem, Boolean> checkedPropostas) {
		this.checkedPendencia = checkedPropostas;
	}

	public boolean isMarcarTodas() {
		return marcarTodas;
	}

	public void setMarcarTodas(boolean marcarTodas) {
		this.marcarTodas = marcarTodas;
	}

	public Map<InstituicaoEnsino, List<PendenciaChancelaTriagem>> getMapaPendencia() {
		return mapaPendencia;
	}

	public void setMapaPendencia(
			Map<InstituicaoEnsino, List<PendenciaChancelaTriagem>> mapaPendencia) {
		this.mapaPendencia = mapaPendencia;
	}

	public boolean isCoordenadorArea() {
		return getUsuarioLogado().coordenadorArea() && getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().equals(obj.getAreaAvaliacao());
	}
	
	public boolean isConsultor() {
		return (getUsuarioLogado().consultor() || isCoordenadorArea()) && getModuloAtual() == Modulo.PORTAL_CONSULTOR;
	}
	
	public boolean isChancelar() {
		return  (getUsuarioLogado().coordenadorArea() && getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA);
	}

	public long getSituacao() {
		return situacao;
	}

	public void setSituacao(long situacao) {
		this.situacao = situacao;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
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
	
}