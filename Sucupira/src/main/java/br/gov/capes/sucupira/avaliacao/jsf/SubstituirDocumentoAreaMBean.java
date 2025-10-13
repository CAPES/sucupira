package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dao.ContextoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorManutencaoDocumentoAvaliacaoArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@ConversationScoped
public class SubstituirDocumentoAreaMBean extends SucupiraMBean<DocumentoAvaliacaoArea> {
	
	private static final long serialVersionUID = 1L;
	
	private final static String LISTAGEM = "/avaliacao_programas/subsituicaoDocumentoArea/listagemSubstituicaoDocumentoArea";
	private final static String FORM = "/avaliacao_programas/subsituicaoDocumentoArea/formSubstituicaoDocumentoArea";
	
	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = 10485760;
	
	@EJB
	private ProcessadorManutencaoDocumentoAvaliacaoArea processador;
	
	@Inject
	private PeriodoAvaliacaoDao periodoAvaliacaoDao;
	
	@Inject
	private DocumentoAvaliacaoAreaDao documentoAreaDao;
	
	@Inject
	private ContextoAvaliacaoDao clientelaDao;
	
	private List<DocumentoAvaliacaoArea> documentos;
	private DocumentoAvaliacaoArea documento;
	
	private AreaAvaliacao areaAvaliacao;
	private PeriodoAvaliacao periodoAvaliacao;
	private SubtipoEtapa fase;
	
	private boolean clientelaAtiva;
	
	private UploadedFile anexo;
	private Arquivo arquivo;
	
	private void reset() {
		iniciarConversacao();
		
		documentos = new ArrayList<>();

		setAreaAvaliacao(getGenericDao().findByPrimaryKey(AreaAvaliacao.class, getUsuarioLogado().getCoordenadorArea().getAreas().get(0).getId()));
		setFase(getGenericDao().findByPrimaryKey(SubtipoEtapa.class, SubtipoEtapa.ANALISE));
		setPeriodoAvaliacao(periodoAvaliacaoDao.findUltimoPeriodoAvaliacaoProgramas());
		
		clientelaAtiva = clientelaDao.isExisteClientelaAtivaPorAreaPeriodo(getAreaAvaliacao().getId(), getPeriodoAvaliacao().getId());
	}
	
	public String listarDocumentos() throws DAOException {
		reset();
		
		return consultar();
	}
	
	public String consultar() throws DAOException {
		
		if(!validaConsulta())
			return null;
			
		documentos = documentoAreaDao.findByPeriodoEtapaAreaAvaliacao(getPeriodoAvaliacao().getId(), 0l, 0l, getAreaAvaliacao().getId());
		
		if(ValidatorUtil.isNotEmpty(documentos)) {
			documentos.addAll(documentoAreaDao.findHistoricoByIdDocumentoAvaliacaoArea(documentos.get(0).getId()));
		} else 
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return redirect(LISTAGEM);
	}

	private boolean validaConsulta() {
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.isEmpty(areaAvaliacao))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Área de Avaliação");
		
		if(ValidatorUtil.isEmpty(periodoAvaliacao))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Período de Avaliação");
		
		if(ValidatorUtil.isEmpty(fase))
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Fase");
		
		if(!lista.isEmpty()) {
			addMensagens(lista);
		}
		
		return lista.isEmpty();
	}
	
	public String preAlterar(DocumentoAvaliacaoArea doc) {
		documento = CloneUtil.clone(doc);
		arquivo = null;
		
		return redirect(FORM);
	}
	
	public String substituir() throws NegocioException, IOException, DAOException {
		try {
			if (!validaAnexo())
				return null;
			
			Arquivo novoDocumentoAvaliacaoArea = new Arquivo(anexo);
			Arquivo arquivoAtual = documento.getArquivo();
			documento = documentoAreaDao.findByPrimaryKey(DocumentoAvaliacaoArea.class, documento.getId());
			documento.setArquivo(arquivoAtual);
			
			processador.substituirDocumentoRegistrarHistoricoAvaliacaoArea(documento, novoDocumentoAvaliacaoArea);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			arquivo = null;
			return null;
		}
		
		addMensagemInformacao("Documento de Avaliação de Área substituído com sucesso.");
		return consultar();
	}
	
	private boolean validaAnexo() throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo != null){
			if(anexo.getSize() > TAMANHO_MAXIMO_ARQUIVO_BYTE)		
				lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 10MB");
			
			try {
				arquivo = new Arquivo(anexo);
				
				if(!BeanUtil.getBean(ArquivoMBean.class).existeExtensaoArquivo(arquivo))
					lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
			} catch (IOException | ConfiguracaoAmbienteException | ServicoDocumentosException e) {
				throw new NegocioException("Ocorreu um erro ao validar o arquivo inserido.", e);
			}
		} else {
			lista.addErro("É necessário indicar um arquivo a ser anexado");
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	public List<SelectItem> getComboAreaAvaliacao(){
		return toSelectItens(getUsuarioLogado().getCoordenadorArea().getAreas(), "id", "nome");
			
	}
	
	public List<SelectItem> getComboPeriodoAvaliacao(){
		return toSelectItens(Arrays.asList(periodoAvaliacao), "id", "nmPeriodoAvaliacao");
	}
	
	public List<SelectItem> getComboFaseAvaliacao(){
		return toSelectItens(Arrays.asList(fase), "id", "nmSubtipoEtapa");
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public SubtipoEtapa getFase() {
		return fase;
	}

	public void setFase(SubtipoEtapa fase) {
		this.fase = fase;
	}

	public List<DocumentoAvaliacaoArea> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<DocumentoAvaliacaoArea> documentos) {
		this.documentos = documentos;
	}

	public DocumentoAvaliacaoArea getDocumento() {
		return documento;
	}

	public void setDocumento(DocumentoAvaliacaoArea documento) {
		this.documento = documento;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}

	public Arquivo getArquivo() {
		return arquivo;
	}

	public void setArquivo(Arquivo arquivo) {
		this.arquivo = arquivo;
	}

	public boolean isClientelaAtiva() {
		return clientelaAtiva;
	}

	public void setClientelaAtiva(boolean clientelaAtiva) {
		this.clientelaAtiva = clientelaAtiva;
	}

}
