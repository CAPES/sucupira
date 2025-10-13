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
@Table(name="ADD_TRABALHO_PRODUCAO", schema="ppg_coleta")
public class AddTrabalhoProducao implements PersistDBColeta{

	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "PPG_COLETA.SQ_ADD_TRABALHO_PRODUCAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_ADD_TRABALHO_PRODUCAO")
	private long id;

	/** Trabalho de conclusão na foto */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_TRABALHO_CONCLUSAO")
	private AddProducao addTrabalhoConclusao;
	
	/** Produção associada ao trabalhode de produção */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="ID_ADD_PRODUCAO_INTELECTUAL")
	private AddProducao addProducao;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Identificador do trabalho de conclusão */
	@Column(name="ID_TRAB_CONCLUSAO_PRODUCAO")
	private long idTrabalhoConclusaoProducao;
	
	/** Identificador do trabalho de conclusão */
	@Column(name="ID_TRABALHO_CONCLUSAO")
	private long idTrabalhoConclusao;
	
	/** Identificador da produção intelectual */
	@Column(name="ID_PRODUCAO_INTELECTUAL")
	private long idProducaoIntelectual;
	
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

	public AddProducao getAddTrabalhoConclusao() {
		return addTrabalhoConclusao;
	}

	public void setAddTrabalhoConclusao(AddProducao addTrabalhoConclusao) {
		this.addTrabalhoConclusao = addTrabalhoConclusao;
	}

	public AddProducao getAddProducao() {
		return addProducao;
	}

	public void setAddProducao(AddProducao addProducao) {
		this.addProducao = addProducao;
	}

	public long getIdTrabalhoConclusao() {
		return idTrabalhoConclusao;
	}

	public void setIdTrabalhoConclusao(long idTrabalhoConclusao) {
		this.idTrabalhoConclusao = idTrabalhoConclusao;
	}

	public long getIdProducaoIntelectual() {
		return idProducaoIntelectual;
	}

	public void setIdProducaoIntelectual(long idProducaoIntelectual) {
		this.idProducaoIntelectual = idProducaoIntelectual;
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

	public long getIdTrabalhoConclusaoProducao() {
		return idTrabalhoConclusaoProducao;
	}

	public void setIdTrabalhoConclusaoProducao(long idTrabalhoConclusaoProducao) {
		this.idTrabalhoConclusaoProducao = idTrabalhoConclusaoProducao;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}
	
}
