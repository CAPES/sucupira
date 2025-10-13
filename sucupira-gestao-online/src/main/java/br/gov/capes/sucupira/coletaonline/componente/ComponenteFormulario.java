package br.gov.capes.sucupira.coletaonline.componente;

import static br.gov.capes.arq.util.ValidatorUtil.isEmpty;

import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.enterprise.context.ApplicationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.commons.validator.routines.ISBNValidator;
import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import com.github.junrar.Archive;
import com.github.junrar.exception.RarException;
import com.github.junrar.rarfile.FileHeader;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.services.ServicoDocumento;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemFormularioDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.ValorItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.producao.seletores.SeletorDinamico;
import br.gov.capes.sucupira.coletaonline.producao.seletores.dominio.DescritorSeletor;
import br.gov.capes.sucupira.coletaonline.producao.seletores.helper.DescritorSeletorHelper;
import br.gov.capes.sucupira.coletaonline.producao.seletores.validador.DescritorSeletorValidador;
import br.gov.capes.sucupirabase.abstracoes.AbstractSeletor;
import br.gov.capes.sucupirabase.jsf.AbstractSucupiraMBean;

/**
 * Entidade responsável pelo Formulário
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ApplicationScoped
public class ComponenteFormulario extends AbstractSucupiraMBean {
	
	private static final long serialVersionUID = 2661652216994787963L;

	@Inject
	protected ArquivoMBean arquivoMBean;
	
	private List<Arquivo> arquivos; 
	
	private long idArquivoConferido = 0;
	
	/**
	 * Responsável por recuperar o valores de um item no combo
	 * 
	 * @param item
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> getValoresCombo(ItemFormularioProducao item) throws Exception{
		if(item.getTipoDado() != null &&  item.getTipoDado().isCombo()){
			if(item.getListaValor().getTipoDado().getClasse() != null)
				return ((AbstractSeletor)getMBean(Class.forName(item.getListaValor().getTipoDado().getClasse()))).listaItens(null);
			else
				return toSelectItens(getDao(ListaValorItemFormularioDao.class).findAtivosByListaValorItem(item.getListaValor().getId()), "id", "valor");
		}
		
		return null;
	}
	
	/**
	 * Responsável por recuperar o valores de um item no combo
	 * 
	 * @param item
	 * @return
	 * @throws Exception
	 */
	public AbstractSeletor getMetodoAutoComplete(String classe) throws Exception{
		AbstractSeletor seletor = (AbstractSeletor) BeanUtil.getBean(Class.forName(classe));
		return seletor;
	}
	
	/**
	 * Responsável por recuperar o valores de um item no combo
	 * 
	 * @param item
	 * @return
	 * @throws Exception
	 */
	public AbstractSeletor getSeletorAutoComplete(ListaValorItem lista) throws Exception{
		
		if (Class.forName(lista.getClasse()).isInstance(new SeletorDinamico(null))) {
			ListaValorItemFormulario item = lista.getListaValoresItemFormulario().get(0);
			
			DescritorSeletor base = DescritorSeletorHelper.parseStringToDescritor(item.getValor());
			
			DescritorSeletorValidador validador = new DescritorSeletorValidador();
			validador.valida(base);
			
			SeletorDinamico seletor = new SeletorDinamico(base);
			seletor = getInjecaoBean(seletor);
			return seletor;
		}
		
		return getMetodoAutoComplete(lista.getClasse());
	}
	
	/**
	 * Responsável por recuperar o valor do item
	 * 
	 * @param item
	 * @param valor
	 * @return
	 * @throws Exception
	 */
	public String getValorCombo(ItemFormularioProducao item, String valor) throws Exception{
		if(item.getListaValor().getTipoDado().getClasse() != null)
			return ((AbstractSeletor)getMBean(Class.forName(item.getListaValor().getTipoDado().getClasse()))).getValor(valor);
		else
			return getGenericDao().findByPrimaryKey(ListaValorItemFormulario.class, Long.parseLong(valor)).getValor();
	}
	
	/**
	 * Responsável por verificar se as informações obrigatórias de formulário foram 
	 * inseridas
	 * 
	 * @param formulario
	 * @param lista
	 * @return
	 */
	public void validate(FormularioProducao formulario, ListaMensagens lista,long idListaAutocompleteDisable){
		if (lista == null)
			lista = new ListaMensagens();
		
		if (formulario == null){
			lista.addErro("Dados obrigatórios do formulário não foram preenchidos.");
			return;
		}
		
		if (isEmpty(formulario.getItens())){
			lista.addErro("O formulário informado não possui itens preenchidos.");
			return;
		}
		
		for(ItemFormularioProducao i : formulario.getItens()){			
			
			if(i.getTipoDado().isCombo() || i.getTipoDado().isAutocomplete()){
				boolean valorEmpty = isEmpty(i.getValor()) && !isEmpty(i.getIdValor());
				boolean idValorClasseEmpty = !isEmpty(i.getValor()) && isEmpty(i.getIdValor());
				if(valorEmpty || idValorClasseEmpty){
					if(i.isObrigatorio())
						lista.addErro(i.getLabel()+": Campo com informação inconsistente. Por favor, inserir novamente a informação.");
				}
			} else if(i.getTipoDado().isData()) {
				if( ! isEmpty(i.getValorData())) {
					SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy");
					String valor = (out.format(i.getValorData()));
					//Só aceita gravar o texto da data no formato que o sistema utiliza.
					ValidatorUtil.validateFormatoData(valor, i.getLabel(), lista);
					
					ValidatorUtil.validateCampoDate(i.getValorData(), i.getLabel(), lista);	
				}								
			} else if(i.getTipoDado().isString() 
					|| ( i.getTipoDado().isAutocomplete() && i.getListaValor() != null && i.getListaValor().getId() == idListaAutocompleteDisable)) {
				if( ! isEmpty(i.getValor())) {
					ValidatorUtil.validateMaxCaracteres(i.getValor(), (int)i.getQtCaracter(), i.getLabel(), lista);			
				}
			} else if(i.getTipoDado().isInteiro() &&  !isEmpty(i.getValor()) ) {
				ValidatorUtil.validateNumeroInteiro(i.getValor(), i.getLabel(), lista);				
			} else if(i.getTipoDado().isBoolean() && !isEmpty(i.getValor())) {				
				if( ! ValidatorUtil.validateBoolean(i.getValor()) ) {
					lista.addErro(i.getLabel()+": Formato Inválido ");
				}
			}
			
			//Valida o número ISBN
			if(i.getCampoLattes()!=null && i.getCampoLattes().equals("ISBN")){
				if (ValidatorUtil.isNotEmpty(i.getValor())){
					ISBNValidator isbnVal = new ISBNValidator();
					String isbn = i.getValor().replaceAll("-", "");
					
					if(!isbnVal.isValid(isbn))
						lista.addErro(i.getLabel()+": Formato Inválido.");
				}
			}
			
			
			//Valida obrigatoriedades
			if(i.isObrigatorio()){
				if(i.getTipoDado().isCombo() 
						|| (i.getTipoDado().isAutocomplete() && i.getListaValor() != null && i.getListaValor().getId() != idListaAutocompleteDisable)) {					
					ValidatorUtil.validateRequired(i.getIdValor(), i.getLabel(), lista);					
				} else	if(i.getTipoDado().isData()){
					ValidatorUtil.validateRequired(i.getValorData(), i.getLabel(), lista);
				} else if (i.getTipoDado().isUpload()) {
					ValidatorUtil.validateRequired(i.getArquivo(), i.getLabel(), lista);
				}else {
					if(ValidatorUtil.isEmpty(i.getIdItemCondicional())){
						ValidatorUtil.validateRequired(i.getValor(), i.getLabel(), lista);
					}else {
						if(i.getValorItemCondicional().equals(String.valueOf(getValorCondicional(i.getIdItemCondicional(), formulario)))){
							ValidatorUtil.validateRequired(i.getValor(), i.getLabel(), lista);
						}
					}
				}
			}		
		}
	}
	
	private long getValorCondicional(Long idItem, FormularioProducao formulario) {
		long valor=0;
		for (ItemFormularioProducao item : formulario.getItens()) {
			if(item.getId() == idItem.longValue()) {
				valor = item.getIdValor();
				break;
			}
		}
		return valor;
	}

	public List<SelectItem> getSimNao() {
		List<SelectItem> simNao = new ArrayList<SelectItem>();
		
		simNao.add(new SelectItem(String.valueOf(true), "Sim"));
		simNao.add(new SelectItem(String.valueOf(false), "Não"));
		
		return simNao;
	}

	/**
	 * Preenche os valores de lista com os novos valores
	 * @param formulario
	 * @throws Exception 
	 * @throws ClassNotFoundException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void preencherValorListaItem(FormularioProducao formulario) throws ConfiguracaoAmbienteException, ClassNotFoundException, Exception {
		if(!isEmpty(formulario)){
			
			HashMap<Long, List<ListaValorItemFormulario>> mapListaValorItem = getDao(FormularioProducaoDao.class).findListaValorItemFormularioByTipoSubTipoProducao(formulario.getId(), 0, 0);
			
			for(ItemFormularioProducao item : formulario.getItens())
				preencherValorListaItem(item, mapListaValorItem);
			
			for(ItemFormularioProducao item : formulario.getItens())
				preencherValorArquivoItem(item);
		}
	}
	
	/**
	 * Preenche o valor do item baseado no arquivo
	 * 
	 * @param item
	 * @param mapListaValorItem
	 * @throws ConfiguracaoAmbienteException
	 * @throws ClassNotFoundException
	 * @throws Exception
	 */
	public void preencherValorArquivoItem(ItemFormularioProducao item) throws ConfiguracaoAmbienteException, ClassNotFoundException, Exception {
		if(item.getTipoDado().isUpload()){
			if(item.getValor() != null && !item.getValor().isEmpty()){
				try {
					item.setArquivo(arquivoMBean.getArquivo(new Long(item.getValor())));
				} catch (NumberFormatException e) {  }
			}
		}
	}
	
	/**
	 * Preenche o valor do item baseado nas opções do combo ou autocomplete
	 * @param item
	 * @param mapListaValorItem
	 * @throws ConfiguracaoAmbienteException
	 * @throws ClassNotFoundException
	 * @throws Exception
	 */
	public void preencherValorListaItem(ItemFormularioProducao item, HashMap<Long, List<ListaValorItemFormulario>> mapListaValorItem) throws ConfiguracaoAmbienteException, ClassNotFoundException, Exception {
		if(item.getTipoDado().isCombo() || item.getTipoDado().isAutocomplete()){
			boolean match = false;
			
			if(item.getIdValor() > 0){
				
				if(item.getTipoDado().isCombo()){
					//Preenche o valor com o novo valor de item
					for(ListaValorItemFormulario valorItem : mapListaValorItem.get(item.getListaValor().getId())){
						match = valorItem.getId() == item.getIdValor();
						if(match){
							item.setValor(valorItem.getValor());
							break;
						}
					}
				
				}else if(item.getTipoDado().isAutocomplete()){
					String valorAutocomplete = "";
					if(!isEmpty(item.getListaValor()) && !isEmpty(item.getListaValor().getClasse())) {
						valorAutocomplete = getSeletorAutoComplete(item.getListaValor()).getValor(String.valueOf(item.getIdValor()));
					}
					
					if(!isEmpty(valorAutocomplete)){
						item.setValor(valorAutocomplete);
						match = true;
					}
				}
			}
			
			if(!match)
				item.setValor("");
		}
	}
	
	/**
	 * Retorna o valor/default contido no valorItem
	 */
	public String getValorOrDefault(ValorItemFormularioProducao valorItemProducao){
		String retorno = getValor(valorItemProducao);
		if(isEmpty(retorno))
			retorno = "-";
		return retorno;
	}
	
	/**
	 * Retorna o valor contido no valorItem
	 */
	public String getValor(ValorItemFormularioProducao valorItemProducao){
		String retorno = "";
		
		if(valorItemProducao != null && ValidatorUtil.isNotEmpty(valorItemProducao.getValor())){
			if(valorItemProducao.getItem().getTipoDado().isAutocomplete())
				retorno = getValorAutoComplete(valorItemProducao);
			else if(valorItemProducao.getItem().getTipoDado().isBoolean())
				retorno = Boolean.valueOf(valorItemProducao.getValor()) ? "Sim" : "Não";
			else
				retorno = valorItemProducao.getValor();
		}
		
		return retorno;
	}
	
	public String recuperarNomeArquivo(ValorItemFormularioProducao valorItemProducao) {
		try {
			return arquivoMBean.getArquivo(new Long(valorItemProducao.getValor())).getNome();
		} catch (NumberFormatException e) {
			e.printStackTrace();
			return "";
		} catch (ServicoDocumentosException e) {
			e.printStackTrace();
			return "";
		}
	}
	
	public boolean isArquivoXlsXlsxCsv(ValorItemFormularioProducao valorItemProducao) {
		
		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(valorItemProducao.getValor()));
			String nome = (String) info.get("nome");
			return nome.endsWith(".xls") || 
					nome.endsWith(".XLS") || 
					nome.endsWith(".xlsx") ||
					nome.endsWith(".XLSX") || 
					nome.endsWith(".CSV") || 
					nome.endsWith(".csv");
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public boolean isArquivoPdfDocDocx(ValorItemFormularioProducao valorItemProducao) {
		
		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(valorItemProducao.getValor()));
			String nome = (String) info.get("nome");
			return nome.endsWith(".pdf") || nome.endsWith(".PDF") || 
				   nome.endsWith(".doc") || nome.endsWith(".DOC") ||
				   nome.endsWith(".docx") || nome.endsWith(".DOCX");
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public boolean isArquivoHtml(ValorItemFormularioProducao valorItemProducao) {
		
		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(valorItemProducao.getValor()));
			String nome = (String) info.get("nome");
			return nome.endsWith(".html") ||
					nome.endsWith(".HTML");
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public boolean isArquivoMp4Webm(ValorItemFormularioProducao valorItemProducao) {
		
		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(valorItemProducao.getValor()));
			String nome = (String) info.get("nome");
			return nome.endsWith(".mp4") ||
					nome.endsWith(".MP4") ||
					nome.endsWith(".WEBM") ||
					nome.endsWith(".webm");
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		return false;
	}

	
	public boolean isArquivoImagem(ValorItemFormularioProducao valorItemProducao) {
		
		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(valorItemProducao.getValor()));
			String nome = (String) info.get("nome");
			return nome.endsWith(".jpg") || nome.endsWith(".JPG") || 
				   nome.endsWith(".jpeg")|| nome.endsWith(".JPEG")||
				   nome.endsWith(".png") || nome.endsWith(".PNG") ||
				   nome.endsWith(".GIF") || nome.endsWith(".gif");
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public boolean isArquivoPptOrPptx(ValorItemFormularioProducao valorItemProducao) {
		
		try {
			Map<String, Object> info = arquivoMBean.recuperaInformacoesArquivo(new Long(valorItemProducao.getValor()));
			String nome = (String) info.get("nome");
			return nome.endsWith(".ppt") || nome.endsWith(".PPT") || 
				   nome.endsWith(".pptx")|| nome.endsWith(".PPTX");
			
		} catch (NumberFormatException | ServicoDocumentosException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	public boolean isArquivoZip(ValorItemFormularioProducao item) throws NumberFormatException, ConfiguracaoAmbienteException, ServicoDocumentosException {
		
		if(idArquivoConferido == item.getId() &&  ValidatorUtil.isNotEmpty(arquivos))
			return true;
		
		if(item.getValor() != null) {
			try {
				Map<String, Object> info =  arquivoMBean.recuperaInformacoesArquivo(new Long(item.getValorLong()));
				String nome = (String) info.get("nome");
				
				if(nome.endsWith(".zip")) {
					getArquivosFromZip(item);
					idArquivoConferido = item.getId();
					return true;
				}
				
				if(nome.endsWith(".rar")) {
					getArquivosFromRar(item);
					idArquivoConferido = item.getId();
					return true;
				}
				
			}catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		return false;
	}

	/**
	 * Método que retorna o valor caso o tipo de dado do item seja autocomplte
	 */
	public String getValorAutoComplete(ValorItemFormularioProducao valorItemProducao){
		try{
			return getSeletorAutoComplete(valorItemProducao.getItem().getListaValor()).getValor(valorItemProducao.getIdValorClasse()+"");
		}catch(Exception e){
			e.printStackTrace();
			return valorItemProducao.getValor();
		}
	}
	
	public String adicionarAnexo(ItemFormularioProducao item, UploadedFile anexo) throws Exception {
		if(!arquivoMBean.validateDocumento(anexo))
			return null;
		
		item.setArquivo(new Arquivo(anexo));
		addMensagemInformacao("Documento anexado com sucesso.");
		
		return null;
	}
	
	public void removerAnexo(ItemFormularioProducao item) {
		item.setArquivo(null);
		item.setValor(null);
	}
	
	public boolean isExibirLinkArquivoZip(String nome) {
		
		try {
			return nome.endsWith(".ppt") || nome.endsWith(".PPT") || 
				   nome.endsWith(".pptx")|| nome.endsWith(".PPTX")||
				   nome.endsWith(".jpg") || nome.endsWith(".JPG") || 
				   nome.endsWith(".jpeg")|| nome.endsWith(".JPEG")||
				   nome.endsWith(".png") || nome.endsWith(".PNG") ||
				   nome.endsWith(".GIF") || nome.endsWith(".gif") ||
				   nome.endsWith(".mp4") || nome.endsWith(".MP4") ||
				   nome.endsWith(".WEBM")|| nome.endsWith(".webm")|| 
				   nome.endsWith(".html")|| nome.endsWith(".HTML")|| 
				   nome.endsWith(".xls") || nome.endsWith(".XLS") || 
				   nome.endsWith(".xlsx")|| nome.endsWith(".XLSX")|| 
				   nome.endsWith(".CSV") || nome.endsWith(".csv") || 
				   nome.endsWith(".pdf") || nome.endsWith(".PDF") ||
				   nome.endsWith(".DOC") || nome.endsWith(".doc") ||
				   nome.endsWith(".docx")|| nome.endsWith(".DOCX");
				   
		} catch (NumberFormatException e) {
			e.printStackTrace();
		}
		
		return false;
	}
	
	
	
	public List<Arquivo> getArquivosFromZip(ValorItemFormularioProducao valorItemProducao) {
		
		try {
			
			InputStream is = BeanUtil.getBean(ServicoDocumento.class).recuperarArquivo(new Long(valorItemProducao.getValor()));
            
		    ZipInputStream zipIn = new ZipInputStream(is);
		  
		    ZipEntry entry = zipIn.getNextEntry();
		    
		    arquivos = new ArrayList<>();
		              
		    while (entry !=  null){
		        if(!entry.isDirectory()) {
			    	Arquivo a = new Arquivo(valorItemProducao.getValorLong());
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
	
	private void getArquivosFromRar(ValorItemFormularioProducao item) {
		
		try {
			InputStream is = BeanUtil.getBean(ServicoDocumento.class).recuperarArquivo(new Long(item.getValorLong()));
			
			arquivos = new ArrayList<>();
			
			Archive archive = new Archive(is);
			
			List<FileHeader> header = archive.getFileHeaders();
			
			for(FileHeader f : header) {
				Arquivo a = new Arquivo(item.getValorLong());
		        a.setNome(f.getFileNameString());
		        arquivos.add(a);
			}
			
		} catch (ServicoDocumentosException | RarException | IOException e) {
			e.printStackTrace();
		}
		
		
	}

	public List<Arquivo> getArquivos() {
		return arquivos;
	}

	public void setArquivos(List<Arquivo> arquivos) {
		this.arquivos = arquivos;
	}

}
