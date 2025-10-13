package br.gov.capes.sucupira.coletaonline.relatorios.jsf;

import java.io.IOException;
import java.util.ArrayList;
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
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.sucupira.gestaoppg.dao.ProgramaFomentoExternoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaFomentoExterno;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * MBean responsável por cuidar do relatório dos Programas de Fomento Externo 
 * 
 * @author Jonathan Lima
 *
 */
@Named
@SessionScoped
public class RelatorioFomentoExternoMBean extends AbstractSucupiraMBean{
	
	/** Página com os filtros e o relatório */
	public final static String FORM = "/coleta_online/relatorios/relatorioProgramaFomentoExterno/formRelatorioProgramaFomentoExterno";
	public final static String RELATORIO = "/coleta_online/relatorios/relatorioProgramaFomentoExterno/relatorioProgramaFomentoExterno";
	
	/** Transação para o caso de uso */
	public final static String TRANSACAO =  "coletaOnline_relatorioProgramaFomentoExterno";
	
	/** Representa o Financiador */
	private ProgramaFomentoExterno programaFomento;

	/** Variáveis usadas na consulta */
	private String nome;
	
	private String identificadorFinanciador;
	
	private Long tipoIdentificadorFinanciador;
	
	private String nomeFinanciador;
	
	/** Filtros de auxílio na consulta */
	private boolean checkNome;
	private boolean checkSomenteFinanciadoresNacionais;
	private boolean checkNomeFinanciador;
	
	/** Retorno da consulta para montagem do relatório */
	private List<ProgramaFomentoExterno> listaPrograma;
	
	/** Indica o tipo de Relatório que será gerado (HTML, XLS)*/
	private String tipoExibicaoRelatorio;
	
	/** Variáveis passadas para o DAO fazer a consulta */
	private String nomeP, nmFinanciador;
	
	/**
	 * Limpa os dados para o relatório ser gerado
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	private void reset() throws DAOException, ConfiguracaoAmbienteException{
		
		listaPrograma = new ArrayList<ProgramaFomentoExterno>();
		
		programaFomento = new ProgramaFomentoExterno();
		
		nome = "";
		identificadorFinanciador = "";
		tipoIdentificadorFinanciador = new Long(0);
		nomeFinanciador = "";
		
		checkNome = false;
		checkNomeFinanciador = false;
		checkSomenteFinanciadoresNacionais = false;
		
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
		
		if(checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome do Programa", lista);
		
		if(checkNomeFinanciador)
			ValidatorUtil.validateRequiredFiltroBusca(nomeFinanciador, "Financiador", lista);
		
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
		
		ProgramaFomentoExternoDao dao = getDao(ProgramaFomentoExternoDao.class);
		
		nomeP = "";
		nmFinanciador = "";
			
		if (checkNome)
			nomeP = nome;
		
		if(checkNomeFinanciador)
			nmFinanciador = nomeFinanciador;
			
		listaPrograma = dao.findByfilters(nomeP, nmFinanciador, checkSomenteFinanciadoresNacionais);
		
		if(listaPrograma.isEmpty()){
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
		
		linhas.add(new String[]{"Programa de Fomento Externo", "Tipo de Identificador - Financiador", "Identificador - Financiador", "Financiador"});
		
		consultar();
		
		for(ProgramaFomentoExterno pfe : listaPrograma){
			linhas.add(new String[]{pfe.getNmProgramaExterno(),
									pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getTipoIdentificadorRegistrado().getDsTipoIdentificador(),
									pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().getIdentificadorRegistrado().getNumeroIdentificadorRegistradoFormatado(),
									pfe.getFinanciador().getPapelPessoa().getPessoaJuridica().getNmPessoa()});
		}

		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Retorna os Tipos de Documentos para Financiador Nacional
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public List<SelectItem> getTipoIdentificadores() throws DAOException, Exception{
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CNPJ,"CNPJ"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.CPF,"CPF"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.PASSAPORTE,"PASSAPORTE"));
		itens.add(new SelectItem(TipoIdentificadorRegistrado.NUM_IDENTIFICACAO_GOVERNAMENTAL,"NÚMERO DE IDENTIFICAÇÃO GOVERNAMENTAL"));
		
		return itens;
	}
	
	/**
	 * Getters e Setters
	 * 
	 */
	public ProgramaFomentoExterno getProgramaFomento() {
		return programaFomento;
	}

	public void setProgramaFomento(ProgramaFomentoExterno programaFomento) {
		this.programaFomento = programaFomento;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getIdentificadorFinanciador() {
		return identificadorFinanciador;
	}

	public void setIdentificadorFinanciador(String identificadorFinanciador) {
		this.identificadorFinanciador = identificadorFinanciador;
	}

	public Long getTipoIdentificadorFinanciador() {
		return tipoIdentificadorFinanciador;
	}

	public void setTipoIdentificadorFinanciador(Long tipoIdentificadorFinanciador) {
		this.tipoIdentificadorFinanciador = tipoIdentificadorFinanciador;
	}

	public String getNomeFinanciador() {
		return nomeFinanciador;
	}

	public void setNomeFinanciador(String nomeFinanciador) {
		this.nomeFinanciador = nomeFinanciador;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckSomenteFinanciadoresNacionais() {
		return checkSomenteFinanciadoresNacionais;
	}

	public void setCheckSomenteFinanciadoresNacionais(
			boolean checkSomenteFinanciadoresNacionais) {
		this.checkSomenteFinanciadoresNacionais = checkSomenteFinanciadoresNacionais;
	}

	public boolean isCheckNomeFinanciador() {
		return checkNomeFinanciador;
	}

	public void setCheckNomeFinanciador(boolean checkNomeFinanciador) {
		this.checkNomeFinanciador = checkNomeFinanciador;
	}

	public List<ProgramaFomentoExterno> getListaPrograma() {
		return listaPrograma;
	}

	public void setListaPrograma(List<ProgramaFomentoExterno> listaPrograma) {
		this.listaPrograma = listaPrograma;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
}