package br.gov.capes.sucupira.coletaonline.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;

@Entity
@Table(name = "discente_afastamento", schema = "ppg_online")
public class DiscenteAfastamento implements PersistDBLog {

	private static final long serialVersionUID = -7521757927181967947L;

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_ONLINE.SQ_DISCENTE_AFASTAMENTO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_DISCENTE_AFASTAMENTO")
	private long id;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_MOTIVO_AFASTAMENTO")
	private MotivoAfastamento motivoAfastamento;
	
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="ID_DISCENTE")
	private Discente discente;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_AFASTAMENTO")
	private Date dtInicioAfastamento;
	
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_AFASTAMENTO")
	private Date dtFimAfastamento;
	
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dhUltimaAlteracao;
	
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public MotivoAfastamento getMotivoAfastamento() {
		return motivoAfastamento;
	}

	public void setMotivoAfastamento(MotivoAfastamento motivoAfastamento) {
		this.motivoAfastamento = motivoAfastamento;
	}

	public Discente getDiscente() {
		return discente;
	}

	public void setDiscente(Discente discente) {
		this.discente = discente;
	}

	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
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
		DiscenteAfastamento other = (DiscenteAfastamento) obj;
		if (id != other.id)
			return false;
		return true;
	}

	public Date getDtInicioAfastamento() {
		return dtInicioAfastamento;
	}

	public void setDtInicioAfastamento(Date dtInicioAfastamento) {
		this.dtInicioAfastamento = dtInicioAfastamento;
	}

	public Date getDtFimAfastamento() {
		return dtFimAfastamento;
	}

	public void setDtFimAfastamento(Date dtFimAfastamento) {
		this.dtFimAfastamento = dtFimAfastamento;
	}

}
