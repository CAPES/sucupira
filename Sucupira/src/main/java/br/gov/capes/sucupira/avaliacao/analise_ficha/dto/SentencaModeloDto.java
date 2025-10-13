package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

public class SentencaModeloDto {

	private String sentencaView;
	private String sentencaOriginal;
	
	public SentencaModeloDto(String sentencaView, String sentencaOriginal) {
		super();
		this.sentencaView = sentencaView;
		this.sentencaOriginal = sentencaOriginal;
	}
	public String getSentencaView() {
		return sentencaView;
	}
	public void setSentencaView(String sentencaView) {
		this.sentencaView = sentencaView;
	}
	public String getSentencaOriginal() {
		return sentencaOriginal;
	}
	public void setSentencaOriginal(String sentencaOriginal) {
		this.sentencaOriginal = sentencaOriginal;
	}
	
}
