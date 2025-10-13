package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.AcessoVeiculoPublicacao;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadora;
import br.gov.capes.sucupira.qualis.dominio.BaseIndexadoraEventoArea;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorAcessoVeiculoPublicacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por liberar o acesso, aos membros da comissão, dos relatórios com a lista de periódicos a serem classificados.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class AcessoComissaoVeiculoMBean extends SucupiraMBean<AcessoVeiculoPublicacao>{
	
	private final static String TRANSACAO = "qualis_liberarAcessoComissao_gerenciar";
	
	private final static String FORM = "/gestao_qualis/acessoComissao/formAcessoComissao";
	
	private final static String FORM_PERIODICOS = "/gestao_qualis/acessoComissao/listaPeriodicos";
	
	private final static String RESUMO = "/gestao_qualis/acessoComissao/resumoAcessos";
	
	private final static String ASSOCIACAO_BASE_INDEXADORA = "/gestao_qualis/acessoComissao/associar_base_indexadora";
	
	@EJB
	private ProcessadorAcessoVeiculoPublicacao processador;
	
	private AreaAvaliacao area;
	
	private EventoClassificacao evento;
	
	private List<EventoClassificacao> eventos;
	
	private List<ComissaoClientelaQualis> comissao;
	
	private boolean checkIssn;
	
	private boolean checkTitulo;
	
	private boolean checkProducao;
	
	private String issn;
	
	private String titulo;
	
	private SubtipoProducao subtipoProducao;
	
	private String codigoIssn = null;
	private String nomeTitulo = null;
	private Long idSubtipoProducao = null;
	
	private List<AcessoVeiculoPublicacao> acessos;
	
	private Map<AcessoVeiculoPublicacao, Boolean> checkedAcessos;
	
	private List<AcessoVeiculoPublicacao> acessosConfirmados;
	
	private List<BaseIndexadora> bases;
	private List<BaseIndexadoraEventoArea> associacoes;
	
	private boolean marcarTodosPagina;
		
	/**
	 * Construtor padrão.
	 */
	public AcessoComissaoVeiculoMBean(){
		
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new AcessoVeiculoPublicacao();
		obj.inicializaDados();
		
		resetConsultaPeriodicos();
		bases = new ArrayList<BaseIndexadora>();
		area = new AreaAvaliacao();
		evento = new EventoClassificacao();
		eventos = new ArrayList<EventoClassificacao>();
		
		comissao = new ArrayList<ComissaoClientelaQualis>();
		
		acessos = new ArrayList<AcessoVeiculoPublicacao>();
		
		checkedAcessos = new HashMap<AcessoVeiculoPublicacao, Boolean>();
		acessosConfirmados = new ArrayList<AcessoVeiculoPublicacao>();
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	/**
	 * Inicializa os objetos da consulta dos periódicos.
	 */
	private void resetConsultaPeriodicos(){
		checkIssn = false;
		checkTitulo = false;
		checkProducao = false;
		
		issn = new String();
		titulo = new String();
		subtipoProducao = new SubtipoProducao();
	}
	
	/**
	 * Responsável por redirecionar para o cadastro do acesso da comissão.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO); 
		
		reset();
		
		if(getUsuarioLogado().coordenadorArea()){
			area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
			eventos = getDao(EventoClassificacaoDao.class).findByAreaTipoProducao(area.getId(),TipoProducao.BIBLIOGRAFICA);
		}
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por recuperar os consultores.
	 * 
	 * @return
	 */
	public String consultarComissao(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area, "Área de Avaliação", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		comissao = getDao(ComissaoClientelaQualisDao.class).findByEventoArea(evento.getId(), area.getId(), null);
		
		if(ValidatorUtil.isEmpty(comissao))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM);
	}
	
	public void alterarEvento(AjaxBehaviorEvent e) {
		comissao = getDao(ComissaoClientelaQualisDao.class).findByEventoArea(evento.getId(), area.getId(), null);
		checkedAcessos = new HashMap<AcessoVeiculoPublicacao, Boolean>();
	}
	
	/**
	 * Avança para a listagem dos periódicos para permitir o acesso.
	 * 
	 * @return
	 */
	public String avancarPeriodicos(){
		resetConsultaPeriodicos();
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area, "Área de Avaliação", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		validateComissao(erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		if(ValidatorUtil.isEmpty(checkedAcessos)){
			acessos = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoAcesso(area.getId(), evento.getId(), null, null, SubtipoProducao.ARTIGO_EM_PERIODICO, null);
			
			if(ValidatorUtil.isNotEmpty(acessos)){
				for(AcessoVeiculoPublicacao a : acessos)
					checkedAcessos.put(a, a.isAcessoComissao());
				
				if(!checkedAcessos.containsValue(true)){
					for(AcessoVeiculoPublicacao a : acessos)
						checkedAcessos.put(a, true);
				}
			}
			
			acessos.clear();
			acessos = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoAcesso(area.getId(), evento.getId(), null, null, SubtipoProducao.ARTIGO_EM_PERIODICO, getPaginacao());
		}
		
		boolean contemAlgumDesmarcado = false;
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(AcessoVeiculoPublicacao a : acessos) {				
				Boolean opcao = checkedAcessos.get(a);
				if(opcao != null && opcao == false)  {
					contemAlgumDesmarcado = true;
					break;
				}
				
				if(opcao == null){
					acessos = new ArrayList<AcessoVeiculoPublicacao>();
					contemAlgumDesmarcado = true;
				}
			}
		}
		marcarTodosPagina = !contemAlgumDesmarcado;
		
		return redirect(FORM_PERIODICOS);
	}
	
	/**
	 * Responsável por recuperar os periodicos.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultarPeriodicos() throws DAOException{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area, "Área de Avaliação", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(checkIssn){
			ValidatorUtil.validateRequiredFiltroBusca(issn, "ISSN", erros);
			
			if( !ValidatorUtil.isEmpty(issn) && issn.length() < 9 )
				erros.addErro("ISSN inválido.");
		}
		
		if(checkTitulo)
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", erros);

		if(checkProducao)
			ValidatorUtil.validateRequiredFiltroBusca(subtipoProducao, "Tipo de Produção", erros);

		if(!erros.isEmpty()){
			addMensagens(erros);
			return FORM_PERIODICOS;
		}
		
		setCamposConsulta();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(acessos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM_PERIODICOS);
	}
	
	/**
	 * Seta as variáveis para consultar dos periódicos.
	 */
	private void setCamposConsulta() {
		codigoIssn = null;
		nomeTitulo = null;
		idSubtipoProducao = null;
		
		if(checkIssn)
			codigoIssn = issn;
		
		if(checkTitulo)
			nomeTitulo = titulo;
		
		if(checkProducao)
			idSubtipoProducao = subtipoProducao.getId();
		else
			idSubtipoProducao = SubtipoProducao.ARTIGO_EM_PERIODICO;
		
		setPaginacao(new PaginacaoListagem(1));
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		marcarTodosPagina = false;
		
		if(ValidatorUtil.isNotEmpty(area))
			acessos = getDao(VeiculoPublicacaoQualisDao.class).findComPermissaoAcesso(area.getId(), evento.getId(), codigoIssn, nomeTitulo, idSubtipoProducao, getPaginacao());
		
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(AcessoVeiculoPublicacao a : acessos)
				if(!checkedAcessos.containsKey(a))
					checkedAcessos.put(a, a.isAcessoComissao());
		}
		
		boolean contemAlgumDesmarcado = false;
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(AcessoVeiculoPublicacao a : acessos) {				
				Boolean opcao = checkedAcessos.get(a);
				if(opcao == false)  {
					contemAlgumDesmarcado = true;
					break;
				}				
			}
		}
		
		marcarTodosPagina = !contemAlgumDesmarcado;
	}
	
	/**
	 * Responsável por marcar todos os veículos de uma página.
	 * 
	 * @param e
	 */
	public void selecionarTodosPagina(ValueChangeEvent e){
		marcarTodosPagina = (boolean) e.getNewValue();
		
		if(marcarTodosPagina){
			if(ValidatorUtil.isNotEmpty(acessos)){
				for(AcessoVeiculoPublicacao a : acessos)
					if(checkedAcessos.containsKey(a))
						checkedAcessos.put(a, Boolean.TRUE);
			}
		}else{
			if(ValidatorUtil.isNotEmpty(acessos)){
				for(AcessoVeiculoPublicacao a : acessos)
					if(checkedAcessos.containsKey(a))
						checkedAcessos.put(a, Boolean.FALSE);
			}
		}
		
	}
	
	/**
	 * Redireciona para a página dos consultores.
	 * 
	 * @return
	 */
	public String voltarComissao(){
		return redirect(FORM);
	}
	
	/**
	 * Redireciona para a página de resumo.
	 * 
	 * @return
	 */
	public String avancarResumo(){
		evento = getGenericDao().findByPrimaryKey(evento);
		return redirect(RESUMO);
	}
	
	public String voltarAssociacaoBaseIndexadora(){
		return redirect(ASSOCIACAO_BASE_INDEXADORA);
	}
	
	/**
	 * Redireciona para a página de associação de bases.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String avancarAssociacaoBaseIndexadora() throws DAOException{
		erros = new ListaMensagens(); 
		validatePeriodicos(erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		acessosConfirmados = new ArrayList<AcessoVeiculoPublicacao>();
		
		for(Entry<AcessoVeiculoPublicacao, Boolean> e : checkedAcessos.entrySet()){
			e.getKey().setAcessoComissao(e.getValue());
			acessosConfirmados.add(e.getKey());
		}
		
		if(ValidatorUtil.isEmpty(bases)) {
			bases =  getGenericDao().findAll(BaseIndexadora.class,"nome","asc");
			FaseEventoArea faseEventoArea = getDao(FaseEventoAreaDao.class).findByAreaEvento(area.getId(), evento.getId());		
			List<BaseIndexadoraEventoArea> associacoesBanco = getGenericDao().findByField(BaseIndexadoraEventoArea.class, "faseEvento.id", faseEventoArea.getId());
				
			for(BaseIndexadoraEventoArea associacao : associacoesBanco) {
				for(BaseIndexadora base : bases) {
					if(base.getId() == associacao.getBaseIndexadora().getId()){
						base.setSelecionada(true);
					}
				}
			}
		}
		
		return redirect(ASSOCIACAO_BASE_INDEXADORA);
	}
	
	/**
	 * Redireciona para a página dos periódicos.
	 * 
	 * @return
	 */
	public String voltarPeriodicos(){
		boolean contemAlgumDesmarcado = false;
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(AcessoVeiculoPublicacao a : acessos) {				
				Boolean opcao = checkedAcessos.get(a);
				if(opcao == false)  {
					contemAlgumDesmarcado = true;
					break;
				}				
			}
		}
		
		marcarTodosPagina = !contemAlgumDesmarcado;
		
		return redirect(FORM_PERIODICOS);
	}
	
	/**
	 * Verifica se foi selecionado algum consultor.
	 * 
	 * @param lista
	 */
	private void validateComissao(ListaMensagens lista){
		boolean possuiConsultor = false;
		for(ComissaoClientelaQualis c : comissao){
			if(c.isAcesso()){
				possuiConsultor = true;
				break;
			}
		}
		
		if(ValidatorUtil.isEmpty(comissao) || !possuiConsultor)
			lista.addErro("É necessário selecionar pelo menos um consultor.");
	}
	
	/**
	 * Verifica se foi selecionado algum periódico.
	 * 
	 * @param lista
	 */
	private void validatePeriodicos(ListaMensagens lista){
		if(!checkedAcessos.containsValue(true))
			lista.addErro("É necessário selecionar pelo menos um veículo de publicação.");
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		
		if(lista.isEmpty() && !getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(area.getId(), evento.getId())){			
			addMensagemErro("Não é possível liberar o acesso à comissão em razão de alguns veículos deste evento e área de avaliação já terem sido homologados.");
			return false;
		}
		
		validateComissao(lista);
		
		validatePeriodicos(lista);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar o acesso aos veículos de publicação para a comissão.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			processador.cadastrarAcessoComissao(evento, area, comissao, acessosConfirmados,bases);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Acesso à Comissão");
			
			finalizarOperacao();
			
			reset();
			
			return iniciar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Informa se o coordenador de área selecionou alguma base 
	 * indexadora na terceira aba do processo de Liberar Acesso à Comissão. 
	 * 
	 * @return
	 */
	public boolean isTemBaseSelecionada() {
		if( ! ValidatorUtil.isEmpty(bases)) {
			for(BaseIndexadora base : bases) {
				if(base.isSelecionada()) {
					return true;
				}
			}
		}
		
		return false;
	}
	
	public void selecionarTodosVeiculos(){
		if(checkedAcessos.containsValue(false)){
			for(Entry<AcessoVeiculoPublicacao, Boolean> e : checkedAcessos.entrySet())
				e.setValue(true);
			marcarTodosPagina = true;
		}
		else {
			for(Entry<AcessoVeiculoPublicacao, Boolean> e : checkedAcessos.entrySet())
				e.setValue(false);
			marcarTodosPagina = false;
		}
	}
	
	public boolean isMarcarTodos(){
		return checkedAcessos.containsValue(false);
	}
	
	public int getQtdAcessos(){
		return ValidatorUtil.isEmpty(acessosConfirmados) ? 0 : acessosConfirmados.size();
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(eventos, "id", "nome");
	}	
	
	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public List<ComissaoClientelaQualis> getComissao() {
		return comissao;
	}

	public void setComissao(List<ComissaoClientelaQualis> comissao) {
		this.comissao = comissao;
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

	public boolean isCheckProducao() {
		return checkProducao;
	}

	public void setCheckProducao(boolean checkProducao) {
		this.checkProducao = checkProducao;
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

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public List<AcessoVeiculoPublicacao> getAcessos() {
		return acessos;
	}

	public void setAcessos(List<AcessoVeiculoPublicacao> acessos) {
		this.acessos = acessos;
	}

	public Map<AcessoVeiculoPublicacao, Boolean> getCheckedAcessos() {
		return checkedAcessos;
	}

	public void setCheckedAcessos(
			Map<AcessoVeiculoPublicacao, Boolean> checkedAcessos) {
		this.checkedAcessos = checkedAcessos;
	}

	public List<AcessoVeiculoPublicacao> getAcessosConfirmados() {
		return acessosConfirmados;
	}

	public void setAcessosConfirmados(
			List<AcessoVeiculoPublicacao> acessosConfirmados) {
		this.acessosConfirmados = acessosConfirmados;
	}

	public List<BaseIndexadora> getBases() {
		return bases;
	}

	public void setBases(List<BaseIndexadora> bases) {
		this.bases = bases;
	}

	public List<BaseIndexadoraEventoArea> getAssociacoes() {
		return associacoes;
	}

	public void setAssociacoes(List<BaseIndexadoraEventoArea> associacoes) {
		this.associacoes = associacoes;
	}
	
	public boolean isMarcarTodosPagina() {
		return marcarTodosPagina;
	}

	public void setMarcarTodosPagina(boolean marcarTodosPagina) {
		this.marcarTodosPagina = marcarTodosPagina;
	}
	
}