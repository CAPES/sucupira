package br.gov.capes.sucupira.avaliacao.dominio;

import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SequenceGenerator;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa um Grupo de Conceito
 * 
 * @author Cristiano Alves
 *
 */
@Entity
@Table(name="grupo_conceito", schema="ppg_avaliacao")
public class GrupoConceito implements PersistDBLog, ICloneable<GrupoConceito> {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_GRUPO_CONCEITO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_grupo_conceito")
	private long id;
	
	/** Nome do grupo de conceito */
	@Column(name="nm_grupo_conceito")
	private String nome;
	
	/** Indica se o grupo está ativo */
	@Column(name="in_ativo")
	private boolean ativo;
	
	/** Usuário que realizou a última alteração */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Data e hora da última alteração */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;
	
	/** Representa os itens de grupo de conceito */
	@OneToMany(mappedBy = "grupoConceito")
	private List<ItemGrupoConceito> itens;
	
	/** Transient que representa os itens de grupo de conceito removidos */
	@Transient
	private List<ItemGrupoConceito> itensRemovidos;

	@Override
	public GrupoConceito clone(){
		return CloneUtil.clone(this);
	}
	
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

	public boolean isAtivo() {
		return ativo;
	}

	public void setAtivo(boolean ativo) {
		this.ativo = ativo;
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

	public List<ItemGrupoConceito> getItens() {
		return itens;
	}

	public void setItens(List<ItemGrupoConceito> itens) {
		this.itens = itens;
	}

	public List<ItemGrupoConceito> getItensRemovidos() {
		return itensRemovidos;
	}

	public void setItensRemovidos(List<ItemGrupoConceito> itensRemovidos) {
		this.itensRemovidos = itensRemovidos;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		GrupoConceito other = (GrupoConceito) obj;
		if (id != other.id)
			return false;
		return true;
	}
}
