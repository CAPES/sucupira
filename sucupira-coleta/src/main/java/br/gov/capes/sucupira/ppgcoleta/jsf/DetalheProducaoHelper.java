package br.gov.capes.sucupira.ppgcoleta.jsf;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import com.github.junrar.Archive;
import com.github.junrar.exception.RarException;
import com.github.junrar.rarfile.FileHeader;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddDetalheProducao;
import br.gov.capes.sucupira.ppgcoleta.dominio.AddPrograma;

@Named
@RequestScoped
public class DetalheProducaoHelper extends ProgramaIesMBean<AddPrograma> {
	
	private static final long serialVersionUID = 1L;

	@Inject
	protected ArquivoMBean arquivoMBean;
	
	private List<Arquivo> arquivos;

	private String nomeArquivo;

	private long idArquivo;

	public boolean isExibirLink(AddDetalheProducao detalhe) {
		if(!detalhe.isUpload())
			return false;

		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(detalhe.getValorItem()));
			String nome = (String) info.get("nome");
			
			return (nome.endsWith(".xls")   || nome.endsWith(".XLS")  || nome.endsWith(".xlsx") || nome.endsWith(".XLSX") ||
					nome.endsWith(".CSV")  || nome.endsWith(".csv")  || nome.endsWith(".pdf")  || nome.endsWith(".doc")  ||
					nome.endsWith(".docx") || nome.endsWith(".jpg")  || nome.endsWith(".JPG")  || nome.endsWith(".jpeg") ||
					nome.endsWith(".JPEG") || nome.endsWith(".png")  || nome.endsWith(".PNG")  || nome.endsWith(".GIF")  ||
					nome.endsWith(".gif")  || nome.endsWith(".html") || nome.endsWith(".HTML") || nome.endsWith(".ppt")  || 
					nome.endsWith(".PPT")  || nome.endsWith(".pptx") || nome.endsWith(".PPTX"))||nome.endsWith(".PPTX");
		} catch (NumberFormatException | ServicoDocumentosException e) { 
			e.printStackTrace();
		}
		
		return false;
		
	}
	
	public boolean isArquivoMp4Webm(AddDetalheProducao detalhe) {
		
		if(!detalhe.isUpload())
			return false;
		
		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(detalhe.getValorItem()));
			String nome = (String) info.get("nome");
			
			return (nome.endsWith(".mp4")  || nome.endsWith(".MP4") || nome.endsWith(".WEBM") || nome.endsWith(".webm"));
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public boolean isArquivoZip(AddDetalheProducao detalhe) throws NumberFormatException, ConfiguracaoAmbienteException, ServicoDocumentosException {
		
		if(!detalhe.isUpload())
			return false;
		
		if(detalhe.getValorItem() != null) {
			try {
				Map<String, Object> info =  arquivoMBean.recuperaInformacoesArquivo(new Long(detalhe.getValorItem()));
				String nome = (String) info.get("nome");
				
				if(nome.endsWith(".zip")) {
					getArquivosFromZip(detalhe);
					return true;
				}
				
				if(nome.endsWith(".rar")) {
					getArquivosFromRar(detalhe);
					return true;
				}
				
			}catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		return false;
	}
	
	public List<Arquivo> getArquivosFromZip(AddDetalheProducao valorItemProducao) {
		
		try {
			
			InputStream is = BeanUtil.getBean(ServicoDocumento.class).recuperarArquivo(new Long(valorItemProducao.getValorItem()));          
		    ZipInputStream zipIn = new ZipInputStream(is);
		    ZipEntry entry = zipIn.getNextEntry();
		    arquivos = new ArrayList<>();
		              
		    while (entry !=  null){
		        if(!entry.isDirectory()) {
			    	Arquivo a = new Arquivo(new Long(valorItemProducao.getValorItem()));
			        a.setNome(entry.getName());
			        arquivos.add(a);
		        }
		        entry = zipIn.getNextEntry();
		    }   			
		} catch (Exception e) {
			e.printStackTrace(); 
		}
		
		return arquivos;
	}
	
	private void getArquivosFromRar(AddDetalheProducao item) {
		
		try {
			InputStream is = BeanUtil.getBean(ServicoDocumento.class).recuperarArquivo(new Long(item.getValorItem()));
			Archive archive = new Archive(is);			
			List<FileHeader> header = archive.getFileHeaders();
			arquivos = new ArrayList<>();
			
			for(FileHeader f : header) {
				Arquivo a = new Arquivo(new Long(item.getValorItem()));
		        a.setNome(f.getFileNameString());
		        arquivos.add(a);
			}
		} catch (ServicoDocumentosException | RarException | IOException e) {
			e.printStackTrace();
		}

	}
	
	public boolean isExibirLinkZip(String nome) {
		
		try {
			return nome.endsWith(".ppt") || nome.endsWith(".PPT") || nome.endsWith(".pptx")|| nome.endsWith(".PPTX")||
				   nome.endsWith(".jpg") || nome.endsWith(".JPG") || nome.endsWith(".jpeg")|| nome.endsWith(".JPEG")||
				   nome.endsWith(".png") || nome.endsWith(".PNG") || nome.endsWith(".GIF") || nome.endsWith(".gif") ||
				   nome.endsWith(".html")|| nome.endsWith(".HTML")|| nome.endsWith(".xls") || nome.endsWith(".XLS") || 
				   nome.endsWith(".xlsx")|| nome.endsWith(".XLSX")|| nome.endsWith(".CSV") || nome.endsWith(".csv") || 
				   nome.endsWith(".pdf") || nome.endsWith(".PDF") ||nome.endsWith(".DOC")  || nome.endsWith(".doc")  ||
				   nome.endsWith(".docx")|| nome.endsWith(".DOCX");
		} catch (NumberFormatException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public boolean isExibirLinkZipMp4Webm(String nome) {
		
		try {
			return nome.endsWith(".mp4") || nome.endsWith(".MP4") || nome.endsWith(".WEBM")|| nome.endsWith(".webm");
		} catch (NumberFormatException e) {
			e.printStackTrace();
		}
		
		return false;
	}

	public String recuperarNomeArquivo(AddDetalheProducao detalhe) {
		
		try {
			return arquivoMBean.getArquivo(new Long(detalhe.getValorItem())).getNome();
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
			return "";
		}
	}
	
	public void recuperaArquivo(long idArquivo) throws Exception {
		
		arquivoMBean.recuperaArquivo(idArquivo);
	}
	
	public void visualizarArquivo() {	

		long idArquivo = getParameterLong("idArquivo");
		String nomeArquivo = getParameter("nomeArquivo");
		this.nomeArquivo = nomeArquivo;
		this.idArquivo = idArquivo;
	}

	public List<Arquivo> getArquivos() {
		return arquivos;
	}

	public void setArquivos(List<Arquivo> arquivos) {
		this.arquivos = arquivos;
	}

	public String getNomeArquivo() {
		return nomeArquivo;
	}

	public void setNomeArquivo(String nomeArquivo) {
		this.nomeArquivo = nomeArquivo;
	}

	public long getIdArquivo() {
		return idArquivo;
	}

	public void setIdArquivo(long idArquivo) {
		this.idArquivo = idArquivo;
	}
}
