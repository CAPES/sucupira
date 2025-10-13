package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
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
 * Responsável por realizar as operações que envolve a publicação das classificações de produções.
 *
 * @author Igor Linnik
 *
 */
@Named
@SessionScoped
public class PublicarClassificacaoProducaoMBean extends SucupiraMBean<ClassificacaoProducao> implements VisualizaClassificacaoProducao{
	
	private final static String TRANSACAO = "qualis_publicarClassificacao_gerenciar";
	
	private final static String FORM_PUBLICAR = "/gestao_qualis/publicarClassificacao/producao/formPublicarClassificacao";
		
	@EJB
	private ProcessadorClassificacaoProducao processador;
	
	@Inject
	private VisualizaClassificacaoProducaoMBean visualizador;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;	
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	/** Indica as área de avaliação encontradas na consulta de acordo com o evento de classificação. */
	private List<AreaAvaliacao> areas;
	
	private Map<AreaAvaliacao, Boolean> checkedAreas;
	
	private TipoProducao tipoProducao;
	
	/**
	 * Construtor padrão.
	 */
	public PublicarClassificacaoProducaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		tipoProducao = new TipoProducao();
		evento = new EventoClassificacao();		
		areas = new ArrayList<AreaAvaliacao>();
		checkedAreas = new HashMap<AreaAvaliacao, Boolean>();
	}
	
	/**
	 * Responsável por redirecionar para a página de publicação de classificação de veículos.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);		
		
		iniciarOperacao();				
		reset();
		
		tipoProducao  = new TipoProducao(TipoProducao.ARTISTICA);
		eventos = getDao(EventoClassificacaoDao.class).findAllEventosClassificacaoByTipoProducao(TipoProducao.ARTISTICA);
		
		visualizador.setVisualizador(this);
		
		return redirect(FORM_PUBLICAR);
	}
	
	/**
	 * Responsável por consultar as áreas de avaliação de um evento de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarAreas() throws DAOException{
		if(ValidatorUtil.isEmpty(evento))
			areas = new ArrayList<AreaAvaliacao>();
		else {
			evento = getGenericDao().findByPrimaryKey(evento);
			areas = getDao(FaseEventoAreaDao.class).findAreasByEventoSituacao(evento.getId(), getSituacoes());
		}
		
		checkedAreas = new HashMap<AreaAvaliacao, Boolean>();
		
		for(AreaAvaliacao a : areas)
			checkedAreas.put(a, false);
		
		return redirect(FORM_PUBLICAR);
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
		visualizador.setTipoProducao(tipoProducao);
		visualizador.setEvento(evento);		
		visualizador.setSitucoes(getSituacoes());
		
		return visualizador.visualizar();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		
		if(!checkedAreas.containsValue(true))
			lista.addErro("É necessário selecionar pelo menos uma área de avaliação.");
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por publicar as classificações de veículos para um evento e áreas de avaliação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		Collection<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
		for(Entry<AreaAvaliacao, Boolean> a : checkedAreas.entrySet())
			if(a.getValue())
				areas.add(a.getKey());
		
		processador.publicar(areas, evento);
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Publicação");
		addMensagemAviso("Os arquivos de publicação de resultado estão sendo gerados. A conclusão ou qualquer anormalidade será informada por e-mail.");
		
		finalizarOperacao();
		
		return iniciar();
	}
	
	@Override
	public String voltar(){
		return redirect(FORM_PUBLICAR);
	}
	
	public boolean isExibirMensagem(){
		return ValidatorUtil.isEmpty(areas) && ValidatorUtil.isNotEmpty(evento);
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
	

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public Map<AreaAvaliacao, Boolean> getCheckedAreas() {
		return checkedAreas;
	}

	public void setCheckedAreas(Map<AreaAvaliacao, Boolean> checkedAreas) {
		this.checkedAreas = checkedAreas;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}
	
	
	
}