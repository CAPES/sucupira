package br.gov.capes.arq.arquivos.jsf;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.enterprise.context.ApplicationScoped;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.service.EnvioArquivoService;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.AbstractMBean;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ArquivoUtil;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Responsável por realizar operações no que diz respeito aos arquivos
 * 
 * @author Mário Melo
 *
 */
@Named
@ApplicationScoped
public class ArquivoMBean extends AbstractMBean{
	
	//Limite é de 250 Megas = 262144000 bytes
	//public static final long TAMANHO_MAXIMO = 262144000;
	
	//Limite é de 500 Megas = 524288000 bytes
    public static final long TAMANHO_MAXIMO = 524288000;
	
	//Limite de 600 Megas = 629145600 bytes para a DAV
	public static final long TAMANHO_MAXIMO_DAV = 629145600;
	
	public static final List<String> EXTENSAO_VALIDAS = Arrays.asList("doc", "docx", "xls", "xlsx", "csv", "ppt", "pptx", "jpg", "jpeg", "png", "gif", "pdf", "zip", "rar", "html", "mp4", "webm", "txt");
	
	/** Responsável pelo envio de arquivo */
	@Inject
	private EnvioArquivoService envioArquivoService;

	/** Responsável pelo anexo de arquivo */
	private UploadedFile anexo;
	
	/**
	 * Recupera as informações de um arquivo.
	 * 
	 * @param idArquivo
	 * @return
	 * @throws ServicoDocumentosException
	 */
	public Map<String, Object> recuperaInformacoesArquivo(long idArquivo) throws ServicoDocumentosException{
		return envioArquivoService.infoArquivo(idArquivo);
	}
	
	/**
	 * Método responsável por validar um anexo
	 * @param anexoToValidate
	 * @return
	 * @throws IOException 
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws DAOException 
	 */
	public boolean validateDocumento(UploadedFile anexoToValidate) throws IOException, DAOException, SQLException, ServicoDocumentosException {
		ListaMensagens lista = new ListaMensagens();
		
		if(anexoToValidate == null){
			lista.addErro("Será necessário informar um documento");
		
		}else{
			if(anexoToValidate.getSize() > TAMANHO_MAXIMO)
				lista.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a "+getTamanhoMaximoMega()+"MB");
			
			Arquivo arquivo = new Arquivo(anexoToValidate);
			
			if(ValidatorUtil.isEmpty(arquivo.getExtensao()))
				lista.addErro("Não é possível anexar um arquivo sem extensão.");
			
			else if(!existeExtensaoArquivo(arquivo)) 
				lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
			
			else if(!EXTENSAO_VALIDAS.contains(arquivo.getExtensao())) 
				lista.addErro("Não é possível anexar este arquivo. Extensão inválida.");
		}
			
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por validar um anexo enviado pela DAV no Trabalho de Conclusão de Curso
	 * @param anexoToValidate
	 * @return
	 * @throws IOException 
	 * @throws ServicoDocumentosException 
	 * @throws SQLException 
	 * @throws DAOException 
	 */
	public boolean validateDocumentoDAV(UploadedFile anexoToValidate) throws IOException, DAOException, SQLException, ServicoDocumentosException {
		ListaMensagens lista = new ListaMensagens();
		
		if(anexoToValidate == null){
			lista.addErro("Será necessário informar um documento");
		
		}else{
			if(anexoToValidate.getSize() > TAMANHO_MAXIMO_DAV)
				lista.addErro("Não é possível anexar um arquivo cujo tamanho seja superior a "+getTamanhoMaximoMegaDAV()+"MB.");
			
			Arquivo arquivo = new Arquivo(anexoToValidate);
			
			if(ValidatorUtil.isEmpty(arquivo.getExtensao()))
				lista.addErro("Não é possível anexar um arquivo sem extensão.");
			
			else if(!existeExtensaoArquivo(arquivo)) 
				lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
		}
			
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por recuperar um arquivo
	 * 
	 * @param idArquivo
	 * @param info
	 * @throws Exception
	 */
	public void recuperaArquivo(long idArquivo, Map<String, Object> info) throws Exception{
		if(info != null && ((String)info.get("excluido")).equalsIgnoreCase("N")) {
			String nome = (String)info.get("nome");
			Integer length = (Integer)info.get("tamanho");
			String contentType = (String)info.get("contentType");
			String data = (String)info.get("dataUltAlteracao");
			
			getExternalContext().responseReset(); 
			getExternalContext().setResponseContentType(contentType); 
			getExternalContext().setResponseContentLength(length.intValue());
			getExternalContext().addResponseHeader("Last-Modified",data);
			getExternalContext().setResponseHeader("Content-Disposition", "attachment; filename=\"" + nome + "\""); 
	
		    envioArquivoService.recuperaArquivo(getExternalContext().getResponseOutputStream(), idArquivo);
		    
		    getFacesContext().responseComplete();
		}
	}
	
	/**
	 * Método responsável por recuperar um arquivo
	 * 
	 * @param idArquivo
	 * @throws Exception
	 */
	public void recuperaArquivo(long idArquivo) throws Exception{
		recuperaArquivo(idArquivo, recuperaInformacoesArquivo(idArquivo));
	}
	
	/**
	 * Direciona para download o aruqivo passado como parametro
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	
	public void recuperaArquivo(Arquivo arquivo) throws Exception{
		if (arquivo.isEmpty())
			return;
		
		getExternalContext().responseReset(); 
		getExternalContext().setResponseContentType(arquivo.getContentType()); 
		getExternalContext().setResponseContentLength((new Long(arquivo.getTamanho())).intValue());
		getExternalContext().addResponseHeader("Last-Modified",CalendarUtil.formatDate(new Date()));
		getExternalContext().setResponseHeader("Content-Disposition", "attachment; filename=\"" + arquivo.getNome() + "\""); 
		
		byte[] bbuf = new byte[1024];  
		int bytesRead = 0;
		
		InputStream is = arquivo.getConteudo();
		while((bytesRead = is.read(bbuf)) != -1)
			getExternalContext().getResponseOutputStream().write(bbuf, 0, bytesRead);
		
		getExternalContext().getResponseOutputStream().close();
	    getFacesContext().responseComplete();
	}
	
	/**
	 * Método responsável pelo anexo de arquivos
	 * 
	 * @param e
	 * @return
	 * @throws Exception
	 */
	public String adicionarAnexo(EntidadeArquivo e) throws Exception {
		long tamanhoMax = 20*5242880;
		
		if(e.getLimiteArquivo() != null)
			tamanhoMax = e.getLimiteArquivo();
		
		if(anexo != null) {
			
			if(anexo.getSize() > tamanhoMax) {		
				addMensagemErro("Não é possível anexar um arquivo cujo tamanho seja superior a 100MB");
				anexo = null;
				return null;
			}			
			
			Arquivo arquivo = new Arquivo(anexo);
			
			if(!existeExtensaoArquivo(arquivo)) {
				addMensagemErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
				anexo = null;
				return null;
			}
						
			e.setArquivo(arquivo);
		}
		else addMensagemErro("É necessário informar um documento.");
		anexo = null;
		
		return null;
	}
	
	/**
	 * Recupera apenas as informações de um determinado arquivo.
	 * 
	 * @param idArquivo
	 * @return
	 * @throws ServicoDocumentosException 
	 */
	public Arquivo getArquivo(long idArquivo) throws ServicoDocumentosException{
		if(idArquivo == 0)
			return null;
		
		Map<String, Object> info = recuperaInformacoesArquivo(idArquivo);
		
		if(info == null || info.isEmpty() || info.get("nome") == null)
			return null;
		
		Arquivo arquivo = new Arquivo(info);
		
		return arquivo;
	}
	
	/**
	 * Método utilizado para renderizar uma imagem utilizando o componente do Richfaces
	 * 
	 * a4j:mediaOutput
	 * @param idArquivo
	 * @throws Exception
	 */
	public void recuperaFotoArquivo(long idArquivo) throws Exception{
		if(ValidatorUtil.isNotEmpty(envioArquivoService.infoArquivo(idArquivo))) {
			Arquivo arquivo = new Arquivo(envioArquivoService.infoArquivo(idArquivo));
			InputStream is = envioArquivoService.recuperaArquivo(idArquivo);
			BufferedImage img = ImageIO.read(is);
			
			if(img != null){
				ImageIO.write(img, arquivo.getExtensao(), getCurrentResponse().getOutputStream());
			}
		} else {
			Arquivo arquivo = new Arquivo(envioArquivoService.infoArquivoFoto(idArquivo));
			InputStream is = envioArquivoService.recuperaArquivoFoto(idArquivo);
			BufferedImage img = ImageIO.read(is);
			
			if(img != null){
				ImageIO.write(img, arquivo.getExtensao(), getCurrentResponse().getOutputStream());
			}
		}
	}
	
	/**
	 * Verifica se a extensão do arquivo existe
	 * 
	 * @return
	 * @throws ServicoDocumentosException 
	 */
	public boolean existeExtensaoArquivo(Arquivo arquivo) throws ServicoDocumentosException{
		return envioArquivoService.existeExtensaoArquivo(arquivo.getExtensao());
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}
	
	public long getTamanhoMaximoByte(){
		return TAMANHO_MAXIMO;
	}
	
	public long getTamanhoMaximoMega(){
		return ArquivoUtil.byteToMbyte(TAMANHO_MAXIMO);
	}
	
	public long getTamanhoMaximoMegaDAV(){
		return ArquivoUtil.byteToMbyte(TAMANHO_MAXIMO_DAV);
	}
}