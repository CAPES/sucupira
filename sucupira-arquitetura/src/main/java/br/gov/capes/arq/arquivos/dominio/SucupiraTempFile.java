package br.gov.capes.arq.arquivos.dominio;

import java.io.File;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;

/**
 * Classe que serve par criar arquivos temporários no sucupira 
 * @author Jusabe Samuel
 */
public class SucupiraTempFile extends File{

	private static final long serialVersionUID = 1L;

	public final static String PREFIXO_TEMP_FILE = "tempfile_SUCUPIRA_";
	
	/**
	 * Cria um arquivo temporário no diretório temporário da aplicação
	 */
	public SucupiraTempFile() {
		this(PREFIXO_TEMP_FILE);
	}
	
	/**
	 * Cria um arquivo temporário no diretório temporário da aplicação
	 * @param fileName
	 */
	public SucupiraTempFile(String fileName) {
		this(fileName, ".tmp");
	}
	/**
	 * Cria um arquivo temporário no diretório temporário da aplicação
	 * @param fileName
	 * @param extension
	 */
	public SucupiraTempFile(String fileName, String extension) {
		super(ParametroHelper.getInstance().getParametro(ParametrosGerais.DIRETORIO_ARQUIVOS_TEMPORARIOS), fileName + System.currentTimeMillis() + extension);
	}
	
	/**
	 * Quando o GC for liberar a posição de memória, então remove o arquivo temporário
	 */
	@Override
	protected void finalize() throws Throwable {
		super.finalize();
		if(exists()){
			delete();
		}
	}

}
