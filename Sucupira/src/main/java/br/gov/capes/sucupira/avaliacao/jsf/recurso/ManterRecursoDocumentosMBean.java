package br.gov.capes.sucupira.avaliacao.jsf.recurso;

import java.io.IOException;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.io.FilenameUtils;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.omnifaces.cdi.ViewScoped;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.RecursoDocumentoDao;
import br.gov.capes.sucupira.avaliacao.dominio.Recurso;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.TipoRecursoDocumento;
import br.gov.capes.sucupira.avaliacao.mensagem.MensagemNegocioRecurso;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.TabButtonMBean;

@Named
@ViewScoped
public class ManterRecursoDocumentosMBean extends SucupiraMBean<Recurso> implements TabButtonMBean, Serializable {

	private static final String FORM = "/gestao_recursos/manutencaoRecurso/documentos";
	
	@EJB
	private RecursoDocumentoDao recursoDocumentoDao;
	
	@Inject
	private ControladorManterRecursoMBean controlador;
	
	private UploadedFile uploader;
	
	private TipoRecursoDocumento tpRecursoDocumento;
	
	private Boolean exibirPortalPublico;
	
	@PostConstruct
	private void init() throws NegocioException{
		setObj(controlador.getObj());
		
		if (ValidatorUtil.isEmpty(obj.getDocumentos()))
			obj.setDocumentos(new ArrayList<RecursoDocumento>());
		
		tpRecursoDocumento = null;
		uploader = null;
	}
	
	public ManterRecursoDocumentosMBean() {
		// TODO Auto-generated constructor stub
	}

	@Override
	public boolean valida() {
		return true;
	}
	
	@Override
	public void carregaObj() {
		controlador.setObj(obj);
	}

	@Override
	public String iniciaAba() {
		return FORM;
	}
	
	/**
	 * Método executado ao adicionar um anexo
	 * 
	 * @return
	 * @throws DAOException
	 * @throws IOException
	 * @throws SQLException
	 * @throws ServicoDocumentosException
	 */
	public String anexarDocumento() throws DAOException, IOException, SQLException, ServicoDocumentosException{
		
		if (!validaAnexo())
			return null;
		
		if (!validaExistenciaDocumento())
			return null;
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(tpRecursoDocumento, "Tipo do Documento", lista);
		ValidatorUtil.validateRequired(exibirPortalPublico, "Documento deve ser exibido no Portal Público?", lista);
		
		if (!lista.isEmpty()) {
			addMensagens(lista);
			return null;
		}
		
		Arquivo arquivo = new Arquivo(uploader);
		arquivo.setTipo(RecursoDocumento.TIPO_DOCUMENTO);
		
		RecursoDocumento doc = new RecursoDocumento();
		doc.setArquivo(arquivo);
		doc.setTipoRecursoDocumento(tpRecursoDocumento.getId());
		doc.setExibirPortalPublico(exibirPortalPublico);
		
		obj.getDocumentos().add(doc);
		
		tpRecursoDocumento = null;
		exibirPortalPublico = null;
		uploader = null;
		
		return null;
	}

	/**
	 * Valida se o documento já foi anexado anteriormente 
	 * @param e 
	 * 
	 * @return
	 */
	private boolean validaExistenciaDocumento() {
		ListaMensagens lista = new ListaMensagens();
		for (RecursoDocumento rd : obj.getDocumentos()){
			if (uploader.getName().equalsIgnoreCase(rd.getArquivo().getNome())
					&& uploader.getSize() == rd.getArquivo().getTamanho()){
				lista.addErro("O arquivo já foi associado anteriormente.");
				break;
			}
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Valida os dados do arquivo anexado
	 * @param e 
	 * 
	 * @return
	 * @throws IOException
	 * @throws DAOException
	 * @throws SQLException
	 * @throws ServicoDocumentosException
	 */
	private boolean validaAnexo() throws IOException, DAOException, SQLException, ServicoDocumentosException{
		ListaMensagens lista = new ListaMensagens();
		
		if(uploader != null){
			if(uploader.getSize() > RecursoDocumento.TAMANHO_MAXIMO_ARQUIVO_BYTE)
				lista.addErro(MensagemNegocioRecurso.MSG011.getMsg());
			
			String extensao = FilenameUtils.getExtension(uploader.getName()).toLowerCase();
			if(!RecursoDocumento.EXTENSOES_COMPATIVEIS.contains(extensao))
				lista.addErro(MensagemNegocioRecurso.MSG010.getMsg());
		} else {
			lista.addErro(MensagemNegocioRecurso.MSG009.getMsg());
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}

	private boolean isMesmoConteudoArquivo(Arquivo a, Arquivo b){
		if (a.getId() > 0 && b.getId() > 0)
			return a.equals(b);
		
		return a.getNome().equalsIgnoreCase(b.getNome())
				&& a.getTamanho() == b.getTamanho()
				&& a.getTipo() == b.getTipo();
	}
	
	/**
	 * Remove um documento anexado
	 * 
	 * @param documento
	 */
	public void removerDocumento(RecursoDocumento documento){
		Iterator<RecursoDocumento> i = obj.getDocumentos().iterator();
		while(i.hasNext()){
			if (isMesmoConteudoArquivo(i.next().getArquivo(), documento.getArquivo())){
				i.remove();
				break;
			}
		}
	}

	public List<SelectItem> getTiposDocumento(){
		return toSelectItens(Arrays.asList(TipoRecursoDocumento.values()));
	}

	public UploadedFile getUploader() {
		return uploader;
	}

	public void setUploader(UploadedFile uploader) {
		this.uploader = uploader;
	}

	public Boolean getExibirPortalPublico() {
		return exibirPortalPublico;
	}

	public void setExibirPortalPublico(Boolean exibirPortalPublico) {
		this.exibirPortalPublico = exibirPortalPublico;
	}

	public TipoRecursoDocumento getTpRecursoDocumento() {
		return tpRecursoDocumento;
	}

	public void setTpRecursoDocumento(TipoRecursoDocumento tpRecursoDocumento) {
		this.tpRecursoDocumento = tpRecursoDocumento;
	}
}