package br.gov.capes.sucupira.avaliacao.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.PeriodoAvaliacaoAdapter;
import br.gov.capes.sucupira.gestaoppg.dominio.CalendarioEvento;

/**
 * Entidade que representa o período de avaliação
 * 
 * @author Rafael Amorim
 *
 */
@Entity
@Table(name="periodo_avaliacao", schema="ppg_avaliacao")
public class PeriodoAvaliacao implements PersistDBLog, PeriodoAvaliacaoAdapter{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_PERIODO_AVALIACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_periodo_avaliacao")
	private long id;
	
	/** Representa o tipo de avaliação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_tp_avaliacao")
	private TipoAvaliacao tipoAvaliacao;
	
	/** Indica o período da avaliação */
	@Column(name="nm_periodo_avaliacao")
	private String nmPeriodoAvaliacao;
	
	/** Indica o período de avaliação */
	@OneToMany(fetch=FetchType.LAZY, mappedBy="periodoAvaliacao")
	private List<PeriodoAvaliacaoCalendario> periodosAvaliacaoCanlendario;
	
	/** Indica a data de cadastro */
	@Temporal(TemporalType.DATE)
	@Column(name="dt_cadastro")
	private Date dtCadastro;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient dos calendários de evento */
	@Transient
	private List<CalendarioEvento> calendarioEventos;
	
	/** Transient que representa os eventos removidos do calendário */
	@Transient
	private List<CalendarioEvento> calendarioEventosRemovidos;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoAvaliacao getTipoAvaliacao() {
		return tipoAvaliacao;
	}

	public void setTipoAvaliacao(TipoAvaliacao tipoAvaliacao) {
		this.tipoAvaliacao = tipoAvaliacao;
	}

	public String getNmPeriodoAvaliacao() {
		return nmPeriodoAvaliacao;
	}

	public void setNmPeriodoAvaliacao(String nmPeriodoAvaliacao) {
		this.nmPeriodoAvaliacao = nmPeriodoAvaliacao;
	}

	public List<PeriodoAvaliacaoCalendario> getPeriodosAvaliacaoCanlendario() {
		return periodosAvaliacaoCanlendario;
	}

	public void setPeriodosAvaliacaoCanlendario(
			List<PeriodoAvaliacaoCalendario> periodosAvaliacaoCanlendario) {
		this.periodosAvaliacaoCanlendario = periodosAvaliacaoCanlendario;
	}

	public Date getDtCadastro() {
		return dtCadastro;
	}

	public void setDtCadastro(Date dtCadastro) {
		this.dtCadastro = dtCadastro;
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

	public List<CalendarioEvento> getCalendarioEventos() {
		return calendarioEventos;
	}

	public void setCalendarioEventos(List<CalendarioEvento> calendarioEventos) {
		this.calendarioEventos = calendarioEventos;
	}

	public List<CalendarioEvento> getCalendarioEventosRemovidos() {
		return calendarioEventosRemovidos;
	}

	public void setCalendarioEventosRemovidos(
			List<CalendarioEvento> calendarioEventosRemovidos) {
		this.calendarioEventosRemovidos = calendarioEventosRemovidos;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof PeriodoAvaliacao){
			if(this.getId() != 0)
				return ((PeriodoAvaliacao)obj).getId() == this.getId();
		}
		return false;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
}