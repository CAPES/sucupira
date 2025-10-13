package br.gov.capes.sucupira.gestaoppg.dominio;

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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pessoa;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * Entidade que representa a situação do curso
 * 
 * @author Igor Linnik
 *
 */
@Entity
@Table(name="CURSO_SITUACAO",schema="PPG_GESTAO")
public class SituacaoCurso implements PersistDBLog {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.SQ_CURSO_SITUACAO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_CURSO_SITUACAO")
	private long id;
	
	/** Representa o curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_CURSO")
	private Curso curso;
	
	/** Representa o tipo de situação do curso */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_TIPO_SITUACAO")
	private TipoSituacao tipoSituacao;
	
	/** Representa a data de cadastro do curso */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DH_SITUACAO_CURSO")
	private Date dataCadastro;
	
	/** Indica a data de alteração da situação de um curso */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DT_SITUACAO_CURSO")
	private Date dataAlteracaoSituacao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que relaciona a entidade Pessoa a entidade SituacaoCurso */
	@Transient
	private Pessoa pessoa;

	@Transient
	private SituacaoCurso situacoesPosteriores;
	
	@Override
	public long getId() {
		return this.id;
	}

	@Override
	public void setId(long id) {
		this.id = id;		
	}

	public Curso getCurso() {
		return curso;
	}

	public void setCurso(Curso curso) {
		this.curso = curso;
	}

	public TipoSituacao getTipoSituacao() {
		return tipoSituacao;
	}

	public void setTipoSituacao(TipoSituacao tipoSituacao) {
		this.tipoSituacao = tipoSituacao;
	}

	public Date getDataCadastro() {
		return dataCadastro;
	}

	public void setDataCadastro(Date dataCadastro) {
		this.dataCadastro = dataCadastro;
	}
	
	public Pessoa getPessoa() {
		return pessoa;
	}

	public void setPessoa(Pessoa pessoa) {
		this.pessoa = pessoa;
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
		SituacaoCurso other = (SituacaoCurso) obj;
		if (id != other.id)
			return false;
		return true;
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

	public Date getDataAlteracaoSituacao() {
		return dataAlteracaoSituacao;
	}

	public void setDataAlteracaoSituacao(Date dataAlteracaoSituacao) {
		this.dataAlteracaoSituacao = dataAlteracaoSituacao;
	}

	public SituacaoCurso getSituacoesPosteriores() {
		return situacoesPosteriores;
	}

	public void setSituacoesPosteriores(SituacaoCurso situacoesPosteriores) {
		this.situacoesPosteriores = situacoesPosteriores;
	}
	
}
