package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAreaQuesitoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreencMetadadoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPreenchidaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaPreenchidaQualidadeDao;
import br.gov.capes.sucupira.avaliacao.dao.GrupoConceitoDao;
import br.gov.capes.sucupira.avaliacao.dao.MudancaAreaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAreaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreencMetadado;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreencItemQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQualidade;
import br.gov.capes.sucupira.avaliacao.dominio.FichaPreenchidaQuesito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.QuesitoFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.AcessoFichaHelper;
import br.gov.capes.sucupira.avaliacao.helper.ValidadorPreenchimentoFichaHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFichaReconsideracao;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar as operações que envolve o preenchimento de uma ficha 
 * de avaliação de reconsideração
 * 
 * @author Taeko Elias
 *
 */

@Named
@SessionScoped
public class PreenchimentoFichaReconsideracaoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorReconsideracao {

	private Logger log = LoggerFactory.getLogger(PreenchimentoFichaReconsideracaoMBean.class);
	
	private static final long serialVersionUID = 3954595678706245173L;

	private final static String ABA_IDENTIFICACAO = "aba_identificacao";
	private final static String ABA_QUESITO = "aba_quesito";
	private final static String ABA_QUALIDADE_DADOS = "aba_qualidade";
	private final static String ABA_NOTA_FINAL = "aba_nota_final";
	private final static String ABA_QUESITO_EXCELENCIA = "aba_excelencia";
	private final static String ABA_COMPLEMENTO = "aba_complemento";
	private final static String ABA_DILIGENCIA = "aba_diligencia";
	private final static String ABA_RECONSIDERACAO = "aba_reconsideracao";
	
	private final static String FICHA_PREENCHIMENTO = "/avaliacao/reconsideracao/formPreenchimentoFicha";
	
	private final static String TRANSACAO_CURSOS_NOVOS = "cursosNovos_preenchimentoFichaReconsideracao_gerenciar";
	
	private final static String TRANSACAO_PROGRAMAS = "avaliacaoPrograma_preenchimentoFichaReconsideracao_gerenciar";
	
	private final static String TRANSACAO_MINTER_DINTER = "minterDinter_preenchimentoFichaReconsideracao_gerenciar";
	
	private final static String TRANSACAO_CONSULTAR_CURSOS_NOVOS = "cursosNovos_fichaReconsideracao_consultar";
	
	private final static String TRANSACAO_CONSULTAR_PROGRAMAS = "avaliacaoPrograma_fichasReconsideracao_consultar";
	
	private final static String TRANSACAO_CONSULTAR_MINTER_DINTER = "minterDinter_fichaReconsideracao_consultar";
	
	private final static String LISTAGEM = "/avaliacao/reconsideracao/listaPreenchimentoReconsideracao";
	
	/** Responsável pelas validações de regra referenete a ficha */
	@EJB
	private ProcessadorPreenchimentoFichaReconsideracao processador;
	
	/** Responsável pelas validações de regra referenete a ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processadorFicha;
	
	/** Representa o consultador de consideração */
	@Inject
	private ConsultadorReconsideracaoMBean consultador;
	
	/** Responsável pelas consultas referentes a Diligência */ 
	@Inject
	private DiligenciaPropostaMBean diligenciaProposta;
	
	/** Representa a árvore de área de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;

	/** Validador de regras do preenchimento da ficha de avaliação */
	@Inject
	private ValidadorPreenchimentoFichaHelper validador;
	
	/** Indica uma lista de quesitos de Excelência */
	private List<FichaAreaQuesito> quesitosExcelencia;
	
	/** Indica o preenchimento de quesito de excelencia */
	private FichaPreenchidaQuesito preenchimentoQuesitoExcelencia;
	
	/** Indica um map de preenchimento de quesitos Excelencia*/
	private Map<Long, FichaPreenchidaQuesito> mapaPreenchimentoQuesitoExcelencia;
	
	/** Representa as diligências */
	private List<AbstractDiligencia> diligencias;
	
	private List<AbstractDiligencia> diligenciasAvaliacao;
	
	/** Indica uma lista de quesitos de ficha */
	private List<FichaAreaQuesito> quesitosFicha;

	/** Indica o preenchimento de quesito */
	private FichaPreenchidaQuesito preenchimentoQuesito;
	
	/** Indica um map de preenchimento de quesitos */
	private Map<FichaPreencItemQuesito, Object> mapaPreenchimentoQuesito;
	
	/** Representa a área de conhecimento */
	private AreaConhecimento area;
	
	/** Representa o identificador de quesito */
	private Long idQuesitoArea;
	
	/** Representa o identificador de quesito de excelencia */
	private Long idQuesitoAreaExcelencia;
	
	/** Representa a exibição de tendências */
	private boolean exibeTendenciaDominante;
	
	/** Indica a mudança de área */
	private boolean mudancaArea;
	
	/** Indica se existe diligência */
	private boolean existeDiligenciaFicha;
	
	private boolean existeDiligenciaFichaAvaliacao;
	
	/** Representa o pedido de diligência */
	private boolean necessitaDiligencia;
	
	private boolean acessoCoordArea;
	
	/** Repesenta que selecionou a opção de mudar area*/
	private boolean mudarArea;

	/** Representa a aba atual do preenchimento */
	private String abaAtual;
	
	private FichaAvaliacaoProposta informacoesFichaProposta;
	
	private boolean interrompeSalvamentoAutomatico;
	
	private String mensagemQtdCaracteres = null;
	
	/**
	 * Construtor Padrão
	 */
	public PreenchimentoFichaReconsideracaoMBean() {
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = null;
		
		quesitosFicha = new ArrayList<FichaAreaQuesito>();
		quesitosExcelencia = new ArrayList<FichaAreaQuesito>();
		idQuesitoArea = (long) 0;
		idQuesitoAreaExcelencia = (long) 0;
		
		preenchimentoQuesito = new FichaPreenchidaQuesito();
		preenchimentoQuesitoExcelencia = new FichaPreenchidaQuesito();
		
		mapaPreenchimentoQuesitoExcelencia = new HashMap<Long, FichaPreenchidaQuesito>();
		mapaPreenchimentoQuesito = new HashMap<FichaPreencItemQuesito, Object>();
		
		exibeTendenciaDominante = false;

		mudancaArea = false;
		area = new AreaConhecimento();
		
		necessitaDiligencia = false;
		existeDiligenciaFicha = false;
		diligencias = new ArrayList<AbstractDiligencia>();
		
		informacoesFichaProposta = new FichaAvaliacaoProposta();

		if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA)
			acessoCoordArea = true;
		else
			acessoCoordArea = false;
		
		interrompeSalvamentoAutomatico = false;

	}
	
	/**
	 * Responsável por redirecionar para a página de listagem de cursos novos
	 * 
	 * @return
	 * @throws Exception
	 */
	public String listarAvaliacaoCursosNovos() throws Exception{
		reset();
		consultador.reset();
		obj = new FichaAvaliacaoProposta();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		abaAtual = ABA_IDENTIFICACAO;
		
		return consultador.consultar();
	}

	public long getQtdReconsideracaoProgramas() throws NegocioException {
		reset();
		obj = new FichaAvaliacaoPrograma();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		abaAtual = ABA_IDENTIFICACAO;
		
		try {
			return consultador.getQtdReconsideracaoProgramas();
		} catch (DAOException e) {
			return 0;
		}
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem de programas
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarAvaliacaoProgramas() throws Exception{
		reset();
		obj = new FichaAvaliacaoPrograma();
		
		setInfoConsultador();
		
		consultador.setExibirPaginacao(true);
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		abaAtual = ABA_QUESITO;
		
		return consultador.consultar();
	}
	
	public long getQtdReconsideracaoAvaliacaoCursosNovos() throws Exception{
		return consultador.getQtdReconsideracaoCursosNovos();
	}
	public long getQtdReconsideracaoMinterDinter() throws Exception{
		return consultador.getQntFichasMinterDinter();
	}
	
	public String cancelar(){
		finalizarOperacao();
		reset();
        obj = new FichaAvaliacaoProposta();
        TipoAvaliacao tpAvaliacao = consultador.getTipo();
		setInfoConsultador();
		if (tpAvaliacao.isCursosNovos()) {
			consultador.setObj(new FichaAvaliacaoProposta());
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		} else if (tpAvaliacao.isMinterDinter()) {
			consultador.setObj(new FichaAvaliacaoMinterDinter());
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		} else if (tpAvaliacao.isPrograma()) {
			consultador.setObj(new FichaAvaliacaoPrograma());
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		}
		return redirect(LISTAGEM);
	}
	
	
	/**
	 * Responsável por redirecionar para a página de listagem de proposta Minter/Dinter
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String listarMinterDinter() throws Exception{
		reset();
		obj = new FichaAvaliacaoMinterDinter();
		
		setInfoConsultador();
		
		consultador.setObj(new FichaAvaliacaoMinterDinter());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		abaAtual = ABA_IDENTIFICACAO;
		
		return consultador.consultar();
	}
	
	public String listarVisualizacaoDAV() throws Exception{
		
		reset();
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Ficha de Reconsideração da Avaliação");
		consultador.setBloqueioSelecionar(true);
		consultador.setConsiderarValidadeClientela(false);
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		
		if (getModuloAtual() == Modulo.GESTAO_CURSOS_NOVOS){
			obj = new FichaAvaliacaoProposta();
			consultador.setObj(new FichaAvaliacaoProposta());
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		} else if (getModuloAtual() == Modulo.GESTAO_MINTER_DINTER){
			obj = new FichaAvaliacaoMinterDinter();
			consultador.setObj(new FichaAvaliacaoMinterDinter());
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		} else if (getModuloObjAtual().isAvaliacaoProgramas()){
			obj = new FichaAvaliacaoPrograma();
			consultador.setObj(new FichaAvaliacaoPrograma());
			consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		}
		
		checarTransacaoListagem(obj);
		
		return consultador.consultar();
	}
	

	/**
	 * Seta as informações em comum de todas as propostas no consultador
	 */
	private void setInfoConsultador(){
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Preenchimento da Ficha de Reconsideração");
		consultador.setBloqueioSelecionar(false);
		consultador.setConsiderarValidadeClientela(true);
		
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		
		consultador.setExibirSituacaoFicha(true);
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO, TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO_DESC));
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.EM_USO, TipoSituacaoFichaPreenchida.EM_USO_DESC));
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE_DESC));
		consultador.getListaSituacoesFicha().add(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE, TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE_DESC));
		
		consultador.setExibirSituacao(true);
		consultador.setDisableSituacao(true);
		consultador.setCheckSituacao(true);
		
		List<SelectItem> situacoes = new ArrayList<SelectItem>();
		
		if(isAvaliacaoPrograma()){
			consultador.setExibirNumeroAno(false);
			consultador.setSituacao(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
			consultador.getListaSituacoes().add(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO);
			situacoes.add(new SelectItem(TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO, TipoSituacaoAvaliacaoPrograma.PENDENTE_ANALISE_MERITO_RECONSIDERACAO_DESC));
		}else{
			consultador.setSituacao(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
			consultador.getListaSituacoes().add(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO);
			situacoes.add(new SelectItem(TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO, TipoSituacaoProposta.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC));
		}
		
		consultador.setComboSituacaoAvaliacao(situacoes);
		
		if (getModuloAtual() == Modulo.PORTAL_CONSULTOR)
			consultador.getListaAreaAvaliacao().addAll(getUsuarioLogado().getConsultor().getAreasAvaliacao());
		else if (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA){
			acessoCoordArea = true;
			if (getUsuarioLogado().getCoordenadorArea().getAreas().isEmpty())
				consultador.getListaAreaAvaliacao().add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
			else
				consultador.getListaAreaAvaliacao().addAll(getUsuarioLogado().getCoordenadorArea().getAreas());
		}
	}
	
	@Override
	public String selecionar(Reconsideracao reconsideracao) throws ConfiguracaoAmbienteException, Exception {
		return null;
	}

	@Override
	public String selecionarFicha(AbstractFichaAvaliacao ficha) throws ConfiguracaoAmbienteException, Exception {
		return preCadastrar(ficha);
	}

	/**
	 * Responsável por redirecionar para a página do caso de uso
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException FichaPreenchidaQuesito
	 * @throws ServicoDocumentosException 
	 * @throws NegocioException 
	 */
	private String preCadastrar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, DAOException, ServicoDocumentosException, NegocioException{
		
		checarTransacao(abstractFicha);
		
		reset();
		arvore.reset();
		consultador.setFichasAvaliacao(new ArrayList<AbstractFichaAvaliacao>());
		
		iniciarOperacao();
		
		carregaDadosFichaAreaAvaliacao(abstractFicha);
		
		obj.getPreenchimentoFicha().setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setConteudoMetadados(getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setHistorico(getDao(FichaAvaliacaoPreenchidaDao.class).findHistorico(obj.getPreenchimentoFicha().getId()));
		obj.getPreenchimentoFicha().setPreenchimentoQualidade(getDao(FichaPreenchidaQualidadeDao.class).findByPreenchimentoFicha(obj.getPreenchimentoFicha().getId()));
		
		quesitosFicha = getDao(FichaAreaQuesitoDao.class).findAllByFichaArea(obj.getFicha().getId(), getAreaAvaliacao().getId());
		quesitosExcelencia = getDao(FichaAreaQuesitoDao.class).findQuesitosExcelencia(obj.getFicha().getId(), getAreaAvaliacao().getId());
		
		if(obj.isAvaliacaoCursosNovos())
			mudancaArea = getDao(MudancaAreaPropostaDao.class).existeSolicitacaoMudancaAreaEmAndamento(getFichaProposta().getProposta().getId(), obj.getPreenchimentoFicha().getId());
		
		exibeTendenciaDominante = getExibirTentenciaDominante();
		
		if (obj.isAvaliacaoCursosNovos()) {
			if (obj.getPreenchimentoFicha().getId() != 0) {
				diligencias = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, null, SubtipoEtapa.RECONSIDERACAO, null);
				diligenciasAvaliacao = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), 
						Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, null, SubtipoEtapa.ANALISE, null);
			}
				
			existeDiligenciaFicha = ValidatorUtil.isNotEmpty(diligencias);
		}
		
		if (obj.isAvaliacaoPrograma()) {
			informacoesFichaProposta = getDao(FichaAvaliacaoPropostaDao.class).findByIdPrograma(obj.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(informacoesFichaProposta))
				informacoesFichaProposta.setProposta(getGenericDao().findByPrimaryKey(PropostaPrograma.class, informacoesFichaProposta.getProposta().getId()));
		}
		
		if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getConteudoMetadados())) {
			for (FichaAvaliacaoPreencMetadado c : obj.getPreenchimentoFicha().getConteudoMetadados()) {
				if(c.getDetalhe().isInHabilitaConteudo()) {
					String conteudo = c.getConteudo();
					if (ValidatorUtil.isEmpty(c.getDetalhe().getDescricao())) {
						if (ValidatorUtil.isNotEmpty(conteudo)) {
							for (SelectItem item : getSimNao()) {
								if (item.getLabel().equalsIgnoreCase(conteudo)) {
									c.getDetalhe().setInRespostaSim((boolean) item.getValue());
									break;
								}
							}
						}
					} else {
						if (ValidatorUtil.isNotEmpty(conteudo)) {
							c.getDetalhe().setInRespostaSim(true);
						}
					}
				}
			}
		}
		
		SituacaoFichaPreenchida situacaoEntrada = getDao(FichaAvaliacaoPreenchidaDao.class).findSituacaoAtual(obj.getPreenchimentoFicha().getId());
		
		try {
			processador.verificaPermissaoPreenchimento(obj,acessoCoordArea,false);
			
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
		inicializarDadosReconsideracao();
		if (!obj.isAvaliacaoPrograma() && situacaoEntrada.getTipo().isSolicitadaReconsideracao())
			inicializarDadosAvaliacao();
		
		validaRegrasPreenchimento();
		
		if (isAvaliacaoPrograma())
			abaAtual = ABA_QUESITO;
		else
			abaAtual = ABA_IDENTIFICACAO;
		return redirect(FICHA_PREENCHIMENTO);
	}
	
	private void inicializarDadosAvaliacao(){
		
		if (!ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoFinalComissao()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalMestrado(obj.getPreenchimentoFicha().getConceitoFinalComissao());
		
		if (!ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoFinalDoutorado()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalDoutorado(obj.getPreenchimentoFicha().getConceitoFinalDoutorado());
		
		if (!ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoQualidade()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoQualidade(obj.getPreenchimentoFicha().getConceitoQualidade());
		
		if(obj.isAvaliacaoPrograma()){
			for(FichaPreenchidaQualidade quesitos : obj.getPreenchimentoFicha().getPreenchimentoQualidade()){
				if (!ValidatorUtil.isEmpty(quesitos.getConceitoComissao()))
					quesitos.setConceitoReconsideracao(quesitos.getConceitoComissao());
			}
		}
		
		if(obj.getPreenchimentoFicha().isProgramaElegivel()){
			
			for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()){
				
				if(!ValidatorUtil.isEmpty(preenchimentoQuesito.getConceitoComissao()))
					preenchimentoQuesito.setConceitoReconsideracao(preenchimentoQuesito.getConceitoComissao());
				
				for(FichaPreencItemQuesito i : preenchimentoQuesito.getPreenchimentoItens()) {

					if (!ValidatorUtil.isEmpty(i.getAvaliacao()))
						i.setAvaliacaoReconsideracao(i.getAvaliacao());
				}
			}
		}
		
		Long situacaoAnterior = processador.getSituacaoAnteriorAtualFicha(obj.getPreenchimentoFicha().getId());
		
		for(FichaPreenchidaQuesito quesitos : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()){
			
			if (!ValidatorUtil.isEmpty(quesitos.getConceitoComissao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
				quesitos.setConceitoReconsideracao(quesitos.getConceitoComissao());
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()) {
				
				if (!ValidatorUtil.isEmpty(i.getAvaliacao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
					i.setAvaliacaoReconsideracao(i.getAvaliacao());
			}
			
		}
	}
	
	private void inicializarDadosReconsideracao() {
		inicializaTransienteReconsideracao();
		
		obj.getPreenchimentoFicha().getReconsideracao().setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", obj.getPreenchimentoFicha().getReconsideracao().getId()));
		
		for(FichaPreenchidaQuesito quesitos : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()){
			if (idQuesitoArea > 0 && quesitos.getQuesito().getId() == idQuesitoArea)
				preenchimentoQuesito = quesitos.clone();
			
		}
		
		if(obj.getPreenchimentoFicha().isProgramaElegivel()){
			for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()){
				if (idQuesitoAreaExcelencia > 0 && preenchimentoQuesito.getQuesito().getId() == idQuesitoAreaExcelencia)
					preenchimentoQuesitoExcelencia = preenchimentoQuesito.clone();
			}
		}
	}
	
	private void inicializaTransienteReconsideracao(){
		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalMestrado()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalMestrado(new ItemGrupoConceito());
		
		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalDoutorado()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalDoutorado(new ItemGrupoConceito());
		
		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoQualidade()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoQualidade(new ItemGrupoConceito());
		
		if(obj.isAvaliacaoPrograma()){
			for(FichaPreenchidaQualidade quesitos : obj.getPreenchimentoFicha().getPreenchimentoQualidade()){
				if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()))
					quesitos.setConceitoReconsideracao(new ItemGrupoConceito());
			}
		}
		
		Long situacaoAnterior = processador.getSituacaoAnteriorAtualFicha(obj.getPreenchimentoFicha().getId());
		
		if(obj.getPreenchimentoFicha().getReconsideracao().isProgramaElegivel()){
			
			for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()){
				
				if(ValidatorUtil.isEmpty(preenchimentoQuesito.getConceitoComissao()))
					preenchimentoQuesito.setConceitoComissao(new ItemGrupoConceito());
				
				if(ValidatorUtil.isEmpty(preenchimentoQuesito.getConceitoReconsideracao()))
					preenchimentoQuesito.setConceitoReconsideracao(new ItemGrupoConceito());
				
				for(FichaPreencItemQuesito i : preenchimentoQuesito.getPreenchimentoItens()) {
					if (ValidatorUtil.isEmpty(i.getAvaliacao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
						i.setAvaliacao(new ItemGrupoConceito());
					
					if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
						i.setAvaliacaoReconsideracao(new ItemGrupoConceito());
				}
			}
		}
		
		for(FichaPreenchidaQuesito quesitos : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()){
			
			if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
				quesitos.setConceitoReconsideracao(new ItemGrupoConceito());
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()) {
				if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
					i.setAvaliacaoReconsideracao(new ItemGrupoConceito());
			}
		}
	}
	
	/**
	 * 
	 */
	private void verificarDadosReconsideracao() {
		
		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalMestrado()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalMestrado(new ItemGrupoConceito());
		
		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalDoutorado())) 
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalDoutorado(new ItemGrupoConceito());
		
		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoQualidade()))
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoQualidade(new ItemGrupoConceito());
		
		Long situacaoAnterior = processador.getSituacaoAnteriorAtualFicha(obj.getPreenchimentoFicha().getId());
		
		mapaPreenchimentoQuesitoExcelencia = new HashMap<Long, FichaPreenchidaQuesito>();
		if(obj.getPreenchimentoFicha().getReconsideracao().isProgramaElegivel()){
			
			for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()){
				if(ValidatorUtil.isEmpty(preenchimentoQuesito.getConceitoComissao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
					preenchimentoQuesito.setConceitoComissao(new ItemGrupoConceito());
				
				if(ValidatorUtil.isEmpty(preenchimentoQuesito.getConceitoReconsideracao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO)) 
					preenchimentoQuesito.setConceitoReconsideracao(new ItemGrupoConceito());
				
				for(FichaPreencItemQuesito i : preenchimentoQuesito.getPreenchimentoItens()) {
					
					if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
						i.setAvaliacaoReconsideracao(new ItemGrupoConceito());
					
				}
				
				mapaPreenchimentoQuesitoExcelencia.put(preenchimentoQuesito.getQuesito().getId(), preenchimentoQuesito);
				
				if (idQuesitoAreaExcelencia > 0 && preenchimentoQuesito.getQuesito().getId() == idQuesitoAreaExcelencia)
					preenchimentoQuesitoExcelencia = preenchimentoQuesito.clone();
			}
		}
		
		mapaPreenchimentoQuesito = new HashMap<FichaPreencItemQuesito, Object>();
		for(FichaPreenchidaQuesito quesitos : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()){
			
			if(ValidatorUtil.isEmpty(quesitos.getConceitoReconsideracao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
				quesitos.setConceitoReconsideracao(new ItemGrupoConceito());
			
			for(FichaPreencItemQuesito i : quesitos.getPreenchimentoItens()) {
				
				if(ValidatorUtil.isEmpty(i.getAvaliacaoReconsideracao()) && !situacaoAnterior.equals(TipoSituacaoFichaPreenchida.SOLICITADA_RECONSIDERACAO))
					i.setAvaliacaoReconsideracao(new ItemGrupoConceito());
				
				mapaPreenchimentoQuesito.put(i,  String.valueOf(i.getAvaliacaoReconsideracao().getId()));
			}
			
			if (idQuesitoArea > 0 && quesitos.getQuesito().getId() == idQuesitoArea)
				preenchimentoQuesito = quesitos.clone();
			
		}
		
		for(FichaPreenchidaQualidade fpq : obj.getPreenchimentoFicha().getPreenchimentoQualidade()){
			if(ValidatorUtil.isEmpty(fpq.getConceitoReconsideracao())){
				fpq.setConceitoReconsideracao(new ItemGrupoConceito());
			}
		}
	}
	
	/**
	 * Responsável em verificar se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		
		boolean erro = false;
		
		if(obj.getId() == 0 && obj.isAvaliacaoCursosNovos()){
			long idPreenchimento = getDao(FichaAvaliacaoPropostaDao.class).findIdByPreenchimento(obj);
			
			if(idPreenchimento > 0){
				erro = true;
			}
		}else if(obj.getId() == 0 && obj.isAvaliacaoMinterDinter()){
			long idPreenchimento = getDao(FichaAvaliacaoMinterDinterDao.class).findIdByPreenchimento(obj);
			
			if(idPreenchimento > 0){
				erro = true;
			}
		}else if(obj.getId() == 0 && obj.isAvaliacaoPrograma()){
			long idPreenchimento = getDao(FichaAvaliacaoProgramaDao.class).findIdByPreenchimento(obj);
			
			if(idPreenchimento > 0){
				erro = true;
			}
		}
		
		if(erro){
			addMensagemErro("Foi detectado que já existe um preechimento cadastrado para essa proposta, por favor tente novamente realizar o preenchimento.");
		}
		
		validaRegrasPreenchimento();
		
		return erro;
	}
	
	public void validaRegrasPreenchimento(){
		if (obj.isAvaliacaoPrograma()){
			ListaMensagens mensagens = validador.validaPreenchimentoReconsideracaoFichaAvaliacaoPrograma(getFichaPrograma());
			addMensagensAjax(mensagens,null);
		}
	}
	
	/**
	 * Responsável por salvar os dados preenchidos da ficha de avaliação
	 * 
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String salvar() throws Exception{
		
		checarTransacao(obj);
		
		try{
			if(mudancaArea){ 
				if(area.getAreaAvaliacao().getNome().isEmpty()){
					addMensagemAviso("É necessário informar uma área de avaliação.");
					return null;
				}

			}
		}catch(Exception e){
			addMensagemAviso("É necessário informar uma área de avaliação.");
			return null;

		}
		
		
		if(validate()){
			return redirect(LISTAGEM);
		}
		setParameterRequest("abaFicha");
		
		try {
			interrompeSalvamentoAutomatico = true;
			
			if (ValidatorUtil.isNotEmpty(preenchimentoQuesito))
				populaDadosQuesito();
			
			processador.verificaPermissaoPreenchimento(obj,acessoCoordArea,false);
			
			processador.salvar(obj);
			
			processador.setarSelecioneQuesitos(obj.getPreenchimentoFicha());
			
			verificarDadosReconsideracao();
			addMensagemInformacao("Dados do preenchimento da ficha salvos com sucesso.");
			
			AcessoFichaHelper acessoFichaHelper = new AcessoFichaHelper(getCurrentRequest(),log);
			acessoFichaHelper.validaTokenERedireciona(true);
		} catch (NegocioException e) {
			if (e.getListaMensagens() != null && !e.getListaMensagens().isEmpty())
			addMensagens(e.getListaMensagens());
			return null;
		} finally {
			interrompeSalvamentoAutomatico = false;
		}
				
		return null;
	}
	
	/**
	 * Responsável por salvar os dados preenchidos da ficha de avaliação e liberá-la 
	 * para outro consultor
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String salvarFinalizar() throws Exception{
		checarTransacao(obj);
		try{
			if(mudancaArea){ 
				if(area.getAreaAvaliacao().getNome().isEmpty()){
					addMensagemAviso("É necessário informar uma área de avaliação.");
					return null;
				}

			}
		}catch(Exception e){
			addMensagemAviso("É necessário informar uma área de avaliação.");
			return null;

		}
		
		try {
			if(validate()){
				return redirect(LISTAGEM);
			}
			
			
			
			interrompeSalvamentoAutomatico = true;
			
			if (ValidatorUtil.isNotEmpty(preenchimentoQuesito))
				populaDadosQuesito();
			
			processador.verificaPermissaoPreenchimento(obj,acessoCoordArea,false);
			
			processador.salvar(obj);
			
			processador.setarSelecioneQuesitos(obj.getPreenchimentoFicha());
			
			if(obj.isAvaliacaoPrograma()) {
				validaQtdQuesitosNotaPrograma();
			}
			verificarDadosReconsideracao();
			
			addMensagemInformacao("Dados do preenchimento da ficha salvos com sucesso.");
			
			if(mudancaArea){
				if(isModuloConsultor() && getUsuarioLogado().consultor())
					processadorFicha.solicitarMudancaAreaPropostaConsultor(obj, getFichaProposta().getProposta(), area, false);
				else if((isModuloCoordenadorArea() && getUsuarioLogado().coordenadorArea()) || (isModuloConsultor() && getUsuarioLogado().coordenadorArea()))
					processadorFicha.solicitarMudancaAreaPropostaCoordenador(obj, getFichaProposta().getProposta(), area);
			} else {
				if (necessitaDiligencia){
					if (verificarNecessidadeDiligencia()) {
						verificarDadosReconsideracao();
						processador.liberarPreenchimentoFicha(obj, false);
						finalizarOperacao();
						return diligenciaProposta.iniciarDiligencia(obj, TipoEtapa.RECONSIDERACAO, SubtipoEtapa.RECONSIDERACAO);
					}
				}
			}			
			
			processador.liberarPreenchimentoFicha(obj, false);
			if(mensagemQtdCaracteres!=null) {
				processador.atualizarSituacaoPreenchimento(obj, TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE);	
			}
//			processador.setarSelecioneQuesitos(obj.getPreenchimentoFicha());

//			verificarDadosReconsideracao();

			finalizarOperacao();
			
			return resetarDadosListagem();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			finalizarOperacao();	
			return null;
		} finally {
			interrompeSalvamentoAutomatico = false;
		}
	}
	
	public String resetarDadosListagem() throws Exception {
		if (isAvaliacaoCursosNovos())
			return listarAvaliacaoCursosNovos();
		else if (isAvaliacaoMinterDinter())
			return listarMinterDinter();
		else if (isAvaliacaoPrograma())
			return listarAvaliacaoProgramas();
		
		return consultador.consultar();
	}
	
	public void salvamentoAutomatico(ActionEvent e){
		if (!isExecutaSalvamentoAutomatico())
			return;
		
		if (interrompeSalvamentoAutomatico)
			return;
		
		try {
			
			if (!processador.isPreenchimentoEmUsoUsuarioLogado(obj)){
				addMensagemErroAjax("A ficha não encontra-se em uso ou o usuário logado não corresponde ao consultor que está preenchendo a ficha no momento.", e.getComponent().getClientId());
				return;
			}
			
			if (abaAtual.equals(ABA_QUESITO)){
				processador.salvaAbaQuesito(obj.getPreenchimentoFicha());
			} else if (abaAtual.equals(ABA_QUALIDADE_DADOS) && obj.isAvaliacaoPrograma()){
				processador.salvaAbaQualidadeDados(obj.getPreenchimentoFicha());
			} else if (abaAtual.equals(ABA_NOTA_FINAL)) {
				processador.salvaAbaNotaFinal(obj);
			} else if (abaAtual.equals(ABA_QUESITO_EXCELENCIA)) {
				processador.salvaAbaQuesitoExcelencia(obj.getPreenchimentoFicha());
			} else if (abaAtual.equals(ABA_COMPLEMENTO)){
				processador.salvaAbaComplemento(obj.getPreenchimentoFicha());
			}
			
			processador.setarSelecioneQuesitos(obj.getPreenchimentoFicha());
			
			inicializaTransienteReconsideracao();
			if ((!abaAtual.equals(ABA_IDENTIFICACAO)) && (!abaAtual.equals(ABA_DILIGENCIA)) && (!abaAtual.equals(ABA_RECONSIDERACAO)) && (abaAtual != null))
				addMensagemInformacaoAjax("Dados salvos com sucesso.", e.getComponent().getClientId());
		} catch (Exception ex) {
			ex.printStackTrace();
			addMensagemErroAjax("Ocorreu um erro ao realizar o salvamento automático.", e.getComponent().getClientId());
		}
	}
	
	/**
	 * Verifica se é necessário criar diligência para a proposta e já redireciona o 
	 * usuário para o caso de uso de diligência
	 * 
	 * @return
	 * @throws Exception 
	 */
	private boolean verificarNecessidadeDiligencia() throws Exception{
			
		if (isAvaliacaoCursosNovos()) {
			
			List<AbstractDiligencia> diligencia = getDao(DiligenciaPropostaDao.class).
					findDiligenciaPropostaByFichaPreencStatusTipoEtapa(
							getFichaProposta().getPreenchimentoFicha().getId(),
							Diligencia.EM_PROCESSO_DILIGENCIA,
							TipoEtapa.RECONSIDERACAO, 
							SubtipoEtapa.RECONSIDERACAO,
							null);
		
			if (ValidatorUtil.isEmpty(diligencia))
				return true;
			else {
				
				boolean existeDocumental = false;
				boolean existeVisita = false;
				
				for (AbstractDiligencia dilProp : diligencia) {
					
					for ( SubDiligencia sub : dilProp.getSubDiligencias()){
						if (sub.getTipoSubDiligencia().isSubDiligenciaDocumental())
							existeDocumental = true;
						else if (sub.getTipoSubDiligencia().isSubDiligenciaVisita())
							existeVisita = true;
					}
				}
				
				if (existeDocumental && existeVisita){
					addMensagemErro("Já existe uma diligência cadastrada para a ficha.");
					return false;
				} else {
					return true;
				}
			}
		} else {
			return false;
		}

	}
	
	private void populaDadosQuesito() throws NumberFormatException, DAOException{
			
		if (ValidatorUtil.isNotEmpty(mapaPreenchimentoQuesito)){
		
			for (FichaPreenchidaQuesito q : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()){
				if (q.equals(preenchimentoQuesito)){
					for (FichaPreencItemQuesito i : q.getPreenchimentoItens()) {
						ItemGrupoConceito valor = new ItemGrupoConceito();
						if (mapaPreenchimentoQuesito.containsKey(i)) {
							long idValor = Long.valueOf((String) mapaPreenchimentoQuesito.get(i));
							
							if (idValor > 0)
								valor = getGenericDao().findByPrimaryKey(ItemGrupoConceito.class, idValor);
						}
						
						i.setAvaliacaoReconsideracao(valor);
					}
					q.setConceitoReconsideracao(preenchimentoQuesito.getConceitoReconsideracao());
					q.setApreciacaoReconsideracao(preenchimentoQuesito.getApreciacaoReconsideracao());
					
					preenchimentoQuesito = q.clone();
					break;
				}
			}
		}
	}
	
	public void checarTransacao(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			checkTransacao(TRANSACAO_CURSOS_NOVOS);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			checkTransacao(TRANSACAO_PROGRAMAS);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			checkTransacao(TRANSACAO_MINTER_DINTER);
	}
	
	public void checarTransacaoListagem(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha instanceof FichaAvaliacaoProposta)
			checkTransacao(TRANSACAO_CONSULTAR_CURSOS_NOVOS);
		else if(abstractFicha instanceof FichaAvaliacaoPrograma)
			checkTransacao(TRANSACAO_CONSULTAR_PROGRAMAS);
		else if(abstractFicha instanceof FichaAvaliacaoMinterDinter)
			checkTransacao(TRANSACAO_CONSULTAR_MINTER_DINTER);
	}
	
	/**
	 * Responsável por calcular a tendência dominante dos quesitos
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String calculaTendenciaDominanteQuesitos(){
		return helper.calculaTendenciaDominanteQuesitos(obj.getPreenchimentoFicha().getPreenchimentoQuesitos(), true);
	}
	
	/**
	 * Responsável por calcular a tendência dominante dos quesitos de excelencia
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String calculaTendenciaDominanteItensExcelencia() throws DAOException, NegocioException{
		return helper.tendenciaDominanteItensReconsideracao(preenchimentoQuesitoExcelencia);
	}
	
	/**
	 * Responsável por calcular a tendência dominante dos itens de quesitos
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public String calculaTendenciaDominanteItens() throws Exception{
		
		populaDadosQuesito();
		
		if(isImpossibilitaAlterarConceitoComissao()){
			if(ValidatorUtil.isNotEmpty(preenchimentoQuesito.getPreenchimentoItens().get(0).getAvaliacaoReconsideracao()))
				preenchimentoQuesito.setConceitoReconsideracao(getGenericDao().findByPrimaryKey(preenchimentoQuesito.getPreenchimentoItens().get(0).getAvaliacaoReconsideracao()));
			else
				preenchimentoQuesito.setConceitoReconsideracao(new ItemGrupoConceito());
			selecionaConceitoComissao(null);
		}
		
		validaRegrasPreenchimento();

		return helper.tendenciaDominanteItensReconsideracao(preenchimentoQuesito);
		
	}

	/**
	 * Responsável por interceptar a seleção de diligência
	 * 
	 * @param e
	 */
	public void selecionaDiligencia(ValueChangeEvent e){
		necessitaDiligencia = (boolean) e.getNewValue();
		if(necessitaDiligencia){
			if (obj.isPossuiMestrado()){
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestrado(false);
				obj.getPreenchimentoFicha().getReconsideracao().setNotaMestrado(0);
			}
			if (obj.isPossuiDoutorado()){
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutorado(false);
				obj.getPreenchimentoFicha().getReconsideracao().setNotaDoutorado(0);
			}
		}
	}
	
	/**
	 * Responsável pela selação de mudança de área
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaMudancaArea(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		mudarArea = (Boolean)e.getNewValue();
		if(!mudarArea){
			area = new AreaConhecimento();
			arvore.reset();
		}
	}
	
	/**
	 * Responsável por recuperar os quesitos de excelência
	 * 
	 * @param e
	 */
	public void selecionaProgramaElegivel(ValueChangeEvent e){
		obj.getPreenchimentoFicha().getReconsideracao().setProgramaElegivel((boolean)e.getNewValue());
		
		if(obj.getPreenchimentoFicha().getReconsideracao().isProgramaElegivel()){
			mapaPreenchimentoQuesitoExcelencia = new HashMap<Long, FichaPreenchidaQuesito>();
			quesitosExcelencia = getDao(FichaAreaQuesitoDao.class).findQuesitosExcelencia(obj.getFicha().getId(), getAreaAvaliacao().getId());
			if(isAlterar()){

				obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitosExcelencia(obj.getPreenchimentoFicha().getId()));

				for(FichaPreenchidaQuesito fichaPreenchidaQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()){
					if(ValidatorUtil.isEmpty(fichaPreenchidaQuesito.getConceitoComissao()))
						fichaPreenchidaQuesito.setConceitoComissao(new ItemGrupoConceito());
					
					if(ValidatorUtil.isEmpty(fichaPreenchidaQuesito.getConceitoReconsideracao()))
						fichaPreenchidaQuesito.setConceitoReconsideracao(fichaPreenchidaQuesito.getConceitoComissao());
					
					mapaPreenchimentoQuesitoExcelencia.put(fichaPreenchidaQuesito.getQuesito().getId(), fichaPreenchidaQuesito);
				}
			}
			 
			if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()) ){
				obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(new ArrayList<FichaPreenchidaQuesito>());

				for(FichaAreaQuesito quesitoArea : quesitosExcelencia){
					FichaPreenchidaQuesito preenchimentoQuesitoExcelencia = new FichaPreenchidaQuesito();
					preenchimentoQuesitoExcelencia.inicializaDados();
					preenchimentoQuesitoExcelencia.setQuesito(quesitoArea);
					preenchimentoQuesitoExcelencia.setFichaAvaliacao(quesitoArea.getFicha());
					preenchimentoQuesitoExcelencia.setFichaAreaAvaliacao(quesitoArea.getFichaArea());
					preenchimentoQuesitoExcelencia.setQuesitoFicha(quesitoArea.getQuesito());
					preenchimentoQuesitoExcelencia.setConceitoComissao(new ItemGrupoConceito());
					preenchimentoQuesitoExcelencia.setConceitoReconsideracao(new ItemGrupoConceito());

					for(FichaAreaItemQuesito itemQuesitoArea : quesitoArea.getItens()){
						FichaPreencItemQuesito preenchimentoItem = new FichaPreencItemQuesito();
						preenchimentoItem.inicializaDados();
						preenchimentoItem.setFichaAreaAvaliacao(quesitoArea.getFichaArea());
						preenchimentoItem.setItemQuesito(itemQuesitoArea);
						preenchimentoItem.setItemQuesitoFicha(itemQuesitoArea.getItemQuesito());
						preenchimentoItem.setQuesitoFicha(itemQuesitoArea.getQuesito());
						
						preenchimentoQuesitoExcelencia.getPreenchimentoItens().add(preenchimentoItem);
						
					}
					
					mapaPreenchimentoQuesitoExcelencia.put(preenchimentoQuesitoExcelencia.getQuesito().getId(), preenchimentoQuesitoExcelencia);
					obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().add(preenchimentoQuesitoExcelencia);
				}
			}
		}else{
			quesitosExcelencia = new ArrayList<FichaAreaQuesito>();
			mapaPreenchimentoQuesitoExcelencia = new HashMap<Long, FichaPreenchidaQuesito>();
		}
	}
	
	/**
	 * Responsável por recuperar o conceito da comissão selecionado
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void selecionaConceitoComissao(AjaxBehaviorEvent e) throws Exception{
		//If implementado para atender o "selecione" do conceito do quesito
		//Cuidado, muito cuidado ao mexer.
		if(preenchimentoQuesito.getConceitoReconsideracao()!=null && preenchimentoQuesito.getConceitoReconsideracao().getId()==0) {
			preenchimentoQuesito.setConceitoReconsideracao(null);
			processador.salvarConceitoReconsideracaoSetNull(preenchimentoQuesito);
			preenchimentoQuesito.setConceitoReconsideracao(new ItemGrupoConceito(0));
		}else if(ValidatorUtil.isNotEmpty(preenchimentoQuesito.getConceitoReconsideracao())){
			processador.salvarConceitoReconsideracao(preenchimentoQuesito);
		}
		else
			preenchimentoQuesito.setConceitoReconsideracao(new ItemGrupoConceito());
		
		populaDadosQuesito();
				
		processador.setarSelecioneQuesitos(obj.getPreenchimentoFicha());
		
		validaRegrasPreenchimento();
	}
	
	/**
	 * Responsável por recuperar o conceito da comissão selecionado
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void selecionaConceitoComissaoExcelencia() throws Exception{
		if(!ValidatorUtil.isEmpty(preenchimentoQuesitoExcelencia.getConceitoComissao()))
			mapaPreenchimentoQuesitoExcelencia.put(preenchimentoQuesitoExcelencia.getQuesito().getId(), preenchimentoQuesitoExcelencia);
		else
			preenchimentoQuesitoExcelencia.setConceitoComissao(new ItemGrupoConceito());
	}
	
	public void alteraConceitoFinalMestrado(ValueChangeEvent v) throws DAOException{
		Long id = (Long) v.getNewValue();
		
		if (id != null && id != 0)
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalMestrado(getGenericDao().findByPrimaryKey(ItemGrupoConceito.class, id));
	}
	
	public void alteraConceitoFinalDoutorado(ValueChangeEvent v) throws DAOException{
		Long id = (Long) v.getNewValue();
		
		if (id != null && id != 0)
			obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalDoutorado(getGenericDao().findByPrimaryKey(ItemGrupoConceito.class, id));
	}
	
	/**
	 * Responsável por recuperar o conceito final da comissão selecionado
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void selecionaConceitoFinalMestrado(AjaxBehaviorEvent e) throws Exception{
		if(obj instanceof FichaAvaliacaoProposta ){
			if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalMestrado()))
				obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalMestrado(new ItemGrupoConceito());
		}
		else if(obj instanceof FichaAvaliacaoMinterDinter){
			long id = obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalMestrado().getId();
			if (id > 0) {
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestrado(true);
				
				List<ItemGrupoConceito> conceitos = Arrays.asList(getConceitosComissao().toArray(new ItemGrupoConceito [] {}));
				
				ItemGrupoConceito igc = new ItemGrupoConceito();
				igc.setId(id);
	
				ItemGrupoConceito itemGrupoConceito = conceitos.get(conceitos.indexOf(igc));
				
				if(itemGrupoConceito.getNome().compareToIgnoreCase("sim") == 0)
					obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestrado(true);
				else obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestrado(false);
			} else {
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestrado(false);
			}
		}
	}
	
	/**
	 * Responsável por recuperar o conceito final da comissão selecionado
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void selecionaConceitoFinalDoutorado(AjaxBehaviorEvent e) throws Exception{
		if(obj instanceof FichaAvaliacaoProposta ){
			if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalDoutorado()))
				obj.getPreenchimentoFicha().getReconsideracao().setConceitoFinalDoutorado(new ItemGrupoConceito());
		}
		else if(obj instanceof FichaAvaliacaoMinterDinter){
			long id = obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalDoutorado().getId();
			if (id > 0) {
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutorado(true);
				
				List<ItemGrupoConceito> conceitos = Arrays.asList(getConceitosComissao().toArray(new ItemGrupoConceito [] {}));
				
				ItemGrupoConceito igc = new ItemGrupoConceito();
				igc.setId(id);
	
				ItemGrupoConceito itemGrupoConceito = conceitos.get(conceitos.indexOf(igc));
				
				if(itemGrupoConceito.getNome().compareToIgnoreCase("sim") == 0)
					obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutorado(true);
				else obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutorado(false);
			} else {
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutorado(false);
			}
		}
	}
	
	/**
	 * Atualiza a aprovação da ficha de avaliação
	 * 
	 * @param e
	 */
	public void atualizaAprovacao(AjaxBehaviorEvent e){
		if (!isAvaliacaoPrograma()){
			if(obj.isPossuiMestrado())
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestrado(obj.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() > 2);
				
			if(obj.isPossuiDoutorado())
				obj.getPreenchimentoFicha().getReconsideracao().setAprovadaDoutorado(obj.getPreenchimentoFicha().getReconsideracao().getNotaDoutorado() > 2);
		} else {
			obj.getPreenchimentoFicha().getReconsideracao().setAprovadaMestrado(obj.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() > 2);
			if (getFichaPrograma().isDesmembramentoCursoReconsideracao() && obj.getPreenchimentoFicha().getReconsideracao().getNotaMestrado() != 3)
				getFichaPrograma().setDesmembramentoCursoReconsideracao(false);
		}
		
		validaRegrasPreenchimento();
	}
	
	/**
	 * Responsável por carregar os itens de um determinado quesito
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void carregaItensQuesitos(AjaxBehaviorEvent e) throws Exception{
		if(idQuesitoArea > 0){
			if(!ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitos())){
				populaDadosQuesito();
				for (FichaPreenchidaQuesito fichaQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()){
					if (fichaQuesito.getQuesito().getId() == idQuesitoArea){
						preenchimentoQuesito = CloneUtil.clone(fichaQuesito);
						
						mapaPreenchimentoQuesito = new HashMap<FichaPreencItemQuesito, Object>();
						for (FichaPreencItemQuesito item : fichaQuesito.getPreenchimentoItens()){
							if (ValidatorUtil.isEmpty(item.getAvaliacaoReconsideracao()))
								item.setAvaliacaoReconsideracao(new ItemGrupoConceito());
							
							mapaPreenchimentoQuesito.put(item, String.valueOf(item.getAvaliacaoReconsideracao().getId()));
						}
						
						break;
					}
				}
			}
			
		}else{
			preenchimentoQuesito = new FichaPreenchidaQuesito();
			preenchimentoQuesito.inicializaDados();
		}
		setParameterRequest("abaFicha");
	}
	
	/**
	 * Responsável por carregar os itens de um determinado quesito de excelencia
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void carregaItensQuesitosExcelencia(AjaxBehaviorEvent e) throws Exception{
		if(idQuesitoAreaExcelencia > 0){
			if(!ValidatorUtil.isEmpty(preenchimentoQuesitoExcelencia))
				mapaPreenchimentoQuesitoExcelencia.put(preenchimentoQuesitoExcelencia.getQuesito().getId(), preenchimentoQuesitoExcelencia);
			
			preenchimentoQuesitoExcelencia = mapaPreenchimentoQuesitoExcelencia.get(idQuesitoAreaExcelencia);

		}else{
			preenchimentoQuesitoExcelencia = new FichaPreenchidaQuesito();
			preenchimentoQuesitoExcelencia.inicializaDados();
		}
		setParameterRequest("abaFicha");
	}
	
	/**
	 * Responsável por mudar de aba e salvar os dados do preenchimento da ficha
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void mudarAba() throws Exception{
		salvar();
	}
	
	public Collection<SelectItem> getQuesitosExcelencia() {
		return toSelectItens(quesitosExcelencia, "id", "quesito.nome");
	}

	/**
	 * Recupera todas os conceitos de uma comissão
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<ItemGrupoConceito> getConceitosComissao() throws Exception {
		return getDao(GrupoConceitoDao.class).findAllByGrupo(obj.getFicha().getGrupoConceito().getId());
	}
	
	/**
	 * Recupera todas os conceitos da comissão por quesito
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<ItemGrupoConceito> getConceitosQuesito(QuesitoFichaAvaliacao quesito) throws Exception {
		if (preenchimentoQuesito.getConceitoReconsideracao() == null) {
			preenchimentoQuesito.setConceitoReconsideracao(new ItemGrupoConceito());
		}
		return getDao(GrupoConceitoDao.class).findAllByGrupo(quesito.getGrupo().getId());
	}
	
	/**
	 * Recupera todas os conceitos da comissão por quesito
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<ItemGrupoConceito> getConceitosComissaoQuesito(FichaPreenchidaQuesito quesito) throws Exception {
		return helper.faixaConceitoQuesito(quesito);
	}
	
	/**
	 * Responsável por recuperar as notas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getNotasAvaliacao() throws Exception {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(1, "1"));
		itens.add(new SelectItem(2, "2"));
		itens.add(new SelectItem(3, "3"));
		itens.add(new SelectItem(4, "4"));
		itens.add(new SelectItem(5, "5"));
		
		if(obj.getPreenchimentoFicha().getReconsideracao().isProgramaElegivel()){
			itens.add(new SelectItem(6, "6"));
			itens.add(new SelectItem(7, "7"));
		}
		
		return itens;
	}
	
	
	/**
	 * Responsável por limpar as notas
	 * 
	 * */
	public void resetNotas(){
		if(obj.isPossuiMestrado()){
			if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalMestrado()))
				obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalMestrado().setId(0);
			obj.getPreenchimentoFicha().getReconsideracao().setNotaMestrado(0);
		}
		if(obj.isPossuiDoutorado()){
			if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalDoutorado()))
				obj.getPreenchimentoFicha().getReconsideracao().getConceitoFinalDoutorado().setId(0);
			obj.getPreenchimentoFicha().getReconsideracao().setNotaDoutorado(0);
		}
		mudarArea=false;
		
	}
	
	/**
	 * Responsável por cancelar o pop up
	 * 
	 * */
	public void cancelarNecessidade(){
		if(mudarArea){
			mudancaArea=false;
			mudarArea=false;
		}else{
			necessitaDiligencia=false;
		}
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
	
	/**
	 * Método responsável por um dos três tipos de tendência dominante, Proposta, Minter/Dinter e Programa
	 * 
	 * @return
	 * @throws DAOException
	 */
	private boolean getExibirTentenciaDominante() throws DAOException{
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
	 * Responsável por calcular a tendência dominante da qualidade dos dados
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String calculaTendenciaDominanteQualidade() throws DAOException, NegocioException{
		if (exibeTendenciaDominante){
			return helper.calculaTendenciaDominanteQualidadeReconsideracao(obj.getPreenchimentoFicha().getPreenchimentoQualidade());
		}
		return " - ";
	}
	
	/**
	 * Indica que é possível alterar o conceito de comissão do quesito.
	 * Para quesitos que possuem apenas um item, o conceito de comissão do quesito deverá ser 
	 * o mesmo do item.
	 * 
	 * @return
	 */
	public boolean isImpossibilitaAlterarConceitoComissao(){
		return preenchimentoQuesito != null
			&& ValidatorUtil.isNotEmpty(preenchimentoQuesito.getPreenchimentoItens()) 
			&& preenchimentoQuesito.getPreenchimentoItens().size() == 1;
	}
	
	public void preencheConceitoQuesito() throws NumberFormatException, DAOException {
		if(isImpossibilitaAlterarConceitoComissao()){
			
			ItemGrupoConceito valor = new ItemGrupoConceito();
			if (mapaPreenchimentoQuesito.containsKey(preenchimentoQuesito.getPreenchimentoItens().get(0))) {
				long idValor = Long.valueOf((String) mapaPreenchimentoQuesito.get(preenchimentoQuesito.getPreenchimentoItens().get(0)));
				
				if (idValor > 0)
					valor = getGenericDao().findByPrimaryKey(ItemGrupoConceito.class, idValor);
			}
			
			preenchimentoQuesito.setConceitoReconsideracao(valor);
			preenchimentoQuesito.getPreenchimentoItens().get(0).setAvaliacaoReconsideracao(valor);
		}
		populaDadosQuesito();
	}
	
	public void preencheConceitoQualidade() {
		if(isImpossibilitaAlterarConceitoComissaoQualidade()){
			if(ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQualidade().get(0)))
				obj.getPreenchimentoFicha().getReconsideracao().setConceitoQualidade(getGenericDao().findByPrimaryKey(obj.getPreenchimentoFicha().getPreenchimentoQualidade().get(0).getConceitoComissao()));
			else
				obj.getPreenchimentoFicha().getReconsideracao().setConceitoQualidade(new ItemGrupoConceito());
		}
	}
	
	public void preencheConceitoQuesitoExcelencia() {
		if(isImpossibilitaAlterarConceitoComissaoExcelencia()){
			if(preenchimentoQuesitoExcelencia.getPreenchimentoItens().get(0) != null 
					&& ValidatorUtil.isNotEmpty(preenchimentoQuesitoExcelencia.getPreenchimentoItens().get(0).getAvaliacaoReconsideracao())) {
				preenchimentoQuesitoExcelencia.setConceitoReconsideracao(getGenericDao().findByPrimaryKey(preenchimentoQuesitoExcelencia.getPreenchimentoItens().get(0).getAvaliacaoReconsideracao()));
				preenchimentoQuesitoExcelencia.getPreenchimentoItens().get(0).
					setAvaliacaoReconsideracao(getGenericDao().
							findByPrimaryKey(ItemGrupoConceito.class, preenchimentoQuesitoExcelencia.getPreenchimentoItens().get(0).getAvaliacaoReconsideracao().getId()));
				obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().set(0, preenchimentoQuesitoExcelencia);
			}
			else
				preenchimentoQuesitoExcelencia.setConceitoReconsideracao(new ItemGrupoConceito());
		}
	}
	
	/**
	 * Indica que é possível alterar o conceito de comissão do quesito de excelencia.
	 * Para quesitos que possuem apenas um item, o conceito de comissão do quesito deverá ser 
	 * o mesmo do item.
	 * 
	 * @return
	 */
	public boolean isImpossibilitaAlterarConceitoComissaoExcelencia(){
		return preenchimentoQuesitoExcelencia != null
			&& ValidatorUtil.isNotEmpty(preenchimentoQuesitoExcelencia.getPreenchimentoItens()) 
			&& preenchimentoQuesitoExcelencia.getPreenchimentoItens().size() == 1;
	}
	
	public boolean isImpossibilitaAlterarConceitoComissaoQualidade(){
		return ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQualidade()) 
			&& obj.getPreenchimentoFicha().getPreenchimentoQualidade().size() == 1;
	}
	
	/**
	 * Método responsável em retornar uma área de avaliação
	 * 
	 * @throws DAOException
	 */
	public void recuperaAreaAvaliacao() throws DAOException {
		area = getGenericDao().findByPrimaryKey(arvore.getAreaSelecionada());
	}

	/**
	 * Recupera todos os quesitos de uma ficha de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getQuesitos() throws Exception {
		return toSelectItens(quesitosFicha, "id", "quesito.nome");
	}
	
	public String validaQtdQuesitosNotaPrograma() {
		mensagemQtdCaracteres = null;

		String apreciacaoQuesitos = null;
		String conceitoNota = obj.getPreenchimentoFicha().getReconsideracao().getJustificativa();
		String apreciacaoQuesitosExcelencia = null;
		String mensagemString = "Para que a situação da ficha seja alterada para DISPONÍVEL/CONSISTENTE  é "
				+ "necessário que os campos Justificativa da Reconsideração e Apreciação da Reconsideração contenham pelo menos 10 caracteres.";

		if (ValidatorUtil.isNotEmpty(conceitoNota)) {
			if (isTextoInvalido(conceitoNota)) {
				 mensagemQtdCaracteres = mensagemString;
			}
		}if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitos())) {
			for (FichaPreenchidaQuesito q : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()) {
				apreciacaoQuesitos = q.getApreciacaoReconsideracao();
				if (isTextoInvalido(apreciacaoQuesitos)) {
				 mensagemQtdCaracteres = mensagemString;
				}
			}

		}if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())) {
			for (FichaPreenchidaQuesito q : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()) {
				apreciacaoQuesitosExcelencia = q.getApreciacaoReconsideracao();
				if (isTextoInvalido(apreciacaoQuesitosExcelencia)) {
					 mensagemQtdCaracteres = mensagemString;
				}
			}
		}if(mensagemQtdCaracteres!=null) {
			addMensagemAviso(mensagemQtdCaracteres);
			return mensagemQtdCaracteres;
		}else {
			return mensagemQtdCaracteres;	
		}
		
	}
	

	private boolean isTextoInvalido(String texto) {
		return texto == null || texto.isEmpty() || texto.length() < 10;
	}

	
	public AreaConhecimento getArea() {
		return area;
	}

	public void setArea(AreaConhecimento area) {
		this.area = area;
	}

	public boolean isExibeTendenciaDominante() {
		return exibeTendenciaDominante;
	}

	public void setExibeTendenciaDominante(boolean exibeTendenciaDominante) {
		this.exibeTendenciaDominante = exibeTendenciaDominante;
	}

	public boolean isMudancaArea() {
		return mudancaArea;
	}

	public void setMudancaArea(boolean mudancaArea) {
		this.mudancaArea = mudancaArea;
	}

	public boolean isExisteDiligenciaFicha() {
		return existeDiligenciaFicha;
	}

	public void setExisteDiligenciaFicha(boolean existeDiligenciaFicha) {
		this.existeDiligenciaFicha = existeDiligenciaFicha;
	}

	public List<FichaAreaQuesito> getQuesitosFicha() {
		return quesitosFicha;
	}

	public void setQuesitosFicha(List<FichaAreaQuesito> quesitosFicha) {
		this.quesitosFicha = quesitosFicha;
	}

	public List<AbstractDiligencia> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<AbstractDiligencia> diligencias) {
		this.diligencias = diligencias;
	}

	public FichaPreenchidaQuesito getPreenchimentoQuesito() {
		return preenchimentoQuesito;
	}

	public void setPreenchimentoQuesito(FichaPreenchidaQuesito preenchimentoQuesito) {
		this.preenchimentoQuesito = preenchimentoQuesito;
	}

	public Long getIdQuesitoArea() {
		return idQuesitoArea;
	}

	public void setIdQuesitoArea(Long idQuesitoArea) {
		this.idQuesitoArea = idQuesitoArea;
	}

	public FichaPreenchidaQuesito getPreenchimentoQuesitoExcelencia() {
		return preenchimentoQuesitoExcelencia;
	}

	public void setPreenchimentoQuesitoExcelencia(
			FichaPreenchidaQuesito preenchimentoQuesitoExcelencia) {
		this.preenchimentoQuesitoExcelencia = preenchimentoQuesitoExcelencia;
	}

	public Map<Long, FichaPreenchidaQuesito> getMapaPreenchimentoQuesitoExcelencia() {
		return mapaPreenchimentoQuesitoExcelencia;
	}

	public void setMapaPreenchimentoQuesitoExcelencia(
			Map<Long, FichaPreenchidaQuesito> mapaPreenchimentoQuesitoExcelencia) {
		this.mapaPreenchimentoQuesitoExcelencia = mapaPreenchimentoQuesitoExcelencia;
	}

	public Long getIdQuesitoAreaExcelencia() {
		return idQuesitoAreaExcelencia;
	}

	public void setIdQuesitoAreaExcelencia(Long idQuesitoAreaExcelencia) {
		this.idQuesitoAreaExcelencia = idQuesitoAreaExcelencia;
	}

	public boolean isNecessitaDiligencia() {
		return necessitaDiligencia;
	}

	public void setNecessitaDiligencia(boolean necessitaDiligencia) {
		this.necessitaDiligencia = necessitaDiligencia;
	}

	public Map<FichaPreencItemQuesito, Object> getMapaPreenchimentoQuesito() {
		return mapaPreenchimentoQuesito;
	}

	public void setMapaPreenchimentoQuesito(
			Map<FichaPreencItemQuesito, Object> mapaPreenchimentoQuesito) {
		this.mapaPreenchimentoQuesito = mapaPreenchimentoQuesito;
	}

	public String getAbaAtual() {
		return abaAtual;
	}

	public void setAbaAtual(String abaAtual) {
		this.abaAtual = abaAtual;
	}

	public FichaAvaliacaoProposta getInformacoesFichaProposta() {
		return informacoesFichaProposta;
	}

	public void setInformacoesFichaProposta(FichaAvaliacaoProposta informacoesFichaProposta) {
		this.informacoesFichaProposta = informacoesFichaProposta;
	}

	public boolean isExisteDiligenciaFichaAvaliacao() {
		return existeDiligenciaFichaAvaliacao;
	}

	public void setExisteDiligenciaFichaAvaliacao(boolean existeDiligenciaFichaAvaliacao) {
		this.existeDiligenciaFichaAvaliacao = existeDiligenciaFichaAvaliacao;
	}

	public String getMensagemQtdCaracteres() {
		return mensagemQtdCaracteres;
	}

	public void setMensagemQtdCaracteres(String mensagemQtdCaracteres) {
		this.mensagemQtdCaracteres = mensagemQtdCaracteres;
	}
	
}
