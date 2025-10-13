package br.gov.capes.sucupira.coletaonline.dominio;

import br.gov.capes.corporativo.dominio.GrauAcademico;

/**
 * Entidade genérica que representa o quantitativo de Discentes
 * 
 * @author Breno Pessoa
 *
 */
public class QuantitativoDiscente {

	public QuantitativoDiscente(GrauAcademico grauAcademico, DiscenteSituacao situacaoDiscente, Long countDiscente) {
		super();
		this.grauAcademico = grauAcademico;
		this.situacaoDiscente = situacaoDiscente;
		this.countDiscente = countDiscente;
	}
	
	/** Representa o grau acadêmico do Discente */
	private GrauAcademico grauAcademico;
	
	/** Representa a situação atual do Disente */
	private DiscenteSituacao situacaoDiscente;
	
	/** Contador */
	private Long countDiscente;

	public DiscenteSituacao getSituacaoDiscente() {
		return situacaoDiscente;
	}

	public Long getCountDiscente() {
		return countDiscente;
	}

	public GrauAcademico getGrauAcademico() {
		return grauAcademico;
	}
	
}
