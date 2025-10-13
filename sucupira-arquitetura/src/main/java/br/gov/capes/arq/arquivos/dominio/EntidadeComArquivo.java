package br.gov.capes.arq.arquivos.dominio;

import java.util.List;

import br.gov.capes.arq.dominio.PersistDB;

/**
 * 
 * @author Breno Pessoa
 *
 */
public interface EntidadeComArquivo<T extends EntidadeArquivo> extends PersistDB{

	public String getDescritorArquivo();
	
	public List<T> getArquivos();
	public List<T> getArquivosRemovidos();
	
}
