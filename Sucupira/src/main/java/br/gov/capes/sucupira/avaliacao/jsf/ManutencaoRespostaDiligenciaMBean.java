package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.SubDiligenciaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.DiligenciaProposta;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.SubDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoSubDiligencia;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligenciaDocumental;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorDiligenciaVisita;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorSubDiligencia;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaDocumento;
import br.gov.capes.sucupira.pcn.jsf.ConsultadorPropostaMBean;
import br.gov.capes.sucupira.pcn.jsf.SolicitacaoPropostaProgramaMBean;

/**
 * Bean responsável pelas ações referentes a Responsta de Diligências
 * 
 * @author Taeko Elias
 *
 */
@Named
@SessionScoped
public class ManutencaoRespostaDiligenciaMBean extends AbstractDiligenciaMBean {

	private static final String FORM = "/public/diligencia/formRespostaDiligenciaProposta";

	/** Responsável pelas validações de regra de negócio de sub diligência */
	@EJB
	private ProcessadorSubDiligencia processadorSubDiligencia;
	
	/** Realiza as validações de regra de negócio referente a sub diligência de visita */
	@EJB
	private ProcessadorDiligenciaVisita processadorDiligenciaVisita;
	
	/** Realiza as validações de regra de negócio referente a sub diligência de visita */
	@EJB
	private ProcessadorDiligenciaDocumental processadorDiligenciaDocumental;
	
	/** Representa o arquivo para anexo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsável por realizar as operações de consulta referente a solicitação de proposta */
	@Inject
	private SolicitacaoPropostaProgramaMBean solicitacaoPropostaMBean;
	
	/** Responsável pelas operações de consulta em relação ao consultador de propostas */
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	/** Indica o tipo de sub diligência */
	private long tipoSubDiligencia;
	
	/** Indica a sub diligência */
	private SubDiligencia subDiligencia;
	
	/** Indica o anexo de um documento */
	private UploadedFile anexoDocumento;
	
	/** Indica um documento */
	private Arquivo documento;
	
	/** Indica uma lista de documentos */
	private List<Arquivo> documentos;
	
	private List<Arquivo> documentosRemovidos;
	
	/** Indica uma lista de situações */
	private List<Long> situacoes;
	
	private boolean naoAcordo;
	
	/**
	 * Constutor padrão
	 */
	public ManutencaoRespostaDiligenciaMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		tipoSubDiligencia = 0;
		subDiligencia = null;
		
		anexoDocumento = null;
		documento = null;
		documentos = new ArrayList<Arquivo>();
		documentosRemovidos = new ArrayList<Arquivo>();
		
		situacoes = new ArrayList<Long>();
		situacoes.add(TipoSituacaoSubDiligencia.ENVIADA);
		situacoes.add(TipoSituacaoSubDiligencia.RETORNADO_PRO_REITOR);
		situacoes.add(TipoSituacaoSubDiligencia.AGUARDANDO_DEFINICAO_DATA_VISITA);
		situacoes.add(TipoSituacaoSubDiligencia.RETORNADA_COORD_AREA);
	}
	
	/**
	 * Método responsável por selecionar uma diligência
	 * 
	 * @param diligencia
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws IOException
	 * @throws SQLException
	 */
	public String selecionarDiligencia(AbstractDiligencia diligencia) throws ConfiguracaoAmbienteException, IOException, SQLException{		
		
		reset();
		consultador.reset();
		Long idDiligencia = diligencia.getDiligencia().getId();
		diligencia.setDiligencia(getGenericDao().findByPrimaryKey(Diligencia.class, idDiligencia));
		diligencia.setSubDiligencias(getDao(SubDiligenciaDao.class).findSubDiligenciaByDiligenciaTipoSubDiligencia(idDiligencia, null, situacoes));
		
		if (diligencia.isDiligenciaProposta()){
			
			Long idProposta = ((DiligenciaProposta) diligencia).getProposta().getId();
			((DiligenciaProposta) diligencia).setProposta(getDao(PropostaProgramaDao.class).findProjetadoByPrimaryKey(idProposta));
			((DiligenciaProposta) diligencia).getProposta().setDocumentos(getGenericDao().findByField(PropostaDocumento.class, "proposta.id", idProposta));
		}
		
		setObj(diligencia);
		setTiposDiligencia();
		
		return redirect(FORM);
	}
	
	/**
	 * Responsável por retornar uma justificativa referente a uma sub diligência
	 * 
	 * @param sub
	 * @throws IOException
	 * @throws SQLException
	 */
	private void recuperarJustificativaSubDiligencia(SubDiligencia sub)
			throws IOException, SQLException {
		if (sub.getSituacaoSubDiligencia().getTipo().isDiligenciaAprovada())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
		else if(sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCoordArea())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_COORD_AREA));
		else if(sub.getSituacaoSubDiligencia().getTipo().isSolicitacaoRecusadaCapes())
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_ANALISE_CAPES));
		else
			sub.setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), null));
	}
	
	/**
	 * Método responsável por listar os tipos de sub diligência
	 */
	private void setTiposDiligencia() {
		List<SelectItem> itens = new ArrayList<SelectItem>();
		if (ValidatorUtil.isNotEmpty(obj.getSubDiligencias())){
			
			for (SubDiligencia sub : obj.getSubDiligencias())
				itens.add(new SelectItem(sub.getId(), sub.getTipoSubDiligencia().getNome()));
			
		}
		setListaTiposSudDiligencia(itens);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validar(){
		
		ListaMensagens lista  = new ListaMensagens();
		
		ValidatorUtil.validateRequired(subDiligencia, "Tipo de Diligência", lista);
		
		if (subDiligencia != null){
			if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaDocumental()){
				
				if (ValidatorUtil.isEmpty(documentos))
					lista.addErro("É necessário informar ao menos um documento para responder uma diligência do tipo documental.");
				
				ValidatorUtil.validateRequired(obj.getDiligencia().getJustificativa(), "Observação", lista);
				ValidatorUtil.validateMaxCaracteres(obj.getDiligencia().getJustificativa(), 4000, "Observação", lista);
			} else if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaVisita()){
				if (!naoAcordo)
					ValidatorUtil.validateRequired(subDiligencia.getDataVisita(), "Data da Visita", lista);
			}
		}
		
		if (lista.isEmpty())
			return true;
		else {
			addMensagens(lista);
			return false;
		}
		
	}
	
	/**
	 * Método responsável pela resposta de diligência
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String responderDiligencia() throws Exception{
		
		if (!validar())
			return null;
		
		iniciarOperacao();
		
		subDiligencia.setDiligencia(obj.getDiligencia());
		
		if (subDiligencia.getTipoSubDiligencia().isSubDiligenciaVisita()){
			if (naoAcordo)
				processadorSubDiligencia.atualizarSituacaoSubDiligencia(subDiligencia, obj, TipoSituacaoSubDiligencia.DESACORDO_DATA_VISITA, getModuloAtual());
			else
				processadorDiligenciaVisita.atualizarDataVisita(subDiligencia, obj, getModuloAtual());
		} else {
			subDiligencia.setDocumentosAdicionados(documentos);
			subDiligencia.setDocumentosRemovidos(documentosRemovidos);
			processadorDiligenciaDocumental.responder(subDiligencia, obj, getModuloAtual());
		}
		
		finalizarOperacao();
		
		addMensagemInformacao("Resposta enviada com sucesso.");
		
		removerTipoDiligencia(tipoSubDiligencia);
		selecionarSubDiligencia(null);
		if (getTiposSubDiligencia().isEmpty()){
			return solicitacaoPropostaMBean.minhasPropostas();
		}
		
		return FORM;
	}
	
	/**
	 * Método responsável pelo anexo de um documento
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarDocumento() throws Exception, ArqException{
		documento = anexarArquivo(anexoDocumento);
		
		if(!isExisteDocumento()){
			addMensagemAviso("O arquivo informado não é válido.");
			return null;
		}
		
		for(int i = 0; i < documentos.size(); i++) {
			if (documentos.get(i).getNome().equalsIgnoreCase(documento.getNome())){
				addMensagemErro("Não é possível realizar o upload do arquivo, pois o mesmo já foi associado a diligência.");
				return null;
			}
		}
			
		documentos.add(documento);
		return null;
	}
	
	/**
	 * Método responsável pela remoção de um documento em anexo
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	public void removerDocumento(Arquivo arquivo) throws Exception{
		if(arquivo != null && !arquivo.isEmpty()){
			for (int i=0 ; i < documentos.size() ; i++){
				if (arquivo.getId() != 0 && arquivo.equals(documentos.get(i))){
					documentosRemovidos.add(documentos.get(i));
					documentos.remove(i);
					break;
				} else if (arquivo.getNome().equals(documentos.get(i).getNome())){
					documentos.remove(i);
					break;
				}
			}
		}
	}
	
	/**
	 * Método responsável por informar se o anexo de arquivo é válido
	 * 
	 * @param anexo
	 * @return
	 * @throws Exception
	 */
	private Arquivo anexarArquivo(UploadedFile anexo) throws Exception{
		if(anexo == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!validaExtensao(anexo)){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return null;
		}
		
		if(anexo.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return null;
		}
		
		return new Arquivo(anexo);
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar
	 * 
	 * @param anexo
	 * @return
	 */
	public boolean validaExtensao(UploadedFile anexo){
		List<String> extensoes = new ArrayList<String>();
		extensoes.add("txt");
		extensoes.add("doc");
		extensoes.add("docx");
		extensoes.add("odt");
		extensoes.add("pdf");
		extensoes.add("jpeg");
		extensoes.add("jpg");
		extensoes.add("png");
		extensoes.add("gif");
		extensoes.add("bmp");
		
		for(String extensao : extensoes)
			if(anexo.getName().toLowerCase().endsWith(extensao))
				return true;
		
		return false;
	}
	
	/**
	 * Responsável por selecionar uma sub diligência
	 * 
	 * @param e
	 * @throws ArqException
	 * @throws SQLException 
	 * @throws IOException 
	 */
	public void selecionarSubDiligencia(ValueChangeEvent e) throws ArqException, IOException, SQLException{
		
		long idSub = 0;
		
		if (ValidatorUtil.isNotEmpty(e))
			idSub = (long) e.getNewValue();
		
		if (idSub !=0) {
			for (SubDiligencia sub : obj.getSubDiligencias()){
				if (sub.getId() == idSub){
					subDiligencia = sub;
					
					List<DiligenciaDocumento> docs = getGenericDao().findByField(DiligenciaDocumento.class, "subDiligencia.id", subDiligencia.getId());
					subDiligencia.setHistorico(getGenericDao().findByField(SituacaoSubDiligencia.class, "subDiligencia.id", sub.getId(),"dataCadastro","ASC"));
					recuperarJustificativaSubDiligencia(subDiligencia);
					if (ValidatorUtil.isNotEmpty(docs)){
						subDiligencia.setDocumentos(docs);
						recuperarArquivos();
					} else {
						subDiligencia.setDocumentos(new ArrayList<DiligenciaDocumento>());
					}
					
					if (subDiligencia.getSituacaoSubDiligencia().getTipo().isRetornadaProReitor())
						obj.getDiligencia().setJustificativa(getDao(SubDiligenciaDao.class).findJustificativaConsultorBySubDiligencia(sub.getId(), TipoSituacaoSubDiligencia.PENDENTE_HOMOLOGACAO_PROREITOR));
					break;
				}
			}			
		} else {
			subDiligencia = null;
		}
		
	}
	
	/**
	 * Método responsável pela recuperação de documentos
	 * 
	 * @throws ArqException
	 */
	private void recuperarArquivos() throws ArqException{
		
		for(DiligenciaDocumento d : subDiligencia.getDocumentos()){
			Arquivo arquivo = null;
			
			try {
				arquivo = arquivoMBean.getArquivo(d.getIdDocumento());
			} catch (Exception e) {
				e.printStackTrace();
				throw new ArqException();
			}
			documentos.add(arquivo);
		}
	}
	
	public UploadedFile getAnexoDocumento() {
		return anexoDocumento;
	}

	public void setAnexoDocumento(UploadedFile anexoDocumento) {
		this.anexoDocumento = anexoDocumento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}
	
	public boolean isExisteDocumento(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	public void setDocumentos(List<Arquivo> documentos) {
		this.documentos = documentos;
	}
	
	public List<Arquivo> getDocumentos(){
		return documentos;
	}
	
	public boolean isExistemDocumentos(){
		return !ValidatorUtil.isEmpty(documentos);
	}
	
	public long getTipoSubDiligencia() {
		return tipoSubDiligencia;
	}

	public void setTipoSubDiligencia(long tipoSubDiligencia) {
		this.tipoSubDiligencia = tipoSubDiligencia;
	}

	public SubDiligencia getSubDiligencia() {
		return subDiligencia;
	}

	public void setSubDiligencia(SubDiligencia subDiligencia) {
		this.subDiligencia = subDiligencia;
	}

	public boolean isNaoAcordo() {
		return naoAcordo;
	}

	public void setNaoAcordo(boolean naoAcordo) {
		this.naoAcordo = naoAcordo;
	}
	
}