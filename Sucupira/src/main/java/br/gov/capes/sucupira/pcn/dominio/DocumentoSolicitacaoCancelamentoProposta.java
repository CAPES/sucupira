package br.gov.capes.sucupira.pcn.dominio;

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
 * Classe que representa um documento associado a uma solicitação de cancelamento de proposta.
 * @author thiagoad
 *
 */
@Entity
@Table(name="solicitacao_cancelamento_doc", schema="ppg_pcn")
public class DocumentoSolicitacaoCancelamentoProposta implements PersistDBLog{

	/**
	 * Identificador do registro
	 */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_solicitacao_canc_doc", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_solicitacao_canc_doc")
	private long id;
	
	/** Solicitação de cancelamento associada ao documento. */
	@ManyToOne
	@JoinColumn(name="id_solicitacao_canc_prop")
	private SolicitacaoCancelamentoProposta solicitacaoCancelamento;
	
	/** Identificador do Documento */
	@Column(name="ID_DOCUMENTO")
	private long idDocumento;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/**
	 * Data e hora da última alteração efetuada no registro.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SolicitacaoCancelamentoProposta getSolicitacaoCancelamento() {
		return solicitacaoCancelamento;
	}

	public void setSolicitacaoCancelamento(SolicitacaoCancelamentoProposta solicitacaoCancelamento) {
		this.solicitacaoCancelamento = solicitacaoCancelamento;
	}

	public long getIdDocumento() {
		return idDocumento;
	}

	public void setIdDocumento(long idDocumento) {
		this.idDocumento = idDocumento;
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
