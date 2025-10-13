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

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dao.ProducaoIntelectualQualisDao;
import br.gov.capes.sucupira.qualis.dominio.AcessoProducao;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ConsultorSubtipoProducao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorAcessoProducaoComissao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;


/**
 * Responsável por realizar as ações referentes à liberar acesso de produção à comissão.
 * 
 * @author Alysson Lima
 *
 */

@Named
@SessionScoped
public class AcessoComissaoProducaoMBean extends SucupiraMBean<AcessoProducao>{
	
	private final static String TRANSACAO = "";
	
	private final static String FORM_EVENTO = "/gestao_qualis/acessoComissaoProducao/formEvento";
	
	private final static String FORM_COMISSAO = "/gestao_qualis/acessoComissaoProducao/formAcessoComissaoProducao";
	
	private final static String FORM_PRODUCOES = "/gestao_qualis/acessoComissaoProducao/listaProducoes";
	
	private final static String RESUMO = "/gestao_qualis/acessoComissaoProducao/resumoAcessos";
	
	@EJB
	private ProcessadorAcessoProducaoComissao processador;
	
	@Inject
	private ProducaoIntelectualQualisDao dao;
	
	private TipoProducao tipoProducao;
	
	private SubtipoProducao subTipoProducao;
	
	private SubtipoProducao subtipoSelecionado;
	
	private Integer ano;
	
	/** Variáveis passadas como parâmetro para a consulta de produções */
	private String tituloConsulta;
	private long subtipoConsulta;
	private Integer anoConsulta;
	
	private String titulo;
	
	private boolean checkTipo;
	
	private boolean checkSubTipo;
	
	private boolean checkTitulo;
	
	private boolean checkAno;
		
	private AreaAvaliacao area;
	
	private EventoClassificacao evento;
	
	private List<EventoClassificacao> eventos;
	
	private ArrayList<ComissaoClientelaQualis> comissao;
		
	private List<AcessoProducao> acessos;
	
	private Map<AcessoProducao, Boolean> checkedAcessos;
	
	private List<AcessoProducao> acessosConfirmados;
	
	private List<SubtipoProducao> subtiposSelecionados;
	
	private List<ConsultorSubtipoProducao> comissaoRemovida;
	
	private Map<SubtipoProducao, List<ConsultorSubtipoProducao>> associacoes; 
	
	private boolean consultaProducoes;
	
	private boolean todos;
	
	/**
	 * Construtor padrão.
	 */
	public AcessoComissaoProducaoMBean(){
		reset();		
	}
	
	/**
	 * Inicializa os objetos.
	 */
	public void reset(){
		obj = new AcessoProducao();
		obj.inicializaDados();
		
		tipoProducao = new TipoProducao();
		subTipoProducao = new SubtipoProducao();
		subtipoSelecionado = new SubtipoProducao();
		titulo = "";
		ano = null;
		
		checkTipo = false;
		checkSubTipo = false;
		checkTitulo = false;
		checkAno = false;
				
		evento = new EventoClassificacao();
		eventos = new ArrayList<EventoClassificacao>();
		
		comissao = new ArrayList<ComissaoClientelaQualis>();
		acessos = new ArrayList<AcessoProducao>();
		checkedAcessos = new HashMap<AcessoProducao, Boolean>();
		acessosConfirmados = new ArrayList<AcessoProducao>();
		subtiposSelecionados = new ArrayList<SubtipoProducao>();
		comissaoRemovida = new ArrayList<ConsultorSubtipoProducao>();
		associacoes = new HashMap<SubtipoProducao, List<ConsultorSubtipoProducao>>();
		
		setPaginacao(new PaginacaoListagem(1));
		consultaProducoes = false;
		todos = false;
	}
	
	/**
	 * Redefine as informações da comissção.
	 * 
	 */
	public void resetComissao(){
		for(ComissaoClientelaQualis c : comissao)
			c.setAcesso(false);		
	}
	
	/**
	 * Inicializa o cadastro de acesso da comissão.
	 * 
	 * @return
	 */
	public String iniciar(){
		//checkTransacao(TRANSACAO);
		
		reset();
				
		if(getUsuarioLogado().coordenadorArea()){
			area = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao();
			eventos = getDao(EventoClassificacaoDao.class).findByAreaTipoProducao(area.getId(), TipoProducao.ARTISTICA);		
		}		
		return redirect(FORM_EVENTO);
	}
	
	
	/**
	 * Responsável por associar um subtipo de produção aos consultores.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String associarConsultores() throws DAOException{
				
		List<ConsultorSubtipoProducao> ac = new ArrayList<ConsultorSubtipoProducao>();
		boolean nenhumConsultorSelecionado = true;
		
		ArrayList<ComissaoClientelaQualis> comissaoTemporaria = (ArrayList<ComissaoClientelaQualis>) CloneUtil.cloneCloneable(comissao);
		for(ComissaoClientelaQualis c : comissaoTemporaria){		
			if(c.isAcesso()){
				ConsultorSubtipoProducao cs = new ConsultorSubtipoProducao();
				cs.setConsultor(CloneUtil.cloneCloneable(c));
				cs.setSubtipoProducao(CloneUtil.cloneCloneable(subtipoSelecionado));				
				ac.add(cs);	
				nenhumConsultorSelecionado = false;
			}
		}
				
		if(nenhumConsultorSelecionado){
			addMensagemErro("É necessário escolher pelo menos um consultor para um subtipo.");
			return null;
		}
		
		if(!associacoes.containsKey(subtipoSelecionado)){
			associacoes.put(dao.findByPrimaryKey(subtipoSelecionado), ac);			
		} else {
			for(ConsultorSubtipoProducao con: ac){
				boolean existeConsultor = false;
				for(ConsultorSubtipoProducao consub : associacoes.get(subtipoSelecionado)){
					if(con.getConsultor().getId() == consub.getConsultor().getId()){
						existeConsultor = true;
						break;
					}
				}
				if(!existeConsultor){
					associacoes.get(subtipoSelecionado).add(con);
				}
					
			}
			
		}
		 
		addMensagemInformacao("Consultor(es) associado(s) ao subtipo com sucesso!");
		consultarComissao();
		return redirect(FORM_COMISSAO);
	}
	
	/**
	 * Responsável por remover um subtipo e todas as associações com consultores.
	 * 
	 * @param subtipo
	 * @return
	 */
	public String removerSubtipo(SubtipoProducao subtipo){
		
		for(ConsultorSubtipoProducao c: associacoes.get(subtipo)){
			if(c.getId() > 0)
				comissaoRemovida.add(c);			
		}
		
		associacoes.remove(subtipo);
		addMensagemInformacao("Associação removida com sucesso!");
		
		return redirect(FORM_COMISSAO);
	}
	
	/**
	 * Responsável por remover um consultor de um subtipo.
	 * 
	 * @param subtipo
	 * @param consultor
	 * @return
	 */
	public String removerConsultor(SubtipoProducao subtipo, ConsultorSubtipoProducao consultor){
		
		List<ConsultorSubtipoProducao> novosConsultores = new ArrayList<ConsultorSubtipoProducao>();
		for(ConsultorSubtipoProducao c : associacoes.get(subtipo)){
			if(c.getConsultor().getId() != consultor.getConsultor().getId()){
				novosConsultores.add(c);
			} else if(consultor.getId() > 0){
				comissaoRemovida.add(consultor);
			}			
		}
		
		associacoes.remove(subtipo);
		if(!novosConsultores.isEmpty())
			associacoes.put(subtipo, novosConsultores);
		
		addMensagemInformacao("Consultor removido com sucesso!");
		return redirect(FORM_COMISSAO);				
	}
	
	/**
	 * Valida os filtros da consulta de produçõesspo
	 * @return
	 */
	private boolean validateConsultarProducoes(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);		
		ValidatorUtil.validateRequired(tipoProducao, "Tipo da Produção", lista);
		if(checkSubTipo){
			ValidatorUtil.validateRequiredFiltroBusca(subTipoProducao, "Subtipo da Produção", lista);
		}
		if(checkTitulo){
			ValidatorUtil.validateRequiredFiltroBusca(titulo, "Título", lista);
		}
		if(checkAno){
			ValidatorUtil.validateRequiredFiltroBusca(ano, "Ano", lista);
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Realiza a consulta das produções intelectuais.
	 * 
	 * @return
	 */
	public String consultarProducoes(){
		if(!validateConsultarProducoes()){
			return null;
		}
		
		setVariaveisConsultarProducoes();
		
		carregarDadosListagem();		
						
		if(ValidatorUtil.isEmpty(acessos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM_PRODUCOES);
	}
	
	/**
	 * Seta as variáveis usadas como parâmetro para a consulta de produção
	 */
	private void setVariaveisConsultarProducoes() {
		tituloConsulta = "";
		subtipoConsulta = 0L;
		anoConsulta = 0;
		
		if(checkSubTipo){
			subtipoConsulta = subTipoProducao.getId();
		}
		if(checkTitulo){
			tituloConsulta = titulo;
		}
		if (checkAno)
			anoConsulta = ano;
		
		setPaginacao(new PaginacaoListagem(1));	
		setPaginaListagem(FORM_PRODUCOES);
		consultaProducoes = true;
	}

	/**
	 * Valida os filtros informados para a consulta da comissão
	 * @return
	 */
	private boolean validateConsultarComissao(){
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(area, "Área de Avaliação", lista);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		addMensagens(lista);
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por recuperar a camissão.
	 * 
	 * @return
	 */
	public String consultarComissao(){
		if(!validateConsultarComissao()){
			return null;
		}
		
		setVariaveisConsultarComissao();
		
		carregarDadosListagem();
				
		if(ValidatorUtil.isEmpty(comissao))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(FORM_COMISSAO);
	}
	
	/**
	 * Seta as variáveis usadas como parâmetro para a consulta da comissão
	 */
	private void setVariaveisConsultarComissao() {
		setPaginacao(new PaginacaoListagem(1));	
		setPaginaListagem(FORM_COMISSAO);
		consultaProducoes = false;
	}
	
	@Override
	public void carregarDadosListagem(){
		if(consultaProducoes){

			acessos = dao.findComPermissaoAcesso(area.getId(), evento.getId(), tituloConsulta, subtipoConsulta, anoConsulta, getPaginacao());
			
			if(ValidatorUtil.isNotEmpty(acessos)){
				for(AcessoProducao a : acessos)
					if(!checkedAcessos.containsKey(a))
						checkedAcessos.put(a, a.isAcessoComissao());
			}
			
			boolean contemAlgumDesmarcado = false;
			if(ValidatorUtil.isNotEmpty(acessos)){
				for(AcessoProducao a : acessos) {				
					Boolean opcao = checkedAcessos.get(a);
					if(opcao == false)  {
						contemAlgumDesmarcado = true;
						break;
					}				
				}
			}
			
			setTodos(!contemAlgumDesmarcado);
				
		} else{
			
			comissao = getDao(ComissaoClientelaQualisDao.class).findByEventoArea(evento.getId(), area.getId(), getPaginacao());
		}
	}
	
	/**
	 * Responsável por avançar para a página de escolha das produções. 
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String avancarProducoes() throws DAOException{
		ListaMensagens lista = new ListaMensagens();
		
		validaEvento(lista);
				 		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;			
		}
		evento = getGenericDao().findByPrimaryKey(evento);
		tipoProducao = evento.getTipoProducao();
		checkTipo = true;

		if(!validateConsultarProducoes()){
			return null;
		}
		
		setVariaveisConsultarProducoes();
			
		acessos = dao.findComPermissaoAcesso(area.getId(), evento.getId(), tituloConsulta, subtipoConsulta, anoConsulta, null);
		
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(AcessoProducao a : acessos)
				checkedAcessos.put(a, a.isAcessoComissao());
			
			if(!checkedAcessos.containsValue(true)){
				for(AcessoProducao a : acessos)
					checkedAcessos.put(a, true);
			}
		}
		
		acessos.clear();
		acessos = dao.findComPermissaoAcesso(area.getId(), evento.getId(), tituloConsulta, subtipoConsulta, anoConsulta, getPaginacao());

		
		boolean contemAlgumDesmarcado = false;
		if(ValidatorUtil.isNotEmpty(acessos)){
			for(AcessoProducao a : acessos) {				
				Boolean opcao = checkedAcessos.get(a);
				if(opcao == false)  {
					contemAlgumDesmarcado = true;
					break;
				}				
			}
		}
		setTodos(!contemAlgumDesmarcado);
		
		return redirect(FORM_PRODUCOES);
	}
	
	/**
	 *  Responsável por avançar para a página da comissão.
	 * 
	 * @return
	 */
	public String avancarComissao(){
		ListaMensagens lista = new ListaMensagens();
		
		validaProducoes(lista);
				 		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;			
		}
		
		acessosConfirmados = new ArrayList<AcessoProducao>();
		
		if(isTodos()){
			String tituloConsulta = "";
			long subtipoConsulta = 0L;
			acessos = dao.findComPermissaoAcesso(area.getId(), evento.getId(), tituloConsulta, subtipoConsulta, anoConsulta, null);
			selecionarTodasProducoes();
		}
		
		for(Entry<AcessoProducao, Boolean> e : checkedAcessos.entrySet()){
			if(e.getValue()){
				e.getKey().setAcessoComissao(true);
				acessosConfirmados.add(e.getKey());
			}
		}
				
		subtiposSelecionados = new ArrayList<SubtipoProducao>();
		for(AcessoProducao a : acessosConfirmados){
			SubtipoProducao s = new SubtipoProducao(a.getProducao().getIdSubtipoProducao());
			int i = 0;
			if(!subtiposSelecionados.contains(s)){
				s.setNome(a.getProducao().getSubtipoProducao());
				if(ValidatorUtil.isEmpty(subtiposSelecionados))
					subtiposSelecionados.add(s);
				else{
					for(i = 0; i < subtiposSelecionados.size() && s.getNome().compareTo(subtiposSelecionados.get(i).getNome()) > 0; i++);
					subtiposSelecionados.add(i,s);
				}
			}
		}
		
		consultarComissao();
		
		List<Long> idsSubtipos = SucupiraUtil.getIdsObjetos(subtiposSelecionados);
		/* <associacoesTemp> Usado para armazenar temporariamente as associações, Isto corrige a perda de associações ainda não persistidas caso o ator navegue pela 
		página, no caso iria fazer outra consulta e assim sobrescrever os dados ainda não persistidos.*/
		Map<SubtipoProducao, List<ConsultorSubtipoProducao>> associacoesTemp = new HashMap<SubtipoProducao, List<ConsultorSubtipoProducao>>();
		associacoesTemp.putAll(associacoes);		
		associacoes = dao.buscarComissao(evento.getId(), area.getId(), idsSubtipos);
		associacoes.putAll(associacoesTemp);
		
		
		return redirect(FORM_COMISSAO);
	}
	
	/**
	 * Responsável por avançar para a página que mostra as informações resumidas.
	 * 
	 * @return
	 */
	public String avancarResumo(){
		ListaMensagens lista = new ListaMensagens();
		
		validaComissao(lista);
				 		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;			
		}
		
		return redirect(RESUMO);
	}
	
	/**
	 * Responsável por cadastrar a liberação de acesso das produções à comissão.
	 * 
	 * @return
	 */
	public String cadastrar()throws DAOException{
		try {
			//checkTransacao(TRANSACAO);
			
			ListaMensagens lista = new ListaMensagens();
			
			validaEvento(lista);
			validaProducoes(lista);
			validaComissao(lista);
			
			if(!lista.isEmpty()){
				addMensagens(lista);
				return null;			
			}
				
			processador.cadastrarAcessoComissao(evento, area, associacoes, acessosConfirmados, comissaoRemovida);			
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
	 * Responsável por selecionar todas as produções.
	 * 
	 * @return
	 */
	public String selecionarTodasProducoes(){
		setTodos(true);
		
		for(Entry<AcessoProducao, Boolean> e : checkedAcessos.entrySet())
				e.setValue(true);
		
		return null;		
	}
		
		/**
		 * Responsável por desmarcar todas as produções.
		 * 
		 * @return
		 */
		public String desmarcarTodasProducoes(){
			setTodos(false);
			
			for(Entry<AcessoProducao, Boolean> e : checkedAcessos.entrySet())
					e.setValue(false);
					
			return null;		
		}	
	
	public void populaCheckedAcessos(){		
		if(ValidatorUtil.isNotEmpty(acessos))
			for(AcessoProducao a : acessos)
				checkedAcessos.put(a, a.isAcessoComissao());
	}
	
	/**
	 * Responsável por validar os campos do formulário de evento.
	 * 
	 * @param lista
	 */
	public void validaEvento(ListaMensagens lista){
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", lista);
		
		if(ValidatorUtil.isNotEmpty(evento)){
			if((dao.findComPermissaoAcesso(area.getId(), evento.getId(),"" , 0, null, null)).isEmpty())
				lista.addErro("Não existem produções disponíveis para o evento selecionado.");
			
			if((getDao(ComissaoClientelaQualisDao.class).findByEventoArea(evento.getId(), area.getId(), null)).isEmpty())
				lista.addErro("Não existe comissão cadastrada para o evento selecionado.");
			
			if(!getDao(FaseEventoAreaDao.class).isPermiteAlterarFaseEventoArea(area.getId(), evento.getId()))
				lista.addErro("Não é possível liberar o acesso à comissão em razão de algumas produções deste evento e área de avaliação já terem sido homologadas.");
		}
	}
			
	/**
	 * Responsávle por validar as informações das produções.
	 * 
	 * @param lista
	 */
	public void validaProducoes(ListaMensagens lista){
		boolean naoEscolheu = true;
		
		for(Entry<AcessoProducao, Boolean> e : checkedAcessos.entrySet()){
			if(e.getValue()){
				naoEscolheu = false;
				break;
			}
		}
		
		if(naoEscolheu)
			lista.addErro("É necessário informar pelo menos uma produção.");
	}
	
	/**
	 * Rersponsável por validar as informações da comissão.
	 * 
	 * @param lista
	 */
	public void validaComissao(ListaMensagens lista){
		if(associacoes.isEmpty())
			lista.addErro("É necessário associar pelo menos um membro da comissão a um subtipo.");
	}
	
	/**
	 * Redireciona para a página do evento.
	 * 
	 * @return
	 */
	public String voltarEvento(){		
		return redirect(FORM_EVENTO);
	}
	
	/**
	 * Redireciona para a página de produções.
	 * 
	 * @return
	 */
	public String voltarProducoes(){
		consultarProducoes();
		return redirect(FORM_PRODUCOES);
	}
	
	/**
	 * Redireciona para a página da comissão.
	 * 
	 * @return
	 */
	public String voltarComissao(){
		return redirect(FORM_COMISSAO);				
	}
		
	public boolean isMarcarTodos(){
		return checkedAcessos.containsValue(false);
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

	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(eventos, "id", "nome");
	}
	
	public Collection<SelectItem> getTipos() throws DAOException, Exception{
		List<TipoProducao> tipos = new ArrayList<TipoProducao>();
		tipos.add(evento.getTipoProducao());
		
		return toSelectItens( tipos, "id", "nome");
	}
	
	public Collection<SelectItem> getSubTipos() throws DAOException, Exception{		
		return toSelectItens(getDao(SubtipoProducaoDao.class).findByTipoProducao(TipoProducao.ARTISTICA), "id", "nome");
	}
	
	public Collection<SelectItem> getSubtiposComboSelecionados() throws DAOException, Exception{		
		return toSelectItens(subtiposSelecionados, "id", "nome");
	}

	public ArrayList<ComissaoClientelaQualis> getComissao() {
		return comissao;
	}

	public void setComissao(ArrayList<ComissaoClientelaQualis> comissao) {
		this.comissao = comissao;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public SubtipoProducao getSubTipoProducao() {
		return subTipoProducao;
	}

	public void setSubTipoProducao(SubtipoProducao subTipoProducao) {
		this.subTipoProducao = subTipoProducao;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public boolean isCheckTipo() {
		return checkTipo;
	}

	public void setCheckTipo(boolean checkTipo) {
		this.checkTipo = checkTipo;
	}

	public boolean isCheckSubTipo() {
		return checkSubTipo;
	}

	public void setCheckSubTipo(boolean checkSubTipo) {
		this.checkSubTipo = checkSubTipo;
	}

	public boolean isCheckTitulo() {
		return checkTitulo;
	}

	public void setCheckTitulo(boolean checkTitulo) {
		this.checkTitulo = checkTitulo;
	}

	public List<AcessoProducao> getAcessos() {
		return acessos;
	}

	public void setAcessos(List<AcessoProducao> acessos) {
		this.acessos = acessos;
	}

	public Map<AcessoProducao, Boolean> getCheckedAcessos() {
		return checkedAcessos;
	}

	public void setCheckedAcessos(Map<AcessoProducao, Boolean> checkedAcessos) {
		this.checkedAcessos = checkedAcessos;
	}

	public List<AcessoProducao> getAcessosConfirmados() {
		return acessosConfirmados;
	}

	public void setAcessosConfirmados(List<AcessoProducao> acessosConfirmados) {
		this.acessosConfirmados = acessosConfirmados;
	}

	public List<SubtipoProducao> getSubtiposSelecionados() {
		return subtiposSelecionados;
	}

	public void setSubtiposSelecionados(List<SubtipoProducao> subtiposSelecionados) {
		this.subtiposSelecionados = subtiposSelecionados;
	}

	public SubtipoProducao getSubtipoSelecionado() {
		return subtipoSelecionado;
	}

	public void setSubtipoSelecionado(SubtipoProducao subtipoSelecionado) {
		this.subtipoSelecionado = subtipoSelecionado;
	}

	public Map<SubtipoProducao, List<ConsultorSubtipoProducao>> getAssociacoes() {
		return associacoes;
	}

	public void setAssociacoes(
			Map<SubtipoProducao, List<ConsultorSubtipoProducao>> associacoes) {
		this.associacoes = associacoes;
	}

	public List<ConsultorSubtipoProducao> getComissaoRemovida() {
		return comissaoRemovida;
	}

	public void setComissaoRemovida(List<ConsultorSubtipoProducao> comissaoRemovida) {
		this.comissaoRemovida = comissaoRemovida;
	}
	
	public boolean isTodos() {
		return todos;
	}

	public void setTodos(boolean todos) {
		this.todos = todos;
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
	
			
}
