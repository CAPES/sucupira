package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoProducao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorClassificacaoProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve o estorno das classificações de produções.
 *
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class EstornarClassificacaoProducaoMBean extends SucupiraMBean<ClassificacaoProducao> implements VisualizaClassificacaoProducao{
	
	private final static String TRANSACAO = "qualis_estornarClassificacao_gerenciar";
	
	private final static String CONSULTA_AREAS = "/gestao_qualis/estornarClassificacao/producao/consultaAreasEstornarClassificacao";
	
	private final static String FORM_ESTORNAR = "/gestao_qualis/estornarClassificacao/producao/formEstornarClassificacao";
	
	@EJB
	private ProcessadorClassificacaoProducao processador;
	
	@Inject
	private VisualizaClassificacaoProducaoMBean visualizador;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação selecionar para o estorno da classificação dos veículos. */
	private AreaAvaliacao area;
	
	/** Indica o subtipo de produção selecionado para o estorno da classificação dos veículos. */
	private TipoProducao tipoProducao;
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	/** Indica as área de avaliação encontradas na consulta de acordo com o evento de classificação. */
	private List<AreaAvaliacao> areas;
	
	private String justificativa;
	
	/**
	 * Construtor padrão.
	 */
	public EstornarClassificacaoProducaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		tipoProducao = new TipoProducao();
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		
		areas = new ArrayList<AreaAvaliacao>();
	}
	
	/**
	 * Responsável por redirecionar para a página de estorno de classificação de veículos.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		tipoProducao  = new TipoProducao(TipoProducao.ARTISTICA);
		eventos = getDao(EventoClassificacaoDao.class).findAllEventosClassificacaoByTipoProducao(TipoProducao.ARTISTICA);
		
		visualizador.setVisualizador(this);
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Responsável por consultar as áreas de avaliação de um evento de classificação.
	 * 
	 * @return
	 */
	public String consultarAreas(){
		if(ValidatorUtil.isEmpty(evento))
			areas = new ArrayList<AreaAvaliacao>();
		else
			areas = getDao(FaseEventoAreaDao.class).findAreasByEventoSituacao(evento.getId(), getSituacoes());
		
		return redirect(CONSULTA_AREAS);
	}
	
	/**
	 * Visualiza os dados da classificação das produções.
	 * 
	 * @param a
	 * @return
	 * @throws Exception 
	 */
	public String visualizar(AreaAvaliacao a) throws Exception{
		visualizador.reset();
		
		visualizador.setArea(a);
		visualizador.setEvento(evento);
		visualizador.setTipoProducao(tipoProducao);
		visualizador.setSitucoes(getSituacoes());
		
		return visualizador.visualizar();
	}
	
	/**
	 * Seleciona uma área de avaliação para a classificação do veículo.
	 * 
	 * @param a
	 * @return
	 * @throws Exception 
	 */
	public String selecionarArea(AreaAvaliacao a) throws Exception{
		iniciarOperacao();
		
		area = a;
		
		visualizador.reset();
		
		visualizador.setArea(a);
		visualizador.setEvento(evento);
		visualizador.setTipoProducao(tipoProducao);
		visualizador.visualizar();
		
		return redirect(FORM_ESTORNAR);
	}
	
	public String cadastrar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		erros = new ListaMensagens();
		
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		ValidatorUtil.validateRequired(justificativa, "Justificativa", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		processador.estornar(area, evento, justificativa);
		
		addMensagemInformacao("Estorno das classificações de produções foi realizado com sucesso.");
		
		finalizarOperacao();
		
		return iniciar();
	}
	
	@Override
	public String voltar(){
		return redirect(CONSULTA_AREAS);
	}
	
	public boolean isExibirMensagem(){
		return ValidatorUtil.isEmpty(areas)  && ValidatorUtil.isNotEmpty(evento);
	}
	
	private Collection<Long> getSituacoes(){
		Collection<Long> situcoes = new ArrayList<Long>();
		situcoes.add(TipoSituacaoFaseEventoArea.CHANCELADO);
		return situcoes;
	}
	
	/**
	 * Recupera os eventos de classificação que o consultor está envolvido.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public Collection<SelectItem> getEventosClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(eventos, "id", "nome");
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

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
	
	public int getTamanhoJustificativa(){
		return justificativa.replaceAll("\r", "").length();
	}
	
}