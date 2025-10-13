package br.gov.capes.sucupira.minter_dinter.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.Grupo;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.TipoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dao.CalendarioMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.DocumentoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaSituacaoMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.ProjetoMinterDinterAntigo;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaSituacaoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorRelatorioProjetoMinterDinter;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;
import br.gov.capes.sucupirabase.seguranca.acesso.Modulo;

/**
 * Entidade responsável pelos dados do consultador de proposta Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
@Named
@SessionScoped
public class ConsultadorPropostaMinterDinterMBean extends AbstractProjetoMinterDinterMBean{
	
	private final static String CONSULTA = "/gestao_minter_dinter/proposta/consultaPropostas.xhtml";
		
	private final static String VISUALIZAR = "/gestao_minter_dinter/views/viewProposta.xhtml";

	private final static String VISUALIZAR_PUBLIC = "/public/minter_dinter/viewProposta";
	
	private final static String VISUALIZAR_NOVOS_PROJETOS = "/gestao_minter_dinter/viewProjetoMinterDinter";
	
	private final static String VISUALIZAR_DETALHES_EXECUCAO_PROJETOS = "/gestao_minter_dinter/views/viewExecucaoProjeto";
	
	private final static String VISUALIZAR_NOVOS_PROJETOS_PUBLICO = "/public/minter_dinter/viewProjetoMinterDinter";
	
	private final static String RELATORIO = "/gestao_minter_dinter/cadastro/gerarRelatorio";
	
	private final static String RELATORIO_PUBLICO = "/public/minter_dinter/gerarRelatorio";
	
	private final static String RELATORIO_VIEW = "/gestao_minter_dinter/cadastro/gerarRelatorioView";
	
	private final static String RELATORIO_PUBLICO_VIEW = "/public/minter_dinter/gerarRelatorioView";
	
	/** Responsável pelas consultas referentes a proposta Minter/Dinter */
	@Inject
	private PropostaMinterDinterDao dao;
	
	/** Representa consultador do Minter/Dinter */
	private ConsultadorMinterDinter consultador;
	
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
	private boolean checkProposta;
	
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

	/** Indica se será desabilitado a instituição de ensino promotora da consulta */
	private boolean disabledIesPromotora;
	
	/** Indica se será desabilitado a Instituição de Ensino receptora da consulta */
	private boolean disabledIesReceptora;
	
	/** Indica se será desabilitado o programa da consulta */
	private boolean disabledPrograma;
	
	/** Indica se será desabilitado as informações de documento da consulta */
	private boolean disabledDocumentos;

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

	/** Indica a exibição do tipo de relatório de proposta */
	private boolean exibirTipoRelatorio;

	/** Representa a exibição de relatório */
	private String tipoExibicaoRelatorio;

	/** Indica a exibição de Instituição de Ensino */
	private boolean exibirIes;

	/** Indica a exibição de programa de pós-graduação */
	private boolean exibirPrograma;

	/** Indica a exibição de calendário do período da proposta */
	private boolean exibirCalendario;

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
	private Map<Long, Map<String, Object>> mapaDadosFichaComissao;
	
	/** Representa um mapa de fichas referente a reconsideração Minter/Dinter */
	private Map<PropostaMinterDinter, Map<String, Object>> mapaDadosFichaReconsideracao;
	
	/** Responsável por armazenar as propostas que foram marcadas para estorno */
	private Map<PropostaMinterDinter, Boolean> checkedPropostasMinterDinter;
	
	/** Indica a exibição de avaliação */
	private boolean exibirAvaliacao;
	
	private boolean exibirColunaEmDiligencia;
	
	private boolean paginarConsulta;

	private List<PropostaMinterDinter> diligencias;

	private List<PropostaSituacaoMinterDinter> diligenciasSituacao;

	/** Processador responsável pela geração de relatórios referentes a Projeto Minter/Dinter */
	@EJB
	private ProcessadorRelatorioProjetoMinterDinter gerador;
	
	/** Responsável pelas validações de regra de negócio de proposta Minter/Dinter */
	@EJB
	private ProcessadorPropostaMinterDinter processador;
	
	/** Representa uma lista de arquivos */
	private Future<SucupiraTempFile> result;

	/** Representa um arquivo */
	private SucupiraTempFile arquivo;
	
	/** Indica se o ocorreu erro na geração do relatório */
	private boolean erroRelatorio;

	/** Indica se a quantidade de dias de prazo para reconsideração */
	private Integer nrMaximoDiasReconsideracao;
	
	private boolean isExisteDiligenciaProposta;
	
	private String justificativaDiligencia;
	
	/** Responsável por validar as informações de CPF e Senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	private boolean usuarioPerfilDav;
	
	private boolean exibirProjetoAprovadoAntigo;
	
	private String descricaoExecucao;
	
	private boolean emDiligencia;
	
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
		
		instituicoesEnsinoReceptora = new ArrayList<InstituicaoEnsino>();
		instituicoesEnsinoPromotora = new ArrayList<InstituicaoEnsino>(); 
		
		checkNumeroAno = false;
		checkPrograma = false;
		checkCalendario = false;
		checkSituacao = false;
		checkPeriodo = false;
		checkIesPromotora = false;
		checkIesReceptora = false;
		checkPeriodo = false;
		checkCalendario = false;
		checkAreaAvaliacao = false;
		checkTipo = false;
		checkModalidade = false;
		
		disabledSituacao = false;
		disabledAreaAvaliacao = false;
		disabledIesPromotora = false;
		disabledIesReceptora = false;
		disabledDocumentos = false;
		disabledPrograma = false;
		
		resetFiltrosConsulta();
		
		mapaPropostas = new HashMap<>();
		
		situacoes = new ArrayList<TipoSituacaoProjeto>();
		areas = new ArrayList<AreaAvaliacao>();

		exibirAvaliacao = true;
		exibirColunaEmDiligencia = false;
		
		exibirIes = true;
		exibirPrograma = true;
		exibirTipoRelatorio = false;
		exibirCalendario = true;
		exibirModalidade = true;
		tipoExibicaoRelatorio = "html";

		mapaDadosFichaComissao = new HashMap<Long, Map<String, Object>>();
		
		result = null;
		erroRelatorio = false;
		nrMaximoDiasReconsideracao = null;
		
		checkedPropostasMinterDinter = new HashMap<PropostaMinterDinter, Boolean>();
		
		isExisteDiligenciaProposta = false;
		justificativaDiligencia = null;
		
		paginarConsulta = true;
		
		usuarioPerfilDav = getUsuarioLogado().isUsuarioDav();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(CONSULTA);
		
	}

	private void resetFiltrosConsulta() {
		numeroConsulta = null;
		anoConsulta = null;
		iesPromotoraConsulta = new ArrayList<InstituicaoEnsino>();
		iesReceptoraConsulta = new ArrayList<InstituicaoEnsino>();
		nomeProgramaConsulta = null;
		areasConsulta = new ArrayList<AreaAvaliacao>();
		situacoesConsulta = new ArrayList<TipoSituacaoProjeto>();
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

	public String redirectConsulta() throws Exception{
		return iniciarConsulta(false,true,true);
	}
	
	public String iniciarConsulta() throws Exception{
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
	public String iniciarConsulta(boolean consultar,boolean exibirTipoRelatorio, boolean reset) throws Exception{
		
		if(reset)
			reset();
		
		this.exibirTipoRelatorio = exibirTipoRelatorio;
		
		if(consultar)
			return consultar();
		
		else return redirect(CONSULTA);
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
		if (paginarConsulta)
			setPaginacao(new PaginacaoListagem(1));
		
		if(checkNumeroAno){
			if(ValidatorUtil.isEmpty(obj.getNumeroProposta()) && ValidatorUtil.isEmpty(obj.getAnoProposta())){
				listaMensagens.addErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Número ou Ano");
			}
			if (ValidatorUtil.isNotEmpty(obj.getNumeroProposta()))
				numeroConsulta = obj.getNumeroProposta();
			
			if (ValidatorUtil.isNotEmpty(obj.getAnoProposta()))
				anoConsulta = obj.getAnoProposta();
		}

		if (checkIesPromotora){
			if (ValidatorUtil.validateRequiredFiltroBusca(obj.getIesPromotora(), "Instituição de Ensino Promotora", listaMensagens))
				iesPromotoraConsulta.add(obj.getIesPromotora());
		} else if (exibirComboIesPromotora) {
			iesPromotoraConsulta.addAll(instituicoesEnsinoPromotora);
		}
		
		if (checkIesReceptora){
			if (ValidatorUtil.validateRequiredFiltroBusca(obj.getIesReceptora(), "Instituição de Ensino Receptora", listaMensagens))
				iesReceptoraConsulta.add(obj.getIesReceptora());
		} else if (exibirComboIesReceptora) {
			iesReceptoraConsulta.addAll(instituicoesEnsinoReceptora);
		}
		
		if(checkPrograma && ValidatorUtil.validateRequiredFiltroBusca(obj.getPrograma().getNome(), "Programa", listaMensagens)){
			nomeProgramaConsulta = obj.getPrograma().getNome();
		}
		
		if(checkSituacao){
			if (ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação" , listaMensagens))
				situacoesConsulta.add(situacao);
		} else if (ValidatorUtil.isNotEmpty(situacoes))
			situacoesConsulta.addAll(situacoes);
		
		if(checkTipo && ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo Projeto", listaMensagens))
			tipoMinterDinterConsulta = tipo.getId();
		
		if(checkAreaAvaliacao){
			if(ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", listaMensagens)){
				areasConsulta.add(areaAvaliacao);
			}
		} else if (ValidatorUtil.isNotEmpty(areas))
			areasConsulta.addAll(areas);
		
		if (checkModalidade){
			if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", listaMensagens))
				modalidadeConsulta = modalidade.getId();
		}
		
		if (checkCalendario){
			if (ValidatorUtil.validateRequiredFiltroBusca(calendario, "Calendário", listaMensagens))
				calendarioConsulta = calendario.getId();
		}
		
		if(checkPeriodo 
				&& ValidatorUtil.validaDatasNoPeriodoInformado(dataInicial, dataFinal, "Período da Solicitação", listaMensagens)
				&& ValidatorUtil.validaOrdemTemporalDatas(dataInicial, dataFinal, true, "Período da Solicitação", listaMensagens)){
			
			dataInicialConsulta = dataInicial;
			dataFinalConsulta= dataFinal;
			
		}
		
		addMensagens(listaMensagens);
		
		return listaMensagens.isEmpty();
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
			e.printStackTrace();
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
	 * @param resultado
	 */
	private void processarConsulta() {

		List<Long> idsProp = new ArrayList<Long>();
		
		for(List<PropostaMinterDinter> projetos : mapaPropostas.values())
			idsProp.addAll(SucupiraUtil.getIdsObjetos(projetos));
		
		qteTotalPropostas = idsProp.size();
		
		if (exibirAvaliacao && (idsProp != null && !idsProp.isEmpty())){
			mapaDadosFichaComissao = dao.findNotaAprovacaoByPropostas(idsProp,null);
			mapaDadosFichaReconsideracao = dao.findReconsideracaoByProjetosMinterDinter(idsProp);
		}
	}
	
	public String selecionar(PropostaMinterDinter proposta) throws Exception {
		obj = recuperarDadosProposta(proposta);
		consultador.recuperarDadosProposta();
		carregarListaDiligenciasTecnicas();
		//carregarDiligenciaTecnica();
		return consultador.finalizarConsulta();
	}
	
	/**
	 * Método responsável por recuperar a ficha de nota de aprovação 
	 * 
	 * @param idProposta
	 * @return
	 */
	public String parecerAvaliacao(Long idProposta){
		
		String notaM = "-";
		String notaD = "-";
		String conceito = "-";
		
		if (mapaDadosFichaComissao.containsKey(idProposta)){
			if (ValidatorUtil.isNotEmpty(mapaDadosFichaComissao.get(idProposta).get("preenchimentoFichaId"))) {
				
				if ((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiMestrado"))
					notaM = (boolean) mapaDadosFichaComissao.get(idProposta).get("preenchimentoFichaAprovada") ? "SIM" : "NÃO";
				
				if ((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiDoutorado"))
					notaD = (boolean) mapaDadosFichaComissao.get(idProposta).get("preenchimentoFichaAprovadaDoutorado") ? "SIM" : "NÃO";
			}
		
			if (((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiMestrado")) && ((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiDoutorado")))
				conceito = notaM+"/"+notaD;
			else if (((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiMestrado")) && !((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiDoutorado")))
				conceito = notaM;
			else if (!((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiMestrado")) && ((boolean) mapaDadosFichaComissao.get(idProposta).get("possuiDoutorado")))
				conceito = notaD;
		}

		return conceito;
	}
	
	/**
	 * Método responsável por recuperar o conceito da reconsideração do projeto
	 * 
	 * @param projeto
	 * @return
	 */
	public String parecerReconsideracao(PropostaMinterDinter projeto){
		String notaM = "-";
		String notaD = "-";
		String conceito = "-";
		
		if (mapaDadosFichaReconsideracao.containsKey(projeto)){
			if (ValidatorUtil.isNotEmpty(mapaDadosFichaReconsideracao.get(projeto))){
				if(projeto.getTipo().isMestrado())
					notaM = (boolean) mapaDadosFichaReconsideracao.get(projeto).get("aprovadaMestrado") ? "SIM" : "NÃO";
				
				if(projeto.getTipo().isDoutorado())
					notaD = (boolean) mapaDadosFichaReconsideracao.get(projeto).get("aprovadaDoutorado") ? "SIM" : "NÃO";
			}
			
			if (projeto.getTipo().isMestrado() && projeto.getTipo().isDoutorado())
				conceito = notaM+"/"+notaD;
			else if (projeto.getTipo().isMestrado() && !projeto.getTipo().isDoutorado())
				conceito = notaM;
			else if (!projeto.getTipo().isMestrado() && projeto.getTipo().isDoutorado())
				conceito = notaD;
		}

		return conceito;
	}
	
	/**
	 * Método responsável pela geração de relatório xls
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	private String gerarXLS() throws NegocioException{
		
		
		List<String[]> linhas = new ArrayList<String[]>();
		linhas.add(new String[]{"Número","Ano", "Nome do Programa", "Código do Programa" , " Área de Avaliação"," Sigla Instituição Ensino Promotora" , " Instituição de Ensino Promotora",
				" Coordenador Instituição de Ensino Promotora", "Documento Coordenador Promotora", "Sigla Instituição Ensino Receptora"," Instituição de Ensino Receptora",
				" Coordenador Instituição de Ensino Receptora", "Documento Coordenador Receptora", " Situação","Tipo"," Aprovado pela Comissão?  (Avaliação)", "Aprovado pela Comissão?  (Reconsideração)"});
		

		for(InstituicaoEnsino ies : mapaPropostas.keySet()){
			
			List<PropostaMinterDinter> propostasIES = mapaPropostas.get(ies);
			for(PropostaMinterDinter p : propostasIES ){
				
				AreaAvaliacao area = p.getPrograma().getAreaConhecimento().getAreaAvaliacao();
				linhas.add(new String [] {Long.toString(p.getNumeroProposta()),
										  Long.toString(p.getAnoProposta()),
										  p.getPrograma().getNome(),
										  p.getPrograma().getCodigo(),
										  area.getNome(),
										  p.getIesPromotora().getSgInstituicaoEnsino(),
										  p.getIesPromotora().getNmPessoa(),
										  p.getCoordenadorPromotora() != null ? p.getCoordenadorPromotora().getNome() : " - ",
										  p.getCoordenadorPromotora() != null ? p.getCoordenadorPromotora().getIdentificador() : " - ",
										  p.getIesReceptora().getSgInstituicaoEnsino(),
										  p.getIesReceptora().getNmPessoa(),
										  ValidatorUtil.isNotEmpty(p.getCoordenadorReceptora()) ? p.getCoordenadorReceptora().getNome() : " - ",
										  ValidatorUtil.isNotEmpty(p.getCoordenadorReceptora()) ? p.getCoordenadorReceptora().getIdentificador() : " - ",
										  p.getSituacao().getTipo().getNome(),
										  p.getTipo().toString(),
										  parecerAvaliacao(p.getId()),
										  parecerReconsideracao(p)});
			}
		}

		try {
			return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
		} catch (IOException e) {
			e.printStackTrace();
			throw new NegocioException("Ocorreu um erro na geração do relatório xls.");
		}
		
	}
	
	/**
	 * Responsável por visualizar uma proposta
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 * 
	 * @throws Exception
	 */
	public void visualizar() throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{

		long idProposta = getParameterLong("idProposta");
		boolean isPublico = getParameterBoolean("publico"); 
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
	public String visualizar(PropostaMinterDinter proposta) throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{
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
	public String visualizar(PropostaMinterDinter proposta,boolean publica) throws ArqException, ConfiguracaoAmbienteException, IOException, SQLException{

		objView = recuperarDadosProposta(proposta);
		if (objView.isProjetoAntigo())
			return visualizarProjetosAntigos(proposta, publica);
		else
			return visualizarProjetosNovos(proposta,publica);
	}
	
	private String visualizarProjetosAntigos (PropostaMinterDinter projeto, boolean publico) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		if(publico)
			return redirect(VISUALIZAR_PUBLIC);
		else
			return redirect(VISUALIZAR);
	}
	
	private String visualizarProjetosNovos(PropostaMinterDinter projeto, boolean publico) throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		
		if (!publico)			
			return redirect(VISUALIZAR_NOVOS_PROJETOS);
		else
			return redirect(VISUALIZAR_NOVOS_PROJETOS_PUBLICO);
	}
	
	/**
	 * 21/11/24 - Redmine 66148 - Visualizar dados do projeto. Discentes.
	 * 
	 * */
	public void visualizarExecucaoProjeto(PropostaMinterDinter proposta) throws DAOException {
		
		recuperarDadosProposta(proposta);
		for (ProjetoMinterDinterAntigo projetoMinterDinterAntigo : proposta.getProjetosAntigosPromotor()) {
			descricaoExecucao = projetoMinterDinterAntigo.getDescricaoExecucao();
		}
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
			this.verficarProjetoAprovadoAntigo(projeto.getProjetosAntigosPromotor());
		}

		if (projeto.getHistorico() != null) {
			List<PropostaSituacaoMinterDinter> historico = new ArrayList<PropostaSituacaoMinterDinter>();

			for (PropostaSituacaoMinterDinter sit : projeto.getHistorico()) {
				if (!(sit.getTipo().isDiligenciaTecnicaCriada() || sit.getTipo().isDiligenciaTecnicaResposta())) {
					historico.add(sit);
				}
			}

			projeto.setHistorico(historico);

		}

		return projeto;
	}

	public boolean verficarProjetoAprovadoAntigo(List<ProjetoMinterDinterAntigo> projetosAntigosPromotor){
		
		for (ProjetoMinterDinterAntigo projetoMinterDinterAntigo : projetosAntigosPromotor) {
			exibirProjetoAprovadoAntigo = projetoMinterDinterAntigo.isProjetoAprovado();
			descricaoExecucao	= projetoMinterDinterAntigo.getDescricaoExecucao();
		}
		
		return exibirProjetoAprovadoAntigo;
	}
	
	private void carregarListaDiligenciasTecnicas(){

		obj.setDocumentos(new ArrayList<DocumentoMinterDinter>());
		isExisteDiligenciaProposta = false;
		justificativaDiligencia = null;
		diligenciasSituacao = new ArrayList<PropostaSituacaoMinterDinter>();
		List<Long> tipos = new ArrayList<>();
		tipos.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_CRIACAO);
		tipos.add(TipoSituacaoProjeto.DILIGENCIA_TECNICA_JUSTIFICATIVA_RESPOSTA);
        diligenciasSituacao = getDao(PropostaSituacaoMinterDinterDao.class).findHistoricoWithDocumentoByProjetoAndTipos(obj.getId(), tipos);

	}
	private void carregarDiligenciaTecnica() {
		obj.setDocumentos(new ArrayList<DocumentoMinterDinter>());
		isExisteDiligenciaProposta = false;
		justificativaDiligencia = null;
		
		Map<Long, DocumentoMinterDinter> anexos = getDao(DocumentoMinterDinterDao.class).findMapaAnexosByProjeto(obj.getId());
		
		for(Long doc : anexos.keySet()) {
			if(doc != TipoDocumento.DILIGENCIA_TECNICA_PCI)
				obj.getDocumentos().add(anexos.get(doc));
			else
				obj.setDocDiligecia(anexos.get(doc));
		}
		
		for(PropostaSituacaoMinterDinter sit : obj.getHistorico()) {
			if(sit.getTipo().isEmDiligenciaTecnica()) {
				isExisteDiligenciaProposta = true;
				justificativaDiligencia = sit.getDescricao();
			}
		}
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
	
	public String paginaRelatorioView(){
		if (ValidatorUtil.isNotEmpty(getUsuarioLogado()) && ValidatorUtil.isNotEmpty(getModuloObjAtual()))
			return RELATORIO_VIEW;
		else if (ValidatorUtil.isNotEmpty(getUsuarioPublico()))
			return RELATORIO_PUBLICO_VIEW;
		
		return null;
	}
	
	/**
	 * Método responsável pelo download de arquivo
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload(){

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out;
		try {
			out = getCurrentResponse().getOutputStream();
			byte[] buf = new byte[8192];
			
			InputStream is = new FileInputStream(arquivo);
			
			int c = 0;
			
			while ((c = is.read(buf, 0, buf.length)) > 0) {
				out.write(buf, 0, c);
				out.flush();
			}
			
			is.close();
			
			String nome = "projeto_minter_dinter";
			
			if (obj != null)
				nome += "_"+ obj.getNumeroProposta()+"_"+obj.getAnoProposta();
			
			getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nome + ".pdf\""); 
			
			getFacesContext().responseComplete();
		} catch (IOException e) {
			erroRelatorio = true;
			e.printStackTrace();
		} finally {
			arquivo.delete();
		}

		return null;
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
			} catch (Exception e) {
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
	
	public boolean inibirNome(TipoSituacaoProjeto tipo){
		return ValidatorUtil.isNotEmpty(getUsuarioLogado().getCoordenador()) && getUsuarioLogado().coordenador() 
				&& ValidatorUtil.isNotEmpty(tipo) && tipo.isAnalisadaCtc();
	}
	
	public String projetoEmDiligenciaTecnica(PropostaMinterDinter proposta) throws DAOException{
		
		List<PropostaSituacaoMinterDinter> sitDiligencia = getGenericDao().findByFields(PropostaSituacaoMinterDinter.class, 
				new String[]{"proposta.id","tipo.id"}, new Object[]{proposta.getId(),TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA});
		
		if (ValidatorUtil.isNotEmpty(sitDiligencia))
			return "SIM";
		
		return "NÃO";
	}
	
	public String projetoEmDiligenciaDocumental(PropostaMinterDinter proposta) throws DAOException{
		
		if (proposta.getSituacao().getTipo().isEmDiligenciaDocumental() || proposta.getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria())
			return "SIM";
		
		return "NÃO";
	}
	
	public boolean emDiligenciaTecnica(PropostaMinterDinter proposta) throws DAOException {

		List<PropostaSituacaoMinterDinter> sitDiligencia = getGenericDao().findByFields(
				PropostaSituacaoMinterDinter.class, new String[] { "proposta.id", "tipo.id" },
				new Object[] { proposta.getId(), TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA });

		if (ValidatorUtil.isNotEmpty(sitDiligencia))
			return true;

		return false;

	}

	public boolean emDiligenciaDocumental(PropostaMinterDinter proposta) throws DAOException {

		if (proposta.getSituacao().getTipo().isEmDiligenciaDocumental()
				|| proposta.getSituacao().getTipo().isDiligenciaDocumentalEnviadaProReitoria())
			return true;

		return false;
	}
	
	public String getTituloConceito(){
		if (objView.getTipo().isTipoMestrado())
			return "Conceito do Curso de Mestrado no Programa Promotor:";
		else if (objView.getTipo().isTipoDoutorado())
			return "Conceito do Curso de Doutorado no Programa Promotor:";
		return "Conceito do Curso:";
	}
	
	public String getConceitoCurso(){
		for (Curso c : objView.getPrograma().getCursos()){
			if (objView.getTipo().isTipoMestrado()){
				return c.getCsConceito();
			}else if (objView.getTipo().isTipoDoutorado()){ 
				return c.getCsConceito();
			}
		}
		return null;
	}
	
	public String getDataRecomendacao(){
		return StringUtil.formataData(getDao(ProgramaDao.class).findDataRecomendacao(objView.getPrograma().getId()));
	}
	
	public String getAnoInicioPrograma(){
		Date inicioFuncionamento = getDao(ProgramaDao.class).findDataInicioFuncionamento(objView.getPrograma().getId());
		if (inicioFuncionamento != null)
			return CalendarUtil.getAno(inicioFuncionamento).toString();
		
		return null;
	}
	
	/**
	 * Responsável por retornar as áreas de avaliação ativa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	/**
	 * Método responsável por recuperar as áreas de avaliação restringidas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasRestringidas() throws Exception {
		return toSelectItens(CollectionUtil.toList(areas) , "id", "nome");
	}
	
	/**
	 *Retorna o combo com as instituições disponíveis
	 *
	 * @return
	 */
	public List<SelectItem> getComboIesPromotora() {
		return toSelectItens(instituicoesEnsinoPromotora, "id", "nmPessoa");
	}
	
	/**
	 *Retorna o combo com as instituições disponíveis
	 *
	 * @return
	 */
	public List<SelectItem> getComboIesReceptora() {
		return toSelectItens(instituicoesEnsinoReceptora, "id", "nmPessoa");
	}
	
	public List<SelectItem> getComboSituacao() throws DAOException{
		List<TipoSituacaoProjeto> tipos = new ArrayList<TipoSituacaoProjeto>();
		
		if (ValidatorUtil.isNotEmpty(situacoes))
			tipos.addAll(situacoes);
		else
			tipos.addAll(getGenericDao().findAll(TipoSituacaoProjeto.class, "nome", "ASC"));
		
		return toSelectItens(tipos, "id", "nome");
	}
	
	public List<SelectItem> getComboTipos() throws DAOException{
		return toSelectItens(getGenericDao().findAll(TipoMinterDinter.class), "id", "denominacao");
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

	
	/***
	 * Método responsável por retornar projetos nas situações 'validado tecnicamente' e 'validado tecnicamente com pendência'
	 * para 'homologado pela pró-reitoria'.  
	 * @throws Exception 
	 * 
	 * */
	public String estornar() throws Exception {
		erros = new ListaMensagens();
		if(!confirm.validate(getUsuarioLogado().getPessoaFisica(),erros)){
			if(!erros.isEmpty()){
				addMensagens(erros);
				return null;
			}

		}
		
		for (Entry<PropostaMinterDinter, Boolean> entry : checkedPropostasMinterDinter.entrySet()){
			if (entry.getValue())
				processador.atualizarSituacao(entry.getKey(),TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR);		
		}

		addMensagemInformacao("A proposta foi estornada com sucesso.");
		
		return "";
	}
	
	public String cancelar() {
		
		return redirect(CONSULTA);
	}
	
	/**
	 * Responsável por alterar o tipo de situação 
	 * 
	 * @param tipoSituacao
	 * @param doc
	 * @throws Exception
	 */
	private void alterarSituacao(long tipoSituacao,DocumentoMinterDinter doc) throws Exception{

		if(doc != null && doc.getArquivo() != null)
			processador.atualizarSituacao(obj,tipoSituacao ,doc);
		
		else processador.atualizarSituacao(obj,tipoSituacao);
		
		finalizarOperacao();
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

	public boolean isDisabledAreaAvaliacao() {
		return disabledAreaAvaliacao;
	}

	public void setDisabledAreaAvaliacao(boolean disabledAreaAvaliacao) {
		this.disabledAreaAvaliacao = disabledAreaAvaliacao;
	}

	public boolean isDisabledIesPromotora() {
		return disabledIesPromotora;
	}

	public void setDisabledIesPromotora(boolean disabledIesPromotora) {
		this.disabledIesPromotora = disabledIesPromotora;
	}

	public boolean isDisabledIesReceptora() {
		return disabledIesReceptora;
	}

	public void setDisabledIesReceptora(boolean disabledIesReceptora) {
		this.disabledIesReceptora = disabledIesReceptora;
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

	public boolean isExibirComboIesPromotora() {
		return exibirComboIesPromotora;
	}

	public void setExibirComboIesPromotora(boolean exibirComboIesPromotora) {
		this.exibirComboIesPromotora = exibirComboIesPromotora;
	}
	
	public boolean isExibirComboIesReceptora() {
		return exibirComboIesReceptora;
	}

	public void setExibirComboIesReceptora(boolean exibirComboIesReceptora) {
		this.exibirComboIesReceptora = exibirComboIesReceptora;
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
	
	public boolean isExibeAutoCompleteIesPromotora(){
		return !exibirComboIesPromotora && !disabledIesPromotora;
	}
	
	public boolean isExibeAutoCompleteIesReceptora(){
		return !exibirComboIesReceptora && !disabledIesReceptora;
	}

	public boolean isDisabledDocumentos() {
		return disabledDocumentos;
	}

	public void setDisabledDocumentos(boolean disabledDocumentos) {
		this.disabledDocumentos = disabledDocumentos;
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

	public boolean isDisabledPrograma() {
		return disabledPrograma;
	}

	public void setDisabledPrograma(boolean disabledPrograma) {
		this.disabledPrograma = disabledPrograma;
	}
	
	public boolean isCoordenadorArea(){
		return getUsuarioLogado().coordenadorArea() && getModuloAtual() == Modulo.PORTAL_COORDENADOR_AREA;
	}
	
	public boolean isConsultorArea(){
		return getUsuarioLogado().consultor() && getModuloAtual() == Modulo.PORTAL_CONSULTOR;
	}

	public List<InstituicaoEnsino> getInstituicoesEnsinoReceptora() {
		return instituicoesEnsinoReceptora;
	}

	public void setInstituicoesEnsinoReceptora(
			List<InstituicaoEnsino> instituicoesEnsinoReceptora) {
		this.instituicoesEnsinoReceptora = instituicoesEnsinoReceptora;
	}

	public List<InstituicaoEnsino> getInstituicoesEnsinoPromotora() {
		return instituicoesEnsinoPromotora;
	}

	public void setInstituicoesEnsinoPromotora(
			List<InstituicaoEnsino> instituicoesEnsinoPromotora) {
		this.instituicoesEnsinoPromotora = instituicoesEnsinoPromotora;
	}

	public Map<Long, Map<String, Object>> getMapaDadosFichaComissao() {
		return mapaDadosFichaComissao;
	}

	public void setMapaDadosFichaComissao(
			Map<Long, Map<String, Object>> mapaDadosFichaComissao) {
		this.mapaDadosFichaComissao = mapaDadosFichaComissao;
	}

	public Map<PropostaMinterDinter, Map<String, Object>> getMapaDadosFichaReconsideracao() {
		return mapaDadosFichaReconsideracao;
	}

	public void setMapaDadosFichaReconsideracao(
			Map<PropostaMinterDinter, Map<String, Object>> mapaDadosFichaReconsideracao) {
		this.mapaDadosFichaReconsideracao = mapaDadosFichaReconsideracao;
	}

	public boolean isExibirColunaEmDiligencia() {
		return exibirColunaEmDiligencia;
	}

	public void setExibirColunaEmDiligencia(boolean exibirColunaEmDiligencia) {
		this.exibirColunaEmDiligencia = exibirColunaEmDiligencia;
	}

	public boolean isPaginarConsulta() {
		return paginarConsulta;
	}

	public void setPaginarConsulta(boolean paginarConsulta) {
		this.paginarConsulta = paginarConsulta;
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

	public Integer getNrMaximoDiasReconsideracao() {
		return nrMaximoDiasReconsideracao;
	}

	public void setNrMaximoDiasReconsideracao(Integer nrMaximoDiasReconsideracao) {
		this.nrMaximoDiasReconsideracao = nrMaximoDiasReconsideracao;
	}

	public boolean isCheckProposta() {
		return checkProposta;
	}

	public void setCheckProposta(boolean checkProposta) {
		this.checkProposta = checkProposta;
	}

	public Map<PropostaMinterDinter, Boolean> getCheckedPropostasMinterDinter() {
		return checkedPropostasMinterDinter;
	}

	public void setCheckedPropostasMinterDinter(Map<PropostaMinterDinter, Boolean> checkedPropostasMinterDinter) {
		this.checkedPropostasMinterDinter = checkedPropostasMinterDinter;
	}
	
	
	
	

	public boolean isExisteDiligenciaProposta() {
		return isExisteDiligenciaProposta;
	}

	public void setExisteDiligenciaProposta(boolean isExisteDiligenciaProposta) {
		this.isExisteDiligenciaProposta = isExisteDiligenciaProposta;
	}

	public String getJustificativaDiligencia() {
		return justificativaDiligencia;
	}

	public void setJustificativaDiligencia(String justificativaDiligencia) {
		this.justificativaDiligencia = justificativaDiligencia;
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

	public boolean isExibirProjetoAprovadoAntigo() {
		return exibirProjetoAprovadoAntigo;
	}

	public void setExibirProjetoAprovadoAntigo(boolean exibirProjetoAprovadoAntigo) {
		this.exibirProjetoAprovadoAntigo = exibirProjetoAprovadoAntigo;
	}

	public String getDescricaoExecucao() {
		return descricaoExecucao;
	}

	public void setDescricaoExecucao(String descricaoExecucao) {
		this.descricaoExecucao = descricaoExecucao;
	}

	
	

	public List<PropostaSituacaoMinterDinter> getDiligenciasSituacao() {
		return diligenciasSituacao;
	}

	public void setDiligenciasSituacao(List<PropostaSituacaoMinterDinter> diligenciasSituacao) {
		this.diligenciasSituacao = diligenciasSituacao;
	}
}