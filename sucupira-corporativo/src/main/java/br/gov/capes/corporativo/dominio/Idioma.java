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
 * Entidade que representa o Idioma
 * 
 * @author Mário Melo
 *
 */

@Entity
@Table(name="idioma",schema="corporativo")
@Cacheable
@Cache(usage = CacheConcurrencyStrategy.TRANSACTIONAL)
public class Idioma implements PersistDB, Serializable {
	
	public static final long ID_PORTUGUES = 204;
	public static final long ID_INGLES = 75;
	public static final String IDIOMA_INGLES = "ENG";
	
	/** Identificador da entidade */
	@Id
	@Column(name="id_idioma")
	private long id;
	
	/** Sigla do idioma */
	@Column(name="sg_idioma",columnDefinition="char")
	private String sgIdioma;
	
	/** Nome do idioma */
	@Column(name="nm_idioma")
	private String nmIdioma;

	public long getId() {
		return id;
	}

	public void setId(long idIdioma) {
		this.id = idIdioma;
	}

	public String getSgIdioma() {
		return sgIdioma;
	}

	public void setSgIdioma(String sgIdioma) {
		this.sgIdioma = sgIdioma;
	}

	public String getNmIdioma() {
		return nmIdioma;
	}

	public void setNmIdioma(String nmIdioma) {
		this.nmIdioma = nmIdioma;
	}
	
}
