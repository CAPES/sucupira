package br.gov.capes.sucupira.minter_dinter.jsf;

import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoDiligenciaTecnicaMinterDinterDTO;
import br.gov.capes.sucupira.minter_dinter.dominio.DocumentoMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.negocio.CalendarioProjetoMinterDinterHelper;
import br.gov.capes.sucupira.minter_dinter.negocio.ProcessadorPropostaMinterDinter;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.Arrays;
import java.util.List;

/**
 * Entidade responsável cancelar cancelar proposta Minter/Dinter
 * 
 * @author Leysson
 *
 */
@Named
@SessionScoped
public class CancelarPropostaMinterDinterMBean extends ProgramaIesMBean<PropostaMinterDinter> implements ConsultadorMinterDinter {

	private final static String ANALISE = "/gestao_minter_dinter/proposta/cancelarProposta.xhtml";

	private final static String TRANSACAO = "minterDinter_analiseTecnica_gerenciar";

	/** Responsável pelas validações de regra de negócio de proposta Minter/Dinter */
	@EJB
	private ProcessadorPropostaMinterDinter processador;

	/** Responsável pelas validações de dados de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;

	/** Responsável pelas operações de proposta de Minter/Dinter referente ao consultador */
	@Inject
	private ConsultadorCancelarPropostaMinterDinterMBean consultadorCancelarPropostas;

	/** Responsável pelas consultas de proposta Minter/Dinter */
	@Inject
	private PropostaMinterDinterDao dao;

	/** Responsável por documento de proposta Minter/Dinter */
	private DocumentoMinterDinter documentoProposta;

	private DocumentoDiligenciaTecnicaMinterDinterDTO documentoDiligencia;

	/** Responsavel pelas verificações de vigencia de calendário para projetos minter/dinter*/
	@Inject
	private CalendarioProjetoMinterDinterHelper calendarioHelper;

    private boolean modoAnalise = true;



	/**
	 * Construtor padrão
	 */
	public CancelarPropostaMinterDinterMBean(){
		reset();
	}

	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaMinterDinter();
		documentoProposta = new DocumentoMinterDinter();
		documentoDiligencia = new DocumentoDiligenciaTecnicaMinterDinterDTO();
	}
	
	/**
	 * Método responsável pela listagem de análise técnica de proposta Minter/Dinter
	 * 
	 * @return
	 * @throws NegocioException
	 */
	public String listarAnalisar() throws NegocioException {
		checkTransacao(TRANSACAO);
        this.modoAnalise = true;
		
		consultadorCancelarPropostas.reset();
		
		consultadorCancelarPropostas.setConsultador(this);
		consultadorCancelarPropostas.setOperacao(true);
		consultadorCancelarPropostas.setTextoOperacao("Analisar");

		consultadorCancelarPropostas.setSituacoes(getSituacoesParaAnalise());
		return consultadorCancelarPropostas.iniciarConsulta(true,false,false);
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO);
		
		consultadorCancelarPropostas.reset();
		consultadorCancelarPropostas.setConsultador(this);
		consultadorCancelarPropostas.setExibirColunaEmDiligencia(true);
		consultadorCancelarPropostas.setExibirAvaliacao(false);
		consultadorCancelarPropostas.setOperacao(false);

		TipoSituacaoProjeto situacaCancelado = new TipoSituacaoProjeto(TipoSituacaoProjeto.PROPOSTA_CANCELADA,TipoSituacaoProjeto.PROPOSTA_CANCELADA_DESC);
		
		List<TipoSituacaoProjeto> situacoes = Arrays.asList(situacaCancelado);
		
		consultadorCancelarPropostas.setSituacoes(situacoes);

        String analisar = getParameter("analisar");
        this.modoAnalise = !("false".equalsIgnoreCase(analisar));
		return consultadorCancelarPropostas.iniciarConsulta(true,false,false);
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		return redirect(ANALISE);
	}
	
	@Override
	public void recuperarDadosProposta() throws DAOException{
		obj = consultadorCancelarPropostas.getObj();
		consultadorCancelarPropostas.setObjView(obj);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @param justificar
	 * @return
	 */
	public boolean validate(boolean justificar){
		ListaMensagens lista = new ListaMensagens();
		
		if (justificar){
			ValidatorUtil.validateRequired(obj.getJustificativa(), "Justificativa", lista);
		}
		
		if(!ValidatorUtil.isEmpty(obj.getJustificativa())){
			ValidatorUtil.validateMaxCaracteres(obj.getJustificativa(), 4000, "Justificativa", lista);
		} else if (ValidatorUtil.isEmpty(obj.getJustificativa()) && !justificar){
			obj.setJustificativa(" ");
			
		}

		confirm.validate(lista);
		
		addMensagens(lista);
		
		if (lista.isEmpty()) {
            return true;
        } else {
            return false;
        }
	}

    private List<TipoSituacaoProjeto> getSituacoesParaAnalise() {
        return Arrays.asList(
                new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA,
                        TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_ENVIADA_PRO_REITORIA_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA,
                        TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_HOMOLOGADA_PRO_REITORIA_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_RETORNADA,
                        TipoSituacaoProjeto.DILIGENCIA_DOCUMENTAL_RETORNADA_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.EM_DILIGENCIA_DOCUMENTAL,
                        TipoSituacaoProjeto.EM_DILIGENCIA_DOCUMENTAL_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA,
                        TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.ENVIADA,
                        TipoSituacaoProjeto.ENVIADA_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR,
                        TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA,
                        TipoSituacaoProjeto.ANALISADA_RECONSIDERACAO_PRO_REITORIA_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO,
                        TipoSituacaoProjeto.PENDENTE_ANALISE_MERITO_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC,
                        TipoSituacaoProjeto.PENDENTE_ANALISE_RECONSIDERACAO_CTC_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO,
                        TipoSituacaoProjeto.PENDENTE_AVALIACAO_RECONSIDERACAO_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO,
                        TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_DOCUMENTAL_EXPIRADO_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO,
                        TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA,
                        TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_AREA_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC,
                        TipoSituacaoProjeto.RECONSIDERACAO_ANALISADA_CTC_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO,
                        TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE,
                        TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_DESC),

                new TipoSituacaoProjeto(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_PENDENCIAS,
                        TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_PENDENCIAS_DESC)
        );
    }
	
	/**
	 * Responsável por realizar a análise técnica da proposta do novo curso
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String validar() throws Exception{
		
		if (!validate(true))
			return null;
		
		alterarSituacao(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE,documentoProposta);
		addMensagemInformacao("A proposta foi validada com sucesso.");
		return cancelar();
	}
	
	/**
	 * Responsável por alterar o tipo de situação 
	 * 
	 * @param tipoSituacao
	 * @param doc
	 * @throws Exception
	 */
	private void alterarSituacao(long tipoSituacao, EntidadeArquivo doc) throws Exception{

		if(doc != null && doc.getArquivo() != null)
			processador.atualizarSituacao(obj,tipoSituacao ,doc);
		else processador.atualizarSituacao(obj,tipoSituacao);
		
		finalizarOperacao();
	}


	/**
	 * Responsável por alterar o tipo de situação
	 *
	 * @param tipoSituacao
	 * @param doc
	 * @throws Exception
	 */
	private void alterarSituacao(long tipoSituacao, DocumentoDiligenciaTecnicaMinterDinterDTO doc) throws Exception{

		if(doc != null) {
			doc.setJustificativa(obj.getJustificativa());
			processador.atualizarSituacao(obj, tipoSituacao, doc);
		} else processador.atualizarSituacao(obj,tipoSituacao);

		finalizarOperacao();
	}


	/**
	 * Responsável por realizar a análise técnica quando a pendencias sobre a proposta
	 * do novo curso
	 *
	 * @return
	 * @throws Exception
	 */
	public String validarPendencias() throws Exception{

		if (!validate(true))
			return null;

		alterarSituacao(TipoSituacaoProjeto.VALIDADO_TECNICAMENTE_PENDENCIAS,documentoProposta);
		addMensagemInformacao("A proposta foi valida com pendências.");
		return cancelar();
	}

	/**
	 * Responsável por realizar o retorno da proposta quando esta não é aprovada na
	 * análise técnica
	 *
	 * @return
	 * @throws Exception
	 */
	public String criarDiligencia() throws Exception{

		if (!validate(true))
			return null;

		documentoDiligencia.setJustificativa(obj.getJustificativa());
		alterarSituacao(TipoSituacaoProjeto.EM_DILIGENCIA_TECNICA, documentoDiligencia);
		addMensagemInformacao("A proposta foi analisada com sucesso.");
		return cancelar();
	}
	/**
	 * Responsável por realizar a recusa da proposta na análise técnica
	 *
	 * @return
	 * @throws Exception
	 */
	public String recusar() throws Exception{

		if (!validate(true))
			return null;


		alterarSituacao(TipoSituacaoProjeto.RECUSADA_CAPES,documentoProposta);
		addMensagemInformacao("A proposta foi recusada com sucesso.");
		return cancelar();
	}

	/**
	 * Responsável por retornar projetos para homologação do pró-reitor e estornar projetos validados tecnicamente.
	 *
	 * @return
	 * @throws Exception
	 */
	public String retornar() throws Exception{

		if (!validate(true))
			return null;
		if(!validaCalendario()) {
			return redirect(ANALISE);
		}

		alterarSituacao(TipoSituacaoProjeto.ENVIADA,documentoProposta);
		addMensagemInformacao("A proposta foi retornada com sucesso.");
		return cancelar();
	}

	/**
	 * Método que realiza validação relativa ao calendário na proposta
	 *
	 * @param proposta
	 * @return
	 * @throws DAOException
	 */
	private boolean validaCalendario() throws DAOException{
		String msg = "Este projeto não pode ser retornado, pois, está fora do prazo para homologação pelo pró-reitor.";

		ListaMensagemNegocio erros = calendarioHelper.validaPeriodoCalendarioRetornoDeProjeto(obj, msg);

		if(erros != null && !erros.isEmpty()){
			addMensagemErro(erros);
			return false;
		}

		return true;
	}
	/**
	 * Responsável por retornar a quantidade de propostas disponíveis para análise técnica
	 *
	 * @return
	 */
	public long getHomologadosProReitor(){
		long homologadas = dao.qtdPropostaIesBySituacao(null,TipoSituacaoProjeto.HOMOLOGADA_PRO_REITOR);
		long prazoExpirado = dao.qtdPropostaIesBySituacao(null,TipoSituacaoProjeto.PRAZO_RESPOSTA_DILIGENCIA_TECNICA_EXPIRADO);
		return homologadas + prazoExpirado;
	}

	public void removerAnexo() {
		documentoProposta = new DocumentoMinterDinter();
	}

	public void removerAnexoDiligencia() {
		documentoDiligencia = new DocumentoDiligenciaTecnicaMinterDinterDTO();
	}

	public DocumentoMinterDinter getDocumentoProposta() {
		return documentoProposta;
	}

	public void setDocumentoProposta(DocumentoMinterDinter documentoProposta) {
		this.documentoProposta = documentoProposta;
	}

    @Override
    public String cancelar() {
        return super.cancelar();
    }

    public boolean isArquivoAnexado(){
		return documentoProposta.getArquivo() != null;
	}

	public boolean isArquivoDiligenciaAnexado(){
		return documentoDiligencia != null && documentoDiligencia.getArquivo() != null;
	}

	public DocumentoDiligenciaTecnicaMinterDinterDTO getDocumentoDiligencia() {
		return documentoDiligencia;
	}

	public void setDocumentoDiligencia(DocumentoDiligenciaTecnicaMinterDinterDTO documentoDiligencia) {
		this.documentoDiligencia = documentoDiligencia;
	}

    public boolean isModoAnalise() {
        return modoAnalise;
    }

    public void setModoAnalise(boolean modoAnalise) {
        this.modoAnalise = modoAnalise;
    }
	
}
