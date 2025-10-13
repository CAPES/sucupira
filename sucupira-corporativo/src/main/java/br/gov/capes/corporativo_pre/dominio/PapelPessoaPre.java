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
import br.gov.capes.corporativo.dominio.TipoPapelPessoa;

/**
 * Entidade que relaciona o papel à Pessoa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="papel_pessoa", schema="corporativo_pre")
public class PapelPessoaPre implements PersistDB{
	
	/** Identificador do entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_papel_pessoa", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_papel_pessoa")
	private long id;
	
	/** Associa pessoa ao Papel Pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa")
	private PessoaPre pessoa;
	
	/** Associa Tipo Papel Pessoa ao Papel Pessoa */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_tipo_papel")
	private TipoPapelPessoa tipoPapel;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Número da versão */
	@Column(name="nr_versao")
	private Integer nrVersao;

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

	public TipoPapelPessoa getTipoPapel() {
		return tipoPapel;
	}

	public void setTipoPapel(TipoPapelPessoa tipoPapel) {
		this.tipoPapel = tipoPapel;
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

}
