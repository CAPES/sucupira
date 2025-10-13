package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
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
import br.gov.capes.arq.util.StringUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoProposta;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorReconsideracao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.pcn.dao.PropostaProgramaDao;
import br.gov.capes.sucupira.pcn.dominio.PropostaPrograma;
import br.gov.capes.sucupira.pcn.dominio.TipoSituacaoProposta;
import br.gov.capes.sucupira.pcn.jsf.ConsultadorProposta;
import br.gov.capes.sucupira.pcn.jsf.ConsultadorPropostaMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por homologar a reconsideração das propostas.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarReconsideracaoMBean extends ProgramaIesMBean<PropostaPrograma> implements ConsultadorProposta{
	
	private final static String HOMOLOGACAO = "/cursos_novos/proposta/formReconsiderar";
	
	private final static String TRANSACAO = "proReitor_reconsideracaoCursosNovos_homologar";
	
	/** Responsável pelas validações de regra de negócio referente a proposta de programa */
	@EJB
	private ProcessadorAvaliacaoHelper processadorAvaliacaoHelper;
	
	/** Responsável pelas validações de regra de negócio referente a proposta de 
	 * cursos novos */
	@EJB
	private ProcessadorReconsideracao processador;
	
	/** Responsável por realizar uma consulta geral de propostas de curso novo */
	@Inject
	private ConsultadorPropostaMBean consultador;
	
	/** Responsável pelas validações de de dados de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Representa as operações de arquivo para anexo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Representa a reconsideração de proposta */
	private Reconsideracao reconsideracao;
	
	/** Indica o anexo de um documento */
	private UploadedFile anexoDocumento;
	
	/** Indica um documento */
	private Arquivo documento;
	
	/** Indica uma lista de documentos */
	private List<Arquivo> documentos;
	
	/** Indica um tipo de documetno */
	private long tipoDocumento;
	
	private FichaAvaliacaoProposta fichaProposta;
	
	/**
	 * Construtor padrão
	 */
	public HomologarReconsideracaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaPrograma();
		reconsideracao = new Reconsideracao();
		fichaProposta = new FichaAvaliacaoProposta();
		
		tipoDocumento = 0;
		anexoDocumento = null;
		documento = null;
		documentos = new ArrayList<Arquivo>();
	}
	
	/**
	 * Responsável por listar as propostas que foram solicitadas reconsideração, e que 
	 * poderão ser homologadas
	 *
	 * @return
	 * @throws Exception 
	 */
	public String listarReconsideracao() throws Exception {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.setConsultador(this);
		consultador.setReconsiderar(true);
		
		consultador.setExibirIes(true);
		consultador.setExibirComboIes(true);
		consultador.setDisabledIes(!variasIes);
		consultador.setCheckIes(!variasIes);
		consultador.setIes(variasIes ? new InstituicaoEnsino() : getIesAtual());
		consultador.setInstituicoesEnsino(getUsuarioLogado().getProReitor().getInstituicoes());
		
		consultador.setExibirAvaliacao(false);
		consultador.setCheckSituacao(true);
		consultador.setDisabledSituacao(true);
		consultador.setSituacao(new TipoSituacaoProposta(TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO));
		
		consultador.setExibeFiltroAreaAvaliacao(false);
		consultador.setExibeResultadoAreaAvaliacao(true);
		consultador.setExibeFiltroAreaAvaliacaoSubmissao(true);
		consultador.setExibeResultadoAreaAvaliacaoSubmissao(true);
		
		return consultador.consultar();
	}
	
	/**
	 * Responsável por iniciar a homologação da reconsideração da proposta
	 * 
	 * @param proposta
	 * @return
	 * @throws Exception
	 */
	public String preReconsiderar(PropostaPrograma proposta) throws Exception{
		checkTransacao(TRANSACAO);
		
		reset();
		iniciarOperacao();
		
		reconsideracao = getDao(ReconsideracaoDao.class).findReconsideracao(proposta);
		
		if (ValidatorUtil.isNotEmpty(reconsideracao)){
		
			fichaProposta = getGenericDao().findByExactField(FichaAvaliacaoProposta.class, "preenchimentoFicha.id", reconsideracao.getPreenchimentoFicha().getId());
			
			if (ValidatorUtil.isNotEmpty(fichaProposta)){
				
				if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(fichaProposta)){
					Date dataSolicitacao = getDao(ReconsideracaoDao.class).findDataSolicitacaoReconsideracao(proposta);
					addMensagemErro("Não é possível homologar a solicitação de reconsideração para a proposta. O prazo máximo para homologação é de " + 
							ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_APCN) + 
							" dia(s) a partir da data de publicação do resultado (Data de Publicação: "+StringUtil.formataData(dataSolicitacao)+").");
					return null;
				}
				
				if (ValidatorUtil.isNotEmpty(reconsideracao)){
					reconsideracao.setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", reconsideracao.getId()));
					recuperarArquivos();
				}
				
				tipoDocumento = TipoDocumento.RECONSIDERACAO_CURSOS_NOVOS;
		
				obj = proposta;
				consultador.visualizar(obj);
				obj = consultador.getObj();
				fichaProposta.setProposta(obj);
			} else {
				addMensagemErro("Não foram encontrados dados suficiente para iniciar o processo de homologação da reconsideração.");
				return null;
			}
		} else {
			addMensagemErro("Não foi encontrada solicitação de reconsideração para o projeto selecionado.");
			return null;
		}
		return redirect(HOMOLOGACAO);
	}
	
	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO);
		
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
		
		consultador.getTiposSituacoes().addAll(TipoSituacaoProposta.getSituacoesReconsideracao());
		
		consultador.setExibeFiltroAreaAvaliacao(false);
		consultador.setExibeResultadoAreaAvaliacao(true);
		consultador.setExibeFiltroAreaAvaliacaoSubmissao(true);
		consultador.setExibeResultadoAreaAvaliacaoSubmissao(true);
		consultador.setReconsideracao(true);
		
		return consultador.redirectConsulta();
	}

	@Override
	public void recuperarDadosProposta() throws DAOException {
		consultador.recuperarDadosProposta(obj);
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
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
		
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(fichaProposta)){
			addMensagemErro("Não é possível homologar a reconsideração para a proposta. O prazo máximo para a homologação é de " + 
					ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_APCN) + 
					" dia(s) a partir da data de publicação do resultado.");
		}
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a homologação da reconsideração da proposta de programa
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String homologar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		processador.homologar(reconsideracao, null);
		
		addMensagemInformacao("A reconsideração da proposta foi homologada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * Responsável por recusar a reconsideração da proposta de programa
	 * 
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public String recusar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);

		if(!validate())
			return null;
		
		processador.recusar(reconsideracao, null);
		
		addMensagemInformacao("A reconsideração da proposta foi recusada com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
	}
	
	/**
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws ServicoDocumentosException 
	 * @throws ArqException 
	 */
	public String retornar() throws ConfiguracaoAmbienteException, ArqException, ServicoDocumentosException {
		checkTransacao(TRANSACAO);

		if(!validate())
			return null;
		
		processador.retornar(reconsideracao, documentos);
		
		addMensagemInformacao("A reconsideração da proposta foi retornada para o Coordenador do Programa com sucesso.");
		
		finalizarOperacao();
		
		return cancelar();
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
			
		processador.adicionarArquivoReconsideracao(reconsideracao, documento, tipoDocumento);

		if (!documentos.contains(documento))
			documentos.add(documento);
		else
			addMensagemErro("Arquivo já inserido anteriormente.");
		
		return null;
	}
	
	/**
	 * Método responsável pela remoção de um documento
	 * 
	 * @param arquivo
	 * @throws Exception
	 */
	public void removerDocumento(Arquivo arquivo) throws Exception{
		if(arquivo != null && !arquivo.isEmpty()){
			/* TODO Método de remoção do processador de documentos da reconsideração*/
			processador.removerArquivoReconsideracao(reconsideracao, arquivo);
			documentos.remove(arquivo);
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
	 * Método responsável pela recuperação de documentos
	 * 
	 * @throws ArqException
	 */
	private void recuperarArquivos() throws ArqException{
		
		for(EntidadeArquivo d : reconsideracao.getArquivos()){
			Arquivo arquivo = null;
			
			try {
				arquivo = arquivoMBean.getArquivo(d.getIdDocumento());
			} catch (Exception e) {
				e.printStackTrace();
				throw new ArqException(e);
			}
			documentos.add(arquivo);
		}
	}
	
	/**
	 * Retorna a quantidade de solicitações de reconsideração de propostas de cursos 
	 * novos pendentes de homomologação pelo pró-reitor
	 * 
	 * @return
	 */
	public long getHomologacoesProReitor() {
		return getDao(PropostaProgramaDao.class).qtdSolicitacoesPropostaCursosNovos(true, getUsuarioLogado().getProReitor().getInstituicoes(), TipoSituacaoProposta.SOLICITADO_RECONSIDERACAO);
	}

	public Reconsideracao getReconsideracao() {
		return reconsideracao;
	}

	public void setReconsideracao(Reconsideracao reconsideracao) {
		this.reconsideracao = reconsideracao;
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

	public FichaAvaliacaoProposta getFichaProposta() {
		return fichaProposta;
	}

	public void setFichaProposta(FichaAvaliacaoProposta fichaProposta) {
		this.fichaProposta = fichaProposta;
	}
	
}