package br.gov.capes.sucupira.qualis.jsf;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CollectionUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.factory_dominio.facade.FacadeFabricaDominio;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sucupira.qualis.dao.ClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.ComissaoClientelaQualisDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.ClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.ComissaoClientelaQualis;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorClientelaQualis;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve a manutenção das clientelas do qualis.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ClientelaQualisMBean extends SucupiraMBean<ClientelaQualis>{
	
	private final static String TRANSACAO = "qualis_manutencaoClientela_gerenciar";
	
	private static final String FORM_CADASTRAR = "/gestao_qualis/clientelaQualis/formClientelaQualis";
	
	private static final String FORM_CONSULTORES = "/gestao_qualis/clientelaQualis/formConsultores";
	
	private static final String FORM_RESUMO = "/gestao_qualis/clientelaQualis/formInfoClientelaQualis";
	
	private final static String LISTAGEM = "/gestao_qualis/clientelaQualis/listaClientelaQualis";
	
	private final static String VISUALIZAR = "/gestao_qualis/clientelaQualis/viewClientelaQualis";
	
	@EJB
	private ProcessadorClientelaQualis processador;
	
	/** Indica a alteração e o cadastro de clientela. */
	private boolean alterar, cadastrar;
	
	/** Indica o tipo de comissão. */
	private long idTipoComissao;
	
	/** Indica o nome do tipo de comissão. */
	private String tipoComissao;
	
	/** Indica o nome do evento SAE. */
	private String eventoSAE;
	
	/** Armazena em uma lista os eventos SAE. */
	private List<EventoSAE> listaEventosSAE;
	
	/** Armazena os consultores que foram selecionados no cadastro/alteração da clientela. */
	private Map<RelacionamentoPessoa, Boolean> checkedConsultores;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private AreaAvaliacao area;
	
	/** Indica o período de inicio utilizado na consulta. */
	private Date dataInicio;
	
	/** Indica o período de fim utilizado na consulta. */
	private Date dataFim;
	
	/** Indica se a consulta é pelo evento de classificação da clientela. */
	private boolean checkEvento;
	
	/** Indica se a consulta é pela área de avaliação da clientela. */
	private boolean checkArea;
	
	/** Indica se a consulta é pelo período de vigência da clientela. */
	private boolean checkPeriodo;
	
	/** Indica as clientelas do qualis encontradas na consulta. */
	private List<ClientelaQualis> clientelas;
	
	/**
	 * Construtor padrão.
	 */
	public ClientelaQualisMBean(){
		reset();
		resetConsulta();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new ClientelaQualis();
		obj.inicializaDados();
		
		idTipoComissao = 0;
		eventoSAE = new String();
		
		listaEventosSAE = new ArrayList<EventoSAE>();
		
		checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
	}
	
	/**
	 * Inicializa os objetos da consulta.
	 */
	private void resetConsulta(){
		checkEvento = false;
		checkArea = false;
		checkPeriodo = false;
		
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		dataInicio = null;
		dataFim = null;
		
		clientelas = new ArrayList<ClientelaQualis>();
	
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	private void resetAbaConsultores(){
		if(!isAlterar()){
			idTipoComissao = 0;
			obj.setIdEventoSAE(0L);
			checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
			listaEventosSAE = new ArrayList<EventoSAE>();
		}
	}
	
	/**
	 * Responsável por redirecionar para o cadastro de clientela do qualis.
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		reset();
		resetConsulta();
		
		setCadastrar(true);
		return redirect(FORM_CADASTRAR);
	}
	
	/**
	 * Responsável por recuperar os dados de uma determinada clientela.
	 * 
	 * @param clientela	
	 * @throws DAOException
	 */
	private void recuperarClientela(ClientelaQualis clientela) throws DAOException{
		obj = getGenericDao().findByPrimaryKey(clientela);
		
		obj.setComissao(getGenericDao().findByField(ComissaoClientelaQualis.class, "clientela.id", obj.getId()));
		
		eventoSAE = getDao(ConsultasSAEDao.class).findNomeEventoByEventoSAE(obj.getIdEventoSAE());
		idTipoComissao = FacadeFabricaDominio.getFabricaAvaliacao().newTipoComissao().getTipoQualis();
		tipoComissao = FacadeFabricaDominio.getFabricaAvaliacao().newTipoComissao().getTituloComissaoQualis(idTipoComissao); 
	}	
	
	/**
	 * Método que verifica se uma pessoa listada na comissão é coordenador de área ou adjunto 
	 * e retorna o texto para preenchimento na listagem
	 * @param idPessoa
	 * @return
	 */
	public String isCoordenadorArea(long idPessoa){
		if(ValidatorUtil.isNotEmpty(obj.getArea().getCoordenador()) && idPessoa == obj.getArea().getCoordenador().getId())
			return " (Coordenador de Área)";
		else if(ValidatorUtil.isNotEmpty(obj.getArea().getAdjunto()) && idPessoa == obj.getArea().getAdjunto().getId())
			return " (Coordenador Adjunto de Programas Acadêmicos)";
		else if(ValidatorUtil.isNotEmpty(obj.getArea().getAdjuntoProfissional()) && idPessoa == obj.getArea().getAdjuntoProfissional().getId())					
			return " (Coordenador Adjunto de Programas Profissionais)";			
		
		return "";
	}
	
	/**
	 * Responsável por redirecionar para a página de alteração da clientela.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar(ClientelaQualis clientela) throws DAOException{
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		
		reset();
		setAlterar(true);
		
		recuperarClientela(clientela);
		
		listaEventosSAE = getDao(ConsultasSAEDao.class).findEvetosSAEByAreaAvaliacaoTipoComissao(obj.getArea().getId(), idTipoComissao, false);
		
		listarConsultoresEvento();
		
		return redirect(FORM_CADASTRAR);
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem.
	 * 
	 * @return
	 */
	public String listar(){
		checkTransacao(TRANSACAO);
		reset();
		resetConsulta();
		return redirect(LISTAGEM);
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
	 * Responsável por redirecionar para a página dos dados gerais da clientela.
	 * 
	 * @return
	 */
	public String voltarDadosGerais(){
		return redirect(FORM_CADASTRAR);
	}
	
	/**
	 * Responsável por redirecionar para a página dos consultores.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String avancarConsultores() throws DAOException{
		if(!validateDadosEventos())
			return null;
		
		obj.setEvento(getGenericDao().findByPrimaryKey(obj.getEvento()));
		obj.setArea(getGenericDao().findByPrimaryKey(obj.getArea()));
		resetAbaConsultores();
				
		return voltarConsultores();
	}
	
	/**
	 * Responsável por redirecionar para a página dos consultores.
	 * 
	 * @return
	 */
	public String voltarConsultores(){
		return redirect(FORM_CONSULTORES);
	}
	
	/**
	 * Responsável por redirecionar para a página de informações gerais.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String avancarResumo() throws DAOException, ConfiguracaoAmbienteException{
		if(!validateConsultores())
			return null;
		
		eventoSAE = getDao(ConsultasSAEDao.class).findNomeEventoByEventoSAE(obj.getIdEventoSAE());
		tipoComissao = FacadeFabricaDominio.getFabricaAvaliacao().newTipoComissao().getTituloComissaoQualis(idTipoComissao);
		
		return redirect(FORM_RESUMO);
	}
	
	public void selecionaEventoClassificacaoConsulta() throws DAOException{
		if(ValidatorUtil.isEmpty(evento)){
			evento = new EventoClassificacao();
		}
	}
	
	/**
	 * Responsável por selecionar o evento de classificação.
	 * 
	 * @param e
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void selecionaEventoClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		obj.setArea(new AreaAvaliacao());
		listaEventosSAE = new ArrayList<EventoSAE>();
		checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
	}
	
	/**
	 * Responsável por selecionar o tipo de comissão da clientela.
	 * 
	 * @param e
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public void selecionaTipoComissao(ValueChangeEvent e) throws DAOException, ConfiguracaoAmbienteException{
		Long idComissao = (Long)e.getNewValue();
		
		if(idComissao != null){
			obj.setIdEventoSAE(0L);
			idTipoComissao = idComissao;
		} 
		
		listaEventosSAE = getDao(ConsultasSAEDao.class).findEvetosSAEByAreaAvaliacaoTipoComissao(obj.getArea().getId(), idTipoComissao, false);
		checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
	}
	
	/**
	 * Responsável por selecionar o Evento SAE associado a clientela.
	 * 
	 * @param e
	 * @throws DAOException 
	 */
	public void selecionaEventoSAE(ValueChangeEvent e) throws DAOException{
		Long idEvento = (Long)e.getNewValue();
		if(idEvento != null){
			obj.setIdEventoSAE(idEvento);
			listarConsultoresEvento();
		}else
			checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
	}
	
	/**
	 * Responsável por listar os consultores associados a um evento do sae.
	 * 
	 * @throws DAOException
	 */
	public void listarConsultoresEvento() throws DAOException{
		
		if(obj.getIdEventoSAE() != 0){
			checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
			
			List<ComissaoClientelaQualis> consultoresClientela = getDao(ComissaoClientelaQualisDao.class).findByClientela(obj.getId());
			
			long idEventoConsultores = 0;
			if (consultoresClientela != null && !consultoresClientela.isEmpty()){
				idEventoConsultores = consultoresClientela.get(0).getClientela().getIdEventoSAE();
			}
			
			if (obj.getIdEventoSAE() == idEventoConsultores){
				List<RelacionamentoPessoa> listaConsultoresClientela = new ArrayList<RelacionamentoPessoa>();
				if (!consultoresClientela.isEmpty()){
					List<PessoaFisica> lista = new ArrayList<PessoaFisica>();
					for(ComissaoClientelaQualis cr : consultoresClientela)
						lista.add((PessoaFisica) cr.getRelacionamento().getSubPapel().getPessoa());
					
					listaConsultoresClientela = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(lista),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
					
				}

				for(ComissaoClientelaQualis c : consultoresClientela)
					if(listaConsultoresClientela.contains(c.getRelacionamento()))
						checkedConsultores.put(listaConsultoresClientela.get(listaConsultoresClientela.indexOf(c.getRelacionamento())), c.isAcessoClientela());
			}
			
			List<PessoaFisica> consultoresSae = getDao(ConsultasSAEDao.class).findConsultoresByIdEvento(obj.getIdEventoSAE());
			List<RelacionamentoPessoa> listaConsultoresSae = null;
			
			if (ValidatorUtil.isNotEmpty(consultoresSae))
				listaConsultoresSae = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae),TipoPapelPessoa.CONSULTOR,TipoPapelPessoa.REFERENCIA_CONSULTOR,TipoRelacionamentoPessoa.CONSULTORIA);
			
			for(RelacionamentoPessoa r : listaConsultoresSae){
				if(!checkedConsultores.containsKey(r))
					checkedConsultores.put(r, false);
			}
		}else
			checkedConsultores = new HashMap<RelacionamentoPessoa, Boolean>();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos na tela dos eventos.
	 * 
	 * @return
	 */
	private boolean validateDadosEventos(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getEvento(), "Evento de Classificação", lista);
		ValidatorUtil.validateRequired(obj.getArea(), "Área de Avaliação", lista);
		ValidatorUtil.validateRequired(obj.getDataInicial(), "Data Inicial", lista);
		ValidatorUtil.validateRequired(obj.getDataFinal(), "Data Final", lista);
		
		if(obj.getDataInicial() != null && obj.getDataFinal() != null)
			ValidatorUtil.validaOrdemTemporalDatas(obj.getDataInicial(), obj.getDataFinal(), true, "Período", lista);
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos na tela dos consultores.
	 * 
	 * @return
	 */
	private boolean validateConsultores(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(idTipoComissao, "Tipo de Comissão", lista);
		ValidatorUtil.validateRequired(obj.getIdEventoSAE(), "Evento", lista);
		
		if(!checkedConsultores.containsValue(Boolean.TRUE))
			lista.addErro("É necessário selecionar pelo menos um consultor.");
		
		if(!lista.isEmpty())
			addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar uma clientela do Qualis.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validateDadosEventos() || !validateConsultores())
				return null;
			
			List<RelacionamentoPessoa> consultores = new ArrayList<RelacionamentoPessoa>();
			for(Entry<RelacionamentoPessoa, Boolean> c : checkedConsultores.entrySet())
				if(c.getValue())
					consultores.add(c.getKey());
			
			processador.cadastrar(obj, consultores);
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Agenda/Clientela Qualis");
			
			finalizarOperacao();
			
			if(ValidatorUtil.isEmpty(clientelas))
				return listar();
			else
				return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por cadastrar uma clientela do Qualis.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validateDadosEventos() || !validateConsultores())
				return null;
			
			processador.alterar(obj, checkedConsultores);
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Agenda/Clientela Qualis");
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por realizar a consulta das clientelas do qualis.
	 * 
	 * @return
	 */
	public String consultar(){
		Long idArea = null;
		Date dataInicial = null;
		Date dataFinal = null;
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);

		if(checkArea){
			ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Avaliação", erros);
			idArea = area.getId();
		}
		
		if(checkPeriodo){
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			sdf.setLenient(false);
			Date inicio = null;
			
			try {
				inicio = sdf.parse("02/01/1900");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			
			if(dataInicio == null || dataFim == null || dataInicio.before(inicio) || dataFim.before(inicio) )
				erros.addErro("%s: Campo Selecionado deve ser de preenchimento obrigatório ou a data informada é inválida.", "Período");
			
			if(dataInicio != null && dataFim != null)
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Período", erros);
			
			dataInicial = dataInicio;
			dataFinal = dataFim;
		}

		if(!erros.isEmpty()){
			addMensagens(erros);
			return LISTAGEM;
		}
		
		getPaginacao().setPaginaAtual(1);
		
		clientelas = getDao(ClientelaQualisDao.class).findGeral(evento.getId(), idArea, dataInicial, dataFinal, getPaginacao());

		if(ValidatorUtil.isEmpty(clientelas))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por visualizar uma clientela do qualis.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String visualizar(ClientelaQualis clientela) throws DAOException{
		checkTransacao(TRANSACAO);
		recuperarClientela(clientela);
		return redirect(VISUALIZAR);
	}
	
	/**
	 * Responsável por remover uma clientela do qualis.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String remover(ClientelaQualis clientela) throws DAOException{
		try {
			checkTransacao(TRANSACAO);
			
			iniciarOperacao();
			
			processador.remover(getGenericDao().findByPrimaryKey(clientela));
			
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Agenda/Clientela Qualis");
			
			finalizarOperacao();
			
			return consultar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public List<ComissaoClientelaQualis> getConsultoresAssociados(){
		List<ComissaoClientelaQualis> consultoresAssociados = new ArrayList<ComissaoClientelaQualis>();
		
		if(ValidatorUtil.isNotEmpty(obj.getComissao())){
			for(ComissaoClientelaQualis c : obj.getComissao())
				if(c.isAcessoClientela())
					consultoresAssociados.add(c);
		}
		
		return consultoresAssociados;
	}
	
	public Collection<SelectItem> getEventosClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosClassificacaoAtivos(), "id", "nome");
	}
	
	public Collection<SelectItem> getEventosClassificacaoConsulta() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findAllEventosClassificacao(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação associadas a um evento de classificação.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() throws DAOException, Exception{
		return toSelectItens(getDao(FaseEventoAreaDao.class).findAreasByEvento(obj.getEvento().getId()), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação ativas.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreas() throws DAOException, Exception{
		return toSelectItens(getDao(FaseEventoAreaDao.class).findAreasByEvento(evento.getId()), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todos os Eventos registrados no SAE para o tipo de comissão
	 * 
	 * @return
	 * @throws DAOException
	 */
	public Collection<SelectItem> getEventosSAE() throws DAOException{
		return toSelectItens(listaEventosSAE, "id", "nmEvento");
	}
	
	/**
	 * Responsável por recuperar todos os tipos de etapas de avaliação disponivéis para cursos novos
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getTiposComissao() throws Exception {
		List<Long> l = new ArrayList<Long>();
		l.add(FacadeFabricaDominio.getFabricaAvaliacao().newTipoComissao().getTipoQualis());
		return toSelectItens(getDao(ConsultasSAEDao.class).findModalidadeSAEByMoodalidadesSAE(l), "id", "nmModalidade");
	}
	
	/**
	 * Recupera todos os consultores associados ao evento.
	 * 
	 * @return
	 */
	public List<RelacionamentoPessoa> getConsultores(){
		if(ValidatorUtil.isNotEmpty(checkedConsultores))
			return CollectionUtil.toList(checkedConsultores.keySet());
		return new ArrayList<RelacionamentoPessoa>();
	}
	
	/**
	 * Recupera apenas os consultores selecionados.
	 * 
	 * @return
	 */
	public List<RelacionamentoPessoa> getConsultoresSelecionados(){
		List<RelacionamentoPessoa> consultores = new ArrayList<RelacionamentoPessoa>();
		if(ValidatorUtil.isNotEmpty(checkedConsultores)){
			for(Entry<RelacionamentoPessoa, Boolean> e : checkedConsultores.entrySet())
				if(e.getValue())
					consultores.add(e.getKey());
			return consultores;
		}
		return new ArrayList<RelacionamentoPessoa>();
	}
	
	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
		this.cadastrar = !alterar;
	}

	public boolean isCadastrar() {
		return cadastrar;
	}

	public void setCadastrar(boolean cadastrar) {
		this.cadastrar = cadastrar;
		this.alterar = !cadastrar;
	}

	public long getIdTipoComissao() {
		return idTipoComissao;
	}

	public void setIdTipoComissao(long idTipoComissao) {
		this.idTipoComissao = idTipoComissao;
	}

	public String getTipoComissao() {
		return tipoComissao;
	}

	public void setTipoComissao(String tipoComissao) {
		this.tipoComissao = tipoComissao;
	}

	public String getEventoSAE() {
		return eventoSAE;
	}

	public void setEventoSAE(String eventoSAE) {
		this.eventoSAE = eventoSAE;
	}

	public List<EventoSAE> getListaEventosSAE() {
		return listaEventosSAE;
	}

	public void setListaEventosSAE(List<EventoSAE> listaEventosSAE) {
		this.listaEventosSAE = listaEventosSAE;
	}

	public Map<RelacionamentoPessoa, Boolean> getCheckedConsultores() {
		return checkedConsultores;
	}

	public void setCheckedConsultores(
			Map<RelacionamentoPessoa, Boolean> checkedConsultores) {
		this.checkedConsultores = checkedConsultores;
	}

	public List<ClientelaQualis> getClientelas() {
		return clientelas;
	}

	public void setClientelas(List<ClientelaQualis> clientelas) {
		this.clientelas = clientelas;
	}

	public boolean isCheckEvento() {
		return checkEvento;
	}

	public void setCheckEvento(boolean checkEvento) {
		this.checkEvento = checkEvento;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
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

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

}