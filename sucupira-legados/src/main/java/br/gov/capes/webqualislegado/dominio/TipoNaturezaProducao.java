package br.gov.capes.webqualislegado.dominio;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.ICloneable;
import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.arq.util.CloneUtil;

/**
 * Entidade que representa os Tipos de Natureza de Produção
 * 
 * @author Thiago Adelino
 *
 */
@Entity
@Table(name="tipo_natureza_producao", schema="webqualis")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoNaturezaProducao implements PersistDB, ICloneable<TipoNaturezaProducao>{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tipo_natureza_producao")
	private long id;
	
	/** Indica o nome do tipo da natureza da produção */
	@Column(name="nm_tipo_natureza_producao")
	private String nmTipoNaturezaProducao;
	
	/** Indica a sigla de nome do tipo da natureza de produção */
	@Column(name="sg_tipo_natureza_producao")
	private char sgTipoNaturezaProducao;
	
	@Override
	public TipoNaturezaProducao clone(){
		return CloneUtil.clone(this);
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmTipoNaturezaProducao() {
		return nmTipoNaturezaProducao;
	}

	public void setNmTipoNaturezaProducao(String nmTipoNaturezaProducao) {
		this.nmTipoNaturezaProducao = nmTipoNaturezaProducao;
	}

	public char getSgTipoNaturezaProducao() {
		return sgTipoNaturezaProducao;
	}

	public void setSgTipoNaturezaProducao(char sgTipoNaturezaProducao) {
		this.sgTipoNaturezaProducao = sgTipoNaturezaProducao;
	}
}
