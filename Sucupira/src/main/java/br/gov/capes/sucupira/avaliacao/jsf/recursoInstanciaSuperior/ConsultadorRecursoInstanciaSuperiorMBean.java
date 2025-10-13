package br.gov.capes.sucupira.avaliacao.jsf.recursoInstanciaSuperior;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.BeanUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.RecursoInstanciaSuperior;
import br.gov.capes.sucupira.avaliacao.dominio.StatusRecursoInstanciaSuperior;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorRecursoInstanciaSuperior;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class ConsultadorRecursoInstanciaSuperiorMBean extends SucupiraMBean<RecursoInstanciaSuperior>{
	
	protected final static String VISUALIZAR_RECURSO = "/avaliacao/preenchimentoRecurso/viewPreenchimentoRecurso";
	private final static String ANALISAR_RECURSO = "/portais/ies/avaliacao/viewPreenchimentoRecurso";


	private AbstractFichaAvaliacao fichaSelecionada;
	
	/** Responsável pelo arquivo em anexo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	@EJB
	private ProcessadorRecursoInstanciaSuperior processador;
	
	private RecursoInstanciaSuperior recurso;
	
	/** Indica a justificativa de propostas */
	private String justificativa;
	
	/** Indica o anexo de um documento */
	private UploadedFile anexoDocumento;
	
	/** Indica um documento */
	private Arquivo documento;
		
	/** Indica o tipo de documento */
	private long tipoDocumento;
	
	private boolean recursoAprovado;
	private boolean recursoRecusado;
	private boolean recursoEnviado;
	private boolean possuiRecurso;
	private boolean detalhaRecurso;
	private boolean permiteRecurso;
	private boolean solicitaRecursoAtivo;
	
	public void reset() {
		recurso = new RecursoInstanciaSuperior();
		documento = null;
		justificativa="";
		solicitaRecursoAtivo = processador.solicitaRecursoAtivado();
	}
	
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		reset();
		fichaSelecionada = abstractFicha;
		preparaRecurso(abstractFicha.getId());
		return redirect(VISUALIZAR_RECURSO);
	}
	public String analisar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		reset();
		fichaSelecionada = abstractFicha;
		preparaRecurso(abstractFicha.getId());
		return redirect(ANALISAR_RECURSO);
	}
	private void preparaRecurso(long idFicha) throws NegocioException, ConfiguracaoAmbienteException, ServicoDocumentosException {
		recurso = processador.buscaRecursoInstanciaSuperior(idFicha);
		if(!ValidatorUtil.isEmpty(recurso) && recurso.getId()>0) {
			justificativa = recurso.getJustificativa();
			if (ValidatorUtil.isNotEmpty(recurso.getDocumento())) {
				documento = recurso.getDocumento().getArquivo();
				if (ValidatorUtil.isNotEmpty(recurso.getDocumento()))
					documento = BeanUtil.getBean(ArquivoMBean.class).getArquivo(recurso.getDocumento().getIdDocumento());
			}
		}
		if(!ValidatorUtil.isEmpty(recurso) && recurso.getStatusRecurso().equals(StatusRecursoInstanciaSuperior.APROVADO)) {
			detalhaRecurso=true;
		}
	}
	public String anexarDocumento() throws IOException, DAOException, ArqException, ServicoDocumentosException {
		documento = anexarArquivo(anexoDocumento);
		if(!isExisteDocumento())
			return null;
		return null;
	}
	public String solicitarRecurso() throws ArqException, ServicoDocumentosException{
		//checkTransacao(TRANSACAO_SOLICITAR_RECURSO);
		
		if(!validate())
			return null;
		
		recurso.setJustificativa(justificativa);
		
		if(recurso.getId()>0) {
			processador.atualizar(recurso, documento);
			addMensagemInformacao("Recurso Enviado a Pró-reitoria e atualizado com Sucesso.");
		}else {
			processador.solicitar(fichaSelecionada, justificativa,documento);
			addMensagemInformacao("Recurso Enviado a Pró-reitoria com Sucesso.");
		}
		
		
		addMensagemAviso("ATENÇÃO: A solicitação de recurso foi enviada para a Pró-reitoria. "
				+ "Para que a solicitação seja encaminhada à CAPES, é necessária a homologação do pró-reitor.");
		
		return cancelar();
	}
	public String aprovarRecurso() throws ArqException, ServicoDocumentosException{
		recurso.setStatusRecurso(StatusRecursoInstanciaSuperior.APROVADO);
		recurso.setJustificativa(justificativa);
		processador.atualizar(recurso, documento);
		addMensagemInformacao("Recurso aprovado pela Pró-reitoria.");
		processador.notificarResponsaveis(fichaSelecionada, recurso.getStatusRecurso());
		return cancelar();
		
	}
	public String recusarRecurso() throws ArqException, ServicoDocumentosException{
		recurso.setStatusRecurso(StatusRecursoInstanciaSuperior.RECUSADO);
		recurso.setJustificativa(justificativa);
		processador.atualizar(recurso, documento);
		addMensagemInformacao("Recurso recusado pela Pró-reitoria.");
		processador.notificarResponsaveis(fichaSelecionada, recurso.getStatusRecurso());
		return cancelar();
		
	}
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		ValidatorUtil.validateRequired(documento, "Documento", lista);
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	private Arquivo anexarArquivo(UploadedFile anexo) throws IOException {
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
	
	public boolean isExisteDocumento(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	public boolean existeRecurso(AbstractFichaAvaliacao ficha) throws NegocioException{
		recurso = processador.buscaRecursoInstanciaSuperior(ficha.getId());
		preparaFlags(recurso);
		return recurso !=null && recurso.getId()>0 ? true : false;
	}
	
	private void preparaFlags(RecursoInstanciaSuperior retorno) {
		recursoAprovado = retorno.getStatusRecurso() == StatusRecursoInstanciaSuperior.APROVADO;
		recursoRecusado = retorno.getStatusRecurso() == StatusRecursoInstanciaSuperior.RECUSADO;
		recursoEnviado = retorno.getStatusRecurso() == StatusRecursoInstanciaSuperior.ENVIADO;
		possuiRecurso = retorno!=null && retorno.getId() > 0 ? true : false;
	}
	
	public boolean isPermiteRecusar(){
		return recurso != null && recurso.getId()!=0;
	}
	
	public boolean isPermiteEnviar(){ 
		return recurso == null || recurso.getId()==0;
	}
	
	public void removerDocumento(Arquivo arquivo) throws Exception{
		if(arquivo != null) { 
			documento = null;
		}
	}

	public AbstractFichaAvaliacao getFichaSelecionada() {
		return fichaSelecionada;
	}

	public void setFichaSelecionada(AbstractFichaAvaliacao fichaSelecionada) {
		this.fichaSelecionada = fichaSelecionada;
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public UploadedFile getAnexoDocumento() {
		return anexoDocumento;
	}

	public void setAnexoDocumento(UploadedFile anexoDocumento) {
		this.anexoDocumento = anexoDocumento;
	}

	public Arquivo getDocumento() {
		return documento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}

	public long getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(long tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}
	public RecursoInstanciaSuperior getRecurso() {
		return recurso;
	}
	public void setRecurso(RecursoInstanciaSuperior recurso) {
		this.recurso = recurso;
	}
	public boolean isRecursoAprovado() {
		return recursoAprovado;
	}
	public void setRecursoAprovado(boolean recursoAprovado) {
		this.recursoAprovado = recursoAprovado;
	}
	public boolean isRecursoRecusado() {
		return recursoRecusado;
	}
	public void setRecursoRecusado(boolean recursoRecusado) {
		this.recursoRecusado = recursoRecusado;
	}
	public boolean isRecursoEnviado() {
		return recursoEnviado;
	}
	public void setRecursoEnviado(boolean recursoEnviado) {
		this.recursoEnviado = recursoEnviado;
	}
	public boolean isPossuiRecurso() {
		return possuiRecurso;
	}
	public void setPossuiRecurso(boolean possuiRecurso) {
		this.possuiRecurso = possuiRecurso;
	}
	public boolean isDetalhaRecurso() {
		return detalhaRecurso;
	}
	public void setDetalhaRecurso(boolean detalhaRecurso) {
		this.detalhaRecurso = detalhaRecurso;
	}

	public boolean isPermiteRecurso() {
		return permiteRecurso;
	}

	public void setPermiteRecurso(boolean permiteRecurso) {
		this.permiteRecurso = permiteRecurso;
	}


	public boolean isSolicitaRecursoAtivo() {
		return solicitaRecursoAtivo;
	}


	public void setSolicitaRecursoAtivo(boolean solicitaRecursoAtivo) {
		this.solicitaRecursoAtivo = solicitaRecursoAtivo;
	}

}
