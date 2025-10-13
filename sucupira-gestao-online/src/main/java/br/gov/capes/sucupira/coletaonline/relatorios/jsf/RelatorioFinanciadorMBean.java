package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoStatusJuridico;
import br.gov.capes.sucupira.coletaonline.dao.FinanciadorDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Financiador;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * MBean responsável por cuidar do relatório geral de Financiadores
 * 
 * @author Jonathan Lima
 *
 */
@Named
@SessionScoped
public class RelatorioFinanciadorMBean extends AbstractSucupiraMBean{
	
	/** Página com os filtros e o relatório */
	public final static String FORM = "/coleta_online/relatorios/relatorioFinanciador/formRelatorioFinanciador";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioFinanciador/relatorioFinanciador";
	
	/** Transação para o caso de uso */
	public final static String TRANSACAO =  "coletaOnline_relatorioGeralFinanciadores";
	
	/** Representa o Financiador */
	private Financiador financiador;
	
	/** Variáveis usadas na consulta */

	private String nome_real;
	
	private Character status ;
	
	private String tipoPessoa;
	
	private static final String PESSOA_FISICA = "F";
	private static final String PESSOA_JURIDICA = "J";
	
	/** Filtros de auxílio na consulta */
	private boolean checkNome_real;
	private boolean checkStatus;
	private boolean checkTipoPessoa;
	private boolean checkSomenteFinanciadoresNacionais;
	
	/** Retorno da consulta para montagem do relatório */
	private List<Financiador> lista_financiador;
	
	/** Indica o tipo de Relatório que será gerado (HTML, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/** Variáveis passadas para o DAO fazer a consulta */
	private String nomeFinanciador;
	
	private boolean pessoaFisica, pessoaJuridica;
	
	private Character statusJuridico;
	
	/**
	 * Limpa os dados para o relatório ser gerado
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	private void reset() throws DAOException, ConfiguracaoAmbienteException{
		
		lista_financiador = new ArrayList<Financiador>();
		
		financiador = new Financiador();
		
		nome_real = "";
		status = ' ';
		tipoPessoa = "";
		
		checkNome_real = false;
		checkStatus = false;
		checkSomenteFinanciadoresNacionais = false;
		checkTipoPessoa = false;
		
		setTipoExibicaoRelatorio("html");
	}
	
	/**
	 * Ponto de entrada para a geração do relatório
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String preGerarRelatorio() throws DAOException, ConfiguracaoAmbienteException{
		
		checkTransacao(TRANSACAO);
		
		reset();
		
		return redirect(FORM);
	}
	
	/**
	 * Valida os campos de filtro
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		if(checkTipoPessoa)
			ValidatorUtil.validateRequiredFiltroBusca(tipoPessoa, "Tipo de Financiador", lista);
			
		if(checkNome_real)
			ValidatorUtil.validateRequiredFiltroBusca(nome_real, "Financiador", lista);
		
		if(checkStatus)
			ValidatorUtil.validateRequiredFiltroBusca(status, "Status Jurídico", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável pela consulta que irá ser usado no relatótio
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception {
		
		checkTransacao(TRANSACAO);
		
		if(!validate()) 
			return null;
		
		FinanciadorDao dao = getDao(FinanciadorDao.class);
		
		nomeFinanciador = "";
		statusJuridico = ' ';
		pessoaFisica = false;
		pessoaJuridica = false;
		
		if(checkTipoPessoa){
			if(tipoPessoa.equals(PESSOA_FISICA))
				pessoaFisica = true;
			else if(tipoPessoa.equals(PESSOA_JURIDICA))
				pessoaJuridica = true;
		}
			
		
		if(checkNome_real)
			nomeFinanciador = nome_real;
		
		if(checkStatus)
			statusJuridico = status;
			
		lista_financiador = dao.findByfilters(nomeFinanciador, statusJuridico, checkSomenteFinanciadoresNacionais, pessoaFisica, pessoaJuridica);
		
		if(lista_financiador.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return RELATORIO;
	}
	
	/**
	 * Responsável por gerar o relatório
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String gerarRelatorio() throws Exception{
		
		if(!validate())
			return null;
		
		if(getTipoExibicaoRelatorio().equals("xls"))
			return gerarXLS();
		
		return consultar();
	}
	
	/**
	 * Gera o relatório em xls
	 * 
	 * @return
	 * @throws Exception
	 */
	private String gerarXLS() throws Exception, IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"Tipo Identificador", "Identificador", "Nome Real", "Nome Fantasia", "Sigla"});
		
		consultar();
		
		for(Financiador f : lista_financiador){
			linhas.add(new String[]{f.getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador(),
									f.getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado(),
									f.getPapelPessoa().getPessoaJuridica().getNmPessoa(),
									f.getPapelPessoa().getPessoaJuridica().getNmFantasiaPessoaJuridica(),
									f.getPapelPessoa().getPessoaJuridica().getSgPessoaJuridica()});
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Recupera os tipos de pessoa selecionadas associadas ao Financiador para retorna-las 
	 * em um combo
	 * 
	 * @return
	 */
	public List<SelectItem> getTpPessoa(){
		List<SelectItem> itens = new ArrayList<SelectItem>();
	
		itens.add(new SelectItem("", "--SELECIONE--"));
		itens.add(new SelectItem(PESSOA_FISICA, "Pessoa Física"));
		itens.add(new SelectItem(PESSOA_JURIDICA, "Pessoa Jurídica"));
		
		return itens;
	}
	
	/**
	 * Recupera todo os tipos de status jurídico referentes a pessoa jurídica para retorna-los em um 
	 * combobox
	 * 
	 * @return
	 */
	public Collection<SelectItem> getTipoStatusJuridico(){
		Collection<SelectItem> itens = new ArrayList<SelectItem>();
		
		for(TipoStatusJuridico tsj: TipoStatusJuridico.tiposExibicao()){
			SelectItem se = new SelectItem(tsj.getId(), tsj.getDenominacao());
			itens.add(se);
		}
		
		return itens;
	}
	
	/**
	 * Getters e Setters
	 * 
	 */
	public Financiador getFinanciador() {
		return financiador;
	}

	public void setFinanciador(Financiador financiador) {
		this.financiador = financiador;
	}

	public String getNome_real() {
		return nome_real;
	}

	public void setNome_real(String nome_real) {
		this.nome_real = nome_real;
	}

	public Character getStatus() {
		return status;
	}

	public void setStatus(Character status) {
		this.status = status;
	}

	public String getTipoPessoa() {
		return tipoPessoa;
	}

	public void setTipoPessoa(String tipoPessoa) {
		this.tipoPessoa = tipoPessoa;
	}

	public boolean isCheckNome_real() {
		return checkNome_real;
	}

	public void setCheckNome_real(boolean checkNome_real) {
		this.checkNome_real = checkNome_real;
	}

	public boolean isCheckStatus() {
		return checkStatus;
	}

	public void setCheckStatus(boolean checkStatus) {
		this.checkStatus = checkStatus;
	}

	public boolean isCheckTipoPessoa() {
		return checkTipoPessoa;
	}

	public void setCheckTipoPessoa(boolean checkTipoPessoa) {
		this.checkTipoPessoa = checkTipoPessoa;
	}

	public boolean isCheckSomenteFinanciadoresNacionais() {
		return checkSomenteFinanciadoresNacionais;
	}

	public void setCheckSomenteFinanciadoresNacionais(
			boolean checkSomenteFinanciadoresNacionais) {
		this.checkSomenteFinanciadoresNacionais = checkSomenteFinanciadoresNacionais;
	}

	public List<Financiador> getLista_financiador() {
		return lista_financiador;
	}

	public void setLista_financiador(List<Financiador> lista_financiador) {
		this.lista_financiador = lista_financiador;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
	
}
	