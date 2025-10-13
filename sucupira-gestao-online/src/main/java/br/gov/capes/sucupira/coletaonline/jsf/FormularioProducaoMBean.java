package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.omnifaces.cdi.ViewScoped;
import org.richfaces.event.DropEvent;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import br.gov.capes.arq.componente.dominio.OrdemItemListagem;
import br.gov.capes.arq.componente.jsf.ControladorOrdemItensListagem;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dominio.AreaAvaliacao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemDao;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioProducaoArea;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioProducao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorFormularioProducao;
import br.gov.capes.sucupira.coletaonline.validador.FormularioProducaoValidador;
import br.gov.capes.sucupira.coletaonline.validador.FormularioProducaoValidador.MensagemNegocioItemFormulario;
import br.gov.capes.sucupira.lattes.jsf.FormularioHelper;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve Formulário de Produção
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@ViewScoped
public class FormularioProducaoMBean extends SucupiraMBean<FormularioProducao> implements Converter {
	
	private static final long serialVersionUID = -4152549483492646985L;

	private static final String TRANSACAO_GERENCIAR = "coletaOnline.formularioProducao.gerenciar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "coletaOnline_formularioProducao_ListarVisualizar";
	
	public final static String CADASTRAR = "/coleta_online/formularioProducao/formularioProducao";
	
	public final static String LISTAGEM = "/coleta_online/formularioProducao/listaFormularioProducao";
	
	/** Responsável pelas validações de regras de negócio referentes ao formulário de produção */
	@EJB
	private ProcessadorFormularioProducao processador;

	@Inject
	private ControladorOrdemItensListagem<ItemFormularioProducao> controladorOrdenacao;
	
	@Inject
	private FormularioProducaoValidador validador;
	
	private Cache<Long, TipoDadoItemFormulario> cacheTipoDado;
	
	private Cache<Long, ListaValorItem> cacheListaValor;
	
	/** Indica se a consulta é pelo nome do projeto do formulário de produção */
	private boolean checkFormulario;
	
	/** Utilizado para auxiliar na consulta */
	private String nome;
	
	/** Indica se a consulta é pela situação */
	private boolean checkSituacao;
	
	/** Indica a situação do formulário utilizado na consulta. */
	private boolean situacao;
	
	private String nomeConsulta;
	
	private Boolean situacaoConsulta;
	
	/** Indica os formulários encontrados na consulta */
	private List<FormularioProducao> formularios;
	
	/** Indica um item que poderá ser adicionado ao formulário */
	private ItemFormularioProducao item;
	
	private ItemFormularioProducao itemFormularioCondicional;
	
	private boolean checkCondicional;
	
	private String itemSelecionado;

	/** Representa o modelo dos itens no formulário de produção */
	private DataModel<ItemFormularioProducao> modelItens;
	
	private List<AreaAvaliacao> areas;
	
	private AreaAvaliacao areaAdicionar;
	
	private FormularioProducao formularioCopia;
	
	@PostConstruct
	public void init() throws DAOException{
		reset();
		
		if (isExisteParametro("operacao")) {
			
			if (getParameter("operacao").equalsIgnoreCase("cadastro")) {
				checkTransacao(TRANSACAO_GERENCIAR);
				
				obj = new FormularioProducao();
				item = new ItemFormularioProducao();
				itemFormularioCondicional = new ItemFormularioProducao();
				
			} else if (getParameter("operacao").equalsIgnoreCase("alteracao") && isExisteParametro("formulario")) {
				checkTransacao(TRANSACAO_GERENCIAR);
				getGenericDao().checkExitencia(FormularioProducao.class, getParameterLong("formulario"));
				
				obj = getGenericDao().findByPrimaryKey(FormularioProducao.class, getParameterLong("formulario"));
				
				List<FormularioProducaoArea> formAreas = getGenericDao().findByField(FormularioProducaoArea.class, "formulario.id", obj.getId());
				areas = new ArrayList<AreaAvaliacao>();
				for (FormularioProducaoArea formArea : formAreas)
					areas.add(formArea.getArea());
				
				List<ItemFormularioProducao> itens = getDao(FormularioProducaoDao.class).findItens(obj.getId());
				
				Collections.sort(itens);
				
				for (ItemFormularioProducao i : itens) {
					controladorOrdenacao.adicionaItem(i);
				}
				
			} else if (getParameter("operacao").equalsIgnoreCase("visualizacao") && isExisteParametro("formulario")) {
				checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
				getGenericDao().checkExitencia(FormularioProducao.class, getParameterLong("formulario"));
				
				objView = getGenericDao().findByPrimaryKey(FormularioProducao.class, getParameterLong("formulario"));
				objView.setItens(getDao(FormularioProducaoDao.class).findItens(objView.getId()));
				
				List<FormularioProducaoArea> formAreas = getGenericDao().findByField(FormularioProducaoArea.class, "formulario.id", objView.getId());
				areas = new ArrayList<AreaAvaliacao>();
				for (FormularioProducaoArea formArea : formAreas)
					areas.add(formArea.getArea());
			} 
		} else {
			consultar();
		}
		
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new FormularioProducao();
		nome = null;
		situacao = false;
		
		checkFormulario = false;
		checkSituacao = false;
		
		resetItens();
		
		areaAdicionar = new AreaAvaliacao();
		areas = new ArrayList<AreaAvaliacao>();
		
		formularioCopia = new FormularioProducao();
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	private void resetItens() {
		
		formularios = new ArrayList<FormularioProducao>();
		model = new ListDataModel<FormularioProducao>(formularios);
		
		item = new ItemFormularioProducao();
		itemFormularioCondicional = new ItemFormularioProducao();
		
		modelItens = new ListDataModel<ItemFormularioProducao>((List<ItemFormularioProducao>)obj.getItens());
		
		cacheTipoDado = CacheBuilder.newBuilder().maximumSize(100).expireAfterAccess(5, TimeUnit.MINUTES).build();
		cacheListaValor = CacheBuilder.newBuilder().maximumSize(100).expireAfterAccess(5, TimeUnit.MINUTES).build();
		
	}
	
	public void copiarItens() {
		
		resetItens();
		controladorOrdenacao.reseta();
		
		List<ItemFormularioProducao> itens = getDao(FormularioProducaoDao.class).findItens(formularioCopia.getId());
		
		Collections.sort(itens);
		
		for (ItemFormularioProducao i : itens) {
			controladorOrdenacao.adicionaItem(i);
		}
		
		formularioCopia = new FormularioProducao();
		
	}
	
	public void cancelaCopia() {
		
	}
	
	/**
	 * Responsável por adicionar um item ao formulário de produção
	 * 
	 * @throws DAOException
	 */
	public void addItem(AjaxBehaviorEvent e) {
		if(item.getTipoDado().isData())
			item.setMascara("dd/mm/yyyy");
		
		item.setNumeroOrdem(controladorOrdenacao.proximoIndice());
		
		if(!validateItem(e)) {
			item.setNumeroOrdem(0);
			return;
		}

		TipoDadoItemFormulario tipo = cacheTipoDado.getIfPresent(item.getTipoDado().getId());
		if (tipo == null) {
			tipo = getGenericDao().findByPrimaryKey(item.getTipoDado());
			cacheTipoDado.put(tipo.getId(), tipo);
		}
		
		ListaValorItem listaValor = null;
		if (tipo.isAutocomplete() || tipo.isCombo()) {
			listaValor = cacheListaValor.getIfPresent(item.getListaValor().getId());
			if (listaValor == null) {
				listaValor = getGenericDao().findByPrimaryKey(item.getListaValor());
				cacheListaValor.put(listaValor.getId(), listaValor);
			}
		}
		
		item.setTipoDado(tipo);
		item.setListaValor(listaValor);
		item.setFormulario(obj);
		item.setAtivo(true);
		
		if(checkCondicional) {
			item.setItemCondicional(itemFormularioCondicional);
		} else {
			item.setItemCondicional(null);
			item.setValorItemCondicional(null);
			item.setIdItemCondicional(null);
		}
		
		controladorOrdenacao.adicionaItem(item);
		
		item = new ItemFormularioProducao();
		itemFormularioCondicional = null;
		checkCondicional = false;
		itemSelecionado = null;
		
		ListaMensagemUtil.addMensagemSucesso(e.getComponent().getParent().getClientId(), String.format(MensagensArquitetura.ADICIONADO_COM_SUCESSO,"Item"));
		
	}
	
	public void cancelaItem() {
		item = new ItemFormularioProducao();
	}
	
	/**
	 * Verifica se os campos obrigatórios do item foram preenchidos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean validateItem(AjaxBehaviorEvent ev) {
		
		try {			
			validador.validaItem(item, recuperaItensOrdenados());
			
			if(checkCondicional && (itemFormularioCondicional == null 
					|| (ValidatorUtil.isEmpty(itemFormularioCondicional.getLabel()) 
							|| ValidatorUtil.isEmpty(item.getValorItemCondicional()))))
				throw new NegocioException(MensagemNegocioItemFormulario.MSG001.toString());
			
			if(checkCondicional && item.getLabel().equals(itemFormularioCondicional.getLabel()))
				throw new NegocioException("O item não pode ser associado a ele mesmo.");
			
			return true;
		} catch (NegocioException e) {
			ListaMensagens lista = new ListaMensagens();
			lista.addAllErro(e.getListaMensagens().getMensagens());
			ListaMensagemUtil.addMensagens(ev.getComponent().getParent().getClientId(), lista);
			return false;
		}
	}
	
	/**
	 * Método responsável pela alteração de item de formulário
	 */
	public void altItem(){
		int nrOrdem = getParameterInt("nr_ordem_item");
		item = CloneUtil.cloneCloneable(controladorOrdenacao.getObjeto(nrOrdem));
		item.setNumeroOrdem(nrOrdem);
		
		if(ValidatorUtil.isNotEmpty(item.getIdItemCondicional())) {
			checkCondicional = true;
			for(ItemFormularioProducao i : recuperaItensOrdenados()) {
				if(item.getIdItemCondicional() == i.getId()) {
					itemFormularioCondicional = CloneUtil.cloneCloneable(i);
					itemSelecionado = itemFormularioCondicional.getLabel();
					return ;
				}
			}		
			
		} else if(item.getItemCondicional() != null) {
			checkCondicional = true;
			for(ItemFormularioProducao i : recuperaItensOrdenados()) {
				if(item.getItemCondicional().getLabel().equals(i.getLabel())) {
					itemFormularioCondicional = CloneUtil.cloneCloneable(i);
					itemSelecionado = itemFormularioCondicional.getLabel();
					return ;
				}
			}			
		} else {			
			checkCondicional = false;
			itemSelecionado = null;
		}
	}
	
	/**
	 * Método responsável responsável pela alteração de item de formulário
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void alteraItem(AjaxBehaviorEvent e) throws NegocioException{
		
		if(item.getTipoDado().isData())
			item.setMascara("dd/mm/yyyy");
		
		if(checkCondicional) {
			item.setItemCondicional(itemFormularioCondicional);
		} else {
			item.setItemCondicional(null);
			item.setValorItemCondicional(null);
			item.setIdItemCondicional(null);
		}
		
		if(!validateItem(e))
			return;
		
		TipoDadoItemFormulario tipo = cacheTipoDado.getIfPresent(item.getTipoDado().getId());
		if (tipo == null) {
			tipo = getGenericDao().findByPrimaryKey(item.getTipoDado());
			cacheTipoDado.put(tipo.getId(), tipo);
		}
		
		ListaValorItem listaValor = null;
		if (tipo.isAutocomplete() || tipo.isCombo()) {
			listaValor = cacheListaValor.getIfPresent(item.getListaValor().getId());
			if (listaValor == null) {
				listaValor = getGenericDao().findByPrimaryKey(item.getListaValor());
				cacheListaValor.put(listaValor.getId(), listaValor);
			}
		}
		
		item.setTipoDado(tipo);
		item.setListaValor(listaValor);
		
		controladorOrdenacao.substituiItem((new Long(item.getNumeroOrdem())).intValue(), item);
		
		ListaMensagemUtil.addMensagemSucesso(e.getComponent().getParent().getClientId(), String.format(MensagensArquitetura.ALTERADO_COM_SUCESSO,"Item"));
	}
	
	/**
	 * Responsável por remover um item do formulário de produção
	 * @throws NegocioException 
	 */
	public void removerItem() throws NegocioException{
		int nrOrdem = getParameterInt("nr_ordem_item");
		item = CloneUtil.cloneCloneable(controladorOrdenacao.getObjeto(nrOrdem));
		item.setNumeroOrdem(nrOrdem);
		
		validaRemocao(item);
		
		ItemFormularioProducao itemRemovido = controladorOrdenacao.getObjeto(nrOrdem);

		controladorOrdenacao.removeItem(nrOrdem);
		
		if(ValidatorUtil.isEmpty(obj.getItensRemovidos()))
			obj.setItensRemovidos(new ArrayList<ItemFormularioProducao>());
		
		if(itemRemovido.getId() > 0)
			obj.getItensRemovidos().add(itemRemovido);
		
		item = new ItemFormularioProducao();
		
		ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO,"Item"));
	}

	private void validaRemocao(ItemFormularioProducao item) throws NegocioException {
		if(item.getId() > 0) {
			for(ItemFormularioProducao i : recuperaItensOrdenados()) {
				if(i.getItemCondicional() != null) {
					if(item.getId() == i.getItemCondicional().getId())
						throw new NegocioException("O item " + item.getLabel() + " não pode ser removido, pois, o item " + i.getLabel() + " é dependente dele.");
				}
			}
		}
		
		if(item.getId() == 0) {
			for(ItemFormularioProducao i : recuperaItensOrdenados()) {
				if(i.getItemCondicional() != null) {
					if(i.getItemCondicional().getLabel().equals(item.getLabel())) {
						throw new NegocioException("O item " + item.getLabel() + " não pode ser removido, pois, o item " + i.getLabel() + " é dependente dele.");
					}
				}
			}
		}
	}
	
	public void reordenaItens(DropEvent e){
		Integer origem = (Integer) e.getDragValue();
		Integer destino = (Integer) e.getDropValue();
		
		if (origem > destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem > destino){
				controladorOrdenacao.moveParaCima(novaOrdemOrigem);
				controladorOrdenacao.getObjeto(novaOrdemOrigem).setNumeroOrdem(novaOrdemOrigem);
				novaOrdemOrigem--;
			}
		} else if (origem < destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem < destino){
				controladorOrdenacao.moveParaBaixo(novaOrdemOrigem);
				controladorOrdenacao.getObjeto(novaOrdemOrigem).setNumeroOrdem(novaOrdemOrigem);
				novaOrdemOrigem++;
			}
		}
		
		if (item != null)
			item = new ItemFormularioProducao();
	}
	
	/**
	 * Responsável por cadastrar um formulário de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException{
		try {
			checkTransacao(TRANSACAO_GERENCIAR);
			
			obj.setItens(recuperaItensOrdenados());
			obj.setAreas(areas);
			
			validador.valida(obj);
			
			
			if(!isAlterar()){
				processador.cadastrar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Formulário de Produção");
			}
			else {
				processador.alterar(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Formulário de Produção");
			}
			
			finalizarOperacao();
			
			consultar();
			
			return LISTAGEM;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}

	private List<ItemFormularioProducao> recuperaItensOrdenados() {
		List<ItemFormularioProducao> itensOrdenados = new ArrayList<>();
		for (OrdemItemListagem<ItemFormularioProducao> i : controladorOrdenacao.getItens()) {
			ItemFormularioProducao ifp = i.getObjeto();
			ifp.setNumeroOrdem(i.getNrOrdem());
			itensOrdenados.add(ifp);
		}
		
		return itensOrdenados;
	}
	
	/**
	 * Responsável por realizar a consulta dos formulários de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		nomeConsulta = null;
		situacaoConsulta = null;
		formularios = new ArrayList<>();
		
		ListaMensagens lista = new ListaMensagens();
		
		if(checkFormulario && ValidatorUtil.validateRequiredFiltroBusca(nome, "Formulário de Produção", lista) 
				&& ValidatorUtil.validateMaxCaracteres(nome, 255, "Formulário de Produção", lista)) {
			nomeConsulta = nome;
		}
		
		if(checkSituacao){
			situacaoConsulta = situacao;
		}
		
		addMensagens(lista);
		
		if(!lista.isEmpty())
			return null;
		
		carregarDadosListagem();
		
		if(formularios.isEmpty())
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		model = new ListDataModel<FormularioProducao>(formularios);
		
		return null;
	}
	
	@Override
	public void carregarDadosListagem(){
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		formularios = getDao(FormularioProducaoDao.class).findGeral(nomeConsulta,  situacaoConsulta, null, getPaginacao());
		model = new ListDataModel<FormularioProducao>(formularios);
	}
	
	public List<SelectItem> getComboFormularios(){
		return toSelectItens(getGenericDao().findAll(FormularioProducao.class, "nome", "asc"), "id", "nome");
	}
	
	/**
	 * Realiza a ativação ou desativação de um Tipo de Produção
	 *  
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void ativarDesativar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		int idFormulario = getParameterInt("formulario");
		getGenericDao().checkExitencia(FormularioProducao.class, idFormulario);
		
		obj = getGenericDao().findByPrimaryKey(FormularioProducao.class, idFormulario);

		processador.ativarDesativar(obj);
		
		if(obj.isAtivo())
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Formulário de Produção");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Formulário de Produção");
		
		carregarDadosListagem();
	}
	
	/**
	 * Preenche a máscara para dd/mm/yyyy caso seja do tipo Data
	 */
	public void preencherMascara(){
		if(item.getTipoDado().isData())
			item.setMascara("dd/mm/yyyy");
		else
			item.setMascara("");
		
		item.setQtCaracter(0);
	}
	
	public void adicionarArea() {
		
		if (ValidatorUtil.isEmpty(areaAdicionar))
			return;
		else {
			for (AreaAvaliacao area : areas) {
				if (area.getId() == areaAdicionar.getId())
					return;
			}
		}
				
		areas.add(getGenericDao().findByPrimaryKey(areaAdicionar));
		areaAdicionar = new AreaAvaliacao();
	}
	
	public void removerArea() {
		int index = getParameterInt("index");
		
		areas.remove(index);
	}
	
	public void atualizaTipoDado(ValueChangeEvent e) {
		item.getTipoDado().setId((Long) e.getNewValue());
	}
	
	public List<SelectItem> getTiposProducao() throws Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivos(), "id", "nome");
	}
	
	public List<SelectItem> getSubtiposProducao() throws Exception{
		return toSelectItens(getDao(SubtipoProducaoDao.class).findByTipoProducao(obj.getTipo().getId()), "id", "nome");
	}
	
	public List<SelectItem> getTiposDado() throws Exception{
		return toSelectItens(getGenericDao().findAll(TipoDadoItemFormulario.class), "id", "nome");
	}
	
	public List<SelectItem> getListaValores() throws Exception{
		return toSelectItens(getDao(ListaValorItemDao.class).findAtivoByTipo(item.getTipoDado().getId(), null), "id", "nome");
	}
	
	public List<SelectItem> getListaItens() throws Exception{
		List<ItemFormularioProducao> itens = new ArrayList<>();
		for(ItemFormularioProducao i : recuperaItensOrdenados()) {
			if(i.getTipoDado().getId() == TipoDadoItemFormulario.BOOLEAN || i.getTipoDado().getId() == TipoDadoItemFormulario.COMBO) {
				itens.add(i);
			}
		}
		return toSelectItens(itens, "label", "label");
	}
	
	public boolean isViewListaValores(){
		if(item.getTipoDado().isCombo() || item.getTipoDado().isAutocomplete())
			return true;
		else
			return false;
	}
	
	public List<ItemFormularioProducao> getItens() throws DAOException{
		return getDao(FormularioProducaoDao.class).findItens(getParameterLong("idFormulario"));
	}

	public boolean isCheckFormulario() {
		return checkFormulario;
	}

	public void setCheckFormulario(boolean checkFormulario) {
		this.checkFormulario = checkFormulario;
	}

	public boolean isCheckSituacao() {
		return checkSituacao;
	}

	public void setCheckSituacao(boolean checkSituacao) {
		this.checkSituacao = checkSituacao;
	}

	public Boolean getSituacao() {
		return situacao;
	}

	public void setSituacao(Boolean situacao) {
		this.situacao = situacao;
	}

	public List<FormularioProducao> getFormularios() {
		return formularios;
	}

	public void setFormularios(List<FormularioProducao> formularios) {
		this.formularios = formularios;
	}

	public ItemFormularioProducao getItem() {
		return item;
	}

	public void setItem(ItemFormularioProducao item) {
		this.item = item;
	}

	public DataModel<ItemFormularioProducao> getModelItens() {
		return modelItens;
	}

	public void setModelItens(DataModel<ItemFormularioProducao> modelItens) {
		this.modelItens = modelItens;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public void setSituacao(boolean situacao) {
		this.situacao = situacao;
	}

	public ControladorOrdemItensListagem<ItemFormularioProducao> getControladorOrdenacao() {
		return controladorOrdenacao;
	}

	public void setControladorOrdenacao(ControladorOrdemItensListagem<ItemFormularioProducao> controladorOrdenacao) {
		this.controladorOrdenacao = controladorOrdenacao;
	}
	
	public boolean getIsExibeListaValores() {
		return getItem().getTipoDado().isCombo()
				|| getItem().getTipoDado().isAutocomplete();
	}
	
	public boolean getIsExibeValorReferenteLattes() {
		return getItem().getTipoDado().getId() > 0 && !getItem().getTipoDado().isUpload();
	}
	
	public boolean getIsExibeTamanho() {
		return getItem().getTipoDado().getId() > 0 && !getItem().getTipoDado().isUpload();
	}
	
	public boolean getIsExibeMascara() {
		return getItem().getTipoDado().isData()
					|| getItem().getTipoDado().isInteiro()
					|| getItem().getTipoDado().isNumerico()
					|| getItem().getTipoDado().isString();
	}
	
	public boolean getIsExibeCheckProducao() {
		return getItem().getTipoDado().isUpload();
	}

	public List<AreaAvaliacao> getAreas() {
		return areas;
	}

	public void setAreas(List<AreaAvaliacao> areas) {
		this.areas = areas;
	}

	public AreaAvaliacao getAreaAdicionar() {
		return areaAdicionar;
	}

	public void setAreaAdicionar(AreaAvaliacao areaAdicionar) {
		this.areaAdicionar = areaAdicionar;
	}

	public FormularioProducao getFormularioCopia() {
		return formularioCopia;
	}

	public void setFormularioCopia(FormularioProducao formularioCopia) {
		this.formularioCopia = formularioCopia;
	}
	
	public boolean isExibeItemCondicional() {
		for(ItemFormularioProducao i : recuperaItensOrdenados()) {
			if(i.getTipoDado().getId() == TipoDadoItemFormulario.BOOLEAN || i.getTipoDado().getId() == TipoDadoItemFormulario.COMBO)
				return true;
		}
		return false;
	}
	
	public boolean isCampoTipoBoolean() {
		if(itemFormularioCondicional == null)
			return false;

		return itemFormularioCondicional.getTipoDado().getId() == TipoDadoItemFormulario.BOOLEAN ? true : false;
	}
	
	public boolean isCampoTipoCombo() {
		if(itemFormularioCondicional == null)
			return false;
		
		return itemFormularioCondicional.getTipoDado().getId() == TipoDadoItemFormulario.COMBO ? true : false;
	}
	
	public List<SelectItem> getValoresCombo() throws Exception{
		FormularioHelper helper = new FormularioHelper();
		
		return helper.getValoresCombo(itemFormularioCondicional);
	}

	@Override
	public Object getAsObject(FacesContext context, UIComponent component, String valor) {
		if (valor == null)
		      return null;
		
		for(ItemFormularioProducao i : recuperaItensOrdenados()) {
			if(i.getLabel().equals(valor)) {
				itemFormularioCondicional = CloneUtil.cloneCloneable(i);
				return i.getLabel();
			}
		}
		
		return null;
	}

	@Override
	public String getAsString(FacesContext context, UIComponent component, Object obj) {
		if (obj == null)
		      return null;
		
		for(ItemFormularioProducao i : recuperaItensOrdenados()) {
			if(i.getLabel().equals(obj)) {
				return i.getLabel();
			}
		}
		
		return null;
	}

	public boolean isCheckCondicional() {
		return checkCondicional;
	}

	public void setCheckCondicional(boolean checkCondicional) {
		this.checkCondicional = checkCondicional;
	}
	
	public String getItemSelecionado() {
		return itemSelecionado;
	}

	public void setItemSelecionado(String itemSelecionado) {
		this.itemSelecionado = itemSelecionado;
	}
}