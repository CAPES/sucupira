package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.io.Serializable;
import java.util.List;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.annotation.PostConstruct;
import javax.enterprise.context.Conversation;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.ProgramaInstituicaoEnsinoAdapter;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dao.IndicacaoDestaqueEgressoDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.Tab;

@Named
@ConversationScoped
public class IndicacaoEgressoMBean implements Serializable {
	
	private static final String TRANSACAO = "";
	
	private static final String FORM = "/classificacao_producao/indicacao_egresso/formIndicacaoEgresso.xhtml";
	private static final String LISTA = "/classificacao_producao/indicacao_egresso/listaIndicacaoEgressoAntigos.xhtml";
	private static final String VIEW = "";
	
	private SortedMap<Long,Tab> mapaAbas;
	private long abaAtual;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private IndicacaoDestaqueEgressoDao dao;
	
	@Inject
	private Conversation conversation;
	
	@PostConstruct
	public void init() {
	
		List<EventoIndicacaoDestaque> eventosAtivos = daoEvento.findVigenteByTipoEvento(TipoEventoIndicacaoDestaque.INDICACAO_EGRESSO);
		
		mapaAbas = new TreeMap<Long, Tab>();
		for (EventoIndicacaoDestaque evento : eventosAtivos) {
			boolean habilitado = true;
			if (!mapaAbas.isEmpty())
				habilitado = false;
			
			mapaAbas.put(evento.getId(), new Tab(evento.getNome(), habilitado, FORM));
		}
		
		mapaAbas.put(Long.MAX_VALUE, new Tab("Consultar Eventos Anteriores", mapaAbas.isEmpty(), LISTA));
		
		iniciarConversacao();
	}
	
	public String inicia() throws NegocioException{
		ProgramaInstituicaoEnsinoAdapter programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		
		if (!programaIes.getPrincipal())
			throw new NegocioException("Somente o coordenador da IES principal poderá indicar egressos de destaque");
		
		return mudarAba(mapaAbas.firstKey());
	}
	
	public String mudarAba(Long aba) {
		
		for (Entry<Long,Tab> tab : mapaAbas.entrySet()) {
			if (tab.getKey() == aba)
				tab.getValue().setHabilitada(true);
			else
				tab.getValue().setHabilitada(false);
		}
		
		this.abaAtual = aba;
		return ((Tab) mapaAbas.get(aba)).getPagina();
	}
	
	/**
	 * Inicia uma conversaÃ§Ã£o, caso nÃ£o exista uma ativa
	 */
	public void iniciarConversacao(){
		if(conversation.isTransient()){
			conversation.begin();
		}
	}
	
	/**
	 * Finaliza uma conversaÃ§Ã£o, caso esteja ativa
	 */
	public void finalizarConversacao(){
		if(!conversation.isTransient()){
			conversation.end();
		}
	}
	
	public SortedMap<Long, Tab> getMapaAbas() {
		return mapaAbas;
	}

	public void setMapaAbas(SortedMap<Long, Tab> mapaAbas) {
		this.mapaAbas = mapaAbas;
	}

	public long getAbaAtual() {
		return abaAtual;
	}

	public void setAbaAtual(long abaAtual) {
		this.abaAtual = abaAtual;
	}

}
