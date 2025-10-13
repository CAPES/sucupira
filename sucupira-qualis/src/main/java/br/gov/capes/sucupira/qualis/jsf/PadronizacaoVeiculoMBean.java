package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dao.HistoricoAlteracaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.HistoricoAlteracaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.IdentificadorVeiculo;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorVeiculo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações de padronização de veículos de padronização.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class PadronizacaoVeiculoMBean extends SucupiraMBean<VeiculoPublicacao>{
	
	private static final long serialVersionUID = -604263102437180242L;

	private final static String TRANSACAO = "qualis_liberarAcessoCoordenadorArea_gerenciar";
	
	private final static String FORM = "/gestao_qualis/padronizacao/formPadronizacao";
	
	private final static String VEICULO_PRINCIPAL = "/gestao_qualis/padronizacao/formVeiculoPrincipal";
	
	private final static String LISTA = "/gestao_qualis/padronizacao/listaPadronizacao";
	
	private final static String VISUALIZAR = "/gestao_qualis/padronizacao/viewPadronizacao";
	
	@EJB
	private ProcessadorVeiculo processador;
	
	private boolean checkConsiderarHistorico;
	
	private boolean checkIdVeiculo;
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private boolean checkSituacao;
	
	private Long idVeiculo;
	
	private String issn;
	
	private String titulo;
	
	private Boolean situacao;
	
	Long idVeiculoConsulta = null;
	String issnConsulta = null;
	String tituloConsulta = null;
	boolean considerarHistorico = false;
			
	private String identificadorAtual;
	
	private boolean ativo;
	
	private String tituloAtual;
			
	private List<VeiculoPublicacao> veiculos;
	
	private List<VeiculoPublicacao> veiculosConsiderados;
	
	private List<HistoricoAlteracaoVeiculo> historico;
	
	private List<VeiculoPublicacao> veiculosMesmoIssn;
	
	private List<HistoricoAlteracaoVeiculo> historicoView;
	
	private List<VeiculoPublicacao> veiculosMesmoIssnView;
	
	/**
	 * Construtor padrão.
	 */
	public PadronizacaoVeiculoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		resetConsulta();
		
		resetObjsVisualizacao();
		
		resetObjsView();
	}
	
	private void resetConsulta(){
		checkIssn = false;
		checkTitulo = false;
		checkIdVeiculo = false;
		checkConsiderarHistorico = false;
		checkSituacao = false;
		
		issn = new String();
		titulo = new String();
		idVeiculo = null;
		
		veiculos = new ArrayList<VeiculoPublicacao>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	private void resetObjsVisualizacao(){
		obj = new VeiculoPublicacao();
		obj.setIdentificador(new IdentificadorVeiculo());
		
		historico = new ArrayList<HistoricoAlteracaoVeiculo>();
		veiculosMesmoIssn = new ArrayList<VeiculoPublicacao>();
	}
	
	private void resetObjsView(){
		objView = new VeiculoPublicacao();
		objView.setIdentificador(new IdentificadorVeiculo());
		
		veiculosMesmoIssnView = new ArrayList<VeiculoPublicacao>();
		historicoView = new ArrayList<HistoricoAlteracaoVeiculo>();
	}
	
	/**
	 * Responsável por redirecionar para o cadastro do evento de classificação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String iniciar() throws Exception{
		checkTransacao(TRANSACAO);
		reset();
		return redirect(LISTA);
	}
	
	/**
	 * Responsável por realizar a consultas dos veículos de publicação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		erros = new ListaMensagens();
		
		if(!checkTitulo && !checkIssn && !checkIdVeiculo && !checkSituacao)
			erros.addErro("É necessário selecionar pelo menos um filtro de busca.");
		
		if(checkIdVeiculo)
			ValidatorUtil.validateRequiredFiltroBusca(idVeiculo, "ID Veículo", erros);
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", erros);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
		
		if(checkSituacao)
			ValidatorUtil.validateRequiredFiltroBusca(situacao, "Situação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		setCamposConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(veiculos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTA);
	}
	
	/**
	 * Seta as variáveis para consulta dos veículos de publicação.
	 */
	private void setCamposConsulta() {
		idVeiculoConsulta = null;
		issnConsulta = null;
		tituloConsulta = null;
		considerarHistorico = false;
		
		if(checkIdVeiculo)
			idVeiculoConsulta = idVeiculo;
		
		if(checkIssn)
			issnConsulta = issn;
		
		if(checkTitulo)
			tituloConsulta = titulo;
		
		if(checkConsiderarHistorico)
			considerarHistorico = checkConsiderarHistorico;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		veiculos = getDao(HistoricoAlteracaoVeiculoDao.class).findByTituloIssn(tituloConsulta, issnConsulta, idVeiculoConsulta, considerarHistorico, checkSituacao, situacao, getPaginacao());
	}
	
	/**
	 * Responsável por redirecionar para a página de alteração do evento de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar(VeiculoPublicacao v) throws DAOException{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		veiculosConsiderados = new ArrayList<VeiculoPublicacao>();
		
		obj = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoComIdentificadorVinculadoByIdVeiculo(v.getId());
		
		if(ValidatorUtil.isEmpty(obj.getIdentificador()))
			obj.setIdentificador(new IdentificadorVeiculo());
		
		tituloAtual = obj.getTitulo();
		identificadorAtual = obj.getIdentificador().getCodigo();
		ativo = obj.isAtivo();
		
		if(ValidatorUtil.isNotEmpty(obj.getIdentificador().getCodigo()))
			veiculosConsiderados = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoMesmoIssn(obj.getId(), obj.getIdentificador().getCodigo());
		
		veiculosConsiderados.add(0, obj);
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por redirecionar para a página de definição do veículo principal.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preDefinirPrincipal(VeiculoPublicacao v) throws DAOException{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		veiculosConsiderados = new ArrayList<VeiculoPublicacao>();
		
		obj = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoComIdentificadorVinculadoByIdVeiculo(v.getId());
		
		if(ValidatorUtil.isEmpty(obj.getIdentificador()))
			obj.setIdentificador(new IdentificadorVeiculo());
		
		if(ValidatorUtil.isNotEmpty(obj.getIdentificador().getCodigo()))
			veiculosConsiderados = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoMesmoIssn(obj.getId(), obj.getIdentificador().getCodigo());
		
		veiculosConsiderados.add(0, obj);
		
		return redirect(VEICULO_PRINCIPAL);
	}
	
	/**
	 * Responsável por visualizar o veículo de publicação e o histórico de alteração.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String visualizar(VeiculoPublicacao v) throws DAOException{
		checkTransacao(TRANSACAO);
		
		resetObjsVisualizacao();
		
		obj = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoComIdentificadorVinculadoByIdVeiculo(v.getId());
		
		historico = getDao(HistoricoAlteracaoVeiculoDao.class).findByVeiculo(v.getId());
		
		if(ValidatorUtil.isNotEmpty(v.getIdentificador().getCodigo()))
			veiculosMesmoIssn = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoMesmoIssn(v.getId(), v.getIdentificador().getCodigo());
		
		return redirect(VISUALIZAR);
	}
	
	/**
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		resetObjsView();
		
		long idVeiculo = getParameterLong("idVeiculo");
		
		objView = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoComIdentificadorVinculadoByIdVeiculo(idVeiculo);
		
		historicoView = getDao(HistoricoAlteracaoVeiculoDao.class).findByVeiculo(objView.getId());
		
		if(ValidatorUtil.isNotEmpty(objView.getIdentificador()))
			veiculosMesmoIssnView = getDao(VeiculoPublicacaoQualisDao.class).findVeiculoMesmoIssn(objView.getId(), objView.getIdentificador().getCodigo());
	}
	
	/**
	 * Volta para a página de listagem.
	 * 
	 * @return
	 */
	public String voltarListagem(){
		resetObjsVisualizacao();
		resetObjsView();
		return redirect(LISTA);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(identificadorAtual, "ISSN", erros);
		ValidatorUtil.validateRequired(tituloAtual, "Título", erros);
		
		if(ValidatorUtil.isNotEmpty(identificadorAtual) && identificadorAtual.length() != 9)
			erros.addErro("ISSN: Deve possuir 8 caracteres.", "ISSN");
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por alterar o veículo de publicação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			processador.alterar(obj, identificadorAtual, tituloAtual, ativo, veiculosConsiderados);
			
			addMensagemInformacao(MensagensArquitetura.INFORMACOES_SALVAS_COM_SUCESSO);
			
			finalizarOperacao();
			
			reset();
			
			return redirect(LISTA);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por alterar o veículo de publicação principal vinculado a um issn.
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String definirPrincipal() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			VeiculoPublicacao veiculoPrincipal = new VeiculoPublicacao();
			for(VeiculoPublicacao v : veiculosConsiderados)
				if(v.isPrincipal())
					veiculoPrincipal = CloneUtil.clone(v);
			
			processador.definirPrincipal(veiculoPrincipal);
			
			addMensagemInformacao("Veículo principal definido com sucesso.");
			
			finalizarOperacao();
			
			reset();
			
			return redirect(LISTA);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}

	public boolean isCheckIssn() {
		return checkIssn;
	}

	public void setCheckIssn(boolean checkIssn) {
		this.checkIssn = checkIssn;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getIdentificadorAtual() {
		return identificadorAtual;
	}

	public void setIdentificadorAtual(String identificadorAtual) {
		this.identificadorAtual = identificadorAtual;
	}

	public String getTituloAtual() {
		return tituloAtual;
	}

	public void setTituloAtual(String tituloAtual) {
		this.tituloAtual = tituloAtual;
	}

	public List<VeiculoPublicacao> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoPublicacao> veiculos) {
		this.veiculos = veiculos;
	}

	public List<HistoricoAlteracaoVeiculo> getHistorico() {
		return historico;
	}

	public void setHistorico(List<HistoricoAlteracaoVeiculo> historico) {
		this.historico = historico;
	}
	
	public boolean isCheckConsiderarHistorico() {
		return checkConsiderarHistorico;
	}

	public void setCheckConsiderarHistorico(boolean checkConsiderarHistorico) {
		this.checkConsiderarHistorico = checkConsiderarHistorico;
	}

	public boolean isCheckIdVeiculo() {
		return checkIdVeiculo;
	}

	public void setCheckIdVeiculo(boolean checkIdVeiculo) {
		this.checkIdVeiculo = checkIdVeiculo;
	}

	public Long getIdVeiculo() {
		return idVeiculo;
	}

	public void setIdVeiculo(Long idVeiculo) {
		this.idVeiculo = idVeiculo;
	}

	public List<VeiculoPublicacao> getVeiculosMesmoIssn() {
		return veiculosMesmoIssn;
	}

	public void setVeiculosMesmoIssn(List<VeiculoPublicacao> veiculosMesmoIssn) {
		this.veiculosMesmoIssn = veiculosMesmoIssn;
	}

	public List<HistoricoAlteracaoVeiculo> getHistoricoView() {
		return historicoView;
	}

	public void setHistoricoView(List<HistoricoAlteracaoVeiculo> historicoView) {
		this.historicoView = historicoView;
	}

	public List<VeiculoPublicacao> getVeiculosMesmoIssnView() {
		return veiculosMesmoIssnView;
	}

	public void setVeiculosMesmoIssnView(List<VeiculoPublicacao> veiculosMesmoIssnView) {
		this.veiculosMesmoIssnView = veiculosMesmoIssnView;
	}

	public List<VeiculoPublicacao> getVeiculosConsiderados() {
		return veiculosConsiderados;
	}

	public void setVeiculosConsiderados(List<VeiculoPublicacao> veiculosConsiderados) {
		this.veiculosConsiderados = veiculosConsiderados;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public Boolean getSituacao() {
		return situacao;
	}

	public void setSituacao(Boolean situacao) {
		this.situacao = situacao;
	}
	
}