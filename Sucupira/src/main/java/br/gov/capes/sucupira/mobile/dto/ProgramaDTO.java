package br.gov.capes.sucupira.mobile.dto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.gov.capes.corporativo.dominio.GrauAcademico;
import br.gov.capes.sucupira.curso.dominio.Curso;
import br.gov.capes.sucupira.gestaoppg.dominio.Programa;

/**
 * Entidade responsável pela manipulação de dados referente ao programa de pós-graduação
 * 
 * @author Thiago Adelino
 *
 */
public class ProgramaDTO {
	
	/** Identificador da entidade */
	private Long id;
	
	/** Indica o código referente ao programa */
	private String codigo;
	
	/** Indica o nome do programa de pós-graduação */
	private String nome;

	private String modalidade;
	
	private Map<String, String> conceitos;
	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	/**
	 * Método responsável pela conversão de dados referente ao programa de pós-graduação
	 * 
	 * @param programa
	 */
	public void parseProgramaToDTO(Programa programa, List<Curso> cursos){
		
		setId(programa.getId());
		setCodigo(programa.getCodigo());
		setNome(programa.getNome());
		setModalidade(programa.getModalidade().getNome());
		
		Map<String, String> conceitos = new HashMap<String, String>();
		
		for(Curso c: cursos){
			String nivel = null;
			if(c.getGrauAcademico().getId() == GrauAcademico.MESTRADO_ACADEMICO)
				nivel = "M";
			if(c.getGrauAcademico().getId() == GrauAcademico.MESTRADO_PROFISSIONAL)
				nivel = "F";
			if(c.getGrauAcademico().getId() == GrauAcademico.DOUTORADO)
				nivel = "D";
			if(c.getGrauAcademico().getId() == GrauAcademico.DOUTORADO_PROFISSIONAL)
				nivel = "P";
			conceitos.put(nivel, c.getCsConceito());
		}
		
		setConceitos(conceitos);
	}

	public String getModalidade() {
		return modalidade;
	}

	public void setModalidade(String modalidade) {
		this.modalidade = modalidade;
	}

	public Map<String, String> getConceitos() {
		return conceitos;
	}

	public void setConceitos(Map<String, String> conceitos) {
		this.conceitos = conceitos;
	}
}
