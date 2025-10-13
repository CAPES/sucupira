package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

/**
 * DTO para agrupar os dados quantitativos das produções intelectuais
 * 
 * @author Jusabe Samuel
 *
 */
public class QuantitativoProducaoIntelectualDTO {

	private String nomeTipo; 
	
	private int qtProducao;
	
	private int qtAutorDiscente;
	
	private int qtAutorNaoDiscente;
	
	private int qtAutorEgresso;

	public String getNomeTipo() {
		return nomeTipo;
	}

	public void setNomeTipo(String nomeTipo) {
		this.nomeTipo = nomeTipo;
	}

	public int getQtProducao() {
		return qtProducao;
	}

	public void setQtProducao(int qtProducao) {
		this.qtProducao = qtProducao;
	}

	public int getQtAutorDiscente() {
		return qtAutorDiscente;
	}

	public void setQtAutorDiscente(int qtAutorDiscente) {
		this.qtAutorDiscente = qtAutorDiscente;
	}

	public int getQtAutorNaoDiscente() {
		return qtAutorNaoDiscente;
	}

	public void setQtAutorNaoDiscente(int qtAutorNaoDiscente) {
		this.qtAutorNaoDiscente = qtAutorNaoDiscente;
	}

	public int getQtAutorEgresso() {
		return qtAutorEgresso;
	}

	public void setQtAutorEgresso(int qtAutorEgresso) {
		this.qtAutorEgresso = qtAutorEgresso;
	}
	
	
}
