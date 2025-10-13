package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.ConversationScoped;
import javax.inject.Inject;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;
import org.cadastrodocumentos.execoes.ServicoDocumentosException;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.arquivos.dominio.EntidadeArquivo;
import br.gov.capes.arq.arquivos.dominio.SucupiraTempFile;
import br.gov.capes.arq.arquivos.jsf.ArquivoMBean;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.AvaliacaoProgramaDao;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPreenchida;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.dominio.SituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoAvaliacaoPrograma;
import br.gov.capes.sucupira.avaliacao.dominio.TipoSituacaoFichaPreenchida;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorGeracaoReciboComprovante;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorReconsideracao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por homologar a reconsideração da Avaliação de Programa.
 * 
 * @author Gabriel Rodrigues
 *
 */
@Named
@ConversationScoped
public class HomologarReconsideracaoAvaliacaoProgramaMBean extends AbstractPreenchimentoFichaMBean implements ConsultadorPreenchimentoFicha {
	
	private final static String TRANSACAO = "avaliacaoPrograma_reconsideracaoPrograma_homologar";
	
	private final static String HOMOLOGACAO = "/avaliacao/fichaAvaliacao/formReconsiderar";
	
	private final static String DOWNLOAD_RECIBO_COMPROVANTE = "/avaliacao/fichaAvaliacao/downloadReciboComprovante";
	
	/** Responsável por realizar as validações de regra de negócio referente ao helper de
	 * avaliação */
	@EJB
	private ProcessadorAvaliacaoHelper processadorAvaliacaoHelper;
	
	/** Responsável pelas validações de regra de negócio referente a avaliação de programas */
	@EJB
	private ProcessadorReconsideracao processador;
	
	@EJB
	private ProcessadorGeracaoReciboComprovante geradorReciboComprovante;

	/** Responsável pelas operações de consulta referente ao consultador de ficha de avaliação */
	@Inject 
	private ConsultadorFichaAvaliacaoMBean consultador;
	
	/** Responsável pelas validações de de dados de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelo arquivo em anexo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsável pela reconsideração de proposta */
	private Reconsideracao reconsideracao;
	
	/** Indica um documento */
	private Arquivo documento;
	
	/** Indica uma lista de documentos */
	private List<Arquivo> documentos;
	
	/** Indica um tipo de documento */
	private long tipoDocumento;
	
	/** Indica o anexo de um documento */
	private UploadedFile anexoDocumento;
	
	private SucupiraTempFile arquivo;
	
	private boolean erro;
	private boolean relatorioPronto;
	
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new FichaAvaliacaoPrograma();
		reconsideracao = new Reconsideracao();
		
		tipoDocumento = 0;
		anexoDocumento = null;
		documento = null;
		documentos = new ArrayList<Arquivo>();
		
		erro= false;
		relatorioPronto = false;
	}

	public String iniciaListagem() throws NegocioException {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Listagem de Solicitação de Reconsideração");
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		consultador.setExibirSituacaoFicha(false);
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		consultador.setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
		consultador.setListagemHomologacaoReconsideracao(true);
		if(getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
			consultador.setDisableIes(true);
			consultador.setCheckIes(true);
			consultador.setIes(getUsuarioLogado().getProReitor().getInstituicoes().iterator().next());
		}
		consultador.setExibirIesCombo(true);
		consultador.setConsultaReconsideracao(true);
		consultador.setBloqueioSelecionar(true);
		
		iniciarConversacao();
		
		return consultador.redirectConsulta();
	}
	
	public String listarReconsideracao() throws NegocioException, DAOException {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		consultador.setConsultador(this);
		consultador.setDescricao("Homologação de Solicitação de Reconsideração");
		consultador.setObj(new FichaAvaliacaoPrograma());
		consultador.setTipo(new TipoAvaliacao(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS));
		
		consultador.setDisabledTipo(true);
		consultador.setCheckTipo(true);
		consultador.setListaIes(getUsuarioLogado().getProReitor().getInstituicoes());
		if(getUsuarioLogado().getProReitor().getInstituicoes().size() == 1){
			consultador.setDisableIes(true);
			consultador.setCheckIes(true);
			consultador.setIes(getUsuarioLogado().getProReitor().getInstituicoes().iterator().next());
		}
		consultador.setExibirIesCombo(true);
		consultador.setBloquearSituacaoFicha(true);
		consultador.setCheckSituacaoFicha(true);
		consultador.setConsiderarSituacaoProposta(true);
		consultador.setSituacao(TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_ENVIADA_PRO_REITORIA);
		consultador.setSituacaoFicha(new TipoSituacaoFichaPreenchida(TipoSituacaoFichaPreenchida.RECONSIDERACAO_ENVIADA));
		
		iniciarConversacao();
		
		return redirect(consultador.consultar());
	}
	
	@Override
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception {
		checkTransacao(TRANSACAO);
		
		reset();
		obj = abstractFicha; 
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(abstractFicha)){
			addMensagemErro("O prazo para homologar o pedido de reconsideração está expirado, conforme estabelecido em legislação vigente.");
			return null;
		}
		
		reconsideracao = getDao(ReconsideracaoDao.class).findByPreenchimentoFicha(abstractFicha.getPreenchimentoFicha().getId());
		
		if (ValidatorUtil.isNotEmpty(reconsideracao)){
			reconsideracao.setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", reconsideracao.getId()));
			try {
				recuperarArquivos();
			} catch (ServicoDocumentosException e) {
				throw new NegocioException("Ocorreu um erro ao recuperar os documento associados a solicitação.");
			}
		}
		
		tipoDocumento = TipoDocumento.RECONSIDERACAO_AVALIACAO_PROGRAMA;
		
		iniciarConversacao();

		return redirect(HOMOLOGACAO);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public boolean validate() throws DAOException, ConfiguracaoAmbienteException{
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(reconsideracao.getParecer(), "Parecer do Coordenador", lista);
		ValidatorUtil.validateRequired(reconsideracao.getParecerProReitor(), "Parecer", lista);
		
		if(!ValidatorUtil.isEmpty(reconsideracao.getParecer()))
			ValidatorUtil.validateMaxCaracteres(reconsideracao.getParecer(), 32000, "Parecer do Coordenador", lista);
		
		if(!ValidatorUtil.isEmpty(reconsideracao.getParecerProReitor()))
			ValidatorUtil.validateMaxCaracteres(reconsideracao.getParecerProReitor(), 32000, "Parecer", lista);
		
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(obj)){
			addMensagemErro("Não é possível homologar a reconsideração para a proposta. O prazo máximo para a homologação é de " + 
					ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_PROGRAMA) + 
					" dia(s) a partir da data de publicação do resultado.");
		}
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a homologação da reconsideração da avaliação de programa
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String homologar() throws Exception{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		processador.homologar(reconsideracao, documentos);
		
		addMensagemInformacao("A reconsideração foi homologada com sucesso.");
		
		if(isAvaliacaoPrograma()) {
			addMensagemInformacao("O comprovante de homologação está sendo gerado e será baixado em seguida.");
			gerarReciboComprovateHomolgacao(((FichaAvaliacaoPrograma) obj), true);
		}
		
		return redirect(DOWNLOAD_RECIBO_COMPROVANTE);
	}
	
	/**
	 * Responsável por recusar a solicitação da reconsideração da avaliação do programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String recusar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);

		if(!validate())
			return null;
		
		processador.recusar(reconsideracao, documentos);
		
		addMensagemInformacao("A reconsideração foi recusada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por retornar a solicitação da reconsideração da avaliação do programa para o coordenador
	 * 
	 * @return
	 * @throws ServicoDocumentosException 
	 * @throws ArqException 
	 */
	public String retornar() throws ArqException, ServicoDocumentosException{
		checkTransacao(TRANSACAO);

		if(!validate())
			return null;
		
		processador.retornar(reconsideracao, documentos);
		
		addMensagemInformacao("A reconsideração foi retornada para o Coordenador do Programa com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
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
	 * Verifica a existência de documento
	 * 
	 * @return
	 */
	public boolean isExisteDocumento(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	/**
	 * Verifica existênca de dpcumentos em anexo
	 * 
	 * @return
	 */
	public boolean isExistemDocumentos(){
		return !ValidatorUtil.isEmpty(documentos);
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
	 * Método responsável pela remoção de um documento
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
		
		if(!isExisteDocumento())
			return null;
		
		if (tipoDocumento == 0){
			throw new NegocioException("Não foi possível identificar a origem do pedido de reconsideração.");
		}
		
		
		for (Arquivo docs : documentos){
			if (documento.getNome().equalsIgnoreCase(docs.getNome())
					&& documento.getTamanho() == docs.getTamanho()){
				addMensagemErro("O arquivo já foi associado anteriormente.");
				break;
			}
		}
		
		if (!isExisteDocumento(documentos,documento))
			documentos.add(documento);
		else
			addMensagemErro("Arquivo já inserido anteriormente.");
		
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
	
	
	public long getHomologacoesProReitor() {
		return getDao(AvaliacaoProgramaDao.class).qtdProgramasBySituacao(getUsuarioLogado().getProReitor().getInstituicoes(),TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_ENVIADA_PRO_REITORIA);
	}
	
	public void gerarReciboComprovateHomolgacao(FichaAvaliacaoPrograma ficha, boolean isHomologacao) {
		
		try {
			carregarDadosFicha(ficha, isHomologacao);
			
			arquivo = geradorReciboComprovante.gerar((FichaAvaliacaoPrograma) ficha);
			
			if(arquivo != null) {
				if(isHomologacao)
					relatorioPronto = true;
				else
					realizarDownload();
				
			}
			
		} catch (NegocioException e) {
			erro = true;
			e.printStackTrace();
		} catch (Exception e) {
			erro = true;
			e.printStackTrace();
		}
		
	}

	private void carregarDadosFicha(FichaAvaliacaoPrograma ficha, boolean isHomologacao)
			throws NegocioException {
		ficha.setPreenchimentoFicha(getGenericDao().findByPrimaryKey(FichaAvaliacaoPreenchida.class, ficha.getPreenchimentoFicha().getId()));
		((FichaAvaliacaoPrograma) ficha).setAvaliacaoPrograma(getDao(AvaliacaoProgramaDao.class).findById(((FichaAvaliacaoPrograma) ficha).getAvaliacaoPrograma().getId()));
		
		List<ReconsideracaoDocumento> arquivosAssociados = getGenericDao()
				.findByField(ReconsideracaoDocumento.class, "reconsideracao.id", ficha.getPreenchimentoFicha().getReconsideracao().getId());
		
		List<SituacaoAvaliacaoPrograma> situacoes = getGenericDao()
				.findByField(SituacaoAvaliacaoPrograma.class, "avaliacaoPrograma.id", ((FichaAvaliacaoPrograma) ficha).getAvaliacaoPrograma().getId());
		
		setArquivosReconsideracao(arquivosAssociados);
		
		if(!isHomologacao) {
			for(SituacaoAvaliacaoPrograma sit : situacoes) {
				if(sit.getTipo().getId() == TipoSituacaoAvaliacaoPrograma.RECONSIDERACAO_HOMOLOGADA_PRO_REITORIA)
					((FichaAvaliacaoPrograma) ficha).getAvaliacaoPrograma().setSituacao(sit);
			}
		} else {
			((FichaAvaliacaoPrograma) ficha).getAvaliacaoPrograma().setSituacao(new SituacaoAvaliacaoPrograma());
			((FichaAvaliacaoPrograma) ficha).getAvaliacaoPrograma().getSituacao().setPessoaFisica(getUsuarioLogado().getPessoaFisica());
			((FichaAvaliacaoPrograma) ficha).getAvaliacaoPrograma().getSituacao().setDataCadastro(new Date());
		}
		
		ficha.getPreenchimentoFicha().getReconsideracao().setDocumentos(arquivosAssociados);
	}
	
	private void setArquivosReconsideracao(List<ReconsideracaoDocumento> arquivosAssociados) throws NegocioException {
		try {
			for (ReconsideracaoDocumento d : arquivosAssociados) {
				d.setArquivo(arquivoMBean.getArquivo(d.getIdDocumento()));
			}
		} catch (ServicoDocumentosException e) {
			throw new NegocioException(e.getMessage());
		}
	}
	
	public void realizarDownload() throws Exception {

		getCurrentResponse().setContentType("application/pdf");

		OutputStream out = getCurrentResponse().getOutputStream();

		byte[] buf = new byte[819200];

		try(InputStream is = new FileInputStream(arquivo)) {
			int c = 0;

			while ((c = is.read(buf, 0, buf.length)) > 0) {
				out.write(buf, 0, c);
				out.flush();
			}
		}
		
		String nomeArquivo = "Comprovante de homologação";

		getCurrentResponse().setHeader("Content-Disposition", "attachment; filename=\"" + nomeArquivo + ".pdf\"");

		getFacesContext().responseComplete();
	}

	public Reconsideracao getReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(Reconsideracao reconsideracao) {
		this.reconsideracao = reconsideracao;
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

	public long getTipoDocumento() {
		return tipoDocumento;
	}

	public void setTipoDocumento(long tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}

	public UploadedFile getAnexoDocumento() {
		return anexoDocumento;
	}

	public void setAnexoDocumento(UploadedFile anexoDocumento) {
		this.anexoDocumento = anexoDocumento;
	}

	public boolean isErro() {
		return erro;
	}

	public void setErro(boolean erro) {
		this.erro = erro;
	}

	public boolean isRelatorioPronto() {
		return arquivo != null;
	}

	public void setRelatorioPronto(boolean relatorioPronto) {
		this.relatorioPronto = relatorioPronto;
	}
	
}