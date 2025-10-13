package br.gov.capes.sucupira.qualis.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.ColetaDao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável pelas consultas referentes ao veículos no coleta.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class VeiculosColetaMBean extends SucupiraMBean<VeiculoPublicacao>{
	
	private final static String TRANSACAO = "qualis_consultaVeiculosColeta";

	private static final String FORM = "/gestao_qualis/relatorios/veiculosColeta/formVeiculosColeta";
	
	private boolean checkTitulo;
	
	private boolean checkIssn;
	
	private String titulo;
	
	private String issn;
	
	private int ano;
	
	private AreaAvaliacao area;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	private List<VeiculoPublicacao> veiculos;
	
	/**
	 * Construtor padrão. 
	 */
	public VeiculosColetaMBean() {
		reset();
	}
	
	/**
	 * Inicializa os dados
	 */
	public void reset(){
		checkTitulo = false;
		checkIssn = false;
		
		titulo = new String();
		issn = new String();
		
		ano = getAnoAtual();
		
		area = new AreaAvaliacao();
		
		tipoExibicaoRelatorio = "html";
		
		veiculos = new ArrayList<VeiculoPublicacao>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(FORM);
	}
	
	/**
	 * Responsável por redirecionar para a página do relatório.
	 * 
	 * @return
	 */
	public String iniciar(){
//		checkTransacao(TRANSACAO);
		reset();	
		return redirect(FORM);
	}
	
	/**
	 * Realiza a consulta dos veículos do coleta.
	 * 
	 * @return
	 */
	public String consultar() throws IOException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(ano, "Ano", lista);
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", lista);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(veiculos)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return redirect(FORM);		
	}
	
	@Override
	public void carregarDadosListagem(){
		String codigoIssn = null;
		String nomeTitulo = null;
		
		if(checkIssn)
			codigoIssn = issn;
		
		if(checkTitulo)
			nomeTitulo = titulo;
		
		veiculos = getDao(ColetaDao.class).findVeiculosColetaByAreaAno(ano, area.getId(), codigoIssn, nomeTitulo, TipoProducao.BIBLIOGRAFICA, getPaginacao());
	}
	
	/**
	 * Responsável por montar o relatório em XLS.
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		String codigoIssn = null;
		String nomeTitulo = null;
		
		if(checkIssn)
			codigoIssn = issn;
		
		if(checkTitulo)
			nomeTitulo = titulo;
		
		List<VeiculoPublicacao> veiculos = getDao(ColetaDao.class).findVeiculosColetaByAreaAno(ano, area.getId(), codigoIssn, nomeTitulo, TipoProducao.BIBLIOGRAFICA, null);
		
		linhas.add(new String[]{"ISSN", "Título"});
		
		for(VeiculoPublicacao v : veiculos){
			linhas.add(new String[]{
						v.getIdentificador().getCodigo(),
						v.getTitulo()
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

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckIssn() {
		return checkIssn;
	}

	public void setCheckIssn(boolean checkIssn) {
		this.checkIssn = checkIssn;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getIssn() {
		return issn;
	}

	public void setIssn(String issn) {
		this.issn = issn;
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

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public List<VeiculoPublicacao> getVeiculos() {
		return veiculos;
	}

	public void setVeiculos(List<VeiculoPublicacao> veiculos) {
		this.veiculos = veiculos;
	}
	
}