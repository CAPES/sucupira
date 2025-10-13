package br.gov.capes.sucupira.gestaoppg.jsf;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaAvaliacaoDao;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dao.CorreioEletronicoDao;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.corporativo.dominio.AreaAvaliacaoConhecimento;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.CorreioEletronico;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.corporativo.negocio.ProcessadorAreaAvaliacao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve área de avaliação
 * 
 * @author Thalisson Muriel
 *
 */
@Named("areaAvaliacaoMBean")
@SessionScoped
public class AreaAvaliacaoMBean extends SucupiraMBean<AreaAvaliacao> {
	
	public final static String INDEX = "/gestaoppg/index";
	
	public final static String CADASTRAR = "/gestaoppg/areaAvaliacao/formAreaAvaliacao";
	
	public final static String LISTAGEM = "/gestaoppg/areaAvaliacao/listaAreaAvaliacao";
	
	public final static String LISTAGEM_NOVO_PORTAL = "/gestaoppg/areaAvaliacao";
	
	public final static String VIEW = "/gestaoppg/areaAvaliacao/viewAreaAvaliacao";
	
	/** Associa a entidade AreaAvaliacaoDao a entidade 
	 * AreaAvaliacaoMBean */
	@Inject
	private AreaAvaliacaoDao dao;
	
	/** Associa a entidade AreaConhecimentoDao a entidade 
	 * AreaAvaliacaoMBean */
	@Inject
	private AreaConhecimentoDao daoAreaConhecimento;
	
	/** Associa a entidade ProcessadorAreaAvaliacao a entidade
	 * AreaAvaliacaoMBean */
	@EJB
	private ProcessadorAreaAvaliacao processador;
	
	/** Associa a entidae ArvoreAreaConhecimento a entidade 
	 * AreaAvaliacaoMBean */
	@Inject
	private ArvoreAreaConhecimento arvore;
	
	/** Utilizado na seleção da área de conhecimento da árvore */
	private AreaConhecimento areaConhecimento;
	
	/** Indica as áreas encontradas na consulta */
	private List<AreaAvaliacao> areas;
	
	/** Utilizado para auxiliar na consulta */
	private AreaAvaliacao areaAvaliacao;
	
	/** Indica se a consulta é pela área de avaliação */
	private boolean checkAreaAvaliacao;
	
	/** Indica se a consulta é pela área de conhecimento */
	private boolean checkAreaConhecimento;
	
	/** Indica se a consulta é pelo período de vigência */
	private boolean checkPeriodo;
	
	/** Lista as Áreas de Avaliação de Conhecimento */
	private List<AreaAvaliacaoConhecimento> areasConhecimentosExcluidas;
	
	protected DataModel<AreaAvaliacaoConhecimento> modelAreaConhecimento;
	
	private String areaAvaliacaoConsulta;
	private Long idAreaConhecimento;
	
	/**
	 * Construtor padrão
	 */
	public AreaAvaliacaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new AreaAvaliacao();
		obj.setAreasConhecimento(new ArrayList<AreaAvaliacaoConhecimento>());
		areaConhecimento = new AreaConhecimento();
		areaAvaliacao = new AreaAvaliacao();
		
		areas = new ArrayList<AreaAvaliacao>();
		model = new ListDataModel<AreaAvaliacao>(areas);
		
		modelAreaConhecimento = new ListDataModel<AreaAvaliacaoConhecimento>((List<AreaAvaliacaoConhecimento>)obj.getAreasConhecimento());
		
		checkAreaAvaliacao = false;
		checkAreaConhecimento = false;
		checkPeriodo = false;
		
		areasConhecimentosExcluidas = new ArrayList<AreaAvaliacaoConhecimento>();
		
		areaAvaliacaoConsulta = null;
		idAreaConhecimento = null;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por recuperar as grandes áreas de conhecimento
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getGrandeAreas() throws Exception {
		return toSelectItens(daoAreaConhecimento.findByTipo(TipoAreaConhecimento.GRANDE_AREA, ParametroHelper.getInstance().getParametroLongArray(ParametrosGerais.DADOS_NAO_EXIBIDOS_ARVORE_CONHECIMENTO)), "id", "nome");
	}
	
	/**
	 * Autocomplete das áreas de avaliação
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocomplete(String codigoNome) throws Exception {
		return toSelectItens(dao.findProjetadoByNomeCodigoTipo(codigoNome), "id", "nome");
	}
	
	/**
	 * Responsável por inicializar o cadastro de uma área de avaliação
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preCadastrar() throws DAOException{
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar");
		iniciarOperacao();
		reset();
		arvore.reset();
		return CADASTRAR;
	}
	
	/**
	 * Autocomplete das áres de conhecimento
	 * 
	 * @param event
	 * @return
	 */
	public Collection<AreaConhecimento> autocompleteAreasConhecimento(Object event){
		String codigoNome = event.toString();
		Collection<AreaConhecimento> areas = daoAreaConhecimento.findByNomeCodigoTipo(codigoNome, null, false);
		return areas;
	}
	
	/**
	 * Responsável por adicionar uma área de conhecimento
	 * 
	 * @param e
	 * @throws Exception
	 */
	public void addAreaConhecimento(AjaxBehaviorEvent e) throws Exception{
		if(ValidatorUtil.isEmpty(arvore.getAreaSelecionada()) || 
				arvore.getAreaSelecionada().getNome().isEmpty()){
			addMensagemErroAjax("Selecione uma Área de conhecimento.", e.getComponent().getClientId());
			return;
		}
		
		AreaAvaliacaoConhecimento a = new AreaAvaliacaoConhecimento();
		a.setAreaConhecimento(getGenericDao().findByPrimaryKey(arvore.getAreaSelecionada()));
		
		for(AreaAvaliacaoConhecimento area : obj.getAreasConhecimento()){
			if(area.getAreaConhecimento().getId() == a.getAreaConhecimento().getId() || 
				area.getAreaConhecimento().getCodigo() == a.getAreaConhecimento().getCodigo()){
				addMensagemErroAjax("Área de conhecimento já está associada a esta área de avaliação.", e.getComponent().getClientId());
				return;
			}
		}
		
		if(dao.existeAreaConhecimentoAssociada(obj.getId(), a.getAreaConhecimento().getId())){
			addMensagemErroAjax("A área de conhecimento " + a.getAreaConhecimento().getNome() +
					" já está associada a outra área de avaliação.", e.getComponent().getClientId());
			return;
		}
		
		obj.getAreasConhecimento().add(a);
		arvore.setAreaSelecionada(new AreaConhecimento());
	}
	
	/**
	 * Responsável por remover uma área de conhecimento adicionada
	 * 
	 */
	public void removerAreaConhecimento(){
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar");
		if(obj.getId() > 0){
			if(obj.getAreasConhecimentoRemovidas() == null)
				obj.setAreasConhecimentoRemovidas(new ArrayList<AreaAvaliacaoConhecimento>());
			obj.getAreasConhecimentoRemovidas().add(modelAreaConhecimento.getRowData());
		}
		obj.getAreasConhecimento().remove(modelAreaConhecimento.getRowData());
	}
	
	/**
	 * Cadastra uma área de avaliação
	 * 
	 * @return
	 */
	public String cadastrar() throws Exception{
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar");
		try {
			if(!validate())
				return null;
			
			obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			processador.cadastrar(obj);
			
			finalizarOperacao();
			
			addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Área de Avaliação");
			
			return cancelar();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Nome", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getNome(), 80, "Nome", lista);
		ValidatorUtil.validateRequired(obj.getEmail(), "E-mail", lista);
		ValidatorUtil.validateEmail(obj.getEmail(), lista);
		
		ValidatorUtil.validateMaxCaracteres(obj.getEmail(), 120, "E-mail", lista);
		
		if(obj.getAreasConhecimento() == null || obj.getAreasConhecimento().isEmpty())
			lista.addErro("É necessário informar ao menos uma Área de Conhecimento.");
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por redirecionar para a página de listagem
	 * 
	 * @return
	 * @throws IOException 
	 */
	public String listar() throws IOException{
		
		if (isAcessoNovoPortalHabilitado()) {
			redirectNovoPortalSucupira(LISTAGEM_NOVO_PORTAL);
		    return null;
		}
		
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar", "gestaoppg_areaAvaliacao_listarVisualizar");
		reset();
		return LISTAGEM;
	}
	
	/**
	 * Responsável por realizar a consulta das áreas de avaliação
	 * 
	 * @return
	 */
	public String consultar(){
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar", "gestaoppg_areaAvaliacao_listarVisualizar");
		
		areaAvaliacaoConsulta = null;
		idAreaConhecimento = null;
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkAreaAvaliacao){
			ValidatorUtil.validateRequiredFiltroBusca(areaAvaliacao.getNome(), "Área de Avaliação", lista);
			areaAvaliacaoConsulta = areaAvaliacao.getNome().trim();
		}

		if(checkAreaConhecimento){
			ValidatorUtil.validateRequiredFiltroBusca(areaConhecimento, "Área de Conhecimento", lista);
			idAreaConhecimento = areaConhecimento.getId();
		}
		
		addMensagens(lista);

		if(!lista.isEmpty())
			return null;
		
		carregarDadosListagem();

		if(areas.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	public void carregarDadosListagem(){
		areas = dao.findGeral(areaAvaliacaoConsulta, idAreaConhecimento, getPaginacao());
		model = new ListDataModel<AreaAvaliacao>(areas);
	}
	
	/**
	 * Responsável por visualizar uma área de avaliação
	 * 
	 * @return
	 */
	public void visualizar() throws Exception{
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar", "gestaoppg_areaAvaliacao_listarVisualizar");

		long idAreaAvaliacao = getParameterLong("idAreaAvaliacao");
		
		obj = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, idAreaAvaliacao);
		
		if(!ValidatorUtil.isEmpty(obj.getCoordenador())){
			CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getCoordenador().getId());
			if(!ValidatorUtil.isEmpty(email))
				obj.getCoordenador().setEmail(email.getDsCorreioEletronico()); 
		}
		
		if(!ValidatorUtil.isEmpty(obj.getAdjunto())){
			CorreioEletronico email = getDao(CorreioEletronicoDao.class).findCorreioEletronicoByPessoa(obj.getAdjunto().getId());
			if(!ValidatorUtil.isEmpty(email))
				obj.getAdjunto().setEmail(email.getDsCorreioEletronico());
		}
		
		obj.setAreasConhecimento(dao.findAreasAvaliacaoConhecimento(obj.getId()));
		modelAreaConhecimento = new ListDataModel<AreaAvaliacaoConhecimento>((List<AreaAvaliacaoConhecimento>)obj.getAreasConhecimento());
	
		areasConhecimentosExcluidas = dao.findAreasAvaliacaoConhecimentoExcluidas(obj.getId());
	}
	
	/**
	 * Responsável por recuperar a área de avaliação que será alterada
	 * 
	 * @return
	 */
	public String preAlterar() throws Exception{
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar");
		iniciarOperacao();
		obj = model.getRowData();
		obj = getGenericDao().findByPrimaryKey(AreaAvaliacao.class, obj.getId());
		obj.setAreasConhecimento(dao.findAreasAvaliacaoConhecimento(obj.getId()));
		modelAreaConhecimento = new ListDataModel<AreaAvaliacaoConhecimento>((List<AreaAvaliacaoConhecimento>)obj.getAreasConhecimento());
		arvore.reset();
		return CADASTRAR;
	}
	
	/**
	 * Responsável por alterar uma área de avaliação
	 * 
	 * @return
	 */
	public String alterar() throws Exception{
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar");
		try {
			if(!validate())
				return null;
			
			obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			processador.alterar(obj);
			
			finalizarOperacao();
			
			addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Área de Avaliação");
			
			consultar();
			
			return redirect(LISTAGEM);
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Responsável por remover uma área de conhecimento
	 * 
	 * @return
	 */
	/*public String remover() throws Exception{
		checkTransacao("gestaoppg.areaAvaliacao.gerenciar");
		try {
			obj = model.getRowData();
			
			if( calendarioAreaAvaliacaoDao.existeCalendarioAssociadoAreaAvaliacao(obj.getId())) {
				addMensagemErro("Não é possível remover uma área de avaliação associada a um calendário.");
				return null;
			} 
			
			obj.setDsUsuarioUltimaAlteracao(getUsuarioLogado().getLogin());
			
			List<Programa> programas = getDao(AreaAvaliacaoDao.class).findDependenciaPrograma(obj.getId());
					
			for(Programa p : programas){
				if(p.getSituacaoPrograma().getTipoSituacao().getId() == TipoSituacao.EM_FUNCIONAMENTO){
					addMensagemErro("Não foi possível remover a área de avaliação, pois ela possui referências de programas associadas.");
					return null;
				}
			}

			processador.remover(obj);
			
			areas.remove(obj);
			
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Área de Avaliação");
			
			return voltarListagem();
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}*/
	
	public void recuperarArea(){
		arvore.getAreaSelecionada();
	}
	
	/**
	 * Cancela o cadastro de uma área de avaliação
	 * 
	 * @return
	 */
	public String cancelar(){
		reset();
		return redirect(INDEX);
	}
	
	/**
	 * Responsável por voltar para a página de listagem
	 * 
	 * @return
	 */
	public String voltarListagem(){
		obj = new AreaAvaliacao();
		return LISTAGEM;
	}

	/**
	 * Recupera todas as áreas de avaliação ativas
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getAreasAvaliacao() {
		return toSelectItens(getDao(AreaAvaliacaoDao.class).findAllAtivos(), "id", "nome");
	}
	
	public AreaConhecimento getAreaConhecimento() {
		return areaConhecimento;
	}

	public void setAreaConhecimento(AreaConhecimento areaConhecimento) {
		this.areaConhecimento = areaConhecimento;
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public void setArvore(ArvoreAreaConhecimento arvore) {
		this.arvore = arvore;
	}

	public AreaAvaliacao getAreaAvaliacao() {
		return areaAvaliacao;
	}

	public void setAreaAvaliacao(AreaAvaliacao areaAvaliacao) {
		this.areaAvaliacao = areaAvaliacao;
	}

	public boolean isCheckAreaAvaliacao() {
		return checkAreaAvaliacao;
	}

	public void setCheckAreaAvaliacao(boolean checkAreaAvaliacao) {
		this.checkAreaAvaliacao = checkAreaAvaliacao;
	}

	public boolean isCheckAreaConhecimento() {
		return checkAreaConhecimento;
	}

	public void setCheckAreaConhecimento(boolean checkAreaConhecimento) {
		this.checkAreaConhecimento = checkAreaConhecimento;
	}

	public boolean isCheckPeriodo() {
		return checkPeriodo;
	}

	public void setCheckPeriodo(boolean checkPeriodo) {
		this.checkPeriodo = checkPeriodo;
	}

	public DataModel<AreaAvaliacaoConhecimento> getModelAreaConhecimento() {
		return modelAreaConhecimento;
	}

	public void setModelAreaConhecimento(
			DataModel<AreaAvaliacaoConhecimento> modelAreaConhecimento) {
		this.modelAreaConhecimento = modelAreaConhecimento;
	}

	public List<AreaAvaliacaoConhecimento> getAreasConhecimentosExcluidas() {
		return areasConhecimentosExcluidas;
	}

	public void setAreasConhecimentosExcluidas(
			List<AreaAvaliacaoConhecimento> areasConhecimentosExcluidas) {
		this.areasConhecimentosExcluidas = areasConhecimentosExcluidas;
	}

}
