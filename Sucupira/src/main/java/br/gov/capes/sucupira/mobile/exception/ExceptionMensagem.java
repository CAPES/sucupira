package br.gov.capes.sucupira.mobile.exception;

public class ExceptionMensagem {

	private String mensagem;

	public ExceptionMensagem(String mensagem){
		this.mensagem = mensagem;
	}
	
	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}
}
