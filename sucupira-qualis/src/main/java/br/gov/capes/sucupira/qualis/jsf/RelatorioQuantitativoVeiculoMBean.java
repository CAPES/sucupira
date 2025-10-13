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
import br.gov.capes.sucupira.qualis.dao.RelatoriosVeiculoPublicacaoDao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupira.qualis.relatorio.DadosQuantitativoVeiculoProducoes;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável pelas consultas referentes ao relatório do quantitativo de produções por veículos.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class RelatorioQuantitativoVeiculoMBean extends SucupiraMBean<VeiculoPublicacao>{
	
	private final static String TRANSACAO = "qualis_relatorioHistoricoClassificacao";
	
	private static final String FORM = "/gestao_qualis/relatorios/quantitativoVeiculosProducoes/formRelatorioQtdVeiculosProducoes";
	
	private static final String RELATORIO = "/gestao_qualis/relatorios/quantitativoVeiculosProducoes/relatorioQtdVeiculosProducoes";
	
	private int ano;
	
	private AreaAvaliacao area;
	
	private List<DadosQuantitativoVeiculoProducoes> dadosRelatorio;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS). */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Construtor padrão. 
	 */
	public RelatorioQuantitativoVeiculoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dados.
	 */
	public void reset(){
		ano = getAnoAtual();
		
		area = new AreaAvaliacao();
		
		tipoExibicaoRelatorio = "html";
		
		dadosRelatorio = new ArrayList<DadosQuantitativoVeiculoProducoes>();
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
	 * @throws DAOException 
	 */
	public String consultar() throws IOException, DAOException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(ano, "Ano", lista);
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		area = getGenericDao().findByPrimaryKey(area);
		
		dadosRelatorio = getDao(RelatoriosVeiculoPublicacaoDao.class).findVeiculosQuantitativoProducoes(area.getId(), ano);
		
		if(ValidatorUtil.isEmpty(dadosRelatorio)){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		return redirect(RELATORIO);
	}
	
	/**
	 * Responsável por montar o relatório em XLS.
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		linhas.add(new String[]{"ISSN", "Título", "Classificação", "Produções Associadas", "JCR", "SJR"});
		
		for(DadosQuantitativoVeiculoProducoes dado : dadosRelatorio){
			linhas.add(new String[]{
						dado.getIssn(),
						dado.getVeiculo(),
						dado.getClassificacao(),
						dado.getQtdProducoes().toString(),
						dado.getJcr(),
						dado.getSjr()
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

	public List<DadosQuantitativoVeiculoProducoes> getDadosRelatorio() {
		return dadosRelatorio;
	}

	public void setDadosRelatorio(
			List<DadosQuantitativoVeiculoProducoes> dadosRelatorio) {
		this.dadosRelatorio = dadosRelatorio;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}
	
}