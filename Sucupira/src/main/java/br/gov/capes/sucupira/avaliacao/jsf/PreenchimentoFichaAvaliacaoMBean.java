package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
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
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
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
import br.gov.capes.sucupira.avaliacao.dao.RecursoAvaliacaoPropostaDao;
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
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.AcessoFichaHelper;
import br.gov.capes.sucupira.avaliacao.helper.ValidadorPreenchimentoFichaHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorPreenchimentoFicha;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRelatorioFichaRecomendacao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.curso.dominio.CursoConceito;
import br.gov.capes.sucupira.gestaoppg.jsf.ArvoreAreaConhecimento;
import br.gov.capes.sucupira.minter_dinter.dao.DiligenciaPciDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DiligenciaPci;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;

/**
 * Responsável por realizar as operações que envolve o preenchimento de uma ficha 
 * de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PreenchimentoFichaAvaliacaoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{

	private Logger log = LoggerFactory.getLogger(PreenchimentoFichaAvaliacaoMBean.class);

	private static final long serialVersionUID = -1185897972497615642L;

	private final static String ABA_IDENTIFICACAO = "aba_identificacao";
	private final static String ABA_QUESITO = "aba_quesito";
	private final static String ABA_QUALIDADE_DADOS = "aba_qualidade";
	private final static String ABA_NOTA_FINAL = "aba_nota_final";
	private final static String ABA_QUESITO_EXCELENCIA = "aba_excelencia";
	private final static String ABA_COMPLEMENTO = "aba_complemento";
	private final static String ABA_DILIGENCIA = "aba_diligencia";

	private final static String FICHA_PREENCHIMENTO = "/avaliacao/preenchimentoFichaAvaliacao/formPreenchimentoFicha";

	private final static String LISTAGEM = "/avaliacao/preenchimentoFichaAvaliacao/listaPreenchimentoFicha";
	private final static String LISTAGEM_CURSOS_NOVOS = "/avaliacao/preenchimentoFichaAvaliacao/listagemCursosNovos";

	private final static String RELATORIO = "/avaliacao/relatorio/gerarRelatorio";

	private final static String RELATORIO_PUBLICO = "/public/avaliacao/preenchimentoFichaAvaliacao/gerarRelatorio";

	/** Responsável pelas validações de regra referente ao relatório de ficha */
	@EJB
	private ProcessadorRelatorioFichaRecomendacao geradorRelatorio;

	/** Responsável pelas validações de regra referenete a ficha */
	@EJB
	private ProcessadorPreenchimentoFicha processador;

	/** Responsável pelas operações de consulta referente ao consultador de ficha */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultador;

	/** Responsável pelas operações de consulta referente proposta de diligência */
	@Inject
	private DiligenciaPropostaMBean diligenciaProposta;

	/** Representa a árvore de área de conhecimento */
	@Inject
	private ArvoreAreaConhecimento arvore;

	/** Validador de regras do preenchimento da ficha de avaliação */
	@Inject
	private ValidadorPreenchimentoFichaHelper validador;

	/** Indica uma lista de quesitos */
	private List<FichaAreaQuesito> quesitos;

	/** Indica uma lista de quesitos de excelência */
	private List<FichaAreaQuesito> quesitosExcelencia;

	/** Indica um map de preenchimento de quesitos */
	private Map<Long, FichaPreenchidaQuesito> mapaPreenchimentoQuesito;

	/** Indica um map de preenchimento de quesitos de excelencia*/
	private Map<Long, FichaPreenchidaQuesito> mapaPreenchimentoQuesitoExcelencia;

	/** Representa o identificador de quesito */
	private Long idQuesitoArea;

	/** Representa o identificador de quesito de excelencia */
	private Long idQuesitoAreaExcelencia;

	/** Indica o preenchimento de quesito */
	private FichaPreenchidaQuesito preenchimentoQuesito;

	/** Indica o preenchimento de quesito */
	private FichaPreenchidaQuesito preenchimentoQuesitoExcelencia;

	/** Representa a exibição de tendências */
	private boolean exibeTendenciaDominante;

	/** Representa o pedido de diligência */
	private boolean necessitaDiligencia;

	private Future<SucupiraTempFile> result;

	/** Representa o arquivo para anexo */
	private SucupiraTempFile arquivo;

	/** Representa a área de conhecimento */
	private AreaConhecimento area;

	/** Indica a mudança de área */
	private boolean mudancaArea;

	/** Indica se existe diligência */
	private boolean existeDiligenciaFicha;

	/** Representa as diligências */
	private List<AbstractDiligencia> diligencias;

	/** Repesenta que selecionou a opção de mudar area*/
	private boolean mudarArea;

	/**indica que o botao salvar foi pressionado, tela formPreenchimentoFicha.xhtml */
	private boolean btnSalvar;

	private String abaAtual;

	private FichaAvaliacaoProposta informacoesFichaProposta;

	private boolean interrompeSalvamentoAutomatico;

	private List<DiligenciaPci> diligenciasPci;

	private String mensagemJustificativaInvalida;
	 
	private String mensagemQtdCaracteres = null;


	/**
	 * Construtor padrão
	 */
	public PreenchimentoFichaAvaliacaoMBean(){
		reset();
	}

	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = null;

		idQuesitoArea = (long)0;
		idQuesitoAreaExcelencia = (long)0;

		quesitos = new ArrayList<FichaAreaQuesito>();
		quesitosExcelencia = new ArrayList<FichaAreaQuesito>();

		preenchimentoQuesito = new FichaPreenchidaQuesito();
		preenchimentoQuesito.inicializaDados();

		preenchimentoQuesitoExcelencia = new FichaPreenchidaQuesito();
		preenchimentoQuesitoExcelencia.inicializaDados();

		mapaPreenchimentoQuesito = new HashMap<Long, FichaPreenchidaQuesito>();
		mapaPreenchimentoQuesitoExcelencia = new HashMap<Long, FichaPreenchidaQuesito>();

		exibeTendenciaDominante = false;

		necessitaDiligencia = false;
		mudancaArea = false;
		area = new AreaConhecimento();

		existeDiligenciaFicha = false;
		diligencias = new ArrayList<AbstractDiligencia>();
		mudarArea=false;
		result = null;
		arquivo = null;

		informacoesFichaProposta = new FichaAvaliacaoProposta();

		interrompeSalvamentoAutomatico = false;

		diligenciasPci = new ArrayList<>();

		mensagemJustificativaInvalida = null;

	}

	/**
	 * Seta as informações em comum de todas as propostas no consultador
	 * @throws DAOException 
	 */
	private void setInfoConsultador() throws DAOException{
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Preenchimento da Ficha de Avaliação");
		consultador.setBloqueioSelecionar(false);

		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);

		consultador.iniciarSituacaoFicha();
	}

	/**
	 * Responsável por redirecionar para a página de listagem de cursos novos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String listarAvaliacaoCursosNovos() throws DAOException{
		reset();
		obj = new FichaAvaliacaoProposta();

		abaAtual = ABA_IDENTIFICACAO;
		return redirect(LISTAGEM_CURSOS_NOVOS);
	}

	/**
	 * Responsável por redirecionar para a página de listagem de avaliação de programa
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String listarAvaliacaoPrograma() throws DAOException{
		reset();
		obj = new FichaAvaliacaoProposta();

		setInfoConsultador();

		if(!isModuloConsultor())
			consultador.setBloqueioSelecionar(true);

		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		abaAtual = ABA_QUESITO;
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

		if(!isModuloConsultor())
			consultador.setBloqueioSelecionar(true);

		consultador.setObj(new FichaAvaliacaoMinterDinter());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER));
		consultador.setBloquearSituacaoFicha(false);
		consultador.setDescricao("Consulta Ficha de Avaliação Minter/Dinter");
		abaAtual = ABA_IDENTIFICACAO;
		return consultador.consultar();
	}

	public String listarVisualizacaoDAV() throws Exception{
		reset();
		obj = new FichaAvaliacaoProposta();

		setInfoConsultador();

		consultador.setBloqueioSelecionar(true);
		consultador.setObj(new FichaAvaliacaoProposta());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS));
		consultador.setBloquearSituacaoFicha(false);
		consultador.setDescricao("Consulta Ficha de Avaliação");

		return consultador.consultar();
	}

	private String resetarListagem() throws Exception{

		if (isAvaliacaoCursosNovos()){
			return listarAvaliacaoCursosNovos();
		} else if (isAvaliacaoMinterDinter()){
			return listarMinterDinter();
		} else if (isAvaliacaoPrograma()){
			return listarAvaliacaoPrograma();
		}
		return consultador.consultar();
	}

	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		processador.verificaPermissaoPreenchimento(abstractFicha);
		return preCadastrar(abstractFicha);
	}

	/**
	 * Responsável por redirecionar para a página do caso de uso
	 * 
	 * @return
	 * @throws Exception 
	 * @throws ConfiguracaoAmbienteException 
	 */
	private String preCadastrar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		checkTransacao("cursosNovos_fichaAvaliacao_preenchimento");

		reset();
		arvore.reset();
		consultador.setFichasAvaliacao(new ArrayList<AbstractFichaAvaliacao>());

		iniciarOperacao();

		carregaDadosFichaAreaAvaliacao(abstractFicha);
		exibeTendenciaDominante = getExibirTentenciaDominante();

		quesitos = getDao(FichaAreaQuesitoDao.class).findAllByFichaArea(obj.getFicha().getId(), getAreaAvaliacao().getId());

		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoFinalComissao()))
			obj.getPreenchimentoFicha().setConceitoFinalComissao(new ItemGrupoConceito());

		if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoFinalDoutorado()))
			obj.getPreenchimentoFicha().setConceitoFinalDoutorado(new ItemGrupoConceito());

		if(isAlterar()){

			obj.getPreenchimentoFicha().setPreenchimentoQuesitos(getDao(FichaAvaliacaoPreenchidaDao.class).findQuesitos(obj.getPreenchimentoFicha().getId()));
			if (ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitos())){
				inicializaPreenchimentoQuesitos();
			}

			for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitos())
				mapaPreenchimentoQuesito.put(preenchimentoQuesito.getQuesito().getId(), preenchimentoQuesito);

			if (isAvaliacaoPrograma()){
				if (ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoQualidade()))
					obj.getPreenchimentoFicha().setConceitoQualidade(new ItemGrupoConceito());

				obj.getPreenchimentoFicha().setPreenchimentoQualidade(getDao(FichaPreenchidaQualidadeDao.class).findByPreenchimentoFicha(obj.getPreenchimentoFicha().getId()));
				if (ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getPreenchimentoQualidade())){
					inicializaPreenchimentoQualidade();
				}
			}

			if(obj.getPreenchimentoFicha().isProgramaElegivel()){
				quesitosExcelencia = getDao(FichaAreaQuesitoDao.class).findQuesitosExcelencia(obj.getFicha().getId(), getAreaAvaliacao().getId());
				obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class)
						.findQuesitosExcelencia(obj.getPreenchimentoFicha().getId()));

				if (ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())){
					inicializaPreenchimentoExcelencia();
				}

				for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())
					mapaPreenchimentoQuesitoExcelencia.put(preenchimentoQuesito.getQuesito().getId(), preenchimentoQuesito);

			}

			obj.getPreenchimentoFicha().setConteudoMetadados(getDao(FichaAvaliacaoPreencMetadadoDao.class).findByFichaPreenchimento(obj.getPreenchimentoFicha().getId()));
			if (obj.getPreenchimentoFicha().getConteudoMetadados().isEmpty()){
				inicializaPreenchimentoMetadados();
			} else {
				inicializaPreenchimentoConteudoMetadado();
			}

			if(obj.isAvaliacaoCursosNovos())
				mudancaArea = getDao(MudancaAreaPropostaDao.class).existeSolicitacaoMudancaAreaEmAndamento(getFichaProposta().getProposta().getId(), 
						obj.getPreenchimentoFicha().getId());

			try {
				processador.verificaPermissaoPreenchimento(obj);

			} catch (NegocioException e) {
				addMensagens(e.getListaMensagens());
				return null;
			}
			processador.inicializaTransientes(obj);
		}else{

			inicializaPreenchimentoMetadados();

			inicializaPreenchimentoQuesitos();

			for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitos())
				mapaPreenchimentoQuesito.put(preenchimentoQuesito.getQuesito().getId(), preenchimentoQuesito);

			if (isAvaliacaoPrograma()){
				inicializaPreenchimentoQualidade();
			}

			processador.inicializaTransientes(abstractFicha);

			if(validate())
				return redirect(LISTAGEM);

			salvar();
		}

		if (obj.isAvaliacaoCursosNovos()) {
			if (obj.getPreenchimentoFicha().getId() != 0)
				diligencias = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(obj.getPreenchimentoFicha().getId(), 
						Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, null, SubtipoEtapa.ANALISE, null);


			existeDiligenciaFicha = ValidatorUtil.isNotEmpty(diligencias);
		} 

		if (obj.isAvaliacaoPrograma()) {
			informacoesFichaProposta = getDao(FichaAvaliacaoPropostaDao.class).findByIdPrograma(obj.getPrograma().getId());
			if (ValidatorUtil.isNotEmpty(informacoesFichaProposta)) {
				informacoesFichaProposta.setProposta(getGenericDao().findByPrimaryKey(PropostaPrograma.class, informacoesFichaProposta.getProposta().getId()));
				informacoesFichaProposta.setRecursos(getDao(RecursoAvaliacaoPropostaDao.class).findByPrograma(obj.getPrograma().getId()));
			}
		}

		if(obj.isAvaliacaoMinterDinter()) {
			diligenciasPci = getDao(DiligenciaPciDao.class).findDiligenciasProjeto(((FichaAvaliacaoMinterDinter) obj).getProposta().getId());
		}

		validaRegrasPreenchimento();

		if (isAvaliacaoPrograma())
			abaAtual = ABA_QUESITO;
		else
			abaAtual = ABA_IDENTIFICACAO;

		return redirect(FICHA_PREENCHIMENTO);
	}

	private void inicializaPreenchimentoConteudoMetadado() {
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

	private void inicializaPreenchimentoMetadados() throws NegocioException {

		MetadadosPrograma metadado = null;

		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoAnaliseMerito(getEventoComplementos());
		if(formulario != null && ValidatorUtil.isNotEmpty(formulario.getMetadados()))
			metadado = formulario.getMetadados().get(0);
		else
			throw new NegocioException("Não foram encontrados itens de complemento para ficha de avaliação.");

		if(metadado == null)
			throw new NegocioException("Não foi possível encontrar os quesitos para o preenchimento dos complementos da ficha");

		obj.getPreenchimentoFicha().setConteudoMetadados(new ArrayList<FichaAvaliacaoPreencMetadado>());
		for(DetalheMetadadoPrograma detalhe : metadado.getDetalhesMetadadoPrograma()){
			FichaAvaliacaoPreencMetadado f = new FichaAvaliacaoPreencMetadado();
			f.setDetalhe(detalhe);
			f.setPreenchimentoFicha(obj.getPreenchimentoFicha());
			obj.getPreenchimentoFicha().getConteudoMetadados().add(f);
		}
	}

	private void inicializaPreenchimentoExcelencia() {
		obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(new ArrayList<FichaPreenchidaQuesito>());

		for(FichaAreaQuesito quesitoArea : quesitosExcelencia){
			FichaPreenchidaQuesito preenchimentoQuesitoExcelencia = new FichaPreenchidaQuesito();
			preenchimentoQuesitoExcelencia.inicializaDados();
			preenchimentoQuesitoExcelencia.setQuesito(quesitoArea);
			preenchimentoQuesitoExcelencia.setFichaAvaliacao(quesitoArea.getFicha());
			preenchimentoQuesitoExcelencia.setFichaAreaAvaliacao(quesitoArea.getFichaArea());
			preenchimentoQuesitoExcelencia.setQuesitoFicha(quesitoArea.getQuesito());

			for(FichaAreaItemQuesito itemQuesitoArea : quesitoArea.getItens()){
				FichaPreencItemQuesito preenchimentoItem = new FichaPreencItemQuesito();
				preenchimentoItem.inicializaDados();
				preenchimentoItem.setFichaAreaAvaliacao(quesitoArea.getFichaArea());
				preenchimentoItem.setItemQuesito(itemQuesitoArea);
				preenchimentoItem.setItemQuesitoFicha(itemQuesitoArea.getItemQuesito());
				preenchimentoItem.setQuesitoFicha(itemQuesitoArea.getQuesito());

				preenchimentoQuesitoExcelencia.getPreenchimentoItens().add(preenchimentoItem);
			}

			obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia().add(preenchimentoQuesitoExcelencia);
		}
	}

	private void inicializaPreenchimentoQualidade() {
		obj.getPreenchimentoFicha().setPreenchimentoQualidade(new ArrayList<FichaPreenchidaQualidade>());

		for (FichaAreaQuesito quesitoArea : quesitos){
			FichaPreenchidaQualidade preenchimentoQualidade = new FichaPreenchidaQualidade();
			preenchimentoQualidade.inicializaDados();
			preenchimentoQualidade.setQuesito(quesitoArea);
			preenchimentoQualidade.setFichaAvaliacao(quesitoArea.getFicha());
			preenchimentoQualidade.setFichaAreaAvaliacao(quesitoArea.getFichaArea());
			preenchimentoQualidade.setQuesitoFicha(quesitoArea.getQuesito());

			obj.getPreenchimentoFicha().getPreenchimentoQualidade().add(preenchimentoQualidade);
		}
	}

	private void inicializaPreenchimentoQuesitos() {
		obj.getPreenchimentoFicha().setPreenchimentoQuesitos(new ArrayList<FichaPreenchidaQuesito>());

		for(FichaAreaQuesito quesitoArea : quesitos){
			FichaPreenchidaQuesito preenchimentoQuesito = new FichaPreenchidaQuesito();
			preenchimentoQuesito.inicializaDados();
			preenchimentoQuesito.setQuesito(quesitoArea);
			preenchimentoQuesito.setFichaAvaliacao(quesitoArea.getFicha());
			preenchimentoQuesito.setFichaAreaAvaliacao(quesitoArea.getFichaArea());
			preenchimentoQuesito.setQuesitoFicha(quesitoArea.getQuesito());

			Collections.sort(quesitoArea.getItens());
			for(FichaAreaItemQuesito itemQuesitoArea : quesitoArea.getItens()){
				FichaPreencItemQuesito preenchimentoItem = new FichaPreencItemQuesito();
				preenchimentoItem.inicializaDados();
				preenchimentoItem.setFichaAreaAvaliacao(quesitoArea.getFichaArea());
				preenchimentoItem.setItemQuesito(itemQuesitoArea);
				preenchimentoItem.setItemQuesitoFicha(itemQuesitoArea.getItemQuesito());
				preenchimentoItem.setQuesitoFicha(itemQuesitoArea.getQuesito());

				preenchimentoQuesito.getPreenchimentoItens().add(preenchimentoItem);
			}

			obj.getPreenchimentoFicha().getPreenchimentoQuesitos().add(preenchimentoQuesito);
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
			result = geradorRelatorio.gerarRelatorioProponenteProReitor(obj, publico, getUsuarioRequisicao(publico));
		else
			result = geradorRelatorio.gerarRelatorio(obj, publico, getUsuarioRequisicao(publico));

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");
		if(publico)
			return redirect(RELATORIO_PUBLICO);

		return redirect(RELATORIO);
	}

	/**
	 * Responsável pela selação de mudança de área
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaMudancaArea(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Boolean mudarAreaAux = (Boolean)e.getNewValue();
		if(!mudarAreaAux){
			area = new AreaConhecimento();
			arvore.reset();
		}else{
			mudarArea=true;
		}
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
	 * Método responsável por realizar o downlioad do pdf de ficha
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out = getCurrentResponse().getOutputStream();

		byte[] buf = new byte[8192];

		try(InputStream is = new FileInputStream(arquivo)){

			int c = 0;

			while((c = is.read(buf, 0, buf.length)) > 0){
				out.write(buf, 0, c);
				out.flush();
			}
		}

		String nome = "ficha_recomendacao";

		if(obj != null){
			if(isAvaliacaoCursosNovos())
				nome = nome + "_proposta_" + getFichaProposta().getProposta().getNumero()+"_"+getFichaProposta().getProposta().getAno();
			else if(isAvaliacaoMinterDinter())
				nome = nome + "_proposta_" + getFichaMinterDinter().getProposta().getNumeroProposta()+"_"+getFichaMinterDinter().getProposta().getAnoProposta();
			else if(isAvaliacaoPrograma())
				nome = nome + "_" + getFichaPrograma().getPrograma().getCodigo();
		}

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".pdf\""); 

		getFacesContext().responseComplete();

		return null;
	}

	/**
	 * Método responsável em verificar o término da geração de relatório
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
				result = null;
				throw new Exception(e);
			}

			result = null;
			return true;
		}else{
			return false;
		}
	}

	public boolean isLoadAtivo(){
		return result != null && !result.isDone();
	}

	/**
	 * Responsável por recuperar os quesitos de excelência
	 * 
	 * @param e
	 */
	public void selecionaProgramaElegivel(ValueChangeEvent e){
		obj.getPreenchimentoFicha().setProgramaElegivel((boolean)e.getNewValue());
		if(obj.getPreenchimentoFicha().isProgramaElegivel()){
			quesitosExcelencia = getDao(FichaAreaQuesitoDao.class).findQuesitosExcelencia(obj.getFicha().getId(), getAreaAvaliacao().getId());
			obj.getPreenchimentoFicha().setPreenchimentoQuesitosExcelencia(getDao(FichaAvaliacaoPreenchidaDao.class)
					.findQuesitosExcelencia(obj.getPreenchimentoFicha().getId()));

			if (ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())){
				inicializaPreenchimentoExcelencia();
			}

			for(FichaPreenchidaQuesito preenchimentoQuesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())
				mapaPreenchimentoQuesitoExcelencia.put(preenchimentoQuesito.getQuesito().getId(), preenchimentoQuesito);
		}else{
			quesitosExcelencia = new ArrayList<FichaAreaQuesito>();
		}

	}

	/**
	 * Responsável por interceptar a seleção de diligência
	 * 
	 * @param e
	 */
	public void selecionaDiligencia(ValueChangeEvent e){
		necessitaDiligencia = (boolean) e.getNewValue();
		if(necessitaDiligencia){
			obj.getPreenchimentoFicha().setAprovada(Boolean.FALSE);
			obj.getPreenchimentoFicha().setNota(0);
		}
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

	/**
	 * Responsável por carregar os itens de um determinado quesito
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void carregaItensQuesitos(AjaxBehaviorEvent e) throws Exception{
		if(idQuesitoArea > 0){
			if(!ValidatorUtil.isEmpty(preenchimentoQuesito)) {
				mapaPreenchimentoQuesito.put(preenchimentoQuesito.getQuesito().getId(), preenchimentoQuesito);
				if(preenchimentoQuesito.getQuesito().getId() != idQuesitoArea){
					preenchimentoQuesito = new FichaPreenchidaQuesito();
					preenchimentoQuesito.inicializaDados();
				}
			}
			preenchimentoQuesito = mapaPreenchimentoQuesito.get(idQuesitoArea);

		}else{
			preenchimentoQuesito = new FichaPreenchidaQuesito();
			preenchimentoQuesito.inicializaDados();
		}
		validaJustificativaFichaAvaliacao();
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
	 * Responsável por recuperar o conceito da comissão selecionado
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void selecionaConceitoComissao(AjaxBehaviorEvent e) throws Exception{
		if(!ValidatorUtil.isEmpty(preenchimentoQuesito.getConceitoComissao())){
			processador.salvarConceito(preenchimentoQuesito);
			mapaPreenchimentoQuesito.put(preenchimentoQuesito.getQuesito().getId(), preenchimentoQuesito);
		}
		else
			preenchimentoQuesito.setConceitoComissao(new ItemGrupoConceito());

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

	/**
	 * Responsável por recuperar o conceito final da comissão selecionado
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public void selecionaConceitoFinalComissao(AjaxBehaviorEvent e) throws Exception{
		if(obj instanceof FichaAvaliacaoProposta ){
			if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoFinalComissao()))
				obj.getPreenchimentoFicha().setConceitoFinalComissao(new ItemGrupoConceito());
		}
		else if(obj instanceof FichaAvaliacaoMinterDinter){
			long id = obj.getPreenchimentoFicha().getConceitoFinalComissao().getId();
			obj.getPreenchimentoFicha().setAprovadaB(1);

			List<ItemGrupoConceito> conceitos = Arrays.asList(getConceitosComissao().toArray(new ItemGrupoConceito [] {}));

			ItemGrupoConceito igc = new ItemGrupoConceito();
			igc.setId(id);

			ItemGrupoConceito itemGrupoConceito = conceitos.get(conceitos.indexOf(igc));

			if(itemGrupoConceito.getNome().compareToIgnoreCase("sim") == 0)
				obj.getPreenchimentoFicha().setAprovadaB(1);
			else if(itemGrupoConceito.getNome().compareToIgnoreCase("não") == 0)
				obj.getPreenchimentoFicha().setAprovadaB(0);
			else
				obj.getPreenchimentoFicha().setAprovadaB(2);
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

			if(ValidatorUtil.isEmpty(obj.getPreenchimentoFicha().getConceitoFinalDoutorado()))
				obj.getPreenchimentoFicha().setConceitoFinalDoutorado(new ItemGrupoConceito());
		}
		else if(obj instanceof FichaAvaliacaoMinterDinter){

			long id = obj.getPreenchimentoFicha().getConceitoFinalDoutorado().getId();
			obj.getPreenchimentoFicha().setAprovada(Boolean.TRUE);

			List<ItemGrupoConceito> conceitos = Arrays.asList(getConceitosComissao().toArray(new ItemGrupoConceito [] {}));

			ItemGrupoConceito igc = new ItemGrupoConceito();
			igc.setId(id);

			ItemGrupoConceito itemGrupoConceito = conceitos.get(conceitos.indexOf(igc));

			if(itemGrupoConceito.getNome().compareToIgnoreCase("sim") == 0) {
				obj.getPreenchimentoFicha().setAprovadaDoutoradoB(1);
			}else if(itemGrupoConceito.getNome().compareToIgnoreCase("nao") == 0) {
				obj.getPreenchimentoFicha().setAprovadaDoutoradoB(0);
			}else {
				obj.getPreenchimentoFicha().setAprovadaDoutoradoB(2);
			}

		}
	}

	/**
	 * Responsável por calcular a tendência dominante dos itens de quesitos
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public String calculaTendenciaDominanteItens() throws Exception{

		if (exibeTendenciaDominante)
			return helper.tendenciaDominanteItens(preenchimentoQuesito);

		return " - ";
	}

	/**
	 * Responsável por calcular a tendência dominante dos itens de quesitos de excelencia
	 * 
	 * @param e
	 * @throws Exception 
	 */
	public String calculaTendenciaDominanteItensExcelencia() throws Exception{

		if (exibeTendenciaDominante)
			return helper.tendenciaDominanteItens(preenchimentoQuesitoExcelencia);

		return " - ";
	}

	/**
	 * Responsável por calcular a tendência dominante dos quesitos
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String calculaTendenciaDominanteQuesitos() throws DAOException, NegocioException{

		if (exibeTendenciaDominante)
			return helper.calculaTendenciaDominanteQuesitos(obj.getPreenchimentoFicha().getPreenchimentoQuesitos(),false);

		return " - ";
	}

	/**
	 * Responsável por calcular a tendência dominante da qualidade dos dados
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String calculaTendenciaDominanteQualidade() throws DAOException, NegocioException{

		if (exibeTendenciaDominante)
			return helper.calculaTendenciaDominanteQualidade(obj.getPreenchimentoFicha().getPreenchimentoQualidade());

		return " - ";
	}

	public void preencheConceitoQuesito() {
		if(isImpossibilitaAlterarConceitoComissao()){
			if(preenchimentoQuesito.getPreenchimentoItens().get(0) != null
					&& preenchimentoQuesito.getPreenchimentoItens().get(0).getAvaliacao().getId() > 0)
				preenchimentoQuesito.setConceitoComissao(getGenericDao().findByPrimaryKey(preenchimentoQuesito.getPreenchimentoItens().get(0).getAvaliacao()));
			else
				preenchimentoQuesito.setConceitoComissao(new ItemGrupoConceito());
		}

		validaRegrasPreenchimento();
	}

	public void preencheConceitoQuesitoAposDiligencia() {
		if(isImpossibilitaAlterarConceitoComissao()){
			if(ValidatorUtil.isNotEmpty(preenchimentoQuesito.getPreenchimentoItens().get(0)))
				preenchimentoQuesito.setConceitoComissaoAposDiligencia(getGenericDao().findByPrimaryKey(preenchimentoQuesito.getPreenchimentoItens().get(0).getAvaliacaoAposDiligencia()));
			else
				preenchimentoQuesito.setConceitoComissao(new ItemGrupoConceito());
		}

	}

	public void preencheConceitoQualidade() {
		if(isImpossibilitaAlterarConceitoComissaoQualidade()){
			if(ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQualidade().get(0)))
				obj.getPreenchimentoFicha().setConceitoQualidade(getGenericDao().findByPrimaryKey(obj.getPreenchimentoFicha().getPreenchimentoQualidade().get(0).getConceitoComissao()));
			else
				obj.getPreenchimentoFicha().setConceitoQualidade(new ItemGrupoConceito());
		}
	}

	public void preencheConceitoQuesitoExcelencia() {
		if(isImpossibilitaAlterarConceitoComissaoExcelencia()){
			if(preenchimentoQuesitoExcelencia.getPreenchimentoItens().get(0) != null)
				preenchimentoQuesitoExcelencia.setConceitoComissao(getGenericDao().findByPrimaryKey(preenchimentoQuesitoExcelencia.getPreenchimentoItens().get(0).getAvaliacao()));
			else
				preenchimentoQuesitoExcelencia.setConceitoComissao(new ItemGrupoConceito());
		}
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

	/**
	 * Indica que é possível alterar o conceito de comissão do quesito de qualidade dos dados.
	 * Para quesitos que possuem apenas um item, o conceito de comissão do quesito deverá ser 
	 * o mesmo do item.
	 * 
	 * @return
	 */
	public boolean isImpossibilitaAlterarConceitoComissaoQualidade(){
		return ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQualidade()) 
				&& obj.getPreenchimentoFicha().getPreenchimentoQualidade().size() == 1;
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
		} else if(obj.getId() == 0 && obj.isAvaliacaoPrograma()){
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
			ListaMensagens mensagens = validador.validaPreenchimentoFichaAvaliacaoPrograma(getFichaPrograma());
			addMensagensAjax(mensagens,null);
		}
	}

	/**
	 * Responsável por salvar os dados preenchidos da ficha de avaliação
	 * 04/09/24 - Chamada do novo metodo de validação para os campos de textos de justificativa.
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String salvar() throws Exception{


		if(validate()){
			return redirect(LISTAGEM);
		}

		try {
			processador.verificaPermissaoPreenchimento(obj);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}

		checkTransacao("cursosNovos_fichaAvaliacao_preenchimento");

		setParameterRequest("abaFicha");

		try {
			interrompeSalvamentoAutomatico = true;

			processador.cadastrar(obj);

			if(btnSalvar)
				addMensagemInformacao("Ficha de Avaliação salva com sucesso.");

			processador.inicializaTransientes(obj);

			AcessoFichaHelper acessoFichaHelper = new AcessoFichaHelper(getCurrentRequest(),log);
			acessoFichaHelper.validaTokenERedireciona(false);
		} catch (Exception e) {
			log.error("Erro ao salvar Ficha de Avaliação", e.getMessage());
		} finally {
			interrompeSalvamentoAutomatico = false;
		}

		return null;
	}

	/**
	 * Metodo responsável por validar os campos Apreciação após diligência , Justificativa da Avaliação e Justificativa da Avaliação Após Diligência.
	 * 
	 * Redmine https://redmine.capes.gov.br/issues/64575 
	 * 
	 * */
	public boolean validaJustificativaFichaAvaliacao() {

		if (this.getAbaAtual() != null) {
			if (this.getAbaAtual().equalsIgnoreCase(ABA_QUESITO)) {
				if (this.preenchimentoQuesito != null) {
					if (this.existeDiligenciaFicha && (this.getPreenchimentoQuesito().getApreciacaoAposDiligencia() == null ||
							this.getPreenchimentoQuesito().getApreciacaoAposDiligencia().isEmpty() ||
							this.getPreenchimentoQuesito().getApreciacaoAposDiligencia().length() < 10)) {
						mensagemJustificativaInvalida = "O campo Apreciação após diligência é obrigatório com no mínimo 10 caracteres.";
						return false;
					}  else {
						mensagemJustificativaInvalida = null;
					}

					if (this.getPreenchimentoQuesito().getApreciacao() == null || this.getPreenchimentoQuesito().getApreciacao().isEmpty() ||
							this.getPreenchimentoQuesito().getApreciacao().length() < 10) {
						mensagemJustificativaInvalida = "O campo Apreciação é obrigatório com no mínimo 10 caracteres.";
						return false;
					}  else {
						mensagemJustificativaInvalida = null;
					}
				}
			}

			if (this.getAbaAtual().equalsIgnoreCase(ABA_NOTA_FINAL)) {

				if (obj.getPreenchimentoFicha() != null) {
					if (obj.getPreenchimentoFicha().getConceitoNota() == null || obj.getPreenchimentoFicha().getConceitoNota().isEmpty() ||
							obj.getPreenchimentoFicha().getConceitoNota().length() < 10) {
						mensagemJustificativaInvalida = "O campo Justificativa da Avaliação Após Diligência é obrigatório com no mínimo 10 caracteres.";
						return false;
					} else {
						mensagemJustificativaInvalida = null;
					}

					if (this.existeDiligenciaFicha && (obj.getPreenchimentoFicha().getConceitoNotaAposDiligencia() == null || obj.getPreenchimentoFicha().getConceitoNotaAposDiligencia().isEmpty() ||
							obj.getPreenchimentoFicha().getConceitoNotaAposDiligencia().length() < 10)) {
						mensagemJustificativaInvalida = "O campo Justificativa da Avaliação é obrigatório com no mínimo 10 caracteres.";
						return false;
					} else {
						mensagemJustificativaInvalida = null;
					}
				}
			}
		}

		return true;
	}


	/**
	 * Responsável por salvar os dados preenchidos da ficha de avaliação e liberá-la 
	 * para outro consultor
	 * 04/09/24 - Chamada do novo metodo de validação para os campos de textos de justificativa.
	 * @return
	 * @throws Exception 
	 */
	public String salvarFinalizar() throws Exception{
		checkTransacao("cursosNovos_fichaAvaliacao_preenchimento");


		if(validate()){
			return resetarListagem();
		}
		
		if(obj.isAvaliacaoPrograma()) {
			validaQtdQuesitosNotaPrograma();
		}

		boolean justificativaInvalida = mensagemJustificativaInvalida != null && !mensagemJustificativaInvalida.isEmpty();

		if(mudancaArea){
			limparDadosDeFicha();
		}

		processador.verificaPermissaoPreenchimento(obj);

		try {
			interrompeSalvamentoAutomatico = true;

			processador.cadastrar(obj);

			if(mudancaArea){
				if(isModuloConsultor() && getUsuarioLogado().consultor())
					processador.solicitarMudancaAreaPropostaConsultor(obj, getFichaProposta().getProposta(), area, false);
				else if((isModuloCoordenadorArea() && getUsuarioLogado().coordenadorArea()) || (isModuloConsultor() && getUsuarioLogado().coordenadorArea()))
					processador.solicitarMudancaAreaPropostaCoordenador(obj, getFichaProposta().getProposta(), area);
			}


			processador.liberarPreenchimentoFicha(obj, false);
			processador.inicializaTransientes(obj);
			//verificaçao de campos nulos para nao dar nullpointer
			if(obj.getPreenchimentoFicha().getAprovadaDoutoradoB()==null) {
				obj.getPreenchimentoFicha().setAprovadaDoutoradoB(0);	
			}
			if(obj.getPreenchimentoFicha().getAprovadaB()==null) {
				obj.getPreenchimentoFicha().setAprovadaB(0);	
			}
			if ((obj.isPossuiMestrado() && obj.getPreenchimentoFicha().getAprovadaB().equals(2))
					|| (obj.isPossuiMestrado() && isExisteDiligenciaFicha() && obj.getPreenchimentoFicha().getAprovadaAposDiligenciaB().equals(2))
					|| (obj.isPossuiDoutorado() && obj.getPreenchimentoFicha().getAprovadaDoutoradoB().equals(2))
					|| (obj.isPossuiDoutorado() && isExisteDiligenciaFicha() && obj.getPreenchimentoFicha().getAprovadaDoutoradoAposDiligenciaB().equals(2))
					|| justificativaInvalida 
					|| mensagemQtdCaracteres != null ) {
				processador.atualizarSituacaoPreenchimento(obj, TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE);
			}
		} catch (Exception e) {
			log.error("Erro ao salvar e finalizar Ficha de Avaliação", e.getMessage());
		} finally {
			interrompeSalvamentoAutomatico = false;
		}

		finalizarOperacao();

		return verificarNecessidadeDiligencia();

	}

	private void limparDadosDeFicha() {
		if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitos())) {
			for (FichaPreenchidaQuesito quesito : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()) {
				quesito.setApreciacao(null);
				for (FichaPreencItemQuesito item : quesito.getPreenchimentoItens()) {
					item.getAvaliacao().setId(0);
				}
			}
		}

		if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getConteudoMetadados())) {
			for (FichaAvaliacaoPreencMetadado metadado : obj.getPreenchimentoFicha().getConteudoMetadados()) {
				metadado.setConteudo(null);
			}			
		}

		obj.getPreenchimentoFicha().setConceitoNota(null);
		if(obj.isPossuiMestrado()){
			if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getConceitoFinalComissao()))
				obj.getPreenchimentoFicha().getConceitoFinalComissao().setId(0);
			obj.getPreenchimentoFicha().setNota(0);
		}
		if(obj.isPossuiDoutorado()){
			if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getConceitoFinalDoutorado()))
				obj.getPreenchimentoFicha().getConceitoFinalDoutorado().setId(0);
			obj.getPreenchimentoFicha().setNotaDoutorado(0);
		}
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
				processador.salvaAbaQuesitosItens(obj.getPreenchimentoFicha());
			} else if (abaAtual.equals(ABA_QUALIDADE_DADOS) && obj.isAvaliacaoPrograma()){
				processador.salvaAbaQualidadeDados((FichaAvaliacaoPrograma) obj);
			} else if (abaAtual.equals(ABA_NOTA_FINAL)) {
				processador.salvaAbaNotaFinal(obj.getPreenchimentoFicha());
			} else if (abaAtual.equals(ABA_QUESITO_EXCELENCIA)) {
				processador.salvaAbaQuesitoExcelencia(obj.getPreenchimentoFicha());
			} else if (abaAtual.equals(ABA_COMPLEMENTO)){
				processador.salvaAbaComplemento(obj.getPreenchimentoFicha());
			}

			processador.inicializaTransientes(obj);
			if ((!abaAtual.equals(ABA_IDENTIFICACAO)) && (!abaAtual.equals(ABA_DILIGENCIA)) && (abaAtual != null))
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
	private String verificarNecessidadeDiligencia() throws Exception{

		String paginaSaida = null;

		if (necessitaDiligencia){
			addMensagemInformacao("Dados do preenchimento da ficha salvos com sucesso.");

			if (obj.isAvaliacaoCursosNovos()) {

				List<AbstractDiligencia> diligencia = getDao(DiligenciaPropostaDao.class).
						findDiligenciaPropostaByFichaPreencStatusTipoEtapa(
								getFichaProposta().getPreenchimentoFicha().getId(),
								Diligencia.EM_PROCESSO_DILIGENCIA,
								TipoEtapa.AVALIACAO,
								SubtipoEtapa.ANALISE,
								null);

				if (ValidatorUtil.isEmpty(diligencia))
					paginaSaida = diligenciaProposta.iniciarDiligencia(obj, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE);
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
						paginaSaida = resetarListagem();
					} else {
						paginaSaida = diligenciaProposta.iniciarDiligencia(obj, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE);
					}
				}
			}
		} else {
			addMensagemInformacao("Dados salvos com sucesso.");
			paginaSaida = resetarListagem();
		}

		return paginaSaida;
	}

	/**
	 * Atualiza a aprovação da ficha de avaliação
	 * 
	 * @param e
	 */
	public void atualizaAprovacao(AjaxBehaviorEvent e){
		if (!isAvaliacaoPrograma()){
			if(obj.isPossuiMestrado())
				obj.getPreenchimentoFicha().setAprovada(obj.getPreenchimentoFicha().getNota() > 2 ? Boolean.TRUE : Boolean.FALSE);

			if(obj.isPossuiDoutorado()) {
				//				obj.getPreenchimentoFicha().setAprovadaDoutorado(obj.getPreenchimentoFicha().getNotaDoutorado() > 2 ? Boolean.TRUE : Boolean.FALSE);
				obj.getPreenchimentoFicha().setAprovadaDoutorado(obj.getPreenchimentoFicha().getNotaDoutorado() > 2 ? Boolean.TRUE : Boolean.FALSE);
			}
		} else {
			obj.getPreenchimentoFicha().setAprovada(obj.getPreenchimentoFicha().getNota() > 2 ? Boolean.TRUE : Boolean.FALSE);
			if (getFichaPrograma().isDesmembramentoCurso() && obj.getPreenchimentoFicha().getNota() != 3)
				getFichaPrograma().setDesmembramentoCurso(false);
		}
		validaRegrasPreenchimento();
	}

	/**
	 * Responsável por cancelar uma operação
	 * 
	 * @throws NegocioException 
	 * @throws DAOException 
	 * @throws Exception 
	 */
	public String cancelar(AbstractFichaAvaliacao abstractFicha) throws DAOException, NegocioException {

		if (isModuloCoordenadorArea())
			processador.atualizarSituacaoPreenchimento(abstractFicha, TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE);

		finalizarOperacao();
		reset();
		try {
			return consultador.consultar();
		} catch (Exception e) {
			consultador.setFichasAvaliacao(new ArrayList<AbstractFichaAvaliacao>());
			return LISTAGEM;
		}
	}

	/**
	 * Recupera todos os quesitos de uma ficha de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getQuesitos() throws Exception {
		return toSelectItens(quesitos, "id", "quesito.nome");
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

		if(obj.getPreenchimentoFicha().isProgramaElegivel()){
			itens.add(new SelectItem(6, "6"));
			itens.add(new SelectItem(7, "7"));
		}

		return itens;
	}

	/**
	 * Responsável por recuperar todas as Notas de Avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllNotasAvaliacao() throws Exception {
		List<SelectItem> itens = new ArrayList<SelectItem>();

		itens.add(new SelectItem(1, "1"));
		itens.add(new SelectItem(2, "2"));
		itens.add(new SelectItem(3, "3"));
		itens.add(new SelectItem(4, "4"));
		itens.add(new SelectItem(5, "5"));		
		itens.add(new SelectItem(6, "6"));
		itens.add(new SelectItem(7, "7"));		

		return itens;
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
	 * Responsável por limpar as notas
	 * 
	 * */
	public void resetNotas(){
		if(obj.isPossuiMestrado()){
			if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getConceitoFinalComissao()))
				obj.getPreenchimentoFicha().getConceitoFinalComissao().setId(0);
			obj.getPreenchimentoFicha().setNota(0);
		}
		if(obj.isPossuiDoutorado()){
			if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getConceitoFinalDoutorado()))
				obj.getPreenchimentoFicha().getConceitoFinalDoutorado().setId(0);
			obj.getPreenchimentoFicha().setNotaDoutorado(0);
		}
		mudarArea=false;
	}

	/**
	 * Responsável pela necessidade de diligencia ou mudar area
	 * 
	 */
	public void cancelarNecessidade(){
		if(mudarArea){
			mudancaArea=false;
			mudarArea=false;
		}else{
			necessitaDiligencia=false;
		}
	}

	/**
	 * Responsável pela exibição de descrição do programa
	 * 
	 * @param detalhe
	 * @return
	 */
	public boolean exibeDescricao(DetalheMetadadoPrograma detalhe){
		return detalhe.isInHabilitaConteudo() && detalhe.isInRespostaSim() && !ValidatorUtil.isEmpty(detalhe.getDescricao());
	}

	/**
	 * Retorna os anos que os cursos do programa avaliado receberam conceitos
	 * obs.: utilizar apenas quando na avaliação de programa
	 * 
	 * @return
	 */
	public List<Integer> getAnosCursoConceito(){
		List<Integer> anos = new ArrayList<Integer>();
		if(ValidatorUtil.isNotEmpty(getFichaPrograma().getPrograma().getCursos())){
			for (Curso c : getFichaPrograma().getPrograma().getCursos())
				if (ValidatorUtil.isNotEmpty(c.getAnoConceito())){
					for (Entry<Integer,CursoConceito> par : c.getAnoConceito().entrySet())
						if (!anos.contains(par.getKey()))
							anos.add(par.getKey());
				}
		}
		Collections.sort(anos);
		return anos;
	}
	
	public String validaQtdQuesitosNotaPrograma() {
		mensagemQtdCaracteres = null;

		String apreciacaoQuesitos = null;
		String conceitoNota = obj.getPreenchimentoFicha().getConceitoNota();
		String apreciacaoQuesitosExcelencia = null;
		String mensagemString = "Para que a situação da ficha seja alterada para DISPONÍVEL/CONSISTENTE é necessário que "
				+ "os campos Justificativa da avaliação e Apreciação contenham pelo menos 10 caracteres.";

		if (ValidatorUtil.isNotEmpty(conceitoNota)) {
			if (isTextoInvalido(conceitoNota)) {
				 mensagemQtdCaracteres = mensagemString;
			}
		}if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitos())) {
			for (FichaPreenchidaQuesito q : obj.getPreenchimentoFicha().getPreenchimentoQuesitos()) {
				apreciacaoQuesitos = q.getApreciacao();
				if (isTextoInvalido(apreciacaoQuesitos)) {
				 mensagemQtdCaracteres = mensagemString;
				}
			}

		}if (ValidatorUtil.isNotEmpty(obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia())) {
			for (FichaPreenchidaQuesito q : obj.getPreenchimentoFicha().getPreenchimentoQuesitosExcelencia()) {
				apreciacaoQuesitosExcelencia = q.getApreciacao();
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

	public Long getIdQuesitoArea() {
		return idQuesitoArea;
	}

	public void setIdQuesitoArea(Long idQuesitoArea) {
		this.idQuesitoArea = idQuesitoArea;
	}

	public FichaPreenchidaQuesito getPreenchimentoQuesito() {
		return preenchimentoQuesito;
	}

	public void setPreenchimentoQuesito(
			FichaPreenchidaQuesito preenchimentoQuesito) {
		this.preenchimentoQuesito = preenchimentoQuesito;
	}

	public boolean isExibeTendenciaDominante() {
		return exibeTendenciaDominante;
	}

	public boolean isNecessitaDiligencia() {
		return necessitaDiligencia;
	}

	public void setNecessitaDiligencia(boolean necessitaDiligencia) {
		this.necessitaDiligencia = necessitaDiligencia;
	}

	public boolean isMudancaArea() {
		return mudancaArea;
	}

	public void setMudancaArea(boolean mudancaArea) {
		this.mudancaArea = mudancaArea;
	}

	public AreaConhecimento getArea() {
		return area;
	}

	public void setArea(AreaConhecimento area) {
		this.area = area;
	}

	/**
	 * Indica se o tipo de avaliação é Minter/Dinter
	 * 
	 * @return
	 */
	public boolean isMinterDinter(){
		if(obj == null)
			return false;

		return obj.getTipoAvaliacao() == TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER;
	}

	public boolean isExisteDiligenciaFicha() {
		return existeDiligenciaFicha;
	}

	public void setExisteDiligenciaFicha(boolean existeDiligenciaFicha) {
		this.existeDiligenciaFicha = existeDiligenciaFicha;
	}

	public List<AbstractDiligencia> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<AbstractDiligencia> diligencias) {
		this.diligencias = diligencias;
	}

	public boolean isBtnSalvar() {
		return btnSalvar;
	}

	public void setBtnSalvar(boolean btnSalvar) {
		this.btnSalvar = btnSalvar;
	}

	public Long getIdQuesitoAreaExcelencia() {
		return idQuesitoAreaExcelencia;
	}

	public void setIdQuesitoAreaExcelencia(Long idQuesitoAreaExcelencia) {
		this.idQuesitoAreaExcelencia = idQuesitoAreaExcelencia;
	}

	public FichaPreenchidaQuesito getPreenchimentoQuesitoExcelencia() {
		return preenchimentoQuesitoExcelencia;
	}

	public void setPreenchimentoQuesitoExcelencia(
			FichaPreenchidaQuesito preenchimentoQuesitoExcelencia) {
		this.preenchimentoQuesitoExcelencia = preenchimentoQuesitoExcelencia;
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

	public List<DiligenciaPci> getDiligenciasPci() {
		return diligenciasPci;
	}

	public void setDiligenciasPci(List<DiligenciaPci> diligenciasPci) {
		this.diligenciasPci = diligenciasPci;
	}

	public boolean isExibirDiligenciasPci() {
		return isAvaliacaoMinterDinter() && ValidatorUtil.isNotEmpty(diligenciasPci);
	}


	public String getMensagemJustificativaInvalida() {
		return mensagemJustificativaInvalida;
	}

	public void setMensagemJustificativaInvalida(String mensagemJustificativaInvalida) {
		this.mensagemJustificativaInvalida = mensagemJustificativaInvalida;
	}

	public String getMensagemQtdCaracteres() {
		return mensagemQtdCaracteres;
	}

	public void setMensagemQtdCaracteres(String mensagemQtdCaracteres) {
		this.mensagemQtdCaracteres = mensagemQtdCaracteres;
	}
}