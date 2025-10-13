package br.gov.capes.sucupira.classificacao_producao.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.IdClass;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

@IdClass(EventoIndicacaoAnoId.class)
@Entity
@Table(schema = "PPG_CLASSIFICACAO_PRODUCAO", name = "EVENTO_INDICACAO_ANO")
public class EventoIndicacaoAno implements PersistDBLog {

	private static final long serialVersionUID = -9171123968309985126L;

	@Id
	@Column(name="ID_EVENTO_INDICACAO", nullable=false)
	private long eventoDestaqueId;
	
	@Id
	@Column(name="AN_BASE", nullable=false)
	private int anoBase;
	
	@Column(name="NR_PERIODO")
	private Integer periodo;
	
    @ManyToOne
    @JoinColumn(name="ID_EVENTO_INDICACAO", referencedColumnName="ID_EVENTO_INDICACAO", insertable = false, updatable = false)
    private EventoIndicacaoDestaque evento;
    
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO",nullable=false)
	private String dsUsuarioUltimaAlteracao;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO",nullable=false)
	private Date dhUltimaAlteracao;
	
	@Override
	public long getId() {
		return 0;
	}

	@Override
	public void setId(long id) {
	}

	public long getEventoDestaqueId() {
		return eventoDestaqueId;
	}

	public void setEventoDestaqueId(long eventoDestaqueId) {
		this.eventoDestaqueId = eventoDestaqueId;
	}

	public int getAnoBase() {
		return anoBase;
	}

	public void setAnoBase(int anoBase) {
		this.anoBase = anoBase;
	}

	public Integer getPeriodo() {
		return periodo;
	}

	public void setPeriodo(Integer periodo) {
		this.periodo = periodo;
	}

	public EventoIndicacaoDestaque getEvento() {
		return evento;
	}

	public void setEvento(EventoIndicacaoDestaque evento) {
		this.evento = evento;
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

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + anoBase;
		result = prime * result + (int) (eventoDestaqueId ^ (eventoDestaqueId >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		EventoIndicacaoAno other = (EventoIndicacaoAno) obj;
		if (anoBase != other.anoBase)
			return false;
		if (eventoDestaqueId != other.eventoDestaqueId)
			return false;
		return true;
	}

}
