package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;

@Entity
@Table(name="AGENDA_AVALIACAO_DESTAQUE",schema="PPG_CLASSIFICACAO_PRODUCAO")
public class AgendaAvaliacaoDestaque implements PersistDBLog {

	
	private static final long serialVersionUID = 2130999129139584953L;

	@Id
	@SequenceGenerator(name="seqAgendaAvaliacaoDestaque", sequenceName="PPG_CLASSIFICACAO_PRODUCAO.SQ_AGENDA_AVALIACAO_DESTAQUE", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqAgendaAvaliacaoDestaque")
	@Column(name="ID_AGENDA_AVALIACAO_DESTAQUE", nullable=false)
	private long id;
	
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_EVENTO_INDICACAO")
	private EventoIndicacaoDestaque evento;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN)
	@JoinColumn(name="ID_AREA_AVALIACAO")
	private AreaAvaliacao areaAvaliacao; 
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO",nullable=false)
	private Date inicioAgenda;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM",nullable=false)
	private Date fimAgenda;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy = "agendaDestaque")
	private List<ConsultorAgendaDestaque> consultores;
	
	@Transient
	private boolean isPossuiFichasPreenchidas;
	
	
	public AgendaAvaliacaoDestaque() {
		super();
		
		evento = new EventoIndicacaoDestaque();
		areaAvaliacao = new AreaAvaliacao();
		
	}


	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Date getInicioAgenda() {
		return inicioAgenda;
	}

	public void setInicioAgenda(Date inicioAgenda) {
		this.inicioAgenda = inicioAgenda;
	}

	public Date getFimAgenda() {
		return fimAgenda;
	}

	public void setFimAgenda(Date fimAgenda) {
		this.fimAgenda = fimAgenda;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}


	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}


	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
	}


	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}


	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}


	public List<ConsultorAgendaDestaque> getConsultores() {
		return consultores;
	}


	public void setConsultores(List<ConsultorAgendaDestaque> consultores) {
		this.consultores = consultores;
	}

	public String getPeriodoFormatado() {
		
		String dataInicial = CalendarUtil.format(this.inicioAgenda, "dd/MM/yyyy");
		String dataFinal = CalendarUtil.format(this.fimAgenda, "dd/MM/yyyy");
		
		return dataInicial + " a " + dataFinal;
		
	}


	public boolean isPossuiFichasPreenchidas() {
		return isPossuiFichasPreenchidas;
	}


	public void setPossuiFichasPreenchidas(boolean isPossuiFichasPreenchidas) {
		this.isPossuiFichasPreenchidas = isPossuiFichasPreenchidas;
	}

	




}
