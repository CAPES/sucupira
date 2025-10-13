package br.gov.capes.sucupira.coletaonline.integracao.dto;

public class IntegracaoColetaErrorMessage {
	private String tipo = "GLOBAL";
    private String mensagem;
    private String codigo;

    public IntegracaoColetaErrorMessage() {}
    
    public IntegracaoColetaErrorMessage(String mensagem) {
    	this.mensagem = mensagem;
    }

    public IntegracaoColetaErrorMessage(String mensagem, String tipo) {
    	this.mensagem = mensagem;
    	this.tipo = tipo;
    }
    
	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getMensagem() {
		return mensagem;
	}

	public void setMensagem(String mensagem) {
		this.mensagem = mensagem;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	@Override
	public String toString() {
		return "IntegracaoColetaErrorMessage [tipo=" + tipo + ", mensagem=" + mensagem + ", codigo=" + codigo + "]";
	}
    
}
