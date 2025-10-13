package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.qualis.dao.AnoEventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.AnoEventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorEventoClassificacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve a manutenção dos eventos de classificação.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class EventoClassificacaoMBean extends SucupiraMBean<EventoClassificacao>{
	
	private final static String TRANSACAO = "qualis_manutencaoEvento_gerenciar";
	
	private final static String FORM = "/gestao_qualis/eventoClassificacao/formEventoClassificacao";
	
	private final static String LISTAGEM = "/gestao_qualis/eventoClassificacao/listaEventoClassificacao";
	
	private final static String VISUALIZAR = "/gestao_qualis/eventoClassificacao/viewEventoClassificacao";
	
	@EJB
	private ProcessadorEventoClassificacao processador;
	
	private EventoClassificacao evento;
	
	/** Indica as áreas de avaliação utilizadas no evento. */
	private List<AreaAvaliacao> areas;
	
	/** Armazena as áreas de avaliação que foram marcadas no cadastro/alteração do evento. */
	private Map<AreaAvaliacao, Boolean> checkedAreas;
	
	/** Indica o nome do evento de classificação utilizado na consulta. */
	private String nome;
	
	/** Indica o tipo de produção utilizado na consulta. */
	private TipoProducao tipoProducao;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private AreaAvaliacao area;
	
	/** Indica se a consulta é pelo nome do evento de classificação. */
	private boolean checkNome;
	
	/** Indica se a consulta é pelo tipo de produção do evento de classificação. */
	private boolean checkTipoProducao;
	
	/** Indica se a consulta é pela área de avaliação do evento de classificação. */
	private boolean checkArea;
	
	/** Indica os eventos de classificação encontrados na consulta. */
	private List<EventoClassificacao> eventos;
	
	private Integer ano;
	
	private List<AnoEventoClassificacao> anos;
	
	/**
	 * Construtor padrão.
	 */
	public EventoClassificacaoMBean(){
		reset();
		resetConsulta();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new EventoClassificacao();
		obj.inicializaDados();
		
		evento = new EventoClassificacao();
		evento.inicializaDados();
		
		checkedAreas = new HashMap<AreaAvaliacao, Boolean>();
		
		ano = 0;
		anos = new ArrayList<AnoEventoClassificacao>();
	}
	
	/**
	 * Inicializa os objetos da consulta.
	 */
	private void resetConsulta(){
		checkNome = false;
		checkTipoProducao = false;
		checkArea = false;
		
		tipoProducao = new TipoProducao();
		area = new AreaAvaliacao();
		nome = "";
		
		eventos = new ArrayList<EventoClassificacao>();
		
		areas = getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação e marcar todos os checks como false.
	 */
	private void iniciarAreas(){
		areas = getDao(AreaAvaliacaoDao.class).findAllAreasAvaliacao();
		for(AreaAvaliacao a : areas)
			checkedAreas.put(a, false);
		
		if(isAlterar()){
			Map<AreaAvaliacao, Boolean> mapasAreas = getDao(FaseEventoAreaDao.class).
				findAreasAssociadasClientela(obj.getId(), SucupiraUtil.getIdsObjetos(obj.getAreas()));
				
			for(AreaAvaliacao a : areas)
				a.setDisable(mapasAreas.containsKey(a));
		}
	}
	
	/**
	 * Responsável por redirecionar para o cadastro do evento de classificação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String preCadastrar() throws Exception{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		reset();
		iniciarAreas();
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por redirecionar para a página de alteração do evento de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar(EventoClassificacao evento) throws DAOException{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		reset();
		
		obj = getGenericDao().findByPrimaryKey(evento);
		obj.setFasesEventoArea(getDao(FaseEventoAreaDao.class).findByEvento(evento.getId()));
		obj.setAnosEvento(getDao(AnoEventoClassificacaoDao.class).findByEventoClassificacao(evento.getId()));
		
		iniciarAreas();
		
		for(AreaAvaliacao a : obj.getAreas())
			checkedAreas.put(a, true);
		
		anos = obj.getAnosEvento();
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String listar() throws DAOException{
		checkTransacao(TRANSACAO);
		reset();
		resetConsulta();
		return consultar();
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 */
	public String voltarListagem(){
		return redirect(LISTAGEM);
	}
	
	/**
	 * Associa um ano ao evento de classificação.
	 */
	public void adicionarAno(){
		erros = new ListaMensagens();
		
		AnoEventoClassificacao a = new AnoEventoClassificacao();
		a.setAno(ano);
		
		ValidatorUtil.validateRequired(ano, "Ano Base", erros);
		
		if(ano > CalendarUtil.getAnoAtual())
			erros.addErro("Ano Base: O campo deve ser menor ou igual a " + CalendarUtil.getAnoAtual() + ".");
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return;
		}
		
		if(!anos.contains(a)){
			anos.add(a);
			Collections.sort(anos);
			ano = 0;
		}else{
			erros.addErro("Ano Base já foi adicionado.");
			addMensagens(erros);
			return;
		}
	}
	
	/**
	 * Remove um ano do evento de classificação.
	 * 
	 * @param a
	 */
	public void removerAno(AnoEventoClassificacao a){
		anos.remove(a);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", erros);
		ValidatorUtil.validateRequired(obj.getDataInicial(), "Data Inicial", erros);
		ValidatorUtil.validateRequired(obj.getDataFinal(), "Data Final", erros);
		ValidatorUtil.validateRequired(obj.getTipoProducao(), "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(obj.getDescricao(), "Descrição", erros);
		
		if(ValidatorUtil.isNotEmpty(obj.getDataInicial()) && ValidatorUtil.isNotEmpty(obj.getDataFinal()) 
			&& !CalendarUtil.isOrdemTemporal(obj.getDataInicial(), obj.getDataFinal(), false))
			erros.addErro(MensagensArquitetura.DATA_FINAL_POSTERIOR_INICIAL, "Período");
		
		if(ValidatorUtil.isEmpty(anos))
			erros.addErro("É necessário adicionar pelo menos um Ano Base.");
		
		if(!checkedAreas.containsValue(Boolean.TRUE))
			erros.addErro("É necessário selecionar pelo menos uma Área de Avaliação.");
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar um evento de classificação.
	 * 
	 * @return
	 * @throws NegocioException
	 * @throws DAOException
	 */
	public String cadastrar() throws NegocioException, DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
			for(Entry<AreaAvaliacao, Boolean> a : checkedAreas.entrySet())
				if(a.getValue())
					areas.add(a.getKey());
			
			processador.cadastrar(obj, areas, anos);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Evento de Classificação");
			
			finalizarOperacao();
			
			resetConsulta();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por alterar um evento de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			List<AreaAvaliacao> areas = new ArrayList<AreaAvaliacao>();
			for(Entry<AreaAvaliacao, Boolean> a : checkedAreas.entrySet())
				if(a.getValue())
					areas.add(a.getKey());
			
			processador.alterar(obj, areas, anos);
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Evento de Classificação");
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por realizar a consulta dos eventos de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		erros = new ListaMensagens();

		if(checkNome)
			ValidatorUtil.validateRequiredFiltroBusca(nome, "Nome do Evento", erros);
					
		if(checkTipoProducao)
			ValidatorUtil.validateRequiredFiltroBusca(tipoProducao, "Tipo de Produção", erros);
		
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Avaliação", erros);
		
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return LISTAGEM;
		}
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(eventos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return redirect(LISTAGEM);
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		String nomeEvento = null;
		Long idTipoProducao = null;
		Long idArea = null;
		
		if(checkNome)
			nomeEvento = nome;
				
		if(checkTipoProducao)
			idTipoProducao = tipoProducao.getId();
		
		if(checkArea)
			idArea = area.getId();
		
		eventos = getDao(EventoClassificacaoDao.class).findGeral(nomeEvento, idTipoProducao, idArea, getPaginacao());
	}
	
	
	/**
	 * Responsável por visualizar um evento de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String visualizar(EventoClassificacao eventoView) throws DAOException{
		checkTransacao(TRANSACAO);
		
		evento = new EventoClassificacao();
		evento.inicializaDados();
		
		evento = getGenericDao().findByPrimaryKey(eventoView);
		evento.setFasesEventoArea(getDao(FaseEventoAreaDao.class).findByEvento(evento.getId()));
		evento.setAnosEvento(getDao(AnoEventoClassificacaoDao.class).findByEventoClassificacao(evento.getId()));
		
		return redirect(VISUALIZAR);
	}
	
	/**
	 * Responsável por remover um evento de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String remover(EventoClassificacao evento) throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			iniciarOperacao();
			
			processador.remover(evento);
			
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Evento de Classificação");
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por recuperar todos os calendários vigentes do qualis.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public Collection<SelectItem> getCalendarios() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(getDao(CalendarioEventoDao.class).getCalendariosQualis(), "id", "denominacao");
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

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public boolean isCheckNome() {
		return checkNome;
	}

	public void setCheckNome(boolean checkNome) {
		this.checkNome = checkNome;
	}

	public boolean isCheckTipoProducao() {
		return checkTipoProducao;
	}

	public void setCheckTipoProducao(boolean checkTipoProducao) {
		this.checkTipoProducao = checkTipoProducao;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public List<EventoClassificacao> getEventos() {
		return eventos;
	}

	public void setEventos(List<EventoClassificacao> eventos) {
		this.eventos = eventos;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public List<AnoEventoClassificacao> getAnos() {
		return anos;
	}

	public void setAnos(List<AnoEventoClassificacao> anos) {
		this.anos = anos;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}
	
}