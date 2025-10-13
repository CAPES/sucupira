package br.gov.capes.arq.helper;

import java.io.InputStream;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Entidade responsável pelo auxílio na descompactação de arquivos
 * 
 * @author Thalisson Muriel
 *
 */
public class DescompactadorHelper {
	
	/**
	 * Método responsável pela descompactação de arquivos
	 * 
	 * @param arquivo
	 * @return
	 * @throws Exception
	 */
	public static InputStream descompactar(UploadedFile arquivo) throws Exception{
		if(arquivo == null)
			return null;
		
		String extensao = getExtensao(arquivo);
		
		if(ValidatorUtil.isEmpty(extensao))
			return null;
		
		if(extensao.equals("txt"))
			return arquivo.getInputStream();
		
		Descompactador descompactador = getDescompactador(extensao);
		
		if(descompactador == null)
			return null;
		
		return descompactador.descompactar(arquivo);
	}
	
	/**
	 * Responsável por verifcar qual a extensão do arquivo para realizar a descompactação
	 * 
	 * @param extensao
	 * @return
	 */
	public static Descompactador getDescompactador(String extensao){
		if(ValidatorUtil.isEmpty(extensao))
			return null;
		
		if(extensao.equals("zip"))
			return new DescompactarZip();
		else if(extensao.equals("rar"))
			return new DescompactarRar();
		else
			return null;
	}
	
	public static String getExtensao(UploadedFile arquivo){
		return arquivo.getName().substring(arquivo.getName().length() - 3);
	}
	
}