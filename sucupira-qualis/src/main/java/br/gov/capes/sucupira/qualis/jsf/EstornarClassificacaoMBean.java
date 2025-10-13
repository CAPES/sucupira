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
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.ClassificacaoVeiculo;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.TipoSituacaoFaseEventoArea;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorClassificacaoVeiculo;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve o estorno das classificações de veículos.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class EstornarClassificacaoMBean extends SucupiraMBean<ClassificacaoVeiculo> implements VisualizaClassificacao{
	
	private final static String TRANSACAO = "qualis_estornarClassificacao_gerenciar";
	
	private final static String CONSULTA_AREAS = "/gestao_qualis/estornarClassificacao/consultaAreasEstornarClassificacao";
	
	private final static String FORM_ESTORNAR = "/gestao_qualis/estornarClassificacao/formEstornarClassificacao";
	
	@EJB
	private ProcessadorClassificacaoVeiculo processador;
	
	@Inject
	private VisualizaClassificacaoMBean visualizador;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação selecionar para o estorno da classificação dos veículos. */
	private AreaAvaliacao area;
	
	/** Indica o subtipo de produção selecionado para o estorno da classificação dos veículos. */
	private SubtipoProducao subtipoProducao;
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	/** Indica as área de avaliação encontradas na consulta de acordo com o evento de classificação. */
	private List<AreaAvaliacao> areas;
	
	private String justificativa;
	
	/**
	 * Construtor padrão.
	 */
	public EstornarClassificacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		subtipoProducao = new SubtipoProducao();
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		justificativa = new String();
		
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
		eventos = getDao(EventoClassificacaoDao.class).findAllEventosClassificacaoByTipoProducao(TipoProducao.BIBLIOGRAFICA);
		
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
	 * Visualiza os dados da classificação do veículo.
	 * 
	 * @param a
	 * @return
	 * @throws Exception 
	 */
	public String visualizar(AreaAvaliacao a) throws Exception{
		visualizador.reset();
		
		visualizador.setArea(a);
		visualizador.setEvento(evento);
		visualizador.setSubtipoProducao(subtipoProducao);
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
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(subtipoProducao, "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		area = a;
		
		visualizador.reset();
		
		visualizador.setArea(a);
		visualizador.setEvento(evento);
		visualizador.setSubtipoProducao(subtipoProducao);
		
		visualizador.visualizar();
		
		return redirect(FORM_ESTORNAR);
	}
	
	public String cadastrar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(subtipoProducao, "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		ValidatorUtil.validateRequired(justificativa, "Justificativa", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		processador.estornar(area, evento, justificativa);
		
		addMensagemInformacao("Estorno das classificações de veículos foi realizado com sucesso.");
		
		finalizarOperacao();
		
		return iniciar();
	}
	
	@Override
	public String voltar(){
		return redirect(CONSULTA_AREAS);
	}
	
	public boolean isExibirMensagem(){
		return ValidatorUtil.isEmpty(areas) && ValidatorUtil.isNotEmpty(subtipoProducao) && ValidatorUtil.isNotEmpty(evento);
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

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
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
	
}