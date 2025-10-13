package br.gov.capes.sucupira.avaliacao.jsf;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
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
import br.gov.capes.comum.ppg_avaliacao.adapter.dominio.ParametrosGeraisAvaliacaoAdapter;
import br.gov.capes.corporativo.dominio.InstituicaoEnsino;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.avaliacao.dao.ReconsideracaoDao;
import br.gov.capes.sucupira.avaliacao.dominio.FichaAvaliacaoMinterDinter;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;
import br.gov.capes.sucupira.avaliacao.dominio.ReconsideracaoDocumento;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorReconsideracao;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametroAvaliacaoHelper;
import br.gov.capes.sucupira.avaliacao.parametrizacao.ParametrosGeraisAvaliacao;
import br.gov.capes.sucupira.coletaonline.jsf.ProgramaIesMBean;
import br.gov.capes.sucupira.minter_dinter.dao.PropostaMinterDinterDao;
import br.gov.capes.sucupira.minter_dinter.dominio.PropostaMinterDinter;
import br.gov.capes.sucupira.minter_dinter.dominio.TipoSituacaoProjeto;
import br.gov.capes.sucupira.minter_dinter.jsf.ConsultadorMinterDinter;
import br.gov.capes.sucupira.minter_dinter.jsf.ConsultadorPropostaMinterDinterMBean;
import br.gov.capes.sucupirabase.jsf.componente.ConfirmacaoCpfSenha;

/**
 * Responsável por homologar a reconsideração das propostas de minter/dinter.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class HomologarReconsideracaoMinterDinterMBean extends ProgramaIesMBean<PropostaMinterDinter> implements ConsultadorMinterDinter{
	
	private final static String HOMOLOGACAO = "/gestao_minter_dinter/proposta/formReconsiderar";
	
	private final static String TRANSACAO = "proReitor_reconsideracaoMinterDinter_homologar";
	
	/** Responsável por realizar as validações de regra de negócio referente ao helper de
	 * avaliação */
	@EJB
	private ProcessadorAvaliacaoHelper processadorAvaliacaoHelper;
	
	/** Responsável pelas validações de regra proposta de minter/dinter */
	@EJB
	private ProcessadorReconsideracao processador;
	
	/** Responsável por realizar uma consulta geral de propostas de minter/dinter */
	@Inject
	private ConsultadorPropostaMinterDinterMBean consultador;
	
	/** Responsável pelas validações de CPF e senha */
	@Inject
	private ConfirmacaoCpfSenha confirm;
	
	/** Responsável pelo arquivo em anexo */
	@Inject
	private ArquivoMBean arquivoMBean;
	
	/** Responsável pela reconsideração de proposta */
	private Reconsideracao reconsideracao;
	
	/** Indica o anexo de um documento */
	private UploadedFile anexoDocumento;
	
	/** Indica um documento */
	private Arquivo documento;
	
	/** Indica uma lista de documentos */
	private List<Arquivo> documentos;
	
	/** Indica um tipo de documento */
	private long tipoDocumento;
	
	private FichaAvaliacaoMinterDinter fichaMinterDinter;
	
	/**
	 * Construtor padrão
	 */
	public HomologarReconsideracaoMinterDinterMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new PropostaMinterDinter();
		reconsideracao = new Reconsideracao();
		fichaMinterDinter = new FichaAvaliacaoMinterDinter();
		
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
	 * @throws NegocioException 
	 */
	public String listarReconsideracao() throws NegocioException, DAOException {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		
		consultador.setConsultador(this);
		consultador.setOperacao(true);
		consultador.setTextoOperacao("Homologar");
		
		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.getObj().setIesPromotora(variasIes ? new InstituicaoEnsino() : getUsuarioLogado().getIes());
		consultador.setCheckIesPromotora(!variasIes);
		consultador.setExibirComboIesPromotora(variasIes);
		consultador.setDisabledIesPromotora(!variasIes);
		consultador.setInstituicoesEnsinoPromotora(getUsuarioLogado().getProReitor().getInstituicoes());
		consultador.setExibirIes(true);
		
		consultador.setExibirAvaliacao(false);
		consultador.setCheckSituacao(true);
		consultador.setDisabledSituacao(true);
		consultador.setSituacao(new TipoSituacaoProjeto(TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO));
		consultador.setNrMaximoDiasReconsideracao(ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacaoAdapter.NR_DIAS_RECONSIDERACAO_MINTER_DINTER));
		
		return consultador.consultar();
	}
	
	/**
	 * Responsável por iniciar a homologação da reconsideração da proposta minter/dinter
	 * 
	 * @param proposta
	 * @return
	 * @throws DAOException 
	 * @throws NegocioException 
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ArqException 
	 * @throws Exception
	 */
	public String preReconsiderar() throws NegocioException, DAOException{
		checkTransacao(TRANSACAO);
		
		reset();
		iniciarOperacao();
		
		ListaMensagens erros = new ListaMensagens();
		
		reconsideracao = getDao(ReconsideracaoDao.class).findReconsideracao(consultador.getObj());

		if (ValidatorUtil.isNotEmpty(reconsideracao)){
			
			fichaMinterDinter = getGenericDao().findByExactField(FichaAvaliacaoMinterDinter.class, "preenchimentoFicha.id", reconsideracao.getPreenchimentoFicha().getId());
			
			if (ValidatorUtil.isNotEmpty(fichaMinterDinter)) {
				
				if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(fichaMinterDinter)){
					Date dataSolicitacao = getDao(ReconsideracaoDao.class).findDataSolicitacaoReconsideracao(fichaMinterDinter.getPreenchimentoFicha());
					erros.addErro("Não é possível homologar a solicitação de reconsideração para o projeto. O prazo máximo para homologação é de " +
								ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_MINTER_DINTER) + 
								" dia(s) a partir da data de publicação do resultado (Data de Publicação: "+StringUtil.formataData(dataSolicitacao)+").");
				}
			
			} else {
				erros.addErro("Não foram encontrados dados suficiente para iniciar o processo de homologação da reconsideração.");
			}
		} else {
			erros.addErro("Não foi encontrada solicitação de reconsideração para o projeto selecionado.");
		}
		
		reconsideracao.setDocumentos(getGenericDao().findByField(ReconsideracaoDocumento.class, "reconsideracao.id", reconsideracao.getId()));
		try {
			recuperarArquivos();
		} catch (ServicoDocumentosException e) {
			addMensagemErro("Ocorreu um erro ao recuperar os documento associados a solicitação.");
		}
		
		if (!erros.isEmpty()){
			addMensagens(erros);
			return listarReconsideracao();
		}
		
		obj = consultador.getObj();
		consultador.setObjView(obj);
		fichaMinterDinter.setProposta(obj);
		tipoDocumento = TipoDocumento.RECONSIDERACAO_MINTER_DINTER;
		
		return redirect(HOMOLOGACAO);
	}

	@Override
	public String iniciarConsulta() throws Exception {
		checkTransacao(TRANSACAO);
		
		consultador.reset();
		
		consultador.setExibirAvaliacao(false);

		boolean variasIes = getUsuarioLogado().getProReitor().getInstituicoes().size() > 1;
		
		consultador.getObj().setIesPromotora(variasIes ? new InstituicaoEnsino() : getUsuarioLogado().getIes());
		consultador.setCheckIesPromotora(!variasIes);
		consultador.setExibirComboIesPromotora(variasIes);
		consultador.setDisabledIesPromotora(!variasIes);
		consultador.setInstituicoesEnsinoPromotora(getUsuarioLogado().getProReitor().getInstituicoes());
		consultador.setExibirIes(true);
		consultador.setConsultador(this);
		
		consultador.getSituacoes().clear();
		consultador.getSituacoes().addAll(TipoSituacaoProjeto.getSituacoesReconsideracao());
		
		return consultador.consultar();
	}

	@Override
	public void recuperarDadosProposta() throws DAOException, NegocioException {
		
	}

	@Override
	public String finalizarConsulta() throws ArqException {
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		return preReconsiderar();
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
		
		if(!processadorAvaliacaoHelper.isPeriodoReconsideracao(fichaMinterDinter)){
			addMensagemErro("Não é possível homologar a reconsideração para a proposta. O prazo máximo para a homologação é de " + 
					ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacao.NR_DIAS_RECONSIDERACAO_MINTER_DINTER) + 
					" dia(s) a partir da data de publicação do resultado.");
		}
		
		confirm.validate(lista);
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Responsável por realizar a homologação da reconsideração da proposta de minter/dinter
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
	 * Responsável por recusar a reconsideração da proposta de minter/dinter.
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
	 * Verifica a existência de documento
	 * 
	 * @return
	 */
	public boolean isExisteDocumento(){
		return documento != null && !documento.getNome().isEmpty();
	}
	
	/**
	 * Verifica a existência de Documentos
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
	 * Método responsável pela recuperação de documentos
	 * 
	 * @throws ArqException
	 * @throws ServicoDocumentosException 
	 */
	private void recuperarArquivos() throws ServicoDocumentosException {
		
		for(EntidadeArquivo d : reconsideracao.getArquivos()){
			documentos.add(arquivoMBean.getArquivo(d.getIdDocumento()));
		}
	}
	
	/**
	 * Retorna a quantidade de solicitações de reconsideração de propostas de minter/dinter pendentes de homomologação pelo pró-reitor.
	 * 
	 * @return
	 */
	public long getHomologacoesProReitor() throws DAOException {
		return getDao(PropostaMinterDinterDao.class).qtdPropostaIesBySituacaoComFiltro(
				Arrays.asList(getUsuarioLogado().getIes()),
				TipoSituacaoProjeto.SOLICITADO_RECONSIDERACAO,
				ParametroAvaliacaoHelper.getInstance().getParametroInt(ParametrosGeraisAvaliacaoAdapter.NR_DIAS_RECONSIDERACAO_MINTER_DINTER));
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

	public FichaAvaliacaoMinterDinter getFichaMinterDinter() {
		return fichaMinterDinter;
	}

	public void setFichaMinterDinter(FichaAvaliacaoMinterDinter fichaMinterDinter) {
		this.fichaMinterDinter = fichaMinterDinter;
	}
	
}