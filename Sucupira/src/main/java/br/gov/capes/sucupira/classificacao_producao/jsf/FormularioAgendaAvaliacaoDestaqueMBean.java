package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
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
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.PessoaJuridica;
import br.gov.capes.sae.dao.ConsultasSAEDao;
import br.gov.capes.sae.dominio.EventoSAE;
import br.gov.capes.sae.dominio.ModalidadeSAE;
import br.gov.capes.sucupira.avaliacao.dominio.TipoComissao;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.AgendaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.ConsultorAgendaDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dto.ConsultorAgendaDestaqueDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorAgendaAvaliacaoDestaque;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class FormularioAgendaAvaliacaoDestaqueMBean extends SucupiraMBean<AgendaAvaliacaoDestaque>{
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -4204191908146065232L;
	
	
	private static final String TRANSACAO = "sucupira_manterAgendaAvaliacaoDestaque_gerenciar";
	private static final String FORM_AGENDA_DESTAQUE = "/classificacao_producao/ficha_avaliacao_destaque/formAgendaAvaliacaoDestaque.xhtml";
	private static final String LIST_AGENDA_DESTAQUE = "/classificacao_producao/ficha_avaliacao_destaque/listaAgendaAvaliacaoDestaque.xhtml";
	private static final String VIEW = "/classificacao_producao/ficha_avaliacao_destaque/viewAgendaAvaliacaoDestaque.xhtml";
	public static final String CONSULTORES = "/classificacao_producao/ficha_avaliacao_destaque/formConsultoresAgendaAvaliacaoDestaque.xhtml";
	public static final String INFORMACOES_GERAIS = "/classificacao_producao/ficha_avaliacao_destaque/formInformacoesGerais.xhtml";
	
	
	ConsultorAgendaDestaque consultorAgenda;
	
	@Inject
	private EventoIndicacaoDestaqueDao eventoIndicacaoDestaqueDao;
	
	@Inject
	private ConsultasSAEDao consultasSaeDao;
	
	@Inject
	private AreaAvaliacaoDao areaAvaliacaoDao;
	
	@Inject
	private AgendaAvaliacaoDestaqueDao agendaDestaqueDao;
	
	@EJB
	private ProcessadorAgendaAvaliacaoDestaque processador;
	
	private List<EventoIndicacaoDestaque> eventoIndicacaoDestaque;
	
	private List<AreaAvaliacao> areasAvaliacao;
	
	private List<EventoSAE> eventosSae;
	
	private List<ModalidadeSAE> tipoComissao;
	
	private Map<ConsultorAgendaDestaqueDto, Boolean> checkedConsultores;
	
	private List<ConsultorAgendaDestaqueDto> consultoresAgendaDestaque;

	private List<ConsultorAgendaDestaqueDto> consultoresSelecionados;
	
	private List<ConsultorAgendaDestaqueDto> consultoresSelecionadosRemover;
	
	List<PessoaFisica> consultoresSae;
	
	List<ConsultorAgendaDestaque> listRemover;
	
	private List<AgendaAvaliacaoDestaque> listAgendas;

	private Long idEventoIndicacao;

	private Long idAreaAvaliacao;
	
	private Long idTipoComissao;
	
	private Long idEventoSae;
	
	private Date inicioAgenda;
	
	private Date fimAgenda;
	
	private EventoIndicacaoDestaque eventoDestaque;
	
	private AreaAvaliacao areaAvaliacaoDestaque;
	
	private boolean checkEvento;
	private boolean checkArea;
	private boolean checkPeriodo;
	
	public String iniciarDados() {
		
		checkTransacao(TRANSACAO); 
		
		reset();
		iniciarOperacao();
		
		return redirect(FORM_AGENDA_DESTAQUE);
		
	}

	
	public void reset() {
		
		obj = new AgendaAvaliacaoDestaque();	
		obj.setAreaAvaliacao(new AreaAvaliacao());
		obj.setEvento(new EventoIndicacaoDestaque());
		obj.setConsultores(new ArrayList<ConsultorAgendaDestaque>());
		eventoDestaque = new EventoIndicacaoDestaque();
		areaAvaliacaoDestaque = new AreaAvaliacao();	
		consultorAgenda = new ConsultorAgendaDestaque();
		tipoComissao = new ArrayList<ModalidadeSAE>();
		eventosSae = new ArrayList<EventoSAE>();
		consultoresAgendaDestaque = new ArrayList<ConsultorAgendaDestaqueDto>();
		consultoresSelecionados = new ArrayList<ConsultorAgendaDestaqueDto>();
		consultoresSelecionadosRemover = new ArrayList<ConsultorAgendaDestaqueDto>();
		idTipoComissao = 0L;
		idEventoSae = 0L;

		listAgendas = new ArrayList<AgendaAvaliacaoDestaque>();
		checkedConsultores = new HashMap<ConsultorAgendaDestaqueDto, Boolean>();	
		consultoresSae = new ArrayList<PessoaFisica>();
		listRemover = new ArrayList<ConsultorAgendaDestaque>();

		
		inicioAgenda = null;
		fimAgenda = null;
		
		checkPeriodo = false;
		checkEvento = false;
		checkArea = false;
		
		
	}
	
	
	public void resetConsulta() {
		
		checkPeriodo = false;
		checkEvento = false;
		checkArea = false;
		inicioAgenda = null;
		fimAgenda = null;
		setPaginacao(new PaginacaoListagem(1));
				
	}
	public String cadastrar() throws DAOException, NegocioException {
		checkTransacao(TRANSACAO); 
		
		boolean isCadastro = obj.getId() == 0;
		if(isCadastro)
			preparaAgendaParaCadastro();
		else
			if(!preparaAgendaParaAlteracao())
				return "";
		
		if(!validaPeriodoAgendaComPeriodoEvendo(obj))
			return null;
		
		
		processador.salvarAgendaDestaque(obj, listRemover);
		
		addMensagemInformacao( isCadastro ? MensagensArquitetura.CADASTRADO_COM_SUCESSO : MensagensArquitetura.ALTERADO_COM_SUCESSO, "Agenda de Avaliação de Destaques");

		finalizarOperacao();
		reset();
		
		return redirect(LIST_AGENDA_DESTAQUE);	
	}
	
	private void preparaAgendaParaCadastro() {
		
		
		obj.setInicioAgenda(getInicioAgenda());
		obj.setFimAgenda(getFimAgenda());
		obj.setAreaAvaliacao(getGenericDao().findByPrimaryKey(areaAvaliacaoDestaque));
		obj.setEvento(getGenericDao().findByPrimaryKey(eventoDestaque));
		//obj.getConsultores().clear();
		
		List<ConsultorAgendaDestaque> listConsultores = new ArrayList<ConsultorAgendaDestaque>();
		
		for (ConsultorAgendaDestaqueDto consultor : consultoresSelecionados) {
			//ConsultorAgendaDestaque consultorExistente = getGenericDao().findByPrimaryKey(new ConsultorAgendaDestaque(consultor.getIdConsultor()));
			
			ConsultorAgendaDestaque consultorAssociado = new ConsultorAgendaDestaque();
			
			consultorAssociado.setAreaAvaliacao(areaAvaliacaoDestaque);
			consultorAssociado.setIdComissaoSae(idTipoComissao);
			consultorAssociado.setIdEventoAssociadoSae(idEventoSae);
			consultorAssociado.setIdPessoaSae(consultor.getIdConsultor());
			
			Pessoa p = new PessoaJuridica();
			p.setId(consultor.getIdInstituicao());
			consultorAssociado.setPessoa(p);
						
			listConsultores.add(consultorAssociado);
			
		}
		obj.setConsultores(listConsultores);
				
		
	}
	private boolean preparaAgendaParaAlteracao() throws DAOException {
		
		obj.setInicioAgenda(getInicioAgenda());
		obj.setFimAgenda(getFimAgenda());
		obj.setAreaAvaliacao(getGenericDao().findByPrimaryKey(areaAvaliacaoDestaque));
		obj.setEvento(getGenericDao().findByPrimaryKey(eventoDestaque));
		
		List<ConsultorAgendaDestaque> listConsultores = new ArrayList<ConsultorAgendaDestaque>();
		listRemover.clear();
		
		for(ConsultorAgendaDestaque obj : obj.getConsultores()) {
			boolean isConsultorSelecionao = false;
			for(ConsultorAgendaDestaqueDto c : consultoresSelecionados) {
				if(obj.getIdPessoaSae() == c.getIdConsultor()) {
					isConsultorSelecionao = true;
					break;
				}
			}
			
			if(!isConsultorSelecionao) {
				ConsultorAgendaDestaqueDto dto = new ConsultorAgendaDestaqueDto();
				dto.setIdConsultor(obj.getIdPessoaSae());
				dto.setIdInstituicao(obj.getPessoa().getId());
				dto.setEventoSae(consultasSaeDao.findEventoSAEByEventoSAE(obj.getIdEventoAssociadoSae()));
				consultoresSelecionadosRemover.add(dto);
			}
		}
		
		for (ConsultorAgendaDestaqueDto consultor : consultoresSelecionados) {
		
			ConsultorAgendaDestaque consultorAssociado = new ConsultorAgendaDestaque();
			
			if(agendaDestaqueDao.existeConsultorAgendaDestaque(consultor.getIdConsultor(), obj.getId()))
				consultorAssociado.setId(agendaDestaqueDao.findIdConsultorAgendaDestaque(consultor.getIdConsultor(), obj.getId()));
			
			consultorAssociado.setAreaAvaliacao(areaAvaliacaoDestaque);
			consultorAssociado.setIdComissaoSae(idTipoComissao);
			consultorAssociado.setIdEventoAssociadoSae(idEventoSae);
			consultorAssociado.setIdPessoaSae(consultor.getIdConsultor());
			
			Pessoa p = new PessoaJuridica();
			p.setId(consultor.getIdInstituicao());
			consultorAssociado.setPessoa(p);
						
			listConsultores.add(consultorAssociado);
			
		}
		
		obj.setConsultores(listConsultores);
		ListaMensagens lista = new ListaMensagens();
		
		for (ConsultorAgendaDestaqueDto consultor : consultoresSelecionadosRemover) {
			if(agendaDestaqueDao.existeConsultorAgendaDestaque(consultor.getIdConsultor(), obj.getId())) {
				
				ConsultorAgendaDestaque consultorAssociado = new ConsultorAgendaDestaque();
				
				consultorAssociado.setId(agendaDestaqueDao.findIdConsultorAgendaDestaque(consultor.getIdConsultor(), obj.getId()));
				consultorAssociado.setAreaAvaliacao(areaAvaliacaoDestaque);
				consultorAssociado.setIdComissaoSae(idTipoComissao);
				consultorAssociado.setIdEventoAssociadoSae(idEventoSae);
				consultorAssociado.setIdPessoaSae(consultor.getIdConsultor());
				
				Pessoa p = new PessoaJuridica();
				p.setId(consultor.getIdInstituicao());
				consultorAssociado.setPessoa(p);
				
				if(agendaDestaqueDao.isConsultorPossuiFichaPreenchida(consultorAssociado.getId(), obj.getId())) {
					if(consultor.getNomeConsultor() == null)
						consultor.setNomeConsultor(agendaDestaqueDao.getNomeConsultor(consultorAssociado.getIdPessoaSae()));
					
					if(consultor.getEventoSae() != null && !consultor.getEventoSae().getNmEvento().isEmpty())
						lista.addErro("O consultor " + consultor.getNomeConsultor() + " associado ao evento SAE " + consultor.getEventoSae().getNmEvento()
													+ " não pode ser removido, pois possui fichas preenchidas.");
					else 
						lista.addErro("O consultor " + consultor.getNomeConsultor() + " não pode ser removido, pois, possui fichas preenchidas.");
				} else {
					listRemover.add(consultorAssociado);					
				}
				
			}			
		}
		obj.getConsultores();
		if(!lista.isEmpty()){
			addMensagens(lista);
		}
		
		return lista.isEmpty();
	}
	
	public String abaConsultores() throws Exception {
		
		if(!validaAbaAgenda())
			return null;
		
		consultorAgenda = new ConsultorAgendaDestaque();
		
		obj.setEvento(eventoIndicacaoDestaqueDao.findByPrimaryKey(EventoIndicacaoDestaque.class, eventoDestaque.getId()));
		obj.setAreaAvaliacao(areaAvaliacaoDao.findAreaAvaliacao(areaAvaliacaoDestaque.getId()));
		
		if(!isAlterar()) {
			idTipoComissao = 0L;
			idEventoSae = 0L;
			consultoresAgendaDestaque.clear();
			consultoresSae.clear();
			consultoresSelecionados.clear();
		}
		
		carregaTipocomissao();
		setIdTipoComissao(tipoComissao.get(0).getId());
		carregaEventosSae();
		
		if(isAlterar()) {
			setIdEventoSae(idEventoSae);
			consultoresAgendaDestaque.clear();
			carregaConsultoresAssociados();
		}
		
		return redirect(CONSULTORES);
	}
	
	private boolean exitstAgenta(long idEventoDestaque, long idAreaAvaliacao) {
		
		return agendaDestaqueDao.existeAgenda(idEventoDestaque, idAreaAvaliacao);
	}


	public String abaAgenda() {
		
		
		return redirect(FORM_AGENDA_DESTAQUE);
	}

	public String avancarInfGerais() {
		
		if(!validaAbaConsultores())
			return null;
		consultoresSelecionados.clear();
		consultoresSelecionadosRemover.clear();
		
		for(Entry<ConsultorAgendaDestaqueDto, Boolean> consultor : checkedConsultores.entrySet()) {
			if(consultor.getValue())
				consultoresSelecionados.add(consultor.getKey());
			else
				consultoresSelecionadosRemover.add(consultor.getKey());
			
		}
		
		
		
		return redirect(INFORMACOES_GERAIS);
	}

	public String listar() {
		
		checkTransacao(TRANSACAO); 
		
		reset();
		resetConsulta();
				
		iniciarOperacao();
		
		return redirect(LIST_AGENDA_DESTAQUE);
		
	}
	
	public String consultar() throws Exception {
		checkTransacao(TRANSACAO);
		
		if(!validaFiltros())
			return null;
				
		carregarDadosListagem();
		
		if(!validaRetornoConsulta())
			return LIST_AGENDA_DESTAQUE;
		
		return redirect(LIST_AGENDA_DESTAQUE);
		
		
	}
	
	private boolean validaRetornoConsulta() {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(listAgendas.isEmpty())
			lista.addErro("Não existem dados cadastrados para a pesquisa realizada.");

		if(!lista.isEmpty()){
			addMensagens(lista);
		}
		return lista.isEmpty();
	}
	
	private boolean validaPeriodoAgendaComPeriodoEvendo(AgendaAvaliacaoDestaque agenda) {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(agenda.getInicioAgenda().getTime() <= agenda.getEvento().getFimIndicacao().getTime())
			lista.addErro("A data de início da agenda deve ser posterior à data de término do período de indicação dos destaques do evento.");

		if(!lista.isEmpty()){
			addMensagens(lista);
		}
		return lista.isEmpty();
	}
	private boolean validaFiltros() {
		ListaMensagens lista = new ListaMensagens();
		
		if (checkEvento && eventoDestaque.getId() <= 0)
    		lista.addErro("Evento de Indicação de Destaques: Campo selecionado deve ser de preenchimento obrigatório.");
    	
    	if (checkArea && areaAvaliacaoDestaque.getId() <= 0)
    		lista.addErro("Área de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
    	
    	if(checkPeriodo && (inicioAgenda == null || fimAgenda == null))
    		lista.addErro("Data inicial e data Final: Campo selecionado deve ser de preenchimento obrigatório.");
    	
    	if(checkPeriodo)
    		ValidatorUtil.validaOrdemTemporalDatas(inicioAgenda, fimAgenda, true, "Período", lista);

		if(!lista.isEmpty()){
			addMensagens(lista);
		}
		
		return lista.isEmpty();
	}


	public String preAlterar(AgendaAvaliacaoDestaque agenda) {
		
		reset();
		carregaDadosAgenda(agenda);

		
	return redirect(FORM_AGENDA_DESTAQUE);
		
	}
	
	private void carregaDadosAgenda(AgendaAvaliacaoDestaque agenda) {
		obj = getGenericDao().findByPrimaryKey(agenda);
		
		eventoDestaque = obj.getEvento();
		areaAvaliacaoDestaque = obj.getAreaAvaliacao();
		inicioAgenda = obj.getInicioAgenda();
		fimAgenda = obj.getFimAgenda();
		idEventoIndicacao = eventoDestaque.getId();
		idAreaAvaliacao = areaAvaliacaoDestaque.getId();
		
		if(!obj.getConsultores().isEmpty()) {
			idTipoComissao = obj.getConsultores().get(0).getIdComissaoSae();
			idEventoSae = obj.getConsultores().get(0).getIdEventoAssociadoSae();
		}
		
	}


	public String remover(AgendaAvaliacaoDestaque agenda) throws Exception {
		
		checkTransacao(TRANSACAO);
		obj = getGenericDao().findByPrimaryKey(agenda);
		processador.remover(obj);
		addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Agenda de Avaliação de Destaques");
		
		return consultar();
		
	}
	
	public String visualizar() {
		
		return "";
	}
	
	private boolean validaConsulta(){
    	ListaMensagens lista = new ListaMensagens();
    	
    	ValidatorUtil.validateRequired(this.eventoDestaque, "Evento de indicação de destaques", lista);
    	ValidatorUtil.validateRequired(this.areaAvaliacaoDestaque, "Área de Avaliação", lista);
    	
    	addMensagens(lista);
		
		return lista.isEmpty();
		
    }
	
	private boolean validaAbaAgenda (){
		
    	ListaMensagens lista = new ListaMensagens();
    	
    	ValidatorUtil.validateRequired(this.eventoDestaque, "Evento de indicação de destaques", lista);
    	ValidatorUtil.validateRequired(this.areaAvaliacaoDestaque, "Area Avaliação", lista);
    	ValidatorUtil.validateCampoDate(this.inicioAgenda, "Data de Início da Agenda", lista);
    	ValidatorUtil.validateCampoDate(this.fimAgenda, "Data de Fim da Agenda", lista);
    	ValidatorUtil.validaOrdemTemporalDatas(inicioAgenda, fimAgenda, true, "Data Fim da Agenda", lista);
    	if(!ValidatorUtil.isEmpty(eventoDestaque.getId()) && !ValidatorUtil.isEmpty(areaAvaliacaoDestaque.getId()))
	    	if(exitstAgenta(eventoDestaque.getId(), areaAvaliacaoDestaque.getId()) && !isAlterar()) {
	    		lista.addErro("Já existe uma Agenda para este Evento e Área de Avaliação");
				
			}
    	addMensagens(lista);
		
		return lista.isEmpty();
    }
	
	private boolean validaAbaConsultores() {
		
		ListaMensagens lista = new ListaMensagens();
    	
    	ValidatorUtil.validateRequired(this.idTipoComissao, "Tipo de Comissão", lista);
    	ValidatorUtil.validateRequired(this.idEventoSae, "Evento Associado SAE", lista);
    	if(!checkedConsultores.containsValue(Boolean.TRUE) || checkedConsultores == null)
			lista.addErro("É necessário selecionar pelo menos um Consultor Associado.");
    	
    	addMensagens(lista);
		
		return lista.isEmpty();
		
		
	}
	
	
	
	public List<ModalidadeSAE> getModalidadesSae(Long idEvento) throws DAOException, Exception{
		return consultasSaeDao.findTipoComissaoByEventoModalidadeSAE(idEvento, null);
		
	}

	public List<EventoIndicacaoDestaque> getEventoIndicacaoDestaque() {
		return eventoIndicacaoDestaque;
	}


	public void setEventoIndicacaoDestaque(List<EventoIndicacaoDestaque> eventoIndicacaoDestaque) {
		this.eventoIndicacaoDestaque = eventoIndicacaoDestaque;
	}


	public List<AreaAvaliacao> getAreaAvaliacao() {
		return areasAvaliacao;
	}


	public void setAreaAvaliacao(List<AreaAvaliacao> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}


	public Date getInicioAgenda() {
		return inicioAgenda;
	}


	public void setInicioAgenda(Date inicioAgenda) {
		this.inicioAgenda = inicioAgenda;
	}


	public Date getFimAgenda() {
		return fimAgenda;
	}


	public void setFimAgenda(Date fimAgenda) {
		this.fimAgenda = fimAgenda;
	}

	public Long getIdEventoIndicacao() {
		return idEventoIndicacao;
	}


	public void setIdEventoIndicacao(Long idEventoIndicacao) {
		this.idEventoIndicacao = idEventoIndicacao;
	}
	
	public Long getIdAreaAvaliacao() {
		return idAreaAvaliacao;
	}

	public void setIdAreaAvaliacao(Long idAreaAvaliacao) {
		this.idAreaAvaliacao = idAreaAvaliacao;
	}

	public EventoIndicacaoDestaque getEventoDestaque() {
		return eventoDestaque;
	}

	public void setEventoDestaque(EventoIndicacaoDestaque eventoDestaque) {
		this.eventoDestaque = eventoDestaque;
	}

	public void setAreasAvaliacao(List<AreaAvaliacao> areasAvaliacao) {
		this.areasAvaliacao = areasAvaliacao;
	}

	public Collection<SelectItem> getEventosIndicacaoDestaque() throws Exception {
		return toSelectItens(eventoIndicacaoDestaqueDao.findAll(EventoIndicacaoDestaque.class, "nome", "ASC"), "id", "nome");
	}

	public Collection<SelectItem> getAreasAvaliacao() throws Exception{
		return toSelectItens(areaAvaliacaoDao.findAll(AreaAvaliacao.class, "nome", "ASC"), "id", "nome");
	}
	
	public void carregaTipocomissao() throws Exception {
		tipoComissao = consultasSaeDao.findTipoComissaoByIdModalidadeSAE(TipoComissao.TIPO_AVALIACAO_QUALITATIVA);
	}
	
	public Collection<SelectItem> getTiposComissao() throws Exception{
		if(tipoComissao != null)
			return toSelectItens(tipoComissao, "id", "nmModalidade");
		
		return new ArrayList<SelectItem>();
	}

	
	public void carregaConsultoresAssociados() throws Exception{
		if(idEventoSae != null && idEventoSae > 0) {
			List<PessoaFisica> consultoresSae = consultasSaeDao.findConsultoresByIdEvento(idEventoSae);
		
			carregaConsutoresAgendaDestaque(consultoresSae);
		}
		
	}
	
	public void carregaConsutoresAgendaDestaque(List<PessoaFisica> consultoresSae) {
		
		checkedConsultores.clear();
		consultoresAgendaDestaque.clear();
		
		if (ValidatorUtil.isNotEmpty(consultoresSae)) {
			List<ConsultorAgendaDestaqueDto> listPessoas = agendaDestaqueDao.findConsultoresByIdsPessoaSAE(SucupiraUtil.getIdsObjetos(consultoresSae));
			for (ConsultorAgendaDestaqueDto consultorAgendaDestaqueDto : listPessoas) {
								
				if(existeConsultorAgendaDestaque(consultorAgendaDestaqueDto.getIdConsultor(), obj.getId())) {
					consultoresAgendaDestaque.add(consultorAgendaDestaqueDto);
					checkedConsultores.put(consultorAgendaDestaqueDto, true);
				}
				else {
					consultoresAgendaDestaque.add(consultorAgendaDestaqueDto);
					checkedConsultores.put(consultorAgendaDestaqueDto, false);
				}
	
			}
		}
	}
	
	private boolean existeConsultorAgendaDestaque(long idConsultor, long idAgenda) {
		return agendaDestaqueDao.existeConsultorAgendaDestaque(idConsultor, idAgenda);
	}


	public void carregarDadosListagem() {
		
		if(getPaginacao() == null) {
			setPaginacao(new PaginacaoListagem(1));
		}
		
		listAgendas = agendaDestaqueDao.findAllAgendasDestaque(checkEvento ? eventoDestaque.getId() : 0, 
																	checkArea ? areaAvaliacaoDestaque.getId() : 0, 
																		checkPeriodo ? inicioAgenda : null, 
																				checkPeriodo ? fimAgenda : null, getPaginacao());
		
	}
	
	
	public void carregaEventosSae() throws Exception {
		if(ValidatorUtil.isNotEmpty(getTiposComissao())){
			eventosSae = consultasSaeDao.findEvetosSAEByAreaAvaliacaoTipoComissao(areaAvaliacaoDestaque.getId(), idTipoComissao, false);
		}
	}
	public Collection<SelectItem> getEventosSae() throws Exception{
		if(eventosSae != null)
			return toSelectItens(eventosSae, "id", "nmEvento");
		return new ArrayList<SelectItem>();
		
		//return toSelectItens(consultasSaeDao.findEvetosSAEByAreaAvaliacaoTipoComissao(areaAvaliacaoDestaque.getId(), 7, false), "id", "nmEvento");
	}
	
	

	
	public String getPeriodo() {
		
		String dataInicial = CalendarUtil.format(this.inicioAgenda, "dd/MM/yyyy");
		String dataFinal = CalendarUtil.format(this.fimAgenda, "dd/MM/yyyy");
		
		return dataInicial + " a " + dataFinal;
	}


	public ConsultorAgendaDestaque getConsultorAgenda() {
		return consultorAgenda;
	}

	public void setConsultorAgenda(ConsultorAgendaDestaque consultorAgenda) {
		this.consultorAgenda = consultorAgenda;
	}


	public Long getIdTipoComissao() {
		return idTipoComissao;
	}


	public void setIdTipoComissao(Long idTipoComissao) {
		this.idTipoComissao = idTipoComissao;
	}


	public Long getIdEventoSae() {
		return idEventoSae;
	}


	public void setIdEventoSae(Long idEventoSae) {
		this.idEventoSae = idEventoSae;
	}


	public AreaAvaliacao getAreaAvaliacaoDestaque() {
		return areaAvaliacaoDestaque;
	}


	public void setAreaAvaliacaoDestaque(AreaAvaliacao areaAvaliacaoDestaque) {
		this.areaAvaliacaoDestaque = areaAvaliacaoDestaque;
	}


	public List<ConsultorAgendaDestaqueDto> getConsultores() {
		return consultoresAgendaDestaque;
	}


	public void setConsultores(List<ConsultorAgendaDestaqueDto> consultores) {
		this.consultoresAgendaDestaque = consultores;
	}


	public void setEventosSae(List<EventoSAE> eventosSae) {
		this.eventosSae = eventosSae;
	}


	public Map<ConsultorAgendaDestaqueDto, Boolean> getCheckedConsultores() {
		return checkedConsultores;
	}


	public void setCheckedConsultores(Map<ConsultorAgendaDestaqueDto, Boolean> checkedConsultores) {
		this.checkedConsultores = checkedConsultores;
	}

	public List<ConsultorAgendaDestaqueDto> getConsultoresSelecionados() {
		return consultoresSelecionados;
	}


	public void setConsultoresSelecionados(List<ConsultorAgendaDestaqueDto> consultoresSelecionados) {
		this.consultoresSelecionados = consultoresSelecionados;
	}


	public List<AgendaAvaliacaoDestaque> getListAgendas() {
		return listAgendas;
	}


	public void setListAgendas(List<AgendaAvaliacaoDestaque> listAgendas) {
		this.listAgendas = listAgendas;
	}


	public List<PessoaFisica> getConsultoresSae() {
		return consultoresSae;
	}


	public void setConsultoresSae(List<PessoaFisica> consultoresSae) {
		this.consultoresSae = consultoresSae;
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
	public List<ConsultorAgendaDestaque> getListRemover() {
		return listRemover;
	}


	public void setListRemover(List<ConsultorAgendaDestaque> listRemover) {
		this.listRemover = listRemover;
	}

	
}
