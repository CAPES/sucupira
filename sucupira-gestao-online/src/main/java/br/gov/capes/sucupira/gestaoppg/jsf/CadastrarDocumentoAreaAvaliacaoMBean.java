
package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;
import org.cadastrodocumentos.modelo.Documento;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.componente.interfaces.ComponenteFileUploadListener;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto;
import br.gov.capes.sucupira.gestaoppg.dominio.DocumentoCoordenadorAreaAvaliacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class CadastrarDocumentoAreaAvaliacaoMBean extends SucupiraMBean<Documento> implements ComponenteFileUploadListener {
	
	
	private UploadedFile uploadedFile;
	
	private List<br.gov.capes.sucupira.gestaoppg.dominio.ArquivoDto> anexos;
	
	private String ids;
	
	private boolean checkPeriodo, checkAno, checkAssunto,checkPeriodoDocumento,checkPalavraChave;

	private Integer anoDocumento;

	private String assuntoDocumento,palavraChave;

	private Date dataInicio,dataFim;

	private long idAreaAvaliacaoConsulta;

	private Integer anoDocumentoConsulta;

	private Date dataInicioConsulta, dataFimConsulta;

	private String assuntoDocumentoConsulta, palavraChaveConsulta;
	
	private DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao;
	
	private List<DocumentoCoordenadorAreaAvaliacao> listaDocumentos;
	
	@EJB
	private ProcessadorInserirArquivosAreaAvaliacao processador;
	
	private boolean possuiAlteracaoListaDocumentos;
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final static String FORM_CADASTRO_DOCUMENTO_AREA_AVALIACAO = "/portais/coord_area/documentoAreaAvaliacao/formCadastroDocumentoAreaAvaliacao.xhtml";
	private final static String LIST_DOCUMENTO_AREA_AVALIACAO = "/portais/coord_area/documentoAreaAvaliacao/listaDocumentosAreaAvaliacao.xhtml";
	private final static String MENU_PRINCIPAL_COORDENADOR = "/portais/coord_area/index.xhtml";
	
	public CadastrarDocumentoAreaAvaliacaoMBean() {
		anexos = new ArrayList<>();
		documentoCoordenadorAreaAvaliacao = new DocumentoCoordenadorAreaAvaliacao();
		listaDocumentos = new ArrayList<DocumentoCoordenadorAreaAvaliacao>();
	}
	
	
	
	public String iniciarCadastroDocumentoAreaAvaliacao() {
		documentoCoordenadorAreaAvaliacao = new DocumentoCoordenadorAreaAvaliacao();
		anexos = new ArrayList<>();
		possuiAlteracaoListaDocumentos = false;
		
		return redirect(FORM_CADASTRO_DOCUMENTO_AREA_AVALIACAO);
	}

	public String listarDocumentosAreaAvaliacao(boolean limpaFormulario) {
		documentoCoordenadorAreaAvaliacao = new DocumentoCoordenadorAreaAvaliacao();
		listaDocumentos = new ArrayList<DocumentoCoordenadorAreaAvaliacao>();
		if(limpaFormulario)
			resetDadosListagem();
		if (!validaConsulta()) return null;
		carregarDadosListagem();


		return redirect(LIST_DOCUMENTO_AREA_AVALIACAO);
	}


	public void carregarDadosListagem(){
		anoDocumentoConsulta = null;
		dataInicioConsulta = null;
		dataFimConsulta = null;
		assuntoDocumentoConsulta = "";
		palavraChaveConsulta = "";

		idAreaAvaliacaoConsulta = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId();

		setVariavelConsulta();
		listaDocumentos = processador.listaDocumentosCoordenadorAreaAvaliacao(
				idAreaAvaliacaoConsulta,
				anoDocumentoConsulta,
				assuntoDocumentoConsulta,
				palavraChaveConsulta,
				dataInicioConsulta,
				dataFimConsulta,
				getPaginacao()
		);


		if (listaDocumentos.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
	}

	public void setVariavelConsulta() {

		if(checkAno) {
			anoDocumentoConsulta = anoDocumento;

		}
		if(checkAssunto) {
			assuntoDocumentoConsulta = assuntoDocumento;

		}
		if(checkPalavraChave) {
			palavraChaveConsulta = palavraChave;
		}

		if (checkPeriodo) {
			if (dataInicio != null) dataInicioConsulta = dataInicio;
			if (dataFim != null) dataFimConsulta = dataFim;
		}

	}

	private boolean validaConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if(checkAno && ValidatorUtil.isEmpty(anoDocumento))
			lista.addErro("Ano documento: campo selecionado deve ser de preenchimento obrigatório");
		
		if(checkAssunto && ValidatorUtil.isEmpty(assuntoDocumento))
			lista.addErro("Assunto documento: campo selecionado deve ser de preenchimento obrigatório");	

		if(checkPalavraChave && ValidatorUtil.isEmpty(palavraChave))
			lista.addErro("Palavra chave: campo selecionado deve ser de preenchimento obrigatório");

		if (checkPeriodo) {
			if (dataInicio == null && dataFim == null)
				lista.addErro("Período: Campo selecionado deve ser de preenchimento obrigatório.");
			else if (dataInicio != null && dataFim != null) {
				ValidatorUtil.validaOrdemTemporalDatas(dataInicio, dataFim, true, "Data Final", lista);
			} else {
				if (dataInicio != null)
					ValidatorUtil.validateCampoDate(dataInicio, "Data Inicial", lista);
				if (dataFim != null)
					ValidatorUtil.validateCampoDate(dataFim, "Data Final", lista);
			}
		}
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}

	public void adicionaAnexo() {
		
		if (uploadedFile == null){
			addMensagemErro("Arquivo obrigatório.");
			return;
		} else if(uploadedFile.getName().contains("exe") || uploadedFile.getName().contains("EXE") ) {
			addMensagemErro("Extensão de arquivo inválido.");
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
			
			possuiAlteracaoListaDocumentos = true;
			
		} catch (IOException e) {
			addMensagemErro("Ocorreu um erro ao anexar o arquivo informado.");
			e.printStackTrace();
		}

		
	}
	
	public boolean possuiArquivoDuplicado() throws ServicoDocumentosException {
		List<DocumentoCoordenadorAreaAvaliacao>  lista = processador.listaDocumentosCoordenadorAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId(), 0,"","", null, null, getPaginacao());

		for (DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao : lista) {
			Arquivo arquivo = processador.recuperarInfoArquivo(documentoCoordenadorAreaAvaliacao.getIdDocumento());
			for (ArquivoDto novoAnexo : anexos) {
				boolean isDuplicado =  (novoAnexo.getArquivo().getId() == 0 || !Objects.equals(novoAnexo.getArquivo().getId(), arquivo.getId())) && arquivo.getNome().equals(novoAnexo.getArquivo().getNome());
				if (isDuplicado) {
					anexos.remove(novoAnexo);
					return true;
				}
			}
		}
		return false;
		
	}
	
	
	public boolean validateCadastroDocumentoAreaAvaliacao() throws ServicoDocumentosException {
		
		ListaMensagemNegocio lista = new ListaMensagemNegocio();
		
		if (anexos == null || anexos.isEmpty()){
			lista.addErro("É necessário indicar um arquivo a ser anexado.");
		}

		if (anexos.size() > 1) {
			lista.addErro("Não é possivel anexar mais de um arquivo.");
		}
		
		if(documentoCoordenadorAreaAvaliacao.getAnoDocumento() == 0) {
			lista.addErro("Ano documento: campo deve ser de preenchimento obrigatório.");
			
		}
		if(documentoCoordenadorAreaAvaliacao.getDsAssuntoDocumento().isEmpty()) {
			lista.addErro("Assunto documento: campo deve ser de preenchimento obrigatório.");
		}
		if(documentoCoordenadorAreaAvaliacao.getDsPalavrachave().isEmpty()) {
			lista.addErro("Palavra chave: campo deve ser de preenchimento obrigatório.");
		}

		addMensagemErro(lista);
		
		return lista.isEmpty();
	}

	public String cadastrarDocumentos() throws DAOException, ServicoDocumentosException, NegocioException {

		if(!validateCadastroDocumentoAreaAvaliacao())
			return null;
		
		if(possuiAlteracaoListaDocumentos) {
			if(this.possuiArquivoDuplicado()) {
				addMensagemErro("Este arquivo já foi anexado anteriormente");
				return "";
			}
			long idAreaAvaliacao = 0;

			if (getUsuarioLogado().coordenadorArea() && getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao() != null) {
				idAreaAvaliacao = getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao().getId();
			}
			ids = processador.cadastrarDocumentos(anexos, idAreaAvaliacao);

		}

		String msgSucesso =  documentoCoordenadorAreaAvaliacao.getId() > 0 ? "Documento(s) alterado(s) com sucesso!" : "Documento(s) cadastrado(s) com sucesso!"; 
		
		this.cadastrarDocumentoCoordenadorAreaAvaliacao(ids,documentoCoordenadorAreaAvaliacao);
		
		addMensagemInformacao(msgSucesso);
				
		return listarDocumentosAreaAvaliacao(true);
		
	}
	
	public void cadastrarDocumentoCoordenadorAreaAvaliacao(String ids,DocumentoCoordenadorAreaAvaliacao documentoAreaAvaliacao) throws DAOException, NegocioException, ServicoDocumentosException {
		
		if(documentoAreaAvaliacao.getId() > 0) {
			for (ArquivoDto documento : anexos) {
				documentoAreaAvaliacao.setIdDocumento(documento.getArquivo().getId());
				documentoAreaAvaliacao.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
				processador.atualizarDocumentoAreaAvaliacao(documentoAreaAvaliacao);
				
			}

			
		}
		else {
			for (ArquivoDto documento : anexos) {
				documentoAreaAvaliacao.setIdDocumento(documento.getArquivo().getId());
				documentoAreaAvaliacao.setAreaAvaliacao(getUsuarioLogado().getCoordenadorArea().getAreaAvaliacao());
				processador.salvarDocumentoAreaAvaliacao(documentoAreaAvaliacao);
				
			}
		}
		
	}
	
	public void removeAnexo(EntidadeArquivo a) {
		
		possuiAlteracaoListaDocumentos = true;
		if (a.getArquivo().getId() != 0) {
			anexos.remove(a);
			try {
				processador.servicoExcluirArquivo(a.getId());
				
			} catch (Exception e) {
				// TODO: handle exception
			}
			
			
			return;
		}
		
		for (int i = 0; i < anexos.size(); i++) {
			if(anexos.get(i).getArquivo().getNome().equalsIgnoreCase(a.getArquivo().getNome())){
				anexos.remove(i);
				break;
			}
		}
		
	}
	
	public void visualizarDocumentoCoordenadorAreaAvaliacao() throws ServicoDocumentosException {
		long idDocumento = getParameterLong("id_documento");
		documentoCoordenadorAreaAvaliacao = getGenericDao().findByExactField(DocumentoCoordenadorAreaAvaliacao.class, "id", idDocumento);
		 Map<String, Object> arquivo = processador.recuperarDocumentoCoordenadorAreaAvaliacao(documentoCoordenadorAreaAvaliacao.getIdDocumento());
		 if(arquivo.containsKey("nome")) {
			 Object nomeArquivo = (String)arquivo.get("nome");
				documentoCoordenadorAreaAvaliacao.setNomeDocumento(String.valueOf(nomeArquivo));
		 }
		 
		
		
	}
	
	public String preAlterarDocumentoCoordenadorAreaAvaliacao() throws Exception {
		long idDocumento = getParameterLong("id_documento");
		documentoCoordenadorAreaAvaliacao = getGenericDao().findByExactField(DocumentoCoordenadorAreaAvaliacao.class, "id", idDocumento);
		 Map<String, Object> arquivo = processador.recuperarDocumentoCoordenadorAreaAvaliacao(documentoCoordenadorAreaAvaliacao.getIdDocumento());
		 anexos = new ArrayList<ArquivoDto>();
		 if(arquivo != null && arquivo.containsKey("nome")) {
			 Object nomeArquivo = (String)arquivo.get("nome");
			 
				documentoCoordenadorAreaAvaliacao.setNomeDocumento(String.valueOf(nomeArquivo));
				
				ArquivoDto anexo = new ArquivoDto();
				anexo.setIdTipoDoc(TipoDocumento.OUTRO_DOCUMENTO);
				anexo.setArquivo(processador.getArquivo(documentoCoordenadorAreaAvaliacao.getIdDocumento()));
				anexo.setIdPessoa(getUsuarioLogado().getId());
				anexo.setNomePessoa(getUsuarioLogado().getNome());
				anexos.add(anexo);
		 }
		possuiAlteracaoListaDocumentos = false;
		
		return redirect(FORM_CADASTRO_DOCUMENTO_AREA_AVALIACAO);
	}
	
	/**
	 * Responsável por cancelar uma operação de homologação
	 */
	public String cancelar(){
		resetDadosListagem();
		finalizarOperacao();

		return redirect(MENU_PRINCIPAL_COORDENADOR);//listarDocumentosAreaAvaliacao();
	}
	
	/**
	 * Responsável por cancelar uma operação de homologação
	 */
	/*public String cancelarListagem(){
		resetDadosListagem();
		finalizarOperacao();
		
		
		return redirect(MENU_PRINCIPAL_COORDENADOR);
	}
*/
	public String excluirDocumentoCoordenadorAreaAvaliacao() throws DAOException {
		long idDocumento = getParameterLong("id_documento");
		documentoCoordenadorAreaAvaliacao = getGenericDao().findByExactField(DocumentoCoordenadorAreaAvaliacao.class, "id", idDocumento);
		processador.remove(documentoCoordenadorAreaAvaliacao);
		
		addMensagemInformacao("Documento excluído com sucesso!");
		
		return listarDocumentosAreaAvaliacao(true);

	}
	
	
	public void resetDadosListagem(){
		checkAno = false;
		checkAssunto = false;
		checkPalavraChave = false;
		checkPeriodo = false;
		anoDocumento = null;
		assuntoDocumento = "";
		palavraChave = "";
		dataInicio = null;
		dataFim = null;
		
		
	}
	
	public List<ArquivoDto> getAnexos() {
		return anexos;
	}

	public void setAnexos(List<ArquivoDto> anexos) {
		this.anexos = anexos;
	}
	
	
	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}

	public void setUploadedFile(UploadedFile uploadedFile) {
		this.uploadedFile = uploadedFile;
	}
	
	public DocumentoCoordenadorAreaAvaliacao getDocumentoCoordenadorAreaAvaliacao() {
		return documentoCoordenadorAreaAvaliacao;
	}



	public void setDocumentoCoordenadorAreaAvaliacao(DocumentoCoordenadorAreaAvaliacao documentoCoordenadorAreaAvaliacao) {
		this.documentoCoordenadorAreaAvaliacao = documentoCoordenadorAreaAvaliacao;
	}



	public String getIds() {
		return ids;
	}



	public void setIds(String ids) {
		this.ids = ids;
	}



	public ProcessadorInserirArquivosAreaAvaliacao getProcessador() {
		return processador;
	}



	public void setProcessador(ProcessadorInserirArquivosAreaAvaliacao processador) {
		this.processador = processador;
	}



	public List<DocumentoCoordenadorAreaAvaliacao> getListaDocumentos() {
		return listaDocumentos;
	}



	public void setListaDocumentos(List<DocumentoCoordenadorAreaAvaliacao> listaDocumentos) {
		this.listaDocumentos = listaDocumentos;
	}


	public String getAssuntoDocumento() {
		return assuntoDocumento;
	}

	public void setAssuntoDocumento(String assuntoDocumento) {
		this.assuntoDocumento = assuntoDocumento;
	}



	public Date getDataInicio() {
		return dataInicio;
	}



	public void setDataInicio(Date dataInicio) {
		this.dataInicio = dataInicio;
	}



	public Date getDataFim() {
		return dataFim;
	}



	public void setDataFim(Date dataFim) {
		this.dataFim = dataFim;
	}

	public Integer getAnoDocumento() {
		return anoDocumento;
	}

	public void setAnoDocumento(Integer anoDocumento) {
		this.anoDocumento = anoDocumento;
	}

	public Integer getAnoDocumentoConsulta() {
		return anoDocumentoConsulta;
	}

	public void setAnoDocumentoConsulta(Integer anoDocumentoConsulta) {
		this.anoDocumentoConsulta = anoDocumentoConsulta;
	}

	public String getAssuntoDocumentoConsulta() {
		return assuntoDocumentoConsulta;
	}



	public void setAssuntoDocumentoConsulta(String assuntoDocumentoConsulta) {
		this.assuntoDocumentoConsulta = assuntoDocumentoConsulta;
	}



	public String getPalavraChaveConsulta() {
		return palavraChaveConsulta;
	}



	public void setPalavraChaveConsulta(String palavraChaveConsulta) {
		this.palavraChaveConsulta = palavraChaveConsulta;
	}

	public Date getDataInicioConsulta() {
		return dataInicioConsulta;
	}


	public void setDataInicioConsulta(Date dataInicioConsulta) {
		this.dataInicioConsulta = dataInicioConsulta;
	}


	public Date getDataFimConsulta() {
		return dataFimConsulta;
	}


	public void setDataFimConsulta(Date dataFimConsulta) {
		this.dataFimConsulta = dataFimConsulta;
	}


	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}


	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}



	public boolean isCheckAno() {
		return checkAno;
	}



	public void setCheckAno(boolean checkAno) {
		this.checkAno = checkAno;
	}



	public boolean isCheckAssunto() {
		return checkAssunto;
	}



	public void setCheckAssunto(boolean checkAssunto) {
		this.checkAssunto = checkAssunto;
	}



	public boolean isCheckPeriodoDocumento() {
		return checkPeriodoDocumento;
	}



	public void setCheckPeriodoDocumento(boolean checkPeriodoDocumento) {
		this.checkPeriodoDocumento = checkPeriodoDocumento;
	}



	public boolean isCheckPalavraChave() {
		return checkPalavraChave;
	}



	public void setCheckPalavraChave(boolean checkPalavraChave) {
		this.checkPalavraChave = checkPalavraChave;
	}



	public String getPalavraChave() {
		return palavraChave;
	}



	public void setPalavraChave(String palavraChave) {
		this.palavraChave = palavraChave;
	}
	
	public boolean isPossuiAlteracaoListaDocumentos() {
		return possuiAlteracaoListaDocumentos;
	}



	public void setPossuiAlteracaoListaDocumentos(boolean possuiAlteracaoListaDocumentos) {
		this.possuiAlteracaoListaDocumentos = possuiAlteracaoListaDocumentos;
	}
	
	
}
