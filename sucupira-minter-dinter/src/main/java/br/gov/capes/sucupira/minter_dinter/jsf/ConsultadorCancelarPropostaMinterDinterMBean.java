package br.gov.capes.sucupira.minter_dinter.jsf;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.*;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dao.CalendarioMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.*;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorRelatorioProjetoMinterDinter;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import java.io.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * Entidade responsável pelos dados do consultador de proposta Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class ConsultadorCancelarPropostaMinterDinterMBean extends AbstractProjetoMinterDinterMBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger log = LoggerFactory.getLogger(ConsultadorCancelarPropostaMinterDinterMBean.class);

	private static final String CONSULTA = "/gestao_minter_dinter/proposta/cancelarPropostas.xhtml";

	private static final String VISUALIZAR = "/gestao_minter_dinter/views/viewProposta.xhtml";

	private static final String VISUALIZAR_PUBLIC = "/public/minter_dinter/viewProposta";

	private static final String VISUALIZAR_NOVOS_PROJETOS = "/gestao_minter_dinter/viewProjetoMinterDinter";

	private static final String VISUALIZAR_NOVOS_PROJETOS_PUBLICO = "/public/minter_dinter/viewProjetoMinterDinter";

	private static final String RELATORIO = "/gestao_minter_dinter/cadastro/gerarRelatorio";

	private static final String RELATORIO_PUBLICO = "/public/minter_dinter/gerarRelatorio";

	/** Responsável pelas consultas referentes a proposta Minter/Dinter */
	@Inject
	private PropostaMinterDinterDao dao;

    @Inject
    private PropostaSituacaoMinterDinterDao situacaoDao;

	/** Representa consultador do Minter/Dinter */
	private transient ConsultadorMinterDinter consultador;

	/** Filtros usados na consulta */
	private boolean checkNumeroAno;
	private boolean checkPrograma;
	private boolean checkIesPromotora;
	private boolean checkIesReceptora;
	private boolean checkAreaAvaliacao;
	private boolean checkTipo;
	private boolean checkPeriodo;
	private boolean checkSituacao;
	private boolean checkCalendario;
	private boolean checkModalidade;
    private String justificativaCancelamento;
    private boolean disableSituacao;
    private boolean disableCheckPeriodo;
    private boolean exibirIesCombo;

	private Long numeroConsulta;
	private Long anoConsulta;
	private List<InstituicaoEnsino> iesPromotoraConsulta;
	private List<InstituicaoEnsino> iesReceptoraConsulta;
	private String nomeProgramaConsulta;
	private List<AreaAvaliacao> areasConsulta;
	private List<TipoSituacaoProjeto> situacoesConsulta;
	private Long tipoMinterDinterConsulta;
	private Date dataInicialConsulta;
	private Date dataFinalConsulta;
	private Long modalidadeConsulta;
	private Long calendarioConsulta;

	/** Indica se o campo de consulta para o tipo da solicitação será desabilitado */
	private boolean disabledSituacao;

	/** Indica se o campo de consulta para o tipo da solicitação será desabilitado */
	private boolean disabledAreaAvaliacao;

	/** Indica se será desabilitado o programa da consulta */
	private boolean disabledPrograma;

	/** Representa o calendário referente ao período da proposta */
	private CalendarioEvento calendario;

	/** Representa a situação da proposta */
	private TipoSituacaoProjeto situacao;

	/** Representa uma lista de situações referente a proposta */
	private List<TipoSituacaoProjeto> situacoes;

	/** Armazena a instituição de ensino utilizada na consulta */
	private List<InstituicaoEnsino> instituicoesEnsinoReceptora;

	/** Armazena a instituição de ensino utilizada na consulta */
	private List<InstituicaoEnsino> instituicoesEnsinoPromotora;

	/** Representa o tipo de proposta */
	private TipoMinterDinter tipo;

	/** Indica a data de início da proposta */
	private Date dataInicial;

	/** Indica a data de fim da proposta */
	private Date dataFinal;

	/** Representa a área de avaliação */
	private AreaAvaliacao areaAvaliacao;

	/** Representa a modalidade de programa */
	private ProgramaModalidade modalidade;

	/** Indica operação referente a proposta */
	private boolean operacao;

    /** Exibe asituação */
    private boolean exibirSituacao;

	/** Indica a exibição do tipo de relatório de proposta */
	private boolean exibirTipoRelatorio;

	/** Representa a exibição de relatório */
	private String tipoExibicaoRelatorio;

    /** Indica se a consulta é pela instituição de ensino */
    private boolean checkIes;

	/** Indica a exibição de modalidade da proposta */
	private boolean exibirModalidade;

	/** Indica a exibição do combo referente a Instituição de Ensino */
	private boolean exibirComboIesPromotora;

	/** Indica a exibição do combo referente a Instituição de Ensino */
	private boolean exibirComboIesReceptora;

	/** Indica o texto de operação referente a proposta */
	private String textoOperacao;

	/** Representa a quantidade total de propostas */
	private int qteTotalPropostas;

	/** Representa um mapa de propostas */
	private Map<InstituicaoEnsino, List<PropostaMinterDinter>> mapaPropostas;

	/** Representa uma coleção de áreas de avaliação */
	private List<AreaAvaliacao> areas;

	/** Representa um mapa de fichas referente a comissão de avaliação Minter/Dinter */
	private transient Map<Long, Map<String, Object>> mapaDadosFichaComissao;

	/** Representa um mapa de fichas referente a reconsideração Minter/Dinter */
	private transient Map<PropostaMinterDinter, Map<String, Object>> mapaDadosFichaReconsideracao;

	/** Responsável por armazenar as propostas que foram marcadas para estorno */
	private Map<PropostaMinterDinter, Boolean> checkedPropostasMinterDinter;

	/** Indica a exibição de avaliação */
	private boolean exibirAvaliacao;

	private boolean exibirColunaEmDiligencia;

	private boolean paginarConsulta;

    private boolean disableIes;

	private List<PropostaMinterDinter> diligencias;

	/** Processador responsável pela geração de relatórios referentes a Projeto Minter/Dinter */
	@EJB
	private ProcessadorRelatorioProjetoMinterDinter gerador;

	/** Responsável pelas validações de regra de negócio de proposta Minter/Dinter */
	@EJB
	private ProcessadorPropostaMinterDinter processador;

	/** Representa uma lista de arquivos */
	private transient Future<SucupiraTempFile> result;

	/** Representa um arquivo */
	private SucupiraTempFile arquivo;

	/** Indica se o ocorreu erro na geração do relatório */
	private boolean erroRelatorio;

	/** Indica se a quantidade de dias de prazo para reconsideração */
	private Integer nrMaximoDiasReconsideracao;

	private boolean usuarioPerfilDav;

    /** Indica o período da avaliação utilizado na consulta */
    private PeriodoAvaliacao periodo;

	@PostConstruct
	public void reset() {

		obj = new PropostaMinterDinter();
		obj.inicializaDados();
		areaAvaliacao = new AreaAvaliacao();
		calendario = new CalendarioEvento();
		situacao = new TipoSituacaoProjeto();
		tipo = new TipoMinterDinter();
		dataInicial = null;
		dataFinal = null;
		modalidade = new ProgramaModalidade();
		setOperacao(false);

		instituicoesEnsinoReceptora = new ArrayList<>();
		instituicoesEnsinoPromotora = new ArrayList<>();

		checkNumeroAno = false;
		checkPrograma = false;
		checkCalendario = false;
		checkSituacao = false;
		checkPeriodo = false;
		checkIesPromotora = false;
		checkIesReceptora = false;
		checkAreaAvaliacao = false;
		checkTipo = false;
		checkModalidade = false;

		disabledSituacao = false;
		disabledAreaAvaliacao = false;
		disabledPrograma = false;

		resetFiltrosConsulta();

		mapaPropostas = new HashMap<>();

		situacoes = new ArrayList<>();
		areas = new ArrayList<>();

		exibirAvaliacao = true;
        exibirSituacao = true;
		exibirColunaEmDiligencia = false;
		exibirTipoRelatorio = false;
		exibirModalidade = true;
		tipoExibicaoRelatorio = "html";

		mapaDadosFichaComissao = new HashMap<>();

		result = null;
		erroRelatorio = false;
		nrMaximoDiasReconsideracao = null;

		checkedPropostasMinterDinter = new HashMap<>();

		paginarConsulta = true;

		usuarioPerfilDav = getUsuarioLogado().isUsuarioDav();

		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(CONSULTA);

	}

	private void resetFiltrosConsulta() {
		numeroConsulta = null;
		anoConsulta = null;
		iesPromotoraConsulta = new ArrayList<>();
		iesReceptoraConsulta = new ArrayList<>();
		nomeProgramaConsulta = null;
		areasConsulta = new ArrayList<>();
		situacoesConsulta = new ArrayList<>();
		tipoMinterDinterConsulta  = null;
		dataInicialConsulta = null;
		dataFinalConsulta = null;
		modalidadeConsulta = null;
		calendarioConsulta = null;
	}

	public boolean isExibirAvaliacao() {
		return exibirAvaliacao;
	}

	public void setExibirAvaliacao(boolean exibirAvaliacao) {
		this.exibirAvaliacao = exibirAvaliacao;
	}

	public String redirectConsulta() throws NegocioException {
		return iniciarConsulta(false,true,true);
	}

	public String iniciarConsulta() throws NegocioException {
		return iniciarConsulta(false,true,true);
	}

	/**
	 * Método responsável por iniciar a consulta
	 *
	 * @param consultar
	 * @param exibirTipoRelatorio
	 * @param reset
	 * @return
	 * @throws Exception
	 */
	public String iniciarConsulta(boolean consultar,boolean exibirTipoRelatorio, boolean reset) throws NegocioException {
		if(reset) {
            reset();
        }
		this.exibirTipoRelatorio = exibirTipoRelatorio;
		if(consultar) {
            return consultar();
        } else {
            return redirect(CONSULTA);
        }
	}

	/**
	 * Responsável por validar os campos da consulta
	 *
	 * @return
	 * @throws DAOException
	 */
    private boolean validaConsulta() {
        ListaMensagens listaMensagens = new ListaMensagens();
        resetFiltrosConsulta();

        if (paginarConsulta) {
            setPaginacao(new PaginacaoListagem(1));
        }

        validarNumeroAno(listaMensagens);
        validarIes(listaMensagens);
        validarPrograma(listaMensagens);
        validarSituacao(listaMensagens);
        validarTipo(listaMensagens);
        validarAreaAvaliacao(listaMensagens);
        validarModalidade(listaMensagens);
        validarCalendario(listaMensagens);
        validarPeriodo(listaMensagens);

        addMensagens(listaMensagens);
        return listaMensagens.isEmpty();
    }

    private void validarNumeroAno(ListaMensagens lista) {
        if (checkNumeroAno) {
            if (ValidatorUtil.isEmpty(obj.getNumeroProposta()) && ValidatorUtil.isEmpty(obj.getAnoProposta())) {
                lista.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número ou Ano");
            }
            if (ValidatorUtil.isNotEmpty(obj.getNumeroProposta())) {
                numeroConsulta = obj.getNumeroProposta();
            }
            if (ValidatorUtil.isNotEmpty(obj.getAnoProposta())) {
                anoConsulta = obj.getAnoProposta();
            }
        }
    }

    private void validarIes(ListaMensagens lista) {
        if (checkIesPromotora) {
            if (ValidatorUtil.validateRequiredFiltroBusca(obj.getIesPromotora(), "Instituição de Ensino Promotora", lista)) {
                iesPromotoraConsulta.add(obj.getIesPromotora());
            }
        } else if (exibirComboIesPromotora) {
            iesPromotoraConsulta.addAll(instituicoesEnsinoPromotora);
        }

        if (checkIesReceptora) {
            if (ValidatorUtil.validateRequiredFiltroBusca(obj.getIesReceptora(), "Instituição de Ensino Receptora", lista)) {
                iesReceptoraConsulta.add(obj.getIesReceptora());
            }
        } else if (exibirComboIesReceptora) {
            iesReceptoraConsulta.addAll(instituicoesEnsinoReceptora);
        }
    }

    private void validarPrograma(ListaMensagens lista) {
        if (checkPrograma && ValidatorUtil.validateRequiredFiltroBusca(obj.getPrograma().getNome(), "Programa", lista)) {
            nomeProgramaConsulta = obj.getPrograma().getNome();
        }
    }

    private void validarSituacao(ListaMensagens lista) {
        if (checkSituacao) {
            if (ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", lista)) {
                situacoesConsulta.add(situacao);
            }
        } else if (ValidatorUtil.isNotEmpty(situacoes)) {
            situacoesConsulta.addAll(situacoes);
        }
    }

    private void validarTipo(ListaMensagens lista) {
        if (checkTipo && ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo Projeto", lista)) {
            tipoMinterDinterConsulta = tipo.getId();
        }
    }

    private void validarAreaAvaliacao(ListaMensagens lista) {
        if (checkAreaAvaliacao) {
            if (ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista)) {
                areasConsulta.add(areaAvaliacao);
            }
        } else if (ValidatorUtil.isNotEmpty(areas)) {
            areasConsulta.addAll(areas);
        }
    }

    private void validarModalidade(ListaMensagens lista) {
        if (checkModalidade && ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", lista)) {
            modalidadeConsulta = modalidade.getId();
        }
    }

    private void validarCalendario(ListaMensagens lista) {
        if (checkCalendario && ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário", lista)) {
            calendarioConsulta = calendario.getId();
        }
    }

    private void validarPeriodo(ListaMensagens lista) {
        if (checkPeriodo
                && ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período da Solicitação", lista)
                && ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período da Solicitação", lista)) {

            dataInicialConsulta = dataInicial;
            dataFinalConsulta = dataFinal;
        }
    }

	/**
	 * Método responsável pela consulta de de propostas
	 *
	 * @return
	 * @throws NegocioException
	 */
	public String consultar() throws NegocioException {

		if(!validaConsulta()){
			mapaPropostas = new HashMap<>();
			return null;
		}
		try {
			carregarDadosListagem();
		} catch (SQLException e) {
			log.error("Erro ao carregar os dados da listagem.", e);
			throw new NegocioException("Ocorreu um erro ao carregar os dados da listagem.");
		}

		if(ValidatorUtil.isEmpty(mapaPropostas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS_2);

		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();

		return redirect(CONSULTA);
	}

	@Override
	public void carregarDadosListagem() throws SQLException {

				mapaPropostas = dao.findGeral( numeroConsulta,anoConsulta,nomeProgramaConsulta,modalidadeConsulta,calendarioConsulta,
				iesPromotoraConsulta,iesReceptoraConsulta,areasConsulta,tipoMinterDinterConsulta,situacoesConsulta,
				dataInicialConsulta,dataFinalConsulta,nrMaximoDiasReconsideracao, ((tipoExibicaoRelatorio.equals("xls") || !paginarConsulta) ? null : getPaginacao()));

		processarConsulta();

	}

	/**
	 * Método responsável os dados da consulta
	 *
	 */
	private void processarConsulta() {

		List<Long> idsProp = new ArrayList<>();

		for(List<PropostaMinterDinter> projetos : mapaPropostas.values())
			idsProp.addAll(SucupiraUtil.getIdsObjetos(projetos));

		qteTotalPropostas = idsProp.size();

		if (exibirAvaliacao && !idsProp.isEmpty()) {
			mapaDadosFichaComissao = dao.findNotaAprovacaoByPropostas(idsProp,null);
			mapaDadosFichaReconsideracao = dao.findReconsideracaoByProjetosMinterDinter(idsProp);
		}
	}

	public String selecionar(PropostaMinterDinter proposta) throws Exception {
		obj = recuperarDadosProposta(proposta);
		consultador.recuperarDadosProposta();
		return consultador.finalizarConsulta();
	}

	/**
	 * Método responsável por recuperar a ficha de nota de aprovação
	 *
	 * @param idProposta
	 * @return
	 */
    public String parecerAvaliacao(Long idProposta) {
        Map<String, Object> dados = mapaDadosFichaComissao.get(idProposta);
        if (dados == null || !ValidatorUtil.isNotEmpty(dados.get("preenchimentoFichaId"))) {
            return "-";
        }

        boolean possuiMestrado = Boolean.TRUE.equals(dados.get("possuiMestrado"));
        boolean possuiDoutorado = Boolean.TRUE.equals(dados.get("possuiDoutorado"));

        String notaM = obterNotaMestrado(dados, possuiMestrado);
        String notaD = obterNotaDoutorado(dados, possuiDoutorado);

        return comporConceito(possuiMestrado, possuiDoutorado, notaM, notaD);
    }

    private String obterNotaMestrado(Map<String, Object> dados, boolean possuiMestrado) {
        if (!possuiMestrado) return "-";
        return Boolean.TRUE.equals(dados.get("preenchimentoFichaAprovada")) ? "SIM" : "NÃO";
    }

    private String obterNotaDoutorado(Map<String, Object> dados, boolean possuiDoutorado) {
        if (!possuiDoutorado) return "-";
        return Boolean.TRUE.equals(dados.get("preenchimentoFichaAprovadaDoutorado")) ? "SIM" : "NÃO";
    }

    private String comporConceito(boolean possuiMestrado, boolean possuiDoutorado, String notaM, String notaD) {
        if (possuiMestrado && possuiDoutorado) {
            return notaM + "/" + notaD;
        } else if (possuiMestrado) {
            return notaM;
        } else if (possuiDoutorado) {
            return notaD;
        } else {
            return "-";
        }
    }

	/**
	 * Método responsável por recuperar o conceito da reconsideração do projeto
	 *
	 * @param projeto
	 * @return
	 */
    public String parecerReconsideracao(PropostaMinterDinter projeto) {
        Map<String, Object> dados = mapaDadosFichaReconsideracao.get(projeto);

        if (dados == null || !ValidatorUtil.isNotEmpty(dados)) {
            return "-";
        }

        boolean isMestrado = projeto.getTipo().isMestrado();
        boolean isDoutorado = projeto.getTipo().isDoutorado();

        String notaM = obterNotaReconsideracaoMestrado(dados, isMestrado);
        String notaD = obterNotaReconsideracaoDoutorado(dados, isDoutorado);

        return comporConceitoReconsideracao(isMestrado, isDoutorado, notaM, notaD);
    }

    private String obterNotaReconsideracaoMestrado(Map<String, Object> dados, boolean isMestrado) {
        if (!isMestrado) return "-";
        return Boolean.TRUE.equals(dados.get("aprovadaMestrado")) ? "SIM" : "NÃO";
    }

    private String obterNotaReconsideracaoDoutorado(Map<String, Object> dados, boolean isDoutorado) {
        if (!isDoutorado) return "-";
        return Boolean.TRUE.equals(dados.get("aprovadaDoutorado")) ? "SIM" : "NÃO";
    }

    private String comporConceitoReconsideracao(boolean isMestrado, boolean isDoutorado, String notaM, String notaD) {
        if (isMestrado && isDoutorado) {
            return notaM + "/" + notaD;
        } else if (isMestrado) {
            return notaM;
        } else if (isDoutorado) {
            return notaD;
        } else {
            return "-";
        }
    }

	/**
	 * Método responsável pela geração de relatório xls
	 *
	 * @return
	 * @throws NegocioException
	 */
    private String gerarXLS() throws NegocioException {
        List<String[]> linhas = inicializarCabecalho();

        for (Map.Entry<InstituicaoEnsino, List<PropostaMinterDinter>> entry : mapaPropostas.entrySet()) {
            for (PropostaMinterDinter proposta : entry.getValue()) {
                linhas.add(gerarLinha(proposta));
            }
        }

        try {
            return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
        } catch (IOException e) {
            log.error("Erro na geração do relatório XLS", e);
            throw new NegocioException("Ocorreu um erro na geração do relatório xls.");
        }
    }

    private List<String[]> inicializarCabecalho() {
        List<String[]> linhas = new ArrayList<>();
        linhas.add(new String[]{
                "Número", "Ano", "Nome do Programa", "Código do Programa", "Área de Avaliação",
                "Sigla Instituição Ensino Promotora", "Instituição de Ensino Promotora",
                "Coordenador Instituição de Ensino Promotora", "Documento Coordenador Promotora",
                "Sigla Instituição Ensino Receptora", "Instituição de Ensino Receptora",
                "Coordenador Instituição de Ensino Receptora", "Documento Coordenador Receptora",
                "Situação", "Tipo", "Aprovado pela Comissão? (Avaliação)", "Aprovado pela Comissão? (Reconsideração)"
        });
        return linhas;
    }

    private String[] gerarLinha(PropostaMinterDinter p) {
        AreaAvaliacao area = p.getPrograma().getAreaConhecimento().getAreaAvaliacao();

        String coordenadorPromotoraNome = p.getCoordenadorPromotora() != null
                ? p.getCoordenadorPromotora().getNome() : " - ";
        String coordenadorPromotoraId = p.getCoordenadorPromotora() != null
                ? p.getCoordenadorPromotora().getIdentificador() : " - ";

        String coordenadorReceptoraNome = ValidatorUtil.isNotEmpty(p.getCoordenadorReceptora())
                ? p.getCoordenadorReceptora().getNome() : " - ";
        String coordenadorReceptoraId = ValidatorUtil.isNotEmpty(p.getCoordenadorReceptora())
                ? p.getCoordenadorReceptora().getIdentificador() : " - ";

        return new String[]{
                Long.toString(p.getNumeroProposta()),
                Long.toString(p.getAnoProposta()),
                p.getPrograma().getNome(),
                p.getPrograma().getCodigo(),
                area.getNome(),
                p.getIesPromotora().getSgInstituicaoEnsino(),
                p.getIesPromotora().getNmPessoa(),
                coordenadorPromotoraNome,
                coordenadorPromotoraId,
                p.getIesReceptora().getSgInstituicaoEnsino(),
                p.getIesReceptora().getNmPessoa(),
                coordenadorReceptoraNome,
                coordenadorReceptoraId,
                p.getSituacao().getTipo().getNome(),
                p.getTipo().toString(),
                parecerAvaliacao(p.getId()),
                parecerReconsideracao(p)
        };
    }

	/**
	 * Responsável por visualizar uma proposta
	 * @throws SQLException
	 * @throws IOException
	 * @throws ConfiguracaoAmbienteException
	 *
	 * @throws Exception
	 */
	public void visualizar() throws ArqException, ConfiguracaoAmbienteException {
		long idProposta = getParameterLong("idProposta");
		getGenericDao().checkExitencia(PropostaMinterDinter.class, idProposta);
		objView = recuperarDadosProposta(new PropostaMinterDinter(idProposta));

	}

	/**
	 * Responsável por visualizar uma proposta
	 *
	 * @param proposta
	 * @throws SQLException
	 * @throws IOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String visualizar(PropostaMinterDinter proposta) throws ArqException, ConfiguracaoAmbienteException {
		return visualizar(proposta, false);
	}

	/**
	 * Responsável por visualizar uma proposta
	 *
	 * @param proposta
	 * @throws SQLException
	 * @throws IOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String visualizar(PropostaMinterDinter proposta,boolean publica) throws ArqException, ConfiguracaoAmbienteException {

		objView = recuperarDadosProposta(proposta);
		if (objView.isProjetoAntigo())
			return visualizarProjetosAntigos(publica);
		else
			return visualizarProjetosNovos(publica);
	}

	private String visualizarProjetosAntigos (boolean publico) throws ConfiguracaoAmbienteException {

		if(publico)
			return redirect(VISUALIZAR_PUBLIC);
		else
			return redirect(VISUALIZAR);
	}

	private String visualizarProjetosNovos(boolean publico) throws ConfiguracaoAmbienteException {

		if (!publico)
			return redirect(VISUALIZAR_NOVOS_PROJETOS);
		else
			return redirect(VISUALIZAR_NOVOS_PROJETOS_PUBLICO);
	}

	/**
	 * Método responsável na recuperação de dados de proposta Minter/Dinter
	 *
	 * @param proposta
	 * @return
	 * @throws DAOException
	 * @throws SQLException
	 * @throws IOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public PropostaMinterDinter recuperarDadosProposta(PropostaMinterDinter proposta) throws DAOException{
		PropostaMinterDinter projeto = null;
		if (dao.isProjetoAntigoByPropostaMinterDinter(proposta.getId())){
			projeto = dao.findProjetadaById(proposta.getId());
			projeto.setHistorico(getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoByProjeto(proposta.getId()));
			projeto.setDocumentos(getGenericDao().findByField(DocumentoMinterDinter.class, "proposta.id", proposta.getId()));
			projeto.setArquivosReconsideracao(dao.findArquivosReconsideracaoByProjeto(proposta.getId()));
		} else {
			projeto = carregarDadosProjeto(proposta);
			carregarDocumentosProjeto(projeto);
			carregarHistoricoProjeto(projeto);
		}

		if (projeto.getHistorico() != null) {
			List<PropostaSituacaoMinterDinter> historico = new ArrayList<>();

			for (PropostaSituacaoMinterDinter sit : projeto.getHistorico()) {
				if (!(sit.getTipo().isDiligenciaTecnicaCriada() || sit.getTipo().isDiligenciaTecnicaResposta())) {
					historico.add(sit);
				}
			}

			projeto.setHistorico(historico);

		}

		return projeto;
	}

	/**
	 * Método responsável pela geração de relatório
	 *
	 * @param projeto
	 * @param publico
	 * @return
	 * @throws IOException
	 * @throws SQLException
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String gerarRelatorio(PropostaMinterDinter projeto, boolean publico) throws DAOException, SQLException, IOException, NegocioException {

		if(result != null && !result.isDone()){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}

		obj = projeto;

		arquivo = null;
		erroRelatorio = false;
		result = gerador.gerarRelatorio(projeto);

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");

		if (publico)
			return redirect(RELATORIO_PUBLICO);
		else
			return redirect(RELATORIO);
	}

	public String gerarRelatorioView(boolean publico) throws DAOException, NegocioException, SQLException, IOException {
		return gerarRelatorio(objView, publico);
	}

	public String gerarRelatorioView() throws DAOException, NegocioException, SQLException, IOException {

		long idProjeto = getParameterLong("idProjeto");
		getGenericDao().checkExitencia(PropostaMinterDinter.class, idProjeto);

		if(result != null && !result.isDone()){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}

		arquivo = null;

		result = gerador.gerarRelatorio(new PropostaMinterDinter(idProjeto));

		addMensagemAviso("O relatório solicitado está sendo gerado, por favor aguarde. Pode demorar alguns minutos dependendo da quantidade de páginas a serem geradas.");

		return null;
	}

	/**
	 * Indica a realização do relatório
	 *
	 * @return
	 * @throws Exception
	 */
    public boolean isRelatorioPronto() throws GerarRelatorioException {
        if (arquivo != null) {
            return true;
        }

        if (result != null && result.isDone()) {
            try {
                arquivo = result.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                erroRelatorio = true;
                result = null;
                throw new GerarRelatorioException("A thread foi interrompida ao obter o relatório", e);
            } catch (ExecutionException e) {
                erroRelatorio = true;
                result = null;
                throw new GerarRelatorioException("Erro ao obter o arquivo do relatório", e);
            }

            erroRelatorio = false;
            result = null;
            return true;
        }
        return false;
    }

    public String getConceitoCurso() {
        for (Curso c : objView.getPrograma().getCursos()) {
            if (objView.getTipo().isTipoMestrado() || objView.getTipo().isTipoDoutorado()) {
                return c.getCsConceito();
            }
        }
        return null;
    }

	public String getDataRecomendacao(){
		return StringUtil.formataData(getDao(ProgramaDao.class).findDataRecomendacao(objView.getPrograma().getId()));
	}

	/**
	 * Responsável por retornar as áreas de avaliação ativa
	 *
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}


	public List<SelectItem> getComboSituacao() {
		List<TipoSituacaoProjeto> tipos = new ArrayList<>();

		if (ValidatorUtil.isNotEmpty(situacoes))
			tipos.addAll(situacoes);
		else
			tipos.addAll(getGenericDao().findAll(TipoSituacaoProjeto.class, "nome", "ASC"));

		return toSelectItens(tipos, "id", "nome");
	}

	public List<SelectItem> getCalendarios(){
		return toSelectItens(getDao(CalendarioMinterDinterDao.class).findGeral(null, 0, null, null, null), "id", "denominacao");
	}
	/**
	 * Método responsável pela exibição de histórico
	 *
	 * @return
	 */
	public boolean exibirHistorico(){
		return (getUsuarioLogado() != null && (getUsuarioLogado().isUsuarioInGrupo(Grupo.getGrupoDAV()) || (getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA)));
	}


    public String cancelarPropostasSelecionadas() throws DAOException {
        if (ValidatorUtil.isEmpty(justificativaCancelamento)) {
            addMensagemErro("A justificativa é obrigatória.");
            return null;
        }

        List<PropostaMinterDinter> selecionadas = new ArrayList<>();

        for (Map.Entry<PropostaMinterDinter, Boolean> entry : checkedPropostasMinterDinter.entrySet()) {
            if (Boolean.TRUE.equals(entry.getValue())) {
                selecionadas.add(entry.getKey());
            }
        }

        if (selecionadas.isEmpty()) {
            addMensagemErro("Selecione ao menos uma proposta para cancelar.");
            return null;
        }

        for (PropostaMinterDinter proposta : selecionadas) {
            processador.atualizarSituacao(proposta, TipoSituacaoProjeto.PROPOSTA_CANCELADA, TipoSituacaoProjeto.getCancelamento(),  justificativaCancelamento);
        }

        addMensagemInformacao("Proposta(s) cancelada(s) com sucesso.");
        justificativaCancelamento = "";
        return redirect(CONSULTA);
    }

    @Override
	public String cancelar() {
		return redirect(CONSULTA);
	}

	public boolean isCheckNumeroAno() {
		return checkNumeroAno;
	}

	public void setCheckNumeroAno(boolean checkNumeroAno) {
		this.checkNumeroAno = checkNumeroAno;
	}

	public boolean isCheckPrograma() {
		return checkPrograma;
	}

	public void setCheckPrograma(boolean checkPrograma) {
		this.checkPrograma = checkPrograma;
	}

	public boolean isCheckIesPromotora() {
		return checkIesPromotora;
	}

	public void setCheckIesPromotora(boolean checkIesPromotora) {
		this.checkIesPromotora = checkIesPromotora;
	}

	public boolean isCheckIesReceptora() {
		return checkIesReceptora;
	}

	public void setCheckIesReceptora(boolean checkIesReceptora) {
		this.checkIesReceptora = checkIesReceptora;
	}

	public boolean isDisabledSituacao() {
		return disabledSituacao;
	}

	public void setDisabledSituacao(boolean disabledSituacao) {
		this.disabledSituacao = disabledSituacao;
	}


	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckCalendario() {
		return checkCalendario;
	}

	public void setCheckCalendario(boolean checkCalendario) {
		this.checkCalendario = checkCalendario;
	}

	public CalendarioEvento getCalendario() {
		return calendario;
	}

	public void setCalendario(CalendarioEvento calendario) {
		this.calendario = calendario;
	}

	public TipoSituacaoProjeto getSituacao() {
		return situacao;
	}

	public void setSituacao(TipoSituacaoProjeto situacao) {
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

	public boolean isOperacao() {
		return operacao;
	}

	public void setOperacao(boolean operacao) {
		this.operacao = operacao;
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


	public String getTextoOperacao() {
		return textoOperacao;
	}

	public void setTextoOperacao(String textoOperacao) {
		this.textoOperacao = textoOperacao;
	}

	public int getQteTotalPropostas() {
		return qteTotalPropostas;
	}

	public void setQteTotalPropostas(int qteTotalPropostas) {
		this.qteTotalPropostas = qteTotalPropostas;
	}

	public Map<InstituicaoEnsino, List<PropostaMinterDinter>> getMapaPropostas() {
		return mapaPropostas;
	}

	public void setMapaPropostas(
			Map<InstituicaoEnsino, List<PropostaMinterDinter>> mapaPropostas) {
		this.mapaPropostas = mapaPropostas;
	}

	public ConsultadorMinterDinter getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorMinterDinter consultador) {
		this.consultador = consultador;
	}

	public List<TipoSituacaoProjeto> getSituacoes() {
		return situacoes;
	}

	public void setSituacoes(List<TipoSituacaoProjeto> situacoes) {
		this.situacoes = situacoes;
	}


	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public TipoMinterDinter getTipo() {
		return tipo;
	}

	public void setTipo(TipoMinterDinter tipo) {
		this.tipo = tipo;
	}


	public boolean isCoordenadorArea(){
		return getUsuarioLogado().coordenadorArea() && getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}

	public boolean isExibirColunaEmDiligencia() {
		return exibirColunaEmDiligencia;
	}

	public void setExibirColunaEmDiligencia(boolean exibirColunaEmDiligencia) {
		this.exibirColunaEmDiligencia = exibirColunaEmDiligencia;
	}

	public Future<SucupiraTempFile> getResult() {
		return result;
	}

	public void setResult(Future<SucupiraTempFile> result) {
		this.result = result;
	}

	public boolean isErroRelatorio() {
		return erroRelatorio;
	}

	public void setErroRelatorio(boolean erroRelatorio) {
		this.erroRelatorio = erroRelatorio;
	}

	public boolean isCheckModalidade() {
		return checkModalidade;
	}

	public void setCheckModalidade(boolean checkModalidade) {
		this.checkModalidade = checkModalidade;
	}

	public ProgramaModalidade getModalidade() {
		return modalidade;
	}

	public void setModalidade(ProgramaModalidade modalidade) {
		this.modalidade = modalidade;
	}

	public Map<PropostaMinterDinter, Boolean> getCheckedPropostasMinterDinter() {
		return checkedPropostasMinterDinter;
	}

	public void setCheckedPropostasMinterDinter(Map<PropostaMinterDinter, Boolean> checkedPropostasMinterDinter) {
		this.checkedPropostasMinterDinter = checkedPropostasMinterDinter;
	}


	public boolean isUsuarioPerfilDav() {
		return usuarioPerfilDav;
	}

	public void setUsuarioPerfilDav(boolean usuarioPerfilDav) {
		this.usuarioPerfilDav = usuarioPerfilDav;
	}

	public List<PropostaMinterDinter> getDiligencias() {
		return diligencias;
	}

	public void setDiligencias(List<PropostaMinterDinter> diligencias) {
		this.diligencias = diligencias;
	}

    public boolean isDisabledPrograma() {
        return disabledPrograma;
    }

    public boolean isExibirModalidade() {
        return exibirModalidade;
    }

    public boolean isDisabledAreaAvaliacao() {
        return disabledAreaAvaliacao;
    }

    public void setDisabledAreaAvaliacao(boolean disabledAreaAvaliacao) {
        this.disabledAreaAvaliacao = disabledAreaAvaliacao;
    }

    /**
     * Método responsável por recuperar as áreas de avaliação restringidas
     *
     * @return
     */
    public Collection<SelectItem> getAreasRestringidas() {
        return toSelectItens(CollectionUtil.toList(areas) , "id", "nome");
    }

    /**
     * Recupera todas as modalidades existentes
     *
     * @return
     */
    public Collection<SelectItem> getModalidades() {
        return toSelectItens(getGenericDao().findAll(ProgramaModalidade.class, "nome", "ASC"), "id", "nome");
    }

    public void setExibirModalidade(boolean exibirModalidade) {
        this.exibirModalidade = exibirModalidade;
    }

    public void setDisabledPrograma(boolean disabledPrograma) {
        this.disabledPrograma = disabledPrograma;
    }

    public String getJustificativaCancelamento() {
        return justificativaCancelamento;
    }

    public void setJustificativaCancelamento(String justificativaCancelamento) {
        this.justificativaCancelamento = justificativaCancelamento;
    }

    public boolean isDisableSituacao() {
        return disableSituacao;
    }

    public void setDisableSituacao(boolean disableSituacao) {
        this.disableSituacao = disableSituacao;
    }

    public boolean isExibirSituacao() {
        return exibirSituacao;
    }

    public void setExibirSituacao(boolean exibirSituacao) {
        this.exibirSituacao = exibirSituacao;
    }

    public boolean isDisableCheckPeriodo() {
        return disableCheckPeriodo;
    }

    public void setDisableCheckPeriodo(boolean disableCheckPeriodo) {
        this.disableCheckPeriodo = disableCheckPeriodo;
    }

    public PeriodoAvaliacao getPeriodo() {
        return periodo;
    }

    public void setPeriodo(PeriodoAvaliacao periodo) {
        this.periodo = periodo;
    }

    public boolean isExibirIesCombo() {
        return exibirIesCombo;
    }

    public void setExibirIesCombo(boolean exibirIesCombo) {
        this.exibirIesCombo = exibirIesCombo;
    }

    public boolean isCheckIes() {
        return checkIes;
    }

    public void setCheckIes(boolean checkIes) {
        this.checkIes = checkIes;
    }

    public boolean isDisableIes() {
        return disableIes;
    }

    public void setDisableIes(boolean disableIes) {
        this.disableIes = disableIes;
    }
}