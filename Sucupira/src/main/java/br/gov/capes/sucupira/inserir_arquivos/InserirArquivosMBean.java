package br.gov.capes.sucupira.inserir_arquivos;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.ServletOutputStream;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.minter_dinter.solicitacao.mensagem.MensagemNegocioSolicitacaoMinterDinter;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class InserirArquivosMBean extends SucupiraMBean<ArquivoDto> implements ComponenteFileUploadListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 9029590098638483410L;

	private static final String FORMULARIO = "/inserir_arquivos/formCadastro";

	private static final String FORM_DOWNLOAD = "/inserir_arquivos/downloadArquivos";

	private UploadedFile uploadedFile;

	private List<ArquivoDto> anexos;

	private String ids;

	@EJB
	private ProcessadorInserirArquivos processador;

	@Inject
	protected ArquivoMBean arquivoMBean;
	static final int TAMANHO_BUFFER = 8192;

	/**
	 * Variáveis utilizadas para o download de arquivos
	 */
	private boolean erro; 

	private SucupiraTempFile arquivo;

	private Future<SucupiraTempFile> result;

	@PostConstruct
	public void init() {
		anexos = new ArrayList<>();
		ids = "";
	}

	public void adicionaAnexo(){

		if (uploadedFile == null){
			addMensagemErro(MensagemNegocioSolicitacaoMinterDinter.MSG012.getMensagem());
			return;
		}

		try {
			Arquivo arquivo = new Arquivo(uploadedFile);

			ArquivoDto anexo = new ArquivoDto();
			anexo.setIdTipoDoc(TipoDocumento.OUTRO_DOCUMENTO);
			anexo.setArquivo(arquivo);
			anexo.setIdPessoa(getUsuarioLogado().getId());
			anexo.setNomePessoa(getUsuarioLogado().getNome());
			anexos.add(anexo);

			uploadedFile = null;
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e.printStackTrace();
		}

	}

	public void removeAnexo(EntidadeArquivo a) {
		if (a.getId() != 0) {
			anexos.remove(a);
			return;
		}

		for (int i = 0; i < anexos.size(); i++) {
			if(anexos.get(i).getArquivo().getNome().equalsIgnoreCase(a.getArquivo().getNome())){
				anexos.remove(i);
				break;
			}
		}
	}

	public String cadastrarDocumentos() throws DAOException {

		ids = processador.cadastrarDocumentos(anexos);

		addMensagemInformacao("Documento(s) cadastrado(s) com sucesso!");

		return "";

	}

	public String recuperaArquivo() throws DAOException, IOException, ServicoDocumentosException, InterruptedException {

		long idArea = ParametroHelper.getInstance().getParametroLong(ParametrosGerais.AREA_ARQUIVOS_PARA_DOWNLOAD);

		List<Long> ids = getDao(InserirArquivosDao.class).getIdsDocumentos(idArea);

		if(ids.isEmpty()) {
			addMensagemErro(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}

		if(result != null && !result.isDone()){
			addMensagemErro("Existe outro relatório sendo gerado, por favor aguarde alguns minutos e tente novamente.");
			return null;
		}

		arquivo = null;

		result = processador.realizarDownloadArquivos(ids);

		addMensagemInformacao("Foram encontrados " + ids.size() + " arquivos.");

		return redirect(FORM_DOWNLOAD);

	}

	public boolean isRelatorioPronto() throws Exception {
		if(arquivo != null )
			return true;

		if(result != null && result.isDone()){

			try {
				arquivo =  result.get();
			} catch (CancellationException | InterruptedException | ExecutionException e) {
				erro = true;
				result = null;
				arquivo = null;
				throw new Exception(e);
			}

			erro = false;
			result = null;

			return true;
		} else {
			return false;
		}
	}

	public void realizarDownloadArquivo() throws FileNotFoundException, IOException {
		getCurrentResponse().setContentType("application/zip");
		String FILE_NAME = "arquivos_programa.zip";

		// Then we have to get the Response where to write our file
		//HttpServletResponse response = (HttpServletResponse) context.getExternalContext().getResponse();

		getCurrentResponse().setContentType("application/force-download");

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=" + FILE_NAME);
		byte[] buf = new byte[1024];
		try {
			//          String realPath = context.getRealPath("/resources/" + downloadFile);
			String realPath = arquivo.getAbsolutePath();
			File file = new File(realPath);
			long length = file.length();
			try(BufferedInputStream in = new BufferedInputStream(new FileInputStream(file))){
				ServletOutputStream out = getCurrentResponse().getOutputStream();
				getCurrentResponse().setContentLength((int) length);
				while ((in != null) && ((length = in.read(buf)) != -1)) {
					out.write(buf, 0, (int) length);
				}
				out.close();
			}
		} catch (Exception exc) {
			exc.printStackTrace();
		}
		/*
		try(InputStream is = new FileInputStream(arquivo)){
			OutputStream out = getCurrentResponse().getOutputStream();
        	int c = 0;
        	byte[] buf = new byte[819200];
        	while((c = is.read(buf, 0, buf.length)) > 0){
        		out.write(buf, 0, c);
        		out.flush();
				System.out.println("Escrevendo o arquivo Zip. ");
        	}
        }
		 */

		//		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=" + FILE_NAME);

		getFacesContext().responseComplete();
	}



	public String getIds() {
		return ids;
	}

	public void setIds(String ids) {
		this.ids = ids;
	}

	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploadedFile) {
		this.uploadedFile = uploadedFile;
	}

	public List<ArquivoDto> getAnexos() {
		return anexos;
	}

	public void setAnexos(List<ArquivoDto> anexos) {
		this.anexos = anexos;
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}

	public SucupiraTempFile getArquivo() {
		return arquivo;
	}

	public void setArquivo(SucupiraTempFile arquivo) {
		this.arquivo = arquivo;
	}

	public Future<SucupiraTempFile> getResult() {
		return result;
	}

	public void setResult(Future<SucupiraTempFile> result) {
		this.result = result;
	}

}
