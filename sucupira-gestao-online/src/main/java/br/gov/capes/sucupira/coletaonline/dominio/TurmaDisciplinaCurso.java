package br.gov.capes.sucupira.coletaonline.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Entidade que representa a relação entre uma turma e uma disciplinaCurso
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="TURMA_DISCIPLINA_CURSO", schema="ppg_online")
public class TurmaDisciplinaCurso implements PersistDBLog{
	
	/** Identificador da Entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_turma_disciplina_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_TURMA_DISCIPLINA_CURSO")
	private long id;

	/** Representa a turma associada a DisciplinaCurso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_turma")
	private Turma turma;
	
	/** Representa a disciplina associada a um curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_disciplina")
	private Disciplina disciplina;
	
	/** Representa o programa de pós-graduação de uma instituição de ensino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicaoEnsino;
	
	/** DisciplinaCurso associado a turma */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_disciplina_curso")
	private DisciplinaCurso disciplinaCurso;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public TurmaDisciplinaCurso(){
		this.turma = new Turma();
		this.disciplinaCurso = new DisciplinaCurso();
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Turma getTurma() {
		return turma;
	}

	public void setTurma(Turma turma) {
		this.turma = turma;
	}

	public DisciplinaCurso getDisciplinaCurso() {
		return disciplinaCurso;
	}

	public void setDisciplinaCurso(DisciplinaCurso disciplinaCurso) {
		this.disciplinaCurso = disciplinaCurso;
	}
	
	public Curso getCurso(){
		return disciplinaCurso.getCurso();
	}
	
	public void setCurso(Curso curso){
		this.disciplinaCurso.setCurso(curso);;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof TurmaDisciplinaCurso){
			if(this.getId() != 0)
				return ((TurmaDisciplinaCurso)obj).getId() == this.getId();
		}
		return false;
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

	public Disciplina getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(Disciplina disciplina) {
		this.disciplina = disciplina;
	}

	public ProgramaInstituicaoEnsino getProgramaInstituicaoEnsino() {
		return programaInstituicaoEnsino;
	}

	public void setProgramaInstituicaoEnsino(
			ProgramaInstituicaoEnsino programaInstituicaoEnsino) {
		this.programaInstituicaoEnsino = programaInstituicaoEnsino;
	}
}
