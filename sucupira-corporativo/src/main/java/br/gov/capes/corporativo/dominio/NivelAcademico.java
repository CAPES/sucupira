package br.gov.capes.corporativo.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * Entidade que representa o nível acadêmico
 * 
 * @author taeko
 *
 */

@Entity
@Table(name="nivel_academico",schema="corporativo")
public class NivelAcademico implements PersistDB {

	/** Identificador para o nível acadêmico graduação */
	public static final long GRADUACAO = 1;
	
	/** Identificador para o nível acadêmico pós-graduação */
	public static final long POS_GRADUACAO = 22;
	
	@Id
	@Column(name="id_nivel_academico")
	private long id;
	
	@Column(name="nm_nivel_academico")
	private String nome;
	
	@Column(name="cd_nivel_academico")
	private String codigo;
	
	@Column(name="sg_nivel_academico")
	private String sigla;
	
	@ManyToOne
	@JoinColumn(name="id_grupo_nivel_academico")
	private GrupoNivelAcademico grupoNivelAcademico;
	
	public NivelAcademico() {
		super();
	}
	
	public NivelAcademico(long id) {
		this.id = id;
	}
	
	public NivelAcademico(long id, String nome) {
		this.id = id;
		this.nome = nome;
	}
	
	@Override
	public long getId() {
		return id;
	}

	@Override
	public void setId(long id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getSigla() {
		return sigla;
	}

	public void setSigla(String sigla) {
		this.sigla = sigla;
	}

	public GrupoNivelAcademico getGrupoNivelAcademico() {
		return grupoNivelAcademico;
	}

	public void setGrupoNivelAcademico(GrupoNivelAcademico grupoNivelAcademico) {
		this.grupoNivelAcademico = grupoNivelAcademico;
	}
	
	public boolean isGraduacao(){
		return id == GRADUACAO;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof NivelAcademico){
			if(this.getId() != 0)
				return ((NivelAcademico)obj).getId() == this.getId();
		}
		return false;
	}
	
}
