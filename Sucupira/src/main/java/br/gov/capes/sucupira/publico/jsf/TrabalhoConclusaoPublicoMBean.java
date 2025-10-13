package br.gov.capes.sucupira.publico.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.BancaExaminadoraDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TrabalhoConclusaoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusao;
import br.gov.capes.sucupira.coletaonline.dominio.TrabalhoConclusaoOrientador;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;

/**
 * MBean responsável por cuidar da consulta pública dos trabalhos de conslusão
 * 
 * @author Caio Cesar
 *
 */
@Named
@ViewScoped
public class TrabalhoConclusaoPublicoMBean extends BaseConsultaPublicaMBean {

	/** Página com os filtros e o relatório */
	private final static String LISTA = "/public/consultas/coleta/trabalhoConclusao/listaTrabalhoConclusao";
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Representa as operações referentes ao Arquivo */
	@Inject
	protected ArquivoMBean arquivoMBean;
	
	/** Responsável pelas consultas públicas referentes a trabalho de conclusão */
	@Inject
	private TrabalhoConclusaoDao trabalhoDao;
	
	/** Representa uma lista de trabalhos de conclusão */
	private List<HashMap<String, Object>> trabalhos;
	
	/** Representa um HashMap de trabalhos de conclusão */
	private HashMap<String, Object> trabalho;
	
	/** Indica os filtros utilizados na consulta */
	private boolean checkTitulo;
	private boolean checkTipo;
	private boolean checkPeriodo;
	
	/** Representa o identidicador do tipo de trabalho */
	private long idTipo;
	
	/** Representa o título do trabalho de conclusão */
	private String titulo;
	
	/** Representa a data de início do trabalho de conclusão */
	private Date dataInicio;
	
	/** Representa a data de fim do trabalho de conclusão */
	private Date dataFim;
	
	/** Representa o trabalho de conclusão relacionado ao orientador de curso */
	private TrabalhoConclusaoOrientador orientador;
	
	/**
	 * Construtor padrão
	 */
	public TrabalhoConclusaoPublicoMBean() throws Exception{
		reset();
	}
	
	public void reset() throws Exception {
		resetCamposBase();
		checkPeriodo = false;
		checkTipo = false;
		checkTitulo = false;
		titulo = "";
		idTipo = 0;
		dataFim = null;
		dataInicio = null;
		trabalhos = new ArrayList<HashMap<String, Object>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
		
		preencherComboCalendario();
	}
	
	/**
	 * Método responsável por recuperar os filtros inseridos na tela inicial do portal público através de sessão
	 * 
	 * @throws Exception
	 */
	@PostConstruct
	public void recuperaFiltro() throws Exception {
		primeiraConsulta = !getParameterBoolean("popup");
		
		if (primeiraConsulta) {
			preencherComboCalendario();
			ano = filtroConsulta.recuperaAno();
			instituicaoEnsino = filtroConsulta.recuperaIes();
			if (instituicaoEnsino.getId() > 0)
				atualizarProgramas(null);
			programa = filtroConsulta.recuperaPrograma();
			
			if(ValidatorUtil.isNotEmpty(ano) && ValidatorUtil.isNotEmpty(instituicaoEnsino) && ValidatorUtil.isNotEmpty(programa))
				consultar();
		}
	}
	
	public boolean validate() throws DAOException {
		ListaMensagens lista = new ListaMensagens();
		
		validateCamposBase(lista);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		
		if(checkTipo)
			ValidatorUtil.validateRequiredFiltroBusca(idTipo, "Tipo Trabalho de Conclusão", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataInicio, dataFim, "Período de Vigência", lista);
			if(!ValidatorUtil.isEmpty(dataFim))
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, false, "Período de Vigência", lista);			
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws ConfiguracaoAmbienteException, IOException, SQLException{
		trabalhos = trabalhoDao.consultaPUBLICO(getPrograma().getId(), titulo,  idTipo, dataInicio, dataFim, getPaginacao(), ano);
	}
	
	public void consultar() throws ConfiguracaoAmbienteException, IOException, SQLException, DAOException {
		trabalhos = new ArrayList<HashMap<String, Object>>();
		
		if(!checkTitulo){
			titulo = "";
		}
		if(!checkTipo){
			idTipo = 0;
		}
		if(!checkPeriodo){
			dataFim = null;
			dataInicio = null;
		}
		
		if(!validate())
			return;
		
		setPaginacao(new PaginacaoListagem(1));
		
		carregarDadosListagem();
		
		if(trabalhos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	public String visualizar() throws ContentNotFoundException, IOException, SQLException, ServicoDocumentosException {
		long idTrabalho = getParameterLong("id_trabalho");
		getGenericDao().checkExitencia(TrabalhoConclusao.class, idTrabalho);
		
		iniciarConversacao();
		
		trabalho = trabalhoDao.visualizarPUBLICO(idTrabalho);
		trabalho.put("membrosBanca", getDao(BancaExaminadoraDao.class).findBancaTrabalhoConclusaoVisualizacaoPortalPublico(idTrabalho));
		trabalho.put("producoesAssociadas", getDao(TrabalhoConclusaoProducaoDao.class).findByTrabalhoConclusao(idTrabalho));
		trabalho.put("programaModalidade", getGenericDao().findByPrimaryKey(ProgramaModalidade.class, (Long)trabalho.get("idProgramaModalidade")));
		
		long idArquivo = (Long)trabalho.get("idArquivo");
		if(idArquivo > 0) {
			trabalho.put("arquivo", arquivoMBean.getArquivo(idArquivo));
		}
		
		return null;
	}
	
	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}
	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}
	
	public List<HashMap<String, Object>> getTrabalhos() {
		return trabalhos;
	}

	public void setTrabalhos(List<HashMap<String, Object>> trabalhos) {
		this.trabalhos = trabalhos;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public long getIdTipo() {
		return idTipo;
	}

	public void setIdTipo(long idTipo) {
		this.idTipo = idTipo;
	}

	
	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	/**
	 * Método responsável por retornar todos os sub tipos de produção
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAllSubtipoProducao()
			throws ConfiguracaoAmbienteException, Exception {
		return toSelectItens(getDao(SubtipoProducaoDao.class)
				.findTipoProducaoByTipoModalidade(TipoProducao.TRABALHO_CONCLUSAO,isModalidadeProfissional()), "id",
				"nome");
	}
	
	
	public boolean isModalidadeProfissional(){
		
		return getDao(ProgramaDao.class).isModalidadeProfissional(getPrograma().getId());
	}

	
	public TrabalhoConclusaoOrientador getOrientador() {
		return orientador;
	}

	public void setOrientador(TrabalhoConclusaoOrientador orientador) {
		this.orientador = orientador;
	}

	
	public HashMap<String, Object> getTrabalho() {
		return trabalho;
	}

	public void setTrabalho(HashMap<String, Object> trabalho) {
		this.trabalho = trabalho;
	}
	
}
