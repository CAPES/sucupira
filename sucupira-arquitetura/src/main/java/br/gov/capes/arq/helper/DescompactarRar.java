package br.gov.capes.arq.helper;

import java.io.InputStream;

import org.apache.myfaces.custom.fileupload.UploadedFile;

/**
 * Método responsável pela descompactação de arquivo
 * 
 * @author Thalisson Muriel
 *
 */
public class DescompactarRar implements Descompactador{

	@Override
	public InputStream descompactar(UploadedFile arquivo) throws Exception {
		return null;
	}
	
	@Override
	public void compactar() {
		
	}
	
}