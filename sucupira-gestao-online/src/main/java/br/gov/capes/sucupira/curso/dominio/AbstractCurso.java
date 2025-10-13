package br.gov.capes.sucupira.curso.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.NivelAcademico;

/**
 * Entidade que representa a abstração de Curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="curso", schema="curso")
@Inheritance(strategy=InheritanceType.JOINED)
@DiscriminatorColumn(name="tp_curso",discriminatorType=DiscriminatorType.STRING)
public abstract class AbstractCurso implements PersistDBLog{
		
	/** Identificador da entidade */
	private long id;
	
	/** Indica o tipo de curso */
	private char tipoCurso;
	
	/** Usuário que realizou a última alteração */
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	private Date dhUltimaAlteracao;	
	
	/** Versão */
	private Short nrVersao;	
	
	/** Tipo de curso */
	private TipoCurso tipo;
	
	/** Nivel acadêmico do curso */
	private NivelAcademico nivelAcademico;

	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "curso.sq_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_curso")
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}


	@Column(name="tp_curso")
	public char getTipoCurso() {
		return tipoCurso;
	}

	public void setTipoCurso(char tipoCurso) {
		this.tipoCurso = tipoCurso;
	}

	@Column(name="nr_versao")
	public Short getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Short nrVersao) {
		this.nrVersao = nrVersao;
	}

	@Transient
	public TipoCurso getTipo() {
		return tipo;
	}

	public void setTipo(TipoCurso tipo) {
		this.tipo = tipo;
	}

	@Column(name = "ds_usuario_ultima_alteracao")
	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	public Date getDhUltimaAlteracao() {
		return dhUltimaAlteracao;
	}

	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dhUltimaAlteracao = dhUltimaAlteracao;
	}

	@ManyToOne
	@JoinColumn(name="id_nivel_academico")
	public NivelAcademico getNivelAcademico() {
		return nivelAcademico;
	}

	public void setNivelAcademico(NivelAcademico nivelAcademico) {
		this.nivelAcademico = nivelAcademico;
	}
	
}
