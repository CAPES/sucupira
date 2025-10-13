package br.gov.capes.sucupira.indicadores.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.indicadores.dao.EventoGlosaDao;
import br.gov.capes.sucupira.indicadores.dao.FaseEventoGlosaAreaDao;
import br.gov.capes.sucupira.indicadores.dominio.AcessoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.EventoGlosa;
import br.gov.capes.sucupira.indicadores.dominio.FaseEventoGlosaArea;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorAcessoGlosa;
import br.gov.capes.sucupira.indicadores.negocio.ProcessadorFaseEventoGlosaArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * 
 * @author Alysson Lima
 *
 */
@Named
@SessionScoped
public class AcessoGlosaCoordenadorMBean extends SucupiraMBean<AcessoGlosa>{

	private static final String TRANSACAO = "indicadores_glosarProducoes_gerenciar";
	
	private static final String FORM_LIBERAR = "/indicadores/acesso_glosa/formAcessoCoordenadorGlosa";
	
	/** Evento de glosa usado na consulta */	
	private EventoGlosa evento;
	
	List<FaseEventoGlosaArea> fases;
	
	private Map<FaseEventoGlosaArea, Boolean> chekedFases;
	
	@EJB
	private ProcessadorFaseEventoGlosaArea processadorFaseEventoGlosaArea;
	
	@EJB
	private ProcessadorAcessoGlosa processadorAcessoGlosa;
	
	@Inject
	private FaseEventoGlosaAreaDao dao;
	
	public void reset(){
		evento = new EventoGlosa();
		fases = new ArrayList<FaseEventoGlosaArea>();
		chekedFases = new LinkedHashMap<FaseEventoGlosaArea, Boolean>();
		
	}
	
	public String iniciar(){
		reset();
		
		
		return redirect(FORM_LIBERAR);				
	}
	
	public String consultar(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(evento, "Evento de Glosa", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return redirect(FORM_LIBERAR);
		}
		
		fases = new ArrayList<FaseEventoGlosaArea>();
		chekedFases = new LinkedHashMap<FaseEventoGlosaArea, Boolean>();
		
		fases = dao.findByEvento(evento.getId());
		
		for(FaseEventoGlosaArea f: fases){
			chekedFases.put(f, !f.getSituacao().getTipo().isAberto());
		}		
		
		return FORM_LIBERAR;
	}
	
	public String liberarAcesso() throws DAOException{
		List<FaseEventoGlosaArea> acessosSelecionados = new ArrayList<FaseEventoGlosaArea>();
		List<FaseEventoGlosaArea> acessosRemovidos = new ArrayList<FaseEventoGlosaArea>();
		
		for(FaseEventoGlosaArea f: chekedFases.keySet()){
			if(chekedFases.get(f) && f.getSituacao().getTipo().isAberto())
				acessosSelecionados.add(f);
			 else if(!chekedFases.get(f) && !f.getSituacao().getTipo().isAberto())
					acessosRemovidos.add(f);
				
		}
		
		if(!validaRemoverAcesso(acessosRemovidos)){
			addMensagens(erros);
			return null;
		}
		
		processadorAcessoGlosa.liberarAcessoCoordenador(acessosSelecionados, acessosRemovidos);
		
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Acessos");
		
		return cancelar();
	}
	
	public boolean validaRemoverAcesso(List<FaseEventoGlosaArea> acessosRemovidos){		
		erros = new ListaMensagens();
		
		for(FaseEventoGlosaArea f: acessosRemovidos){
			if(!dao.permitidoRemoverAcesso(f)){
				erros.addErro(f.getArea().getNome() + ": Não é possível remover o acesso, pois já existe produção glosada nessa área.");			
				chekedFases.put(f, true);
			}
			
		}
		
		return erros.isEmpty();
	}
	
	
	/**
	 * Responsável por recuperar todos os eventos de glosa vigentes.
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getEventos() throws Exception {	
		return toSelectItens(getDao(EventoGlosaDao.class).findGeral(null, null, null, null, true, null, null), "id", "nome");
	}
					
	public EventoGlosa getEvento() {
		return evento;
	}

	public void setEvento(EventoGlosa evento) {
		this.evento = evento;
	}

	public List<FaseEventoGlosaArea> getFases() {
		return fases;
	}

	public void setFases(List<FaseEventoGlosaArea> fases) {
		this.fases = fases;
	}

	public Map<FaseEventoGlosaArea, Boolean> getChekedFases() {
		return chekedFases;
	}

	public void setChekedFases(Map<FaseEventoGlosaArea, Boolean> chekedFases) {
		this.chekedFases = chekedFases;
	}

	
	
}
