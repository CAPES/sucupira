package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.PostConstruct;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.qualis.dao.ArquivoPublicoQualisDao;
import br.gov.capes.sucupira.qualis.dao.ClassificacaoVeiculoDao;
import br.gov.capes.sucupira.qualis.dao.DocumentoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.TipoSituacaoFaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.ArquivoPublicoQualis;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.Estrato;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

/**
 * Responsável pela consulta pública de períodicos do Qualis
 * 
 * @author Thalisson Muriel
 *
 */
@Named("veiculoPublicacaoQualisPublicoMBean")
@ViewScoped
public class VeiculoPublicacaoQualisPublicoMBean extends BaseConsultaPublicaMBean<VeiculoPublicacao> implements BaseConsultaPublica{
	
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@Inject
	protected FiltroConsultaQualisMBean filtroConsulta;

	private static final String LISTA = "/public/consultas/coleta/veiculoPublicacaoQualis/listaConsultaGeralPeriodicos";
	
	/** Variáveis utilizadas nos filtros */
	private boolean checkIssn;
	private boolean checkTitulo;
	private boolean checkArea;
	private boolean checkEstrato;
	
	/** Variáveis utilizadas na consulta */
	private String issnConsulta;
	private String tituloConsulta;
	private long estratoConsulta;
	private long classificacaoConsulta;
	private EventoClassificacao evento;
	private AreaAvaliacao areaAvaliacao;
	
	String issn;
	String titulo;
	Long estrato;
	List<AreaAvaliacao> areasConsulta;
	
	private List<AreaAvaliacao> areas;
	
	private List<ClassificacaoVeiculo> classificacoes;
	
	private List<ArquivoPublicoQualis> arquivos;
	
	private Map<Long, Long> criteriosAvaliacao;
	
	private boolean existeAreaMae ;
	
	

	/**
	 * Construtor padrão
	 */
	public VeiculoPublicacaoQualisPublicoMBean() {
		existeAreaMae = false;
		reset();
	}
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		return redirect(LISTA);
	}

	@Override
	public void reset() {



		checkIssn = false;
		checkTitulo = false;
		checkArea = false;
		checkEstrato = false;
		
		issnConsulta = "";
		tituloConsulta = "";
		estratoConsulta = 0;
		classificacaoConsulta = 0;
		areaAvaliacao = new AreaAvaliacao();
		evento = new EventoClassificacao();
		
		areas = new ArrayList<AreaAvaliacao>();
		
		classificacoes = new ArrayList<ClassificacaoVeiculo>();
		arquivos = new ArrayList<ArquivoPublicoQualis>();
		
		criteriosAvaliacao = new HashMap<Long, Long>();
		
		issn = null;
		titulo = null;
		estrato = null;
		areasConsulta = new ArrayList<AreaAvaliacao>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}
	
	@PostConstruct
	public void recuperaFiltro() throws Exception {
		evento = filtroConsulta.recuperaEvento();
		tituloConsulta = filtroConsulta.recuperaTitulo();
		if(ValidatorUtil.isNotEmpty(tituloConsulta)){
			issnConsulta = filtroConsulta.recuperaIssn();
			checkTitulo = true;
			checkIssn = true;
		}
		
		if(ValidatorUtil.isNotEmpty(evento) && ValidatorUtil.isNotEmpty(tituloConsulta) && ValidatorUtil.isNotEmpty(issnConsulta))
			consultar();
	}

	@Override
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
				
		ValidatorUtil.validateRequiredFiltroBusca(evento, "Evento de Classificação", lista);
		
		if(checkArea){
			if(ValidatorUtil.isEmpty(areas) && ValidatorUtil.isEmpty(areaAvaliacao))
				lista.addErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
		}
		
		if(checkIssn)
			ValidatorUtil.validateRequiredFiltroBusca(issnConsulta, "ISSN", lista);
							
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(tituloConsulta, "Título", lista);
		
		if(checkEstrato)
			ValidatorUtil.validateRequiredFiltroBusca(estratoConsulta, "Classificação", lista);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}

	@Override
	public String consultar() throws Exception {
		issn = null;
		titulo = null;
		estrato = null;
		areasConsulta = new ArrayList<AreaAvaliacao>();
		
		if(!validate())
			return null;
		
		if(checkArea){
			if(ValidatorUtil.isNotEmpty(areas))
				areasConsulta.addAll(areas);
			else if(ValidatorUtil.isNotEmpty(areaAvaliacao))
				areasConsulta.add(areaAvaliacao);
		}
		
		if(checkIssn)
			issn = issnConsulta;
		
		if(checkTitulo)
			titulo = tituloConsulta;
		
		if(checkEstrato)
			estrato = estratoConsulta;
		
		if(checkIssn || checkTitulo || checkEstrato){
			
			setPaginacao(new PaginacaoListagem(1));
			
			arquivos = new ArrayList<ArquivoPublicoQualis>();
			criteriosAvaliacao = new HashMap<Long, Long>();
			
			carregarDadosListagem();
		
			if(classificacoes.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
		}else {
			classificacoes = new ArrayList<ClassificacaoVeiculo>();
			
			arquivos = getDao(ArquivoPublicoQualisDao.class).findByEventoAreas(evento.getId(), areasConsulta);
			
			if(ValidatorUtil.isNotEmpty(areasConsulta))
				criteriosAvaliacao = getDao(DocumentoClassificacaoDao.class).findCriteriosAvaliacaoByEventoAreas(evento.getId(), SucupiraUtil.getIdsObjetos(areasConsulta));
			
			if(arquivos.isEmpty()){
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				return null;
			}
			
			for(ArquivoPublicoQualis a : arquivos)
				a.setDocumento(arquivoMBean.getArquivo(a.getIdDocumento()));
		}
		
		
		
		return LISTA;
	}
	
	public void carregarDadosListagem() {
		classificacoes = getDao(ClassificacaoVeiculoDao.class).findGeralPublico(issn, titulo, estrato, evento.getId(), areasConsulta, getPaginacao());
		 for (ClassificacaoVeiculo classificacao : classificacoes) {
		        if (classificacao.getAreaMae() == null) {
		           
		           existeAreaMae = false;
		        }else {
		        	 existeAreaMae = true;
		        }
		    }
	}
	
	public void adicionarArea(AjaxBehaviorEvent a) throws DAOException{
		if(ValidatorUtil.isNotEmpty(areaAvaliacao) && !areas.contains(areaAvaliacao)){
			areas.add(getGenericDao().findByPrimaryKey(areaAvaliacao));
			Collections.sort(areas);
			areaAvaliacao = new AreaAvaliacao();
		}else{
			addMensagemErroAjax("Esta área de avaliação já foi adicionada.", a.getComponent().getClientId());
		}
	}
	
	public void removerArea(AreaAvaliacao a){
		if(ValidatorUtil.isNotEmpty(areas))
			areas.remove(a);
	}
	
	@Override
	public String visualizar() throws Exception {
		return null;
	}
	
	@Override
	public String cancelar(){
		finalizarOperacao();
		return INDEX;
	}
	
	public void recuperaArquivo(long idArea) throws Exception{
		if(ValidatorUtil.isNotEmpty(criteriosAvaliacao))
			getMBean(ArquivoMBean.class).recuperaArquivo(criteriosAvaliacao.get(idArea));
	}
	
	public List<SelectItem> getAllEstratos() throws DAOException{
		return toSelectItens(getGenericDao().findByField(Estrato.class, "subtipo.id", SubtipoProducao.ARTIGO_EM_PERIODICO, "sigla", "ASC"), "id", "sigla");
	}
	
	/**
	 * Método criado para retornar todos os estratos exceto o A3 e A4 que foram adicionados depois.
	 * Este método foi criado para uso temporário para não serem exibidos os estratos A3 e A4 na consulta do portal público.
	 * Quando for pra exibir todos os estratos, este método pode ser removido e substituido pelo getAllEstratos()
	 * @return
	 * @throws DAOException
	 */
	public List<SelectItem> getOldEstratos() throws DAOException{
		
		List<Estrato> allEstratos = getGenericDao().findByField(Estrato.class, "subtipo.id", SubtipoProducao.ARTIGO_EM_PERIODICO, "sigla", "ASC");
		List<SelectItem> oldEstratos = new ArrayList<>();
		
		for (Estrato e : allEstratos){
			if (!e.getSigla().equals("A3") && !e.getSigla().equals("A4"))
			oldEstratos.add(new SelectItem(e.getId(), e.getSigla()));
		}
		
		return oldEstratos;
	}
	
	public Collection<SelectItem> getAllClassificacao() throws DAOException{		
		return toSelectItens(getDao(TipoSituacaoFaseEventoAreaDao.class).findByIds(TipoSituacaoFaseEventoArea.getTiposComClassificacao()), "id", "nome");
	}
	
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosPublicoPeriodico(), "id", "nome");
	}
	
	public boolean isVisualizarResultado(){
		return ValidatorUtil.isNotEmpty(classificacoes) || ValidatorUtil.isNotEmpty(arquivos);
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

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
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

	public Long getEstrato() {
		return estrato;
	}

	public void setEstrato(Long estrato) {
		this.estrato = estrato;
	}

	public List<AreaAvaliacao> getAreasConsulta() {
		return areasConsulta;
	}

	public void setAreasConsulta(List<AreaAvaliacao> areasConsulta) {
		this.areasConsulta = areasConsulta;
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

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public List<ArquivoPublicoQualis> getArquivos() {
		return arquivos;
	}

	public void setArquivos(List<ArquivoPublicoQualis> arquivos) {
		this.arquivos = arquivos;
	}

	public Map<Long, Long> getCriteriosAvaliacao() {
		return criteriosAvaliacao;
	}

	public void setCriteriosAvaliacao(Map<Long, Long> criteriosAvaliacao) {
		this.criteriosAvaliacao = criteriosAvaliacao;
	}
	
	public boolean isExisteAreaMae() {
		return existeAreaMae;
	}

	public void setExisteAreaMae(boolean existeAreaMae) {
		this.existeAreaMae = existeAreaMae;
	}
}