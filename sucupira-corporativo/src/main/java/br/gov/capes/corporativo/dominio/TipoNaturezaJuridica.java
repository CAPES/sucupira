package br.gov.capes.corporativo.dominio;

import java.util.Date;

import javax.persistence.Cacheable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa o tipo de natureza de uma pessoa jurídica
 * 
 * @author Mário Melo
 *
 */
@Entity
@Table(name="tipo_natureza_juridica", schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class TipoNaturezaJuridica implements PersistDB, DominioServicoPessoa<br.gov.capes.cadastropessoas.modelo.TipoNaturezaJuridica>{
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_tipo_natureza_juridica")
	private long id;
	
	/** Código do tipo da natureza jurídica */
	@Column(name="cd_tipo_natureza_juridica")
	private long cdTipoNaturezaJuridica;
	
	/** Nome do tipo de natureza jurídica */
	@Column(name="nm_tipo_natureza_juridica")
	private String nmTipoNaturezaJuridica;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getCdTipoNaturezaJuridica() {
		return cdTipoNaturezaJuridica;
	}

	public void setCdTipoNaturezaJuridica(long cdTipoNaturezaJuridica) {
		this.cdTipoNaturezaJuridica = cdTipoNaturezaJuridica;
	}

	public String getNmTipoNaturezaJuridica() {
		return nmTipoNaturezaJuridica;
	}

	public void setNmTipoNaturezaJuridica(String nmTipoNaturezaJuridica) {
		this.nmTipoNaturezaJuridica = nmTipoNaturezaJuridica;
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
			br.gov.capes.cadastropessoas.modelo.TipoNaturezaJuridica dto) {
		if(dto.getId() != null){
			this.setId(dto.getId());
		}
		this.setCdTipoNaturezaJuridica(dto.getCodigo());
		this.setNmTipoNaturezaJuridica(dto.getNome());
	}

	@Override
	public void dominioToDto(
			br.gov.capes.cadastropessoas.modelo.TipoNaturezaJuridica dto) {
		dto.setCodigo((int) this.getCdTipoNaturezaJuridica());
		dto.setId(this.getId());
		dto.setNome(this.getNmTipoNaturezaJuridica());
		
	}
	
}
