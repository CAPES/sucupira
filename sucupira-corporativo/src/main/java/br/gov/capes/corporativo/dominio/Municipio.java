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
import javax.persistence.Transient;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa o Município
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="municipio",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class Municipio implements PersistDB, Serializable, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.Municipio> {
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_municipio")
	private long id;
	
	/** Nome do município */
	@Column(name="nm_municipio")
	private String nmMunicipio;
	
	/** Código do município IBGE */
	@Column(name="cd_municipio_ibge",columnDefinition="char")
	private String cdMunicipioIbge;
	
	/** Código do município */
	@Column(name="cd_municipio_siafi",columnDefinition="char")
	private String cdMunicipioSiafi;
	
	/** Associa uma micro região a um município */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_micro_regiao")
	private MicroRegiao microRegiao;

	/** Associa um estado a um município */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
	@JoinColumn(name="id_uf")
	private Uf uf;
	
	@Transient
	private Double latitute;
	@Transient
	private Double longitude;
	
	public Municipio(){
		
	}
	
	public Municipio(long id){
		this.id = id;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getNmMunicipio() {
		return nmMunicipio;
	}

	public void setNmMunicipio(String nmMunicipio) {
		this.nmMunicipio = nmMunicipio;
	}

	public String getCdMunicipioIbge() {
		return cdMunicipioIbge;
	}

	public void setCdMunicipioIbge(String cdMunicipioIbge) {
		this.cdMunicipioIbge = cdMunicipioIbge;
	}

	public String getCdMunicipioSiafi() {
		return cdMunicipioSiafi;
	}

	public void setCdMunicipioSiafi(String cdMunicipioSiafi) {
		this.cdMunicipioSiafi = cdMunicipioSiafi;
	}

	public MicroRegiao getMicroRegiao() {
		return microRegiao;
	}

	public void setMicroRegiao(MicroRegiao microRegiao) {
		this.microRegiao = microRegiao;
	}

	public Uf getUf() {
		return uf;
	}

	public void setUf(Uf uf) {
		this.uf = uf;
	}
	
	public String getDescricao(){
		String nome = nmMunicipio;
		
		if (uf != null && uf.getSgUf()!= null && !uf.getSgUf().isEmpty())
			nome += " - " + uf.getSgUf();
		
		return nome;
	}

    public String getDescricaoCompleta(){
        return nmMunicipio + " - " + uf.getNmUf() + " - " + uf.getPais().getNmPais();
    }


	public String getDescricaoEstado(){
		String nome = nmMunicipio;
		
		if (uf != null && uf.getNmUf() != null && !uf.getNmUf().isEmpty())
			nome += " (" +uf.getNmUf()+ ")";
		
		return nome;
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
	
	public Double getLatitute() {
		return latitute;
	}

	public void setLatitute(Double latitute) {
		this.latitute = latitute;
	}

	public Double getLongitude() {
		return longitude;
	}

	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}


	@Override
	public void dtoToDominio(br.gov.capes.cadastropessoas.modelo.Municipio dto) {
		this.setCdMunicipioIbge(dto.getCodigoIBGE());
		this.setCdMunicipioSiafi(dto.getCodigoSIAFI());
		if(dto.getId() != null)
			this.setId(dto.getId());
		this.setNmMunicipio(dto.getNome());
		this.setUf(new Uf());
		if(dto.getUf() != null)
			this.getUf().dtoToDominio(dto.getUf());
		
	}

	@Override
	public void dominioToDto(br.gov.capes.cadastropessoas.modelo.Municipio dto) {
		dto.setCodigoGeoname("");
		dto.setCodigoIBGE(this.getCdMunicipioIbge());
		dto.setCodigoSIAFI(this.getCdMunicipioSiafi());
		dto.setId(this.getId());
		dto.setNome(this.getNmMunicipio());
		if(this.getUf() != null){
			dto.setUf(new br.gov.capes.cadastropessoas.modelo.Uf());
			this.getUf().dominioToDto(dto.getUf());
		}
		
		dto.setLatitude(this.getLatitute());
		dto.setLongitude(this.getLongitude());
	}
	
}
