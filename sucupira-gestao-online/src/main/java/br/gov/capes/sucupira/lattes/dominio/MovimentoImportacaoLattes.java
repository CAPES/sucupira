package br.gov.capes.sucupira.lattes.dominio;

import java.util.List;

import br.gov.capes.sucupira.coletaonline.dominio.Docente;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaInstituicaoEnsino;

/**
 * 
 * @author Thalisson Muriel
 *
 */
public class MovimentoImportacaoLattes {
	
	private ProducaoLattes producaoLattes;
	
	private ProgramaInstituicaoEnsino programaIes;
	
	private Docente docente;
	
	private List<AssociacaoProducao> producoesSemelhantesAssociadas;
	
	private List<AssociacaoProducao> producoesSemelhantesDesassociadas;
	
	public ProducaoLattes getProducaoLattes() {
		return producaoLattes;
	}

	public void setProducaoLattes(ProducaoLattes producaoLattes) {
		this.producaoLattes = producaoLattes;
	}

	public ProgramaInstituicaoEnsino getProgramaIes() {
		return programaIes;
	}

	public void setProgramaIes(ProgramaInstituicaoEnsino programaIes) {
		this.programaIes = programaIes;
	}

	public Docente getDocente() {
		return docente;
	}

	public void setDocente(Docente docente) {
		this.docente = docente;
	}

	public List<AssociacaoProducao> getProducoesSemelhantesAssociadas() {
		return producoesSemelhantesAssociadas;
	}

	public void setProducoesSemelhantesAssociadas(List<AssociacaoProducao> producoesSemelhantesAssociadas) {
		this.producoesSemelhantesAssociadas = producoesSemelhantesAssociadas;
	}

	public List<AssociacaoProducao> getProducoesSemelhantesDesassociadas() {
		return producoesSemelhantesDesassociadas;
	}

	public void setProducoesSemelhantesDesassociadas(List<AssociacaoProducao> producoesSemelhantesDesassociadas) {
		this.producoesSemelhantesDesassociadas = producoesSemelhantesDesassociadas;
	}
	
}