package br.gov.capes.corporativo.dominio;

import java.util.Date;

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

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa a Natureza Jurídica
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="natureza_juridica", schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class NaturezaJuridica implements PersistDB, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.NaturezaJuridica> {
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_natureza_juridica")
	private long id;
	
	/** Tipo da natureza jurídica */
	@ManyToOne(fetch=FetchType.EAGER)
	@JoinColumn(name="id_tipo_natureza_juridica")
	private TipoNaturezaJuridica tipoNaturezaJuridica;
	
	/** Código da natureza jurídica */
	@Column(name="cd_natureza_juridica",columnDefinition="char")
	private String cdNaturezaJuridica;
	
	/** Nome da natureza jurídica */
	@Column(name="nm_natureza_juridica")
	private String nmNaturezaJuridica;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public TipoNaturezaJuridica getTipoNaturezaJuridica() {
		return tipoNaturezaJuridica;
	}

	public void setTipoNaturezaJuridica(TipoNaturezaJuridica tipoNaturezaJuridica) {
		this.tipoNaturezaJuridica = tipoNaturezaJuridica;
	}

	public String getCdNaturezaJuridica() {
		return cdNaturezaJuridica;
	}

	public void setCdNaturezaJuridica(String cdNaturezaJuridica) {
		this.cdNaturezaJuridica = cdNaturezaJuridica;
	}

	public String getNmNaturezaJuridica() {
		return nmNaturezaJuridica;
	}

	public void setNmNaturezaJuridica(String nmNaturezaJuridica) {
		this.nmNaturezaJuridica = nmNaturezaJuridica;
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
	public void dtoToDominio(
			br.gov.capes.cadastropessoas.modelo.NaturezaJuridica dto) {
		this.setCdNaturezaJuridica(dto.getCodigo());
		if(dto.getId() != null)
			this.setId(Long.valueOf(String.valueOf(dto.getId())));
		this.setNmNaturezaJuridica(dto.getNome());
		
		this.setTipoNaturezaJuridica(new TipoNaturezaJuridica());
		if(dto.getTipo() != null)
			this.getTipoNaturezaJuridica().dtoToDominio(dto.getTipo());
		
	}

	@Override
	public void dominioToDto(
			br.gov.capes.cadastropessoas.modelo.NaturezaJuridica dto) {
		dto.setCodigo(this.getCdNaturezaJuridica());
		if(this.getId() != 0)
			dto.setId(this.getId());
		dto.setNome(this.getNmNaturezaJuridica());
		
		dto.setTipo(new br.gov.capes.cadastropessoas.modelo.TipoNaturezaJuridica());
		if(this.getTipoNaturezaJuridica() != null)
			this.getTipoNaturezaJuridica().dominioToDto(dto.getTipo());
		
	}
	
}
