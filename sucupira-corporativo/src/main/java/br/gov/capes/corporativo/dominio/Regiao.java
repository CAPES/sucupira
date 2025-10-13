package br.gov.capes.corporativo.dominio;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa as informações sobre Região
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="regiao",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class Regiao implements PersistDB {
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_regiao")
	private long id;
	
	/** Indica o nome da região */
	@Column(name="nm_regiao")
	private String nmRegiao;

	/** Indica a sigla de nome da região */
	@Column(name="sg_regiao",columnDefinition="char")
	private String sgRegiao;
	
	/** Indica o código referente a região */
	@Column(name="cd_regiao_ibge",columnDefinition="char")
	private char cdRegiaoIbge;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmRegiao() {
		return nmRegiao;
	}

	public void setNmRegiao(String nmRegiao) {
		this.nmRegiao = nmRegiao;
	}

	public String getSgRegiao() {
		return sgRegiao;
	}

	public void setSgRegiao(String sgRegiao) {
		this.sgRegiao = sgRegiao;
	}

	public char getCdRegiaoIbge() {
		return cdRegiaoIbge;
	}

	public void setCdRegiaoIbge(char cdRegiaoIbge) {
		this.cdRegiaoIbge = cdRegiaoIbge;
	}

	public void regiaoToRegiaoDTO(br.gov.capes.cadastropessoas.modelo.Regiao regiaoDTO) {
		regiaoDTO.setCodigoIBGE(String.valueOf(this.getCdRegiaoIbge()));
		regiaoDTO.setId(this.getId());
		regiaoDTO.setNome(this.getNmRegiao());
		regiaoDTO.setSigla(this.getSgRegiao());
	}
	
	public void regiaoDTOToRegiao(br.gov.capes.cadastropessoas.modelo.Regiao regiaoDTO) {
		if(regiaoDTO.getCodigoIBGE() != null && !regiaoDTO.getCodigoIBGE().isEmpty())
			this.setCdRegiaoIbge(regiaoDTO.getCodigoIBGE().charAt(0));
		
		this.setId(regiaoDTO.getId());
		this.setNmRegiao(regiaoDTO.getNome());
		this.setSgRegiao(regiaoDTO.getSigla());
	}
}
