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
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddProducao;
import br.gov.capes.sucupira.qualis.dao.AcessoProducaoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.ProducaoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.AcessoProducao;
import br.gov.capes.sucupira.qualis.dominio.AnoEventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.dominio.MovimentoAcessoProducao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorAcessoClassificacoesProducoes;

/**
 * Responsável por liberar o acesso aos coordenadores de área dos relatórios com a lista de produções a serem classificados.
 * @author Rafael Amorim
 *
 */

@Named
@SessionScoped
public class AcessoProducaoMBean  extends AbstractRelatorioClassificacao {

	private final static String TRANSACAO = "qualis_liberarAcessoCoordenadorArea_gerenciar";
	
	private final static String FORM = "/gestao_qualis/acessoCoordenador/artistico/formAcessoCoordenador";
	
	private final static String FORM_ARTISTICO = "/gestao_qualis/acessoCoordenador/artistico/listaProducoes";
	
	@EJB
	private ProcessadorAcessoClassificacoesProducoes processador;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private AreaAvaliacao area;
	
	private List<AddProducao> producoes;
	
	private Map<AddProducao, Boolean> checkedProducoes;
	
	private Map<AddProducao, Boolean> checkedProducoesAux;
	
	private List<FaseEventoArea> fases;
	
	private FaseEventoArea faseSelecionada;
	
	/** Indica as Ã¡rea de avaliaÃ§Ã£o encontradas na consulta de acordo com o evento de classificaÃ§Ã£o. */
	private List<AreaAvaliacao> areas;
	
	private List<AcessoProducao> acessosExistentes;
	
	private Integer ano;
	
	private String titulo;
	
	private SubtipoProducao subtipoProducao;
	
	private String nomeAreaRelatorio;
	
	private String nomeArea;
	
	private String nomeEvento;
	
	private boolean checkTitulo;
	
	private boolean checkProducao;
	
	private boolean checkAno;
	
	private boolean marcarTodos;
	
	/**
	 * Responsável por realizar as consultas das áreas de avaliação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarAreas() throws DAOException{
		erros = new ListaMensagens();

		producoes = new ArrayList<AddProducao>();
		checkedProducoes = new HashMap<AddProducao, Boolean>();
		acessosExistentes = new ArrayList<AcessoProducao>();
		fases = new ArrayList<FaseEventoArea>();
		
		if(ValidatorUtil.isEmpty(evento) || ValidatorUtil.isEmpty(area))
			return redirect(FORM);
		
		fases = getDao(FaseEventoAreaDao.class).findByEventoArea(evento.getId(), area.getId(), TipoProducao.ARTISTICA);
		
		if(ValidatorUtil.isEmpty(fases))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por recuperar os periodicos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarProducoes() throws DAOException{
		erros = new ListaMensagens();
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);

		if(checkProducao)
			ValidatorUtil.validateRequiredFiltroBusca(subtipoProducao, "Tipo de Produção", erros);
		
		if(checkAno)
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano da Produção", erros);

		if(!erros.isEmpty()){
			addMensagens(erros);
			return FORM_ARTISTICO;
		}
		
		synchronized(this) {
			getPaginacao().setPaginaAtual(1);
			
			carregarDadosListagem();
			
			if(ValidatorUtil.isEmpty(producoes))
				addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
			for(AddProducao p : producoes){
				if(!checkedProducoes.containsKey(p))
					checkedProducoes.put(p, true);
			}
			
			return redirect(FORM_ARTISTICO);
		}
	}
	
	/**
	 * Responsável por redirecionar para o cadastro do acesso do coordenador.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		reset();
		return redirect(FORM);
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		
		resetConsultaProducoes();
		
		areas = new ArrayList<AreaAvaliacao>();
		
		fases = new ArrayList<FaseEventoArea>();
		faseSelecionada = new FaseEventoArea();
		
		producoes = new ArrayList<AddProducao>();
		checkedProducoes = new HashMap<AddProducao, Boolean>();
		checkedProducoesAux = new HashMap<AddProducao, Boolean>();
		acessosExistentes = new ArrayList<AcessoProducao>();
		
		nomeAreaRelatorio = new String();
		
		marcarTodos = true;
		
		inicializaArquivos();
	}
	
	/**
	 * Inicializa os objetos da consulta das Produções.
	 */
	private void resetConsultaProducoes(){
		
		checkTitulo = false;
		checkProducao = false;
		checkAno = false;
		
		ano = null;
		titulo = new String();
		subtipoProducao = new SubtipoProducao();
		
		getPaginacao().setPaginaAtual(1);
				
	}
	
	/**
	 * Responsável por selecionar os periódicos especificos que poderão ter acesso.
	 * 
	 * @param fase
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public String alterarProducoes(FaseEventoArea fase) throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);

		if(!isPermiteAlterarAcessos())
			return null;
		
		nomeEvento = fase.getEvento().getNome().toUpperCase();
		nomeArea = fase.getArea().getNome().toUpperCase();
		marcarTodos = true;
		
		faseSelecionada = fase;
		
		synchronized(this) {
			resetConsultaProducoes();
			
			acessosExistentes = getDao(AcessoProducaoDao.class).findByEvento(faseSelecionada.getEvento().getId(), faseSelecionada.getArea().getId());
			
			carregarDadosListagem();
			
			if(ValidatorUtil.isEmpty(producoes)){
				addMensagemErro("Esta área de avaliação não possui produções.");
				return null;
			}
			
			if(ValidatorUtil.isNotEmpty(acessosExistentes)){
				for(AcessoProducao acesso : acessosExistentes)
					checkedProducoes.put(acesso.getProducao(), acesso.isAcessoCoordenador());	
			}
			
			if (!checkedProducoesAux.isEmpty()){
				checkedProducoes = new HashMap<AddProducao, Boolean>();
				checkedProducoes.putAll(checkedProducoesAux);
			}
						
			return redirect(FORM_ARTISTICO);
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		
		if(ValidatorUtil.isNotEmpty(fases)){
			if(ValidatorUtil.isNotEmpty(fases.get(0).getEvento()) && !fases.get(0).getEvento().equals(evento))
				lista.addErro("O evento de classificação foi alterada. É necessário realizar novamente a consulta para liberar o acesso para o novo evento de classificação.");
			
			if(ValidatorUtil.isNotEmpty(fases.get(0).getArea()) && !fases.get(0).getArea().equals(area))
				lista.addErro("A área de avaliação foi alterada. É necessário realizar novamente a consulta para liberar o acesso para a nova área de avaliação.");
		}
		
		if(lista.isEmpty() && !getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(area.getId(), evento.getId()))
			lista.addErro("Não é possível liberar o acesso ao coordenador em razão de algumas produções deste evento e área de avaliação já terem sido homologadas.");
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Verifica se a área e o evento ja teve produção homologada
	 * @return
	 */
	public boolean isPermiteAlterarAcessos(){
		ListaMensagens lista = new ListaMensagens();
		
		if(!getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(area.getId(), evento.getId()))
			lista.addErro("Não é possível liberar o acesso ao coordenador em razão de algumas produções deste evento e área de avaliação já terem sido homologadas.");
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar o acesso as producoes para os coordenadores de área.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			MovimentoAcessoProducao movimento = new MovimentoAcessoProducao();
			movimento.setEvento(evento);
			movimento.setArea(area);
			movimento.setMarcarTodos(marcarTodos);
			movimento.setAcessosExistentes(acessosExistentes);
			movimento.setCheckedProducoes(checkedProducoes);
			movimento.setUsuario(getUsuarioLogado());
			movimento.setUsuario(getUsuarioLogado());
			
			processador.validate(movimento);
			
			processador.processar(movimento);
			
			addMensagemAviso("O acesso ao coordenador de área está sendo liberado. A conclusão ou qualquer anormalidade será informada por e-mail.");
			
			finalizarOperacao();
			
			reset();
			
			return iniciar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
				
		String nomeTitulo = null;
		Long idSubtipo = null;
		Integer anoConsulta = null;
		
		if(checkAno)
			anoConsulta = ano;
		
		if(checkTitulo)
			nomeTitulo = titulo;
		
		if (checkProducao)
			idSubtipo = subtipoProducao.getId();
		
		boolean anoPermitido = false;
		if (checkAno && ano != null){
			for (Integer a : getAnos()){
				if (a.equals(ano))
					anoPermitido = true;
			}
		}
		
		Collection<Integer> anos = new ArrayList<Integer>();
		
		if (!checkAno)
			// Se não inserir valor pro ano, pesquisa todos do evento
			anos = getAnos();
		else {
			if (anoPermitido)
				// Se inserir um ano no filtro e ele for do evento, busca apenas por ele
				anos.add(anoConsulta);
			else
				// Se o ano inserido não for do evento, força não encontrar nenhum resultado
				anos.add(0);
		}
		
		if(ValidatorUtil.isNotEmpty(faseSelecionada.getArea()))
			producoes = getDao(ProducaoPublicacaoQualisDao.class).findByArea(faseSelecionada.getArea().getId(), nomeTitulo, idSubtipo, anos, getPaginacao());
		
		boolean primeiraVez = ValidatorUtil.isEmpty(checkedProducoes);
		
		if (checkedProducoes.size() < ((getPaginacao().getPaginaAtual()-1) * getPaginacao().getQuantidadeRegistrosPagina()) + 1)
			primeiraVez = true;
		
		if(ValidatorUtil.isNotEmpty(producoes)){
			for(AddProducao p : producoes)
				if(!checkedProducoes.containsKey(p))
					checkedProducoes.put(p, true);
			
			if(checkedProducoes.containsValue(true) && primeiraVez){
				for(AcessoProducao a : acessosExistentes){
					int i = producoes.indexOf(a.getProducao());
					if(i >= 0)
						checkedProducoes.put(producoes.get(i), a.isAcessoCoordenador());
				}
			}
		}
		
	}
	
	private Collection<Integer> getAnos(){
		Collection<Integer> anos = new ArrayList<Integer>();
		
		if(ValidatorUtil.isEmpty(evento.getAnosEvento())){
			evento = getGenericDao().findByPrimaryKey(evento);
			evento.getAnosEvento().iterator();
		}
		
		if(ValidatorUtil.isNotEmpty(evento) && ValidatorUtil.isNotEmpty(evento.getAnosEvento()))
			for(AnoEventoClassificacao a : evento.getAnosEvento())
				anos.add(a.getAno());
		
		return anos;
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação ativos.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosClassificacaoAtivosByTipoProducao(TipoProducao.ARTISTICA), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreas() throws DAOException, Exception{
		if(ValidatorUtil.isNotEmpty(evento))
			return toSelectItens(getDao(FaseEventoAreaDao.class).findAreasByEvento(evento.getId()), "id", "nome");
		else
			return toSelectItens(new ArrayList<>(), "id", "nome");
	}
	
	public String selecionarTodasProducoes(){
		
		List<AddProducao> producoes = getDao(ProducaoPublicacaoQualisDao.class).findByArea(area.getId(), null, null, getAnos(), null);
		
		for(AddProducao p : producoes)
			if(!checkedProducoes.containsKey(p))
				checkedProducoes.put(p, true);
		
		if (marcarTodos)
			for(Entry<AddProducao, Boolean> e : checkedProducoes.entrySet())
				e.setValue(true);
		else 
			for(Entry<AddProducao, Boolean> e : checkedProducoes.entrySet())
				e.setValue(false);
		
		marcarTodos = !marcarTodos;
		
		return null;
	}
	
	/**
	 * Responsável por inicializar o mapa de Áreas/Produções ao selecionar um evento de classificão.
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaEventoClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		fases = new ArrayList<FaseEventoArea>();
		areas = new ArrayList<AreaAvaliacao>();
		area = new AreaAvaliacao();
		
		if(ValidatorUtil.isNotEmpty(evento))
			areas = getDao(FaseEventoAreaDao.class).findAreasByEvento(evento.getId());
	}
	
	/**
	 * 
	 * @return
	 * @throws Exception
	 */
	public String exportarArquivo(FaseEventoArea fase) throws Exception{
		if(!getDao(AcessoProducaoDao.class).existeAcessoCoordenador(fase.getId())){
			addMensagemErro("Não existem produções com permissão de acesso ao coordenador de área.");
			return null;
		}
		
		nomeAreaRelatorio = fase.getArea().getNome();
		
		setRelatorioDav();
		
		gerarRelatorioProducao(fase.getEvento(), fase.getArea(), subtipoProducao, null);
		
		return redirect(FORM);
	}
	
	public boolean isMarcarTodos(){
		return marcarTodos;
	}
	
	/**
	 * Responsável por adicionar as produções selecionadas para liberar o acesso.
	 * 
	 * @return
	 */
	public String concluirProducoes(){
		checkedProducoesAux = new HashMap<AddProducao, Boolean>();
		checkedProducoesAux.putAll(checkedProducoes);
		
		return redirect(FORM);
	}
	
	public String cancelarProducoes(){
		return redirect(FORM);
	}
	
	/**
	 * Responsável por recuperar todas as Áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		return toSelectItens(areas, "id", "nome");
	}
	
	public String getMensagemExportando(){
		return "Exportando Arquivo de Produções Intelectuais da Área de " + nomeAreaRelatorio;
	}
	
	public String getArquivoDownload(){
		return "Clique aqui para realizar o download do arquivo de Produções Intelectuais da Área de " + nomeAreaRelatorio;
	}
	
	@Override
	public String getMensagemAviso(){
		return "O relatório exportado de produções intelectuais está sendo gerado, por favor aguarde. Isso poderá levar alguns minutos.";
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

	public List<AddProducao> getProducoes() {
		return producoes;
	}

	public void setProducoes(List<AddProducao> producoes) {
		this.producoes = producoes;
	}

	public List<FaseEventoArea> getFases() {
		return fases;
	}

	public void setFases(List<FaseEventoArea> fases) {
		this.fases = fases;
	}

	public List<AcessoProducao> getAcessosExistentes() {
		return acessosExistentes;
	}

	public void setAcessosExistentes(List<AcessoProducao> acessosExistentes) {
		this.acessosExistentes = acessosExistentes;
	}

	public String getNomeArea() {
		return nomeArea;
	}

	public void setNomeArea(String nomeArea) {
		this.nomeArea = nomeArea;
	}

	public String getNomeEvento() {
		return nomeEvento;
	}

	public void setNomeEvento(String nomeEvento) {
		this.nomeEvento = nomeEvento;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public String getNomeAreaRelatorio() {
		return nomeAreaRelatorio;
	}

	public void setNomeAreaRelatorio(String nomeAreaRelatorio) {
		this.nomeAreaRelatorio = nomeAreaRelatorio;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public boolean isCheckProducao() {
		return checkProducao;
	}

	public void setCheckProducao(boolean checkProducao) {
		this.checkProducao = checkProducao;
	}

	public Map<AddProducao, Boolean> getCheckedProducoes() {
		return checkedProducoes;
	}

	public void setCheckedProducoes(Map<AddProducao, Boolean> checkedProducoes) {
		this.checkedProducoes = checkedProducoes;
	}

	public Integer getAno() {
		return ano;
	}

	public void setAno(Integer ano) {
		this.ano = ano;
	}

	public boolean isCheckAno() {
		return checkAno;
	}

	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	
	
}
