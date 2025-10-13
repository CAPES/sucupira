package br.gov.capes.arq.arquivos.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.inject.Inject;
import javax.servlet.http.HttpServletResponse;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.cadastrodocumentos.modelo.Documento;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.services.ServicoDocumento;
import oracle.sql.TIMESTAMP;

/**
 * Classe utilitária para manipulação dos arquivos. Permite
 * inserção, remoção e recuperação de arquivos do banco de dados.
 * Pode dividir a base de arquivos em vários clusters, que armazenam 
 * os arquivos divididos em pedaços (ou itens). Na hora da recuperação, os
 * pedaços dos arquivos são juntados novamente.
 *
 * @author Mário Melo
 *
 */
@Stateless
public class EnvioArquivoService implements Serializable{
	
	/** Responsável pela gerência de documentos */
	@Inject
	private ServicoDocumento servicoDocumento;
	
	/**
	 * Método responsável pela inserção de arquivo para envio
	 * 
	 * @param arquivo
	 * @param usuario
	 * @param tipoDocumento
	 * @return
	 * @throws ArqException
	 * @throws DAOException
	 */
	@TransactionAttribute(TransactionAttributeType.MANDATORY)
	public long inserirArquivo(Arquivo arquivo, Long idUsuario, String nomeUsuario, Long tipoDocumento) throws DAOException {
		try{
			
			//Documento
			Documento doc = new Documento();
			doc.setContentType(arquivo.getContentType());
			doc.setDados(arquivo.getConteudo());
			doc.setExtensao(arquivo.getExtensao());
			doc.setIdUsuario(idUsuario);
			doc.setNome(arquivo.getNome());
			doc.setNomeUsuario(nomeUsuario);
			doc.setTipoArquivo(tipoDocumento);
			doc.setTamanho(arquivo.getTamanho());
			doc.setDataInsercao(new Date());
			
			long idArquivo = servicoDocumento.inserirDocumento(doc);
			arquivo.setId(idArquivo);
			
			return idArquivo;
		}catch(Exception e){
			throw new DAOException(e); 
		}
	}
	


	/**
	 * Lê o arquivo armazenado em um nó do cluster e joga o seu conteúdo
	 * para o OutputStream de response
	 *
	 * @param response
	 * @param idArquivo
	 * @throws Exception 
	 * @throws IOException 
	 * @throws SQLException 
	 */
	public void recuperaArquivo(HttpServletResponse response, Long idArquivo) throws Exception {
		Map<String, Object> info = servicoDocumento.infoArquivo(idArquivo);
		if (info != null && ((String)info.get("excluido")).equalsIgnoreCase("N")) {
			String nome = (String) info.get("nome");
			Integer length = ((BigDecimal) info.get("tamanho")).intValue();
			String contentType = (String) info.get("contentType");
			Date data = ((TIMESTAMP) info.get("dataUltAlteracao")).dateValue();

			response.setContentType(contentType);
			response.setContentLength(length);
			response.addHeader("Last-Modified", new SimpleDateFormat("d MMM yyyy HH:mm:ss 'GMT'").format(data));


			response.setHeader("Content-disposition", "attachment; filename=\"" + nome + "\"");


			recuperaArquivo(response.getOutputStream(), idArquivo);
		}
	}

	/**
	 * Responsável por recuperar a informação referente ao arquivo
	 * 
	 * @param idArquivo
	 * @return Mapa contendo as informações do arquivo. As chaves do mapa : id, tipo, nome, contentType, tamanho, dataUltAlteracao, usuario, excluido, aplicacao, assunto e observacao.
	 * @throws ServicoDocumentosException
	 */
	public  Map<String, Object> infoArquivo(long idArquivo) throws ServicoDocumentosException{
		return  servicoDocumento.infoArquivo(idArquivo);
	}
	
	public  Map<String, Object> infoArquivoFoto(long idArquivo) throws ServicoDocumentosException{
		return  servicoDocumento.infoArquivoFoto(idArquivo);
	}
	
	/**
	 * Lê o arquivo armazenado em um nó do cluster e joga o seu conteúdo
	 * para o OutputStream passado como parâmetro.
	 * 
	 * @param os
	 * @param idArquivo
	 * @throws IOException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 * @throws Exception
	 */
	public  void recuperaArquivo(final OutputStream os, final long idArquivo) throws IOException, SQLException, DAOException, ServicoDocumentosException {
		InputStream is = servicoDocumento.recuperarArquivo(idArquivo);
		
        byte[] bbuf = new byte[1024];  
		int bytesRead = 0;
		
		while((bytesRead = is.read(bbuf)) != -1)
			os.write(bbuf, 0, bytesRead);
		
        os.close();		
	}
	
	/**
	 * Lê o arquivo armazenado em um nó do cluster e joga o seu conteúdo
	 * para o OutputStream passado como parâmetro.
	 * 
	 * @param os
	 * @param idArquivo
	 * @throws IOException 
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 * @throws Exception
	 */
	public  InputStream recuperaArquivo(long idArquivo) throws ServicoDocumentosException {
		return servicoDocumento.recuperarArquivo(idArquivo);
	}
	
	public  InputStream recuperaArquivoFoto(long idArquivo) throws ServicoDocumentosException {
		return servicoDocumento.recuperarArquivoFoto(idArquivo);
	}

	/**
	 * Realiza a geração do código hash conforme os dados informados.
	 * 
	 * @param codigoHashString
	 * @return
	 * @throws NoSuchAlgorithmException
	 */
	protected String gerarCodigoHash(String codigoHashString) {
		MessageDigest md;
		try {
			md = MessageDigest.getInstance("MD5");
			md.update(codigoHashString.getBytes());
			byte[] hashMd5 = md.digest();
			return hashMd5.toString();
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
			return codigoHashString;
		}
	}
	
	/**
	 * Responsável por verificar se a extensão do arquivo existe.
	 * 
	 * @param extensao
	 * @return
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	public boolean existeExtensaoArquivo(String extensao) throws ServicoDocumentosException {
		return servicoDocumento.existeExtensao(extensao);
	}
	
	/**
	 * Responsável por verificar se a extensão do arquivo existe.
	 * 
	 * @param arquivo
	 * @return
	 * @throws SQLException 
	 * @throws DAOException 
	 * @throws ServicoDocumentosException 
	 */
	public boolean existeExtensaoArquivo(Arquivo arquivo) throws ServicoDocumentosException{
		if(arquivo != null)
			return existeExtensaoArquivo(arquivo.getExtensao());
		return false;
	}
	
}