package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Future;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import com.itextpdf.text.DocumentException;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorSolicitacaoAnaliseFicha;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoMinterDinterDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.helper.OperadorComparacao;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRelatorioFichaRecomendacao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupira.gestaoppg.dominio.SituacaoPrograma;
import br.gov.capes.sucupira.gestaoppg.jsf.AreaAvaliacaoMBean;

/**
 * Bean utilizado como base para consultas e ficha de avaliação. 
 * Pode ser configurado para trabalhar apenas como gerenciador dos filtros de consulta utilizados no componente avaliacao:filtrosComponenteAvaliacao.
 * 
 * @author taeko
 *
 */

@Named
@ConversationScoped
public class ConsultadorAvaliacaoMBean extends AbstractPreenchimentoFichaMBean {

	private static final String LISTAGEM = "/avaliacao/consultador/listaAvaliacao";

	@Inject
	private ControladorPaginacaoListagem componentePaginacao;

	@EJB
	private ProcessadorRelatorioFichaRecomendacao processadorRelatorio;

	@EJB
	private ProcessadorSolicitacaoAnaliseFicha processadorSolicitacaoAnalise;
	
	/** 
	 * Indicadores de filtro selecionado 
	 * */
	private boolean checkNumeroAno;
	private boolean checkIes;
	private boolean checkPrograma;
	private boolean checkModalidade;
	private boolean checkArea;
	private boolean checkTipo;
	private boolean checkPeriodo;
	private boolean checkEtapa;
	private boolean checkSituacaoFicha;
	private boolean checkSituacaoPrograma;
	private boolean checkConceito;

	/** 
	 * Variaveis que armazenam o valor do filtro 
	 * */
	private Long numeroProposta;
	private Integer anoProposta;
	private InstituicaoEnsino ies;
	private String programa;
	private ProgramaModalidade modalidade;
	private AreaAvaliacao areaAvaliacao;
	private TipoAvaliacao tipo;
	private PeriodoAvaliacao periodo;
	private TipoSituacaoFichaPreenchida situacaoFicha;
	private TipoSituacaoAvaliacaoPrograma situacaoPrograma;
	private EtapaAvaliacao etapa;
	private boolean somenteReconsideracao;
	private Integer situacaoAprovado;

	private boolean aprovado;
	
	private AbstractFichaAvaliacao fichaSelecionada;
	private boolean alteraConfiguracao;
	private Map<String, Object> parametrizacao;

	/**
	 * Configuração de exibição de filtros
	 */
	private boolean exibeNumeroAno;
	private boolean exibeIes;
	private boolean exibePrograma;
	private boolean exibeArea;
	private boolean exibeModalidade;
	private boolean exibeTipoAvaliacao;
	private boolean exibePeriodo;
	private boolean exibeEtapa;
	private boolean exibeSituacao;
	private boolean exibeSituacaoPrograma;
	private boolean exibeReconsideracao;
	private boolean exibeSelecionaMultiplos;
	private boolean exibeVisualizar;
	private boolean exibeRelatorio;
	private boolean exibeRelatorioLote;
	private boolean exibeConceito;

	/**
	 * Configuração de desabilitar campo
	 */
	private boolean disableNumeroAno;
	private boolean disableIes;
	private boolean disablePrograma;
	private boolean disableArea;
	private boolean disableModalidade;
	private boolean disableTipoAvaliacao;
	private boolean disablePeriodo;
	private boolean disableEtapa;
	private boolean disableSituacao;
	private boolean disableSituacaoAvaliacao;

	/**
	 * Configuração de desabilitar check
	 */
	private boolean disableCheckNumeroAno;
	private boolean disableCheckIes;
	private boolean disableCheckPrograma;
	private boolean disableCheckArea;
	private boolean disableCheckModalidade;
	private boolean disableCheckTipoAvaliacao;
	private boolean disableCheckPeriodo;
	private boolean disableCheckEtapa;
	private boolean disableCheckSituacao;
	private boolean disableCheckSituacaoPrograma;
	private boolean disableCheckConceito;

	/** 
	 * Parametros utilizados nas consultas
	 * */
	private List<Long> idIesConsulta;
	private String nomeProgramaConsulta;
	private long idPeriodoConsulta;
	private long idEtapaConsulta;
	private long idModalidadeConsulta;
	private List<Long> idSituacaoFichaConsulta;
	private List<Long> idSituacaoProgramaConsulta;
	private List<TipoSituacaoAvaliacaoPrograma>  tiposSituacoesProgramas;
	private List<TipoSituacaoAvaliacaoPrograma> situacoesAdicionadas;
	private long numPropostaConsulta;
	private long anoPropostaConsulta;
	private long idTipoConsulta;
	private List<Long> idAreaConsulta;

	/**
	 * Listas de itens para popular combos de forma customizada
	 */
	private List<AreaAvaliacao> areasCombo;
	private List<InstituicaoEnsino> iesCombo;
	private List<TipoSituacaoFichaPreenchida> situacaoCombo;
	private List<SituacaoPrograma> situacaoProgramaCombo;

	private List<AbstractFichaAvaliacao> fichas;
	private Map<AbstractFichaAvaliacao, Boolean> mapaSelecionados;

	private boolean exibirTipoRelatorio;
	private String tipoExibicaoRelatorio;

	private Future<SucupiraTempFile> result;

	private SucupiraTempFile arquivo;

	private boolean relatorioPronto;
	private boolean erroRelatorio;
	private boolean exibeLoading;
	private boolean utilizarAddSituacao;

	private boolean exibeAnaliseFicha = false;
	
	public void reset(){
		checkNumeroAno = false;
		checkIes = false;
		checkPrograma = false;
		checkModalidade = false;
		checkArea = false;
		checkTipo = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkSituacaoFicha = false;
		checkSituacaoPrograma = false;
		checkConceito = false;

		numeroProposta = null;
		anoProposta = null;
		ies = new InstituicaoEnsino();
		programa = new String();
		modalidade = new ProgramaModalidade();
		areaAvaliacao = new AreaAvaliacao();
		tipo = new TipoAvaliacao();
		periodo = new PeriodoAvaliacao();
		situacaoFicha = new TipoSituacaoFichaPreenchida();
		situacaoPrograma = new TipoSituacaoAvaliacaoPrograma();
		etapa = new EtapaAvaliacao();
		somenteReconsideracao = false;

		situacoesAdicionadas = new ArrayList<TipoSituacaoAvaliacaoPrograma>();

		exibeNumeroAno = true;
		exibeIes = true;
		exibePrograma = true;
		exibeArea = true;
		exibeModalidade = true;
		exibeTipoAvaliacao = true;
		exibePeriodo = true;
		exibeEtapa = true;
		exibeSituacao = true;
		exibeSituacaoPrograma = false;
		exibeReconsideracao = true;
		exibeSelecionaMultiplos = false;
		exibeVisualizar = true;
		exibeRelatorio = true;
		exibeRelatorioLote = false;
		exibeConceito = true;

		disableNumeroAno = false;
		disableIes = false;
		disablePrograma = false;
		disableArea = false;
		disableModalidade = false;
		disableTipoAvaliacao = false;
		disablePeriodo = false;
		disableEtapa = false;
		disableSituacao = false;
		disableSituacaoAvaliacao = true;

		disableCheckNumeroAno = false;
		disableCheckIes = false;
		disableCheckPrograma = false;
		disableCheckArea = false;
		disableCheckModalidade = false;
		disableCheckTipoAvaliacao = false;
		disableCheckPeriodo = false;
		disableCheckEtapa = false;
		disableCheckSituacao = false;
		disableCheckSituacaoPrograma = true;
		disableCheckConceito = false;

		fichas = new ArrayList<AbstractFichaAvaliacao>();
		mapaSelecionados = new HashMap<AbstractFichaAvaliacao, Boolean>();
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));

		exibirTipoRelatorio = false;
		tipoExibicaoRelatorio = "html";

		arquivo = null;
		result = null;
		relatorioPronto = false;
		erroRelatorio = false;
		exibeLoading = false;
		
		parametrizacao = new HashMap<>();
		parametrizacao.put("opcao", "LLM_01");
		parametrizacao.put("temperatura", 0.5f);
		parametrizacao.put("topK", 40);
		parametrizacao.put("topP", 0.9f);
		fichaSelecionada = null;
		alteraConfiguracao = false;
	}

	/**
	 * Realiza as configurações básicas no consultador para listar fichas de avaliação de cursos novos
	 * @return
	 */
	public String iniciarCursosNovos(){
		reset();

		obj = new FichaAvaliacaoProposta();
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS);
		checkTipo = disableCheckTipoAvaliacao = disableTipoAvaliacao = true;
		exibeRelatorioLote = true;
		iniciarConversacao();
		return redirect(LISTAGEM);
	}

	/**
	 * Realiza as configurações básicas no consultador para listar fichas de avaliação de minter/dinter
	 * @return
	 */
	public String iniciarMinterDinter(){
		reset();

		obj = new FichaAvaliacaoMinterDinter();
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_MINTER_DINTER);
		checkTipo = disableCheckTipoAvaliacao = disableTipoAvaliacao = true;
		iniciarConversacao();
		return redirect(LISTAGEM);
	}

	/**
	 * Realiza as configurações básicas no consultador para listar fichas de avaliação de Programa
	 * @return
	 */
	public String iniciarPrograma(){
		reset();

		obj = new FichaAvaliacaoPrograma();
		tipo = new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS);
		exibeNumeroAno = false;
		exibeRelatorioLote = true;
		checkTipo = disableCheckTipoAvaliacao = disableTipoAvaliacao = exibirTipoRelatorio = true;
		iniciarConversacao();
		return redirect(LISTAGEM);
	}

	/**
	 * Reseta os filtros de busca no consultador
	 */
	public void resetFiltroConsulta(){
		idIesConsulta = new ArrayList<Long>();
		nomeProgramaConsulta = null;
		idPeriodoConsulta = 0;
		idEtapaConsulta = 0;
		idModalidadeConsulta = 0;
		idSituacaoFichaConsulta = new ArrayList<Long>();
		idSituacaoProgramaConsulta = new ArrayList<Long>();
		numPropostaConsulta = 0;
		anoPropostaConsulta = 0;
		idTipoConsulta = 0;
		idAreaConsulta = new ArrayList<Long>();
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));

		arquivo = null;
		result = null;
		erroRelatorio = false;
		situacaoAprovado = null;
	}

	/**
	 * Realiza a validação dos filtros de busca do consultador
	 * @return
	 */
	public boolean validaFiltros(){
		resetFiltroConsulta();
		ListaMensagens erros = new ListaMensagens();

		if (checkNumeroAno){
			if (ValidatorUtil.isNotEmpty(numeroProposta))
				numPropostaConsulta = numeroProposta;	
			if (ValidatorUtil.isNotEmpty(anoProposta))
				anoPropostaConsulta = anoProposta;

			if (ValidatorUtil.isEmpty(numeroProposta) && ValidatorUtil.isEmpty(anoProposta))
				erros.addErro(String.format(MensagensArquitetura.CAMPO_FILTRO_BUSCA,"Número/Ano"));
		}

		if (checkIes){
			if (ValidatorUtil.validateRequiredFiltroBusca(ies, "Instituição de Ensino", erros))
				idIesConsulta.add(ies.getId());
		} else if (ValidatorUtil.isNotEmpty(iesCombo)){
			idIesConsulta.addAll(SucupiraUtil.getIdsObjetos(iesCombo));
		}

		if (checkPrograma){
			if (ValidatorUtil.validateRequiredFiltroBusca(programa, "Programa", erros))
				nomeProgramaConsulta = programa;
		}

		if (checkModalidade){
			if (ValidatorUtil.validateRequiredFiltroBusca(modalidade, "Modalidade", erros))
				idModalidadeConsulta = modalidade.getId();
		}

		if (checkArea){
			if (ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", erros))
				idAreaConsulta.add(areaAvaliacao.getId());
		} else if (ValidatorUtil.isNotEmpty(areasCombo)){
			idAreaConsulta.addAll(SucupiraUtil.getIdsObjetos(areasCombo));
		}

		if (checkTipo){
			if (ValidatorUtil.validateRequiredFiltroBusca(tipo, "Tipo de Avaliação", erros))
				idTipoConsulta = tipo.getId();
		}

		if (checkPeriodo && ValidatorUtil.validateRequired(periodo, "Período de Avaliação", erros))
			idPeriodoConsulta = periodo.getId();

		if (checkEtapa){
			if (ValidatorUtil.validateRequiredFiltroBusca(etapa, "Etapa de Avaliação", erros))
				idEtapaConsulta = etapa.getId();
		}

		if (checkSituacaoFicha){
			if (ValidatorUtil.validateRequiredFiltroBusca(situacaoFicha, "Situação do Preenchimento", erros))
				idSituacaoFichaConsulta.add(situacaoFicha.getId());
		} else if (ValidatorUtil.isNotEmpty(situacaoCombo)){
			idSituacaoFichaConsulta.addAll(SucupiraUtil.getIdsObjetos(situacaoCombo));
		}

		if (checkSituacaoPrograma){
			if (ValidatorUtil.validateRequiredFiltroBusca(situacoesAdicionadas, "Situação da Avaliação", erros))
				idSituacaoProgramaConsulta.addAll(SucupiraUtil.getIdsObjetos(situacoesAdicionadas));
		}


		if (!erros.isEmpty()){
			addMensagens(erros);
			return false;
		}

		return true;
	}

	/**
	 * Método que realiza a consulta
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception{

		if(!validaFiltros())
			return null;

		if (tipoExibicaoRelatorio.equalsIgnoreCase("html")) {
			mapaSelecionados = new HashMap<AbstractFichaAvaliacao, Boolean>();
			carregarDadosListagem();

			if (fichas.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}

			return LISTAGEM;
		} else
			return gerarRelatorioXls();
	}

	private String gerarRelatorioXls() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();

		if(obj instanceof FichaAvaliacaoPrograma) {
			fichas = getDao(FichaAvaliacaoProgramaDao.class).findGeralConsulta(idIesConsulta, nomeProgramaConsulta, idModalidadeConsulta, idPeriodoConsulta, idEtapaConsulta, 
					idTipoConsulta, idSituacaoFichaConsulta, idAreaConsulta, somenteReconsideracao, null, null, null, null, null, null, null, null);

			Map<AbstractFichaAvaliacao, Boolean> reconsideracaoFichas = helper.isEmReconsideracao(this.fichas);
			for (AbstractFichaAvaliacao ficha : this.fichas){
				if (reconsideracaoFichas.containsKey(ficha))
					ficha.setEmReconsideracao(reconsideracaoFichas.get(ficha));
			}

			linhas.add(new String[] {"Programa", "Instituição de Ensino", "Modalidade", "Área de Avaliação", "Situação da Ficha", "Reconsideração?"});

			for (AbstractFichaAvaliacao f : fichas) {
				linhas.add(new String[] {f.getNomePrograma(), f.getInstituicaoEnsino(), f.getModalidade(), f.getAreaAvaliacao(), f.getSituacaoPreenchimento(), 
						f.isEmReconsideracao() ? "Sim" : "Não"});
			}

		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}

	@Override
	public String cancelar() {
		finalizarConversacao();
		return super.cancelar();
	}

	/**
	 * Realiza a consulta e carrega os dados na lista. Também é utilizado para trabalhar na paginação
	 */
	@Override
	public void carregarDadosListagem() throws Exception {
		if(obj instanceof FichaAvaliacaoProposta){
			fichas = getDao(FichaAvaliacaoPropostaDao.class).findGeral(idIesConsulta, nomeProgramaConsulta, idPeriodoConsulta, idEtapaConsulta, idModalidadeConsulta, 
					idSituacaoFichaConsulta, numPropostaConsulta, anoPropostaConsulta, idTipoConsulta, idAreaConsulta, somenteReconsideracao, situacaoAprovado, componentePaginacao.getPaginacao());
		} else if(obj instanceof FichaAvaliacaoPrograma){
			fichas = getDao(FichaAvaliacaoProgramaDao.class).findGeralConsulta(idIesConsulta, nomeProgramaConsulta, idModalidadeConsulta, idPeriodoConsulta, idEtapaConsulta, 
					idTipoConsulta, idSituacaoFichaConsulta, idAreaConsulta, somenteReconsideracao, null, null, null, null, null, null, null, componentePaginacao.getPaginacao());
		} else if(obj instanceof FichaAvaliacaoMinterDinter){
			fichas = getDao(FichaAvaliacaoMinterDinterDao.class).findGeral(idIesConsulta, nomeProgramaConsulta, idPeriodoConsulta, idEtapaConsulta, idModalidadeConsulta, 
					idSituacaoFichaConsulta, numPropostaConsulta, anoPropostaConsulta, idTipoConsulta, idAreaConsulta, somenteReconsideracao, componentePaginacao.getPaginacao());
		}

		Map<AbstractFichaAvaliacao, Boolean> reconsideracaoFichas = helper.isEmReconsideracao(this.fichas);
		for (AbstractFichaAvaliacao ficha : this.fichas){
			if (reconsideracaoFichas.containsKey(ficha))
				ficha.setEmReconsideracao(reconsideracaoFichas.get(ficha));
		}
	}

	public List<AbstractFichaAvaliacao> getTodasFichasPorFiltros(){
		List<AbstractFichaAvaliacao> fichas = new ArrayList<>();
		if(obj instanceof FichaAvaliacaoProposta){
			fichas = getDao(FichaAvaliacaoPropostaDao.class).findGeral(idIesConsulta, nomeProgramaConsulta, idPeriodoConsulta, idEtapaConsulta, idModalidadeConsulta, 
					idSituacaoFichaConsulta, numPropostaConsulta, anoPropostaConsulta, idTipoConsulta, idAreaConsulta, somenteReconsideracao, null, null);
		} else if(obj instanceof FichaAvaliacaoPrograma){
			fichas = getDao(FichaAvaliacaoProgramaDao.class).findGeralConsulta(idIesConsulta, nomeProgramaConsulta, idModalidadeConsulta, idPeriodoConsulta, idEtapaConsulta, 
					idTipoConsulta, idSituacaoFichaConsulta, idAreaConsulta, somenteReconsideracao, null, null, null, null, null, null, null, null);
		} else if(obj instanceof FichaAvaliacaoMinterDinter){
			fichas = getDao(FichaAvaliacaoMinterDinterDao.class).findGeral(idIesConsulta, nomeProgramaConsulta, idPeriodoConsulta, idEtapaConsulta, idModalidadeConsulta, 
					idSituacaoFichaConsulta, numPropostaConsulta, anoPropostaConsulta, idTipoConsulta, idAreaConsulta, somenteReconsideracao, null);
		}

		Map<AbstractFichaAvaliacao, Boolean> reconsideracaoFichas = helper.isEmReconsideracao(fichas);

		for (AbstractFichaAvaliacao ficha : fichas){
			if (reconsideracaoFichas.containsKey(ficha))
				ficha.setEmReconsideracao(reconsideracaoFichas.get(ficha));
		}

		return fichas;
	}

	public void gerarRelatorioLote(List<AbstractFichaAvaliacao> fichas) throws DocumentException, Exception{

		if (ValidatorUtil.isEmpty(fichas))
			addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		arquivo = null;
		relatorioPronto = false;
		erroRelatorio = false;
		exibeLoading = true;
		result = processadorRelatorio.gerarRelatorioFichaLote(fichas, getUsuarioRequisicao(false));

	}

	/**
	 * Método responsável por realizar o downlioad do pdf de ficha
	 * 
	 * @return
	 * @throws Exception
	 */
	public String realizarDownload() throws Exception{

		getCurrentResponse().setContentType("application/zip");

		OutputStream out = getCurrentResponse().getOutputStream();

		byte[] buf = new byte[8192];

		try(InputStream is = new FileInputStream(arquivo)) {
		  // "is" will be closed after the execution of this block
			int c = 0;

			while((c = is.read(buf, 0, buf.length)) > 0){
				out.write(buf, 0, c);
				out.flush();
			}
		}

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"relatorios.zip\""); 

		getFacesContext().responseComplete();

		return null;
	}

	/**
	 * Método responsável em verificar o término da geração de relatório
	 * 
	 * @return
	 * @throws Exception
	 */
	public void verificaRelatorioPronto() throws Exception{
		if (relatorioPronto)
			return;

		if(arquivo != null)
			relatorioPronto = true;

		if(result != null && result.isDone()){
			try {
				arquivo =  result.get();
				erroRelatorio = false;
			} catch (Exception e) {
				erroRelatorio = true;
				e.printStackTrace();
			} finally {
				result = null;
				relatorioPronto = true;
			}
		}
	}

	public void finalizaLoading(){
		exibeLoading = false;
	}

	public boolean isExibeBotaoRelatorioLote(){
		return arquivo == null && result == null;
	}

	public List<? extends AbstractFichaAvaliacao> getFichasSelecionadas(){
		List<AbstractFichaAvaliacao> listaFichas = new ArrayList<AbstractFichaAvaliacao>();
		for (Entry<AbstractFichaAvaliacao,Boolean> par : mapaSelecionados.entrySet()){
			if (par.getValue())
				listaFichas.add(par.getKey());
		}
		return listaFichas;
	}

	public String getPaginaListagem(){
		return LISTAGEM;
	}

	public boolean passivelChecagemMachineLearning(String situacao) {
		return true;
		/*return situacao.equals(TipoSituacaoFichaPreenchida.DISPONIVEL_CONSISTENTE_DESC) || 
				situacao.equals(TipoSituacaoFichaPreenchida.DISPONIVEL_INCONSISTENTE_DESC);*/
	}

	public String processarFicha(Long id) throws Exception {
		FichaAvaliacaoPreenchida fichaAvaliacaoPreenchida = new FichaAvaliacaoPreenchida();
		fichaAvaliacaoPreenchida.setId(id);
		processadorSolicitacaoAnalise.solicitarAnaliseFicha(fichaAvaliacaoPreenchida);
		addMensagemInformacao("A ficha foi adicionada para análise.");
		return null;
	}
	
	public String processarFichaComIa(AbstractFichaAvaliacao ficha) throws NegocioException {
		alteraConfiguracao = false;
		fichaSelecionada = null;
		if (ficha.isAvaliacaoCursosNovos())
			fichaSelecionada = new FichaAvaliacaoProposta();
		else if (ficha.isAvaliacaoMinterDinter())
			fichaSelecionada = new FichaAvaliacaoMinterDinter();
		else if (ficha.isAvaliacaoPrograma())
			fichaSelecionada = new FichaAvaliacaoPrograma();
		
		if (fichaSelecionada != null) {			
			fichaSelecionada.setId(ficha.getId());
			fichaSelecionada.setPreenchimentoFicha(new FichaAvaliacaoPreenchida());
			fichaSelecionada.getPreenchimentoFicha().setId(ficha.getPreenchimentoFicha().getId());
		}
		return null;
	}
	
	public void enviaAnalise() throws NegocioException {
		
		if (fichaSelecionada != null) {			
			processadorSolicitacaoAnalise.solicitarAnaliseFichaComIa(fichaSelecionada, alteraConfiguracao ? parametrizacao : null, true);
			fichaSelecionada = null;
			alteraConfiguracao = false;
			addMensagemInformacaoAjax("A ficha foi enviada para análise.", "mensagensGeraisDoSistema");
		} else {
			addMensagemErroAjax("Não foi possível identificar a ficha selecionada.", "mensagensGeraisDoSistema");
		}
		return;
	}
	
	/**
	 * Responsável por recuperar todos os tipos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposAvaliacao() throws Exception {
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class, "nmTipoAvaliacao", "ASC"), "id", "nmTipoAvaliacao");
	}

	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(getTipo().getId(), 0, SubtipoEtapa.ANALISE), "id", "nmPeriodoAvaliacao");
	}

	/**
	 * Responsável por recuperar todas as etapas de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(getTipo().getId(), SubtipoEtapa.ANALISE, 0), "id", "nmEtapaAvaliacao");
	}

	/**
	 * Responsável por recuperar as situações das fichas preenchidas dependendo do módulo
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getSituacoesFichas() throws DAOException{
		if (ValidatorUtil.isNotEmpty(situacaoCombo))
			return toSelectItens(situacaoCombo, "id", "descricao");

		return toSelectItens(getGenericDao().findAll(TipoSituacaoFichaPreenchida.class,"id","ASC"), "id", "descricao");
	}

	public Collection<SelectItem> getInstituicoes() throws DAOException{
		return toSelectItens(iesCombo, "id", "nomeSigla");
	}

	public Collection<SelectItem> getAreas() throws DAOException{
		if (ValidatorUtil.isNotEmpty(areasCombo))
			return toSelectItens(areasCombo, "id", "nome");

		return BeanUtil.getBean(AreaAvaliacaoMBean.class).getAreasAvaliacao();
	}

	public Collection<SelectItem> getSituacoesProgramas() throws DAOException {
		List<TipoSituacaoAvaliacaoPrograma> selectSituacao = null;
		if((getUsuarioLogado().coordenadorArea() && getModuloObjAtual().isPortalCoordenadorArea())){
			tiposSituacoesProgramas = getGenericDao().findAll(TipoSituacaoAvaliacaoPrograma.class, "ordem", "ASC");
		}

		if (ValidatorUtil.isNotEmpty(tiposSituacoesProgramas))
			selectSituacao = new ArrayList<TipoSituacaoAvaliacaoPrograma>(tiposSituacoesProgramas);
		else
			selectSituacao = getGenericDao().findAll(TipoSituacaoAvaliacaoPrograma.class, "ordem", "ASC");

		if (utilizarAddSituacao && ValidatorUtil.isNotEmpty(situacoesAdicionadas))
			selectSituacao.removeAll(situacoesAdicionadas);

		return toSelectItens(selectSituacao, "id", "descricao");
	}

	public void addSituacaoPrograma(AjaxBehaviorEvent e) throws DAOException{

		if(ValidatorUtil.isEmpty(situacaoPrograma)){
			addMensagemErroAjax("Selecione uma Situação para Adicioná-la.", e.getComponent().getClientId());
			return;
		}

		if(situacoesAdicionadas.contains(situacaoPrograma)){
			addMensagemErroAjax("Esta Situação já foi adicionada.", e.getComponent().getClientId());
			return;
		} else {
			situacoesAdicionadas.add(getGenericDao().findByPrimaryKey(situacaoPrograma));
			situacaoPrograma = new TipoSituacaoAvaliacaoPrograma();
			checkSituacaoPrograma = true;
		} 
	}

	public void removerSituacao(TipoSituacaoAvaliacaoPrograma tipo) throws Exception{

		if (situacoesAdicionadas.contains(tipo)){
			situacoesAdicionadas.remove(tipo);
		}
	}

	public Collection<SelectItem> getOperadoresComparacao(){
		return toSelectItens(Arrays.asList(OperadorComparacao.values()), "titulo");
	}

	public Collection<SelectItem> getQuantidadesColeta(){
		List<SelectItem> lista = new ArrayList<SelectItem>();

		int anoAtual = CalendarUtil.getAnoAtual();
		for(int i = anoAtual; i > MENOR_ANO_BASE_COLETA; i--)
			lista.add(new SelectItem(i, String.valueOf(i)));

		List<SelectItem> qnts = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(lista)) {
			for (int i = 0 ; i <= lista.size(); i++)
				qnts.add(new SelectItem(i, String.valueOf(i)));
		}

		return qnts;
	}

	public Map<String, Object> getParametrizacao() {
		return parametrizacao;
	}

	public void setParametrizacao(Map<String, Object> parametrizacao) {
		this.parametrizacao = parametrizacao;
	}

	public List<AreaAvaliacao> getAreasCombo() {
		return areasCombo;
	}

	public void setAreasCombo(List<AreaAvaliacao> areasCombo) {
		this.areasCombo = areasCombo;
	}

	public List<InstituicaoEnsino> getIesCombo() {
		return iesCombo;
	}

	public void setIesCombo(List<InstituicaoEnsino> iesCombo) {
		this.iesCombo = iesCombo;
	}

	public List<TipoSituacaoFichaPreenchida> getSituacaoCombo() {
		return situacaoCombo;
	}

	public void setSituacaoCombo(List<TipoSituacaoFichaPreenchida> situacaoCombo) {
		this.situacaoCombo = situacaoCombo;
	}

	public boolean isExibirComboIes(){
		return ValidatorUtil.isNotEmpty(iesCombo);
	}

	public List<AbstractFichaAvaliacao> getFichas() {
		return fichas;
	}

	public void setFichas(List<AbstractFichaAvaliacao> fichas) {
		this.fichas = fichas;
	}

	public ControladorPaginacaoListagem getComponentePaginacao() {
		return componentePaginacao;
	}

	public void setComponentePaginacao(
			ControladorPaginacaoListagem componentePaginacao) {
		this.componentePaginacao = componentePaginacao;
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
	public boolean isCheckArea() {
		return checkArea;
	}
	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}
	public boolean isCheckTipo() {
		return checkTipo;
	}
	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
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
	public boolean isCheckSituacaoFicha() {
		return checkSituacaoFicha;
	}
	public void setCheckSituacaoFicha(boolean checkSituacaoFicha) {
		this.checkSituacaoFicha = checkSituacaoFicha;
	}
	public Long getNumeroProposta() {
		return numeroProposta;
	}
	public void setNumeroProposta(Long numeroProposta) {
		this.numeroProposta = numeroProposta;
	}
	public Integer getAnoProposta() {
		return anoProposta;
	}
	public void setAnoProposta(Integer anoProposta) {
		this.anoProposta = anoProposta;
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
	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}
	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}
	public TipoAvaliacao getTipo() {
		return tipo;
	}
	public void setTipo(TipoAvaliacao tipo) {
		this.tipo = tipo;
	}
	public PeriodoAvaliacao getPeriodo() {
		return periodo;
	}
	public void setPeriodo(PeriodoAvaliacao periodo) {
		this.periodo = periodo;
	}
	public TipoSituacaoFichaPreenchida getSituacaoFicha() {
		return situacaoFicha;
	}
	public void setSituacaoFicha(TipoSituacaoFichaPreenchida situacaoFicha) {
		this.situacaoFicha = situacaoFicha;
	}
	public EtapaAvaliacao getEtapa() {
		return etapa;
	}
	public void setEtapa(EtapaAvaliacao etapa) {
		this.etapa = etapa;
	}
	public boolean isExibeNumeroAno() {
		return exibeNumeroAno;
	}
	public void setExibeNumeroAno(boolean exibeNumeroAno) {
		this.exibeNumeroAno = exibeNumeroAno;
	}
	public boolean isExibeIes() {
		return exibeIes;
	}
	public void setExibeIes(boolean exibeIes) {
		this.exibeIes = exibeIes;
	}
	public boolean isExibePrograma() {
		return exibePrograma;
	}
	public void setExibePrograma(boolean exibePrograma) {
		this.exibePrograma = exibePrograma;
	}
	public boolean isExibeArea() {
		return exibeArea;
	}
	public void setExibeArea(boolean exibeArea) {
		this.exibeArea = exibeArea;
	}
	public boolean isExibeModalidade() {
		return exibeModalidade;
	}
	public void setExibeModalidade(boolean exibeModalidade) {
		this.exibeModalidade = exibeModalidade;
	}
	public boolean isExibeTipoAvaliacao() {
		return exibeTipoAvaliacao;
	}
	public void setExibeTipoAvaliacao(boolean exibeTipoAvaliacao) {
		this.exibeTipoAvaliacao = exibeTipoAvaliacao;
	}
	public boolean isExibePeriodo() {
		return exibePeriodo;
	}
	public void setExibePeriodo(boolean exibePeriodo) {
		this.exibePeriodo = exibePeriodo;
	}
	public boolean isExibeEtapa() {
		return exibeEtapa;
	}
	public void setExibeEtapa(boolean exibeEtapa) {
		this.exibeEtapa = exibeEtapa;
	}
	public boolean isExibeSituacao() {
		return exibeSituacao;
	}
	public void setExibeSituacao(boolean exibeSituacao) {
		this.exibeSituacao = exibeSituacao;
	}
	public boolean isDisableNumeroAno() {
		return disableNumeroAno;
	}
	public void setDisableNumeroAno(boolean disableNumeroAno) {
		this.disableNumeroAno = disableNumeroAno;
	}
	public boolean isDisableIes() {
		return disableIes;
	}
	public void setDisableIes(boolean disableIes) {
		this.disableIes = disableIes;
	}
	public boolean isDisablePrograma() {
		return disablePrograma;
	}
	public void setDisablePrograma(boolean disablePrograma) {
		this.disablePrograma = disablePrograma;
	}
	public boolean isDisableArea() {
		return disableArea;
	}
	public void setDisableArea(boolean disableArea) {
		this.disableArea = disableArea;
	}
	public boolean isDisableModalidade() {
		return disableModalidade;
	}
	public void setDisableModalidade(boolean disableModalidade) {
		this.disableModalidade = disableModalidade;
	}
	public boolean isDisableTipoAvaliacao() {
		return disableTipoAvaliacao;
	}
	public void setDisableTipoAvaliacao(boolean disableTipoAvaliacao) {
		this.disableTipoAvaliacao = disableTipoAvaliacao;
	}
	public boolean isDisablePeriodo() {
		return disablePeriodo;
	}
	public void setDisablePeriodo(boolean disablePeriodo) {
		this.disablePeriodo = disablePeriodo;
	}
	public boolean isDisableEtapa() {
		return disableEtapa;
	}
	public void setDisableEtapa(boolean disableEtapa) {
		this.disableEtapa = disableEtapa;
	}
	public boolean isDisableSituacao() {
		return disableSituacao;
	}
	public void setDisableSituacao(boolean disableSituacao) {
		this.disableSituacao = disableSituacao;
	}
	public boolean isDisableCheckNumeroAno() {
		return disableCheckNumeroAno;
	}
	public void setDisableCheckNumeroAno(boolean disableCheckNumeroAno) {
		this.disableCheckNumeroAno = disableCheckNumeroAno;
	}
	public boolean isDisableCheckIes() {
		return disableCheckIes;
	}
	public void setDisableCheckIes(boolean disableCheckIes) {
		this.disableCheckIes = disableCheckIes;
	}
	public boolean isDisableCheckPrograma() {
		return disableCheckPrograma;
	}
	public void setDisableCheckPrograma(boolean disableCheckPrograma) {
		this.disableCheckPrograma = disableCheckPrograma;
	}
	public boolean isDisableCheckArea() {
		return disableCheckArea;
	}
	public void setDisableCheckArea(boolean disableCheckArea) {
		this.disableCheckArea = disableCheckArea;
	}
	public boolean isDisableCheckModalidade() {
		return disableCheckModalidade;
	}
	public void setDisableCheckModalidade(boolean disableCheckModalidade) {
		this.disableCheckModalidade = disableCheckModalidade;
	}
	public boolean isDisableCheckTipoAvaliacao() {
		return disableCheckTipoAvaliacao;
	}
	public void setDisableCheckTipoAvaliacao(boolean disableCheckTipoAvaliacao) {
		this.disableCheckTipoAvaliacao = disableCheckTipoAvaliacao;
	}
	public boolean isDisableCheckPeriodo() {
		return disableCheckPeriodo;
	}
	public void setDisableCheckPeriodo(boolean disableCheckPeriodo) {
		this.disableCheckPeriodo = disableCheckPeriodo;
	}
	public boolean isDisableCheckEtapa() {
		return disableCheckEtapa;
	}
	public void setDisableCheckEtapa(boolean disableCheckEtapa) {
		this.disableCheckEtapa = disableCheckEtapa;
	}
	public boolean isDisableCheckSituacao() {
		return disableCheckSituacao;
	}
	public void setDisableCheckSituacao(boolean disableCheckSituacao) {
		this.disableCheckSituacao = disableCheckSituacao;
	}
	public String getNomeProgramaConsulta() {
		return nomeProgramaConsulta;
	}
	public void setNomeProgramaConsulta(String nomeProgramaConsulta) {
		this.nomeProgramaConsulta = nomeProgramaConsulta;
	}
	public long getIdPeriodoConsulta() {
		return idPeriodoConsulta;
	}
	public void setIdPeriodoConsulta(long idPeriodoConsulta) {
		this.idPeriodoConsulta = idPeriodoConsulta;
	}
	public long getIdEtapaConsulta() {
		return idEtapaConsulta;
	}
	public void setIdEtapaConsulta(long idEtapaConsulta) {
		this.idEtapaConsulta = idEtapaConsulta;
	}
	public long getIdModalidadeConsulta() {
		return idModalidadeConsulta;
	}
	public void setIdModalidadeConsulta(long idModalidadeConsulta) {
		this.idModalidadeConsulta = idModalidadeConsulta;
	}
	public long getNumPropostaConsulta() {
		return numPropostaConsulta;
	}
	public void setNumPropostaConsulta(long numPropostaConsulta) {
		this.numPropostaConsulta = numPropostaConsulta;
	}
	public long getAnoPropostaConsulta() {
		return anoPropostaConsulta;
	}
	public void setAnoPropostaConsulta(long anoPropostaConsulta) {
		this.anoPropostaConsulta = anoPropostaConsulta;
	}
	public long getIdTipoConsulta() {
		return idTipoConsulta;
	}
	public void setIdTipoConsulta(long idTipoConsulta) {
		this.idTipoConsulta = idTipoConsulta;
	}
	public List<Long> getIdIesConsulta() {
		return idIesConsulta;
	}
	public void setIdIesConsulta(List<Long> idIesConsulta) {
		this.idIesConsulta = idIesConsulta;
	}
	public List<Long> getIdSituacaoFichaConsulta() {
		return idSituacaoFichaConsulta;
	}
	public void setIdSituacaoFichaConsulta(List<Long> idSituacaoFichaConsulta) {
		this.idSituacaoFichaConsulta = idSituacaoFichaConsulta;
	}
	public List<Long> getIdAreaConsulta() {
		return idAreaConsulta;
	}
	public void setIdAreaConsulta(List<Long> idAreaConsulta) {
		this.idAreaConsulta = idAreaConsulta;
	}
	public boolean isSomenteReconsideracao() {
		return somenteReconsideracao;
	}
	public void setSomenteReconsideracao(boolean somenteReconsideracao) {
		this.somenteReconsideracao = somenteReconsideracao;
	}
	public boolean isExibeReconsideracao() {
		return exibeReconsideracao;
	}
	public void setExibeReconsideracao(boolean exibeReconsideracao) {
		this.exibeReconsideracao = exibeReconsideracao;
	}

	public boolean isExibeSelecionaMultiplos() {
		return exibeSelecionaMultiplos;
	}
	public void setExibeSelecionaMultiplos(boolean exibeSelecionaMultiplos) {
		this.exibeSelecionaMultiplos = exibeSelecionaMultiplos;
	}
	public Map<AbstractFichaAvaliacao, Boolean> getMapaSelecionados() {
		return mapaSelecionados;
	}
	public void setMapaSelecionados(
			Map<AbstractFichaAvaliacao, Boolean> mapaSelecionados) {
		this.mapaSelecionados = mapaSelecionados;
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

	public boolean isExibeVisualizar() {
		return exibeVisualizar;
	}

	public void setExibeVisualizar(boolean exibeVisualizar) {
		this.exibeVisualizar = exibeVisualizar;
	}

	public boolean isExibeRelatorio() {
		return exibeRelatorio;
	}

	public void setExibeRelatorio(boolean exibeRelatorio) {
		this.exibeRelatorio = exibeRelatorio;
	}

	public boolean isExibeRelatorioLote() {
		return exibeRelatorioLote;
	}

	public void setExibeRelatorioLote(boolean exibeRelatorioLote) {
		this.exibeRelatorioLote = exibeRelatorioLote;
	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isErroRelatorio() {
		return erroRelatorio;
	}

	public void setErroRelatorio(boolean erroRelatorio) {
		this.erroRelatorio = erroRelatorio;
	}

	public boolean isExibeLoading() {
		return exibeLoading;
	}

	public void setExibeLoading(boolean exibeLoading) {
		this.exibeLoading = exibeLoading;
	}

	public boolean isRelatorioPronto() {
		return relatorioPronto;
	}

	public boolean isCheckSituacaoPrograma() {
		return checkSituacaoPrograma;
	}

	public void setCheckSituacaoPrograma(boolean checkSituacaoPrograma) {
		this.checkSituacaoPrograma = checkSituacaoPrograma;
	}

	public TipoSituacaoAvaliacaoPrograma getSituacaoPrograma() {
		return situacaoPrograma;
	}

	public void setSituacaoPrograma(TipoSituacaoAvaliacaoPrograma situacaoPrograma) {
		this.situacaoPrograma = situacaoPrograma;
	}

	public boolean isExibeSituacaoPrograma() {
		return exibeSituacaoPrograma;
	}

	public void setExibeSituacaoPrograma(boolean exibeSituacaoPrograma) {
		this.exibeSituacaoPrograma = exibeSituacaoPrograma;
	}

	public boolean isDisableSituacaoAvaliacao() {
		return disableSituacaoAvaliacao;
	}

	public void setDisableSituacaoAvaliacao(boolean disableSituacaoAvaliacao) {
		this.disableSituacaoAvaliacao = disableSituacaoAvaliacao;
	}

	public boolean isDisableCheckSituacaoPrograma() {
		return disableCheckSituacaoPrograma;
	}

	public void setDisableCheckSituacaoPrograma(boolean disableCheckSituacaoPrograma) {
		this.disableCheckSituacaoPrograma = disableCheckSituacaoPrograma;
	}

	public List<Long> getIdSituacaoProgramaConsulta() {
		return idSituacaoProgramaConsulta;
	}

	public void setIdSituacaoProgramaConsulta(List<Long> idSituacaoProgramaConsulta) {
		this.idSituacaoProgramaConsulta = idSituacaoProgramaConsulta;
	}

	public List<SituacaoPrograma> getSituacaoProgramaCombo() {
		return situacaoProgramaCombo;
	}

	public void setSituacaoProgramaCombo(List<SituacaoPrograma> situacaoProgramaCombo) {
		this.situacaoProgramaCombo = situacaoProgramaCombo;
	}

	public boolean isUtilizarAddSituacao() {
		return utilizarAddSituacao;
	}

	public void setUtilizarAddSituacao(boolean utilizarAddSituacao) {
		this.utilizarAddSituacao = utilizarAddSituacao;
	}

	public List<TipoSituacaoAvaliacaoPrograma> getTiposSituacoesProgramas() {
		return tiposSituacoesProgramas;
	}

	public void setTiposSituacoesProgramas(List<TipoSituacaoAvaliacaoPrograma> tiposSituacoesProgramas) {
		this.tiposSituacoesProgramas = tiposSituacoesProgramas;
	}

	public List<TipoSituacaoAvaliacaoPrograma> getSituacoesAdicionadas() {
		return situacoesAdicionadas;
	}

	public void setSituacoesAdicionadas(List<TipoSituacaoAvaliacaoPrograma> situacoesAdicionadas) {
		this.situacoesAdicionadas = situacoesAdicionadas;
	}

	public boolean isDisableCheckConceito() {
		return disableCheckConceito;
	}

	public void setDisableCheckConceito(boolean disableCheckConceito) {
		this.disableCheckConceito = disableCheckConceito;
	}

	public boolean isExibeConceito() {
		return exibeConceito;
	}

	public void setExibeConceito(boolean exibeConceito) {
		this.exibeConceito = exibeConceito;
	}

	public Integer getSituacaoAprovado() {
		return situacaoAprovado;
	}

	public void setSituacaoAprovado(Integer situacaoAprovado) {
		this.situacaoAprovado = situacaoAprovado;
	}

	public boolean isCheckConceito() {
		return checkConceito;
	}

	public void setCheckConceito(boolean checkConceito) {
		this.checkConceito = checkConceito;
	}

	public boolean isAprovado() {
		return aprovado;
	}

	public void setAprovado(boolean aprovado) {
		this.aprovado = aprovado;
	}

	public boolean isExibeAnaliseFicha() {
		return exibeAnaliseFicha;
	}

	public void setExibeAnaliseFicha(boolean exibeAnaliseFicha) {
		this.exibeAnaliseFicha = exibeAnaliseFicha;
	}

	public boolean isAlteraConfiguracao() {
		return alteraConfiguracao;
	}

	public void setAlteraConfiguracao(boolean alteraConfiguracao) {
		this.alteraConfiguracao = alteraConfiguracao;
	}
	
	
}