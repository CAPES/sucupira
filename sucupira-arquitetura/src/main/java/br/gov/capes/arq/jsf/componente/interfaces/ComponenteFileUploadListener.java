package br.gov.capes.arq.jsf.componente.interfaces;

import java.util.List;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;

public interface ComponenteFileUploadListener {

	public void adicionaAnexo();
	
	public void removeAnexo(EntidadeArquivo e);
	
	public List<? extends EntidadeArquivo> getAnexos();
	
	public UploadedFile getUploadedFile();
	
	public void setUploadedFile(UploadedFile uploaded);
	
}
