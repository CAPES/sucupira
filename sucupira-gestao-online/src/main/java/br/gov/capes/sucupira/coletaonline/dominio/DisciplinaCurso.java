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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * Entidade que associa as disciplina ao curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="disciplina_curso", schema="ppg_online")
public class DisciplinaCurso implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_online.sq_disciplina_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_disciplina_curso")
	private long id;
	
	/** Representa as disciplinas que serão associadas ao curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_disciplina")
	private Disciplina disciplina;
	
	/** Representa o programa de pós-graduação relacionado a uma Instituição de Ensino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa_instituicao_ensino")
	private ProgramaInstituicaoEnsino programaInstituicao;
	
	/** Representa o programa de pós-graduação a ser associado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_programa")
	private Programa programa;
	
	/** Representa o curso a ser associado com a Disciplina */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_curso")
	private Curso curso;
	
	/** Representa a data de inclusão do curso */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_INICIO")
	private Date dataInclusao;	
	
	/** Representa a data de exclusão do curso */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_FIM")
	private Date dataExclusao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Construtor padrão
	 */
	public DisciplinaCurso(){
		disciplina = new Disciplina();
		curso = new Curso();
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Disciplina getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(Disciplina disciplina) {
		this.disciplina = disciplina;
	}

	public Curso getCurso() {
		return curso;
	}

	public void setCurso(Curso curso) {
		this.curso = curso;
	}

	public Date getDataInclusao() {
		return dataInclusao;
	}

	public void setDataInclusao(Date dataInclusao) {
		this.dataInclusao = dataInclusao;
	}

	public Date getDataExclusao() {
		return dataExclusao;
	}

	public void setDataExclusao(Date dataExclusao) {
		this.dataExclusao = dataExclusao;
	}

	/**
	 * Calcula a carga horária da disciplina em um curso.
	 * 
	 * @return
	 */
	public long getCargaHoraria(){
		if(!ValidatorUtil.isEmpty(curso) && !ValidatorUtil.isEmpty(disciplina))
			return curso.getEquivalenciaCreditoCargaHoraria() * disciplina.getCreditos();
		else
			return 0;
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

	public ProgramaInstituicaoEnsino getProgramaInstituicao() {
		return programaInstituicao;
	}

	public void setProgramaInstituicao(ProgramaInstituicaoEnsino programaInstituicao) {
		this.programaInstituicao = programaInstituicao;
	}

	public Programa getPrograma() {
		return programa;
	}

	public void setPrograma(Programa programa) {
		this.programa = programa;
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
		
		if(obj instanceof DisciplinaCurso){
			if(this.getId() != 0)
				return ((DisciplinaCurso)obj).getId() == this.getId();
		}
		return false;
	}

}
