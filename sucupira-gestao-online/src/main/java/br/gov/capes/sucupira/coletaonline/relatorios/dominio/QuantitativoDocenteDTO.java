package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

/**
 * DTO de quantitativos de doocente
 * 
 * @author Jusabe Samuel
 *
 */
public class QuantitativoDocenteDTO {

	private int qtPermanente;
	
	private int qtColoborador;
	
	private int qtVisitante;
	
	private int qtTotalDocente;
	
	public int getQtPermanente() {
		return qtPermanente;
	}

	public void setQtPermanente(int qtPermanente) {
		this.qtPermanente = qtPermanente;
	}

	public int getQtColoborador() {
		return qtColoborador;
	}

	public void setQtColoborador(int qtColoborador) {
		this.qtColoborador = qtColoborador;
	}

	public int getQtVisitante() {
		return qtVisitante;
	}

	public void setQtVisitante(int qtVisitante) {
		this.qtVisitante = qtVisitante;
	}

	public int getQtTotalDocente() {
		return qtTotalDocente;
	}

	public void setQtTotalDocente(int qtTotalDocente) {
		this.qtTotalDocente = qtTotalDocente;
	}
	
}
