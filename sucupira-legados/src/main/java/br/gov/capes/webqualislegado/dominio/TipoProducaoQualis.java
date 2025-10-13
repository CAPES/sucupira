package br.gov.capes.webqualislegado.dominio;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa os Tipos de Produção Qualis Capes
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="tipo_producao", schema="webqualis")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoProducaoQualis implements PersistDB, ICloneable<TipoProducaoQualis>{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tipo_producao")
	private long id;
	
	/** Representa o tipo de natureza da produção */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_tipo_natureza_producao")
	private TipoNaturezaProducao tipoNaturezaProducao;
	
	/** Indica o nome do tipo de produção */
	@Column(name="nm_tipo_producao")
	private String nmTipoProducao;
	
	/** Indica a forma Qualificação */
	@Column(name="sg_forma_classificacao")
	private Character sgFormaClassificacao;
	
	@Override
	public TipoProducaoQualis clone(){
		TipoProducaoQualis tipoProducaoQualis = CloneUtil.clone(this);
		tipoProducaoQualis.tipoNaturezaProducao = CloneUtil.cloneCloneable(this.tipoNaturezaProducao);
		return tipoProducaoQualis;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoNaturezaProducao getTipoNaturezaProducao() {
		return tipoNaturezaProducao;
	}

	public void setTipoNaturezaProducao(TipoNaturezaProducao tipoNaturezaProducao) {
		this.tipoNaturezaProducao = tipoNaturezaProducao;
	}

	public String getNmTipoProducao() {
		return nmTipoProducao;
	}

	public void setNmTipoProducao(String nmTipoProducao) {
		this.nmTipoProducao = nmTipoProducao;
	}

	public Character getSgFormaClassificacao() {
		return sgFormaClassificacao;
	}

	public void setSgFormaClassificacao(Character sgFormaClassificacao) {
		this.sgFormaClassificacao = sgFormaClassificacao;
	}
}
