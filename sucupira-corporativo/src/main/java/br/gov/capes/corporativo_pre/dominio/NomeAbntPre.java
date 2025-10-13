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
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;

/**
 * Representa a abreviatura do nome de uma pessoa
 * 
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="nome_abnt",schema="corporativo_pre")
public class NomeAbntPre implements PersistDBLog{
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo_pre.sq_nome_abnt", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_nome_abreviado_abnt")
	private long id;
	
	/** Indica o nome abreviado de pessoa física */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisicaPre pessoaFisica;
	
	/** Abreviatura do nome na norma ABNT */
	@Column(name="nm_abreviado_abnt")
	private String nmAbreviadoAbnt;
	
	/** Representado por um char 'S' ou 'N' */
	@Column(name="in_principal",columnDefinition="char")
	private Character inPrincipal;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Nome principal na norma ABNT */
	@Transient
	private boolean nomeAbntPrincipal;
	
	/**
	 * Construtor
	 */
	public NomeAbntPre() {
	}
	
	/**
	 * Construtor parametrizado
	 * 
	 * @param nmAbreviadoAbnt
	 */
	public NomeAbntPre(String nmAbreviadoAbnt) {
		this.nmAbreviadoAbnt = nmAbreviadoAbnt;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaFisicaPre getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisicaPre pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public String getNmAbreviadoAbnt() {
		return nmAbreviadoAbnt;
	}

	public void setNmAbreviadoAbnt(String nmAbreviadoAbnt) {
		this.nmAbreviadoAbnt = nmAbreviadoAbnt;
	}

	public Character getInPrincipal() {
		return inPrincipal;
	}

	/**
	 * Indica se é o nome principal
	 * 
	 * @param inPrincipal
	 */
	public void setInPrincipal(Character inPrincipal) {
		this.inPrincipal = inPrincipal;
		if(inPrincipal != null && inPrincipal == 'S') {
			nomeAbntPrincipal = true;
		} else {
			nomeAbntPrincipal = false;
		}
	}

	public boolean isNomeAbntPrincipal() {
		return nomeAbntPrincipal;
	}

	public void setNomeAbntPrincipal(boolean nomeAbntPrincipal) {
		this.nomeAbntPrincipal = nomeAbntPrincipal;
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
		
		if(obj instanceof NomeAbntPre){
			if(this.getId() != 0)
				return ((NomeAbntPre)obj).getId() == this.getId();
		}
		return false;
	}
	
}