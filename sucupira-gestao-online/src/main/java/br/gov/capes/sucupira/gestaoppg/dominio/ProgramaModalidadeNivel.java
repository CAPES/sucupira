package br.gov.capes.sucupira.gestaoppg.dominio;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import br.gov.capes.arq.dominio.PersistDB;
import br.gov.capes.corporativo.dominio.GrauAcademico;

/**
 * Entidade que representa a modalidade do programa associado com o nível ensino
 * 
 * @author Jusabe Samuel
 *
 */
@Entity
@Table(name="PROGRAMA_MODALIDADE_NIVEL",schema="PPG_GESTAO")
public class ProgramaModalidadeNivel implements PersistDB{

	/** Identificador da entidade */
	@Id
	@Column(name="ID_PROGRAMA_MODALIDADE_NIVEL")
	private long id;
	
	/** Indica a modalidade do programa */
	@org.hibernate.annotations.Fetch(org.hibernate.annotations.FetchMode.JOIN) @ManyToOne
    @JoinColumn(name="ID_PROGRAMA_MODALIDADE")
	private ProgramaModalidade programaModalidade;
	
	@ManyToOne
	@Fetch(FetchMode.JOIN) 
    @JoinColumn(name="ID_GRAU_ACADEMICO")
	private GrauAcademico grauAcademico;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public ProgramaModalidade getProgramaModalidade() {
		return programaModalidade;
	}

	public void setProgramaModalidade(ProgramaModalidade programaModalidade) {
		this.programaModalidade = programaModalidade;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}

	public void setGrauAcademico(GrauAcademico grauAcademico) {
		this.grauAcademico = grauAcademico;
	}
	
}
