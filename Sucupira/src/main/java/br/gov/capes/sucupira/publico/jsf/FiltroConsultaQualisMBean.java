package br.gov.capes.sucupira.publico.jsf;

import java.util.Collection;

import javax.faces.model.SelectItem;
import javax.inject.Named;
import javax.servlet.http.HttpSession;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.context.ViewScoped;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.VeiculoPublicacaoQualisDao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.VeiculoPublicacao;

@Named
@ViewScoped
public class FiltroConsultaQualisMBean extends BaseConsultaPublicaMBean {
	
	private static final String EVENTO = "evento";
	private static final String TITULOISSN = "titulo/issn";
	
	private EventoClassificacao evento;
	private String tituloIssnConsulta;
	private Long idTituloIssnConsulta;
	private VeiculoPublicacao veiculo;
	
	public void iniciaFiltros() throws Exception {
		reset();
		recuperaFiltro();
	}
	
	public void reset() {
		evento = new EventoClassificacao();
		tituloIssnConsulta = "";
		idTituloIssnConsulta = 0L;
	}
	
	public void salvaFiltros() {
		HttpSession session = getCurrentSession();
		if (ValidatorUtil.isNotEmpty(evento))
			session.setAttribute(EVENTO, evento.getId());
		if (ValidatorUtil.isNotEmpty(idTituloIssnConsulta))
			session.setAttribute(TITULOISSN, idTituloIssnConsulta);
	}
	
	public void recuperaFiltro() throws Exception {
		evento = recuperaEvento();
		tituloIssnConsulta = recuperaTitulo();
	}
	
	public EventoClassificacao recuperaEvento() {
		HttpSession session = getCurrentSession();
		if (session.getAttribute(EVENTO) != null) {
			Long idEvento = (Long) session.getAttribute(EVENTO);
			if(idEvento > 0){
				return (EventoClassificacao) getDao(EventoClassificacaoDao.class).findByPrimaryKey(EventoClassificacao.class, idEvento);
			}
		}
		return new EventoClassificacao();
	}
	
	public String recuperaTitulo() {
		HttpSession session = getCurrentSession();
		if (session.getAttribute(TITULOISSN) != null) {
			Long tituloIssn = (Long) session.getAttribute(TITULOISSN);
			if (tituloIssn != 0L) {
				veiculo = getDao(VeiculoPublicacaoQualisDao.class).findByPrimaryKey(VeiculoPublicacao.class, tituloIssn);
				idTituloIssnConsulta = veiculo.getId();
				return veiculo.getTitulo();
			}
		}
		return "";
	}
	
	public String recuperaIssn() {
		return veiculo.getIdentificador().getCodigo();
	}
	
	public void limpaFiltro() throws Exception {
		HttpSession session = getCurrentSession();
		session.removeAttribute(EVENTO);
		session.removeAttribute(TITULOISSN);
		reset();
	}
	
	public Collection<SelectItem> getEventos() throws DAOException, Exception{
		return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosPublicoPeriodico(), "id", "nome");
	}

	public EventoClassificacao getEvento() {
		if(evento == null)
			evento = new EventoClassificacao();
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public String getTituloIssnConsulta() {
		return tituloIssnConsulta;
	}

	public void setTituloIssnConsulta(String tituloIssnConsulta) {
		this.tituloIssnConsulta = tituloIssnConsulta;
	}

	public Long getIdTituloIssnConsulta() {
		return idTituloIssnConsulta;
	}

	public void setIdTituloIssnConsulta(Long idTituloIssnConsulta) {
		this.idTituloIssnConsulta = idTituloIssnConsulta;
	}

	public VeiculoPublicacao getVeiculo() {
		return veiculo;
	}

	public void setVeiculo(VeiculoPublicacao veiculo) {
		this.veiculo = veiculo;
	}
}
