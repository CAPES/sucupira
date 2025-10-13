package br.gov.capes.sucupira.avaliacao.analise_ficha.dto;

public class TextoProcessado {

	private String titulo;
	private int inicio;
	private int fim;
	private String mensagem;
	
	public String getTitulo() {
		return titulo;
	}
	
	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}
	
	public int getInicio() {
		return inicio;
	}
	
	public void setInicio(int inicio) {
		this.inicio = inicio;
	}
	
	public int getFim() {
		return fim;
	}
	
	public void setFim(int fim) {
		this.fim = fim;
	}
	
	public String getMensagem() {
		return mensagem;
	}
	
	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}
	
}
