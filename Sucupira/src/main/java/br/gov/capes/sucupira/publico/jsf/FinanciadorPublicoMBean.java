package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.ContentNotFoundException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoAgenciaFomentoDao;
import br.gov.capes.sucupira.coletaonline.dominio.ProgramaFinanciador;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;

/**
 * MBean responsável por cuidar da consulta pública do financiador de programa
 * 
 * @author Jusabe Samuel
 *
 */
@Named
@ViewScoped
public class FinanciadorPublicoMBean extends BaseConsultaPublicaMBean<ProgramaFinanciador> {

	private final static String LISTA = "/public/consultas/coleta/financiadorPrograma/listaFinanciadorPrograma";
	private final static String VIEW = "/public/consultas/coleta/financiadorPrograma/viewFinanciadorPrograma";
	
	public final static int pessoaFisica = 1;
	public final static int pessoaJuridica = 2;
	
	@Inject
	protected FiltroConsultaColetaMBean filtroConsulta;
	
	/** Representa uma lista de financiadores */
	private List<HashMap<String, Object>> financiadores;
	
	/** Indica um HashMap de financiador */
	private HashMap<String, Object> financiador;
	
	/** Indica o nome do financiador */
	private String nomeFinanciador;
	
	/** Identificador do tipo de agência de fomento */
	private long idTipoAgenciaFomento;
	
	/** Identificador do tipo de pessoa */
	private int idTipoPessoa;
	
	/** Representa o status jurídico */
	private char statusJuridico;
	
	/** Representa o nome do financiador utilizado na consulta */
	private String nomeConsulta;
	
	/** Identificador do tipo de pessoa para ser utilizado na consulta */
	private int idTipoPessoaConsulta;
	
	/** Identificador do tipo de agência para ser utilizado na consulta */
	private long idTipoAgenciaConsulta;
	
	/** Representa o status jurídico utilizado na consulta */
	private char statusJuridicoConsulta;
	
	/** Filtros utilizados na consulta */
	boolean checkNomeFinanciador, checkTipoAgencia, checkStatusJuridico, checkTipoPessoa;
	
	/** Representa o tipo de agência de fomento para ser utilizado no combo */
	private List<SelectItem> comboTipoAgenciaFomento;
	
	/** Representa o status jurídico para ser utilizado no combo */
	private List<SelectItem> comboStatusJuridico;
	
	/**
	 * Construtor da classe
	 */
	public FinanciadorPublicoMBean() throws Exception{
		reset();
	}
	
	public void reset() throws Exception{
		resetCamposBase();
		
		obj = new ProgramaFinanciador();
		
		nomeFinanciador = "";
		idTipoPessoa = 0;
		idTipoAgenciaFomento = 0;
		statusJuridico = ' ';
		
		checkNomeFinanciador = false; 
		checkTipoPessoa = false;
		checkTipoAgencia = false; 
		checkStatusJuridico = false;
		
		comboTipoAgenciaFomento = new ArrayList<SelectItem>();
		comboStatusJuridico = new ArrayList<SelectItem>();
		
		financiadores = new ArrayList<HashMap<String, Object>>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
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
		
		if(checkNomeFinanciador)
			ValidatorUtil.validateRequiredFiltroBusca(nomeFinanciador, "Financiador", lista);
		if(checkTipoPessoa)
			ValidatorUtil.validateRequiredFiltroBusca(idTipoPessoa, "Tipo de Pessoa", lista);
		if(checkTipoAgencia)
			ValidatorUtil.validateRequiredFiltroBusca(idTipoAgenciaFomento, "Tipo de Agência Financiadora", lista);
		if(checkStatusJuridico)
			ValidatorUtil.validateRequiredFiltroBusca(statusJuridico, "Status Jurídico", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public void consultar() throws Exception {

		financiadores = new ArrayList<HashMap<String, Object>>();
		
		if(!validate())
			return;
		
		setPaginacao(new PaginacaoListagem(1));
		
		nomeConsulta = "";
		idTipoPessoaConsulta = 0;
		idTipoAgenciaConsulta = 0;
		statusJuridicoConsulta = ' ';
		
		if(checkNomeFinanciador)
			nomeConsulta = nomeFinanciador;
		if(checkTipoPessoa)
			idTipoPessoaConsulta = idTipoPessoa;
		if(checkTipoAgencia)
			idTipoAgenciaConsulta = idTipoAgenciaFomento;
		if(checkStatusJuridico)
			statusJuridicoConsulta = statusJuridico;
		
		if(!(idTipoPessoaConsulta == pessoaFisica && checkStatusJuridico == true))
			carregarDadosListagem();
		
		if(financiadores.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}
	
	/**
	 * Método responsável para carregar os dados da listagem
	 */
	public void carregarDadosListagem() throws Exception{

		financiadores = getDao(FinanciadorDao.class).consultaPublico(	ano, 
																		programa.getId(), 
																		nomeConsulta, 
																		idTipoAgenciaConsulta, 
																		statusJuridicoConsulta, 
																		checkTipoPessoa,
																		idTipoPessoaConsulta == pessoaJuridica, 
																		getPaginacao());
	}

	public String visualizar() throws ContentNotFoundException {
		long identificador = getParameterLong("id_financiador");
		getGenericDao().checkExitencia(Financiador.class, identificador);
		
		financiador = getDao(FinanciadorDao.class).findFinanciadorPublico(identificador);
		
		return null;
	}

	public long getIdTipoAgenciaFomento() {
		return idTipoAgenciaFomento;
	}

	public void setIdTipoAgenciaFomento(long idTipoAgenciaFomento) {
		this.idTipoAgenciaFomento = idTipoAgenciaFomento;
	}

	/**
	 * Recupera os tipos de agência de fomento para ser utilizado no combo
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	public List<SelectItem> getComboTipoAgenciaFomento() throws ConfiguracaoAmbienteException, Exception {
		if(comboTipoAgenciaFomento == null || comboTipoAgenciaFomento.isEmpty())
			comboTipoAgenciaFomento = toSelectItens(getDao(TipoAgenciaFomentoDao.class).findAllAtivosProjetado(), "id", "nomeTipoAgenciaFomento");
		
		return comboTipoAgenciaFomento;
	}

	public void setComboTipoAgenciaFomento(List<SelectItem> comboTipoAgenciaFomento) {
		this.comboTipoAgenciaFomento = comboTipoAgenciaFomento;
	}

	/**
	 * Responsável por recuperar o status jurídico para ser utilizado no combo
	 * 
	 * @return
	 */
	public List<SelectItem> getComboStatusJuridico() {
		if(comboStatusJuridico == null || comboStatusJuridico.isEmpty())
			comboStatusJuridico = (List<SelectItem>) TipoStatusJuridico.getAllStatusJuridicoCombo();
		
		return comboStatusJuridico;
	}

	public void setComboStatusJuridico(List<SelectItem> comboStatusJuridico) {
		this.comboStatusJuridico = comboStatusJuridico;
	}

	public String getNomeFinanciador() {
		return nomeFinanciador;
	}

	public void setNomeFinanciador(String nomeFinanciador) {
		this.nomeFinanciador = nomeFinanciador;
	}

	public boolean isCheckNomeFinanciador() {
		return checkNomeFinanciador;
	}

	public void setCheckNomeFinanciador(boolean checkNomeFinanciador) {
		this.checkNomeFinanciador = checkNomeFinanciador;
	}

	public boolean isCheckTipoAgencia() {
		return checkTipoAgencia;
	}

	public void setCheckTipoAgencia(boolean checkTipoAgencia) {
		this.checkTipoAgencia = checkTipoAgencia;
	}

	public boolean isCheckStatusJuridico() {
		return checkStatusJuridico;
	}

	public void setCheckStatusJuridico(boolean checkStatusJuridico) {
		this.checkStatusJuridico = checkStatusJuridico;
	}

	
	public List<HashMap<String, Object>> getFinanciadores() {
		return financiadores;
	}

	public void setFinanciadores(List<HashMap<String, Object>> financiadores) {
		this.financiadores = financiadores;
	}

	public char getStatusJuridico() {
		return statusJuridico;
	}

	public void setStatusJuridico(char statusJuridico) {
		this.statusJuridico = statusJuridico;
	}

	public int getIdTipoPessoa() {
		return idTipoPessoa;
	}

	public void setIdTipoPessoa(int idTipoPessoa) {
		this.idTipoPessoa = idTipoPessoa;
	}

	public boolean isCheckTipoPessoa() {
		return checkTipoPessoa;
	}

	public void setCheckTipoPessoa(boolean checkTipoPessoa) {
		this.checkTipoPessoa = checkTipoPessoa;
	}

	public HashMap<String, Object> getFinanciador() {
		return financiador;
	}

	public void setFinanciador(HashMap<String, Object> financiador) {
		this.financiador = financiador;
	}
	
}
