package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.componente.ControladorPaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.SucupiraUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.RelacionamentoPessoaDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.PessoaFisica;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;
import br.gov.capes.corporativo.dominio.TipoRelacionamentoPessoa;
import br.gov.capes.sucupira.classificacao_producao.dao.AgendaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaAvaliacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.FichaDestaquePreenchidaDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.AgendaAvaliacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.FichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoSituacaoFichaDestaquePreenchida;
import br.gov.capes.sucupira.classificacao_producao.dto.ConsultorAgendaDestaqueDto;
import br.gov.capes.sucupira.classificacao_producao.dto.FichaDestaquePreenchidaDto;
import br.gov.capes.sucupira.classificacao_producao.negocio.ProcessadorFichaDestaquePreenchida;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;


@Named
@SessionScoped
public class listagemDesbloqueioFichaAvaliacaoDestaqueMBean extends SucupiraMBean<AgendaAvaliacaoDestaque> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7720574993900324254L;

	private final static String TRANSACAO = "sucupira_desbloquearFichaAvaliacaoDestaque_gerenciar";
	private static final String LISTAGEM = "/classificacao_producao/ficha_avaliacao_destaque/listaDesbloqueioFichaAvaliacaoDestaque.xhtml";
	
	@Inject
    private ControladorPaginacaoListagem componentePaginacao;

	@Inject
	private EventoIndicacaoDestaqueDao eventoIndicacaoDestaqueDao;

	@Inject
	private AreaAvaliacaoDao areaAvaliacaoDao;
	
	@Inject
	private FichaAvaliacaoDestaqueDao fichaDestaqueDao;
	
	@Inject
	private FichaDestaquePreenchidaDao  fichaDestaquePreenchidaDao;
	
	@Inject
	private AgendaAvaliacaoDestaqueDao agendaDestaqueDao;

	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@EJB
	private ProcessadorFichaDestaquePreenchida processadorFichaDestaquePreenchida;
	

	private Long idEventoIndicacao;
	private Long idAreaAvaliacao;
	private EventoIndicacaoDestaque eventoDestaque;
	private AreaAvaliacao areaAvaliacaoDestaque;
	private Long idEventoSae;
	
	private TipoSituacaoFichaDestaquePreenchida tipoSituacaoFichaDestaquePreenchida;
	
	private ConsultorAgendaDestaqueDto consultorAssociado;

	private List<ConsultorAgendaDestaqueDto> consultoresAssociados;
	
	private List<FichaDestaquePreenchidaDto> listParaBloqueioEDesbloqueio;
	
	private FichaDestaquePreenchida fichaPreenchida;
	
	private boolean checkEvento;
	private boolean checkArea;
	private boolean checkSituacao;
	private boolean checkConsultor;
	
	private long filtroIdEvento;
	private long filtroIdArea;
	private long filtroIdSituacao;
	private long filtroIdPessoaConsultor;
	
	private String descricaoColunaTitulo;
	private boolean exibeColunaAutor;
	private boolean exibeColunaDocente;




	public String iniciarDados() {
		checkTransacao(TRANSACAO);

		reset();
		iniciarOperacao();
		return redirect(LISTAGEM);
	}

	private void reset() {
		
		obj = new AgendaAvaliacaoDestaque();
		idAreaAvaliacao = 0L;
		idEventoIndicacao = 0L;
		idEventoSae = 0L;
		tipoSituacaoFichaDestaquePreenchida = new TipoSituacaoFichaDestaquePreenchida();
		consultorAssociado = new ConsultorAgendaDestaqueDto();
		eventoDestaque = new EventoIndicacaoDestaque();
		areaAvaliacaoDestaque = new AreaAvaliacao();

				
		consultoresAssociados = new ArrayList<ConsultorAgendaDestaqueDto>();
		listParaBloqueioEDesbloqueio = new ArrayList<FichaDestaquePreenchidaDto>();
		
		checkEvento = true;
		checkArea = true;
		checkSituacao = false;
		checkConsultor = false;
		
		filtroIdEvento = 0;
		filtroIdArea = 0;
		filtroIdSituacao = 0;
		filtroIdPessoaConsultor = 0;
		
		descricaoColunaTitulo = "";
	}
	
	private boolean validaFiltros() {
		ListaMensagens lista = new ListaMensagens();
		
		if ((checkEvento && filtroIdEvento <= 0) || (!checkEvento && filtroIdEvento <= 0))
    		lista.addErro("Evento de Indicação de Destaques: Campo selecionado deve ser de preenchimento obrigatório.");
    	
    	if ((checkArea && filtroIdArea <= 0) || (!checkArea && filtroIdArea <= 0))
    		lista.addErro("Area de Avaliação: Campo selecionado deve ser de preenchimento obrigatório.");
    	
    	if (checkSituacao && filtroIdSituacao <= 0)
    		lista.addErro("Tipo de Situação: Campo selecionado deve ser de preenchimento obrigatório.");
    	
    	if (checkConsultor && filtroIdPessoaConsultor <= 0)
    		lista.addErro("Consultor Associado: Campo selecionado deve ser de preenchimento obrigatório.");

		if(!lista.isEmpty()){
			addMensagens(lista);
		}
		
		return lista.isEmpty();
	}

	
	public String consultar() {
		checkTransacao(TRANSACAO);
		
		componentePaginacao.setPaginacao(new PaginacaoListagem(1));
		
		if(!validaFiltros())
			return null;
		
		carregaDadosAgenda();

		carregaProducoesParaDesbloqueio();
		
		if(!validaRetornoConsulta())
			return LISTAGEM;
		
		return redirect(LISTAGEM);
		
		
		
	}
	
	private boolean validaRetornoConsulta() {
		
		ListaMensagens lista = new ListaMensagens();
		
		if(listParaBloqueioEDesbloqueio.isEmpty())
			lista.addWarning("Não existem dados cadastrados para a pesquisa realizada.");

		if(!lista.isEmpty()){
			addMensagens(lista);
		}
		return lista.isEmpty();
	}
	
	public String alterar(FichaDestaquePreenchidaDto ficha) throws DAOException {
		checkTransacao(TRANSACAO);
		
		if(!validaAgendaParaDesbloqueio())
			return LISTAGEM;
		
		carregaDadosDaFichaPreenchida(ficha);
		
		processadorFichaDestaquePreenchida.update(fichaPreenchida);
		
		addMensagemInformacao("Ficha de avaliação desbloqueada com sucesso");

		return consultar();
	}
	
	public String visualizarRelatorio(FichaDestaquePreenchidaDto ficha) {
		
		return null;
	}

	
	private boolean validaAgendaParaDesbloqueio() {

		Date dataAtual = CalendarUtil.descartarHoras(new Date());

		ListaMensagens lista = new ListaMensagens();
		
		if(!obj.getInicioAgenda().before(dataAtual) || !obj.getFimAgenda().after(dataAtual))
			lista.addErro("Desbloquear Ficha de Avaliação de Destaques: Não existe agenda ativa para avaliação de destaques ");
		
		if(lista.isEmpty())
			ValidatorUtil.validaDataAnteriorDataAtual(obj.getFimAgenda(), "Desbloquear Ficha de Avaliação de Destaques.", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
		}
		
		return lista.isEmpty();
	}

	private void carregaDadosDaFichaPreenchida(FichaDestaquePreenchidaDto ficha) {

		fichaPreenchida = fichaDestaquePreenchidaDao.findByPrimaryKey(FichaDestaquePreenchida.class, ficha.getIdFichaDestaquePreenchida());
		
		TipoSituacaoFichaDestaquePreenchida tipoSituacao =  new TipoSituacaoFichaDestaquePreenchida(10L);
		tipoSituacao.setDescricao(tipoSituacaoFichaDestaquePreenchida.DESBLOQUEADA_DESC);


		fichaPreenchida.setConsultor(null);
		
		fichaPreenchida.setTipoSituacao(tipoSituacao);


	}
	
	private void carregaDadosAgenda() {
		List<AgendaAvaliacaoDestaque> agendas = agendaDestaqueDao.findAllAgendasDestaque(filtroIdEvento, filtroIdArea, null, null, null);
		if(!agendas.isEmpty())
			obj = agendas.get(0);
		
	}

	

	public Collection<SelectItem> getEventosIndicacaoDestaque() throws Exception {
		
		List<AreaAvaliacao> areas = new ArrayList<>();
		
		if(getUsuarioLogado().consultor() && isModuloConsultor())
			areas = agendaDestaqueDao.findAreasDeAgendasAtivasByConsultor(getUsuarioLogado().getConsultor().getPessoa().getId());
		else if(getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea())
			areas = getUsuarioLogado().getCoordenadorArea().getAreas();
		
		return toSelectItens(getDao(EventoIndicacaoDestaqueDao.class).findEventosComFichaValidadaByAreas(areas), "id", "nome");
	}

	public Collection<SelectItem> getAreasAvaliacao() throws Exception {
		
		if(getUsuarioLogado().consultor() && isModuloConsultor()){
			return toSelectItens(agendaDestaqueDao.findAreasDeAgendasAtivasByConsultor(getUsuarioLogado().getConsultor().getPessoa().getId()), "id", "nome");
		} 
		
		if(getUsuarioLogado().coordenadorArea() && isModuloCoordenadorArea())
			return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
		
		return new ArrayList<>();
	}

	public Collection<SelectItem> getTiposSituacaoFichaDestaquePreenchida() throws Exception {
		return toSelectItens( fichaDestaqueDao.findBySituacoesDesbloqueio(), "id", "descricao");

	}

	
	public Collection<SelectItem> getConsultoresAssociados() throws Exception {
		consultoresAssociados.clear();
		
		if(	!ValidatorUtil.isEmpty(filtroIdEvento) && !ValidatorUtil.isEmpty(filtroIdArea)) {
			carregaConsultores();			
		}
		
		return toSelectItens(consultoresAssociados , "idConsultor", "nomeConsultor");
	}

	public void carregaConsultores() throws DAOException {
		List<PessoaFisica> consultoresSae = agendaDestaqueDao.findConsultoresAssociadosByAreaAvaliacaoEEventoAssociado(filtroIdEvento, filtroIdArea);

		if (ValidatorUtil.isNotEmpty(consultoresSae)) {
			List<RelacionamentoPessoa> listPessoas = getDao(RelacionamentoPessoaDao.class).findMaisRecenteByPessoasTipoSubPapelTipoSuperPapelTipoRelacionamento(SucupiraUtil.getIdsObjetos(consultoresSae), 
					TipoPapelPessoa.CONSULTOR, TipoPapelPessoa.REFERENCIA_CONSULTOR, TipoRelacionamentoPessoa.CONSULTORIA);
			
			for (RelacionamentoPessoa relacionamentoPessoa : listPessoas) {
				ConsultorAgendaDestaqueDto consultor = new ConsultorAgendaDestaqueDto();
				
				consultor.setDocumento(relacionamentoPessoa.getSubPapel().getPessoa().getIdentificadorRegistrado()
						.getNumeroIdentificadorRegistradoFormatado());
				consultor.setIdConsultor(relacionamentoPessoa.getSubPapel().getPessoa().getId());
				consultor.setInstituicao(relacionamentoPessoa.getSuperPapel().getPessoa().getNmPessoa());
				consultor.setIdInstituicao(relacionamentoPessoa.getSuperPapel().getPessoa().getId());
				consultor.setNomeConsultor(relacionamentoPessoa.getSubPapel().getPessoa().getNmPessoa());
				
				consultoresAssociados.add(consultor);

			}
		}
	}
	
	public void carregaProducoesParaDesbloqueio() {
		
		EventoIndicacaoDestaque evento = eventoIndicacaoDestaqueDao.findByPrimaryKey(EventoIndicacaoDestaque.class, filtroIdEvento);
		
		if(evento.getTipoEvento().isEventoIndicacaoEgresso()) {
			setDescricaoColunaTitulo("Nome do egresso");
			listParaBloqueioEDesbloqueio = fichaDestaquePreenchidaDao.findGeralByEventoEgressoESituacaoParaDesbloqueio(filtroIdEvento, 
																							   filtroIdArea, 
																							   checkSituacao ? filtroIdSituacao : 0, 
																							   checkConsultor ? filtroIdPessoaConsultor : 0, 
																							   componentePaginacao.getPaginacao());
		} else {
			setDescricaoColunaTitulo("Título da produção/trabalho de conclusão");
			listParaBloqueioEDesbloqueio = fichaDestaquePreenchidaDao.findGeralByEventoProducaoESituacaoParaDesbloqueio(filtroIdEvento, 
					   																			filtroIdArea, 
					   																			checkSituacao ? filtroIdSituacao : 0, 
					   																			checkConsultor ? filtroIdPessoaConsultor : 0, 
					   																			componentePaginacao.getPaginacao());
		}
		
		if(evento.getTipoEvento().isEventoIndicacaoDocente())
			exibeColunaDocente = true;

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

	public AreaAvaliacao getAreaAvaliacaoDestaque() {
		return areaAvaliacaoDestaque;
	}

	public void setAreaAvaliacaoDestaque(AreaAvaliacao areaAvaliacaoDestaque) {
		this.areaAvaliacaoDestaque = areaAvaliacaoDestaque;
	}

	public Long getIdEventoSae() {
		return idEventoSae;
	}

	public void setIdEventoSae(Long idEventoSae) {
		this.idEventoSae = idEventoSae;
	}

	public TipoSituacaoFichaDestaquePreenchida getTipoSituacaoFichaDestaquePreenchida() {
		return tipoSituacaoFichaDestaquePreenchida;
	}

	public void setTipoSituacaoFichaDestaquePreenchida(TipoSituacaoFichaDestaquePreenchida tipoSituacaoFichaDestaquePreenchida) {
		this.tipoSituacaoFichaDestaquePreenchida = tipoSituacaoFichaDestaquePreenchida;
	}

	public ConsultorAgendaDestaqueDto getConsultorAssociado() {
		return consultorAssociado;
	}

	public void setConsultorAssociado(ConsultorAgendaDestaqueDto consultorAssociado) {
		this.consultorAssociado = consultorAssociado;
	}

	public void setConsultoresAssociados(List<ConsultorAgendaDestaqueDto> consultoresAssociados) {
		this.consultoresAssociados = consultoresAssociados;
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

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public boolean isCheckConsultor() {
		return checkConsultor;
	}

	public void setCheckConsultor(boolean checkConsultor) {
		this.checkConsultor = checkConsultor;
	}

	public List<FichaDestaquePreenchidaDto> getListParaBloqueioEDesbloqueio() {
		return listParaBloqueioEDesbloqueio;
	}

	public void setListParaBloqueioEDesbloqueio(List<FichaDestaquePreenchidaDto> listParaBloqueioEDesbloqueio) {
		this.listParaBloqueioEDesbloqueio = listParaBloqueioEDesbloqueio;
	}

	public long getFiltroIdEvento() {
		return filtroIdEvento;
	}

	public void setFiltroIdEvento(long filtroIdEvento) {
		this.filtroIdEvento = filtroIdEvento;
	}

	public long getFiltroIdArea() {
		return filtroIdArea;
	}

	public void setFiltroIdArea(long filtroIdArea) {
		this.filtroIdArea = filtroIdArea;
	}

	public long getFiltroIdSituacao() {
		return filtroIdSituacao;
	}

	public void setFiltroIdSituacao(long filtroIdSituacao) {
		this.filtroIdSituacao = filtroIdSituacao;
	}

	public long getFiltroIdPessoaConsultor() {
		return filtroIdPessoaConsultor;
	}

	public void setFiltroIdPessoaConsultor(long filtroIdPessoaConsultor) {
		this.filtroIdPessoaConsultor = filtroIdPessoaConsultor;
	}

	public boolean isExibeColunaAutor() {
		return exibeColunaAutor;
	}

	public void setExibeColunaAutor(boolean exibeColunaAutor) {
		this.exibeColunaAutor = exibeColunaAutor;
	}

	public boolean isExibeColunaDocente() {
		return exibeColunaDocente;
	}

	public void setExibeColunaDocente(boolean exibeColunaDocente) {
		this.exibeColunaDocente = exibeColunaDocente;
	}

	public String getDescricaoColunaTitulo() {
		return descricaoColunaTitulo;
	}

	public void setDescricaoColunaTitulo(String descricaoColunaTitulo) {
		this.descricaoColunaTitulo = descricaoColunaTitulo;
	}

	public FichaDestaquePreenchida getFichaPreenchida() {
		return fichaPreenchida;
	}

	public void setFichaPreenchida(FichaDestaquePreenchida fichaPreenchida) {
		this.fichaPreenchida = fichaPreenchida;
	}

	public ControladorPaginacaoListagem getComponentePaginacao() {
		return componentePaginacao;
	}

	public void setComponentePaginacao(ControladorPaginacaoListagem componentePaginacao) {
		this.componentePaginacao = componentePaginacao;
	}

	

}
