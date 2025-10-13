package br.gov.capes.arq.arquivos.dominio;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.util.Map;

import org.apache.commons.io.FilenameUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Classe auxiliar para armazenar e recuperar arquivos
 * 
 * @author Thalisson Muriel
 *
 */
public class Arquivo implements Serializable {
	
	/** Identificador da entidade */
	private long id;

	private String contentType; 

	/** Indica o nome do arquivo */
	private String nome;

	/** Indica o tamanho do arquivo */
	private long tamanho;

	/** Representa o tipo de documento */
	private Long tipo;
	
	private SucupiraTempFile sucupiraTempFile;
	
	public Arquivo(long id){
		this.id = id;
	}
	
	public Arquivo() {
		
	}
	
	/**
	 * Cria um arquivo usado no upload para o cadastro de documentos
	 * @param uploadFile
	 * @throws IOException
	 */
	public Arquivo(UploadedFile uploadFile) throws IOException{
		nome = uploadFile.getName();
		contentType = uploadFile.getContentType();
		tamanho= uploadFile.getSize();
		criarAquivoTemporario(uploadFile.getInputStream());
	}
	
	/**
	 * Cria um arquivo para ser usado no cadastro de documentos
	 * @param file
	 * @throws IOException
	 */
	public Arquivo(SucupiraTempFile file) throws IOException{
		nome = file.getName();
		contentType = Files.probeContentType(file.toPath());
		tamanho= file.length();
		sucupiraTempFile = file;
	}
	
	/**
	 * Responsável por recuperar as informações sobre arquivo
	 * 
	 * @param informacoes
	 */
	public Arquivo(Map<String, Object> informacoes){
		id = Long.valueOf((Integer)informacoes.get("id")); 
		nome = (String)informacoes.get("nome");
		contentType = (String)informacoes.get("contentType");
		tamanho =  Long.valueOf((Integer)informacoes.get("tamanho")); 
		tipo = Long.valueOf((Integer)informacoes.get("tipo"));
	}
	
	/**
	 * Recupera o tamanho do arquivo
	 * 
	 * @return
	 */
	public String getSize(){
		if(tamanho/(1024*1024) > 0)
			return tamanho/(1024*1024) + " MB";
		else if(tamanho/1024 > 0)
			return tamanho/1024 + " Kbytes";
		else
			return tamanho + " bytes";
	}
	
	 /**
	  * Recupera o tipo do arquivo
	  * 
	  * @return
	  */
	public String getExtensao(){
		return FilenameUtils.getExtension(nome).toLowerCase(); 
	}
	public boolean isEmpty() throws Exception{
		return ValidatorUtil.isEmpty(nome) && ValidatorUtil.isEmpty(getConteudo());
	}

	public InputStream getConteudo() throws FileNotFoundException {
		return new FileInputStream(sucupiraTempFile);
	}
	
	/**
	 * Cria uma novo arquivo temporário a partir do inputStream
	 * @param inputStream
	 * @throws IOException
	 */
	private void criarAquivoTemporario(InputStream inputStream) throws IOException {
		
		sucupiraTempFile = new SucupiraTempFile();
		
		try(OutputStream os = new FileOutputStream(sucupiraTempFile)){
			byte[] buffer = new byte[1024];
	        int bytesRead;
	        
	        //read from is to buffer
	        while((bytesRead = inputStream.read(buffer)) !=-1){
	            os.write(buffer, 0, bytesRead);
	        }
	        
	        //flush OutputStream to write any buffered data to file
	        os.flush();
		}
		
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getContentType() {
		return contentType;
	}

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public long getTamanho() {
		return tamanho;
	}

	public void setTamanho(long tamanho) {
		this.tamanho = tamanho;
	}

	public Long getTipo() {
		return tipo;
	}

	public void setTipo(Long tipo) {
		this.tipo = tipo;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = (int) (prime * result + id);
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj == null)
			return false;

		if(obj instanceof Arquivo){
			if(this.getId() != 0)
				return ((Arquivo)obj).getId() == this.getId();
		}
		return false;
	}

	public SucupiraTempFile getSucupiraTempFile() {
		return sucupiraTempFile;
	}

	public void setSucupiraTempFile(SucupiraTempFile sucupiraTempFile) {
		this.sucupiraTempFile = sucupiraTempFile;
	}

}