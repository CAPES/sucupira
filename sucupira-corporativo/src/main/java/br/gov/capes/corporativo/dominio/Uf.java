package br.gov.capes.corporativo.dominio;

import java.io.Serializable;
import java.util.Date;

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
 * Entidade que representa a Unidade da Federação (Estado)
 * 
 * @author Màrio Melo
 *
 */
@Entity
@Table(name="uf",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class Uf implements PersistDB, Serializable, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.Uf> {
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_uf")
	private long id;
	
	/** Sigla da Unidade do estado */
	@Column(name="sg_uf",columnDefinition="char")
	private String sgUf;
	
	/** Nome do estado */
	@Column(name="nm_uf")
	private String nmUf;
	
	/** Indica o código IBGE do estado */
	@Column(name="cd_uf_ibge",columnDefinition="char")
	private String cdUfIbge;
	
	/** Identificador por região do estado */
	@Column(name="id_uf_regiao")
	private Long idUfRegiao;
	
	/** Região relacionada ao estado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_regiao")
	private Regiao regiao;
	
	/** Indica o país relacionado ao estado */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_pais")
	private Pais pais;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getSgUf() {
		return sgUf;
	}

	public void setSgUf(String sgUf) {
		this.sgUf = sgUf;
	}

	public String getNmUf() {
		return nmUf;
	}

	public void setNmUf(String nmUf) {
		this.nmUf = nmUf;
	}

	public String getCdUfIbge() {
		return cdUfIbge;
	}

	public void setCdUfIbge(String cdUfIbge) {
		this.cdUfIbge = cdUfIbge;
	}

	public Long getIdUfRegiao() {
		return idUfRegiao;
	}

	public void setIdUfRegiao(Long idUfRegiao) {
		this.idUfRegiao = idUfRegiao;
	}

	public Regiao getRegiao() {
		return regiao;
	}

	public void setRegiao(Regiao regiao) {
		this.regiao = regiao;
	}

	public Pais getPais() {
		return pais;
	}

	public void setPais(Pais pais) {
		this.pais = pais;
	}

	@Override
	public String getDsUsuarioUltimaAlteracao() {		
		return null;
	}

	@Override
	public void setDsUsuarioUltimaAlteracao(String dsUsuarioUltimaAlteracao) {
		
	}

	@Override
	public Date getDhUltimaAlteracao() {
		return null;
	}

	@Override
	public void setDhUltimaAlteracao(Date dhUltimaAlteracao) {
	}

	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.Uf dto) {
		this.setCdUfIbge(dto.getCodigoIBGE());
		this.setId(dto.getId());
		this.setSgUf(dto.getSigla());
		this.setNmUf(dto.getNome());
		
		if(dto.getRegiao() != null){
			this.regiao = new Regiao();
			regiao.regiaoDTOToRegiao(dto.getRegiao());
		}
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.Uf dto) {
		dto.setSigla(this.getSgUf());
		dto.setCodigoIBGE(this.getCdUfIbge());
		dto.setNome(this.getNmUf());
		dto.setId(this.getId());
		if(this.getRegiao() != null){
			dto.setRegiao(new br.gov.capes.cadastropessoas.modelo.Regiao());
			this.getRegiao().regiaoToRegiaoDTO(dto.getRegiao());
		}
		if(this.getPais() != null){
			dto.setPais(new br.gov.capes.cadastropessoas.modelo.Pais());
			this.getPais().paisToPaisDTO(dto.getPais());
		}
		
	}
	
}
