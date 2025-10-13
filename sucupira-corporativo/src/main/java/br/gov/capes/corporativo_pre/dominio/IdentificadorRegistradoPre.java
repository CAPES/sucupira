package br.gov.capes.corporativo_pre.dominio;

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

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.corporativo.dominio.Pais;
import br.gov.capes.corporativo.dominio.TipoIdentificadorRegistrado;
import br.gov.capes.corporativo.dominio.Uf;

/**
 * Entidade que representa os tipos de documento associado a pessoa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="identificador_registrado", schema="corporativo_pre")
public class IdentificadorRegistradoPre implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_identificador_registrado", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_identificador_registrado")
	private long id;
	
	/** Indica o documento de pessoa */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pessoa")
	private PessoaPre pessoa;
	
	/** Representa o número de documento */
	@Column(name="ds_identificador_registrado")
	private String numero;
	
	/** Tipo do identificador */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_tipo_identificador")
	private TipoIdentificadorRegistrado tipo;
	
	/** Indica o órgão expedidor do documento */
	@Column(name="nm_orgao_expedidor")
	private String orgaoExpedidor;
	
	/** Data de início da validade do documento */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_inicio_validade")
	private Date inicioValidade;
	
	/** Data de fim da validade do documento */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_fim_validade")
	private Date fimValidade;
	
	/** Número da versão */
	@Column(name = "nr_versao")
	private Integer nrVersao;
	
	/** Representa o país expedidor do documento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pais_expedidor")
	private Pais paisExpedidor;
	
	/** Representa o estado expedidor do documento */
	@Fetch(FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_uf_orgao_expedidor")
	private Uf ufOrgaoExpediror;
	
	/** Data da expedição do documento */
	@Temporal(TemporalType.DATE)
	@Column(name = "dt_expedicao")
	private Date dataExpedicao;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaPre getPessoa() {
		return pessoa;
	}

	public void setPessoa(PessoaPre pessoa) {
		this.pessoa = pessoa;
	}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public TipoIdentificadorRegistrado getTipo() {
		return tipo;
	}

	public void setTipo(TipoIdentificadorRegistrado tipo) {
		this.tipo = tipo;
	}

	public String getOrgaoExpedidor() {
		return orgaoExpedidor;
	}

	public void setOrgaoExpedidor(String orgaoExpedidor) {
		this.orgaoExpedidor = orgaoExpedidor;
	}

	public Date getInicioValidade() {
		return inicioValidade;
	}

	public void setInicioValidade(Date inicioValidade) {
		this.inicioValidade = inicioValidade;
	}

	public Date getFimValidade() {
		return fimValidade;
	}

	public void setFimValidade(Date fimValidade) {
		this.fimValidade = fimValidade;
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

	public Integer getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Integer nrVersao) {
		this.nrVersao = nrVersao;
	}

	public Pais getPaisExpedidor() {
		return paisExpedidor;
	}

	public void setPaisExpedidor(Pais paisExpedidor) {
		this.paisExpedidor = paisExpedidor;
	}

	public Uf getUfOrgaoExpediror() {
		return ufOrgaoExpediror;
	}

	public void setUfOrgaoExpediror(Uf ufOrgaoExpediror) {
		this.ufOrgaoExpediror = ufOrgaoExpediror;
	}

	public Date getDataExpedicao() {
		return dataExpedicao;
	}

	public void setDataExpedicao(Date dataExpedicao) {
		this.dataExpedicao = dataExpedicao;
	}

}
