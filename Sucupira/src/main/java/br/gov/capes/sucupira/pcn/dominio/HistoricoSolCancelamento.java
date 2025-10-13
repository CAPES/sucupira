package br.gov.capes.sucupira.pcn.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Classe que representa uma entrada no histórico da solicitação de cancelamento de proposta.
 * @author thiagoad
 *
 */
@Entity
@Table(name="historico_solicitacao_canc", schema="ppg_pcn")
public class HistoricoSolCancelamento implements PersistDBLog{
	
	/**
	 * Identificador do registro de histórico.
	 */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_historico_solicitacao_canc", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_historico_solicitacao_canc")
	private long id;
	
	/** Indica o programa de pós-graduação da Instituição de Ensino */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_solicitacao_canc_prop")
	private SolicitacaoCancelamentoProposta solicitacao;
	
	/** Indica o programa de pós-graduação da Instituição de Ensino */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoaFisica;
	
	/**
	 * Status da solicitação.
	 */
	@Column(name="st_solicitacao")
	private int status;
	
	/**
	 * Data e hora da situação do histórico.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_situacao")
	private Date dataSituacao;
	
	/**
	 * Observação associada ao histórico.
	 */
	@Lob
	@Column(name="ds_observacao",columnDefinition = "clob")
	private String observacao;
	
	/**
	 * Usuário que realizou a última alteração.
	 */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Data e hora da última alteração.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Status da solicitação de cancelamento.
	 */
	@Transient
	private StatusSolicitacaoCancelamento statusSolicitacao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoCancelamentoProposta getSolicitacao() {
		return solicitacao;
	}

	public void setSolicitacao(SolicitacaoCancelamentoProposta solicitacao) {
		this.solicitacao = solicitacao;
	}

	
	
	
	
	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
		statusSolicitacao = new StatusSolicitacaoCancelamento(status);
	}
	
	public String getDescricaoStatus(){
		return StatusSolicitacaoCancelamento.getDescricao(status);
	}
	
	public Date getDataSituacao() {
		return dataSituacao;
	}

	public void setDataSituacao(Date dataSituacao) {
		this.dataSituacao = dataSituacao;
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

	public StatusSolicitacaoCancelamento getStatusSolicitacao() {
		return statusSolicitacao;
	}

	public void setStatusSolicitacao(StatusSolicitacaoCancelamento statusSolicitacao) {
		this.statusSolicitacao = statusSolicitacao;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

}
