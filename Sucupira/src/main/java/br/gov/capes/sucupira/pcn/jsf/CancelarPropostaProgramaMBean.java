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
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorDocumento;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorPropostaPrograma;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

@Named
@SessionScoped
public class CancelarPropostaProgramaMBean extends SucupiraMBean<PropostaPrograma>
		implements ConsultadorProposta {

	private static final String FORM = "/cursos_novos/proposta/formCancelarPropostaPrograma";
	
	private static final String TRANSACAO = "cursosNovos_cancelarProposta_gerenciar";
	
	@EJB
	private ProcessadorDocumento processadorDocumento;
	
	@EJB
	private ProcessadorPropostaPrograma processadorProposta;
	
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	@Inject
	private ConfirmacaoCpfSenha confirmacao;
	
	/** Indica o anexo do formulário*/
	private UploadedFile anexo;
	
	/** Indica o documento para anexo */
	private Arquivo documento;
	
	public CancelarPropostaProgramaMBean() {
		reset();
	}
	
	private void reset(){
		
		obj = new PropostaPrograma();
		anexo = null;
		documento = null;
		
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		reset();
		
		consultador.reset();
		consultador.setExibirAvaliacao(false);
		consultador.setConsultador(this);
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Selecionar");
		
		return consultador.redirectConsulta();
	}

	@Override
	public void recuperarDadosProposta() throws DAOException {
		reset();
		consultador.recuperarDadosProposta(consultador.getObj());
		obj = consultador.getObj();
		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		return redirect(FORM);
	}

	private boolean validar(){
		
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", erros);
		ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 4000, "Justificativa", erros);
		ValidatorUtil.validateRequired(documento, "Anexo", erros);
		
		confirmacao.validate(erros);
		
		if (erros.isEmpty())
			return true;
		else {
			addMensagens(erros);
			return false;
		}
		
	}
	
	public String confirmar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if (!validar())
			return null;
		
		processadorProposta.cancelarPropostaPrograma(obj,documento);

		addMensagemInformacao("Proposta Cancelada com Sucesso!");
		
		finalizarOperacao();
		
		return iniciarConsulta();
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
	
	/**
	 * Verifica se existe anexo
	 * 
	 * @return
	 */
	public boolean isExisteAnexo(){
		return documento != null && !documento.getNome().isEmpty();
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
	
	
}
