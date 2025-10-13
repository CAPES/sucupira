package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.SubtipoEtapaDao;
import br.gov.capes.sucupira.avaliacao.dao.TipoEtapaDao;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorEtapaAvaliacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean que controla as operações das etapas de avaliação.
 *
 * @author Anelisa Diógenes
 *
 */
@Named("manutencaoEtapaAvaliacaoMBean")
@SessionScoped
public class ManutencaoEtapaAvaliacaoMBean extends SucupiraMBean<EtapaAvaliacao> {
	
	private static final String TRANSACAO_GERENCIAR = "gestaoCursosNovos.etapasAvaliacao.gerenciar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "gestaoCursosNovos_etapasAvaliacao_listarVisualizar";
	

	private static final String CADASTRO = "/avaliacao/etapaAvaliacao/formEtapaAvaliacao";
	
	private static final String LISTAGEM = "/avaliacao/etapaAvaliacao/listaEtapaAvaliacao";
	
	/** Responsável por realizar as validações de regra de negócio de etapa de avaliação */
	@EJB
	private ProcessadorEtapaAvaliacao processadorEtapaAvaliacao;
	
	/** Responsável pelas consultas referentes a etapa de avaliação */
	@Inject
	private EtapaAvaliacaoDao dao;
	
	/** Indicativo das consultas */
	private boolean checkPeriodoAvaliacao, checkNome, checkPeriodo, checkEtapa, checkSubEtapa, checkTipoAvaliacao;
	
	/** Indica qual combo está selecionado no cadastro */
	private boolean selecionouPeriodoAvaliacao, selecionouEtapa;
	
	/** Indica as etapas de avaliações encontradas na consulta */
	private List<EtapaAvaliacao> consultaEtapaAvaliacao;
	
	/** Indica se a operação atual é de alteração. */
	private boolean alterar;
	
	/** Usados como filtros de busca */
	private Long periodoAvaliacaoConsulta, etapaConsulta,subEtapaConsulta,tpAvaliacaoConsulta;
	private String nomeConsulta;
	private Date dateInicialConsulta, dateFinalConsulta;
	
	/** Representa os tipos de etapa */
	private List<TipoEtapa> tiposEtapa;
	
	/** Representa os sub tipos de etapa */
	private List<SubtipoEtapa> subTiposEtapa;
	
	private String nomeEtapa;
	
	private TipoAvaliacao tipoAvaliacao;
	
	private PeriodoAvaliacao periodoAval;
	
	private TipoEtapa tipoEtapa;
	
	private SubtipoEtapa subTpEtapa;
	
	private Date inicio;
	
	private Date fim;
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = new EtapaAvaliacao();
		
		nomeEtapa = null;
		tipoAvaliacao = new TipoAvaliacao();
		periodoAval = new PeriodoAvaliacao();
		tipoEtapa = new TipoEtapa();
		subTpEtapa = new SubtipoEtapa();
		inicio = fim = null;
		
		checkPeriodoAvaliacao = false;
		checkNome = false;
		checkPeriodo = false;
		checkEtapa = false;
		checkSubEtapa = false;
		checkTipoAvaliacao = false;
		
		selecionouEtapa = false;
		selecionouPeriodoAvaliacao = false;
		
		consultaEtapaAvaliacao = new ArrayList<EtapaAvaliacao>();
		
		alterar = false;
		
		periodoAvaliacaoConsulta = null;
		nomeConsulta = "";
		dateInicialConsulta = null;
		dateFinalConsulta = null;
		etapaConsulta = null;
		subEtapaConsulta = null;
		
		tiposEtapa = new ArrayList<TipoEtapa>();
		subTiposEtapa = new ArrayList<SubtipoEtapa>();
		
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por iniciar um cadastro de uma etapa de avaliação
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		reset();
		return CADASTRO;
	}
	
	/**
	 * Responsável por iniciar a listagem das etapas de avaliação
	 * 
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String irParaListar() throws ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		reset();
		return consultar();
	}
	
	/**
	 * Responsável por realizar um cadastro de uma etapa de avaliação
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws NegocioException
	 */
	public String cadastrar() throws DAOException, ConfiguracaoAmbienteException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if(!validate()) {
			return null;
		}
		
		obj.setDescricao(obj.getDescricao().trim());	

		processadorEtapaAvaliacao.cadastrar(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Etapa de Avaliação");
		
		finalizarOperacao();
		
		reset();
		
		return CADASTRO;
	}
	
	/**
	 * Responsável por realizar a consulta das etapas de avaliação
	 * 
	 * @return
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String consultar() throws ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		ListaMensagens lista = new ListaMensagens();
		
		periodoAvaliacaoConsulta = null;
		nomeConsulta = null;
		dateInicialConsulta = null;
		dateFinalConsulta = null;
		etapaConsulta = null;
		subEtapaConsulta = null;
		tpAvaliacaoConsulta = null;
		
		if(!validateConsulta())
			return null;
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();

		if(consultaEtapaAvaliacao.isEmpty()){
			lista.addWarning(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			addMensagens(lista);
			return null;
		}
		return LISTAGEM;
	}
	
	/**
	 * Método que carrega os dados da listagem na paginação
	 * 
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void carregarDadosListagem() throws ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		consultaEtapaAvaliacao = getDao(EtapaAvaliacaoDao.class).findGeral(periodoAvaliacaoConsulta, nomeConsulta, 
				dateInicialConsulta, dateFinalConsulta, etapaConsulta, subEtapaConsulta, tpAvaliacaoConsulta, getPaginacao());
		model = new ListDataModel<EtapaAvaliacao>(consultaEtapaAvaliacao);
	}
	
	/**
	 * Responsável por validar os campos da consulta
	 * 
	 * @return
	 */
	public boolean validateConsulta(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkNome && ValidatorUtil.validateRequiredFiltroBusca(nomeEtapa, "Nome", lista))
			nomeConsulta = nomeEtapa;
		
		if(checkTipoAvaliacao && ValidatorUtil.validateRequiredFiltroBusca(tipoAvaliacao, "Tipo de Avaliação", lista))
			tpAvaliacaoConsulta = tipoAvaliacao.getId();
		
		if(checkPeriodoAvaliacao && ValidatorUtil.validateRequiredFiltroBusca(periodoAval, "Período de Avaliação", lista))
			periodoAvaliacaoConsulta = periodoAval.getId();
		
		if(checkEtapa && ValidatorUtil.validateRequiredFiltroBusca(tipoEtapa, "Tipo de Etapa", lista))
			etapaConsulta = tipoEtapa.getId();
		
		if(checkSubEtapa && ValidatorUtil.validateRequiredFiltroBusca(subTpEtapa, "Fase", lista))
			subEtapaConsulta = subTpEtapa.getId();
		
		if(checkPeriodo && ValidatorUtil.validaDatasNoPeriodoInformado(inicio, fim, "Período", lista)){
			if(inicio != null && fim != null)
				ValidatorUtil.validaOrdemTemporalDatas(inicio, fim, true, "Período", lista);
			dateInicialConsulta = inicio;
			dateFinalConsulta = fim;
		}
	
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Responsável por validar os campos do cadastro
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public boolean validate() throws DAOException, ConfiguracaoAmbienteException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getPeriodoAvaliacao().getId(), "Período de Avaliação", lista);
		ValidatorUtil.validateRequired(obj.getNmEtapaAvaliacao(), "Nome", lista);
		
		if(obj.getDataInicial() == null)
			lista.addErro( MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Inicial");
		
		if(obj.getDataFinal() == null)
			lista.addErro( MensagensArquitetura.DATA_OBRIGATORIA_INVALIDA, "Data Final");
		
		ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicial(), obj.getDataFinal(), true, "Data Final", lista);

		ValidatorUtil.validateRequired(obj.getTipoEtapa().getId(), "Tipo de Etapa", lista);
		ValidatorUtil.validateRequired(obj.getSubtipoEtapa().getId(), "Fase", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Responsável por cancelar uma operação
	 * 
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public String cancelarAlterar() throws ConfiguracaoAmbienteException, IOException, SQLException{
		reset();
		consultar();
		return LISTAGEM;
	}
	
	/**
	 * Responsável por visualizar uma etapa de avaliação
	 * 
	 * @throws Exception
	 */
	public void visualizar() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idEtapaAvaliacao = getParameterLong("idEtapaAvaliacao");
		obj = dao.findByPrimaryKey(EtapaAvaliacao.class, idEtapaAvaliacao);
	}
	
	/**
	 * Responsável por iniciar a operação de alteração de etapa de avaliação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String preAlterar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		setAlterar(true);
		
		long idEtapaAvaliacao = getParameterLong("idEtapaAvaliacao");
		
		iniciarOperacao();
		
		obj = getGenericDao().findByPrimaryKey(EtapaAvaliacao.class, idEtapaAvaliacao);
		
		tiposEtapa = getDao(TipoEtapaDao.class).findTipoEtapa(obj.getPeriodoAvaliacao().getTipoAvaliacao().getId(), 0, 0);
		
		return CADASTRO;
	}
	
	/**
	 * Responsável por alterar uma etapa de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String alterar() throws Exception {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		try{
			if(!validate())
				return null;
			
			processadorEtapaAvaliacao.cadastrar(obj);
			
			finalizarOperacao();
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Etapa de Avaliação");
			
			reset();
			return consultar();
		} catch (NegocioException e){
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por remover uma etapa de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public String remover() throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
	
		try{
			iniciarOperacao();
			
			obj = model.getRowData();
			
			processadorEtapaAvaliacao.remover(obj);
			
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Etapa de Avaliação");
			
			reset();
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public Collection<SelectItem> getTiposAvaliacaoListagem(){
		return toSelectItens(getGenericDao().findAll(TipoAvaliacao.class), "id", "nmTipoAvaliacao");
	}
	
	/**
	 * Responsável por recuperar todos os períodos de avaliação
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getPeriodosAvaliacaoListagem() throws Exception{
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoAvaliacao(0, 0, 0), "id", "nmPeriodoAvaliacao");
	}
	
	public Collection<SelectItem> getPeriodoAvaliacao() throws Exception{
		PeriodoAvaliacao periodo = getDao(PeriodoAvaliacaoDao.class).findByPrimaryKey(PeriodoAvaliacao.class, obj.getPeriodoAvaliacao().getId());
		if(periodo != null){
			obj.getTipoAvaliacao().setId(periodo.getTipoAvaliacao().getId());
			setSelecionouPeriodoAvaliacao(true);
		}else{
			obj.getTipoAvaliacao().setId(0);
			obj.getTipoEtapa().setId(0);
			obj.getSubtipoEtapa().setId(0);
			setSelecionouPeriodoAvaliacao(false);
			setSelecionouEtapa(false);
		}
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoAvaliacao(0, 0, 0), "id", "nmPeriodoAvaliacao");
	}
	
	/**
	 * Método responsável por mudar o período de avaliação
	 * 
	 * @throws DAOException
	 */
	public void changePeriodoAvaliacao() throws DAOException{
		if(ValidatorUtil.isNotEmpty(obj.getPeriodoAvaliacao())){
			obj.setPeriodoAvaliacao(getGenericDao().findByPrimaryKey(obj.getPeriodoAvaliacao()));
			tiposEtapa = getDao(TipoEtapaDao.class).findTipoEtapa(obj.getPeriodoAvaliacao().getTipoAvaliacao().getId(), 0, 0);
		}
		
		obj.getTipoEtapa().setId(0);
		obj.getSubtipoEtapa().setId(0);
	}
	
	/**
	 * Responsável por recuperar as etapas existentes de acordo com o período de 
	 * avaliação selecionado
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEtapa() throws Exception{
		if(obj.getTipoEtapa().getId() != 0)
			setSelecionouEtapa(true);
		else
			setSelecionouEtapa(false);
		if(tiposEtapa != null)
			return toSelectItens(tiposEtapa, "id", "nmTipoEtapa");
		return new ArrayList<SelectItem>();
	}
	
	public Collection<SelectItem> getEtapasListagem() throws Exception{
		return toSelectItens(getDao(TipoEtapaDao.class).findAll(TipoEtapa.class), "id", "nmTipoEtapa");
	}
	
	/**
	 * Responsável por recuperar as sub etapas existentes de acordo com o período de 
	 * avaliação e etapa selecionadas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getSubEtapa() throws Exception{
		if(obj.getTipoAvaliacao().getId()!=0 && obj.getTipoEtapa().getId() !=0)
			return toSelectItens(getDao(SubtipoEtapaDao.class).findSubEtapa(obj.getTipoAvaliacao().getId(), obj.getTipoEtapa().getId(), 0), "id", "nmSubtipoEtapa");
		
		return null;
	}

	public Collection<SelectItem> getSubTpEtapasListagem() throws Exception{
		return toSelectItens(getDao(SubtipoEtapaDao.class).findAll(SubtipoEtapa.class), "id", "nmSubtipoEtapa");
	}
	
	public List<SelectItem> getComboEtapasCTC(){
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoSubtipoEtapa(TipoAvaliacao.AVALIACAO_DE_CURSOS_NOVOS, 0, TipoEtapa.HOMOLOGACAO_CTC), 
				"id", "nmEtapaAvaliacao");
	}
	
	public boolean isCheckPeriodoAvaliacao() {
		return checkPeriodoAvaliacao;
	}

	public void setCheckPeriodoAvaliacao(boolean checkPeriodoAvaliacao) {
		this.checkPeriodoAvaliacao = checkPeriodoAvaliacao;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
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

	public boolean isCheckSubEtapa() {
		return checkSubEtapa;
	}

	public void setCheckSubEtapa(boolean checkSubEtapa) {
		this.checkSubEtapa = checkSubEtapa;
	}

	public List<EtapaAvaliacao> getConsultaEtapaAvaliacao() {
		return consultaEtapaAvaliacao;
	}

	public void setConsultaEtapaAvaliacao(
			List<EtapaAvaliacao> consultaEtapaAvaliacao) {
		this.consultaEtapaAvaliacao = consultaEtapaAvaliacao;
	}

	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}

	public boolean isSelecionouPeriodoAvaliacao() {
		return selecionouPeriodoAvaliacao;
	}

	public void setSelecionouPeriodoAvaliacao(boolean selecionouPeriodoAvaliacao) {
		this.selecionouPeriodoAvaliacao = selecionouPeriodoAvaliacao;
	}

	public boolean isSelecionouEtapa() {
		return selecionouEtapa;
	}

	public void setSelecionouEtapa(boolean selecionouEtapa) {
		this.selecionouEtapa = selecionouEtapa;
	}

	public List<TipoEtapa> getTiposEtapa() {
		return tiposEtapa;
	}

	public List<SubtipoEtapa> getSubTiposEtapa() {
		return subTiposEtapa;
	}

	public String getNomeEtapa() {
		return nomeEtapa;
	}

	public void setNomeEtapa(String nomeEtapa) {
		this.nomeEtapa = nomeEtapa;
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public SubtipoEtapa getSubTpEtapa() {
		return subTpEtapa;
	}

	public void setSubTpEtapa(SubtipoEtapa subTpEtapa) {
		this.subTpEtapa = subTpEtapa;
	}

	public Date getInicio() {
		return inicio;
	}

	public void setInicio(Date inicio) {
		this.inicio = inicio;
	}

	public Date getFim() {
		return fim;
	}

	public void setFim(Date fim) {
		this.fim = fim;
	}

	public PeriodoAvaliacao getPeriodoAval() {
		return periodoAval;
	}
	
	public void setPeriodoAval(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAval = periodoAvaliacao;
	}

	public boolean isCheckTipoAvaliacao() {
		return checkTipoAvaliacao;
	}

	public void setCheckTipoAvaliacao(boolean checkTipoAvaliacao) {
		this.checkTipoAvaliacao = checkTipoAvaliacao;
	}

}
