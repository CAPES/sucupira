package br.gov.capes.sucupira.qualis.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dao.RelatoriosVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioVeiculo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class RelatorioQuantitativoVeiculoAreaMBean extends SucupiraMBean<VeiculoPublicacao>{
	
	private final static String TRANSACAO = "";
	
	private static final String FORM = "/gestao_qualis/relatorios/quantitativoVeiculosArea/formRelatorioQuantitativoVeiculosArea.";
	
	private static final String RELATORIO = "/gestao_qualis/relatorios/quantitativoVeiculosArea/relatorioQuantitativoVeiculosArea.";
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private int ano;
	
	private String issn;
	
	private String titulo;
	
	private List<VeiculoPublicacao> veiculos;
	
	private Map<String, List<DadosRelatorioVeiculo>> dadosRelatorio;
	
	/**
	 * Construtor padrão. 
	 */
	public RelatorioQuantitativoVeiculoAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dados.
	 */
	public void reset(){
		checkIssn = false;
		checkTitulo = false;
		
		ano = CalendarUtil.getAnoAtual();
		issn = new String();
		titulo = new String();
		
		veiculos = new ArrayList<VeiculoPublicacao>();
		
		dadosRelatorio = new TreeMap<String, List<DadosRelatorioVeiculo>>();
	}
	
	/**
	 * Responsável por redirecionar para a página do relatório.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException, ConfiguracaoAmbienteException{
//		checkTransacao(TRANSACAO);
		reset();	
		return redirect(FORM);		
	}
	
	/**
	 * 
	 * @return
	 */
	public String consultar() {
		String codigoIssn = null;
		String nomeTitulo = null;
		
		erros = new ListaMensagens();
		
		if(!checkTitulo && !checkIssn)
			erros.addErro("É necessário selecionar pelo menos um filtro de busca.");
		
		if(checkIssn){ 
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", erros);
			codigoIssn = issn;
		}
		
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
			
			if( ! ValidatorUtil.isEmpty(titulo)) {
				if(titulo.length() < 3) {
					erros.addErro("O título do veículo deve possuir no mínimo 3 caracteres");
				}
			}
			
			nomeTitulo = titulo;
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return FORM;
		}
		
		veiculos = getDao(VeiculoPublicacaoQualisDao.class).findByTituloIssn(nomeTitulo, codigoIssn, null);
		
		if(ValidatorUtil.isEmpty(veiculos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM);
	}
	
	/**
	 * 
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 */
	public String gerarRelatorio(VeiculoPublicacao v) throws IOException, DAOException{
//		checkTransacao(TRANSACAO);
		
		obj = v;
		
		dadosRelatorio = getDao(RelatoriosVeiculoPublicacaoDao.class).findVeiculosRelatorioQuantitativoArea(ano, 
									getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
		
		if(ValidatorUtil.isEmpty(dadosRelatorio)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return redirect(RELATORIO);
	}
	
	/**
	 * 
	 * @return
	 */
	public String voltar(){
		return redirect(FORM);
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

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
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

	public List<VeiculoPublicacao> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoPublicacao> veiculos) {
		this.veiculos = veiculos;
	}

	public Map<String, List<DadosRelatorioVeiculo>> getDadosRelatorio() {
		return dadosRelatorio;
	}

	public void setDadosRelatorio(Map<String, List<DadosRelatorioVeiculo>> dadosRelatorio) {
		this.dadosRelatorio = dadosRelatorio;
	}
	
}