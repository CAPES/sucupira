package br.gov.capes.sucupira.qualis.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.TipoSituacaoFaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar operações no que diz respeito ao Veiculo Publicado.
 * 
 * @author Alysson Lima
 *
 */

@Named("veiculoPublicacaoQualisMBean")
@SessionScoped
public class VeiculoPublicacaoQualisMBean extends SucupiraMBean<VeiculoPublicacao>{
	
	private static final String TRANSACAO = "qualis_consultaGeralPeriodicos";
	
	private static final String CONSULTA = "/gestao_qualis/veiculoPublicacaoQualis/listaConsultaGeralPeriodicos";
	
	@Inject
	private VeiculoPublicacaoQualisDao dao;
	
	/** Variáveis utilizadas nos filtros */
	private boolean checkIssn;
	private boolean checkTitulo;
	private boolean checkArea;
	private boolean checkEstrato;
	private boolean checkClassificacao;
	
	String issn = "";
	String titulo = "";
	Long estrato = null;
	long classificacao = 0;
	
	/** Variáveis utilizadas na consulta */
	private String issnConsulta;
	private String tituloConsulta;
	private long estratoConsulta;
	private long classificacaoConsulta;
	private EventoClassificacao evento;
	private AreaAvaliacao areaAvaliacao;
	private boolean todasAsAreas;
	
	private List<ClassificacaoVeiculo> classificacoes;	
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	private Long idDocumento;
	
	/**
	 * Inicializador padrão
	 */
	public VeiculoPublicacaoQualisMBean(){
		reset();
	}
	
	/**
	 * Inicializa/reseta as variáveis.
	 */
	public void reset(){
		obj = new VeiculoPublicacao();
		classificacoes = new ArrayList<ClassificacaoVeiculo>();
		
		checkIssn = false;
		checkTitulo = false;
		checkArea = false;
		checkEstrato = false;
		checkClassificacao = false;
		
		issnConsulta = "";
		tituloConsulta = "";
		estratoConsulta = 0;
		classificacaoConsulta = 0;
		areaAvaliacao = new AreaAvaliacao();
		evento = new EventoClassificacao();
		todasAsAreas = false;
		
		idDocumento = null;
		
		tipoExibicaoRelatorio = "html";
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(CONSULTA);		
	}
	
	/**
	 * Prepara o ambiente para a consulta de veículos publicados.
	 * 
	 * @return
	 */
	public String iniciarConsulta(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(CONSULTA);		
	}
	
	/**
	 * Responsável por realizar a consulta dos veículos publicados.
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws IOException 
	 */
	public String consultar() throws DAOException, IOException{
		ListaMensagens lista = new ListaMensagens();
		
		todasAsAreas = false;
		
		idDocumento = null;
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		if(!checkArea)
			todasAsAreas = true;
		else
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao, "Área de Avaliação", lista);
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issnConsulta, "ISSN", lista);
							
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(tituloConsulta, "Título", lista);
		
		if(checkEstrato)
			ValidatorUtil.validateRequiredFiltroBusca(estratoConsulta, "Estrato", lista);
		
		if(checkClassificacao)
			ValidatorUtil.validateRequiredFiltroBusca(classificacaoConsulta, "Classificação", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		setPaginacao(new PaginacaoListagem(1));
		
		setCamposConsulta();
		
		carregarDadosListagem();
				
		if(classificacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		else
			idDocumento = dao.findDocumentoByClassificacao(classificacoes);
		
		return redirect(CONSULTA);
	}
	
	/**
	 * Seta as variáveis para consultar dos veículos.
	 */
	private void setCamposConsulta() {
		issn = "";
		titulo = "";
		estrato = null;
		classificacao = 0;
		
		if(checkIssn)
			issn = issnConsulta;
		
		if(checkTitulo)
			titulo = tituloConsulta;
		
		if(checkEstrato)
			estrato = estratoConsulta;
		
		if(checkClassificacao)
			classificacao = classificacaoConsulta;
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		classificacoes = dao.findClassificacaoByEvento(issn, titulo, estrato, classificacao, evento.getId(), areaAvaliacao.getId(), getPaginacao(), todasAsAreas);
	}
	
	/**
	 * Responsável por montar o relatório em XLS
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException {
		List<String[]> linhas = new ArrayList<String[]>();
		
		setCamposConsulta();
		
		List<ClassificacaoVeiculo> classificacoes = dao.findClassificacaoByEvento(issn, titulo, estrato, classificacao, evento.getId(), areaAvaliacao.getId(), null, todasAsAreas);
		
		if(classificacoes.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return redirect(CONSULTA);
		}
		
		linhas.add(new String[]{"ISSN", "Título", "Área de Avaliação", "Estrato", "Classificação"});
		
		for(ClassificacaoVeiculo c : classificacoes){
			linhas.add(new String[]{
						c.getVeiculo().getIdentificador().getCodigo(),
						c.getVeiculo().getTitulo(),
						c.getFaseEvento().getArea().getNome(),
						c.getEstrato().getSigla(),
						c.getFaseEvento().getSituacao().getTipo().getNome()
					});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	public boolean isExisteDocumento(){
		return ValidatorUtil.isNotEmpty(idDocumento);
	}

	public List<SelectItem> getAllEstratos() throws DAOException{
		return toSelectItens(getGenericDao().findByField(Estrato.class, "subtipo.id", SubtipoProducao.ARTIGO_EM_PERIODICO, "sigla", "ASC"), "id", "sigla");
	}
	
	public Collection<SelectItem> getAllClassificacao() throws DAOException, ConfiguracaoAmbienteException{		
		return toSelectItens(getDao(TipoSituacaoFaseEventoAreaDao.class).findByIds(TipoSituacaoFaseEventoArea.getTiposComClassificacao()), "id", "nome");
	}
	
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findAllEventosClassificacaoByTipoProducao(TipoProducao.BIBLIOGRAFICA), "id", "nome");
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

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckEstrato() {
		return checkEstrato;
	}

	public void setCheckEstrato(boolean checkEstrato) {
		this.checkEstrato = checkEstrato;
	}

	public boolean isCheckClassificacao() {
		return checkClassificacao;
	}

	public void setCheckClassificacao(boolean checkClassificacao) {
		this.checkClassificacao = checkClassificacao;
	}
	
	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public String getIssnConsulta() {
		return issnConsulta;
	}

	public void setIssnConsulta(String issnConsulta) {
		this.issnConsulta = issnConsulta;
	}

	public String getTituloConsulta() {
		return tituloConsulta;
	}

	public void setTituloConsulta(String tituloConsulta) {
		this.tituloConsulta = tituloConsulta;
	}

	public long getEstratoConsulta() {
		return estratoConsulta;
	}

	public void setEstratoConsulta(long estratoConsulta) {
		this.estratoConsulta = estratoConsulta;
	}

	public long getClassificacaoConsulta() {
		return classificacaoConsulta;
	}

	public void setClassificacaoConsulta(long classificacaoConsulta) {
		this.classificacaoConsulta = classificacaoConsulta;
	}

	public List<ClassificacaoVeiculo> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(List<ClassificacaoVeiculo> classificacoes) {
		this.classificacoes = classificacoes;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public Long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(Long idDocumento) {
		this.idDocumento = idDocumento;
	}		
	
}
