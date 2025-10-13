package br.gov.capes.sucupira.ppgcoleta.envio.verificacaopendencia.util;

/**
 * Enum para os tipos de mensagem de pendência 
 * 
 * @author Jusabe Samuel
 */
public enum ETipoMensagemPendencia {

	ERRO("Erro"),
	AVISO("Aviso"),
	NENHUM("Nenhum");
	
	private final String descricao; 
	
	private ETipoMensagemPendencia(String descricao){
		this.descricao = descricao;
	}
	
	public String getDescricao(){
		return this.descricao;
	}
	
}
