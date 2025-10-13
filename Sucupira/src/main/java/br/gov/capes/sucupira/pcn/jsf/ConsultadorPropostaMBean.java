package br.gov.capes.sucupira.pcn.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.lang.StringUtils;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.helper.Pair;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ReflectionUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dao.EnderecoFisicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.ModalidadeEnsino;
import br.gov.capes.corporativo.dominio.StatusJuridicoIes;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;
import br.gov.capes.corporativo_pre.dao.CorreioEletronicoPreDao;
import br.gov.capes.corporativo_pre.dao.IdentificadorRegistradoPreDao;
import br.gov.capes.corporativo_pre.dao.NomeAbntPreDao;
import br.gov.capes.corporativo_pre.dao.TituloPessoaFisicaPreDao;
import br.gov.capes.corporativo_pre.dominio.CorreioEletronicoPre;
import br.gov.capes.corporativo_pre.dominio.IdentificadorRegistradoPre;
import br.gov.capes.corporativo_pre.dominio.NomeAbntPre;
import br.gov.capes.corporativo_pre.dominio.TituloPessoaFisicaPre;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.MudancaAreaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.MudancaAreaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.ProReitorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.pcn.dao.CalendarioCursosNovosDao;
import br.gov.capes.sucupira.pcn.dao.PropostaConteudoMetadadoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaCursoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDisciplinaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaPoloDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProducaoDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaProjetoPesquisaDao;
import br.gov.capes.sucupira.pcn.dao.PropostaQuantProducaoDocenteDao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.AssociacaoCurso;
import br.gov.capes.sucupira.pcn.dominio.CalendarioCursosNovos;
import br.gov.capes.sucupira.pcn.dominio.PropostaAreaConcentracao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCaracterizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaConteudoMetadado;
import br.gov.capes.sucupira.pcn.dominio.PropostaContextualizacao;
import br.gov.capes.sucupira.pcn.dominio.PropostaCurso;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocenteDisciplina;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.dominio.PropostaInstituicaoEnsino;
import br.gov.capes.sucupira.pcn.dominio.PropostaLinhaPesquisa;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaQuantProducaoDocente;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.StatusAdmissibilidade;
import br.gov.capes.sucupira.pcn.dominio.TipoHistoricoCurso;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.dominio.VisibilidadeTipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorGeracaoRelatorioPropostas;
import br.gov.capes.sucupira.pcn.relatoriogeral.dao.RelatorioGeralPropostaDao;
import br.gov.capes.sucupira.pcn.relatoriogeral.dto.AgrupadorRelatorioGeralPropostaDTO;
import br.gov.capes.sucupira.pcn.relatoriogeral.dto.FiltroRelatorioGeralPropostaDTO;
import br.gov.capes.sucupira.pcn.relatoriogeral.dto.RegistroRelatorioGeralPropostaDTO;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.AgrupadoresCamposRelatorioGeralPropostaEnum;
import br.gov.capes.sucupira.pcn.relatoriogeral.enumerador.CamposRelatorioGeralPropostaEnum;
import br.gov.capes.sucupirabase.dominio.UsuarioSucupira;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Responsável por realizar uma consulta geral das propostas de cursos novos
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ConsultadorPropostaMBean extends ProgramaIesMBean<PropostaPrograma>{

	private static final long serialVersionUID = -2698090840941387295L;

	private final static String CONSULTA = "/cursos_novos/proposta/consultaPropostas";

	private final static String REL = "/cursos_novos/proposta/gerarRelatorio";

	private final static String VISUALIZAR = "/cursos_novos/proposta/viewProposta";

	private final static String VISUALIZAR_COMPROVANTE = "/cursos_novos/proposta/gerarComprovante";

	private final static String VISUALIZAR_PUBLIC = "/public/proposta/viewProposta";

	private final static String REL_PUBLIC = "/public/proposta/gerarRelatorio";

	/** Representa a consulta referente as propostas de programa */
	@Inject
	private PropostaProgramaDao dao;

	/** Realiza as validações de regra referente as propostas de geração de relatório */
	@EJB
	private ProcessadorGeracaoRelatorioPropostas gerador;

	/** Interface que indica as consultas de proposta */
	private ConsultadorProposta consultador;

	/** Indica se a consulta é pelo número/ano da proposta */
	private boolean checkNumeroAno;

	/** Indica se a consulta é pela instituição de ensino */
	private boolean checkIes;

	/** Indica se a consulta é pelo programa */
	private boolean checkPrograma;

	/** Indica se a consulta é pelo modalidade da proposta */
	private boolean checkModalidade;

	/** Indica se a consulta é pela modalidade de ensino da proposta */
	private boolean checkModalidadeEnsino;

	/** Indica se a consulta é pelo calendário associado à proposta */
	private boolean checkCalendario;

	/** Indica se a consulta é pela área de avaliação associado à proposta */
	private boolean checkAreaAvaliacao;

	/** Indica se a consulta é pela situação da proposta */
	private boolean checkSituacao;

	/** Indica se a consulta é pela etapa de avaliação */
	private boolean checkEtapaAvaliacao;

	/** Indica se a consulta é pelo período da proposta */
	private boolean checkPeriodo;

	/** Indica se o campo de consulta para o tipo da solicitação será desabilitado */
	private boolean disabledSituacao;

	/** Indica se o campo de consulta para o tipo da solicitação será desabilitado */
	private boolean disabledArea;

	/** Indica se será o desbilitado a instituição de ensino da consulta */
	private boolean disabledIes;

	/** Indica se a página exibirá o botão voltar */
	private boolean exibirBtnVoltar;

	/** Armazena o número da proposta utilizado na consulta */
	private Long numero;

	/** Armazena o ano da proposta utilizado na consulta */
	private Integer ano;

	/** Armazena a instituição de ensino utilizada na consulta */
	private InstituicaoEnsino ies;

	/** Armazena a instituição de ensino utilizada na consulta */
	private List<InstituicaoEnsino> instituicoesEnsino;

	/** Armazena a modalidade do programa utilizado na consulta */
	private ProgramaModalidade modalidade;

	/** Armazena a modalidade de ensino do programa utilizado na consulta */
	private ModalidadeEnsino modalidadeEnsino;

	/** Armazena o calendário utilizado na consulta */
	private CalendarioCursosNovos calendario;

	/** Armazena a área de avaliação utilizada na consulta */
	private AreaAvaliacao areaAvaliacao;

	/** Armazena a situação da proposta utilizada na consulta */
	private TipoSituacaoProposta situacao;

	/** Representa um programa de pós-graduação */
	private String programa;

	/** Representa um programa de pós-graduação */
	private Programa programaOrigem;

	/** Representa uma etapa de avaliação*/
	private EtapaAvaliacao etapa;

	/** Armazena as situações das propostas em caso de multiplas situações consultadas */
	private List<TipoSituacaoProposta> tiposSituacoes;

	/** Indica o período inicial utilizado na consulta */
	private Date dataInicial;

	/** Indica o período final utilizado na consulta */
	private Date dataFinal;

	/** Indica se a proposta já foi encaminhada à capes */
	private boolean encaminhadaCapes;

	/** Indica se a proposta já foi encaminhada à Pro-Reitoria */
	private boolean encaminhadaProReitoria;

	/** Indica se a proposta possui instituições associadas. */
	private boolean possuiIesAssociada;

	/** Indica as propostas encontradas na consulta */
	private Collection<PropostaPrograma> propostas;

	/** Indica o caso de uso de homologar */
	private boolean homologar;

	/** Indica o caso de uso de analisar */
	private boolean analisar;

	private boolean cancelar;

	/** Indica o caso de uso de reconsideração. */
	private boolean reconsiderar;

	/** Indica que o caso de uso será de geração de algum relatório */
	private boolean relatorio;

	/** Indica a visualização de proposta */
	private boolean visualizar;

	private boolean operacao;

	private boolean limitarSituacoesProposta;

	/** Indica se o campo de tipo de relatório será exibido na consulta. */
	private boolean exibirTipoRelatorio;

	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS). */
	private String tipoExibicaoRelatorio;

	/** Indica se o campo de instituição de ensino será exibido na consulta. */
	private boolean exibirIes;

	/** Indica se o campo de programa será exibido na consulta. */
	private boolean exibirPrograma;

	/** Indica se o campo do calendário será exibido na consulta. */
	private boolean exibirCalendario;

	/** Indica se o campo do nível será exibido na consulta. */
	private boolean exibirModalidade;

	/** Indica se o campo do nível será exibido na consulta. */
	private boolean exibirModalidadeEnsino;

	/** Indica se o campo da etapa de avaliacao será exibido na consulta. */
	private boolean exibirEtapaAvaliacao;

	/** Indica se será o combo de instituição de ensino será exibido na consulta. */
	private boolean exibirComboIes;

	/** Indica uma lista de Instituições de Ensino */
	private List<InstituicaoEnsino> listaInstituicao;

	/** Representa um mapa de propostas de programa utilizados na consulta */
	private Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas;

	/** Indica a caracterização de proposta de programa */
	private PropostaCaracterizacao caracterizacao;

	/** Indica a contextualização de proposta */
	private PropostaContextualizacao contextualizacao;

	/** Indica um mapa conteúdo de metadados da proposta */
	private Map<MetadadosPrograma, List<PropostaConteudoMetadado>> metadadosProposta;

	/** Indica uma lista de conteúdo de metadados da proposta */
	private List<PropostaConteudoMetadado> ListaMetadadosProposta;

	/** Indica um texto referente a operação */
	private String textoOperacao;

	/** Representa uma lista de arquivos */
	private Future<SucupiraTempFile> result;

	/** Representa um arquivo */
	private SucupiraTempFile arquivo;

	/** Representa quantidade total de propostas */
	private int qteTotalPropostas;

	/** Representa uma coleção de áreas de avaliação utilizado na consulta */
	private Collection<AreaAvaliacao> areas;

	/** Representa um mapa com os dados de proposta de ficha de avaliação */
	private Map<Long, FichaAvaliacaoProposta> mapaDadosFichaComissao;

	/** Representa um mapa referente as propostas de mudança de área de avaliação */
	private Map<Long, MudancaAreaProposta> mapaMudancaAreaComissao;

	/** Representa um mapa de propostas de diligência */
	private Map<Long, List<DiligenciaProposta>> mapaDiligenciaProposta;

	/** Representa um mapa de propostas de ficha de avaliação */
	private Map<Long, FichaAvaliacaoProposta> mapaDadosFichaCTC;

	/** Representa um mapa de propostas de ficha de avaliação */
	private Map<Long, FichaAvaliacaoProposta>  mapaDadosFichaConclusao;

	/** Representa um mapa de propostas de mudança de área */
	private Map<Long, MudancaAreaProposta> mapaMudancaAreaCTC;

	/** Representa um mapa de propostas de Diligência */
	private Map<Long, List<DiligenciaProposta>> mapaDiligenciaComissao;

	private Map<Long, List<DiligenciaProposta>> mapaDiligenciaReconsideracaoCTC;

	/** Representa um mapa com reconsideração */
	private Map<Long,Reconsideracao> mapaReconsideracao;

	/** Representa um mapa com reconsideração */
	private Map<Long,RecursoAvaliacaoProposta> mapaRecursos;

	private Map<Long, MudancaAreaProposta> mapaMudancaAreaReconsideracao;

	/** Representa um mapa referente as propostas de mudança de área em reconsideração */
	private Map<Long, MudancaAreaProposta> mapaMudancaAreaReconsideracaoCTC;

	/** Indica a exibição de área de avaliação */
	private boolean exibirAvaliacao;

	/** Indica se existe anexo para fazer o download do arquivo da análise técnica */
	private boolean anexoArquivo;

	/** retorna se existe ou não arquivo para realizar o download */
	private String downloadArquivo;

	/** Responsável pelas operações referente a Arquivo */
	@Inject
	private ArquivoMBean arquivoMBean;

	/** Responsável pelas operações referente a Arquivo */
	private boolean consultaGeralProposta;

	/**Resposável por verificar se existe associacao*/
	private boolean associacao;

	/**Lista as associações*/
	private List<PropostaInstituicaoEnsino> associacoes;

	/** Agrupadores para o relatório geral de propostas XLS */
	private List<AgrupadorRelatorioGeralPropostaDTO> agrupadores;
	/** Marcar todos os agrupadores */
	private boolean marcarTodos;

	/**
	 * Parametros utilizados para consulta de propostas utilizando o metodo 
	 * carregarDadosListagem
	 */
	private Long numSol = null;
	private Long anoSol = null;
	private List<Long> listaIes = new ArrayList<Long>();
	private String nomePrograma = null;
	private Long idModalidade = null;
	private Long idModalidadeEnsino = null;
	private Long idEtapaAvaliacao = null;
	private List<Long> idCalendario = null;
	private List<Long> idSituacao = null;
	private List<Long> idAreaAvaliacao = null;
	private Date periodoInicial = null;
	private Date periodoFinal = null;

	private int isPropostaSuspensa;
	private boolean paginarConsulta;

	private TipoAvaliacao tipoAvaliacao;

	private List<VisibilidadeTipoSituacaoProposta> visibilidades;

	private boolean erroRelatorio;

	private boolean exibirColunaEmDiligencia;

	private boolean utilizarAddSituacao;

	private List<TipoSituacaoProposta> situacoesAdicionadas;

	private boolean utilizarAddIes;

	private List<InstituicaoEnsino> iesAdicionadas;

	private boolean utilizarAddCalendario;

	private List<CalendarioCursosNovos> calendarioAdicionados;

	private boolean utilizarAddArea;

	private List<AreaAvaliacao> areaAdicionadas;

	//Variáveis usadas para o filtro de filtro de acesso
	private boolean somentePropostaComAcessoPermitido;
	private long idTipoEtapaAcesso, idTipoAcesso;
	private Collection<Long> idsEventosAcesso;

	private boolean exibeFiltroAreaAvaliacao;
	private boolean exibeResultadoAreaAvaliacao;
	private boolean exibeFiltroAreaAvaliacaoSubmissao;
	private boolean exibeResultadoAreaAvaliacaoSubmissao;
	private boolean checkAreaSubmissao;
	private AreaAvaliacao areaAvaliacaoSubmissao;
	private long idAreaSubmissaoConsulta;
	private long idStatusAdmissibilidadeConsulta;

	private boolean checkStatusAdmissibilidade;
	private Long statusAdmissibilidade;

	//22/10/21 - Novo filtro
	private boolean checkStatusJuridico;

	private String statusJuridico;
	private String idStatusJuridico;

	private boolean comprovante;

	private boolean reconsideracao;

	/**
	 * Construtor padrão
	 */
	public ConsultadorPropostaMBean(){
		reset();
	}

	public String getDownloadArquivo() throws Exception {
		downloadArquivo=verificarExistenciaPropostaLabel();
		return downloadArquivo;
	}

	public boolean isAnexoArquivo() {
		return anexoArquivo;
	}

	/**
	 * Inicializa os campos utilizados na consulta
	 */
	public void reset(){
		obj = new PropostaPrograma();
		propostas = new ArrayList<PropostaPrograma>();
		listaInstituicao = new ArrayList<InstituicaoEnsino>();
		programa = new String();
		programaOrigem = new Programa();
		etapa = new EtapaAvaliacao();

		mapaPropostas = new HashMap<InstituicaoEnsino, List<PropostaPrograma>>();
		associacoes = new ArrayList<PropostaInstituicaoEnsino>();

		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkModalidadeEnsino = false;
		checkCalendario = false;
		checkAreaAvaliacao = false;
		checkEtapaAvaliacao = false;
		checkSituacao = false;
		checkPeriodo = false;

		checkStatusJuridico = false;

		disabledSituacao = false;
		disabledArea = false;
		disabledIes = false;

		exibirBtnVoltar = true;
		possuiIesAssociada = false;

		numero = null;
		ano = null;

		ies = new InstituicaoEnsino();
		instituicoesEnsino = new ArrayList<InstituicaoEnsino>();
		programa = new String();
		modalidade = new ProgramaModalidade();
		modalidadeEnsino = new ModalidadeEnsino();
		calendario = new CalendarioCursosNovos();
		areaAvaliacao = new AreaAvaliacao();
		situacao = new TipoSituacaoProposta();
		tiposSituacoes = new ArrayList<TipoSituacaoProposta>();
		dataInicial = null;
		dataFinal = null;
		encaminhadaCapes = false;
		encaminhadaProReitoria = false;

		homologar = false;
		analisar = false;
		cancelar = false;
		relatorio = false;
		visualizar = false;
		reconsiderar = false;
		limitarSituacoesProposta = false;

		exibirIes = true;
		exibirPrograma = true;
		exibirEtapaAvaliacao = true;
		exibirTipoRelatorio = false;
		exibirCalendario = true;
		exibirModalidade = true;
		exibirModalidadeEnsino = true;
		tipoExibicaoRelatorio = "html";

		caracterizacao = new PropostaCaracterizacao();
		contextualizacao = new PropostaContextualizacao();
		metadadosProposta = new HashMap<MetadadosPrograma,List<PropostaConteudoMetadado>>();

		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(CONSULTA);

		areas = new ArrayList<AreaAvaliacao>();

		result = null;
		arquivo = null;
		erroRelatorio = false;

		numSol = null;
		anoSol = null;
		listaIes = null;
		nomePrograma = null;
		idModalidade = null;
		idModalidadeEnsino = null;
		idCalendario = null;
		idSituacao = null;
		idAreaAvaliacao = null;
		periodoInicial = null;
		periodoFinal = null;

		mapaDadosFichaComissao = new HashMap<Long, FichaAvaliacaoProposta>();
		mapaMudancaAreaComissao = new HashMap<Long, MudancaAreaProposta>();
		mapaDiligenciaProposta = new HashMap<Long, List<DiligenciaProposta>>();

		mapaDadosFichaCTC = new HashMap<Long, FichaAvaliacaoProposta>();
		mapaMudancaAreaCTC = new HashMap<Long, MudancaAreaProposta>();
		mapaDiligenciaComissao = new HashMap<Long, List<DiligenciaProposta>>();
		mapaDiligenciaReconsideracaoCTC = new HashMap<>();

		mapaReconsideracao = new HashMap<Long, Reconsideracao>();
		mapaMudancaAreaReconsideracaoCTC = new HashMap<Long, MudancaAreaProposta>();
		mapaMudancaAreaReconsideracao = new HashMap<>();
		mapaRecursos = new HashMap<Long, RecursoAvaliacaoProposta>();

		exibirAvaliacao = true;
		paginarConsulta = true;
		consultaGeralProposta = false;
		exibirColunaEmDiligencia = false;

		associacao = false;

		visibilidades = new ArrayList<VisibilidadeTipoSituacaoProposta>();

		operacao = false;

		utilizarAddSituacao = false;
		utilizarAddIes = false;
		utilizarAddCalendario = false;
		utilizarAddArea = false;
		situacoesAdicionadas = new ArrayList<TipoSituacaoProposta>();
		iesAdicionadas = new ArrayList<InstituicaoEnsino>();
		calendarioAdicionados = new ArrayList<CalendarioCursosNovos>();
		areaAdicionadas = new ArrayList<AreaAvaliacao>();

		somentePropostaComAcessoPermitido = false;
		idTipoEtapaAcesso = idTipoAcesso = 0;
		idsEventosAcesso = null;

		exibeFiltroAreaAvaliacao = true;
		exibeResultadoAreaAvaliacao = true;

		exibeFiltroAreaAvaliacaoSubmissao = false;
		exibeResultadoAreaAvaliacaoSubmissao = false;
		checkAreaSubmissao = false;
		areaAvaliacaoSubmissao = new AreaAvaliacao();
		idAreaSubmissaoConsulta = 0;
		idStatusAdmissibilidadeConsulta = 0;

		checkStatusAdmissibilidade = false;
		statusAdmissibilidade = null;
		comprovante = false;
		reconsideracao=false;

		marcarTodos = false;
		marcarTodosRelatorios();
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
	 * Responsável por redirecionar para a página da consulta
	 * 
	 * @return
	 */
	public String iniciarConsulta(){
		reset();
		visualizar = true;
		relatorio = false;
		return redirect(CONSULTA);
	}

	public String iniciarConsultaGeral(){
		reset();
		exibirTipoRelatorio = true;
		consultaGeralProposta = true;
		visualizar = true;
		relatorio = false;
		utilizarAddCalendario = true;
		utilizarAddArea = true;
		utilizarAddSituacao = true;
		return redirect(CONSULTA);
	}

	/**
	 * Responsável por selecionar uma proposta
	 * 
	 * @param proposta
	 * @throws ArqException
	 */
	public String selecionar(PropostaPrograma proposta) throws Exception{
		consultador.recuperarDadosProposta();
		visibilidades = getGenericDao().findByField(VisibilidadeTipoSituacaoProposta.class, "calendario.id", proposta.getCalendario().getId(), "tipo.nome", "ASC");
		return consultador.finalizarConsulta();
	}

	/**
	 * Responsável por visualizar uma proposta
	 * 
	 * @throws Exception
	 */
	public void visualizar() throws ArqException{

		long idProposta = getParameterLong("idProposta");
		boolean isPublico = false;
		if (isExisteParametro("publico"))
			isPublico = getParameterBoolean("publico");

		if (obj == null || idProposta > 0) {
			obj = new PropostaPrograma();
			obj.setId(idProposta);
		}

		visualizar(obj,isPublico);
	}

	/**
	 * Responsável por visualizar uma proposta
	 * 
	 * @param proposta
	 * @throws Exception 
	 */
	public String visualizar(PropostaPrograma proposta) throws ArqException{
		exibirBtnVoltar = true;
		return visualizar(proposta, false);
	}

	/**
	 * Responsável por visualizar uma proposta
	 * 
	 * @param proposta
	 * @throws Exception 
	 */
	public String visualizarProposta(PropostaPrograma proposta) throws ArqException{
		exibirBtnVoltar = true;
		return visualizar(proposta, false);
	}

	/**
	 * Responsável por visualizar uma proposta
	 * 
	 * @param proposta
	 * @throws Exception 
	 */
	public String visualizarPorReconsideracao(PropostaPrograma proposta) throws ArqException{
		exibirBtnVoltar = false;
		return visualizar(proposta, false);
	}

	/**
	 * Responsável por visualizar uma proposta
	 * 
	 * @param proposta
	 * @throws Exception 
	 */
	public String visualizar(PropostaPrograma proposta,boolean publica) throws ArqException{
		obj = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(proposta.getId());
		obj.getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).
				findByIes(obj.getIntituicaoEnsino().getInstituicao().getId()));

		recuperarDadosProposta(obj);

		visibilidades = getGenericDao().findByField(VisibilidadeTipoSituacaoProposta.class, "calendario.id", obj.getCalendario().getId());

		if(publica)
			return redirect(VISUALIZAR_PUBLIC);

		return redirect(VISUALIZAR);
	}

	/**
	 * Responsável por visualizar um comprovante
	 * @param proposta
	 * @param publica
	 * @return
	 * @throws ArqException
	 */
	public String visualizarComprovante(PropostaPrograma proposta,boolean publica) throws ArqException{
		obj = getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(proposta.getId());
		obj.getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).
				findByIes(obj.getIntituicaoEnsino().getInstituicao().getId()));

		recuperarDadosProposta(obj);

		visibilidades = getGenericDao().findByField(VisibilidadeTipoSituacaoProposta.class, "calendario.id", obj.getCalendario().getId());

		return redirect(VISUALIZAR_COMPROVANTE);
	}

	/**
	 * Responsável por visualizar uma proposta sem exibir o botão voltar na página
	 * 
	 * @param proposta
	 * @return
	 * @throws ArqException
	 */
	public String visualizarSemBotaoVoltar(PropostaPrograma proposta) throws ArqException{
		exibirBtnVoltar = false;
		return visualizar(proposta, false);
	}

	/**
	 * Método responsável pela visualização de relatório
	 * 
	 * @param publica
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorioView(boolean publica) throws Exception{
		return gerarRelatorio(obj, publica);
	}

	/**
	 * Método responsável pela geração de relatório
	 * 
	 * @param proposta
	 * @param publica
	 * @return
	 * @throws Exception
	 */
	public String gerarRelatorio(PropostaPrograma proposta,boolean publica) throws Exception{
		comprovante = false;
		if(result != null){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}

		arquivo = null;
		erroRelatorio = false;

		if (publica || (ValidatorUtil.isNotEmpty(getModuloObjAtual()) && getModuloObjAtual().isPortalProReitor()))
			result = gerador.gerarRelatorioProponenteProReitor(proposta);
		else
			result = gerador.gerarRelatorio(proposta);

		obj = proposta;

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");
		if(publica)
			return redirect(REL_PUBLIC);

		return redirect(REL);
	}

	public String gerarComprovante(PropostaPrograma proposta,boolean publica) throws DAOException, NegocioException {
		comprovante=true;
		if(result != null){
			addMensagemErro("Existe outro comprovante sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}
		arquivo = null;
		erroRelatorio = false;

		Reconsideracao reconsideracao = getDao(ReconsideracaoDao.class).findReconsideracao(proposta);
		List<ReconsideracaoDocumento> arquivosAssociados = getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", reconsideracao.getId());
		try {
			recuperarArquivos(arquivosAssociados);
		} catch (ServicoDocumentosException e) {
			throw new NegocioException(e.getMessage());
		}
		reconsideracao.setDocumentos(arquivosAssociados);
		proposta.setReconsideracao(reconsideracao);

		result = gerador.gerarComprovante(proposta);

		obj = proposta;

		addMensagemAviso("O comprovante solicitado está sendo gerado, por favor aguarde.");

		if(publica)
			return redirect(REL_PUBLIC);

		return redirect(REL);
	}


	private void recuperarArquivos(List<ReconsideracaoDocumento> arquivosAssociados) throws ServicoDocumentosException {
		for(ReconsideracaoDocumento d : arquivosAssociados){
			d.setArquivo(arquivoMBean.getArquivo(d.getIdDocumento()));
		}
	}

	/**
	 * Método responsável pelo download de arquivo
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out = getCurrentResponse().getOutputStream();

		byte[] buf = new byte[819200];

		try(InputStream is = new FileInputStream(arquivo)) {

			int c = 0;

			while ((c = is.read(buf, 0, buf.length)) > 0) {
				out.write(buf, 0, c);
				out.flush();
			}
		}

		String nome = "proposta";

		if (obj != null)
			nome = nome +"_"+ obj.getNumero()+"_"+obj.getAno();

		if(isComprovante())
			nome = "comprovante";

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".pdf\""); 

		getFacesContext().responseComplete();

		return null;
	}

	/**
	 * Realiza o download
	 * @throws Exception 
	 */
	public void downloadAnexoProposta() throws Exception{

		long idArquivo = dao.findIdDocumentoAnaliseByProposta(obj.getId());

		if (idArquivo > 0){
			arquivoMBean.recuperaArquivo(idArquivo);
		} else
			addMensagemErro("Não existe arquivo anexado.");

	}

	/**
	 * Verificar a existencia de arquivo para o download
	 * @throws Exception 
	 */
	public String verificarExistenciaPropostaLabel() throws Exception{
		long idArquivo = dao.findIdDocumentoAnaliseByProposta(obj.getId());
		if (idArquivo > 0){
			anexoArquivo=true;
			return "Para fazer o download do arquivo da análise técnica,";
		}else{
			anexoArquivo=false;
			return "Não existe um arquivo de análise anexado a essa proposta.";
		}
	}



	/**
	 * Indica a realização do relatório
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
				erroRelatorio = true;
				result = null;
				throw new Exception(e);
			}

			erroRelatorio = false;
			result = null;
			return true;
		}else{
			return false;
		}
	}

	/**
	 * Método responsável em retomar os dados de proposta de programa
	 * 
	 * @param proposta
	 * @throws DAOException
	 */
	public void recuperarDadosProposta(PropostaPrograma proposta) throws DAOException{

		proposta = dao.findProjetadoByPrimaryKey(proposta.getId());

		proposta.inicializaListas();
		associacoes = new ArrayList<PropostaInstituicaoEnsino>();
		/* Carrega os dados dos cursos. */
		proposta.setPropostasCurso(dao.findPropostasCurso(proposta.getId()));
		for(PropostaCurso curso : proposta.getPropostasCurso()){
			curso.setTipo(new TipoHistoricoCurso(curso.getTipoHistorico()));
			if(curso.getTipo().isDesmembramentoCurso() || curso.getTipo().isFusaoCurso())
				curso.setAssociacoesCurso(getGenericDao().findByField(AssociacaoCurso.class, "propostaCurso.id", curso.getId()));
		}


		/* Carrega os dados das instituições de ensino. */
		proposta.setInstituicoes(getGenericDao().findByField(PropostaInstituicaoEnsino.class, "proposta.id", proposta.getId()));
		for(PropostaInstituicaoEnsino p : proposta.getInstituicoes()){
			if(p.isPrincipal()){

				proposta.setIntituicaoEnsino(p);

				proposta.getIntituicaoEnsino().setProReitor(getDao(ProReitorDao.class).
						findByIes(proposta.getIntituicaoEnsino().getInstituicao().getId()));

				proposta.getIntituicaoEnsino().setEndereco(getDao(EnderecoFisicoDao.class).
						findEnderecoFisicoPrincipalByPessoa(proposta.getIntituicaoEnsino().getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));

				proposta.getIntituicaoEnsino().setEmail(getDao(CorreioEletronicoDao.class).
						findProjetadoByPessoaFinalidade(proposta.getIntituicaoEnsino().getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
				p.setEndereco(proposta.getIntituicaoEnsino().getEndereco());
				associacoes.add(p);
				//break;
			}else{
				p.setEndereco(getDao(EnderecoFisicoDao.class).
						findEnderecoFisicoPrincipalByPessoa(p.getInstituicao().getId(), TipoFinalidadeEndereco.CONTATO));
				associacoes.add(p);
			}

		}

		/* verifica se existe associacao */
		if(ValidatorUtil.isNotEmpty(proposta.getInstituicoes())){
			associacao = proposta.getInstituicoes().size() > 1;
		}else{
			associacao = false;
		}

		caracterizacao = getGenericDao().findUniqueByField(PropostaCaracterizacao.class, "proposta.id", proposta.getId());

		contextualizacao = getGenericDao().findUniqueByField(PropostaContextualizacao.class, "proposta.id", proposta.getId());

		/* Carrega os dados das áreas de concentração. */
		proposta.setAreas(getGenericDao().findByField(PropostaAreaConcentracao.class, "propostaPrograma.id", proposta.getId()));

		/* Carrega os dados das linhas de pesquisas. */
		proposta.setLinhas(getGenericDao().findByField(PropostaLinhaPesquisa.class, "propostaPrograma.id", proposta.getId()));

		/* Carrega os dados das disciplinas. */
		proposta.setDisciplinas(getDao(PropostaDisciplinaDao.class).findByProposta(proposta.getId()));

		/* Carrega os dados dos docentes. */
		proposta.setDocentes(getDao(PropostaDocenteDao.class).findDocentesByPropostaPrograma(proposta.getId()));
		recuperaDadosPessoaisDocentes(proposta);

		/* Carrega os dados dos projetos de pesquisa. */
		proposta.setProjetos(getDao(PropostaProjetoPesquisaDao.class).findByProposta(proposta.getId()));

		/* Carrega os dados dos polos EAD. */
		proposta.setPolos(getDao(PropostaPoloDao.class).findByProposta(proposta));

		/* Carrega os dados dos vínculos entre os docentes e disciplinas. */
		proposta.setDocentesDisciplinas(getGenericDao().findByField(PropostaDocenteDisciplina.class, "propostaDocente.propostaPrograma.id", proposta.getId()));

		/* Carrega os dados das produções intelectuais. */
		proposta.setProducoes(getDao(PropostaProducaoDao.class).findProducoesProjetadoByProposta(proposta.getId()));

		/* Carrega o Calendário que a Proposta está vinculada */
		proposta.setCalendario(getDao(CalendarioEventoDao.class).findCalendarioByCalendario(proposta.getCalendario().getId()));

		carregarDocumentos(proposta);

		proposta.setHistorico(getGenericDao().findByField(PropostaSituacao.class, "proposta.id", proposta.getId(), "dataCadastro", "DESC"));

		proposta.setConteudoMetadados(getGenericDao().findByField(PropostaConteudoMetadado.class, "proposta.id", proposta.getId(), "conteudo.detalhe.nrOrdemApresentacao", "ASC"));

		metadadosProposta = new HashMap<MetadadosPrograma, List<PropostaConteudoMetadado>>();

		List<MetadadosPrograma> meta = new ArrayList<MetadadosPrograma>();

		FormularioMetadadoPrograma formulario = getDao(FormularioMetadadoProgramaDao.class).findProjetadoCursosNovos();
		if(formulario != null && formulario.getMetadados() != null)
			meta = formulario.getMetadados();

		for (MetadadosPrograma m : meta){

			List<PropostaConteudoMetadado> conteudo = getDao(PropostaConteudoMetadadoDao.class).findByPropostaMetadado(proposta.getId(), m.getId());
			if (conteudo != null && !conteudo.isEmpty()){
				if (!metadadosProposta.containsKey(m))
					metadadosProposta.put(m, new ArrayList<PropostaConteudoMetadado>());
				metadadosProposta.get(m).addAll(conteudo);
			}

		}

		obj = proposta;

		Reconsideracao rec = getDao(ReconsideracaoDao.class).findReconsideracao(proposta);
		if (ValidatorUtil.isNotEmpty(rec)){
			rec.setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", rec.getId()));
			obj.setReconsideracao(rec);
		}

	}

	/**
	 * Carrega os documentos associados à proposta
	 * 
	 * @param proposta
	 * @throws DAOException
	 */
	private void carregarDocumentos(PropostaPrograma proposta) throws DAOException {
		/* Carrega os documentos associados à proposta. */
		proposta.setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", proposta.getId()));
	}

	/**
	 * Método responsável em recuperar os questiso da proposta
	 * 
	 * @param metadado
	 */
	public void recuperarMetadadoView(MetadadosPrograma metadado){
		ListaMetadadosProposta = metadadosProposta.get(metadado);
	}

	/**
	 * Responsável por recuperar alguns dados pessoais dos docentes
	 * 
	 * @param proposta 
	 * @return
	 */
	private void recuperaDadosPessoaisDocentes(PropostaPrograma proposta){
		if(!ValidatorUtil.isEmpty(proposta.getDocentes())){
			List<Long> idsPessoa = new ArrayList<Long>();
			List<Long> idsDocente = new ArrayList<Long>();

			for(PropostaDocente d : proposta.getDocentes()){
				idsPessoa.add(d.getPessoa().getId());
				idsDocente.add(d.getId());
				d.setPropostaPrograma(proposta);
			}

			Map<Long, List<PropostaQuantProducaoDocente>> mapaPropostaQuant =  getDao(PropostaQuantProducaoDocenteDao.class).findMapaAllByDocente(idsDocente);
			Map<Long, TituloPessoaFisicaPre> mapaTitulo = getDao(TituloPessoaFisicaPreDao.class).findMapaTituloMaisRecenteByPessoa(idsPessoa);
			Map<Long, CorreioEletronicoPre> mapaEmail = getDao(CorreioEletronicoPreDao.class).findMapaCorreioEletronicoByPessoa(idsPessoa);

			for(PropostaDocente d : proposta.getDocentes()){
				d.getPessoa().setTituloPessoaFisica(mapaTitulo.get(d.getPessoa().getId()));
				d.getPessoa().setCorreioEletronico(mapaEmail.get(d.getPessoa().getId()));
				d.setProducoesComplementares(mapaPropostaQuant.get(d.getId()));
			}

			Map<Long, IdentificadorRegistradoPre> identificadores = getDao(IdentificadorRegistradoPreDao.class).findUltimoIdentificadorByPessoas(idsPessoa);
			Map<Long, List<NomeAbntPre>> abreviaturas = getDao(NomeAbntPreDao.class).findAbreviaturasByPessoas(idsPessoa);

			for(PropostaDocente d : proposta.getDocentes()){
				d.getPessoa().setIdentificador(identificadores.get(d.getPessoa().getId()));
				d.getPessoa().setNomesAbreviados(abreviaturas.get(d.getPessoa().getId()));
			}
		}
	}

	/**
	 * Responsável por iniciar a homologação de uma proposta
	 * 
	 * @param proposta
	 * @throws Exception 
	 */
	public String homologar(PropostaPrograma proposta) throws Exception{
		consultador.recuperarDadosProposta();
		return consultador.finalizarConsulta();
	}

	/**
	 * Busca por erros nos filtros da listagem e os retorna caso exista.
	 * @return
	 */
	private ListaMensagens findErrosFiltrosConsultar(){
		ListaMensagens linhaErro = new ListaMensagens();

		if(checkNumeroAno) {
			if(ValidatorUtil.isEmpty(numero) && ValidatorUtil.isEmpty(ano)){
				linhaErro.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número ou Ano");
			}
		}

		if(checkIes){
			if (!utilizarAddIes){
				ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", linhaErro);
			} else {
				ValidatorUtil.validateRequiredFiltroBuscaAdd(iesAdicionadas, "Instituição de Ensino", linhaErro);
			}
		}

		if(checkPrograma){
			ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", linhaErro);
		}

		if(checkModalidade){
			ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", linhaErro);
		}

		if(checkModalidadeEnsino){
			ValidatorUtil.validateRequiredFiltroBusca(modalidadeEnsino, "Modalidade de Ensino", linhaErro);
		}

		if(checkCalendario){
			if (!utilizarAddCalendario){
				ValidatorUtil.validateRequiredFiltroBusca(calendario.getId(), "Calendário", linhaErro);
			} else {
				ValidatorUtil.validateRequiredFiltroBuscaAdd(calendarioAdicionados, "Calendário", linhaErro);
			}
		}

		if(checkSituacao){
			if (!utilizarAddSituacao) {
				ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", linhaErro);
			} else {
				ValidatorUtil.validateRequiredFiltroBuscaAdd(situacoesAdicionadas, "Situação", linhaErro);
			}
		}

		if(exibeFiltroAreaAvaliacao && checkAreaAvaliacao){
			if (!utilizarAddArea){
				ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", linhaErro);
			} else {
				ValidatorUtil.validateRequiredFiltroBuscaAdd(areaAdicionadas, "Área de Avaliação", linhaErro);
			}
		}

		if(checkPeriodo){
			if(ValidatorUtil.validateCampoDate(dataInicial, "Data Inicial", linhaErro) && ValidatorUtil.validateCampoDate(dataFinal, "Data Final", linhaErro)){
				ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período da Solicitação", linhaErro);
				ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período da Solicitação", linhaErro);
			}
		}

		if (exibeFiltroAreaAvaliacaoSubmissao && checkAreaSubmissao){
			ValidatorUtil.validateRequired(areaAvaliacaoSubmissao, "Área de Avaliação da Submissão", linhaErro);
		}

		if (checkStatusAdmissibilidade)
			ValidatorUtil.validateRequired(statusAdmissibilidade, "Status da Admissibilidade", linhaErro);

		addMensagens(linhaErro);

		return linhaErro;
	}

	/**
	 * Responsável por consultar as propostas
	 * 
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{

		erros = findErrosFiltrosConsultar();

		if(!erros.isEmpty()){
			return CONSULTA;
		}

		setParametrosParaConsultarBanco();

		if(tipoExibicaoRelatorio.equals("xls")){
			return gerarXLS(consultaGeralProposta);
		}

		carregarDadosListagem();

		qteTotalPropostas = 0;
		if(mapaPropostas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else{
			if (paginarConsulta)
				qteTotalPropostas = getPaginacao().getTotalRegistros();
			else {
				for (List<PropostaPrograma>  listas : mapaPropostas.values()){
					qteTotalPropostas += listas.size();
				}
			}
		}

		return redirect(CONSULTA);
	}

	/**
	 * Realiza os set nas variáveis usadas no carregar listagem
	 */
	private void setParametrosParaConsultarBanco() {
		arquivo = null;
		result = null;
		listaIes = new ArrayList<Long>();
		numSol = null;
		anoSol = null;
		nomePrograma = null;
		idModalidade = null;
		idModalidadeEnsino = null;
		idEtapaAvaliacao = null;
		idCalendario = new ArrayList<Long>();
		idAreaAvaliacao = new ArrayList<Long>();
		idSituacao = new ArrayList<Long>();
		periodoInicial = null;
		periodoFinal = null;
		idAreaSubmissaoConsulta = 0;
		idStatusAdmissibilidadeConsulta = 0;


		if (paginarConsulta){
			setPaginacao(new PaginacaoListagem(1));
			setPaginaListagem(CONSULTA);
		}

		if(ValidatorUtil.isNotEmpty(getUsuarioLogado()) && getModuloObjAtual().isPortalProReitor()){
			encaminhadaProReitoria = true;
		}

		if(checkNumeroAno) {
			numSol = ValidatorUtil.isNotEmpty(numero) ? numero : null;
			anoSol = ValidatorUtil.isNotEmpty(ano) ? ano.longValue() : null;
		}

		if(checkIes){
			if (!utilizarAddIes){
				listaIes.add(ies.getId());
			} else {
				listaIes.addAll(SucupiraUtil.getIdsObjetos(iesAdicionadas));
			}
		} else if (ValidatorUtil.isNotEmpty(instituicoesEnsino)){
			listaIes.addAll(SucupiraUtil.getIdsObjetos(instituicoesEnsino));
		}

		if(checkPrograma){
			nomePrograma = programa;
		}

		if(checkModalidade){
			idModalidade = modalidade.getId();
		}

		if(checkModalidadeEnsino){
			idModalidadeEnsino = modalidadeEnsino.getId();
		}

		if(checkCalendario){
			if (!utilizarAddCalendario){
				idCalendario.add(calendario.getId());
			} else {
				idCalendario.addAll(SucupiraUtil.getIdsObjetos(calendarioAdicionados));
			}
		}

		if(checkSituacao){
			if (!utilizarAddSituacao) {
				idSituacao.add(situacao.getId());
			} else {
				idSituacao.addAll(SucupiraUtil.getIdsObjetos(situacoesAdicionadas));
			}
		} else if (ValidatorUtil.isNotEmpty(tiposSituacoes)){ 
			idSituacao.addAll(SucupiraUtil.getIdsObjetos(tiposSituacoes));
		}

		if(exibeFiltroAreaAvaliacao && checkAreaAvaliacao){
			if (!utilizarAddArea){
				idAreaAvaliacao.add(areaAvaliacao.getId());
			} else {
				idAreaAvaliacao.addAll(SucupiraUtil.getIdsObjetos(areaAdicionadas));
			}
		} else if (ValidatorUtil.isNotEmpty(areas)){
			idAreaAvaliacao.addAll(SucupiraUtil.getIdsObjetos(areas));
		}

		if(checkPeriodo){
			periodoInicial = dataInicial;
			periodoFinal = dataFinal;
		}

		if(exibeFiltroAreaAvaliacaoSubmissao && checkAreaSubmissao){
			idAreaSubmissaoConsulta = areaAvaliacaoSubmissao.getId();
		}

		if(exibirEtapaAvaliacao && checkEtapaAvaliacao){
			idEtapaAvaliacao = etapa.getId();
		}

		if (checkStatusAdmissibilidade)
			idStatusAdmissibilidadeConsulta = statusAdmissibilidade;

		if(checkStatusJuridico)
			idStatusJuridico = statusJuridico;

	}

	/**
	 * Método que recupera as propostas
	 */
	@Override
	public void carregarDadosListagem() {

		PaginacaoListagem paginacaoUsada = null;
		if(paginarConsulta){
			paginacaoUsada = getPaginacao();
		}

		if((getUsuarioLogado().coordenadorArea() && getModuloObjAtual().isPortalCoordenadorArea())){
			encaminhadaCapes = true;
		}

		mapaPropostas = dao.findGeral(numSol, anoSol, listaIes, nomePrograma, idModalidade, idModalidadeEnsino, idEtapaAvaliacao, idCalendario,
				limitarSituacoesProposta, idSituacao,
				idAreaAvaliacao, idAreaSubmissaoConsulta, periodoInicial, periodoFinal, encaminhadaCapes, encaminhadaProReitoria,
				somentePropostaComAcessoPermitido, idTipoEtapaAcesso, idTipoAcesso, idsEventosAcesso, idStatusAdmissibilidadeConsulta,
				idStatusJuridico,
				paginacaoUsada);

		listaInstituicao = new ArrayList<InstituicaoEnsino>(mapaPropostas.keySet());

		List<Long> idsProp = new ArrayList<Long>();

		for (List<PropostaPrograma> propostas : mapaPropostas.values()){
			for(PropostaPrograma p : propostas){
				idsProp.add(p.getId());
			}
		}

		if (idsProp != null && !idsProp.isEmpty()){
			mapaDadosFichaComissao = getDao(FichaAvaliacaoPropostaDao.class).findNotaAprovacaoByPropostas(idsProp,TipoEtapa.AVALIACAO,TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS,null);

			mapaDiligenciaProposta = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByPropostasTipoEtapa(idsProp, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE);
			mapaMudancaAreaComissao = getDao(MudancaAreaPropostaDao.class).findMudancaAreaByPropostas(idsProp, TipoEtapa.AVALIACAO, SubtipoEtapa.ANALISE, TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);

			mapaDiligenciaComissao = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByPropostasTipoEtapa(idsProp, TipoEtapa.HOMOLOGACAO_CTC, SubtipoEtapa.ANALISE);
			mapaDadosFichaCTC = getDao(FichaAvaliacaoPropostaDao.class).findNotaAprovacaoCtcByPropostas(idsProp,TipoEtapa.AVALIACAO,TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS,null);

			mapaReconsideracao = getDao(ReconsideracaoDao.class).findReconsideracaoByPropostas(idsProp);

			Map<Long, List<PropostaCurso>> mapaCursos = getDao(PropostaCursoDao.class).findPropostaCursoByProposta(idsProp);

			for(InstituicaoEnsino keyIes : mapaPropostas.keySet()){
				for(PropostaPrograma keyPro : mapaPropostas.get(keyIes)){

					String nivel = "";
					String nomeCurso = "";
					if(mapaCursos.containsKey(keyPro.getId())){
						for (PropostaCurso curso : mapaCursos.get(keyPro.getId())){

							if (ValidatorUtil.isNotEmpty(curso.getNomeCurso())){
								if (nomeCurso.equals(""))
									nomeCurso = curso.getNomeCurso();
								else
									nomeCurso += "/" + curso.getNomeCurso();
							}

							String temp = "";

							if (ValidatorUtil.isNotEmpty(curso.getGrauAcademico().getIdentificadorLetra())){
								if (curso.getGrauAcademico().getIdentificadorLetra() != null)
									temp = GrauAcademico.getSigla(curso.getGrauAcademico().getId());
								if (!nivel.equals("")){
									if(nivel.equals("DO") || nivel.equals("DR"))
										nivel = temp+"/"+nivel;
									else
										nivel = nivel+"/"+temp;
								}else
									nivel = temp;
							}

						}
					}

					keyPro.setNivel(nivel);

				}
			}
		}

	}

	/**
	 * Responsável por validar e adicionar a situação selecionada a lista utilizada na consulta
	 * 
	 * @param e
	 * @throws DAOException
	 */
	public void addSituacao(AjaxBehaviorEvent e) throws DAOException{

		if(ValidatorUtil.isEmpty(situacao)){
			addMensagemErroAjax("Selecione uma Situação para Adicioná-la.", e.getComponent().getClientId());
			return;
		}

		if(situacoesAdicionadas.contains(situacao)){
			addMensagemErroAjax("Esta Situação já foi adicionada.", e.getComponent().getClientId());
			return;
		} else {
			situacoesAdicionadas.add(getGenericDao().findByPrimaryKey(situacao));
			situacao = new TipoSituacaoProposta();
			checkSituacao = true;
		} 
	}

	/**
	 * Respondavel por remover a situação da lista da consulta
	 * 
	 * @param tipo
	 * @throws Exception
	 */
	public void removerSituacao(TipoSituacaoProposta tipo) throws Exception{

		if (situacoesAdicionadas.contains(tipo)){
			situacoesAdicionadas.remove(tipo);
		}
	}

	/**
	 * Responsável por validar e adicionar a instituição de ensino selecionada a lista utilizada na consulta
	 * 
	 * @param e
	 */
	public void addIes(AjaxBehaviorEvent e){

		if(ValidatorUtil.isEmpty(ies)){
			addMensagemErroAjax("Selecione uma Instituição de Ensino para Adicioná-la.", e.getComponent().getClientId());
			return;
		}

		if(iesAdicionadas.contains(ies)){
			addMensagemErroAjax("Esta Instituição de Ensino já foi adicionada.", e.getComponent().getClientId());
			return;
		} else {
			iesAdicionadas.add(ies);
			ies = new InstituicaoEnsino();
			checkIes = true;
		} 
	}

	/**
	 * Respondavel por remover instituição de ensino da lista da consulta
	 * 
	 * @param instituicao
	 */
	public void removerIes(InstituicaoEnsino instituicao){

		if (iesAdicionadas.contains(instituicao)){
			iesAdicionadas.remove(instituicao);
		}

	}

	/**
	 * Responsável por validar e adicionar o calendário selecionado a lista utilizada na consulta
	 * 
	 * @param e
	 */
	public void addCalendario(AjaxBehaviorEvent e){

		if(ValidatorUtil.isEmpty(calendario)){
			addMensagemErroAjax("Selecione um Calendário para Adicioná-lo.", e.getComponent().getClientId());
			return;
		}

		if(calendarioAdicionados.contains(calendario)){
			addMensagemErroAjax("Este calendário já foi adicionado.", e.getComponent().getClientId());
			return;
		} else {
			calendarioAdicionados.add(getDao(CalendarioCursosNovosDao.class).findByCalendario(calendario.getId()));
			calendario = new CalendarioCursosNovos();
			checkCalendario = true;
		} 
	}

	/**
	 * Respondavel por remover o calendário da lista da consulta
	 * 
	 * @param cal
	 */
	public void removerCalendario(CalendarioCursosNovos cal){

		if (calendarioAdicionados.contains(cal)){
			calendarioAdicionados.remove(cal);
		}

	}

	/**
	 * Responsável por validar e adicionar a área de avaliação a lista utilizada na consulta
	 * 
	 * @param e
	 */
	public void addArea(AjaxBehaviorEvent e){

		if(ValidatorUtil.isEmpty(areaAvaliacao)){
			addMensagemErroAjax("Selecione uma Área de Avaliação para Adicioná-la.", e.getComponent().getClientId());
			return;
		}

		if(calendarioAdicionados.contains(areaAvaliacao)){
			addMensagemErroAjax("Esta área de avaliação já foi adicionada.", e.getComponent().getClientId());
			return;
		} else {
			areaAdicionadas.add(getDao(AreaAvaliacaoDao.class).findProjetadoById(areaAvaliacao.getId()));
			areaAvaliacao = new AreaAvaliacao();
			checkAreaAvaliacao = true;
		} 
	}

	/**
	 * Respondavel por remover a área de avaliação da lista da consulta
	 * 
	 * @param area
	 */
	public void removerArea(AreaAvaliacao area){

		if (areaAdicionadas.contains(area)){
			areaAdicionadas.remove(area);
		}

	}

	/**
	 * Método responsável pela nota de reconsideração do mestrado
	 * @param idProposta
	 * @param nivel 
	 * @return
	 * */
	public Pair<String, String> getNotaReconsideracaoMestrado(Long idProposta, String nivel){
		Pair<String,String> notaMestre = new Pair<String,String>("-","-");
		if((nivel.contains("ME") || nivel.contains("MP")) && mapaReconsideracao.containsKey(idProposta)){
			String nota = String.valueOf(mapaReconsideracao.get(idProposta).getNotaMestrado());
			String apr = mapaReconsideracao.get(idProposta).isAprovadaMestrado() ? "Aprovado" : "Não Aprovado";

			notaMestre = new Pair<String, String>(apr, nota.equals("0") ? "-" : nota);
		}

		return notaMestre;
	}

	/**
	 * Método responsável pelas as notas de reconsideração de mestrado e doutorado do CTC
	 * @param idProposta
	 * @param nivel 
	 * @return
	 * */
	public Pair<String,String> getNotaReconsideracaoCTC(Long idProposta, String nivel){
		Pair<String,String> notaCTC = new Pair<String,String>("-","-");
		if(mapaReconsideracao.containsKey(idProposta)){
			String mestre = (nivel.contains("ME") || nivel.contains("MP")) ? String.valueOf(mapaReconsideracao.get(idProposta).getNotaMestradoCtc()) : "-";
			String dor = (nivel.contains("DO") || nivel.contains("DP")) ? String.valueOf(mapaReconsideracao.get(idProposta).getNotaDoutoradoCtc()) : "-";
			notaCTC = new Pair<String,String>(mestre,dor);
		}
		return notaCTC;
	}

	/**
	 * Método responsável pelas as notas de reconsideração de doutorado do CTC
	 * @param idProposta
	 * @return
	 * */
	public Pair<String,String> getNotaReconsideracaoDoutoradoCTC(Long idProposta, String nivel){
		Pair<String,String> notaDrCTC = new Pair<String,String>("-","-");
		if((nivel.contains("DO") || nivel.contains("DP")) && mapaReconsideracao.containsKey(idProposta)){
			String nota = String.valueOf(mapaReconsideracao.get(idProposta).getNotaDoutoradoCtc());
			String apr = String.valueOf(mapaReconsideracao.get(idProposta).isAprovadaDoutoradoCtc() ? "Aprovado" : "Não Aprovado");
			notaDrCTC = new Pair<String,String>(apr,nota);
		}
		return notaDrCTC;
	}

	/**
	 * Método responsável pelas as notas de reconsideração de mestrado do CTC
	 * @param idProposta
	 * @return
	 * */
	public Pair<String,String> getNotaReconsideracaoMestradoCTC(Long idProposta, String nivel){
		Pair<String,String> notaMestreCTC = new Pair<String,String>("-","-");
		if((nivel.contains("ME") || nivel.contains("MP")) && mapaReconsideracao.containsKey(idProposta)){
			String nota = String.valueOf(mapaReconsideracao.get(idProposta).getNotaMestradoCtc());
			String apr = String.valueOf(mapaReconsideracao.get(idProposta).isAprovadaMestradoCtc() ? "Aprovado" : "Não Aprovado");
			notaMestreCTC = new Pair<String,String>(apr,nota);
		}
		return notaMestreCTC;
	}

	/**
	 * Método responsável pela nota de reconsideração do doutorado
	 * @param idProposta
	 * @param nivel 
	 * @return
	 * */

	public Pair<String,String> getNotaReconsideracaoDoutorado(Long idProposta, String nivel){
		Pair<String,String> notaDr = new Pair<String,String>("-","-"); 
		if((nivel.contains("DO") || nivel.contains("DP")) && mapaReconsideracao.containsKey(idProposta)){
			String nota = String.valueOf(mapaReconsideracao.get(idProposta).getNotaDoutorado());
			String apr = String.valueOf(mapaReconsideracao.get(idProposta).isAprovadaDoutorado() ? "Aprovado" : "Não Aprovado");
			notaDr = new Pair<String,String>(apr,nota.equals("0") ? "-" : nota);
		}
		return notaDr;
	}

	/**
	 * Método responsável pela nota de recurso do mestrado
	 * @param idProposta
	 * @return
	 * */

	public String getNotaRecursoMestrado(Long idProposta){
		String notaDr = new String("-");
		if(mapaRecursos.containsKey(idProposta)){
			notaDr = String.valueOf(mapaRecursos.get(idProposta).getNotaMestradoRecurso());
		}
		return notaDr;
	}

	/**
	 * Método responsável pela nota de recurso do doutorado
	 * @param idProposta
	 * @return
	 */
	public String getNotaRecursoDoutorado(Long idProposta){
		String notaDr = new String("-"); 
		if(mapaRecursos.containsKey(idProposta)){
			notaDr = String.valueOf(mapaRecursos.get(idProposta).getNotaDoutoradoRecurso());
		}
		return notaDr;
	}

	/**
	 * Método responsável pela nota de aprovação de ficha de comissão relacionada ao mestrado
	 * 
	 * @param idProposta
	 * @param nivel 
	 * @return
	 */
	public Pair<String, String> getNotaAprovacaoFichaComissaoMestrado(Long idProposta, String nivel){
		Pair<String,String> notaApr = new Pair<String, String>("-", "-");

		if ((nivel.contains("ME") || nivel.contains("MP")) && mapaDadosFichaComissao.containsKey(idProposta)){
			if (ValidatorUtil.isNotEmpty(mapaDadosFichaComissao.get(idProposta).getPreenchimentoFicha())){
				String nota = String.valueOf(mapaDadosFichaComissao.get(idProposta).getPreenchimentoFicha().getNota());
				String apr = mapaDadosFichaComissao.get(idProposta).getPreenchimentoFicha().isAprovada() ? "Aprovado" : "Não Aprovado";

				notaApr = new Pair<String, String>(nota.equals("0") ? "-" : nota, apr);
			}
		}

		return notaApr;
	}



	/**
	 * Método responsável pela nota de aprovação de ficha de comissão relacionada ao doutorado
	 * 
	 * @param idProposta
	 * @param nivel 
	 * @return
	 */
	public Pair<String, String> getNotaAprovacaoFichaComissaoDoutorado(Long idProposta, String nivel){
		Pair<String,String> notaApr = new Pair<String, String>("-", "-");

		if ((nivel.contains("DO") || nivel.contains("DP")) && mapaDadosFichaComissao.containsKey(idProposta)){
			if (ValidatorUtil.isNotEmpty(mapaDadosFichaComissao.get(idProposta).getPreenchimentoFicha())){
				String nota = String.valueOf(mapaDadosFichaComissao.get(idProposta).getPreenchimentoFicha().getNotaDoutorado());
				String apr = mapaDadosFichaComissao.get(idProposta).getPreenchimentoFicha().isAprovadaDoutorado() ? "Aprovado" : "Não Aprovado";

				notaApr = new Pair<String, String>(nota.equals("0") ? "-" : nota, apr);
			}
		}

		return notaApr;
	}

	/**
	 * Método responsável pelas subDiligencias
	 * 
	 * @param idProposta
	 * @return
	 */
	public String getSubTipoDiligenciaComissao(Long idProposta){
		String subDilTipo = "";
		if(mapaDiligenciaComissao.containsKey(idProposta)){
			for (DiligenciaProposta dilProp : mapaDiligenciaComissao.get(idProposta)){
				if(!subDilTipo.equals(""))
					subDilTipo += " / ";

				String tipo = "";
				for(SubDiligencia subDil :  dilProp.getSubDiligencias()){
					if (tipo.equals(""))
						tipo = subDil.getTipoSubDiligencia().getNome();
					else
						tipo += ", "+subDil.getTipoSubDiligencia().getNome();
				}
				subDilTipo += tipo + " ("+dilProp.getDiligencia().getNumeroAno()+")";
			}

		}
		if(subDilTipo.equals(""))
			subDilTipo = "-";
		return subDilTipo;
	}

	public String getSubTipoDiligenciaReconsideracaoCTC(Long idProposta){
		String subDilTipo = "";
		if(mapaDiligenciaReconsideracaoCTC.containsKey(idProposta)){
			for (DiligenciaProposta dilProp : mapaDiligenciaReconsideracaoCTC.get(idProposta)){
				if(!subDilTipo.equals(""))
					subDilTipo += " / ";

				String tipo = "";
				for(SubDiligencia subDil :  dilProp.getSubDiligencias()){
					if (tipo.equals(""))
						tipo = subDil.getTipoSubDiligencia().getNome();
					else
						tipo += ", "+subDil.getTipoSubDiligencia().getNome();
				}
				subDilTipo += tipo + " ("+dilProp.getDiligencia().getNumeroAno()+")";
			}

		}
		if(subDilTipo.equals(""))
			subDilTipo = "-";
		return subDilTipo;
	}

	/**
	 * Método responsável pelas subDiligencias
	 * 
	 * @param idProposta
	 * @return
	 */
	public String getSubTipoDiligenciaProposta(Long idProposta){
		String subDilTipo = "";
		if(mapaDiligenciaProposta.containsKey(idProposta)){
			for (DiligenciaProposta dilProp : mapaDiligenciaProposta.get(idProposta)){
				if(!subDilTipo.equals(""))
					subDilTipo += " / ";

				String tipo = "";
				for(SubDiligencia subDil :  dilProp.getSubDiligencias()){
					if (tipo.equals(""))
						tipo = subDil.getTipoSubDiligencia().getNome();
					else
						tipo += ", "+subDil.getTipoSubDiligencia().getNome();
				}
				subDilTipo += tipo + " ("+dilProp.getDiligencia().getNumeroAno()+")";
			}

		}
		if(subDilTipo.equals(""))
			subDilTipo = "-";
		return subDilTipo;
	} 


	/**
	 * Método responsável pelas propostas de diligência
	 * 
	 * @param idProposta
	 * @param propostaSituacao 
	 * @return
	 */
	public String getDiligenciaProposta(Long idProposta, PropostaSituacao propostaSituacao){
		String existe = "-";

		if (mapaDiligenciaProposta.containsKey(idProposta)) {
			existe = "SIM";			
		} else if (mapaReconsideracao.containsKey(idProposta) || propostaSituacao.getTipo().getId() == 29
				|| propostaSituacao.getTipo().getId() == 35 || propostaSituacao.getTipo().getId() == 36) {
			existe = "NÃO";
		}

		return existe;

	}

	/**
	 * Método responsável pela mudança de área de comissão
	 * 
	 * @param idProposta
	 * @param propostaSituacao 
	 * @return
	 */
	public String getMudancaAreaComissao(Long idProposta, PropostaSituacao propostaSituacao){
		String existe = "-";

		if (mapaMudancaAreaComissao.containsKey(idProposta)) {
			existe = "SIM";
		} else if (mapaReconsideracao.containsKey(idProposta) || propostaSituacao.getTipo().getId() == 29
				|| propostaSituacao.getTipo().getId() == 35 || propostaSituacao.getTipo().getId() == 36) {
			existe = "NÃO";	
		}

		return existe;

	}

	/**
	 * Método responsável em recuperar a nota de aprovação de ficha de CTC referente 
	 * a Mestrado
	 * 
	 * @param idProposta
	 * @param nivel 
	 * @return
	 */
	public Pair<String, String> getNotaAprovacaoFichaCTCMestrado(Long idProposta, String nivel){
		Pair<String,String> notaApr = new Pair<String, String>("-", "-");

		if ((nivel.contains("ME") || nivel.contains("MP")) && mapaDadosFichaCTC.containsKey(idProposta)){
			if (ValidatorUtil.isNotEmpty(mapaDadosFichaCTC.get(idProposta).getPreenchimentoFicha())){
				String nota = String.valueOf(mapaDadosFichaCTC.get(idProposta).getPreenchimentoFicha().getNotaCtc());
				String apr = mapaDadosFichaCTC.get(idProposta).getPreenchimentoFicha().isAprovadaCtc() ? "Aprovado" : "Não Aprovado";

				notaApr = new Pair<String, String>(nota.equals("0") ? "-" : nota, apr);
			}
		}

		return notaApr;
	}

	/**
	 * Método responsável em recuperar a nota de aprovação de ficha de CTC referente
	 * a Doutorado
	 * 
	 * @param idProposta
	 * @param nivel 
	 * @return
	 */
	public Pair<String, String> getNotaAprovacaoFichaCTCDoutorado(Long idProposta, String nivel){
		Pair<String,String> notaApr = new Pair<String, String>("-", "-");

		if ((nivel.contains("DO") || nivel.contains("DP")) && mapaDadosFichaCTC.containsKey(idProposta)){
			if (ValidatorUtil.isNotEmpty(mapaDadosFichaCTC.get(idProposta).getPreenchimentoFicha())){
				String nota = String.valueOf(mapaDadosFichaCTC.get(idProposta).getPreenchimentoFicha().getNotaDoutoradoCtc());
				String apr = mapaDadosFichaCTC.get(idProposta).getPreenchimentoFicha().isAprovadaDoutoradoCtc() ? "Aprovado" : "Não Aprovado";

				notaApr = new Pair<String, String>(nota.equals("0") ? "-" : nota, apr);
			}
		}

		return notaApr;
	}

	/**
	 * Método responsável em recuperar a Diligência referente a comissão
	 * 
	 * @param idProposta
	 * @param propostaSituacao 
	 * @return
	 */
	public String getDiligenciaComissao(Long idProposta, PropostaSituacao propostaSituacao){
		String existe = "-";

		if (mapaDiligenciaComissao.containsKey(idProposta)) {
			existe = "SIM";
		} else if (mapaReconsideracao.containsKey(idProposta) || propostaSituacao.getTipo().getId() == 29
				|| propostaSituacao.getTipo().getId() == 35 || propostaSituacao.getTipo().getId() == 36) {
			existe = "NÃO";	
		}

		return existe;

	}

	public String getDiligenciaReconsideracaoCTC(Long idProposta){
		String existe = "NÃO";

		if (mapaDiligenciaReconsideracaoCTC.containsKey(idProposta))
			existe = "SIM";

		return existe;

	}

	/***
	 * Método responsável por recuperar a situação da diligencia Proposta
	 * 
	 * */
	public String getStatusDiligenciaProposta(Long idProposta){
		String status = "";
		if(mapaDiligenciaProposta.containsKey(idProposta)){
			for (DiligenciaProposta dilProp : mapaDiligenciaProposta.get(idProposta)){
				if (status.equals(""))
					status = dilProp.getDiligencia().getNomeStatus() + " ("+dilProp.getDiligencia().getNumeroAno()+")";
				else
					status += " / "+ dilProp.getDiligencia().getNomeStatus() + " ("+dilProp.getDiligencia().getNumeroAno()+")";
			}
		}

		if (status.equals(""))
			status = "-";

		return status;
	}


	/***
	 * Método responsável por recuperar a situação da diligencia a Comissão
	 * 
	 * */
	public String getStatusDiligenciaComissao(Long idProposta){
		String status = "";
		if(mapaDiligenciaComissao.containsKey(idProposta)){
			for (DiligenciaProposta dilProp : mapaDiligenciaComissao.get(idProposta)){
				if (status.equals(""))
					status = dilProp.getDiligencia().getNomeStatus() + " ("+dilProp.getDiligencia().getNumeroAno()+")";
				else
					status += " / "+ dilProp.getDiligencia().getNomeStatus() + " ("+dilProp.getDiligencia().getNumeroAno()+")";
			}
		}

		if (status.equals(""))
			status = "-";
		return status;
	}

	public String getStatusDiligenciaReconsideracaoCTC(Long idProposta){
		String status = "";
		if(mapaDiligenciaReconsideracaoCTC.containsKey(idProposta)){
			for (DiligenciaProposta dilProp : mapaDiligenciaReconsideracaoCTC.get(idProposta)){
				if (status.equals(""))
					status = dilProp.getDiligencia().getNomeStatus() + " ("+dilProp.getDiligencia().getNumeroAno()+")";
				else
					status += " / "+ dilProp.getDiligencia().getNomeStatus() + " ("+dilProp.getDiligencia().getNumeroAno()+")";
			}
		}

		if (status.equals(""))
			status = "-";
		return status;
	}

	/**
	 * Método responsável em recuperar a mudança de área de CTC
	 * 
	 * @param idProposta
	 * @param propostaSituacao 
	 * @return
	 */
	public String getMudancaAreaCTC(Long idProposta, PropostaSituacao propostaSituacao){
		String existe = "-";

		if (mapaMudancaAreaCTC.containsKey(idProposta)) {
			existe = "SIM";
		} else if (mapaReconsideracao.containsKey(idProposta) || propostaSituacao.getTipo().getId() == 29
				|| propostaSituacao.getTipo().getId() == 35 || propostaSituacao.getTipo().getId() == 36) {
			existe = "NÃO";	
		}

		return existe;
	}

	public String getMudancaAreaReconsideracao(Long idProposta){
		String existe = "NÃO";

		if (mapaMudancaAreaReconsideracao.containsKey(idProposta))
			existe = "SIM";

		return existe;
	}

	/**
	 * Método responsável em recuperar a mudança de área de CTC em reconsideração
	 * 
	 * @param idProposta
	 * @return
	 */
	public String getMudancaAreaReconsideracaoCTC(Long idProposta){
		String existe = "NÃO";

		if (mapaMudancaAreaReconsideracaoCTC.containsKey(idProposta))
			existe = "SIM";

		return existe;

	}

	private String gerarXLS(boolean consultaGeral) throws IOException, DAOException, ConfiguracaoAmbienteException, SQLException {
		List<String[]> linhas;
		if (!consultaGeral) {
			FiltroRelatorioGeralPropostaDTO filtro = criarFiltroDePesquisa();
			List<RegistroRelatorioGeralPropostaDTO> registros = getDao(RelatorioGeralPropostaDao.class).consultarRelatorioGeralDePropostas(filtro);
			linhas = gerarLinhasDeRelatorioGeralDePropostas(filtro, registros);
		} else {
			FiltroRelatorioGeralPropostaDTO filtro = criarFiltroDePesquisa();

			filtro.setAgrupadoresSelecionados(new ArrayList<AgrupadoresCamposRelatorioGeralPropostaEnum>());
			for (AgrupadorRelatorioGeralPropostaDTO agrupador : getAgrupadores()) {
				filtro.getAgrupadoresSelecionados().add(agrupador.getAgrupador());
			}

			List<RegistroRelatorioGeralPropostaDTO> registros = getDao(RelatorioGeralPropostaDao.class).consultarRelatorioGeralDePropostas(filtro);
			linhas = relatorioXlsConsultaGeral(registros);	
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	private List<String[]> gerarLinhasDeRelatorioGeralDePropostas(FiltroRelatorioGeralPropostaDTO filtro, List<RegistroRelatorioGeralPropostaDTO> registros) {
		List<String[]> linhas = new ArrayList<>();
		linhas.add(montarCabecalhoDeRelatorioGeralDePropostas(filtro));
		linhas.addAll(montarLinhasDeRegistrosDeRelatorioGeralDePropostas(registros, filtro));
		return linhas;
	}

	private List<String[]> montarLinhasDeRegistrosDeRelatorioGeralDePropostas(List<RegistroRelatorioGeralPropostaDTO> registros, FiltroRelatorioGeralPropostaDTO filtro) {
		List<CamposRelatorioGeralPropostaEnum> campos = filtro.getColunasUtilizadasParaRelatorio();
		List<String[]> linhas = new ArrayList<>();
		List<String> celulas = null;
		for (RegistroRelatorioGeralPropostaDTO registro : registros) {
			celulas = new ArrayList<>();
			for (CamposRelatorioGeralPropostaEnum campo : campos) {
				try {
					Method get = ReflectionUtil.getMethod(registro.getClass(), "get" + campo.getCampoDTO().substring(0, 1).toUpperCase() + campo.getCampoDTO().substring(1));
					Object valor = get.invoke(registro);
					if(valor != null ) {
						if(valor.toString().equalsIgnoreCase("E") || valor.toString().equalsIgnoreCase("P") || valor.toString().equalsIgnoreCase("U")
								|| valor.toString().equalsIgnoreCase("F") || valor.toString().equalsIgnoreCase("M") || valor.toString().equalsIgnoreCase("N") || valor.toString().equalsIgnoreCase("X")) {
							Character statusJuridico = registro.getStatusJuridico().charAt(0);
							String statusFormatado = StatusJuridicoIes.getStatusCorporativo(statusJuridico).getDescricao();
							valor = statusFormatado;
						}
						celulas.add(valor == null ? "-" : valor.toString());
					}else {
						celulas.add(valor == null ? "-" : valor.toString());	
					}

				} catch (Exception e) {
					e.printStackTrace();
					throw new RuntimeException(e);
				}
			}	
			linhas.add(celulas.toArray(new String[celulas.size()]));
		}
		return linhas;
	}

	private String[] montarCabecalhoDeRelatorioGeralDePropostas(FiltroRelatorioGeralPropostaDTO filtro) {
		List<CamposRelatorioGeralPropostaEnum> campos = filtro.getColunasUtilizadasParaRelatorio();
		List<String> titulos = new ArrayList<>();
		for (CamposRelatorioGeralPropostaEnum campo : campos) {
			titulos.add(campo.getNomeColuna());
		}
		return titulos.toArray(new String[titulos.size()]); 
	}

	private FiltroRelatorioGeralPropostaDTO criarFiltroDePesquisa() {
		FiltroRelatorioGeralPropostaDTO filtro = new FiltroRelatorioGeralPropostaDTO();
		filtro.setNumeroProposta(this.numSol);
		filtro.setAnoProposta(this.anoSol);
		filtro.setIdsInstituicoes(this.listaIes);
		filtro.setNomePrograma(this.nomePrograma);
		filtro.setSuspensa(this.isPropostaSuspensa);
		filtro.setIdEtapaAvaliacao(this.idEtapaAvaliacao);
		filtro.setIdModalidade(this.idModalidade);
		filtro.setIdModalidadeEnsino(this.idModalidadeEnsino);
		filtro.setIdsCalendarios(this.idCalendario);
		filtro.setIdsSituacoes(this.idSituacao);
		filtro.setIdsAreasAvaliacao(this.idAreaAvaliacao);
		filtro.setDataInicial(this.periodoInicial);
		filtro.setDataFinal(this.periodoFinal);
		filtro.setEncaminhadaCapes(this.encaminhadaCapes);
		filtro.setEncaminhadaProReitoria(this.encaminhadaProReitoria);
		filtro.setStatusAdmissibilidade(this.statusAdmissibilidade);

		//25/10/21 - Incluir novo parametro statusJuridico
		String statusJuridico = StringUtils.isNotBlank(this.statusJuridico) && !this.statusJuridico.equalsIgnoreCase("-") ?this.statusJuridico : "";
		filtro.setStatusJuridico(statusJuridico);

		filtro.setAgrupadoresSelecionados(new ArrayList<AgrupadoresCamposRelatorioGeralPropostaEnum>());
		for (AgrupadorRelatorioGeralPropostaDTO agrupador : getAgrupadores()) {
			if (agrupador.getSelecionado()) {
				filtro.getAgrupadoresSelecionados().add(agrupador.getAgrupador());
			}
		}

		return filtro;
	}

	private List<String[]> relatorioXlsConsultaGeral(List<RegistroRelatorioGeralPropostaDTO> registros) {

		List<String[]> linhas = new ArrayList<>();
		linhas.add(new String[]{"Proposta/Ano", "Programa", "Nome do Curso", "Nível", "Instituição de Ensino", "Proposta em associação?",
				"Coordenador", "Email - Coordenador", "Área de Avaliação", "Modalidade", "Modalidade de Ensino", "Situação", "Proposta suspensa?",
				"Nota Atribuída à Ficha de Avaliação (Mestrado)", "Conceito (Mestrado)", 
				"Nota Atribuída à Ficha de Avaliação (Doutorado)", "Conceito (Doutorado)",
				"Diligência - Comissão de Avaliação", "Mudança de Área - Comissão",
				"Nota Atribuída à Ficha de Avaliação (Mestrado) - CTC", "Conceito (Mestrado) - CTC", 
				"Nota Atribuída à Ficha de Avaliação (Doutorado) - CTC", "Conceito (Doutorado) - CTC",
				"Diligência do CTC - Avaliação", "Mudança de Área - CTC - Avaliação",
				"Conceito Reconsideração (Mestrado)", "Nota Atribuída à Ficha de Reconsideração (Mestrado)", "Nota Atribuída à Ficha de Reconsideração (Mestrado) - CTC",  
				"Conceito Reconsideração (Doutorado)", "Nota Atribuída à Ficha de Reconsideração (Doutorado)", "Nota Atribuída à Ficha de Reconsideração (Doutorado) - CTC"
		});

		for (RegistroRelatorioGeralPropostaDTO registro : registros) {
			linhas.add(new String[]{ 
					getReportString(registro.getNumeroPropostaAno()),
					getReportString(registro.getNomePrograma()),
					getReportString(registro.getNomeCursos()),
					getReportString(registro.getNivelCursos()),
					getReportString(registro.getInstituicaoEnsino()), 
					getReportString(registro.getPropostaEmAssociacao()),
					getReportString(registro.getNomeCoordenador()),
					getReportString(registro.getEmailCoordenador()),
					getReportString(registro.getAreaAvaliacao()),
					getReportString(registro.getModalidade()),
					getReportString(registro.getModalidadeEnsino()),
					getReportString(registro.getSituacaoProposta()),
					getReportString(registro.getIsPropostaSuspensa()),
					getReportString(registro.getNotaAnaliseAvaliacaoMestrado()),
					getReportString(registro.getAprovadoAnaliseAvaliacaoMestrado()),
					getReportString(registro.getNotaAnaliseAvaliacaoDoutorado()),
					getReportString(registro.getAprovadoAnaliseAvaliacaoDoutorado()),
					getReportString(registro.getPossuiDiligenciaAnaliseAvaliacao()),
					getReportString(registro.getHouveMudancaAreaAnaliseAvaliacao()),
					getReportString(registro.getNotaHomologacaoAvaliacaoMestrado()),
					getReportString(registro.getAprovadoHomologacaoAvaliacaoMestrado()),
					getReportString(registro.getNotaHomologacaoAvaliacaoDoutorado()),
					getReportString(registro.getAprovadoHomologacaoAvaliacaoDoutorado()),
					getReportString(registro.getPossuiDiligenciaHomologacaoAvaliacao()),
					getReportString(registro.getHouveMudancaAreaHomologacaoAvaliacao()),
					getReportString(registro.getAprovadoAnaliseReconsideracaoMestrado()),
					getReportString(registro.getNotaAnaliseReconsideracaoMestrado()),
					getReportString(registro.getNotaHomologacaoReconsideracaoMestrado()),
					getReportString(registro.getAprovadoAnaliseReconsideracaoDoutorado()),
					getReportString(registro.getNotaAnaliseReconsideracaoDoutorado()),
					getReportString(registro.getNotaHomologacaoReconsideracaoDoutorado())
			});
		}

		return linhas;
	}

	private String getReportString(Object campo) {
		return ValidatorUtil.isEmpty(campo) ? "-" : campo.toString();
	}

	/** 
	 * Método responsável pela seleção de operação de proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws ArqException
	 */
	public String selecionarOperacao(PropostaPrograma proposta) throws ArqException{
		obj = proposta;
		consultador.recuperarDadosProposta();
		return consultador.finalizarConsulta();
	}

	/**
	 * Responsável por recuperar as últimas propostas cadastradas
	 * 
	 * @return
	 */
	public void getUltimasPropostas(){
		Long idIes = null;
		Long idSituacao = null;

		UsuarioSucupira usuario = getUsuarioLogado();

		if(isModuloProReitor() && usuario != null && usuario.isUsuarioInGrupo(Grupo.PRO_REITOR)){
			idSituacao = TipoSituacaoProposta.ENVIADA;
			idIes = getUsuarioLogado().getProReitor().getIesAtual().getId();
		}

		propostas = dao.findUltimasSolicitacoes(idIes, idSituacao, 10);
	}

	/**
	 * Responsável por exibir o histórico relacionado as propostas
	 * 
	 * @return
	 */
	public boolean exibirHistorico(){
		return (getUsuarioLogado() != null && (getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) || (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA)  || getModuloAtual() == Modulo.PORTAL_CONSULTOR ));
	}

	public boolean exibirSituacao(TipoSituacaoProposta tipo){
		if (exibirHistorico())
			return true;
		else {
			for (VisibilidadeTipoSituacaoProposta v : visibilidades){
				if (v.getTipo().equals(tipo))
					return v.isVisivel();
			}
			return false;
		}
	}

	public boolean exibirEncaminhadas() {
		return !(getUsuarioLogado().coordenadorArea() && getModuloObjAtual().isPortalCoordenadorArea());
	}

	public boolean exibirDescricaoSituacao(TipoSituacaoProposta tipo){
		if (exibirHistorico()){
			return true;
		}else if (exibirSituacao(tipo)){
			for (VisibilidadeTipoSituacaoProposta v : visibilidades){
				if (v.getTipo().equals(tipo))
					return v.isDescricaoVisivel();
			}
		}
		return false;
	}

	public boolean inibirNome(TipoSituacaoProposta tipo){
		return ValidatorUtil.isNotEmpty(getUsuarioPublico()) && getUsuarioPublico().isAcessoPublico() 
				&& ValidatorUtil.isNotEmpty(tipo) && tipo.isAnalisadaCtc();
	}

	public String propostaEmDiligenciaTecnica(PropostaPrograma proposta) throws DAOException{

		if (getDao(PropostaSituacaoDao.class).existeSituacaoHistoricoProposta(proposta.getId(),TipoSituacaoProposta.EM_DILIGENCIA_TECNICA))
			return "SIM";

		return "NÃO";
	}

	/**
	 * Recupera todas as modalidades das propostas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidades() throws Exception {
		return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
	}

	/**
	 * Recupera todas as Modalidades de Ensino de propostas
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getModalidadesEnsino() throws Exception {
		return toSelectItens(getGenericDao().findAll(ModalidadeEnsino.class, "nome", "ASC"), "id", "nome");
	}

	/**
	 * Recupera todos os calendários de proposta de programa/curso
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getCalendarios() throws Exception {
		List<CalendarioCursosNovos> cal = getDao(CalendarioCursosNovosDao.class).findGeral(null,0,null,null,null);

		if (utilizarAddCalendario && ValidatorUtil.isNotEmpty(calendarioAdicionados))
			cal.removeAll(calendarioAdicionados);

		return toSelectItens(cal, "id", "denominacao");
	}

	/**
	 * Recupera todas as situações das propostas
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public Collection<SelectItem> getSituacoes() throws DAOException {
		List<TipoSituacaoProposta> selectSituacao = null;
		if((getUsuarioLogado().coordenadorArea() && getModuloObjAtual().isPortalCoordenadorArea())){
			tiposSituacoes = getGenericDao().findAll(TipoSituacaoProposta.class, "nome", "ASC");
			tiposSituacoes.removeAll(TipoSituacaoProposta.getSituacoesNaoEncaminhadas());
		}

		if (ValidatorUtil.isNotEmpty(tiposSituacoes))
			selectSituacao = new ArrayList<TipoSituacaoProposta>(tiposSituacoes);
		else
			selectSituacao = getGenericDao().findAll(TipoSituacaoProposta.class, "nome", "ASC");

		if (utilizarAddSituacao && ValidatorUtil.isNotEmpty(situacoesAdicionadas))
			selectSituacao.removeAll(situacoesAdicionadas);

		return toSelectItens(selectSituacao, "id", "nome");
	}

	public Collection<SelectItem> getEtapas() throws ConfiguracaoAmbienteException, IOException, SQLException{
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findGeral(null, null, null, null, 
				null, null, null, null), "id", "nmEtapaAvaliacao");
	}

	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		List<AreaAvaliacao> selectArea = null;

		if (ValidatorUtil.isNotEmpty(areas))
			selectArea = CollectionUtil.toList(areas);
		else 
			selectArea = getDao(AreaAvaliacaoDao.class).findAllAtivos();


		if (utilizarAddArea && ValidatorUtil.isNotEmpty(areaAdicionadas))
			selectArea.removeAll(areaAdicionadas);

		return toSelectItens(selectArea, "id", "nome");
	}

	public List<SelectItem> getComboAdmissibilidade() {
		return StatusAdmissibilidade.getComboAdmissibilidade();
	}

	/**
	 *Retorna o combo com as instituições disponíveis
	 *
	 * @return
	 */
	public List<SelectItem> getComboIes() {
		return toSelectItens(instituicoesEnsino, "id", "nmPessoa");
	}

	/**
	 * Responsável por marcar ou desmarcar todos os agrupadores
	 */
	public void marcarTodosRelatorios() {
		if (agrupadores != null) {
			for(AgrupadorRelatorioGeralPropostaDTO a : agrupadores) {
				if (!a.getAgrupador().equals(AgrupadoresCamposRelatorioGeralPropostaEnum.DADOS_PROPOSTA))
					a.setSelecionado(marcarTodos);
			}
		}
	}

	/**
	 * Retorna o combo com os status jurídico
	 * 
	 * @return
	 */
	public List<SelectItem> getComboStatusJuridico(){
		return InstituicaoEnsino.getComboStatusJuridico();
	}

	public static String getPaginaVisualizacao() {
		return VISUALIZAR;
	}

	public static String getPaginaVisualizacaoPublico() {
		return VISUALIZAR_PUBLIC;
	}

	public ConsultadorProposta getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorProposta consultador) {
		this.consultador = consultador;
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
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

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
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

	public boolean isDisabledSituacao() {
		return disabledSituacao;
	}

	public void setDisabledSituacao(boolean disabledSituacao) {
		this.disabledSituacao = disabledSituacao;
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

	public InstituicaoEnsino getIes() {
		return ies;
	}

	public void setIes(InstituicaoEnsino ies) {
		this.ies = ies;
	}

	public String getPrograma() {
		return programa;
	}

	public void setPrograma(String programa) {
		this.programa = programa;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public CalendarioCursosNovos getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioCursosNovos calendario) {
		this.calendario = calendario;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public TipoSituacaoProposta getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProposta situacao) {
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

	public boolean isPossuiIesAssociada() {
		return possuiIesAssociada;
	}

	public void setPossuiIesAssociada(boolean possuiIesAssociada) {
		this.possuiIesAssociada = possuiIesAssociada;
	}

	public Collection<PropostaPrograma> getPropostas() {
		return propostas;
	}

	public void setPropostas(Collection<PropostaPrograma> propostas) {
		this.propostas = propostas;
	}

	public boolean isHomologar() {
		return homologar;
	}

	public void setHomologar(boolean homologar) {
		this.homologar = homologar;
	}

	public boolean isAnalisar() {
		return analisar;
	}

	public void setAnalisar(boolean analisar) {
		this.analisar = analisar;
	}

	public boolean isRelatorio() {
		return relatorio;
	}

	public void setRelatorio(boolean relatorio) {
		this.relatorio = relatorio;
	}

	public boolean isExibirTipoRelatorio() {
		return exibirTipoRelatorio;
	}

	public void setExibirTipoRelatorio(boolean exibirTipoRelatorio) {
		this.exibirTipoRelatorio = exibirTipoRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public boolean isExibirIes() {
		return exibirIes;
	}

	public void setExibirIes(boolean exibirIes) {
		this.exibirIes = exibirIes;
	}

	public boolean isExibirPrograma() {
		return exibirPrograma;
	}

	public void setExibirPrograma(boolean exibirPrograma) {
		this.exibirPrograma = exibirPrograma;
	}

	public boolean isExibirCalendario() {
		return exibirCalendario;
	}

	public void setExibirCalendario(boolean exibirCalendario) {
		this.exibirCalendario = exibirCalendario;
	}

	public boolean isExibirModalidade() {
		return exibirModalidade;
	}

	public void setExibirModalidade(boolean exibirModalidade) {
		this.exibirModalidade = exibirModalidade;
	}

	public Map<InstituicaoEnsino, List<PropostaPrograma>> getMapaPropostas() {
		return mapaPropostas;
	}

	public void setMapaPropostas(
			Map<InstituicaoEnsino, List<PropostaPrograma>> mapaPropostas) {
		this.mapaPropostas = mapaPropostas;
	}

	public List<TipoSituacaoProposta> getTiposSituacoes() {
		return tiposSituacoes;
	}

	public void setTiposSituacoes(List<TipoSituacaoProposta> tiposSituacoes) {
		this.tiposSituacoes = tiposSituacoes;
	}

	public PropostaCaracterizacao getCaracterizacao() {
		return caracterizacao;
	}

	public void setCaracterizacao(PropostaCaracterizacao caracterizacao) {
		this.caracterizacao = caracterizacao;
	}

	public PropostaContextualizacao getContextualizacao() {
		return contextualizacao;
	}

	public void setContextualizacao(PropostaContextualizacao contextualizacao) {
		this.contextualizacao = contextualizacao;
	}

	public boolean isVisualizar() {
		return visualizar;
	}

	public void setVisualizar(boolean visualizar) {
		this.visualizar = visualizar;
	}

	public Map<MetadadosPrograma, List<PropostaConteudoMetadado>> getMetadadosProposta() {
		return metadadosProposta;
	}

	public void setMetadadosProposta(
			Map<MetadadosPrograma, List<PropostaConteudoMetadado>> metadadosProposta) {
		this.metadadosProposta = metadadosProposta;
	}

	public List<PropostaConteudoMetadado> getListaMetadadosProposta() {
		return ListaMetadadosProposta;
	}

	public void setListaMetadadosProposta(
			List<PropostaConteudoMetadado> listaMetadadosProposta) {
		ListaMetadadosProposta = listaMetadadosProposta;
	}

	public boolean isDisabledArea() {
		return disabledArea;
	}

	public void setDisabledArea(boolean disabledArea) {
		this.disabledArea = disabledArea;
	}

	public boolean isOperacao() {
		return operacao;
	}

	public void setOperacao(boolean operacao) {
		this.operacao = operacao;
	}

	public String getTextoOperacao() {
		return textoOperacao;
	}

	public void setTextoOperacao(String textoOperacao) {
		this.textoOperacao = textoOperacao;
	}

	public boolean isLoadAtivo(){
		return result != null && !result.isDone();
	}


	public int getQteTotalPropostas() {
		return qteTotalPropostas;
	}

	public void setQteTotalPropostas(int qteTotalPropostas) {
		this.qteTotalPropostas = qteTotalPropostas;
	}

	public List<InstituicaoEnsino> getInstituicoesEnsino() {
		return instituicoesEnsino;
	}

	public void setInstituicoesEnsino(List<InstituicaoEnsino> instituicoesEnsino) {
		this.instituicoesEnsino = instituicoesEnsino;
	}

	public boolean isExibirComboIes() {
		return exibirComboIes;
	}

	public void setExibirComboIes(boolean exibirComboIes) {
		this.exibirComboIes = exibirComboIes;
	}

	public boolean isDisabledIes() {
		return disabledIes;
	}

	public void setDisabledIes(boolean disabledIes) {
		this.disabledIes = disabledIes;
	}

	public List<InstituicaoEnsino> getListaInstituicao() {
		return listaInstituicao;
	}

	public void setListaInstituicao(List<InstituicaoEnsino> listaInstituicao) {
		this.listaInstituicao = listaInstituicao;
	}

	public void setAreas(Collection<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Collection<AreaAvaliacao> getAreas() {
		return areas;
	}

	public boolean isEncaminhadaCapes() {
		return encaminhadaCapes;
	}

	public void setEncaminhadaCapes(boolean encaminhadaCapes) {
		this.encaminhadaCapes = encaminhadaCapes;
	}

	public boolean isExibirAvaliacao() {
		return exibirAvaliacao;
	}

	public void setExibirAvaliacao(boolean exibirAvaliacao) {
		this.exibirAvaliacao = exibirAvaliacao;
	}

	public boolean isPaginarConsulta() {
		return paginarConsulta;
	}

	public void setPaginarConsulta(boolean paginarConsulta) {
		this.paginarConsulta = paginarConsulta;
	}

	public boolean isExibirBtnVoltar() {
		return exibirBtnVoltar;
	}

	public void setExibirBtnVoltar(boolean exibirBtnVoltar) {
		this.exibirBtnVoltar = exibirBtnVoltar;
	}

	public boolean isReconsiderar() {
		return reconsiderar;
	}

	public void setReconsiderar(boolean reconsiderar) {
		this.reconsiderar = reconsiderar;
	}

	public boolean isAssociacao() {
		return associacao;
	}

	public void setAssociacao(boolean associacao) {
		this.associacao = associacao;
	}

	public List<PropostaInstituicaoEnsino> getAssociacoes() {
		return associacoes;
	}

	public void setAssociacoes(List<PropostaInstituicaoEnsino> associacoes) {
		this.associacoes = associacoes;
	}

	public boolean isErroRelatorio() {
		return erroRelatorio;
	}

	public void setErroRelatorio(boolean erroRelatorio) {
		this.erroRelatorio = erroRelatorio;
	}

	public boolean isExibirColunaEmDiligencia() {
		return exibirColunaEmDiligencia;
	}

	public void setExibirColunaEmDiligencia(boolean exibirColunaEmDiligencia) {
		this.exibirColunaEmDiligencia = exibirColunaEmDiligencia;
	}

	public boolean isEncaminhadaProReitoria() {
		return encaminhadaProReitoria;
	}

	public void setEncaminhadaProReitoria(boolean encaminhadaProReitoria) {
		this.encaminhadaProReitoria = encaminhadaProReitoria;
	}

	public boolean isUtilizarAddSituacao() {
		return utilizarAddSituacao;
	}

	public void setUtilizarAddSituacao(boolean utilizarAddSituacao) {
		this.utilizarAddSituacao = utilizarAddSituacao;
	}

	public List<TipoSituacaoProposta> getSituacoesAdicionadas() {
		return situacoesAdicionadas;
	}

	public void setSituacoesAdicionadas(
			List<TipoSituacaoProposta> situacoesAdicionadas) {
		this.situacoesAdicionadas = situacoesAdicionadas;
	}

	public boolean isUtilizarAddIes() {
		return utilizarAddIes;
	}

	public void setUtilizarAddIes(boolean utilizarAddIes) {
		this.utilizarAddIes = utilizarAddIes;
	}

	public List<InstituicaoEnsino> getIesAdicionadas() {
		return iesAdicionadas;
	}

	public void setIesAdicionadas(List<InstituicaoEnsino> iesAdicionadas) {
		this.iesAdicionadas = iesAdicionadas;
	}

	public boolean isUtilizarAddCalendario() {
		return utilizarAddCalendario;
	}

	public void setUtilizarAddCalendario(boolean utilizarAddCalendario) {
		this.utilizarAddCalendario = utilizarAddCalendario;
	}

	public List<CalendarioCursosNovos> getCalendarioAdicionados() {
		return calendarioAdicionados;
	}

	public void setCalendarioAdicionados(
			List<CalendarioCursosNovos> calendarioAdicionados) {
		this.calendarioAdicionados = calendarioAdicionados;
	}

	public boolean isUtilizarAddArea() {
		return utilizarAddArea;
	}

	public void setUtilizarAddArea(boolean utilizarAddArea) {
		this.utilizarAddArea = utilizarAddArea;
	}

	public List<AreaAvaliacao> getAreaAdicionadas() {
		return areaAdicionadas;
	}

	public void setAreaAdicionadas(List<AreaAvaliacao> areaAdicionadas) {
		this.areaAdicionadas = areaAdicionadas;
	}

	public boolean isSomentePropostaComAcessoPermitido() {
		return somentePropostaComAcessoPermitido;
	}

	public void setSomentePropostaComAcessoPermitido(boolean somentePropostaComAcessoPermitido) {
		this.somentePropostaComAcessoPermitido = somentePropostaComAcessoPermitido;
	}

	public long getIdTipoEtapaAcesso() {
		return idTipoEtapaAcesso;
	}

	public void setIdTipoEtapaAcesso(long idTipoEtapaAcesso) {
		this.idTipoEtapaAcesso = idTipoEtapaAcesso;
	}

	public long getIdTipoAcesso() {
		return idTipoAcesso;
	}

	public void setIdTipoAcesso(long idTipoAcesso) {
		this.idTipoAcesso = idTipoAcesso;
	}

	public Collection<Long> getIdsEventosAcesso() {
		return idsEventosAcesso;
	}

	public void setIdsEventosAcesso(Collection<Long> idsEventosAcesso) {
		this.idsEventosAcesso = idsEventosAcesso;
	}

	public boolean isCheckAreaSubmissao() {
		return checkAreaSubmissao;
	}

	public void setCheckAreaSubmissao(boolean checkAreaSubmissao) {
		this.checkAreaSubmissao = checkAreaSubmissao;
	}

	public AreaAvaliacao getAreaAvaliacaoSubmissao() {
		return areaAvaliacaoSubmissao;
	}

	public void setAreaAvaliacaoSubmissao(AreaAvaliacao areaAvaliacaoSubmissao) {
		this.areaAvaliacaoSubmissao = areaAvaliacaoSubmissao;
	}

	public boolean isExibeFiltroAreaAvaliacao() {
		return exibeFiltroAreaAvaliacao;
	}

	public void setExibeFiltroAreaAvaliacao(boolean exibeFiltroAreaAvaliacao) {
		this.exibeFiltroAreaAvaliacao = exibeFiltroAreaAvaliacao;
	}

	public boolean isExibeResultadoAreaAvaliacao() {
		return exibeResultadoAreaAvaliacao;
	}

	public void setExibeResultadoAreaAvaliacao(boolean exibeResultadoAreaAvaliacao) {
		this.exibeResultadoAreaAvaliacao = exibeResultadoAreaAvaliacao;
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

	public boolean isExibirEtapaAvaliacao() {
		return exibirEtapaAvaliacao;
	}

	public void setExibirEtapaAvaliacao(boolean exibirEtapaAvaliacao) {
		this.exibirEtapaAvaliacao = exibirEtapaAvaliacao;
	}

	public boolean isCheckStatusAdmissibilidade() {
		return checkStatusAdmissibilidade;
	}

	public void setCheckStatusAdmissibilidade(boolean checkStatusAdmissibilidade) {
		this.checkStatusAdmissibilidade = checkStatusAdmissibilidade;
	}

	public Long getStatusAdmissibilidade() {
		return statusAdmissibilidade;
	}

	public void setStatusAdmissibilidade(Long statusAdmissibilidade) {
		this.statusAdmissibilidade = statusAdmissibilidade;
	}

	public boolean isCancelar() {
		return cancelar;
	}

	public void setCancelar(boolean cancelar) {
		this.cancelar = cancelar;
	}

	public boolean isLimitarSituacoesProposta() {
		return limitarSituacoesProposta;
	}

	public void setLimitarSituacoesProposta(boolean limitarSituacoesProposta) {
		this.limitarSituacoesProposta = limitarSituacoesProposta;
	}

	public Programa getProgramaOrigem() {
		return programaOrigem;
	}

	public void setProgramaOrigem(Programa programaOrigem) {
		this.programaOrigem = programaOrigem;
	}

	public EtapaAvaliacao getEtapa() {
		return etapa;
	}

	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}

	public boolean isCheckEtapaAvaliacao() {
		return checkEtapaAvaliacao;
	}

	public void setCheckEtapaAvaliacao(boolean checkEtapaAvaliacao) {
		this.checkEtapaAvaliacao = checkEtapaAvaliacao;
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public Map<Long, MudancaAreaProposta> getMapaMudancaAreaReconsideracao() {
		return mapaMudancaAreaReconsideracao;
	}

	public void setMapaMudancaAreaReconsideracao(Map<Long, MudancaAreaProposta> mapaMudancaAreaReconsideracao) {
		this.mapaMudancaAreaReconsideracao = mapaMudancaAreaReconsideracao;
	}

	public List<AgrupadorRelatorioGeralPropostaDTO> getAgrupadores() {
		if (agrupadores == null) {
			agrupadores = new ArrayList<>();
			AgrupadorRelatorioGeralPropostaDTO agrupadorDTO = null;
			for (AgrupadoresCamposRelatorioGeralPropostaEnum agrupador : AgrupadoresCamposRelatorioGeralPropostaEnum.values()) {
				agrupadorDTO = new AgrupadorRelatorioGeralPropostaDTO();
				agrupadorDTO.setAgrupador(agrupador);
				agrupadorDTO.setSelecionado(agrupador.equals(AgrupadoresCamposRelatorioGeralPropostaEnum.DADOS_PROPOSTA));
				agrupadores.add(agrupadorDTO);
			}
		}
		return agrupadores;
	}

	public boolean possuiComprovante(PropostaPrograma propostaPrograma) {
		boolean retorno = false;
		if(propostaPrograma.getSituacao()!= null && propostaPrograma.getSituacao().getTipo()!=null) {
			if(propostaPrograma.getSituacao().getTipo().getId() == TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA) {
				retorno = true;
			}
		}
		if(!retorno) {
			List<PropostaSituacao> historico = new ArrayList<PropostaSituacao>();
			if(ValidatorUtil.isNotEmpty(propostaPrograma.getInstituicoes())) {
				PropostaInstituicaoEnsino propostaIes = propostaPrograma.getInstituicoes().get(0);
				historico = propostaIes.getProposta().getHistorico();
			}else
				historico = propostaPrograma.getHistorico();

			if(ValidatorUtil.isNotEmpty(historico)) {
				for (PropostaSituacao situacao : historico) {
					if(situacao.getTipo().getId() == TipoSituacaoProposta.ANALISADA_RECONSIDERACAO_PRO_REITORIA) {
						retorno = true;
						break;
					}				
				}
			}

		}	
		return retorno;
	}

	public boolean isCheckModalidadeEnsino() {
		return checkModalidadeEnsino;
	}

	public void setCheckModalidadeEnsino(boolean checkModalidadeEnsino) {
		this.checkModalidadeEnsino = checkModalidadeEnsino;
	}

	public boolean isExibirModalidadeEnsino() {
		return exibirModalidadeEnsino;
	}

	public void setExibirModalidadeEnsino(boolean exibirModalidadeEnsino) {
		this.exibirModalidadeEnsino = exibirModalidadeEnsino;
	}

	public ModalidadeEnsino getModalidadeEnsino() {
		return modalidadeEnsino;
	}

	public void setModalidadeEnsino(ModalidadeEnsino modalidadeEnsino) {
		this.modalidadeEnsino = modalidadeEnsino;
	}

	public boolean isMarcarTodos() {
		return marcarTodos;
	}

	public void setMarcarTodos(boolean marcarTodos) {
		this.marcarTodos = marcarTodos;
	}

	public boolean isConsultaGeralProposta() {
		return consultaGeralProposta;
	}

	public boolean isCheckStatusJuridico() {
		return checkStatusJuridico;
	}

	public void setCheckStatusJuridico(boolean checkStatusJuridico) {
		this.checkStatusJuridico = checkStatusJuridico;
	}

	public String getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(String statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public void setReconsideracao(boolean reconsideracao) {
		this.reconsideracao = reconsideracao;
	}

	public boolean isReconsideracao() {
		return reconsideracao;
	}

	public boolean isComprovante() {
		return comprovante;
	}

	public void setComprovante(boolean comprovante) {
		this.comprovante = comprovante;
	}


	public int isPropostaSuspensa() {
		return isPropostaSuspensa;
	}

	public void setPropostaSuspensa(int propostaSuspensa) {
		isPropostaSuspensa = propostaSuspensa;
	}
}