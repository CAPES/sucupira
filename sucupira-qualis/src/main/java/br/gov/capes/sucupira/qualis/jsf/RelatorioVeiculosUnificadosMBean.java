package br.gov.capes.sucupira.qualis.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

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
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.UnificacaoVeiculosDao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável pelas consultas referentes ao relatório de veículos unificados.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class RelatorioVeiculosUnificadosMBean extends SucupiraMBean<VeiculoPublicacao>{
	
	private final static String TRANSACAO = "qualis_relatorioVeiculosUnificados";

	private static final String FORM = "/gestao_qualis/relatorios/veiculosUnificados/formVeiculosUnificados";
	
	private static final String RELATORIO = "/gestao_qualis/relatorios/veiculosUnificados/relatorioVeiculosUnificados";
	
	private boolean checkArea;
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
		
	private String issn;
	
	private String titulo;
	
	private EventoClassificacao evento;
	
	private AreaAvaliacao area;
	
	private Map<AreaAvaliacao, List<VeiculoPublicacao>> mapaVeiculos;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Construtor padrão. 
	 */
	public RelatorioVeiculosUnificadosMBean(){
		reset();
	}
	
	/**
	 * Inicializa os dados.
	 */
	public void reset(){
		checkArea = false;
		checkIssn = false;
		checkTitulo = false;
		
		issn = new String();
		titulo = new String();
		area = new AreaAvaliacao();
		evento = new EventoClassificacao();
		
		tipoExibicaoRelatorio = "html";
		
		mapaVeiculos = new HashMap<AreaAvaliacao, List<VeiculoPublicacao>>();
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
	 * Realiza a consulta dos veículos unificados.
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String consultar() throws IOException{
		ListaMensagens lista = new ListaMensagens();
		
		String codigoIssn = null;
		String nomeTitulo = null;
		Long idArea = null;
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		
		if(getUsuarioLogado().coordenadorArea()){
			ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
			idArea = area.getId();
		}else if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Avaliação", lista);
			idArea = area.getId();
		}
		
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
		
		mapaVeiculos = getDao(UnificacaoVeiculosDao.class).relatorioVeiculosUnificados(evento.getId(), idArea, codigoIssn, nomeTitulo);
		
		if(ValidatorUtil.isEmpty(mapaVeiculos)){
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
		
		linhas.add(new String[]{"ID_VEICULO", "ID_UNIFICACAO", "ISSN", "TÍTULO", "ID_AREA", "ÁREA DE AVALIAÇÃO"});
		
		for(Entry<AreaAvaliacao, List<VeiculoPublicacao>> entry : mapaVeiculos.entrySet()){
			AreaAvaliacao area = entry.getKey();
			
			for(VeiculoPublicacao v : entry.getValue()){
				linhas.add(new String[]{
						String.valueOf(v.getId()),
						" - ",
						v.getIdentificador().getCodigo(),
						v.getTitulo(),
						String.valueOf(area.getId()),
						area.getNome()
					});
				
				for(VeiculoPublicacao veiculoUnificado : v.getVeiculosUnificados()){
					linhas.add(new String[]{
							String.valueOf(veiculoUnificado.getId()),
							String.valueOf(veiculoUnificado.getIdVeiculoUnificado()),
							veiculoUnificado.getIdentificador().getCodigo(),
							veiculoUnificado.getTitulo(),
							String.valueOf(area.getId()),
							area.getNome()
						});
				}
			}
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação ativos.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public Collection<SelectItem> getEventosClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findAllEventosClassificacaoByTipoProducao(TipoProducao.BIBLIOGRAFICA), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		if(getUsuarioLogado().coordenadorArea())
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		else
			return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	public boolean isObrigatorio() {
		return getUsuarioLogado().coordenadorArea();
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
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

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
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

	public Map<AreaAvaliacao, List<VeiculoPublicacao>> getMapaVeiculos() {
		return mapaVeiculos;
	}

	public void setMapaVeiculos(Map<AreaAvaliacao, List<VeiculoPublicacao>> mapaVeiculos) {
		this.mapaVeiculos = mapaVeiculos;
	}
	
}