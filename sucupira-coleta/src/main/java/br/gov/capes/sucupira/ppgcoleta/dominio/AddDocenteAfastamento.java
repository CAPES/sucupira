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

/**
 * Representa uma foto dos principais dados do afastamento do docente.
 * 
 * @author César Awawdeh
 *
 */
@Entity
@Table(name="add_docente_afastamento", schema="ppg_coleta")
public class AddDocenteAfastamento implements PersistDBColeta {

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_docente_afastamento", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_docente_afastamento")
	private long id;
	
	
	/** Indica o identificador do Motivo do afastamento */
	@Column(name="ID_MOTIVO_AFASTAMENTO")
	private long idMotivoAfastamento;
	
	/** Indica o identificador do Descrição do Motivo do afastamento */
	@Column(name="DS_MOTIVO_AFASTAMENTO")
	private String dsMotivoAfastamento;
	
	/** Indica o identificador da Ies */
	@Column(name="ID_IES_AFASTAMENTO")
	private long idIesAfastamento;
	
	/** Indica o identificador da Ies */
	@Column(name="NM_IES_AFASTAMENTO")
	private String nomeIesAfastamento;
	
	
	/** Indica a data inicio de afastamento */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_INICIO_MOTIVO_AFASTAMENTO")
	private Date dtInicioAfastamento;

	/** Indica a data inicio de afastamento */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FIM_MOTIVO_AFASTAMENTO")
	private Date dtFimAfastamento;
	
	/** Representa os principais dados do Docente */
    @org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_ADD_DOCENTE")
    private AddDocente addDocente;
	
	/** Representa o usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Representa o usuário que realizou a última alteração */
	@Column(name="dh_ultima_alteracao")	
	private Date dhUltimaAlteracao;
	
	
	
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

	public long getIdIesAfastamento() {
		return idIesAfastamento;
	}

	public void setIdIesAfastamento(long idIesAfastamento) {
		this.idIesAfastamento = idIesAfastamento;
	}

	public String getNomeIesAfastamento() {
		return nomeIesAfastamento;
	}

	public void setNomeIesAfastamento(String nomeIesAfastamento) {
		this.nomeIesAfastamento = nomeIesAfastamento;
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

	

	public AddDocente getAddDocente() {
		return addDocente;
	}

	public void setAddDocente(AddDocente addDocente) {
		this.addDocente = addDocente;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {
		// TODO Auto-generated method stub
		return dsUsuarioUltimaAlteracao;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;

	}

	@Override
	public Date getDhUltimaAlteracao() {
		// TODO Auto-generated method stub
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

}
