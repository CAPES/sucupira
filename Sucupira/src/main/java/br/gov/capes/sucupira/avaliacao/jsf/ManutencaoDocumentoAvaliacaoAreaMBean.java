package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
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
import br.gov.capes.sucupira.avaliacao.dao.DocumentoAvaliacaoAreaDao;
import br.gov.capes.sucupira.avaliacao.dao.EtapaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.PeriodoAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.DocumentoAvaliacaoArea;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.PeriodoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoEtapa;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorManutencaoDocumentoAvaliacaoArea;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class ManutencaoDocumentoAvaliacaoAreaMBean extends SucupiraMBean<DocumentoAvaliacaoArea> {
	
	public static final String TRANSACAO = "avaliacaoPrograma_substituicaoDocumentoArea_gerenciar";
	
	public static final String LISTAGEM = "/avaliacao_programas/documentoArea/listagemAlteracaoDocumentoAvaliacaoArea";
	public static final String FORM = "/avaliacao_programas/documentoArea/formAlteracaoDocumentoAvaliacaoArea";
	
	public static final long TAMANHO_MAXIMO_ARQUIVO_BYTE = 10485760;
	
	/** Responsável por realizar as operações de regra de negócio referentes ao preenchimento
	 * de ficha */
	@EJB
	private ProcessadorManutencaoDocumentoAvaliacaoArea processador;
	
	private TipoEtapa tipoEtapa;
	private SubtipoEtapa subtipoEtapa;
	
	private boolean checkArea;
	private PeriodoAvaliacao periodoAvaliacao;
	private EtapaAvaliacao etapaAvaliacao;
	private AreaAvaliacao areaAvaliacao;
	
	private List<DocumentoAvaliacaoArea> documentosAvaliacaoArea;
	private DocumentoAvaliacaoArea documentoAvaliacaoArea;
	
	private UploadedFile anexo;
	private Arquivo arquivo;
	
	public void reset() {
		tipoEtapa = new TipoEtapa();
		subtipoEtapa = new SubtipoEtapa();
		
		checkArea = false;
		periodoAvaliacao = new PeriodoAvaliacao();
		etapaAvaliacao = new EtapaAvaliacao();
		areaAvaliacao = new AreaAvaliacao();
		
		documentosAvaliacaoArea = new ArrayList<DocumentoAvaliacaoArea>();
		documentoAvaliacaoArea = new DocumentoAvaliacaoArea();
		
		anexo = null;
		arquivo = null;
	}

	public String iniciarAvaliacao() {
		checkTransacao(TRANSACAO);
		
		reset();
		
		tipoEtapa = new TipoEtapa(TipoEtapa.AVALIACAO);
		subtipoEtapa = new SubtipoEtapa(SubtipoEtapa.ANALISE);
		
		return redirect(LISTAGEM);
	}
	
	public String iniciarReconsideracao() {
		checkTransacao(TRANSACAO);
		
		reset();
		
		tipoEtapa.setId(TipoEtapa.RECONSIDERACAO);
		subtipoEtapa.setId(SubtipoEtapa.RECONSIDERACAO);
		
		return redirect(LISTAGEM);
	}
	
	public String consultar() throws DAOException, ConfiguracaoAmbienteException {
		if (!validate())
			return null;
		
		documentosAvaliacaoArea = getDao(DocumentoAvaliacaoAreaDao.class).findByPeriodoEtapaAreaAvaliacao(periodoAvaliacao.getId(), etapaAvaliacao.getId(), tipoEtapa.getId(), checkArea ? areaAvaliacao.getId() : 0l);
		
		if (documentosAvaliacaoArea.isEmpty()) {
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
			return null;
		}
		
		return redirect(LISTAGEM);
	}
	
	public boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(periodoAvaliacao.getId(), "Período de Avaliação", lista);
		ValidatorUtil.validateRequiredFiltroBusca(etapaAvaliacao.getId(), "Etapa de Avaliação", lista);
		
		if (checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao.getId(), "Área de Avaliação", lista);
		
		addMensagens(lista);
		if (lista.isEmpty())
			return true;
		return false;
	}
	
	public String iniciarSubstituicao(DocumentoAvaliacaoArea doc) {
		etapaAvaliacao = getGenericDao().findByPrimaryKey(EtapaAvaliacao.class, etapaAvaliacao.getId());
		documentoAvaliacaoArea = CloneUtil.clone(doc);
		documentoAvaliacaoArea.setAreaAvaliacao(getGenericDao().findByPrimaryKey(AreaAvaliacao.class, documentoAvaliacaoArea.getAreaAvaliacao().getId()));
		documentoAvaliacaoArea.setPeriodo(getGenericDao().findByPrimaryKey(PeriodoAvaliacao.class, periodoAvaliacao.getId()));
		documentoAvaliacaoArea.setTipoEtapa(tipoEtapa);
		
		return redirect(FORM);
	}
	
	public String substituir() throws NegocioException, IOException, DAOException {
		try {
			if (!validaAnexo())
				return null;
			
			Arquivo novoDocumentoAvaliacaoArea = new Arquivo(anexo);
			processador.substituirDocumentoAvaliacaoArea(documentoAvaliacaoArea, novoDocumentoAvaliacaoArea);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
		
		addMensagemInformacao("Documento de Avaliação de Área substituído com sucesso.");
		return cancelar();
	}
	
	/**
	 * Valida os dados do arquivo anexado como relatório da área
	 * 
	 * @return
	 * @throws NegocioException 
	 */
	private boolean validaAnexo() throws NegocioException{
		ListaMensagens lista = new ListaMensagens();
		
		if(anexo != null){
			if(anexo.getSize() > TAMANHO_MAXIMO_ARQUIVO_BYTE)		
				lista.addErro("Não é possível anexar um arquivo cujo tamaho seja superior a 10MB");
			
			Arquivo arquivo;
			try {
				arquivo = new Arquivo(anexo);
				if(!BeanUtil.getBean(ArquivoMBean.class).existeExtensaoArquivo(arquivo))
					lista.addErro("Não é possível anexar um arquivo com extensão ." + arquivo.getExtensao());
			} catch (IOException | ConfiguracaoAmbienteException | ServicoDocumentosException e) {
				throw new NegocioException("Ocorreu um erro ao validar o arquivo inserido.", e);
			}
		} else {
			lista.addErro("Nenhum arquivo foi anexado.");
		}
		
		if (!lista.isEmpty()){
			addMensagens(lista);
			return false;
		}
		
		return true;
	}
	
	public void removeDocumento() {
		arquivo = null;
	}

	public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, tipoEtapa.getId(), subtipoEtapa.getId()), "id", "nmPeriodoAvaliacao");
	}

	public Collection<SelectItem> getEtapasAvaliacao() throws Exception {
		return toSelectItens(getDao(EtapaAvaliacaoDao.class).findByTipoAvaliacaoPeriodoTipoEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, periodoAvaliacao.getId(), tipoEtapa.getId()), "id", "nmEtapaAvaliacao");
	}

	public boolean isDesabilitarSubstituicaoDocumentoArea() {
		return ParametroHelper.getInstance().getParametroBoolean(ParametrosGerais.DESABILITAR_SUBSTITUICAO_DOCUMENTO_AREA);
	}

	public TipoEtapa getTipoEtapa() {
		return tipoEtapa;
	}

	public void setTipoEtapa(TipoEtapa tipoEtapa) {
		this.tipoEtapa = tipoEtapa;
	}

	public SubtipoEtapa getSubtipoEtapa() {
		return subtipoEtapa;
	}

	public void setSubtipoEtapa(SubtipoEtapa subtipoEtapa) {
		this.subtipoEtapa = subtipoEtapa;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public PeriodoAvaliacao getPeriodoAvaliacao() {
		return periodoAvaliacao;
	}

	public void setPeriodoAvaliacao(PeriodoAvaliacao periodoAvaliacao) {
		this.periodoAvaliacao = periodoAvaliacao;
	}

	public EtapaAvaliacao getEtapaAvaliacao() {
		return etapaAvaliacao;
	}

	public void setEtapaAvaliacao(EtapaAvaliacao etapaAvaliacao) {
		this.etapaAvaliacao = etapaAvaliacao;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public List<DocumentoAvaliacaoArea> getDocumentosAvaliacaoArea() {
		return documentosAvaliacaoArea;
	}

	public void setDocumentosAvaliacaoArea(List<DocumentoAvaliacaoArea> documentosAvaliacaoArea) {
		this.documentosAvaliacaoArea = documentosAvaliacaoArea;
	}

	public DocumentoAvaliacaoArea getDocumentoAvaliacaoArea() {
		return documentoAvaliacaoArea;
	}

	public void setDocumentoAvaliacaoArea(DocumentoAvaliacaoArea documentoAvaliacaoArea) {
		this.documentoAvaliacaoArea = documentoAvaliacaoArea;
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
}