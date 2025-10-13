package br.gov.capes.arq.arquivos.dominio;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * 
 * @author Breno Pessoa
 *
 */
public interface EntidadeArquivo extends PersistDB {
	
	public Arquivo getArquivo();
	public void setArquivo(Arquivo a);
	
	public long getIdDocumento();
	
	public Long getLimiteArquivo();
	public void setLimiteArquivo(Long limite);
	

}
