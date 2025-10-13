package br.gov.capes.corporativo.dominio;

import java.io.Serializable;
import java.text.Collator;
import java.util.Date;
import java.util.Locale;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa o País
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="pais",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class Pais implements PersistDB, Serializable, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.Pais>, Comparable<Pais> {
	
	public static final long PAIS_BRASIL = 31;
	public static final long NAO_INFORMADO = 251;
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_pais")
	private long id;
	
	/** Indica o nome do país */
	@Column(name="nm_pais")
	private String nmPais;
	
	/** Sigla do nome do país */
	@Column(name="sg_pais",columnDefinition="char")
	private String sgPais;
	
	/** Complemento relacionado ao país */
	@Column(name="ds_complemento_pais")
	private String dsComplementoPais;
	
	/** Código do país SIAFI */
	@Column(name="cd_pais_siafi",columnDefinition="char")
	private String cdPaisSiafi;
	
	/** Código do país ISO */
	@Column(name="cd_pais_iso",columnDefinition="char")
	private String cdPaisIso;

	/** Identificador do Continente */
	@Column(name="id_continente")
	private Integer idContinente;
	
	/** Nome da nacionalidade */
	@Column(name="nm_nacionalidade")
	private String nmNacionalidade;

	/**
	 * Construtor
	 */
	public Pais(){
		
	}
	
	public Pais(long idPais){
		this.id = idPais;
	}
	
	public boolean isPaisBrasil(){
		return this.id == PAIS_BRASIL;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmPais() {
		return nmPais;
	}

	public void setNmPais(String nmPais) {
		this.nmPais = nmPais;
	}

	public String getSgPais() {
		return sgPais;
	}

	public void setSgPais(String sgPais) {
		this.sgPais = sgPais;
	}

	public String getDsComplementoPais() {
		return dsComplementoPais;
	}

	public void setDsComplementoPais(String dsComplementoPais) {
		this.dsComplementoPais = dsComplementoPais;
	}

	public String getCdPaisSiafi() {
		return cdPaisSiafi;
	}

	public void setCdPaisSiafi(String cdPaisSiafi) {
		this.cdPaisSiafi = cdPaisSiafi;
	}

	public String getCdPaisIso() {
		return cdPaisIso;
	}

	public void setCdPaisIso(String cdPaisIso) {
		this.cdPaisIso = cdPaisIso;
	}

	public Integer getIdContinente() {
		return idContinente;
	}

	public void setIdContinente(Integer idContinente) {
		this.idContinente = idContinente;
	}

	public String getNmNacionalidade() {
		return nmNacionalidade;
	}

	public void setNmNacionalidade(String nmNacionalidade) {
		this.nmNacionalidade = nmNacionalidade;
	}
	
	public void paisToPaisDTO(br.gov.capes.cadastropessoas.modelo.Pais paisDTO) {
		paisDTO.setCodigoISO(this.getCdPaisIso());
		paisDTO.setCodigoSIAFI(this.getCdPaisSiafi());
		paisDTO.setComplementoPais(this.getDsComplementoPais());
		if(this.getId() > 0)
			paisDTO.setId(this.getId());
		paisDTO.setNome(this.getNmPais());
		paisDTO.setSiglaPais(this.getSgPais());
	}
	
	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.Pais dto) {
		this.setCdPaisIso(dto.getCodigoISO());
		this.setCdPaisSiafi(dto.getCodigoSIAFI());
		this.setDsComplementoPais(dto.getComplementoPais());
		if(dto.getId() != null)
			this.setId(dto.getId());
		
		this.setNmPais(dto.getNome());
		this.setSgPais(dto.getSiglaPais());
		
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.Pais dto) {
		dto.setCodigoISO(this.getCdPaisIso());
		dto.setCodigoSIAFI(this.getCdPaisSiafi());
		dto.setComplementoPais(this.getDsComplementoPais());
		if(this.getId() > 0)
			dto.setId(this.getId());
		dto.setNome(this.getNmPais());
		dto.setSiglaPais(this.getSgPais());
		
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
	public int compareTo(Pais o) {
		Collator cot = Collator.getInstance(new Locale("pt", "BR"));
	    if (o != null) {
	         return cot.compare(this.getNmPais().toUpperCase(), o.getNmPais().toUpperCase());
	    } else {
	         return 0;
	    }
	}

}
