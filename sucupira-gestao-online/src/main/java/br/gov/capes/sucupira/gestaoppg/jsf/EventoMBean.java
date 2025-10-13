package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.negocio.ProcessadorEvento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Classe responsável por realizar operações no que diz repeito ao evento
 * 
 * @author Jusabe Samuel
 *
 */

@Named("eventoMBean")
@SessionScoped
public class EventoMBean extends SucupiraMBean<Evento> {

	private static final String INDEX = "/gestao_planejamento/index";
	
	private static final String CADASTRO = "/gestao_planejamento/evento/formEvento";
	
	private final static String LISTAGEM = "/gestao_planejamento/evento/listaEvento";
	
	/** Indica a informação sobre a consulta */
	private String denomincaoConsulta;
	
	private boolean checkDenominacao;
	
	/** Associa a entidade ProcessadorEvento a entidade EventoMBean */
	@EJB
	private ProcessadorEvento processadorEvento;
	
	/** Associa a entidade EventoDao a entidade EventoMBean */
	@Inject
	private EventoDao eventoDao;
	
	/** Indica uma lista de eventos */
	private List<Evento> eventos;
	
	public EventoMBean(){
		init();
	}
	
	public void init(){
		obj = new Evento();
		denomincaoConsulta = "";
		checkDenominacao = false;
	}
	
	/**
	 * Método responsável pelo início de cadastro de eventos
	 * 
	 * @return
	 */
	
	public String preCadastrar(){
		checkTransacao("gestaoPlanejamento.evento.gerenciar");
		
		init();
		iniciarOperacao();
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável pelo cadastro de Evento
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{
		checkTransacao("gestaoPlanejamento.evento.gerenciar");
		
		obj.setDenominacao(obj.getDenominacao().trim());
		
		if(!validate())
			return null;
		
		obj.setDataInicio(new Date());
		
		processadorEvento.salvarEvento(obj);
		addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Evento");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Método responsável pela listagem de eventos
	 * 
	 * @return
	 */
	public String irParaListar(){
		checkTransacao("gestaoPlanejamento.evento.gerenciar");
		
		init();
		reset();
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pelo cancelamento de alteração
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cancelarAlterar() throws DAOException{
		consultar();
		return LISTAGEM;
	}
	
	/**
	 * Método responsável pela busca de eventos
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String consultar() throws DAOException{
		checkTransacao("gestaoPlanejamento.evento.gerenciar");
		
		reset();
		if(checkDenominacao){
			if(denomincaoConsulta.equals("")){
				addMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, "Evento");
				return null;
			}else
				eventos = eventoDao.consultarPeloNomeEvento(denomincaoConsulta.trim());
		}else{
			eventos = eventoDao.findAllAtivos(true, Evento.getEventosBase());
		}
		if(eventos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			
	
		model = new ListDataModel<Evento>(eventos);
		
		return null;
	}
	
	/**
	 * Cancela o cadastro de um evento.
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return super.cancelar();
	}
	
	/**
	 * Visualização de evento
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		long idEvento = getParameterLong("idEvento");
		
		obj = eventoDao.findByPrimaryKey(Evento.class, idEvento);
	}
	
	/**
	 * Método responsável pela remoção de eventos
	 * 
	 * @throws DAOException
	 */
	public void remover() throws DAOException{
		checkTransacao("gestaoPlanejamento.evento.gerenciar");
		
		obj = model.getRowData();
		
		if(getDao(CalendarioEventoDao.class).countCalendarioAtivoByEvento(obj.getId()) <= 0){
			eventos.remove(obj);
			processadorEvento.removerEvento(obj);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Evento");
		}else
			addMensagemErro("O evento não pode ser removido, pois possui um ou mais calendários associados a ele.");
		
		consultar();
	}
	
	public void reset(){
		eventos = new ArrayList<Evento>();
		
		model = new ListDataModel<Evento>(eventos);
	}
	
	public String preAlterar(){
		checkTransacao("gestaoPlanejamento.evento.gerenciar");
		
		iniciarOperacao();
		obj = model.getRowData();
		
		return CADASTRO;
	}
	
	/**
	 * Edita a Categoria Docente.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String alterar() throws DAOException{
		checkTransacao("gestaoPlanejamento.evento.gerenciar");
		
		obj.setDenominacao(obj.getDenominacao().trim());
		
		if(!validate())
			return null;
		
		processadorEvento.alterarEvento(obj);
		addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Evento");
		
		finalizarOperacao();
		
		return LISTAGEM;
	}
	
	/**
	 * Valida as informações em relação a Evento
	 * 
	 * @return
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public boolean validate() throws DAOException, ConfiguracaoAmbienteException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getDenominacao(), "Evento", lista);
		
		Evento eventoBD = getDao(EventoDao.class).findByNomeIgual(obj.getDenominacao().trim());
		if(eventoBD != null)
			lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Evento");
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}

	public String getDenomincaoConsulta() {
		return denomincaoConsulta;
	}

	public void setDenomincaoConsulta(String denomincaoConsulta) {
		this.denomincaoConsulta = denomincaoConsulta;
	}

	public List<Evento> getEventos() {
		return eventos;
	}

	public void setEventos(List<Evento> eventos) {
		this.eventos = eventos;
	}

	public boolean isCheckDenominacao() {
		return checkDenominacao;
	}

	public void setCheckDenominacao(boolean checkDenominacao) {
		this.checkDenominacao = checkDenominacao;
	}
	
	
}
