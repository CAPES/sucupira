package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.DiligenciaPropostaDao;
import br.gov.capes.sucupira.avaliacao.dao.FichaAvaliacaoDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dao.SituacaoAvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractDiligencia;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.AvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.Diligencia;
import br.gov.capes.sucupira.avaliacao.dominio.EtapaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.SubtipoEtapa;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorReconsideracao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.pcn.dao.PropostaSituacaoDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaSituacao;

/**
 * Responsável por realizar a reconsideração de uma proposta.
 * 
 * @author Jusabe Samuel, Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class ReconsideracaoMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha{
	
	private final static String TRANS_MINTER_DINTER = "minterDinter_solicitacaoReconsideracao_gerenciar";
	
	private final static String TRANS_AVALIACAO_PROGRAMA = "avaliacaoPrograma_solicitarReconsideracao_gerenciar";
	
	/** Responsável por realizar as validações de negócio referente a avaliação */
	@EJB
	private ProcessadorAvaliacaoHelper processadorAvaliacaoHelper;
	
	/** Responsável pelas validações de regra de negócio referente a reconsiseração */
	@EJB
	private ProcessadorReconsideracao processador;
	
	/**  Responsável pelas operações de consulta referente ao consultador de ficha */
	@Inject
	private ConsultadorFichaAvaliacaoMBean consultador;
	
	/** Responsável pelo arquivo em anexo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Indica a justificativa de propostas */
	private String justificativa;
	
	/** Indica a justifica do Retorno da Reconsideração feita pelo Pró-Reitor */
	private String justificativaProReitor;
	
	/** Indica o anexo de um documento */
	private UploadedFile anexoDocumento;
	
	/** Indica um documento */
	private Arquivo documento;
	
	/** Indica os documentos para anexo */
	private List<Arquivo> documentos;
	
	/** Indica o tipo de documento */
	private long tipoDocumento;
	
	/** Responsável pela reconsideração de proposta */
	private Reconsideracao reconsideracao;
	
	/**
	 * Construtor padrão
	 */
	public ReconsideracaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		tipoDocumento = 0;
		justificativa = new String();
		
		anexoDocumento = null;
		documento = null;
		documentos = new ArrayList<Arquivo>();
		reconsideracao = new Reconsideracao();
	}
	
	/**
	 * Responsável por verificar quem tem permissão pra acessar o caso de uso
	 * 
	 * @param abstractFicha
	 */
	private void checkTransacao(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha.isAvaliacaoMinterDinter())
			checkTransacao(TRANS_MINTER_DINTER);
		
		if(abstractFicha.isAvaliacaoPrograma())
			checkTransacao(TRANS_AVALIACAO_PROGRAMA);
	}

	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(abstractFicha);
		
		reset();
		
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(abstractFicha)){
			
			if (abstractFicha.isAvaliacaoCursosNovos())
				addMensagemErro("Não é possível solicitar reconsideração para a proposta. O prazo máximo para solicitação é de " + 
						ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_APCN) + 
						" dia(s) a partir da data de publicação do resultado.");
			else if (abstractFicha.isAvaliacaoMinterDinter())
				addMensagemErro("Não é possível solicitar reconsideração para o projeto. O prazo máximo para solicitação é de " + 
						ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_MINTER_DINTER) + 
						" dia(s) a partir da data de publicação do resultado.");
			else if (abstractFicha.isAvaliacaoPrograma())
				addMensagemErro("Não é possível solicitar reconsideração para a avaliação do programa. O prazo máximo para solicitação é de " + 
						ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_PROGRAMA) + 
						" dia(s) a partir da data de publicação do resultado.");
			return null;
		}
		
		if(abstractFicha.isAvaliacaoPrograma()){
			EtapaAvaliacao etapa = getDao(FichaAvaliacaoDao.class).findEtapaByFichaAvaliacaoPreenchida(abstractFicha.getPreenchimentoFicha().getId());
			AvaliacaoPrograma avaliacao = getDao(AvaliacaoProgramaDao.class).findByProgramaPeriodo(((FichaAvaliacaoPrograma)abstractFicha).getPrograma().getId(), etapa.getPeriodoAvaliacao().getId());
			SituacaoAvaliacaoPrograma sitAval = getDao(SituacaoAvaliacaoProgramaDao.class).findAtualByAvaliacaoPrograma(avaliacao.getId());
			if(sitAval.getTipo().isRetornadaProReitoria()){
				reconsideracao = getDao(ReconsideracaoDao.class).findByPreenchimentoFicha(abstractFicha.getPreenchimentoFicha().getId());
				if(ValidatorUtil.isNotEmpty(reconsideracao)){
					consultador.setReconsideracao(true);
					consultador.setExibirHistoricoFicha(false);
					consultador.setExisteReconsideracao(true);
					justificativa = reconsideracao.getParecer();
					justificativaProReitor = reconsideracao.getParecerProReitor();
					consultador.setDesabilitarJustificativa(true);
					
					reconsideracao.setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", reconsideracao.getId()));
					try {
						recuperarArquivos();
					} catch (ServicoDocumentosException e) {
						throw new NegocioException("Ocorreu um erro ao recuperar os documento associados a solicitação.");
					}
					
					return redirectSelecionar(abstractFicha);
				}
			}
		} else if(abstractFicha.isAvaliacaoCursosNovos()){
			PropostaSituacao sitProposta = getDao(PropostaSituacaoDao.class).findSituacaoAtualPropostaPrograma(((FichaAvaliacaoProposta) abstractFicha).getProposta().getId());
			if(sitProposta.getTipo().isRetornadaReconsideracaoProReitoria()){
				reconsideracao = getDao(ReconsideracaoDao.class).findByPreenchimentoFicha(abstractFicha.getPreenchimentoFicha().getId());
				if(ValidatorUtil.isNotEmpty(reconsideracao)){
					consultador.setReconsideracao(true);
					consultador.setExibirHistoricoFicha(false);
					consultador.setExisteReconsideracao(true);
					justificativa = reconsideracao.getParecer();
					justificativaProReitor = reconsideracao.getParecerProReitor();
					consultador.setDesabilitarJustificativa(true);
					
					reconsideracao.setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", reconsideracao.getId()));
					try {
						recuperarArquivos();
					} catch (ServicoDocumentosException e) {
						throw new NegocioException("Ocorreu um erro ao recuperar os documento associados a solicitação.");
					}
					
					return redirectSelecionar(abstractFicha);
				}
			}
			
			List<AbstractDiligencia> diligencias = getDao(DiligenciaPropostaDao.class).findDiligenciaPropostaByFichaPreencStatusTipoEtapa(abstractFicha.getPreenchimentoFicha().getId(), 
					Diligencia.DILIGENCIA_RESPONDIDA_HOMOLOGADA, null, SubtipoEtapa.ANALISE, null);
			
			consultador.setDiligencia(ValidatorUtil.isNotEmpty(diligencias));

		}
		
		consultador.setReconsideracao(true);
		consultador.setExibirHistoricoFicha(false);
		consultador.setExisteReconsideracao(false);
		justificativa = "";
		
		return redirectSelecionar(abstractFicha);
	}
	
	/**
	 * Método responsável pela recuperação de documentos
	 * 
	 * @throws ArqException
	 * @throws ServicoDocumentosException 
	 */
	private void recuperarArquivos() throws ServicoDocumentosException {
		documentos = new ArrayList<Arquivo>();
		
		for(EntidadeArquivo d : reconsideracao.getArquivos()){
			documentos.add(arquivoMBean.getArquivo(d.getIdDocumento()));
		}
	}
	
	/**
	 * Indica pra qual página será redirecionado ao selecionar uma proposta para a 
	 * reconsideração
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws ConfiguracaoAmbienteException
	 * @throws Exception
	 */
	private String redirectSelecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception{
		if(abstractFicha.isAvaliacaoCursosNovos()){
			tipoDocumento = TipoDocumento.RECONSIDERACAO_CURSOS_NOVOS;
			consultador.visualizarPublico(abstractFicha);
			return redirect(VISUALIZAR_PUBLICO);
		}
		else if(abstractFicha.isAvaliacaoMinterDinter()){
			tipoDocumento = TipoDocumento.RECONSIDERACAO_MINTER_DINTER;
			return consultador.visualizar(abstractFicha);
		}
		else if(abstractFicha.isAvaliacaoPrograma()){
			tipoDocumento = TipoDocumento.RECONSIDERACAO_AVALIACAO_PROGRAMA;
			return consultador.visualizar(abstractFicha);
		}
		
		return null;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(justificativa, "Justificativa", lista);
		ValidatorUtil.validateTamanhoString(justificativa, "Justificativa", lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por solicitar a reconsideração de uma proposta
	 * 
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws ArqException 
	 */
	public String solicitarReconsideracao() throws ArqException, ServicoDocumentosException{
		AbstractFichaAvaliacao fichaAvaliacaoPrograma = consultador.getObj();
		
		checkTransacao(fichaAvaliacaoPrograma);
		
		if(!validate())
			return null;
		
		processador.solicitar(fichaAvaliacaoPrograma, justificativa,documentos);
		
		addMensagemInformacao("Reconsideração Enviada a Pró-reitoria com Sucesso.");
		addMensagemAviso("ATENÇÃO: A solicitação de reconsideração foi enviada para a Pró-reitoria. "
				+ "Para que a solicitação seja encaminhada à CAPES, é necessária a homologação do pró-reitor.");
		
		return redirectSolicitarReconsideracao(fichaAvaliacaoPrograma);
	}
	
	public String responderReconsideracao() throws ArqException, ServicoDocumentosException{
		AbstractFichaAvaliacao fichaAvaliacaoPrograma = consultador.getObj();
		
		checkTransacao(fichaAvaliacaoPrograma);
		
		consultador.setObj(new FichaAvaliacaoPrograma());
		
		if(!validate())
			return null;
		
		processador.responder(fichaAvaliacaoPrograma, justificativa, documentos, reconsideracao);
		
		addMensagemInformacao("Reconsideração Enviada a Pró-reitoria com Sucesso.");
		addMensagemAviso("ATENÇÃO: Para que a solicitação de reconsideração seja encaminhada de fato para CAPES é necessário a homologação"
				+ " por parte da pro-reitoria, caso contrário, a reconsideração não será validada.");
		
		return redirectSolicitarReconsideracao(fichaAvaliacaoPrograma);
	}
	
	/**
	 * Indica pra qual página será redirecionado após a solicitação de reconsideração de 
	 * uma proposta
	 * 
	 * @param abstractFicha
	 * @return
	 */
	private String redirectSolicitarReconsideracao(AbstractFichaAvaliacao abstractFicha){
		if(abstractFicha.isAvaliacaoCursosNovos())
			return INDEX_PUBLICO;
		else if(abstractFicha.isAvaliacaoMinterDinter() || abstractFicha.isAvaliacaoPrograma())
			return cancelar();
		
		return null;
		
	}
	
	/**
	 * Responsável em cancelar a operação de solicitação
	 * 
	 * @return
	 */
	public String cancelarSolicitacao(){
		return INDEX_PUBLICO;
	}
	
	/**
	 * Verifica se é permitido a operação de reconsideração de ficha de avaliação
	 * 
	 * @param abstractFicha
	 * @return
	 * @throws DAOException 
	 */
	public boolean permiteReconsideracao(AbstractFichaAvaliacao abstractFicha) throws DAOException{
		return processadorAvaliacaoHelper.isPermiteReconsideracao(abstractFicha);
	}

	/**
	 * Verifica se existe documento para anexo
	 * 
	 * @return
	 */
	public boolean isExisteDocumento(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	/**
	 * Verifica a existência de documentos para anexo
	 * 
	 * @return
	 */
	public boolean isExistemDocumentos(){
		return !ValidatorUtil.isEmpty(documentos);
	}
	
	
	/**
	 * Método responsável pelo anexo de um documento
	 * 
	 * @return
	 * @throws IOException 
	 * @throws ServicoDocumentosException 
	 * @throws DAOException 
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarDocumento() throws IOException, DAOException, ArqException, ServicoDocumentosException {
		documento = anexarArquivo(anexoDocumento);

		if (documento == null) {
			return null;
		}

		if (tipoDocumento == 0) {
			throw new NegocioException("Não foi possível identificar a origem do pedido de reconsideração.");
		}

		if (!isExisteDocumento(documentos, documento)) {
			documentos.add(documento);
		} else {
			addMensagemErro("Arquivo já inserido anteriormente.");
		}

		return null;
	}
	
	/**
	 * Método que inndica se o documento já existe na lista.
	 * @param documentos
	 * @param documento
	 * @return
	 */
	private boolean isExisteDocumento(List<Arquivo> documentos, Arquivo documento){
		for (Arquivo docs : documentos){
			if (documento.getNome().equalsIgnoreCase(docs.getNome())
					&& documento.getTamanho() == docs.getTamanho()){
				return true;
			}
		}
		return false;
	}
	
	
	/**
	 * Método responsável pela remoção de um documento em anexo
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	public void removerDocumento(Arquivo arquivo) throws Exception{
		if(arquivo != null) { 
			if(ValidatorUtil.isNotEmpty(arquivo.getId()))
				documentos.remove(arquivo);
			else {
				for(int i=0; i < documentos.size(); i++) {
					if(documentos.get(i).getNome().equalsIgnoreCase(arquivo.getNome()) && documentos.get(i).getTamanho() == arquivo.getTamanho()){
						documentos.remove(i);
						break;
					}
				}
			}
		}
	}
	
	/**
	 * Método responsável por informar se o anexo de arquivo é válido
	 * 
	 * @param anexo
	 * @return
	 * @throws IOException 
	 */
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
	
	/**
	 * Responsável por validar quais tipos de arquivos é possível anexar
	 * 
	 * @param anexo
	 * @return
	 */
	public boolean validaExtensao(UploadedFile anexo){
		if (anexo == null || anexo.getName() == null) return false;

		String nomeArquivo = anexo.getName().toLowerCase();

		List<String> extensoes = Arrays.asList(
				".txt", ".doc", ".docx", ".odt", ".pdf",
				".jpeg", ".jpg", ".png", ".gif", ".bmp"
		);

		for (String ext : extensoes) {
			if (nomeArquivo.endsWith(ext)) {
				return true;
			}
		}

		return false;
	}
	
	public String getJustificativa() {
		return justificativa;
	}

	public void setJustificativa(String justificativa) {
		this.justificativa = justificativa;
	}

	public String getJustificativaProReitor() {
		return justificativaProReitor;
	}

	public void setJustificativaProReitor(String justificativaProReitor) {
		this.justificativaProReitor = justificativaProReitor;
	}

	public ConsultadorFichaAvaliacaoMBean getConsultador() {
		return consultador;
	}

	public void setConsultador(ConsultadorFichaAvaliacaoMBean consultador) {
		this.consultador = consultador;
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

	public List<Arquivo> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<Arquivo> documentos) {
		this.documentos = documentos;
	}

	public Reconsideracao getReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(Reconsideracao reconsideracao) {
		this.reconsideracao = reconsideracao;
	}
	
}