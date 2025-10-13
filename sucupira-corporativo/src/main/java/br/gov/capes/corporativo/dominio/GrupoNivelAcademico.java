package br.gov.capes.corporativo.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representam os grupos em que se dividem os níveis acadêmicos 
 * 
 * @author taeko
 *
 */

@Entity
@Table(name="grupo_nivel_academico",schema="corporativo")
public class GrupoNivelAcademico implements PersistDB {

	@Id
	@Column(name="id_grupo_nivel_academico")
	private long id;
	
	@Column(name="ds_grupo_nivel_academico")
	private String descricao;
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public String getDescricao() {
		return descricao;
	}

	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}

}
