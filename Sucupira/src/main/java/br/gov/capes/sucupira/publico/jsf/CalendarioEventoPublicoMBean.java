package br.gov.capes.sucupira.publico.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.faces.model.ListDataModel;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.gestaoppg.dao.CalendarioEventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioModalidadePrograma;

/**
 * MBean responsável pelas consultas pública dos Calendarios de Evento
 * 
 * @author Cristiano Gomes
 */
@Named
@ViewScoped
public class CalendarioEventoPublicoMBean extends BaseConsultaPublicaMBean implements BaseConsultaPublica {

	private static final String LISTA = "/public/consultas/coleta/calendarioEvento/listaCalendarioEvento";
	
	/** Realiza as consultas de calendário de evento */
	@Inject
	private CalendarioEventoDao dao;
	
	/** Indica uma lista de calendário de evento */
	private List<CalendarioEvento> calendariosEventos;
	
	/** Indica o calendário de evento */
	private CalendarioEvento calendarioEvento;
	
	/**
	 * Construtor padrão
	 */
	public CalendarioEventoPublicoMBean(){
		reset();
	}
	
	@Override
	public String entrarConsultaPublica() throws Exception {
		return redirect(LISTA);
	}

	@Override
	public void reset() {
		calendariosEventos = new ArrayList<CalendarioEvento>();
		calendarioEvento = new CalendarioEvento();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTA);
	}

	@Override
	public boolean validate() {
		return false;
	}

	@Override
	public String consultar() throws Exception {
		carregarDadosListagem();
		
		if(calendariosEventos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return null;
	}
	
	/**
	 * Método responsável por carregar os dados da listagem
	 */
	public void carregarDadosListagem(){
		calendariosEventos = dao.consultaPorCamposPUBLICO(getPaginacao());
		model = new ListDataModel<CalendarioEvento>(calendariosEventos);
	}

	@Override
	public String visualizar() throws Exception {
		long idCalendarioEvento = getParameterLong("idCalendarioEvento");
		
		calendarioEvento = dao.findByPrimaryKey(CalendarioEvento.class, idCalendarioEvento);
		
		return null;
	}
	
	/**
	 * Indica se existe calendário vigente para abertura de proposta acadêmica
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean isCalendarioAcademicoVigente() throws DAOException{
		return !ValidatorUtil.isEmpty(getCalendarioAcademicoVigenteProposta());
	}
	
	public CalendarioModalidadePrograma getCalendarioAcademicoPropostaVigente() throws DAOException{
		return (CalendarioModalidadePrograma) getCalendarioAcademicoVigenteProposta();
	}
	
	/**
	 * Indica se existe calendário vigente para abertura de proposta profissional
	 * 
	 * @return
	 * @throws DAOException
	 */
	public boolean isCalendarioProfissionalVigente() throws DAOException{
		return !ValidatorUtil.isEmpty(getCalendarioProfissionalVigenteProposta());
	}
	
	public CalendarioModalidadePrograma getCalendarioProfissionalPropostaVigente() throws DAOException{
		return (CalendarioModalidadePrograma) getCalendarioProfissionalVigenteProposta();
	}
	
	public List<CalendarioEvento> getCalendariosEventos() {
		return calendariosEventos;
	}

	public void setCalendariosEventos(List<CalendarioEvento> calendariosEventos) {
		this.calendariosEventos = calendariosEventos;
	}

	public CalendarioEvento getCalendarioEvento() {
		return calendarioEvento;
	}

	public void setCalendarioEvento(CalendarioEvento calendarioEvento) {
		this.calendarioEvento = calendarioEvento;
	}
	
	public boolean isCalendarioProfissionalVisivelPortalPublico() throws DAOException{
		
		CalendarioModalidadePrograma calendario = (CalendarioModalidadePrograma) getCalendarioProfissionalVigenteProposta();
		
		return calendario.getCalendario().getPublico();
	}
	
	public boolean isCalendarioAcademicoVisivelPortalPublico() throws DAOException{
		
		CalendarioModalidadePrograma calendario = (CalendarioModalidadePrograma) getCalendarioAcademicoVigenteProposta();

		return calendario.getCalendario().getPublico();
	}
	
}