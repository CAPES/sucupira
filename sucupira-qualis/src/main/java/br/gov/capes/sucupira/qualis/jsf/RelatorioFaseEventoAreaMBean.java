package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.FaseEventoArea;
import br.gov.capes.sucupira.qualis.relatorio.DadosRelatorioFaseEvento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por gerar o relatório de fases de eventos/áreas.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class RelatorioFaseEventoAreaMBean extends SucupiraMBean<FaseEventoArea>{
	
	private final static String TRANSACAO = "qualis_EventoFase_consultar";
	
	private final static String RELATORIO = "/gestao_qualis/relatorios/faseEventoArea/relatorioFaseEventoArea";
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica o subtipo de produção utilizado na consulta. */
	private SubtipoProducao subtipoProducao;
	
	/** Indica o tipo de produção utilizado na consulta. */
	private TipoProducao tipoProducao;
	
	/** Indica os eventos de classificação utilizados na consulta. */
	private List<EventoClassificacao> eventos;
	
	/** Indica as fases encontradas na consulta. */
	private List<DadosRelatorioFaseEvento> fases;
	
	/**
	 * Construtor padrão.
	 */
	public RelatorioFaseEventoAreaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		subtipoProducao = new SubtipoProducao();
		evento = new EventoClassificacao();
		tipoProducao = new TipoProducao();
		fases = new ArrayList<DadosRelatorioFaseEvento>();
		eventos = new ArrayList<EventoClassificacao>();
	}
	
	/**
	 * Responsável por redirecionar para a página do relatório.
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String iniciar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO);
		
		reset();
		
		return redirect(RELATORIO);
	}
	
	public String consultar(){
		checkTransacao(TRANSACAO);
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tipoProducao, "Tipo de Produção", erros);
		ValidatorUtil.validateRequired(evento, "Evento de Classificação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return RELATORIO;
		}
		
		fases = getDao(FaseEventoAreaDao.class).findRelatorioByEventosSituacoes(evento.getId());

		if(ValidatorUtil.isEmpty(eventos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return redirect(RELATORIO);
	}
	
	/**
	 * Filtra os eventos de acordo com o tipo de produção escolhido.
	 */
	public void selecionaTipoProducao(AjaxBehaviorEvent e){
		eventos = getDao(EventoClassificacaoDao.class).findAllEventosClassificacaoByTipoProducao(tipoProducao.getId());
	}
	
	/**
	 * Recupera os eventos de classificação existentes.
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public Collection<SelectItem> getEventosClassificacao() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(eventos, "id", "nome");
	}
	
	public Collection<SelectItem> getTiposProducao() throws DAOException, ConfiguracaoAmbienteException{
		return toSelectItens(getDao(TipoProducaoDao.class).findTiposQualis(), "id", "nome");
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public SubtipoProducao getSubtipoProducao() {
		return subtipoProducao;
	}

	public void setSubtipoProducao(SubtipoProducao subtipoProducao) {
		this.subtipoProducao = subtipoProducao;
	}

	public List<DadosRelatorioFaseEvento> getFases() {
		return fases;
	}

	public void setFases(List<DadosRelatorioFaseEvento> fases) {
		this.fases = fases;
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}
	
}