package br.gov.capes.sucupira.coletaonline.relatorios.dominio;

/**
 * Quantitativo das situações do discente
 * 
 * @author Jusabe Samuel
 *
 */
public class QuantitativoDiscenteSituacaoDTO {

	private long idDiscenteSituacao;
	
	private String nomeDiscenteSituacao;
	
	private int qtDiscente;

	public long getIdDiscenteSituacao() {
		return idDiscenteSituacao;
	}

	public void setIdDiscenteSituacao(long idDiscenteSituacao) {
		this.idDiscenteSituacao = idDiscenteSituacao;
	}

	public String getNomeDiscenteSituacao() {
		return nomeDiscenteSituacao;
	}

	public void setNomeDiscenteSituacao(String nomeDiscenteSituacao) {
		this.nomeDiscenteSituacao = nomeDiscenteSituacao;
	}

	public int getQtDiscente() {
		return qtDiscente;
	}

	public void setQtDiscente(int qtDiscente) {
		this.qtDiscente = qtDiscente;
	}
	
}
