package br.gov.capes.corporativo.dominio;

import java.io.Serializable;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa uma Micro-Região
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="micro_regiao",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class MicroRegiao implements PersistDB, Serializable {
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_micro_regiao")
	private long id;
	
	/** Número da micro região */
	@Column(name="nm_micro_regiao")
	private String nmMicroRegiao;

	/** Código da micro região */
	@Column(name="cd_micro_regiao_ibge",columnDefinition="char")
	private String cdMicroRegiaoIbge;
	
	/** Associa a meso regição a micro região */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_meso_regiao")
	private MesoRegiao mesoRegiao;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmMicroRegiao() {
		return nmMicroRegiao;
	}

	public void setNmMicroRegiao(String nmMicroRegiao) {
		this.nmMicroRegiao = nmMicroRegiao;
	}

	public String getCdMicroRegiaoIbge() {
		return cdMicroRegiaoIbge;
	}

	public void setCdMicroRegiaoIbge(String cdMicroRegiaoIbge) {
		this.cdMicroRegiaoIbge = cdMicroRegiaoIbge;
	}

	public MesoRegiao getMesoRegiao() {
		return mesoRegiao;
	}

	public void setMesoRegiao(MesoRegiao mesoRegiao) {
		this.mesoRegiao = mesoRegiao;
	}

}
