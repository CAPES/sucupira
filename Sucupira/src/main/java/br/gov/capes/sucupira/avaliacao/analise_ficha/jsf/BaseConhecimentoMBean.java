package br.gov.capes.sucupira.avaliacao.analise_ficha.jsf;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.context.SucupiraScoped;
import br.gov.capes.arq.util.CalendarUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.davi.modelo.BaseConhecimento;
import br.gov.capes.davi.modelo.BaseConhecimentoDocumento;
import br.gov.capes.sucupira.avaliacao.analise_ficha.negocio.ProcessadorBaseConhecimento;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SucupiraScoped
public class BaseConhecimentoMBean extends AbstractSucupiraMBean{

	@EJB
	private ProcessadorBaseConhecimento processador;
	
	private transient List<BaseConhecimento> bases;
	
	private List<TipoDocumento> tiposDocumentos;
	
	private transient ListDataModel<BaseConhecimentoDocumento> arquivos;
	
	private transient BaseConhecimento baseConhecimento;
	
	private long tipoDocumentoId;
	
	private TipoDocumento tipoDocumento;
	
	private UploadedFile novoArquivo;

	private static final Logger LOG = LoggerFactory.getLogger(BaseConhecimentoMBean.class);
	
	@PostConstruct
	private void init() {
		this.baseConhecimento = new BaseConhecimento();
		this.tipoDocumento = new TipoDocumento();
		this.bases = new ArrayList<>();
		this.tiposDocumentos = new ArrayList<>();
		try {
			bases = processador.getall();
			tiposDocumentos = getGenericDao().findAll(TipoDocumento.class, "nome", "ASC");
		} catch (NegocioException e) {
			addMensagemErro(e.getMessage());
		}
	}
	
	public void initArquivos() throws NegocioException {
		novoArquivo = null;
		tipoDocumento = new TipoDocumento();
		
		arquivos = new ListDataModel<>(new ArrayList<BaseConhecimentoDocumento>());
		try {
			List<BaseConhecimentoDocumento> documentos = processador.getArquivos(baseConhecimento);
			if (documentos == null || documentos.isEmpty()) {
				return;
			}
			
			for(BaseConhecimentoDocumento documento : documentos) {
				int index = tiposDocumentos.indexOf(new TipoDocumento(documento.getTipoDocumentoId()));
				if (index >= 0) {
					TipoDocumento tipo = tiposDocumentos.get(index);
					documento.setTipoDocumentoNome(tipo.getNome());
				}
			}
			arquivos = new ListDataModel<>(documentos);
		} catch (NegocioException e) {
			addMensagemAvisoAjax("Ocorreu um erro ao carregar os arquivos da base de conhecimento", "baseArquivoMessage");
		}
	}
	
	public String removeArquivo() throws NegocioException {
		
		BaseConhecimentoDocumento arquivo = arquivos.getRowData();
		try {
			processador.remove(baseConhecimento, arquivo.getDocumentoId());
			addMensagemInformacao("Arquivo removido da base de conhecimento com sucesso.");
			initArquivos();
		} catch (Exception e) {
			LOG.error("Erro ao remover arquivo da base de conhecimento.", e.getMessage());
			addMensagemErro("Erro ao remover arquivo da base de conhecimento.");
		}
		return null;
	}
	
	public String adicionaArquivo() throws NegocioException {
		String fullFilename = novoArquivo.getName();
		int index = fullFilename.lastIndexOf('.');
		String filename = fullFilename.substring(0, index) + "_";
		String extension = fullFilename.substring(index);
		
		SucupiraTempFile arquivo = new SucupiraTempFile(filename, extension);
		try (FileOutputStream fos = new FileOutputStream(arquivo)){
			fos.write(novoArquivo.getBytes());
			processador.adiciona(baseConhecimento, tipoDocumento.getId(), arquivo);
			addMensagemInformacao("Arquivo adicionado a base de conhecimento com sucesso.");
			initArquivos();
		} catch (Exception e) {
			LOG.error("Erro ao adicionar arquivo da base de conhecimento.", e.getMessage());
			addMensagemErro("Erro ao adicionar arquivo da base de conhecimento.");
		}
		return null;
	}
	
	public void download() throws NegocioException {
		BaseConhecimentoDocumento documento =  arquivos.getRowData();
		
		if (documento == null) {
			addMensagemErro("Documento selecionado não identificado. Tente novamente.");
			return;
		}
		
		InputStream is = processador.getDadosArquivo(baseConhecimento, documento);
		
		getExternalContext().responseReset(); 
		getExternalContext().setResponseContentType(documento.getContentType()); 
		getExternalContext().addResponseHeader("Last-Modified",CalendarUtil.formatDate(documento.getDataSituacao()));
		getExternalContext().setResponseHeader("Content-Disposition", "attachment; filename=\"" + documento.getNome() + "\""); 
		
		byte[] bbuf = new byte[1024];  
		int bytesRead = 0;
		
		try {
			while((bytesRead = is.read(bbuf)) != -1)
				getExternalContext().getResponseOutputStream().write(bbuf, 0, bytesRead);

			getExternalContext().getResponseOutputStream().close();
			getFacesContext().responseComplete();
		} catch (IOException e) {
			throw new NegocioException("Ocorreu um erro ao preparar o arquivo para download.");
		}
		
	}
	
	public List<SelectItem> getAutocompleteTipoDocumento(String termo) {
		List<SelectItem> autocomplete = new ArrayList<>();
		
		for (TipoDocumento tipo : tiposDocumentos) {
			if (tipo.getNome().toUpperCase().contains(termo.toUpperCase())) {
				autocomplete.add(new SelectItem(tipo.getId(), tipo.getNome()));
			}
		}
		
		return autocomplete;
	}
	
	public List<SelectItem> getComboBaseConhecimento() {
		return toSelectItens(bases, "id", "nome");
	}
	
	public ListDataModel<BaseConhecimentoDocumento> getArquivos() {
		return arquivos;
	}

	public UploadedFile getNovoArquivo() {
		return novoArquivo;
	}

	public void setNovoArquivo(UploadedFile novoArquivo) {
		this.novoArquivo = novoArquivo;
	}

	public BaseConhecimento getBaseConhecimento() {
		return baseConhecimento;
	}

	public void setBaseConhecimento(BaseConhecimento baseConhecimento) {
		this.baseConhecimento = baseConhecimento;
	}

	public long getTipoDocumentoId() {
		return tipoDocumentoId;
	}

	public void setTipoDocumentoId(long tipoDocumentoId) {
		this.tipoDocumentoId = tipoDocumentoId;
	}

	public TipoDocumento getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(TipoDocumento tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}
	
}
