package br.gov.capes.sucupira.qualis.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import org.apache.myfaces.custom.fileupload.UploadedFile;

import br.gov.capes.arq.arquivos.dominio.Arquivo;
import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.TipoDocumento;
import br.gov.capes.sucupira.coletaonline.dominio.TipoProducao;
import br.gov.capes.sucupira.qualis.dao.DocumentoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.EventoClassificacaoDao;
import br.gov.capes.sucupira.qualis.dao.FaseEventoAreaDao;
import br.gov.capes.sucupira.qualis.dominio.DocumentoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.EventoClassificacao;
import br.gov.capes.sucupira.qualis.dominio.HistoricoAlteracaoDocumentoClassificacao;
import br.gov.capes.sucupira.qualis.negocio.ProcessadorDocumentoQualis;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por alterar os documentos dos critérios de avaliação.
 *
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class DocumentoCriteriosAvaliacaoMBean extends SucupiraMBean<DocumentoClassificacao>{
	
	private final static String TRANSACAO = "qualis_criteriosAvaliacao_gerenciar";
	
	private final static String FORM_PUBLICAR = "/gestao_qualis/documentosCriteriosAvaliacao/formDocumentosCriteriosAvaliacao";
	
	private final static String FORM_ALTERAR = "/gestao_qualis/documentosCriteriosAvaliacao/formAlterarDocumentosCriteriosAvaliacao";
	
	private final static String LISTAGEM = "/gestao_qualis/documentosCriteriosAvaliacao/listaDocumentosCriteriosAvaliacao";
	
	private final static String VISUALIZAR = "/gestao_qualis/documentosCriteriosAvaliacao/viewDocumentosCriteriosAvaliacao";
	
	@EJB
	private ProcessadorDocumentoQualis processador;
	
	/** Indica o tipo de produção utilizado na consulta. */
	private TipoProducao tipoProducao;
	
	/** Indica o evento de classificação utilizado na consulta. */
	private EventoClassificacao evento;
	
	/** Indica a área de avaliação utilizada na consulta. */
	private AreaAvaliacao area;
	
	/** Indica se a consulta é pela área de avaliação. */
	private boolean checkArea;
	
	/** Indica os documentos de classificação encontrados na consulta. */
	private List<DocumentoClassificacao> documentos;
	
	private UploadedFile anexoCriteriosAvaliacao;
	
	private Arquivo criteriosAvaliacao;
	
	private String motivoAlteracao;
	
	private boolean publicar;
	
	private List<HistoricoAlteracaoDocumentoClassificacao> historicoDocumentos;
	
	/**
	 * Construtor padrão.
	 */
	public DocumentoCriteriosAvaliacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos.
	 */
	private void reset(){
		obj = new DocumentoClassificacao();
		
		checkArea = false;
		
		tipoProducao = new TipoProducao();
		evento = new EventoClassificacao();
		area = new AreaAvaliacao();
		
		motivoAlteracao = new String();
		publicar = false;
		
		documentos = new ArrayList<DocumentoClassificacao>();
		historicoDocumentos = new ArrayList<HistoricoAlteracaoDocumentoClassificacao>();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por redirecionar para a alteração dos documentos.
	 * 
	 * @return
	 */
	public String iniciar(){
		checkTransacao(TRANSACAO);
		
		reset();
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por realizar a consulta dos documentos de classificação.
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequiredFiltroBusca(tipoProducao, "Tipo de Produção", erros);
		ValidatorUtil.validateRequiredFiltroBusca(evento, "Evento de Classificação", erros);
		
		if(checkArea)
			ValidatorUtil.validateRequiredFiltroBusca(area, "Área de Avaliação", erros);
		
		if(!erros.isEmpty()){
			addMensagens(erros);
			return LISTAGEM;
		}
		
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(documentos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);

		return redirect(LISTAGEM);
	}
	
	@Override
	public void carregarDadosListagem() throws DAOException{
		long idTipoProducao = tipoProducao.getId();
		long idEvento = evento.getId();
		long idTipoDocumento = TipoDocumento.CRITERIOS_AVALIACAO_QUALIS;
		
		long idArea = 0;
		if(checkArea)
			idArea = area.getId();
		
		documentos = getDao(DocumentoClassificacaoDao.class).findGeral(idTipoProducao, idEvento, idArea, idTipoDocumento, getPaginacao());
	}
	
	private void carregaDados(DocumentoClassificacao documento){
		obj = new DocumentoClassificacao();
		criteriosAvaliacao = null;
		motivoAlteracao = new String();
		publicar = false;
		historicoDocumentos = new ArrayList<HistoricoAlteracaoDocumentoClassificacao>();
		
		obj = getGenericDao().findByPrimaryKey(documento);
		
		historicoDocumentos = getDao(DocumentoClassificacaoDao.class).findHistoricoCriteriosAvaliacao(obj.getFaseEventoArea().getId());
		
		for(HistoricoAlteracaoDocumentoClassificacao h : historicoDocumentos){
			if(h.getIdDocumento() == obj.getIdDocumento()){
				h.setPublicado(h.getIdDocumento() == obj.getIdDocumento());
				h.setSelecionado(h.getIdDocumento() == obj.getIdDocumento());
				break;
			}
		}
	}
	
	/**
	 * Responsável por visualizar o histórico de alterações dos critérios de avaliação.
	 * 
	 * @param documento
	 * @return
	 */
	public String visualizar(DocumentoClassificacao documento){
		checkTransacao(TRANSACAO);
		carregaDados(documento);
		return redirect(VISUALIZAR);
	}
	
	/**
	 * Responsável por redirecionar para a página de alteração e publicação do documento de critérios de avaliação.
	 * 
	 * @param documento
	 * @return
	 */
	public String preAlterar(DocumentoClassificacao documento){
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		carregaDados(documento);
		return redirect(FORM_ALTERAR);
	}
	
	/**
	 * Responsável por redirecionar para a página de publicação de um novo documento de critérios de avaliação.
	 * 
	 * @param documento
	 * @return
	 */
	public String preCadastrar(DocumentoClassificacao documento){
		checkTransacao(TRANSACAO);
		iniciarOperacao();
		carregaDados(documento);
		return redirect(FORM_PUBLICAR);
	}
	
	/**
	 * Anexa um documento que representa um critério de avaliação considerado na classificação de veículo.
	 * 
	 * @return
	 * @throws Exception
	 * @throws ArqException
	 */
	public String anexarCriteriosAvaliacao() throws Exception, ArqException{
		if(anexoCriteriosAvaliacao == null){
			addMensagemErro("É necessário informar um arquivo para enviar.");
			return null;
		}
		
		if(!anexoCriteriosAvaliacao.getName().toLowerCase().endsWith("pdf")
			&& !anexoCriteriosAvaliacao.getName().toLowerCase().endsWith("doc")
			&& !anexoCriteriosAvaliacao.getName().toLowerCase().endsWith("docx")){
			addMensagemErro("Não é possível anexar este documento. Extensão inválida.");
			return null;
		}
		
		if(anexoCriteriosAvaliacao.getSize() > 5242880){
			addMensagemErro("Não é possível enviar um arquivo cujo tamanho seja superior a 5MB.");
			return null;
		}
		
		criteriosAvaliacao = new Arquivo(anexoCriteriosAvaliacao);
		
		return null;
	}
	
	/**
	 * Remove um documento anexado que representa o critério de avaliação.
	 * 
	 * @throws DAOException 
	 */
	public void removerCriteriosAvaliacao(){
		criteriosAvaliacao = null;
	}
	
	/**
	 * Responsável por voltar para a listagem.
	 * 
	 */
	public String voltar(){
		return redirect(LISTAGEM);
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos.
	 * 
	 * @return
	 */
	private boolean validate(){
		erros = new ListaMensagens();
		
		ValidatorUtil.validateRequired(criteriosAvaliacao, "Critérios de Avaliação ", erros);
		ValidatorUtil.validateRequired(motivoAlteracao, "Motivo da Alteração", erros);
		ValidatorUtil.validateMaxCaracteres(motivoAlteracao, 4000, "Motivo da Alteração", erros);
		
		if(!erros.isEmpty())
			addMensagens(erros);
		
		return erros.isEmpty();
	}
	
	/**
	 * Responsável por cadastrar um novo documento de critérios de avaliação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String cadastrar() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			if(!validate())
				return null;
			
			processador.cadastrarCriteriosAvaliacao(obj.getFaseEventoArea(), criteriosAvaliacao, motivoAlteracao, obj.getId(), publicar);
			
			if(publicar)
				addMensagemInformacao("Documento de Critérios de Avaliação foi publicado com sucesso.");
			else
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Documento de Critérios de Avaliação");
			
			finalizarOperacao();
			
			reset();
			
			return redirect(LISTAGEM);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por alterar um documento de critérios de avaliação.
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String alterar() throws Exception{
		try {
			checkTransacao(TRANSACAO);
			
			boolean naoExisteSelecionado = true;
			for(HistoricoAlteracaoDocumentoClassificacao h : historicoDocumentos){
				if(h.isSelecionado())
					naoExisteSelecionado = false;
			}
			
			if(naoExisteSelecionado){
				addMensagemErro("É necessário selecionar um documento de critérios de avaliação para realizar a publicação.");
				return null;
			}
			
			processador.alterarCriteriosAvaliacao(obj, historicoDocumentos);
			
			addMensagemInformacao("Documento de Critérios de Avaliação foi alterado e publicado com sucesso.");
			
			finalizarOperacao();
			
			reset();
			
			return redirect(LISTAGEM);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public boolean isExisteCriteriosAvaliacao(){
		return criteriosAvaliacao != null && !criteriosAvaliacao.getNome().isEmpty();
	}
	
	/**
	 * Responsável por recuperar todos os eventos de classificação.
	 * 
	 * @return
	 */
	public Collection<SelectItem> getEventos(){
		if(ValidatorUtil.isNotEmpty(tipoProducao))
			return toSelectItens(getDao(EventoClassificacaoDao.class).findEventosPublico(tipoProducao.getId()), "id", "nome");
		else
			return toSelectItens(new ArrayList<EventoClassificacao>(), "id", "nome");
	}
	
	/**
	 * Responsável por recuperar todas as áreas de avaliação de um evento de classificação.
	 * 
	 * @return
	 */
	public Collection<SelectItem> getAreasAvaliacao(){
		if(ValidatorUtil.isNotEmpty(evento))
			return toSelectItens(getDao(FaseEventoAreaDao.class).findAreasByEvento(evento.getId()), "id", "nome");
		else
			return toSelectItens(new ArrayList<AreaAvaliacao>(), "id", "nome");
	}

	public TipoProducao getTipoProducao() {
		return tipoProducao;
	}

	public void setTipoProducao(TipoProducao tipoProducao) {
		this.tipoProducao = tipoProducao;
	}

	public EventoClassificacao getEvento() {
		return evento;
	}

	public void setEvento(EventoClassificacao evento) {
		this.evento = evento;
	}

	public AreaAvaliacao getArea() {
		return area;
	}

	public void setArea(AreaAvaliacao area) {
		this.area = area;
	}

	public boolean isCheckArea() {
		return checkArea;
	}

	public void setCheckArea(boolean checkArea) {
		this.checkArea = checkArea;
	}

	public List<DocumentoClassificacao> getDocumentos() {
		return documentos;
	}

	public void setDocumentos(List<DocumentoClassificacao> documentos) {
		this.documentos = documentos;
	}

	public UploadedFile getAnexoCriteriosAvaliacao() {
		return anexoCriteriosAvaliacao;
	}

	public void setAnexoCriteriosAvaliacao(UploadedFile anexoCriteriosAvaliacao) {
		this.anexoCriteriosAvaliacao = anexoCriteriosAvaliacao;
	}

	public Arquivo getCriteriosAvaliacao() {
		return criteriosAvaliacao;
	}

	public void setCriteriosAvaliacao(Arquivo criteriosAvaliacao) {
		this.criteriosAvaliacao = criteriosAvaliacao;
	}

	public String getMotivoAlteracao() {
		return motivoAlteracao;
	}

	public void setMotivoAlteracao(String motivoAlteracao) {
		this.motivoAlteracao = motivoAlteracao;
	}
	
	public int getTamanhoMotivoAlteracao(){
		return motivoAlteracao.replaceAll("\r", "").length();
	}

	public boolean isPublicar() {
		return publicar;
	}

	public void setPublicar(boolean publicar) {
		this.publicar = publicar;
	}

	public List<HistoricoAlteracaoDocumentoClassificacao> getHistoricoDocumentos() {
		return historicoDocumentos;
	}

	public void setHistoricoDocumentos(List<HistoricoAlteracaoDocumentoClassificacao> historicoDocumentos) {
		this.historicoDocumentos = historicoDocumentos;
	}
	
}