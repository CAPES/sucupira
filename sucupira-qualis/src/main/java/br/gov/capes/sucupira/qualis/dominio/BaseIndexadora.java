package br.gov.capes.sucupira.qualis.dominio;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Representa as bases indexadoras dos periódicos.
 *
 * @author Thalisson Muriel
 *
 */
@Entity
@Table(name="base_indexadora", schema="ppg_qualis")
public class BaseIndexadora implements PersistDBLog, Comparable<BaseIndexadora>{
	
	public final static long JCR = 22;
	public final static long SCImago = 23;
	public final static long INDICE_H = 31;
	public final static long CITES_PER_DOC = 32;
	public final static long JCR_5_YEAR = 208;
	
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name = "seqGenerator", sequenceName = "ppg_qualis.sq_base_indexadora", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_base_indexadora")
	private long id;
	
	@Column(name="nm_base_indexadora")
	private String nome;
	
	@Column(name="ds_base_indexadora")
	private String descricao;
	
	@Column(name="tp_base_indexadora")
	private String tipo;
	
	@Column(name="vl_base_indexadora")
	private String valor;
	
	/** Usuário que realizou a última alteração. */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração. */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;	
	
	@Transient
	private boolean selecionada = false;	

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getValor() {
		return valor;
	}

	public void setValor(String valor) {
		this.valor = valor;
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
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof BaseIndexadora)
			if(ValidatorUtil.isNotEmpty(this.getNome()))
				return ((BaseIndexadora)obj).getNome().equalsIgnoreCase(this.getNome());
		
		return false;
	}
	
	@Override
	public int compareTo(BaseIndexadora b) {
		return nome.compareToIgnoreCase(b.getNome());
	}

	public boolean isSelecionada() {
		return selecionada;
	}

	public void setSelecionada(boolean selecionada) {
		this.selecionada = selecionada;
	}
	
}