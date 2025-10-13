package br.gov.capes.sucupira.avaliacao.dominio;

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

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDBLog;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa um Item de Grupo de Conceito
 * 
 * @author Cristiano Alves
 * 
 */
@Entity
@Table(name="item_grupo_conceito", schema="ppg_avaliacao")
public class ItemGrupoConceito implements PersistDBLog, ICloneable<ItemGrupoConceito>, Comparable<ItemGrupoConceito> {
	
	/** Identificador da entidade */
	@Id
	@SequenceGenerator(name="seqGenerator", sequenceName="ppg_avaliacao.SQ_ITEM_GRUPO_CONCEITO", allocationSize = 1)
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqGenerator")
	@Column(name="id_item_grupo_conceito")
	private long id;
	
	/** Representa o grupo de conceito */
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="id_grupo_conceito")
	private GrupoConceito grupoConceito;
	
	/** Indica o nome do item */
	@Column(name="nm_item_grupo_conceito")
	private String nome;
	
	/** Valor do item */
	@Column(name="vl_item_grupo_conceito")
	private Double valorItem;
	
	/** Valor inicial */
	@Column(name="vl_inicio_intervalo")
	private Double valorInicio;
	
	/** Valor final */
	@Column(name="vl_fim_intervalo")
	private Double valorFim;
	
	/** Abreviatura no nome do item */
	@Column(name="sg_item_grupo_conceito")
	private String abreviatura;
	
	/** Ordem do item */
	@Column(name="nr_ordem")
	private long ordem;
	
	/** Data e Hora da ultima alteração feita na entidade */
	@Column(name="ds_usuario_ultima_alteracao")
	private String dsUsuarioUltimaAlteracao;
	
	/** Usuário que a fez ultima alteração na entidade */
	@Temporal(TemporalType.TIMESTAMP)
	@Column(name="dh_ultima_alteracao")
	private Date dhUltimaAlteracao;

	/** Transient que representa a ordem de item anterior */
	@Transient
	private long ordemAnterior;
	
	public ItemGrupoConceito() {
	}
	
	public ItemGrupoConceito(long id) {
		this.id = id;
	}
	
	@Override
	public ItemGrupoConceito clone(){
		ItemGrupoConceito item = CloneUtil.clone(this);
		item.grupoConceito = CloneUtil.cloneCloneable(this.grupoConceito);
		return item;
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
		ItemGrupoConceito other = (ItemGrupoConceito) obj;
		if (id != other.id)
			return false;
		return true;
	}
	
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public GrupoConceito getGrupoConceito() {
		return grupoConceito;
	}

	public void setGrupoConceito(GrupoConceito grupoConceito) {
		this.grupoConceito = grupoConceito;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public Double getValorItem() {
		return valorItem;
	}

	public void setValorItem(Double valorItem) {
		this.valorItem = valorItem;
	}

	public Double getValorInicio() {
		return valorInicio;
	}

	public void setValorInicio(Double valorInicio) {
		this.valorInicio = valorInicio;
	}

	public Double getValorFim() {
		return valorFim;
	}

	public void setValorFim(Double valorFim) {
		this.valorFim = valorFim;
	}

	public String getAbreviatura() {
		return abreviatura;
	}

	public void setAbreviatura(String abreviatura) {
		this.abreviatura = abreviatura;
	}

	public long getOrdem() {
		return ordem;
	}

	public void setOrdem(long ordem) {
		this.ordem = ordem;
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

	public long getOrdemAnterior() {
		return ordemAnterior;
	}

	public void setOrdemAnterior(long ordemAnterior) {
		this.ordemAnterior = ordemAnterior;
	}

	@Override
	public String toString() {
		return this.nome;
	}

	@Override
	public int compareTo(ItemGrupoConceito o) {
		return this.valorItem.compareTo(o.getValorItem()) ;
	}
}
