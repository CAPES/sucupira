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
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.ProducaoArtistica;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.ProducaoIntelectualQualisDao;
import br.gov.capes.sucupira.qualis.dao.TipoSituacaoFaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar operações no que diz respeito à produções. 
 * 
 * @author Alysson Lima
 *
 */

@Named("producaoIntelectualQualisMBean")
@SessionScoped
public class ProducaoIntelectualQualisMBean extends SucupiraMBean<ProducaoArtistica>{

	private static final String TRANSACAO = "";
	
	private static final String CONSULTA = "/gestao_qualis/producaoIntelectualQualisArtistico/listaConsultaGeralProducao";
	
	@Inject
	private ProducaoIntelectualQualisDao dao;
	
	private EventoClassificacao evento;
	private AreaAvaliacao area;
	
	private int ano;
	
	private String titulo;
	
	private Estrato estrato;
	
	private long classificacao;
	
	private boolean checkAno;
	
	private boolean checkTitulo;
	private boolean checkEstrato;
	private boolean checkClassificacao;
		
	List<ClassificacaoProducao> classificacoes;
	
	/** Indica o tipo de Relatório que será gerado (HTML, PDF, XLS) */
	private String tipoExibicaoRelatorio;
	
	/**
	 * Construtor padrão.
	 */
	public ProducaoIntelectualQualisMBean(){
		reset();
	}
	
	/**
	 * Responsável por inicializar os objetos.
	 */
	public void reset(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		ano = CalendarUtil.getAnoAtual();
		titulo = "";
		estrato = new Estrato();
		classificacao = 0;
		
		checkAno = false;
		checkTitulo = false;
		checkEstrato = false;
		checkClassificacao = false;
				
		classificacoes =  new ArrayList<ClassificacaoProducao>();
		
		tipoExibicaoRelatorio = "html";
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(CONSULTA);
	}
	
	/**
	 * Responsável por preparar o ambiente para consulta de produções.
	 * 
	 * @return
	 */
	public String iniciarConsulta(){
		//checkTransacao(TRANSACAO);
		reset();		
		return redirect(CONSULTA);
	}
	
	/**
	 * Responsável por recuperar as produções.
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException 
	 */
	public String consultar() throws IOException, DAOException{
		//checkTransacao(TRANSACAO);
		
		if(!validate())			
			return null;
		
		if(checkEstrato)
			estrato = dao.findByPrimaryKey(estrato);
		
		if(tipoExibicaoRelatorio.equals("xls"))
			return gerarXLS();
		
		getPaginacao().setPaginaAtual(1);
		
		carregarDadosListagem();
				
		if(classificacoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(CONSULTA);
	}
	
	public void carregarDadosListagem(){
		Integer anoProducao = null;
		String tituloConsulta = "";
		String estratoConsulta = "";
		Long classificacaoConsulta = 0L;
		
		if(checkAno)
			anoProducao = ano;
		
		if(checkTitulo)
			tituloConsulta = titulo;
		
		if(checkEstrato){			
			estratoConsulta = estrato.getSigla();
		}
		
		if(checkClassificacao)
			classificacaoConsulta = classificacao;
		
		classificacoes = dao.findConsultaGeralProducoes(evento.getId(), area.getId(), anoProducao, tituloConsulta, estratoConsulta, classificacaoConsulta , getPaginacao());
	}
	
	/**
	 * Responsável por gerar a visualização dos dados das produções em XLS.
	 * 
	 * @return
	 * @throws IOException
	 */
	private String gerarXLS() throws IOException{
		List<String[]> linhas = new ArrayList<String[]>();
		Integer anoProducao = null;
		String tituloConsulta = "";
		String estratoConsulta = "";
		Long classificacaoConsulta = 0L;
		
		if(checkAno)
			anoProducao = ano;
		
		if(checkTitulo)
			tituloConsulta = titulo;
		
		if(checkEstrato)
			estratoConsulta = estrato.getSigla();
		
		if(checkClassificacao)
			classificacaoConsulta = classificacao;
		
		classificacoes = dao.findConsultaGeralProducoes(evento.getId(), area.getId(), anoProducao, tituloConsulta, estratoConsulta, classificacaoConsulta , null);
		
		if(classificacoes.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return redirect(CONSULTA);
		}
		
		linhas.add(new String[]{"Título", "Área de Avaliação", "Estrato", "Classificação"});
		
		for(ClassificacaoProducao c : classificacoes){
			linhas.add(new String[]{
						c.getProducao().getNome(),
						c.getFaseEvento().getArea().getNome(),
						c.getEstrato().getSigla(),
						c.getFaseEvento().getSituacao().getTipo().getNome()
					});
		}
		
		return SucupiraUtil.gerarXLS(linhas, getCurrentResponse(), getFacesContext());
	}
	
	/**
	 * Responsável por validar os filtros da consulta.
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		
		if(checkAno)
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano da Produção", lista);
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		
		if(checkEstrato)
			ValidatorUtil.validateRequiredFiltroBusca(estrato, "Estrato", lista);
		
		if(checkClassificacao)
			ValidatorUtil.validateRequiredFiltroBusca(classificacao, "Classificação", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public List<SelectItem> getAllEstratos() throws DAOException{
		return toSelectItens(dao.findAllSiglaEstrato() , "id", "sigla");
	}
	
	public Collection<SelectItem> getAllClassificacao() throws DAOException, ConfiguracaoAmbienteException{		
		return toSelectItens(getDao(TipoSituacaoFaseEventoAreaDao.class).findByIds(TipoSituacaoFaseEventoArea.getTiposComClassificacao()), "id", "nome");
	}
	
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findAllEventosClassificacaoByTipoProducao(TipoProducao.ARTISTICA), "id", "nome");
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

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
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

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getTipoExibicaoRelatorio() {
		return tipoExibicaoRelatorio;
	}

	public void setTipoExibicaoRelatorio(String tipoExibicaoRelatorio) {
		this.tipoExibicaoRelatorio = tipoExibicaoRelatorio;
	}

	public Estrato getEstrato() {
		return estrato;
	}

	public void setEstrato(Estrato estrato) {
		this.estrato = estrato;
	}

	public long getClassificacao() {
		return classificacao;
	}

	public void setClassificacao(long classificacao) {
		this.classificacao = classificacao;
	}

	public List<ClassificacaoProducao> getClassificacoes() {
		return classificacoes;
	}

	public void setClassificacoes(List<ClassificacaoProducao> classificacoes) {
		this.classificacoes = classificacoes;
	}
	
}
