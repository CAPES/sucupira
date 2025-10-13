package br.gov.capes.sucupira.pcn.dominio;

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
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * Representa uma associação de um curso existente quando a proposta for marcada para 
 * desmembramento, fusão ou reativação de curso cancelado
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_curso_curso", schema="ppg_pcn")
public class AssociacaoCurso implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_curso_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_curso_curso")
	private long id;
	
	/** Representa as propostas de cursos novos */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_prop_curso")
	private PropostaCurso propostaCurso;
	
	/** Representa o curso de pós-graduação */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_curso")
	private Curso curso;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Responsável por inicializar os objetos
	 */
	public void inicializaDados(){
		curso = new Curso();
		propostaCurso = new PropostaCurso();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaCurso getPropostaCurso() {
		return propostaCurso;
	}

	public void setPropostaCurso(PropostaCurso propostaCurso) {
		this.propostaCurso = propostaCurso;
	}

	public Curso getCurso() {
		return curso;
	}

	public void setCurso(Curso curso) {
		this.curso = curso;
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

}
