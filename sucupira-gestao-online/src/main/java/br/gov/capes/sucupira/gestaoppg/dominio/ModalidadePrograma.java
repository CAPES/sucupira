package br.gov.capes.sucupira.gestaoppg.dominio;

/**
 * Entidade responsável por recuperar a modalidade de programa
 * 
 * @author Igor Linnik
 *
 */
public enum ModalidadePrograma
{	
	ACADEMICO, PROFISSIONAL;
	
	public String toString() {		
		if( this == ModalidadePrograma.ACADEMICO ) {
			return "Acadêmico";
		} else {
			return "Profissional";
		}
		
	}	

}
