package br.gov.capes.sucupira.pcn.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dao.SolicitacaoCancelamentoPropostaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;
import br.gov.capes.sucupira.pcn.dominio.SolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorDocumento;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorSolicitacaoCancelamentoProposta;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Managed Bean responsável por realizar a chamada a solicitação de cancelamento de propostas através do portal público.
 * @author thiagoadelino
 *
 */
@Named
@SessionScoped
public class SolicitacaoCancelamentoPropostaMBean extends SucupiraMBean{
	
	/** Caminho da página principal das solicitações. */
	public final static String MINHAS_PROPOSTAS = "/public/proposta/index_solicitacoes";
	/** Formulário de solicitação de cancelamento. */
	private static final String SOLICITAR_CANCELAMENTO = "/public/proposta/formSolicitacaoCancelamento";
	/** Processador de proposta de programa. */
	@EJB
	private ProcessadorSolicitacaoCancelamentoProposta processadorSolicitacaoCancelamento;
	/** Processador de documento */
	@EJB
	private ProcessadorDocumento processadorDocumento;
	/** Managed-bean de consulta a proposta */
	@Inject
	private ConsultadorPropostaMBean consultador;
	/** Valida as informações referente a CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	/**	Proposta manipulada no caso de uso. */
	private PropostaPrograma proposta;
	/** Representa a justificativa enviada na solicitação de cancelamento. */
	private String justificativa;
	/** Indica o anexo do formulário*/
	private UploadedFile anexo;
	/** Indica o documento para anexo */
	private Arquivo documento;
	
	/** Método que inicializa os dados da solicitação. */
	private void reset(){
		justificativa = null;
		anexo = null;
		documento = null;
		proposta = null;
	}
	
	/**
	 * Método que realiza a validação da entrada da solicitação de cancelamento de proposta de programa.
	 * @param p
	 * @return
	 */
	private boolean validarEntrarSolicitacao(PropostaPrograma p){

		if(getDao(SolicitacaoCancelamentoPropostaDao.class).existeSolicitacaoCancelamentoByProposta(p.getId())){
			addMensagemErro("Uma solicitação de cancelamento já foi enviada para a proposta "+p.getNumeroAno()+".");
			return false;
		}
		
		PropostaSituacao sitAtual = getGenericDao().findByPrimaryKey(p).getSituacao();
		
		if(sitAtual.getTipo().isPropostaCancelada()){
			addMensagemErro("A proposta " + p.getNumeroAno() + "já encontra-se com a situação "+TipoSituacaoProposta.PROPOSTA_CANCELADA_DESC+".");
			return false;
		}
		
		if (sitAtual.getTipo().isEmPreenchimento() || sitAtual.getTipo().isEnviada()){
			addMensagemErro("Só é possível solicitar o cancelamento de propostas que tenham sido homologadas pela Pró-Reitoria.");
			return false;
		}else if (!PropostaProgramaHelper.isSituacaoPermitidaCancelamento(sitAtual.getTipo().getId())){
			addMensagemErro("Não é possível solicitar o cancelamento da proposta de programa.");
			return false;
		}
		return true;
	}
	
	/**
	 * Método que direciona para a solicitação de cancelamento de proposta.
	 * @param p
	 * @return
	 * @throws ArqException 
	 */
	public String entrarSolicitacaoCancelamento(PropostaPrograma p) throws ArqException{
		if(!validarEntrarSolicitacao(p))
			return null;
		
		reset();
		
		proposta = getGenericDao().findByPrimaryKey(p);
		
		consultador.visualizar(proposta);
		
		return redirect(SOLICITAR_CANCELAMENTO);
	}
	
	/**
	 * Método que realiza a solicitação de cancelamento.
	 * @param p
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String solicitarCancelamentoProposta() throws NegocioException, Exception {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(justificativa, "Justificativa", lista);
		
		if(!ValidatorUtil.isEmpty(justificativa))
			ValidatorUtil.validateMaxCaracteres(justificativa, 4000, "Justificativa", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		confirm.validate(proposta.getPessoa(), lista);

		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		SolicitacaoCancelamentoProposta solicitacaoCancelamento = new SolicitacaoCancelamentoProposta();
		solicitacaoCancelamento.setPropostaPrograma(proposta);
		solicitacaoCancelamento.setDescricao(justificativa);
		solicitacaoCancelamento.setPessoaFisica(getUsuarioPublico().getPessoaFisica());
		
		processadorSolicitacaoCancelamento.solicitar(solicitacaoCancelamento, documento);
		
		addMensagemInformacao("A solicitação de cancelamento da proposta foi realizada com sucesso.");
		
		return redirect(MINHAS_PROPOSTAS);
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
	 * Método que realiza o cancelamento da operação.
	 */
	public String cancelar(){
		super.cancelar();
		return redirect(MINHAS_PROPOSTAS);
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
	
	/**
	 * Verifica se existe anexo
	 * 
	 * @return
	 */
	public boolean isExisteAnexo(){
		return documento != null && !documento.getNome().isEmpty();
	}

	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}
	public UploadedFile getAnexo() {
		return anexo;
	}
	public void setAnexo(UploadedFile anexo) {
		this.anexo = anexo;
	}
	public Arquivo getDocumento() {
		return documento;
	}
	public void setDocumento(Arquivo documento) {
		this.documento = documento;
	}

	public PropostaPrograma getProposta() {
		return proposta;
	}

	public void setProposta(PropostaPrograma proposta) {
		this.proposta = proposta;
	}
}
