package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.DocumentoSolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.HistoricoSolCancelamento;
import br.gov.capes.sucupira.pcn.dominio.SolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorSolicitacaoCancelamentoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Classe controller responsável por realizar a homologação do cancelamento de uma solicitação.
 * @author thiagoad
 *
 */
@Named
@ConversationScoped
public class HomologacaoCancelamentoPropostaMBean extends SucupiraMBean<SolicitacaoCancelamentoProposta>{
	/**  */
	private static final String FORM_HOMOLOGAR = "/cursos_novos/proposta/homologarCancelamento/formHomologarSolicitacaoCancelamento";
	/**  */
	private ConsultadorSolicitacaoCancelamentoProposta consultadorSolicitacao;
	/**  */
	@Inject
	private ConsultadorPropostaMBean consultadorProposta;
	/**  */
	@EJB
	private ProcessadorSolicitacaoCancelamentoProposta processadorSolCancelamento;
	/** Componente de confirmação de usuário e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	/** Histórico de solicitações. */
	private List<HistoricoSolCancelamento> historicoSolicitacao;
	/** Documentos associados a solicitação. */
	private List<DocumentoSolicitacaoCancelamentoProposta> documentosSolicitacao;
	/** Campo de justificativa presente na tela */
	private String justificativa;
	
	/** Indica o anexo. */
	private UploadedFile anexo;
	/** Indica o documento para anexo */
	private Arquivo documento;
	
	private void limparDados(){
		erros = new ListaMensagens();
		anexo = null;
		justificativa = null;
		documento = null;
	}
	
	/**
	 * Método utilizado para acessar a operação de homologação de solicitação de cancelamento.
	 * @param solicitacao
	 * @return
	 * @throws ArqException
	 */
	public String entrarHomologacao(SolicitacaoCancelamentoProposta solicitacao, ConsultadorSolicitacaoCancelamentoProposta consultador) throws ArqException{
		iniciarOperacao();
		
		limparDados();
		
		consultadorSolicitacao = consultador;
		consultadorProposta.visualizar(solicitacao.getPropostaPrograma());
		obj = solicitacao;
		historicoSolicitacao = getGenericDao().findByField(HistoricoSolCancelamento.class, "solicitacao.id", solicitacao.getId());
		documentosSolicitacao = getGenericDao().findByField(DocumentoSolicitacaoCancelamentoProposta.class, "solicitacaoCancelamento.id", solicitacao.getId());
		return redirect(FORM_HOMOLOGAR);
	}
	
	/**
	 * Método que realiza a recusa de uma solicitação.
	 * @return
	 * @throws DAOException
	 */
	public String recusarSolicitacao() throws DAOException{
		try {
			if(!validate()){
				addMensagens(erros);
				return null;
			}
			
			processadorSolCancelamento.recusar(obj, justificativa, documento);
			addMensagemInformacao("Solicitação de Cancelamento de Proposta " + obj.getNumeroAno() + " recusada com sucesso.");
			finalizarOperacao();
			return consultadorSolicitacao.consultar();
		} catch (NegocioException e) {
			addMensagemErro(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Método que realiza a validação dos campos obrigatórios.
	 * @return
	 */
	private boolean validate(){
		erros = new ListaMensagens();
		confirm.validate(erros);

		if(ValidatorUtil.isEmpty(justificativa))
			erros.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Justificativa");
		
		return erros.isEmpty();
	}
	
	/**
	 * Método que realiza a homologação da solicitação.
	 * @return
	 * @throws Exception
	 */
	public String homologarSolicitacao() throws Exception{

		try {
			if(!validate()){
				addMensagens(erros);
				return null;
			}
			
			processadorSolCancelamento.homologar(obj, justificativa, documento);
			addMensagemInformacao("Solicitação de Cancelamento de Proposta " + obj.getNumeroAno() + " homologada com sucesso.");
			finalizarOperacao();
			return consultadorSolicitacao.consultar();
		} catch (NegocioException e) {
			addMensagemErro(e.getListaMensagens());
			return null;
		}
	}
	
	public String voltar(){
		finalizarOperacao();
		return consultadorSolicitacao.consultar();
	}
	
	/**
	 * Método responsável pelo anexo de documento
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarDocumento() throws Exception, ArqException{
		documento = anexarArquivo(anexo);
		
		if(!isExisteAnexo())
			return null;

		return null;
	}
	
	/**
	 * Método responsável por remover o documento
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	public void removerAnexo() throws Exception{
		if(documento != null && !documento.isEmpty()){
			documento = null;
		}
	}

	/**
	 * Método responsável pela exibição de mensagens referentes anexo de arquivos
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
			addMensagemErro("Não é possível anexar este documento. Não são aceitos documentos com essa extensão.");
			return null;
		}
		
		if(anexo.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return null;
		}
		
		return new Arquivo(anexo);
	}
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar.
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
	

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public List<HistoricoSolCancelamento> getHistoricoSolicitacao() {
		return historicoSolicitacao;
	}

	public void setHistoricoSolicitacao(List<HistoricoSolCancelamento> historicoSolicitacao) {
		this.historicoSolicitacao = historicoSolicitacao;
	}

	public List<DocumentoSolicitacaoCancelamentoProposta> getDocumentosSolicitacao() {
		return documentosSolicitacao;
	}

	public void setDocumentosSolicitacao(List<DocumentoSolicitacaoCancelamentoProposta> documentosSolicitacao) {
		this.documentosSolicitacao = documentosSolicitacao;
	}
	
	public boolean isExisteAnexo(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	public Arquivo getDocumento() {
		return documento;
	}

	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}

	public UploadedFile getAnexo() {
		return anexo;
	}

	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}
}