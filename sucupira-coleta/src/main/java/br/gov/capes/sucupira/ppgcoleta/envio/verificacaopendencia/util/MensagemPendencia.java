package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;


/**
 * Representa a mensagem da pendência
 * 
 * @author Jusabe Samuel
 */
public class MensagemPendencia {

	/** Indica qual o tipo da mensagem da pendência */
	private ETipoMensagemPendencia tipo;
	
	/** Indica uma mensagem referente a pendência */
	private String mensagem;
	
	public MensagemPendencia(ETipoMensagemPendencia tipo, String mensagem){
		this.tipo = tipo;
		this.mensagem = mensagem;
	}
	
	public boolean isErro(){
		return tipo == ETipoMensagemPendencia.ERRO; 
	}
	
	public boolean isAviso(){
		return tipo == ETipoMensagemPendencia.AVISO; 
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}
	
	public ETipoMensagemPendencia getTipo() {
		return tipo;
	}
	
	public void setTipo(ETipoMensagemPendencia tipo) {
		this.tipo = tipo;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + tipo.hashCode() +mensagem.hashCode());
		return result;
	}
	
	public boolean equals(Object obj) {
		if(obj == null)
			return false;
		
		if(obj instanceof MensagemPendencia){
			MensagemPendencia msg = (MensagemPendencia)obj;
			return this.tipo == msg.tipo && this.mensagem.equalsIgnoreCase(msg.mensagem);
		}
		
		return false;
	}

}
