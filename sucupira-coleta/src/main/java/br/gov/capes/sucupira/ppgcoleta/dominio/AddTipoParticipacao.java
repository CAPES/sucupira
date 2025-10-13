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
 * Representa uma foto dos principais dados do tipo de participação.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_tipo_participacao", schema="ppg_coleta")
public class AddTipoParticipacao implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_tipo_participacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_tipo_participacao")
	private long id;
	
	/** Representa os principais dados do participante externo */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_participante_externo")
	private AddParticipanteExterno addParticipante;
	
	/** Identificador do tipo de participante */
	@Column(name="id_tp_participacao")
	private long idTipoParticipacao;
	
	/** Identificador do tipo de participação participante */
	@Column(name="ID_TP_PART_PARTICIPANTE")
	private long idTipoPartParticipante;
	
	/** Indica o tipo de participante */
	@Column(name="nm_tp_participacao")
	private String tipoParticipacao;
	
	/** Data de início de vigência do tipo de participação */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_INICIO")
	private Date dataInicio;
	
	/** Data de fim de vigência do tipo de participação */
	@Temporal(TemporalType.DATE)
	@Column(name = "DT_FIM")
	private Date dataFim;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddParticipanteExterno getAddParticipante() {
		return addParticipante;
	}

	public void setAddParticipante(AddParticipanteExterno addParticipante) {
		this.addParticipante = addParticipante;
	}

	public long getIdTipoParticipacao() {
		return idTipoParticipacao;
	}

	public void setIdTipoParticipacao(long idTipoParticipacao) {
		this.idTipoParticipacao = idTipoParticipacao;
	}

	public String getTipoParticipacao() {
		return tipoParticipacao;
	}

	public void setTipoParticipacao(String tipoParticipacao) {
		this.tipoParticipacao = tipoParticipacao;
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

	public Date getDataInicio() {
		return dataInicio;
	}

	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}

	public Date getDataFim() {
		return dataFim;
	}

	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public long getIdTipoPartParticipante() {
		return idTipoPartParticipante;
	}

	public void setIdTipoPartParticipante(long idTipoPartParticipante) {
		this.idTipoPartParticipante = idTipoPartParticipante;
	}

}
