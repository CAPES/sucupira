package br.gov.capes.sucupira.qualis.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.qualis.dao.DadosQuantitativosQualisDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.relatorio.DadosQuantitativosQualis;
import br.gov.capes.sucupira.qualis.relatorio.DetalheDadosQuantitativosQualis;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por gerar o relatório individual do periódico.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class RelatorioIndividualVeiculoMBean extends SucupiraMBean<VeiculoPublicacao>{
	
	private final static String TRANSACAO = "qualis_relatorioHistoricoClassificacao";
	
	private static final String FORM = "/gestao_qualis/relatorios/individualVeiculo/formRelatorioIndividualVeiculo";
	
	private static final String RELATORIO = "/gestao_qualis/relatorios/individualVeiculo/relatorioIndividualVeiculo";
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private String issn;
	
	private String titulo;
	
	private String codigoIssn;
	
	private String nomeTitulo;
	
	private int anoRelatorio;
	
	private List<VeiculoPublicacao> veiculos;
	
	private DadosQuantitativosQualis dadosGerais;
	
	/**
	 * Construtor padrão. 
	 */
	public RelatorioIndividualVeiculoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dados.
	 */
	public void reset(){
		checkIssn = false;
		checkTitulo = false;
		
		anoRelatorio = CalendarUtil.getAnoAtual();
		issn = new String();
		titulo = new String();
		
		veiculos = new ArrayList<VeiculoPublicacao>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Responsável por redirecionar para a página do relatório.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		reset();	
		return redirect(FORM);		
	}
	
	/**
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException {
		erros = new ListaMensagens();
		
		if(!checkTitulo && !checkIssn)
			erros.addErro("É necessário selecionar pelo menos um filtro de busca.");
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", erros);
		
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);
			
			if(ValidatorUtil.isNotEmpty(titulo) && titulo.length() < 3)
				erros.addErro("O título do veículo deve possuir no mínimo 3 caracteres");
		}
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		setCamposConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(veiculos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM);
	}
	
	/**
	 * Seta as variáveis para consultar dos periódicos.
	 */
	private void setCamposConsulta() {
		codigoIssn = null;
		nomeTitulo = null;
		
		if(checkIssn)
			codigoIssn = issn;
		
		if(checkTitulo)
			nomeTitulo = titulo;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		veiculos = getDao(VeiculoPublicacaoQualisDao.class).findByTituloIssn(nomeTitulo, codigoIssn, getPaginacao());
	}
	
	/**
	 * 
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 */
	public String gerarRelatorio(VeiculoPublicacao v) throws IOException, DAOException{
		checkTransacao(TRANSACAO);
		
		obj = v;
		
		dadosGerais = getDao(DadosQuantitativosQualisDao.class).findQuantitativosByVeiculo(obj.getId());
		
		if(dadosGerais.isSemResultados()){
			addMensagemAviso("O veículo de publicação selecionado não está associado a nenhuma produção.");
			return null;
		}
		
		return redirect(RELATORIO);
	}
	
	public List<EventoClassificacao> getEventos(){
		return CollectionUtil.toList(dadosGerais.getDados().keySet());
	}
	
	public List<AreaAvaliacao> getAreas(EventoClassificacao evento){
		if(evento != null)
			return CollectionUtil.toList(dadosGerais.getDados().get(evento).keySet());
		else
			return new ArrayList<>();
	}
	
	public List<DetalheDadosQuantitativosQualis> getDados(EventoClassificacao evento, AreaAvaliacao area){
		if(evento != null && area != null)
			return dadosGerais.getDados().get(evento).get(area);
		else
			return new ArrayList<>();
	}
	
	public boolean isSemResultados(){
		return dadosGerais.isSemResultados();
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

	public int getAnoRelatorio() {
		return anoRelatorio;
	}

	public void setAnoRelatorio(int anoRelatorio) {
		this.anoRelatorio = anoRelatorio;
	}

	public List<VeiculoPublicacao> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoPublicacao> veiculos) {
		this.veiculos = veiculos;
	}
	
}