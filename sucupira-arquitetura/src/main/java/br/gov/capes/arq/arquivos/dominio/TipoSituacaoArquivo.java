package br.gov.capes.arq.arquivos.dominio;

/**
 * Entidade responsável pelo arquivo de tipo de situação
 * 
 * @author Mário Melo
 *
 */
public enum TipoSituacaoArquivo {
	
	CADASTRADO(1);
	
	private long id;
	
	TipoSituacaoArquivo(long id){
		this.id = id;
	}
	
	
	public long getId(){
		return id;
	}
}
