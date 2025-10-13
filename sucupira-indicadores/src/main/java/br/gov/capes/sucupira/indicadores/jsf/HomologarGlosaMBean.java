package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.RelacionamentoPessoa;
import br.gov.capes.sucupira.indicadores.dao.EventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dao.GlosaProducaoDao;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.HistoricoGlosaProducao;
import br.gov.capes.sucupira.indicadores.dominio.ProducaoAmbigua;
import br.gov.capes.sucupira.indicadores.dominio.SituacaoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.TipoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.TipoSituacaoFaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorGlosaProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class HomologarGlosaMBean extends SucupiraMBean<HistoricoGlosaProducao>{

	private static final String TRANSACAO = "indicadores_glosarProducoes_gerenciar";
	
	private final static String HOMOLOGAR_GLOSA = "/indicadores/glosa_producoes/homologarGlosa";
		
	/** Evento de Glosa da operação */
	private EventoGlosa eventoGlosa;
	
	private RelacionamentoPessoa consultor;
	
	private TipoGlosa tipoGlosa;
	
	/** Armazena os ids das áreas de avaliação */
	private List<Long> idsAreaAvaliacao;
	
	/** Armazena os ids dos tipos de situação da fase do evento considerado. */
	private List<Long> idsTiposSituacaoFase;
	
	private long idTipoGlosa;
	
	private boolean checkTipoGlosa;
	
	/** Armazena as Produções. */
	private Map<ProducaoAmbigua, Boolean> checkedProducoes;
		
	@EJB
	private ProcessadorGlosaProducao processador;
	
	@Inject
	private GlosaProducaoDao dao;
	
	public void reset(){		
		eventoGlosa = new EventoGlosa();
		consultor = new RelacionamentoPessoa();
		tipoGlosa = new TipoGlosa();
		idTipoGlosa = 0L;
		checkTipoGlosa = false;
		idsAreaAvaliacao = new ArrayList<Long>();
		idsTiposSituacaoFase = new ArrayList<Long>();
		checkedProducoes = new HashMap<ProducaoAmbigua, Boolean>();
	}
	
	
	public String iniciar(){
		//checkTransacao(TRANSACAO);
		reset();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(HOMOLOGAR_GLOSA);
				
		idsAreaAvaliacao.add(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId());
		idsTiposSituacaoFase.add(TipoSituacaoFaseEventoGlosaArea.LIBERADO_CONSULTOR);
						
		return redirect(HOMOLOGAR_GLOSA);
	}
	
	public String consultar(){
		//checkTransacao(TRANSACAO);
		
		erros = new ListaMensagens();
		idTipoGlosa = 0L;
		
		ValidatorUtil.validateRequired(eventoGlosa.getId(), "Evento de Glosa", erros);
		ValidatorUtil.validateRequired(consultor.getId(), "Consultores", erros);
		
		if(checkTipoGlosa){
			ValidatorUtil.validateRequiredFiltroBusca(tipoGlosa.getId(), "Tipo de Glosa", erros);
			idTipoGlosa = tipoGlosa.getId();
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return null;
		}
		
		consultor = dao.findByPrimaryKey(consultor);		
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if(checkedProducoes.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
				
		return redirect(HOMOLOGAR_GLOSA);
	}
	
	public void carregarDadosListagem(){
		
		checkedProducoes = new HashMap<ProducaoAmbigua, Boolean>();
		List<ProducaoAmbigua> producoes = new ArrayList<ProducaoAmbigua>();		
		producoes = dao.findProducoesPendenteHomologacao(consultor.getPessoa().getId(), eventoGlosa.getId(), SituacaoGlosa.GLOSA_ESTORNO_PENDENTE_HOMOLOGACAO, idTipoGlosa, getPaginacao());
		
		for(ProducaoAmbigua p: producoes){
			checkedProducoes.put(p, false);
		}
	}
	
	public String homologar() throws DAOException{
		//checkTransacao(TRANSACAO);
		
		if(!checkedProducoes.containsValue(true)){
			addMensagemErro("É necessário informar pelo menos uma produção para homologar.");
			return null;
		}
		
		List<ProducaoAmbigua> producoes = new ArrayList<ProducaoAmbigua>();
		for(ProducaoAmbigua pa: checkedProducoes.keySet()){
			if(checkedProducoes.get(pa))
				producoes.add(pa);
		}
		
		processador.homologarGlosaEstorno(producoes);
		
		addMensagemInformacao("As glosas/estornos das produções foram homologadas com sucesso.");
		
		return redirect(consultar());
	}
	
	public String recusar() throws DAOException{
		//checkTransacao(TRANSACAO);
		
		if(!checkedProducoes.containsValue(true)){
			addMensagemErro("É necessário informar pelo menos uma produção para recusar.");
			return null;
		}
		
		List<ProducaoAmbigua> producoes = new ArrayList<ProducaoAmbigua>();
		for(ProducaoAmbigua pa: checkedProducoes.keySet()){
			if(checkedProducoes.get(pa))
				producoes.add(pa);
		}
		
		processador.recusarGlosaEstorno(producoes);
		
		addMensagemInformacao("As glosas/estornos das produções foram recusadas com sucesso.");
		
		return redirect(consultar());
	}
	
	
	
	
	/**
	 * Responsável por recuperar todos os eventos de glosa
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws Exception {
		return toSelectItens(getDao(EventoGlosaDao.class).findGeral(null, null, null, null, true, idsAreaAvaliacao, idsTiposSituacaoFase), "id", "nome");
	}
	
	public Collection<SelectItem> getConsultores(){
		return toSelectItens(getDao(GlosaProducaoDao.class).findConsultores(eventoGlosa.getId(), idsAreaAvaliacao), "id", "subPapel.pessoa.nmPessoa");
	}
	
	public Collection<SelectItem> getTiposGlosa() throws DAOException{
		return toSelectItens(dao.findAll(TipoGlosa.class), "id", "nome");
	}

	public EventoGlosa getEventoGlosa() {
		return eventoGlosa;
	}

	public void setEventoGlosa(EventoGlosa eventoGlosa) {
		this.eventoGlosa = eventoGlosa;
	}

	public RelacionamentoPessoa getConsultor() {
		return consultor;
	}

	public void setConsultor(RelacionamentoPessoa consultor) {
		this.consultor = consultor;
	}

	public List<Long> getIdsAreaAvaliacao() {
		return idsAreaAvaliacao;
	}

	public void setIdsAreaAvaliacao(List<Long> idsAreaAvaliacao) {
		this.idsAreaAvaliacao = idsAreaAvaliacao;
	}

	public List<Long> getIdsTiposSituacaoFase() {
		return idsTiposSituacaoFase;
	}

	public void setIdsTiposSituacaoFase(List<Long> idsTiposSituacaoFase) {
		this.idsTiposSituacaoFase = idsTiposSituacaoFase;
	}

	public Map<ProducaoAmbigua, Boolean> getCheckedProducoes() {
		return checkedProducoes;
	}

	public void setCheckedProducoes(Map<ProducaoAmbigua, Boolean> checkedProducoes) {
		this.checkedProducoes = checkedProducoes;
	}


	public TipoGlosa getTipoGlosa() {
		return tipoGlosa;
	}


	public void setTipoGlosa(TipoGlosa tipoGlosa) {
		this.tipoGlosa = tipoGlosa;
	}


	public boolean isCheckTipoGlosa() {
		return checkTipoGlosa;
	}


	public void setCheckTipoGlosa(boolean checkTipoGlosa) {
		this.checkTipoGlosa = checkTipoGlosa;
	}
}
