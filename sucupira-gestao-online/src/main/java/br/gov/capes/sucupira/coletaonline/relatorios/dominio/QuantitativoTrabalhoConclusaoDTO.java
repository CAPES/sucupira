package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

/**
 * Quantitativo de Trabalho de Conclusão
 * 
 * @author Jusabe Samuel
 *
 */
public class QuantitativoTrabalhoConclusaoDTO {

	private long idNivel;
	
	private String nomeGrauAcademico;
	
	private int qtTrabalhoConclusao;

	public long getIdNivel() {
		return idNivel;
	}

	public void setIdNivel(long idNivel) {
		this.idNivel = idNivel;
	}

	public int getQtTrabalhoConclusao() {
		return qtTrabalhoConclusao;
	}

	public void setQtTrabalhoConclusao(int qtTrabalhoConclusao) {
		this.qtTrabalhoConclusao = qtTrabalhoConclusao;
	}

	public String getNomeGrauAcademico() {
		return nomeGrauAcademico;
	}

	public void setNomeGrauAcademico(String nomeGrauAcademico) {
		this.nomeGrauAcademico = nomeGrauAcademico;
	}
}
