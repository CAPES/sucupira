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

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.comum.ppg_gestao.adapter.dominio.SolicitacaoAlteracaoCursoAdapter;
import br.gov.capes.sucupira.curso.dominio.Curso;

/**
 * Representa uma solicitação de alteração de curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="sol_alteracao_curso", schema="ppg_gestao")
public class SolicitacaoAlteracaoCurso implements PersistDBLog, SolicitacaoAlteracaoCursoAdapter {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_gestao.sq_sol_alteracao_curso", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="ID_SOL_ALTERACAO_CURSO")
	private long id;
	
	/** Representa o curso solicitado para alteração */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_curso")
	private Curso curso;
	
	/** Representa uma solicitação feira pelo coordenador */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao")
	private SolicitacaoCoordenador solicitacao;
	
	/** Representa o curso antes da alteração */
	@Column(name="NM_CURSO_ORIGEM")
	private String nomeAntigoCurso;
	
	/** Representa o novo curso após a solicitação de alteração */
	@Column(name="NM_CURSO_DESTINO")
	private String nomeNovoCurso;
	
	/** Representa o código do curso antes da alteração */
	@Column(name="CD_CURSO_ORIGEM")
	private String codigoAntigoCurso;
	
	/** Representa o novo código do curso após a solicitação de alteração */
	@Column(name="CD_CURSO_DESTINO")
	private String codigoNovoCurso;
	
	
	
	/** Representa a data de funcionamento do curso após a alteração */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FUNCIONAMENTO_ORIGEM")
	private Date novaDataFuncionamento;
	
	/** Define a data estipulada para desativação do curso */
	@Temporal(TemporalType.DATE)
	@Column(name="DT_FUNCIONAMENTO_DESTINO")
	private Date antigaDataFuncionamento;
	
	/** Data e hora que foi executada a operação solictação */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_EXECUCAO")
	private Date dataExecucao;
	
	/** Data e Hora da ultima alteração feita na entidade*/
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Usuário que fez ultima alteração na entidade*/
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoCoordenador getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCoordenador solicitacao) {
		this.solicitacao = solicitacao;
	}

	public Curso getCurso() {
		return curso;
	}

	public void setCurso(Curso curso) {
		this.curso = curso;
	}

	public String getNomeNovoCurso() {
		return nomeNovoCurso;
	}

	public void setNomeNovoCurso(String nomeNovoCurso) {
		this.nomeNovoCurso = nomeNovoCurso;
	}
	
	public String getCodigoAntigoCurso() {
		return codigoAntigoCurso;
	}

	public void setCodigoAntigoCurso(String codigoAntigoCurso) {
		this.codigoAntigoCurso = codigoAntigoCurso;
	}

	public String getCodigoNovoCurso() {
		return codigoNovoCurso;
	}

	public void setCodigoNovoCurso(String codigoNovoCurso) {
		this.codigoNovoCurso = codigoNovoCurso;
	}

	public Date getNovaDataFuncionamento() {
		return novaDataFuncionamento;
	}

	public void setNovaDataFuncionamento(Date novaDataFuncionamento) {
		this.novaDataFuncionamento = novaDataFuncionamento;
	}

	public String getNomeAntigoCurso() {
		return nomeAntigoCurso;
	}

	public void setNomeAntigoCurso(String nomeAntigoCurso) {
		this.nomeAntigoCurso = nomeAntigoCurso;
	}

	public Date getAntigaDataFuncionamento() {
		return antigaDataFuncionamento;
	}

	public void setAntigaDataFuncionamento(Date antigaDataFuncionamento) {
		this.antigaDataFuncionamento = antigaDataFuncionamento;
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
		SolicitacaoAlteracaoCurso other = (SolicitacaoAlteracaoCurso) obj;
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

	public Date getDataExecucao() {
		return dataExecucao;
	}

	public void setDataExecucao(Date dataExecucao) {
		this.dataExecucao = dataExecucao;
	}
	
	
}
