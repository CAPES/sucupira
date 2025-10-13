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
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.TipoEventoIndicacaoDestaque;
import br.gov.capes.sucupirabase.jsf.PortalColetaOnlineMBean;
import br.gov.capes.sucupirabase.jsf.componente.Tab;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@Named
@ConversationScoped
public class IndicacaoProducaoCicloAvaliativoMBean implements Serializable{

	private static final String TRANSACAO = "sucupira_indicacaoCicloAvaliativo_gerenciar";
	
	private SortedMap<Long,Tab> mapaAbas;
	private long abaAtual;
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private PortalColetaOnlineMBean portalColetaMBean;
	
	@Inject
	private EventoIndicacaoDestaqueDao daoEvento;
	
	@Inject
	private Conversation conversation;
	
	@PostConstruct
	public void init() {
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		List<EventoIndicacaoDestaque> eventosAtivos = daoEvento
				.findVigenteByTipoEvento(TipoEventoIndicacaoDestaque.INDICACAO_CICLO_AVALIATIVO);
		
		mapaAbas = new TreeMap<Long, Tab>();
		for (EventoIndicacaoDestaque evento : eventosAtivos) {
			boolean habilitado = true;
			if (!mapaAbas.isEmpty())
				habilitado = false;
			
			mapaAbas.put(evento.getId(), new Tab(evento.getNome(), habilitado, 
					"/classificacao_producao/indicacao_ciclo_avaliativo/formIndicacaoDestaqueCicloAvaliativo.xhtml"));
		}
		mapaAbas.put(Long.MAX_VALUE, new Tab("Consultar Eventos Anteriores", mapaAbas.isEmpty(), 
				"/classificacao_producao/indicacao_ciclo_avaliativo/listIndicacaoDestaqueCicloAvaliativo.xhtml"));
		
		iniciarConversacao();
	}
	
	public String inicia() throws NegocioException{
		ProgramaInstituicaoEnsinoAdapter programaIes = portalColetaMBean.getProgramaIes();
		if (ValidatorUtil.isEmpty(programaIes)
				|| ValidatorUtil.isEmpty(programaIes.getPrograma())
				|| ValidatorUtil.isEmpty(programaIes.getInstituicaoEnsino())) {
			throw new NegocioException("É necessário selecionar um Programa de Pós-Graduação para acessar a funcionalidade");
		}
		
		if (!programaIes.getPrincipal()) {
			throw new NegocioException("Somente o coordenador da IES principal poderá indicar as produções do ciclo avaliativo de destaque.");
		}
		
		return mudarAba(mapaAbas.firstKey());
	}
	
	/**
	 * Inicia uma conversação, caso não exista uma ativa
	 */
	public void iniciarConversacao(){
		if(conversation.isTransient()){
			conversation.begin();
		}
	}
	
	/**
	 * Finaliza uma conversação, caso esteja ativa
	 */
	public void finalizarConversacao(){
		if(!conversation.isTransient()){
			conversation.end();
		}
	}
	
	public String getForm() {
		return "/classificacao_producao/indicacao_ciclo_avaliativo/indicacaoDestaqueCicloAvaliativoo.xhtml";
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
