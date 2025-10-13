package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.dao.RegistroEntradaDao;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.seguranca.dominio.RastreioOperacao;
import br.gov.capes.arq.seguranca.dominio.RegistroEntrada;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável pela consulta dos registros de entrada
 * 
 * @author Anelisa Diógenes 
 *
 */
@Named("registroEntradaMBean")
@SessionScoped
public class RegistroEntradaMBean extends SucupiraMBean<RegistroEntrada> {
	
	private static final String RELATORIO = "/adm/registroEntrada/relatorioRegistroEntrada";
	private static final String LISTAGEM =  "/adm/registroEntrada/listaRegistroEntrada";
	
	/** Indica os registros de entrada encontrados na busca*/
	private ArrayList<RegistroEntrada> registroEntrada;
	
	/** Rastreio de Operações associados ao registro de entrada */
	private ArrayList<RastreioOperacao> rastreioOperacao;
	
	/** Indica se o registro de entrada contém erro de operação */
	private ArrayList<Boolean> listaExisteErro;
	
	/** Indica o registro de entrada no momento da visualização */
	private RegistroEntrada registroVisualizar;
	
	/** Indica se a consulta é filtrada pelo usuário */
	private boolean checkUsuario;
	
	/** Indica se a consulta é filtrada pelo erro */
	private boolean checkErro;
	
	/** Indica se a consulta é filtrada pelo período */
	private boolean checkPeriodo;
	
	/** Indica se a consulta é filtrada pelo ID */
	private boolean checkId;
	
	/** Indica se a consulta é filtrada pelos registros de entrada com erros */
	private boolean checkRegistroErro;
	
	/** Usados como filtros de busca */
	private String nomeUsuario, nmUsuario, erroOperacao, consultaErroOperacao;
	private Long numId, consultaId;
	private Date dataEntrada, dataSaida, consultaDataEntrada, consultaDataSaida;
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		registroEntrada = new ArrayList<RegistroEntrada>();
		rastreioOperacao = new ArrayList<RastreioOperacao>();
		checkUsuario = false;
		checkErro = false;
		checkPeriodo = false;
		checkRegistroErro = false;
		checkId = false;
		nomeUsuario = "";
		dataEntrada = null;
		dataSaida = null;
		erroOperacao = "";
		numId = null;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Método responsável por realizar a consulta dos registros de entrada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String realizarConsulta() throws ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao("administracao.consultarRegistroEntrada");
		
		ListaMensagens lista = new ListaMensagens();
		
		if(!valitate())
			return null;
		
		consultaId = null;
		if(checkId)
			consultaId = numId;
		else
			numId = null;
		
		nmUsuario = null;
		if(checkUsuario){
			nmUsuario = nomeUsuario;
		}
		
		consultaErroOperacao = null;
		if(checkErro)
			consultaErroOperacao = getErroOperacao();
		
		consultaDataEntrada = null;
		consultaDataSaida = null;
		if(checkPeriodo){
			consultaDataEntrada = dataEntrada;
			consultaDataSaida = dataSaida;
		}
		
		addMensagens(lista);
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if(registroEntrada.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		return LISTAGEM;
	}
	
	/**
	 * Método responsável em carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao("administracao.consultarRegistroEntrada");
		
		registroEntrada = getDao(RegistroEntradaDao.class).findGeral(checkRegistroErro, consultaId, nmUsuario, consultaErroOperacao, consultaDataEntrada, consultaDataSaida, getPaginacao());
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean valitate() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkId)
			ValidatorUtil.validateRequiredFiltroBusca(numId, "ID", lista);
		
		if(checkUsuario)
			ValidatorUtil.validateRequiredFiltroBusca(nomeUsuario, "Usuário", lista);
		
		if(checkErro)
			ValidatorUtil.validateRequiredFiltroBusca(erroOperacao, "Erro de Operação", lista);
		
		if(checkPeriodo){
			ValidatorUtil.validaDatasNoPeriodoInformado(dataEntrada, dataSaida, "Período", lista);
			ValidatorUtil.validaOrdemTemporalDatas(dataEntrada, dataSaida, true, "Período", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por visualizar os dados de um registro de entrada
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public void visualizar() throws DAOException, ConfiguracaoAmbienteException, IOException, SQLException{
		checkTransacao("administracao.consultarRegistroEntrada");
		
		long idRegistroEntrada = getParameterLong("idRegistroEntrada");
		rastreioOperacao = getDao(RegistroEntradaDao.class).findRastreioOperacaoById(idRegistroEntrada);
		registroVisualizar = getDao(RegistroEntradaDao.class).findRegistroEntradaoById(idRegistroEntrada);
	}
	
	/**
	 * Responsável por inicializar a página de busca dos registros de entrada
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public String irParaConsultar() throws ConfiguracaoAmbienteException, Exception{
		checkTransacao("administracao.consultarRegistroEntrada");
		reset();
		return LISTAGEM;
	}
	
	public ArrayList<RegistroEntrada> getRegistroEntrada() {
		return registroEntrada;
	}

	public void setRegistroEntrada(ArrayList<RegistroEntrada> registroEntrada) {
		this.registroEntrada = registroEntrada;
	}

	public boolean isCheckUsuario() {
		return checkUsuario;
	}

	public void setCheckUsuario(boolean checkUsuario) {
		this.checkUsuario = checkUsuario;
	}

	public boolean isCheckErro() {
		return checkErro;
	}

	public void setCheckErro(boolean checkErro) {
		this.checkErro = checkErro;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public String getNomeUsuario() {
		return nomeUsuario;
	}

	public void setNomeUsuario(String nomeUsuario) {
		this.nomeUsuario = nomeUsuario;
	}

	public String getErroOperacao() {
		return erroOperacao;
	}

	public void setErroOperacao(String erroOperacao) {
		this.erroOperacao = erroOperacao;
	}

	public Date getDataEntrada() {
		return dataEntrada;
	}

	public void setDataEntrada(Date dataEntrada) {
		this.dataEntrada = dataEntrada;
	}

	public Date getDataSaida() {
		return dataSaida;
	}

	public void setDataSaida(Date dataSaida) {
		this.dataSaida = dataSaida;
	}

	public boolean isCheckId() {
		return checkId;
	}

	public void setCheckId(boolean checkId) {
		this.checkId = checkId;
	}

	public Long getNumId() {
		return numId;
	}

	public void setNumId(Long numId) {
		this.numId = numId;
	}

	public ArrayList<RastreioOperacao> getRastreioOperacao() {
		return rastreioOperacao;
	}

	public void setRastreioOperacao(ArrayList<RastreioOperacao> rastreioOperacao) {
		this.rastreioOperacao = rastreioOperacao;
	}

	public RegistroEntrada getRegistroVisualizar() {
		return registroVisualizar;
	}

	public void setRegistroVisualizar(RegistroEntrada registroVisualizar) {
		this.registroVisualizar = registroVisualizar;
	}

	public boolean isCheckRegistroErro() {
		return checkRegistroErro;
	}

	public void setCheckRegistroErro(boolean checkRegistroErro) {
		this.checkRegistroErro = checkRegistroErro;
	}

	public ArrayList<Boolean> getListaExisteErro() {
		return listaExisteErro;
	}

	public void setListaExisteErro(ArrayList<Boolean> listaExisteErro) {
		this.listaExisteErro = listaExisteErro;
	}
	
}