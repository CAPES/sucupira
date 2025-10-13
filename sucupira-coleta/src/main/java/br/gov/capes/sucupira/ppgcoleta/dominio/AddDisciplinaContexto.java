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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBColeta;

/**
 * Representa uma foto das ï¿½reas de concentração associadas a uma disciplina.
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="add_disciplina_contexto", schema="ppg_coleta")
public class AddDisciplinaContexto implements PersistDBColeta{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_coleta.sq_add_disciplina_contexto", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_add_disciplina_contexto")
	private long id;
	
	/** Representa os principais dados de programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_foto_programa")
	private AddPrograma addPrograma;
	
	/** Representa os principais dados de Disciplina */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_disciplina")
	private AddDisciplina addDisciplina;
	
	/** Representa os principais dados de linha de pesquisa, projeto e natureza de 
	 * pesquisa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_add_contexto")
	private AddContexto addContexto;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Transient que indica a Área de Concentração */
	@Transient
	private long idAreaConcentracao;
	
	@Transient
	private long idDisciplinaCurso;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public AddDisciplina getAddDisciplina() {
		return addDisciplina;
	}

	public void setAddDisciplina(AddDisciplina addDisciplina) {
		this.addDisciplina = addDisciplina;
	}

	public AddContexto getAddContexto() {
		return addContexto;
	}

	public void setAddContexto(AddContexto addContexto) {
		this.addContexto = addContexto;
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

	public long getIdAreaConcentracao() {
		return idAreaConcentracao;
	}

	public void setIdAreaConcentracao(long idAreaConcentracao) {
		this.idAreaConcentracao = idAreaConcentracao;
	}

	public AddPrograma getAddPrograma() {
		return addPrograma;
	}

	public void setAddPrograma(AddPrograma addPrograma) {
		this.addPrograma = addPrograma;
	}

	public long getIdDisciplinaCurso() {
		return idDisciplinaCurso;
	}

	public void setIdDisciplinaCurso(long idDisciplinaCurso) {
		this.idDisciplinaCurso = idDisciplinaCurso;
	}

}
