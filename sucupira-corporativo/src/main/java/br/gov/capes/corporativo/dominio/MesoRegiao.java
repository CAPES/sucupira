package br.gov.capes.corporativo.dominio;

import java.io.Serializable;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa uma Meso Região
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="meso_regiao",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class MesoRegiao implements PersistDB, Serializable {
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_meso_regiao")
	private long id;
	
	/** Identificador da união federativa (Estado) */
	@Column(name="id_uf")
	private long idUf;
	
	/** Número da meso região */
	@Column(name="nm_meso_regiao")
	private String nmMesoRegiao;
	
	/** Código da meso região */
	@Column(name="cd_meso_regiao_ibge",columnDefinition="char")
	private String cdMesoRegiaoIbge;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getIdUf() {
		return idUf;
	}

	public void setIdUf(long idUf) {
		this.idUf = idUf;
	}

	public String getNmMesoRegiao() {
		return nmMesoRegiao;
	}

	public void setNmMesoRegiao(String nmMesoRegiao) {
		this.nmMesoRegiao = nmMesoRegiao;
	}

	public String getCdMesoRegiaoIbge() {
		return cdMesoRegiaoIbge;
	}

	public void setCdMesoRegiaoIbge(String cdMesoRegiaoIbge) {
		this.cdMesoRegiaoIbge = cdMesoRegiaoIbge;
	}

}
