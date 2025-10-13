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
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.pcn.dao.SolicitacaoCancelamentoPropostaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.SolicitacaoCancelamentoProposta;
import br.gov.capes.sucupira.pcn.helper.PropostaProgramaHelper;
import br.gov.capes.sucupira.pcn.negocio.ProcessadorSolicitacaoCancelamentoProposta;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Manaaged bean responsável por realizar a manipulação do fluxo 
 * da solicitação de cancelamento de proposta através do portal do Pró-reitor.
 * 
 * @author thiagoadelino
 *
 */
@Named
@SessionScoped
public class SolCancelamentoPropostaMBean extends ProgramaIesMBean<PropostaPrograma> implements ConsultadorProposta{
	/** form de solicitação do cancelamento */
	private final static String SOLICITACAO = "/cursos_novos/proposta/formSolicitarCancelamento";
	/** Transação do caso de uso. */
	private final static String TRANSACAO = "cursosNovos_cancelamentoProposta_gerenciar";
	
	/** Responsável pelas validações de regra proposta de programa */
	@EJB
	private ProcessadorSolicitacaoCancelamentoProposta processador;
	
	/** Responsável pelas validações de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável por realizar uma consulta geral de propostas de curso novo */
	@Inject
	private ConsultadorPropostaMBean consultador;
	/** Indica o anexo. */
	private UploadedFile anexo;
	/** Indica o documento para anexo */
	private Arquivo documento;
	
	/**  Método que inicializa os dados do caso de uso. */
	private void reset(){
		anexo = null;
		documento = null;
	}
	
	/**
	 * Método que realiza a consulta e a preparação dos dados para a página de consulta.
	 */
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO);
		reset();
		consultador.reset();
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.setExibirAvaliacao(false);
		consultador.setExibirIes(true);
		consultador.setExibirComboIes(true);
		consultador.setDisabledIes(!variasIes);
		consultador.setCheckIes(!variasIes);
		consultador.setIes(variasIes ? new InstituicaoEnsino() : getIesAtual());
		consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
		consultador.setRelatorio(true);
		consultador.setVisualizar(true);
		consultador.setConsultador(this);
		consultador.setCancelar(true);
		consultador.setOperacao(false);
		consultador.setLimitarSituacoesProposta(true);
		
		consultador.setExibeFiltroAreaAvaliacaoSubmissao(true);
		consultador.setExibeResultadoAreaAvaliacaoSubmissao(true);
		consultador.setExibeFiltroAreaAvaliacao(false);
		consultador.setExibeResultadoAreaAvaliacao(false);
		
		return consultador.redirectConsulta();
	}

	public boolean isHabilitaSolicitarCancelamento(PropostaPrograma p){
		return (!p.getSituacao().getTipo().isPropostaCancelada() && !p.getSituacao().getTipo().isPropostaSolicitadaCancelamento() && !p.getSituacao().getTipo().isEnviada());
	}
	
	public String preCancelar(PropostaPrograma p) throws ArqException{
		consultador.setObj(p);
		recuperarDadosProposta();
		return finalizarConsulta();
	}
	
	/**
	 * Método que recupera os dados da propsota.
	 */
	@Override
	public void recuperarDadosProposta() throws DAOException {
		consultador.recuperarDadosProposta(consultador.getObj());
		obj = consultador.getObj();
	}

	/**
	 * Método que realiza a finalização da consulta e direciona para a página da solicitação.
	 */
	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		reset();

		if(getDao(SolicitacaoCancelamentoPropostaDao.class).existeSolicitacaoCancelamentoByProposta(obj.getId())){
			addMensagemErro("A proposta "+obj.getNumeroAno()+" já foi solicitada cancelamento.");
			return null;
		}
		
		if (obj.getSituacao().getTipo().isEmPreenchimento() || obj.getSituacao().getTipo().isEnviada()){
			addMensagemErro("Só é possível solicitar o cancelamento de propostas que tenham sido homologadas pela Pró-Reitoria.");
			return null;
		}else if (!PropostaProgramaHelper.isSituacaoPermitidaCancelamento(obj.getSituacao().getTipo().getId())){
			addMensagemErro("Não é possível solicitar o cancelamento da proposta de programa na situação " + obj.getSituacao().getTipo().getNome());
		}
		
		iniciarOperacao();
		
		return redirect(SOLICITACAO);
	}
	
	/**
	 * Método que realiza a operação de voltar no caso de uso.
	 * @return
	 * @throws Exception
	 */
	public String voltar() throws Exception{
		return iniciarConsulta();
	}
	
	/**
	 * Método que realiza a chamada a solicitação de cancelamento.
	 * @return
	 * @throws NegocioException
	 * @throws Exception
	 */
	public String solicitarCancelamento() throws NegocioException, Exception{
		checkTransacao(TRANSACAO);
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", lista);
		
		if(!ValidatorUtil.isEmpty(obj.getJustificativa()))
			ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 4000, "Justificativa", lista);
		
		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		confirm.validate(getUsuarioLogado().getPessoaFisica(), lista);

		if(!lista.isEmpty()){
			addMensagens(lista);
			return null;
		}
		
		SolicitacaoCancelamentoProposta sol = new SolicitacaoCancelamentoProposta();
		sol.setPropostaPrograma(obj);
		sol.setDescricao(obj.getJustificativa());
		sol.setPessoaFisica(getUsuarioLogado().getPessoaFisica());
		
		processador.solicitar(sol, documento);
		addMensagemInformacao("A solicitação de cancelamento da proposta foi realizada com sucesso.");

		finalizarOperacao();
		
		return cancelar();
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
