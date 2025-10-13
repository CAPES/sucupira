package br.gov.capes.corporativo.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representam os grupos em que se dividem os graus acadêmicos
 * 
 * @author taeko
 *
 */

@Entity
@Table(name="grupo_grau_academico",schema="corporativo")
public class GrupoGrauAcademico implements PersistDB {

	public static final int LATO_SENSU = 1;
	
	public static final int STRICTO_SENSU = 2;
	
	@Id
	@Column(name="id_grupo_grau_academico")
	private long id;
	
	@Column(name="ds_grupo_grau_academico")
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
