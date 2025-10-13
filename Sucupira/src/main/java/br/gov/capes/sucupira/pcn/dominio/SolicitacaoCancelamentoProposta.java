package br.gov.capes.sucupira.pcn.dominio;

import java.util.Date;
import java.util.List;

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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.PessoaFisica;

/**
 * Solicitação de cancelamento de uma proposta de curso novo.
 * @author thiagoad
 *
 */
@Entity
@Table(name="solicitacao_cancelamento_prop", schema="ppg_pcn")
public class SolicitacaoCancelamentoProposta implements PersistDBLog{

	/**
	 * Identificador da solicitação.
	 */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_pcn.sq_solicitacao_canc_prop", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_solicitacao_canc_prop")
	private long id;
	
	/**
	 * Proposta associada a solicitação.
	 */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_proposta_programa")
	private PropostaPrograma propostaPrograma;
	
	/**
	 * Pessoa física que realizou a solicitação.
	 */
	@ManyToOne
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoaFisica;
	
	/**
	 * Situação atual da solicitação de cancelamento de proposta.
	 */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_situacao_atual_solicitacao")
	private HistoricoSolCancelamento situacaoAtualSolicitacao;
	
	/**
	 * Ano da solicitação.
	 */
	@Column(name="an_solicitacao")
	private long ano;
	
	/**
	 * Número da solicitação
	 */
	@Column(name="nr_solicitacao")	
	private long numero;
	
	/**
	 * Data e hora da solicitação
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_solicitacao")
	private Date dataSolicitacao;
	
	/**
	 * Justificativa da solicitação.
	 */
	@Lob
	@Column(name="ds_solicitacao",columnDefinition = "clob")
	private String descricao;
	
	/**
	 * Data e hora que o registro foi alterado pela última vez.
	 */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/**
	 * Usuário que realizou a última alteração no registro.
	 */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	@Transient
	private List<DocumentoSolicitacaoCancelamentoProposta> documentos;

	public String getNumeroAno(){
		return numero + "/" + ano;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PropostaPrograma getPropostaPrograma() {
		return propostaPrograma;
	}

	public void setPropostaPrograma(PropostaPrograma propostaPrograma) {
		this.propostaPrograma = propostaPrograma;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public HistoricoSolCancelamento getSituacaoAtualSolicitacao() {
		return situacaoAtualSolicitacao;
	}

	public void setSituacaoAtualSolicitacao(HistoricoSolCancelamento situacaoAtualSolicitacao) {
		this.situacaoAtualSolicitacao = situacaoAtualSolicitacao;
	}

	public long getAno() {
		return ano;
	}

	public void setAno(long ano) {
		this.ano = ano;
	}

	public long getNumero() {
		return numero;
	}

	public void setNumero(long numero) {
		this.numero = numero;
	}

	public Date getDataSolicitacao() {
		return dataSolicitacao;
	}

	public void setDataSolicitacao(Date dataSolicitacao) {
		this.dataSolicitacao = dataSolicitacao;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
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

	public List<DocumentoSolicitacaoCancelamentoProposta> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<DocumentoSolicitacaoCancelamentoProposta> documentos) {
		this.documentos = documentos;
	}
	
	
}
