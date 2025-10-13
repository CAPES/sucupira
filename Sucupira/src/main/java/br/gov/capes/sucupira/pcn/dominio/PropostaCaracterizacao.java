package br.gov.capes.sucupira.pcn.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa a caracterização da proposta de programa/curso
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="prop_caracterizacao", schema="ppg_pcn")
public class PropostaCaracterizacao implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_prop_caracterizacao", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_prop_caracterizacao")
	private long id;
	
	/** Representa a proposta de programa ou de curso */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_prop_programa")
	private PropostaPrograma proposta;
	
	/** Indica a contextualização */
	@Lob
	@Column(name="ds_contextualizacao", columnDefinition="CLOB")
	private String contextualizacao;
	
	/** Indica o histórico de um requerido curso */
	@Lob
	@Column(name="ds_informacao_curso", columnDefinition="CLOB")
	private String historicoCurso;
	
	/** Indica a cooperação de intercâmbio */
	@Lob
	@Column(name="ds_cooperacao_intercambio", columnDefinition="CLOB")
	private String cooperacaoIntercambio;
	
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

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
	}

	public String getContextualizacao() {
		return contextualizacao;
	}

	public void setContextualizacao(String contextualizacao) {
		this.contextualizacao = contextualizacao;
	}

	public String getHistoricoCurso() {
		return historicoCurso;
	}

	public void setHistoricoCurso(String historicoCurso) {
		this.historicoCurso = historicoCurso;
	}

	public String getCooperacaoIntercambio() {
		return cooperacaoIntercambio;
	}

	public void setCooperacaoIntercambio(String cooperacaoIntercambio) {
		this.cooperacaoIntercambio = cooperacaoIntercambio;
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
