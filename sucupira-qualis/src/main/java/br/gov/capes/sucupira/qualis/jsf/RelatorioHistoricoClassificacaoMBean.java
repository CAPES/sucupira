package br.gov.capes.sucupira.qualis.jsf;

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
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioHistoricoClassificacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável pelas consultas referentes ao relatório de histórico de classificações de veículos.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class RelatorioHistoricoClassificacaoMBean extends SucupiraMBean<ClassificacaoVeiculo> {
	
	private final static String TRANSACAO = "qualis_relatorioHistoricoClassificacao";

	private static final String FORM = "/gestao_qualis/relatorios/historicoClassificacao/formRelatorioHistoricoClassificacao";
	
	private static final String RELATORIO = "/gestao_qualis/relatorios/historicoClassificacao/relatorioHistoricoClassificacao";
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
		
	private String issn;
	
	private String titulo;
	
	private int ano;
	
	private AreaAvaliacao area;
	
	private List<DadosRelatorioHistoricoClassificacao> classificacoes;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Construtor padrão. 
	 */
	public RelatorioHistoricoClassificacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dados
	 */
	public void reset(){
		checkIssn = false;
		checkTitulo = false;
		
		issn = new String();
		titulo = new String();
		
		ano = getAnoAtual();
		
		area = new AreaAvaliacao();
		
		tipoExibicaoRelatorio = "html";
		
		classificacoes = new ArrayList<DadosRelatorioHistoricoClassificacao>(); 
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
	 * Realiza a consulta do histórico de classificação de veículos.
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String consultar() throws IOException{
		ListaMensagens lista = new ListaMensagens();
		
		String codigoIssn = null;
		String nomeTitulo = null;
		
		ValidatorUtil.validateRequired(ano, "Ano", lista);
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		
		if(checkIssn){
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", lista);
			codigoIssn = issn;
		}
		
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
			nomeTitulo = titulo;
		}
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		classificacoes = getDao(ClassificacaoVeiculoDao.class).relatorioHistoricoClassificacao(codigoIssn, nomeTitulo, area.getId(), ano, TipoProducao.BIBLIOGRAFICA);
		
		if(ValidatorUtil.isEmpty(classificacoes)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return redirect(RELATORIO);		
	}
	
	/**
	 * Responsável por montar o relatório em XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"ISSN", "Título", "Área de Avaliação", String.valueOf(ano), String.valueOf(ano-1), String.valueOf(ano-2), String.valueOf(ano-3), String.valueOf(ano-4)});
		
		for(DadosRelatorioHistoricoClassificacao dado : classificacoes){
			linhas.add(new String[]{
						dado.getIdentificadorVeiculo(),
						dado.getTituloVeiculo(),
						dado.getArea(),
						dado.getEstrato1(),
						dado.getEstrato2(),
						dado.getEstrato3(),
						dado.getEstrato4(),
						dado.getEstrato5()
					});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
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
	
	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<DadosRelatorioHistoricoClassificacao> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(
			List<DadosRelatorioHistoricoClassificacao> classificacoes) {
		this.classificacoes = classificacoes;
	}
	
}