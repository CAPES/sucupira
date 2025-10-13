package br.gov.capes.arq.helper;

import java.io.File;
import java.io.InputStream;
import java.util.zip.ZipFile;

import org.apache.commons.io.FileUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;

/**
 * Método responsável pela descompactação de arquivos
 * 
 * @author Thalisson Muriel
 *
 */
public class DescompactarZip implements Descompactador{

	@Override
	public InputStream descompactar(UploadedFile arquivo) throws Exception {
		InputStream conteudo = null;
		
		if(arquivo != null){
			File arquivoDescompactado = new File(arquivo.getName());
			FileUtils.copyInputStreamToFile(arquivo.getInputStream(), arquivoDescompactado);
			
			ZipFile zip = new ZipFile(arquivoDescompactado);
			
			try{
				conteudo = zip.getInputStream(zip.getEntry(arquivo.getName().replaceAll(".zip", ".txt")));
			}catch(Exception e){
				e.printStackTrace();
				return null;
			}
		}
		
		return conteudo;
	}

	@Override
	public void compactar() {
		
	}

}
