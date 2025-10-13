package br.gov.capes.sucupira.ppgcoleta.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBColeta;

@Entity
@Table(name="add_discente_afastamento", schema="ppg_coleta")
public class AddDiscenteAfastamento implements PersistDBColeta {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_discente_afastamento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_discente_afastamento")
	private long id;
	
	
	/** Indica o identificador do Motivo do afastamento */
	@Column(name="ID_MOTIVO_AFASTAMENTO")
	private long idMotivoAfastamento;
	
	/** Indica o identificador do Descrição do Motivo do afastamento */
	@Column(name="DS_MOTIVO_AFASTAMENTO")
	private String dsMotivoAfastamento;
	
	/** Indica a data inicio de afastamento */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_MOTIVO_AFASTAMENTO")
	private Date dtInicioAfastamento;

	/** Indica a data inicio de afastamento */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_MOTIVO_AFASTAMENTO")
	private Date dtFimAfastamento;
	
	/** Representa os principais dados do Discente */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_DISCENTE")
    private AddDiscente addDiscente;
	
	/** Representa o usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o dia e horário do usuário que realizou a última alteração */
	@Column(name="dh_ultima_alteracao")	
	private Date dhUltimaAlteracao;

	
	
	@Override
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;

	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;

	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;

	}

	public long getIdMotivoAfastamento() {
		return idMotivoAfastamento;
	}

	public void setIdMotivoAfastamento(long idMotivoAfastamento) {
		this.idMotivoAfastamento = idMotivoAfastamento;
	}

	public String getDsMotivoAfastamento() {
		return dsMotivoAfastamento;
	}

	public void setDsMotivoAfastamento(String dsMotivoAfastamento) {
		this.dsMotivoAfastamento = dsMotivoAfastamento;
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

	public AddDiscente getAddDiscente() {
		return addDiscente;
	}

	public void setAddDiscente(AddDiscente addDiscente) {
		this.addDiscente = addDiscente;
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
		AddDiscenteAfastamento other = (AddDiscenteAfastamento) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
	

}
