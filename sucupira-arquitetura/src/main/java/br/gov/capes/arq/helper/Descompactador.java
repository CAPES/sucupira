package br.gov.capes.arq.helper;

import java.io.InputStream;

import org.apache.myfaces.custom.fileupload.UploadedFile;

/**
 * Classe que representa um descompactador
 * 
 * @author Thalisson Muriel
 *
 */
public interface Descompactador {
	
	public InputStream descompactar(UploadedFile arquivo) throws Exception;
	
	public void compactar();

}