package br.gov.capes.sucupira.minter_dinter.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Entidade que representa o relacionamento entre um docente e uma disciplina no projeto minter dinter
 * @author Rafael Amorim
 *
 */

@Entity
@Table(name = "DOCENTE_DISCIPL_MINTER_DINTER", schema = "ppg_minter_dinter")
public class DocenteDisciplinaMinterDinter implements PersistDBLog  {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_minter_dinter.SQ_DOCENTE_DISC_MINTER_DINTER", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_docen_disci_minter_dinter")
	private long id;
	
	/** Indica a disciplina relacionada ao docente */
	@ManyToOne
	@JoinColumn(name="id_disciplina_minter_dinter")
	private DisciplinaMinterDinter disciplina;
	
	/** Indica o docente que está relacionado à disciplina */
	@ManyToOne
	@JoinColumn(name="id_docente_minter_dinter")
	private DocenteMinterDinter docente;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que realizou a última alteração */
	@Column(name = "ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;

	public void inicializarDados(){
		setDocente(new DocenteMinterDinter());
		setDisciplina(new DisciplinaMinterDinter());
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public DisciplinaMinterDinter getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(DisciplinaMinterDinter disciplina) {
		this.disciplina = disciplina;
	}

	public DocenteMinterDinter getDocente() {
		return docente;
	}

	public void setDocente(DocenteMinterDinter docente) {
		this.docente = docente;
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

}
