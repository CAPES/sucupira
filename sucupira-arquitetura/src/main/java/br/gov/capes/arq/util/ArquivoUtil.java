package br.gov.capes.arq.util;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;

public class ArquivoUtil {

	private static final int MULTIPLICADOR_BIT = 8;
	
	private static final int MULTIPLICADOR_BYTE = 1024;
	
	public static long bitToByte(long tamanhoArquivoBit){
		return tamanhoArquivoBit / MULTIPLICADOR_BIT;
	}
	
	public static long byteToKbyte(long tamanhoArquivoByte){
		return tamanhoArquivoByte / MULTIPLICADOR_BYTE;
	}
	
	public static long kbyteToMbyte(long tamanhoArquivoKbyte){
		return tamanhoArquivoKbyte / MULTIPLICADOR_BYTE;
	}
	
	public static long byteToMbyte(long tamanhoArquivoByte){
		return kbyteToMbyte(byteToKbyte(tamanhoArquivoByte));
	}
	
	public static long mbyteToKbyte(long tamanhoArquivoMbyte){
		return tamanhoArquivoMbyte * MULTIPLICADOR_BYTE;
	}
	
	public static long kbyteToByte(long tamanhoArquivoKbyte){
		return tamanhoArquivoKbyte * MULTIPLICADOR_BYTE;
	}
	
	public static long byteToBit(long tamanhoArquivoByte){
		return tamanhoArquivoByte * MULTIPLICADOR_BIT;
	}
	
	public static long mbyteToByte(long tamanhoArquivoMbyte){
		return kbyteToByte(mbyteToKbyte(tamanhoArquivoMbyte));
	}
	
	public static File getArquivoTrainamento(String fileName) throws URISyntaxException {
		ClassLoader classLoader = ArquivoUtil.class.getClassLoader();
        URL resource = classLoader.getResource(fileName);
        if (resource == null) {
            throw new IllegalArgumentException("file not found! " + fileName);
        } else {
            return new File(resource.toURI());
        }
	}
}
