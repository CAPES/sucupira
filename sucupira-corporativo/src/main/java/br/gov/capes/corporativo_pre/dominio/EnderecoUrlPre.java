package br.gov.capes.corporativo_pre.dominio;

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

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.corporativo.dominio.TipoFinalidadeEndereco;

/**
 * Entidade que representa a URL relacionada a pessoa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="endereco_url", schema="corporativo_pre")
public class EnderecoUrlPre implements PersistDB{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_endereco_url", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_endereco_url")
	private long id;
	
	/** Representa o endereço eletrônico de pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa")
	private PessoaPre pessoa;
	
	/** Representa o endereço URL */
	@Column(name="ds_url")
	private String url;
	
	/** Indica o tipo de endereço eletrônico */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_finalidade_endereco")
	private TipoFinalidadeEndereco tipo;
	
	/** Indica se está ativo */
	@Column(name="in_principal_finalidade",columnDefinition="char")
	private String ativo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String usuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dataUltimaAlteracao;

	/** Número da versão */
	@Column(name="nr_versao")
	private Long nrVersao;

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

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public TipoFinalidadeEndereco getTipo() {
		return tipo;
	}

	public void setTipo(TipoFinalidadeEndereco tipo) {
		this.tipo = tipo;
	}

	public String getAtivo() {
		return ativo;
	}

	public void setAtivo(String ativo) {
		this.ativo = ativo;
	}

	public String getUsuarioUltimaAlteracao() {
		return usuarioUltimaAlteracao;
	}

	public void setUsuarioUltimaAlteracao(String usuarioUltimaAlteracao) {
		this.usuarioUltimaAlteracao = usuarioUltimaAlteracao;
	}

	public Date getDataUltimaAlteracao() {
		return dataUltimaAlteracao;
	}

	public void setDataUltimaAlteracao(Date dataUltimaAlteracao) {
		this.dataUltimaAlteracao = dataUltimaAlteracao;
	}

	public Long getNrVersao() {
		return nrVersao;
	}

	public void setNrVersao(Long nrVersao) {
		this.nrVersao = nrVersao;
	}	

}
