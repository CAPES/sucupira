package br.gov.capes.sucupira.classificacao_producao.jsf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.annotation.PostConstruct;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.IBaseMBean;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.classificacao_producao.dao.EventoIndicacaoDestaqueDao;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoAno;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoDestaque;
import br.gov.capes.sucupira.classificacao_producao.dominio.EventoIndicacaoSubtipo;
import br.gov.capes.sucupira.classificacao_producao.dto.EventoIndicacaoDestaqueDto;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupirabase.seguranca.autorizacao.SegurancaUtil;
import br.gov.capes.sucupirabase.seguranca.jsf.InfoUsuarioBean;

@SucupiraScoped
public class VisualizacaoEventoIndicacaoDestaqueMBean implements IBaseMBean<EventoIndicacaoDestaqueDto> {

	private static final String TRANSACAO = "sucupira_manterEventoDestaque_gerenciar";
	
	private static final String VIEW = "/classificacao_producao/evento_destaque/viewEventoIndicacaoDestaque.xhtml";
	
	@Inject
	private InfoUsuarioBean infoUsuario;
	
	@Inject
	private EventoIndicacaoDestaqueDao dao;
	
	private EventoIndicacaoDestaque obj;
	
	@PostConstruct
	public void init() throws NegocioException {
		
		SegurancaUtil.checkTransaction(TRANSACAO, infoUsuario.getUsuario());
		
		this.obj = new EventoIndicacaoDestaque();

		HttpServletRequest request = (HttpServletRequest) FacesContext.getCurrentInstance()
				.getExternalContext().getRequest();

		String eventoId = request.getParameter("evento");
		
		if (ValidatorUtil.isNotEmpty(eventoId)) {
			EventoIndicacaoDestaque evento = dao.findByPrimaryKey(EventoIndicacaoDestaque.class, new Long(eventoId));
			if (ValidatorUtil.isNotEmpty(evento)) {
				this.obj = evento;
			}				
		}
	}

	public Map<TipoProducao,List<SubtipoProducao>> getSubtiposEvento(){
		
		Map<TipoProducao,List<SubtipoProducao>> subtipos = new TreeMap<TipoProducao, List<SubtipoProducao>>();
		
		if (ValidatorUtil.isNotEmpty(obj.getSubtipos())) {			
			for (EventoIndicacaoSubtipo eventoSubtipo : obj.getSubtipos()) {
				if (!subtipos.containsKey(eventoSubtipo.getTipoProducao())) {
					subtipos.put(eventoSubtipo.getTipoProducao(), new ArrayList<SubtipoProducao>());
				}
				subtipos.get(eventoSubtipo.getTipoProducao()).add(eventoSubtipo.getSubtipoProducao());
			}
		}
		return subtipos;
	}
	
	public Map<Integer, List<Integer>> getAnosBase(){
		
		Map<Integer, List<Integer>> anos = new HashMap<Integer, List<Integer>>();
		
		if (ValidatorUtil.isNotEmpty(obj.getAnos()) && ValidatorUtil.isNotEmpty(obj.getTipoEvento()) 
				&& obj.getTipoEvento().isEventoIndicacaoEgresso()) {
			
			for (EventoIndicacaoAno eventoAno : obj.getAnos()) {
				if (!anos.containsKey(eventoAno.getPeriodo())) {
					anos.put(eventoAno.getPeriodo(), new ArrayList<Integer>());
				}
				anos.get(eventoAno.getPeriodo()).add(eventoAno.getAnoBase());
			}
		}
		
		return anos;
	}
	
	public EventoIndicacaoDestaque getObj() {
		return obj;
	}

	public void setObj(EventoIndicacaoDestaque obj) {
		this.obj = obj;
	}

}
