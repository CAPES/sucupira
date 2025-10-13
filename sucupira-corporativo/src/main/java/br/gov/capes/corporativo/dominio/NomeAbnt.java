package br.gov.capes.corporativo.dominio;

import java.io.Serializable;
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
import br.gov.capes.arq.util.StringUtil;

/**
 * Entidade que representa o nome na norma ABNT 
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="nome_abnt",schema="corporativo")
public class NomeAbnt implements PersistDBLog, Serializable {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "corporativo.SQ_NOME_ABNT", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_nome_abreviado_abnt")
	private long id;
	
	/** Pessoa física associada */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_pessoa_fisica")
	private PessoaFisica pessoaFisica;
	
	/** Nome abreviado na norma ABNT */
	@Column(name="nm_abreviado_abnt")
	private String nmAbreviadoAbnt;
	
	/** Representado por um char 'S' ou 'N' */
	@Column(name="in_principal")
	private Character inPrincipal;
	
	/** Usuário que realizou a última alteração */
	@Column(name="DS_USUARIO_ULTIMA_ALTERACAO")
	private String dsUsuarioUltimaAlteracao;
	
	/** Transient que verifica se o nome é na norma ABNT */
	@Transient
	private boolean nomeAbntPrincipal;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="DH_ULTIMA_ALTERACAO")
	private Date dataUltimaAlteracao;
	
	/**
	 * Construtor
	 */
	public NomeAbnt() {
	}

	public NomeAbnt(String nmAbreviadoAbnt) {
		this.nmAbreviadoAbnt = nmAbreviadoAbnt;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public PessoaFisica getPessoaFisica() {
		return pessoaFisica;
	}

	public void setPessoaFisica(PessoaFisica pessoaFisica) {
		this.pessoaFisica = pessoaFisica;
	}

	public String getNmAbreviadoAbnt() {
		return nmAbreviadoAbnt;
	}
	
	public String getNmAbreviadoAbntASCII() {
		return StringUtil.toAscii(nmAbreviadoAbnt);
	}
	
	public void setNmAbreviadoAbnt(String nmAbreviadoAbnt) {
		this.nmAbreviadoAbnt = nmAbreviadoAbnt;
	}

	public Character getInPrincipal() {
		return inPrincipal;
	}

	/**
	 * Método responsável por recuperar o nome principal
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
	
	/**
	 * Método responsável por indica se é o nome principal
	 * 
	 * @return
	 */
	public boolean isPrincipal(){
		if(inPrincipal != null && inPrincipal == 'S')
			return true;
		else
			return false;
	}

	public boolean isNomeAbntPrincipal() {
		return nomeAbntPrincipal;
	}

	public void setNomeAbntPrincipal(boolean nomeAbntPrincipal) {
		this.nomeAbntPrincipal = nomeAbntPrincipal;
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
		
		if(obj instanceof NomeAbnt){
			if(this.getId() != 0)
				return ((NomeAbnt)obj).getId() == this.getId();
			else
				return ((NomeAbnt)obj).getNmAbreviadoAbnt().equalsIgnoreCase(this.getNmAbreviadoAbnt());
		}
		return false;
	}

	public String getDsUsuarioUltimaAlteracao() {
		return dsUsuarioUltimaAlteracao;
	}

	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		this.dsUsuarioUltimaAlteracao = dsUsuarioUltimaAlteracao;
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return dataUltimaAlteracao;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
		this.dataUltimaAlteracao = dhUltimaAlteracao;
	}
	
}
