package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.event.ActionEvent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.DataModel;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpSession;

import org.richfaces.event.DropEvent;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;

import br.gov.capes.arq.componente.dominio.OrdemItemListagem;
import br.gov.capes.arq.componente.jsf.ControladorOrdemItensListagem;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.FormularioDinamicoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.FormularioMetadadoProgramaDao;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemDao;
import br.gov.capes.sucupira.coletaonline.dominio.DetalheMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.FormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.ItemFormularioDinamico;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.MetadadosPrograma;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorFormularioDinamicoPrograma;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorFormularioMetadadoPrograma;
import br.gov.capes.sucupira.coletaonline.validador.FormularioMetadadoAvancadoValidator;
import br.gov.capes.sucupira.coletaonline.validador.FormularioProducaoValidador.MensagemNegocioItemFormulario;
import br.gov.capes.sucupira.gestaoppg.dao.EventoDao;
import br.gov.capes.sucupira.gestaoppg.dominio.Evento;
import br.gov.capes.sucupira.gestaoppg.dominio.ProgramaModalidade;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

@Named
@SessionScoped
public class FormularioMetadadoAvancadoMBean extends SucupiraMBean<FormularioMetadadoPrograma> implements Converter {
	
	private static final long TODAS_MODALIDADES = -1;
	
	/** Transação usada nas operações do bean. */
	private static final String TRANSACAO_GERENCIAR = "gestaoppg_formularioDinamico_gerenciar";

	/** Páginas */
	public final static String INDEX = "/gestao_planejamento/index";
	public final static String LISTAGEM = "/gestao_planejamento/formularioMetadadoPrograma/listaFormularioMetadadoPrograma";
	public final static String VIEW_FORMULARIO = "/gestao_planejamento/formularioMetadadoPrograma/viewFormularioMetadadoPrograma";
	public final static String VIEW_METADADO = "/gestao_planejamento/formularioMetadadoPrograma/viewMetadadoPrograma";
	
	public final static String FORM_DADOS_GERAIS = "/gestao_planejamento/formularioMetadadoPrograma/forms/formDadosGerais";
	public final static String FORM_ITEM_QUESITO = "/gestao_planejamento/formularioMetadadoPrograma/forms/formItensQuesitos";
	public final static String FORM_RESUMO = "/gestao_planejamento/formularioMetadadoPrograma/forms/formResumo";
	
	private final static Integer ABA_DADOS_GERAIS = 1;
	private final static Integer ABA_ITEM_QUESITO = 2;
	private final static Integer ABA_RESUMO = 3;
	private final static Integer ABA_LISTAGEM = 4;
	
	/** Responsável pelas validações de regras de negócio referentes ao formulário de produção */	
	@EJB
	private ProcessadorFormularioDinamicoPrograma processadorDinamico;
	
	@EJB
	private ProcessadorFormularioMetadadoPrograma processadorMetadado;
	
	@Inject
	private ControladorOrdemItensListagem<ItemFormularioDinamico> controladorOrdenacao;
	
	@Inject
	private ControladorOrdemItensListagem<MetadadosPrograma> controladorMetadados;
	
	@Inject
	private FormularioMetadadoAvancadoValidator validador;
	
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
	
	/** Indica os formulários encontrados na consulta */
	private List<FormularioMetadadoPrograma> formularios;
	
	private List<SelectItem> comboFormularios;
	
	/** Indica um item que poderá ser adicionado ao formulário */
	private ItemFormularioDinamico item;
	
	private ItemFormularioDinamico itemFormularioCondicional;
	
	private MetadadosPrograma metadado;
	
	private MetadadosPrograma metadadoProgramaView;
	
	private boolean tipoFormAvancado;
	
	private boolean checkCondicional;
	
	private String itemSelecionado;

	/** Representa o modelo dos itens no formulário de produção */
	private DataModel<ItemFormularioDinamico> modelItens;
	
	private FormularioMetadadoPrograma formularioCopia;

	/** Indica as abas numericamente e seus respectivos destinos */
	private Map<Integer, String> mapAbas;
	
	/** Indica quais abas já estão habilitadas para inserção de dados */
	private Map<Integer, Boolean> abasHabilitadas;
	
	private List<Evento> listaEventos;
	
	private List<ProgramaModalidade> listaModalidades;
	
	/**
	 * Construtor padrão
	 */
	public FormularioMetadadoAvancadoMBean(){
	}
	
	public void init(){
		
		HttpSession session = getCurrentSession();
		obj = (FormularioMetadadoPrograma) session.getAttribute("form_metadados");		
		if(!ValidatorUtil.isEmpty(obj)) {
			if(!ValidatorUtil.isEmpty(obj.getMetadados())) {
				tipoFormAvancado = obj.isAvancado();
				carregaOrigemListagemMetadado();
			}			
		}
		
		mapAbas = new HashMap<Integer, String>();
		mapAbas.put(ABA_DADOS_GERAIS, FORM_DADOS_GERAIS);
		mapAbas.put(ABA_ITEM_QUESITO, FORM_ITEM_QUESITO);
		mapAbas.put(ABA_RESUMO, FORM_RESUMO);
		mapAbas.put(ABA_LISTAGEM, LISTAGEM);
		
		int nrAbaAtual = session.getAttribute("nr_aba_atual")!= null ? (Integer) session.getAttribute("nr_aba_atual") : 1;
		
		if(ValidatorUtil.isEmpty(abasHabilitadas)) {
			abasHabilitadas = new HashMap<Integer, Boolean>();
			abasHabilitadas.put(nrAbaAtual, true);			
		}
		
		if(ValidatorUtil.isEmpty(listaEventos))
			listaEventos = getDao(EventoDao.class).findAllAtivos(true, Evento.getEventosFormulario());
		
		if(ValidatorUtil.isEmpty(listaModalidades))
			listaModalidades = getGenericDao().findAll(ProgramaModalidade.class);
		
		if(ValidatorUtil.isEmpty(comboFormularios) && !ValidatorUtil.isEmpty(obj))
			comboFormularios = toSelectItens(getDao(FormularioMetadadoProgramaDao.class).findByEvento(obj.getEvento().getId()), "id", "descricaoNomeAno");
	}
	
	private void carregaOrigemListagemMetadado() {
		controladorMetadados.reseta();
		if (ValidatorUtil.isNotEmpty(obj.getMetadados())){
			
			Collections.sort(obj.getMetadados(), new Comparator<MetadadosPrograma>() {
				
				@Override
				public int compare(MetadadosPrograma o1, MetadadosPrograma o2) {
					if (o1.getNrOrdemApresentacao() > o2.getNrOrdemApresentacao())
						return 1;
					else if (o1.getNrOrdemApresentacao() < o2.getNrOrdemApresentacao())
						return -1;
					else
						return 0;
				}
			});
			
			for (MetadadosPrograma m : obj.getMetadados()) {
				List<ItemFormularioDinamico> itens = getDao(FormularioDinamicoProgramaDao.class).findItens(m.getId());
				m.setItens(itens);
				if(itens!=null && itens.size()>0)
					controladorMetadados.adicionaItem(m);				
			}
		}
	}
	
	/**
	 * Ponto de entrada para começar o cadastro do formulário
	 * 
	 * @return
	 */
	public String preCadastrarAvancadoFormulario() {
		
		init();
		
		return redirect(FORM_DADOS_GERAIS);
	}
	
	public boolean abaHabilitada(int aba) {
		if(ValidatorUtil.isEmpty(abasHabilitadas) || abasHabilitadas.size()==0) {
			abasHabilitadas = new HashMap<Integer, Boolean>();
			return false;
		}
			
		return abasHabilitadas.get(aba);
	}
	
	
	/**
	 * Verifica se o combo de ano está habilitado
	 * @return
	 */
	public boolean isHabilitadoCamposEvento(){
		return obj.getEvento().isColetaInformacao();
	}
	
	/**
	 * Verifica se o check de 'Programa em forma associativa' está habilitado e a modalidade do programa é PROFISSIONAL
	 * @return
	 */
	public boolean isHabilitadoCamposFormacao(){
		return  obj.getEvento().isColetaInformacao() && obj.getModalidade().isProfissional() && obj.isEmRede();
	}
	
	/**
	 * Verifica se está na ultima aba do cadastro
	 * @return
	 */
	public boolean ultimaAba(int nrAba){
		return (mapAbas.size() - nrAba) == 1;
	}
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		obj = new FormularioMetadadoPrograma();
		item = new ItemFormularioDinamico();
		metadado = new MetadadosPrograma();
		itemFormularioCondicional = new ItemFormularioDinamico();
		nome = null;
		situacao = false;
		
		checkFormulario = false;
		checkSituacao = false;
		
		resetItens();
		
		//areaAdicionar = new AreaAvaliacao();
		//areas = new ArrayList<AreaAvaliacao>();
		
		formularioCopia = new FormularioMetadadoPrograma();
		
		if(mapAbas==null)
			mapAbas = new HashMap<Integer, String>();
		
		int i = 0;
		abasHabilitadas = new HashMap<Integer, Boolean>();
		while(i < mapAbas.size())
			abasHabilitadas.put(++i, i==1);
	}
	private void resetItens() {
		
		formularios = new ArrayList<FormularioMetadadoPrograma>();
		model = new ListDataModel<FormularioMetadadoPrograma>(formularios);
		comboFormularios = new ArrayList<SelectItem>();
		 
		item = new ItemFormularioDinamico();
		itemFormularioCondicional = new ItemFormularioDinamico();
		
		controladorMetadados = new ControladorOrdemItensListagem<>();
		controladorMetadados.reseta();
		controladorOrdenacao = new ControladorOrdemItensListagem<>();
		controladorOrdenacao.reseta();
		
		//modelItens = new ListDataModel<ItemFormularioDinamico>((List<ItemFormularioDinamico>)obj.getItens());
		
		cacheTipoDado = CacheBuilder.newBuilder().maximumSize(100).expireAfterAccess(5, TimeUnit.MINUTES).build();
		cacheListaValor = CacheBuilder.newBuilder().maximumSize(100).expireAfterAccess(5, TimeUnit.MINUTES).build();
		
	}
	public void copiarItens() {
		resetItens();
		controladorOrdenacao.reseta();
		
		List<MetadadosPrograma> quesitos = getDao(FormularioMetadadoProgramaDao.class).findMetadados(formularioCopia.getId());
		boolean isPreenchido = false;
		for (MetadadosPrograma metadado : quesitos) {
			for (DetalheMetadadoPrograma detalhe : metadado.getDetalhesMetadadoPrograma()) {
				if(ValidatorUtil.isNotEmpty(detalhe.getConteudoMetadadoAtual())) {
					isPreenchido = true;
					break;
				}
				if(isPreenchido)
					break;
			}
			if(isPreenchido)
				break;
		}
		
		if(ValidatorUtil.isEmpty(quesitos)) {
			addMensagemErroAjax("Formulário não possui quesitos", "mensagensCopia");
			return;
		}
		
		if(isPreenchido) {
			addMensagemErroAjax("Formulário já com quesitos respondidos", "mensagensCopia");
			return;
		}
		
		if(ValidatorUtil.isNotEmpty(formularioCopia.getId())) {
			 transformaItens(quesitos);
		}else {
			addMensagemErroAjax("Escolha um formulário", "mensagensCopia");
			return;
		}

		if(ValidatorUtil.isEmpty(comboFormularios))
			comboFormularios = toSelectItens(getDao(FormularioMetadadoProgramaDao.class).findByEvento(obj.getEvento().getId()), "id", "descricaoNomeAno");
		
		formularioCopia = new FormularioMetadadoPrograma();
		
	}
	
	private void transformaItens(List<MetadadosPrograma> metadados) {
		if(ValidatorUtil.isNotEmpty(obj.getMetadados()))
			obj.setMetadadosRemovidos(obj.getMetadados());
		
		obj.setMetadados(new ArrayList<MetadadosPrograma>());
		controladorMetadados.reseta();
		TipoDadoItemFormulario alfa = new TipoDadoItemFormulario();
		alfa.setId(TipoDadoItemFormulario.STRING);
		alfa = getGenericDao().findByPrimaryKey(alfa);
		for (MetadadosPrograma metadadosPrograma : metadados) {
			List<ItemFormularioDinamico> lista = new ArrayList<ItemFormularioDinamico>();
			metadadosPrograma.setId(0);
			for (DetalheMetadadoPrograma detalhe : metadadosPrograma.getDetalhesMetadadoPrograma()) {
				ItemFormularioDinamico item = new ItemFormularioDinamico();
				item.setTipoDado(alfa);
				item.setNumeroOrdem(detalhe.getNrOrdemApresentacao());
				item.setTextoAjuda(detalhe.getTextoAjuda());
				item.setQtCaracter(detalhe.getQtCaracteres());
				item.setLabel(detalhe.getNmDetalheMetadadoPrograma());
				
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
				item.setMetadado(metadadosPrograma);
				item.setAtivo(true);
								
				lista.add(item);
			}
			metadadosPrograma.setItens(lista);
			controladorMetadados.adicionaItem(metadadosPrograma);
		}
		obj.setMetadados(metadados);
		metadado = new MetadadosPrograma();
		controladorOrdenacao.reseta();
	}

	/**
	 * Valida o item a ser adicionado
	 * @param e
	 * @return
	 */
	private boolean validateMetadado() {
		
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(metadado.getNmItemPropostaPrograma(), "Quesito", lista);
		if(ValidatorUtil.isEmpty(controladorOrdenacao.getItens()))
			lista.addErro("É necessário que haja pelo menos um item associado ao quesito.");
		
		addMensagens(lista);
		
		return lista.isEmpty();
		
	}
	
	public void preAlterarMetadado(){
		checkTransacao(TRANSACAO_GERENCIAR);
		controladorOrdenacao.reseta();
		int nrOrdem = getParameterInt("nr_ordem_quesito");
		metadado = controladorMetadados.getObjeto(nrOrdem);
		metadado.setNrOrdemApresentacao(nrOrdem);
		for (ItemFormularioDinamico item : metadado.getItens()) {
			controladorOrdenacao.adicionaItem(item);
		}
	}
	
	public void alterarTipoForm() {
		if(!ValidatorUtil.isEmpty(obj.getMetadados())){
			List<MetadadosPrograma> quesitosBasicos = obj.getMetadados();
			obj.setMetadadosRemovidos(quesitosBasicos);
			obj.setMetadados(new ArrayList<MetadadosPrograma>());
			controladorMetadados.reseta();
			getMBean(FormularioMetadadoProgramaMBean.class).getObj().setMetadados(new ArrayList<MetadadosPrograma>());
		}
	}
	
	public String removerMetadado() {
		checkTransacao(TRANSACAO_GERENCIAR);
		
		int nrOrdem = getParameterInt("nr_ordem_quesito");
		
		if(ValidatorUtil.isEmpty(obj.getMetadadosRemovidos()))
			obj.setMetadadosRemovidos(new ArrayList<MetadadosPrograma>());

		MetadadosPrograma removido = controladorMetadados.getObjeto(nrOrdem);
		if(removido.getId() > 0)
			obj.getMetadadosRemovidos().add(removido);
		
		metadado = new MetadadosPrograma();
		metadado.setItens(new ArrayList<ItemFormularioDinamico>());
		
		controladorMetadados.removeItem(nrOrdem);
		
		return mapAbas.get(2);
	}

	public void cancelaMetadado(){
		metadado = new MetadadosPrograma();
		
		controladorOrdenacao.reseta();
		
	}
	
	public void cancelaCopia() {
		
	}
	
	
	/**
	 * Responsável por adicionar um quesito ao formulário de produção
	 * @param e
	 */
	public String adicionarMetadado() {
		checkTransacao(TRANSACAO_GERENCIAR);
				
		if(validateMetadado()){
			metadado.setSelecionado(true);

			metadado.setItens(new ArrayList<ItemFormularioDinamico>());
			for (OrdemItemListagem<ItemFormularioDinamico> item : controladorOrdenacao.getItens()){
				item.getObjeto().setNumeroOrdem(item.getNrOrdem());
				metadado.getItens().add(item.getObjeto());
			}
			
			if(metadado.getNrOrdemApresentacao() == 0){
				metadado.setNrOrdemApresentacao(controladorMetadados.proximoIndice());
				obj.getMetadados().add(metadado);
				controladorMetadados.adicionaItem(metadado);
			} else {
				controladorMetadados.substituiItem(new Long(metadado.getNrOrdemApresentacao()).intValue(), metadado);
			}
			
			metadado = new MetadadosPrograma();
			
			controladorOrdenacao.reseta();
		}
		
		return mapAbas.get(2);
	}
	
	/**
	 * Responsável por adicionar um item ao formulário de produção
	 * 
	 * @throws DAOException
	 */
	public void addItem(ActionEvent e) {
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
		//item.setMetadado(me);
		item.setAtivo(true);
		
		if(checkCondicional) {
			item.setItemCondicional(itemFormularioCondicional);
		} else {
			item.setItemCondicional(null);
			item.setValorItemCondicional(null);
			item.setIdItemCondicional(null);
		}
		
		controladorOrdenacao.adicionaItem(item);
		metadado.getItens().add(item);

		item = new ItemFormularioDinamico();
		itemFormularioCondicional = null;
		checkCondicional = false;
		itemSelecionado = null;
		
		ListaMensagemUtil.addMensagemSucesso(e.getComponent().getParent().getClientId(), String.format(MensagensArquitetura.ADICIONADO_COM_SUCESSO,"Item"));
		cancelaItem();
	}
	
	/**
	 * Responsável por visualizar os dados do item
	 */
	public void visualizarItens(){
		int nrOrdem = getParameterInt("nr_ordem_quesito");
		if(nrOrdem > 0){
			metadadoProgramaView = controladorMetadados.getObjeto(nrOrdem);
		}
	}
	
	public void cancelaItem() {
		item = new ItemFormularioDinamico();
		checkCondicional = false;
	}
	
	/**
	 * Verifica se os campos obrigatórios do item foram preenchidos
	 * 
	 * @return
	 * @throws DAOException 
	 */
	private boolean validateItem(ActionEvent ev) {
		
		try {			
			validador.validaItem(item, recuperaItensOrdenados());
			
			if(checkCondicional && (itemFormularioCondicional == null|| ValidatorUtil.isEmpty(itemFormularioCondicional.getLabel())))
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
	}
	
	/**
	 * Método responsável responsável pela alteração de item de formulário
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void alteraItem(ActionEvent e) throws NegocioException{
		if(item.getTipoDado().isData())
			item.setMascara("dd/mm/yyyy");
		
		if(checkCondicional) {
			item.setItemCondicional(itemFormularioCondicional);
		} else {
			item.setItemCondicional(null);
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
		cancelaItem();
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
		
		ItemFormularioDinamico itemRemovido = controladorOrdenacao.getObjeto(nrOrdem);

		controladorOrdenacao.removeItem(nrOrdem);
		
		for (MetadadosPrograma metadado : obj.getMetadados()) {
			if(ValidatorUtil.isEmpty(metadado.getItensRemovidos()))
				metadado.setItensRemovidos(new ArrayList<ItemFormularioDinamico>());
			
			if(itemRemovido.getId() > 0)
				metadado.getItensRemovidos().add(itemRemovido);			
		}
		
		item = new ItemFormularioDinamico();
		
		ListaMensagemUtil.addMensagemSucesso(String.format(MensagensArquitetura.REMOVIDO_COM_SUCESSO,"Item"));
	}

	private void validaRemocao(ItemFormularioDinamico item) throws NegocioException {
		if(item.getId() > 0) {
			for(ItemFormularioDinamico i : recuperaItensOrdenados()) {
				if(i.getItemCondicional() != null) {
					if(item.getId() == i.getItemCondicional().getId())
						throw new NegocioException("O item " + item.getLabel() + " não pode ser removido, pois, o item " + i.getLabel() + " é dependente dele.");
				}
			}
		}
		
		if(item.getId() == 0) {
			for(ItemFormularioDinamico i : recuperaItensOrdenados()) {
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
			item = new ItemFormularioDinamico();
	}
	
	public void reordenaMetadados(DropEvent e){
		Integer origem = (Integer) e.getDragValue();
		Integer destino = (Integer) e.getDropValue();
		
		if (origem > destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem > destino){
				controladorMetadados.moveParaCima(novaOrdemOrigem);
				controladorMetadados.getObjeto(novaOrdemOrigem).setNrOrdemApresentacao(novaOrdemOrigem);
				novaOrdemOrigem--;
			}
		} else if (origem < destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem < destino){
				controladorMetadados.moveParaBaixo(novaOrdemOrigem);
				controladorMetadados.getObjeto(novaOrdemOrigem).setNrOrdemApresentacao(novaOrdemOrigem);
				novaOrdemOrigem++;
			}
		}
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
			for (MetadadosPrograma metadado : obj.getMetadados()) {
				metadado.setItens(recuperaItensOrdenados());				
			}
			
			validador.valida(obj);
			
			if(obj.getId()==0){
				processadorDinamico.cadastrar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Formulário de Produção");
			} else {
				processadorDinamico.alterar(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Formulário de Produção");
			}
			
			finalizarOperacao();
			
			return LISTAGEM;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}

	private List<ItemFormularioDinamico> recuperaItensOrdenados() {
		List<ItemFormularioDinamico> itensOrdenados = new ArrayList<>();
		for (OrdemItemListagem<ItemFormularioDinamico> i : controladorOrdenacao.getItens()) {
			ItemFormularioDinamico ifp = i.getObjeto();
			ifp.setNumeroOrdem(i.getNrOrdem());
			itensOrdenados.add(ifp);
		}
		
		return itensOrdenados;
	}
	
	/**
	 * Atualiza as informações do ano e do combo
	 * @param e
	 */
	public void onChangeComboEvento(AjaxBehaviorEvent e){
		obj.setAnoBase(0);
		obj.setEmRede(false);
		obj.setProgramaFormacao(false);
		obj.setModalidade(new ProgramaModalidade());
		
		if(obj.getEvento().getId() > 0){
			
			if (listaEventos.contains(obj.getEvento()))
				obj.setEvento(CloneUtil.clone(listaEventos.get(listaEventos.indexOf(obj.getEvento()))));
			
			if(!obj.getEvento().isColetaInformacao())
				obj.setAnoBase(FormularioMetadadoPrograma.TODOS_ANOS);
		}
	}
	/**
	 * Método acionado quando o combo de modalidade é alterado
	 * @param e
	 */
	public void onChangeComboModalidade(ValueChangeEvent e){
		
		long idModalidade = (long) e.getNewValue();
		obj.setProgramaFormacao(false);
		
		if (idModalidade == 0)
			obj.setModalidade(new ProgramaModalidade());
		else
			obj.setModalidade(listaModalidades.get(listaModalidades.indexOf(new ProgramaModalidade(idModalidade))));
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 */
	public List<SelectItem> getAnos(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		
		if(obj.getEvento().getId() > 0){
		
			if(obj.getEvento().isColetaInformacao()){
				ComboBoxMBean comboBox = new ComboBoxMBean();
				lista.addAll(comboBox.getAnosColeta());
			}else
				lista.add(new SelectItem(-1, "Todos"));
		}
		
		return lista;
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 * @throws Exception 
	 */
	public List<SelectItem> getModalidadesConsulta() throws Exception{
		List<SelectItem> lista = new ArrayList<SelectItem>();
		ComboBoxMBean comboBox = new ComboBoxMBean();
		lista.addAll(comboBox.getModalidadesPrograma());
		lista.add(new SelectItem(TODAS_MODALIDADES, "TODAS AS MODALIDADES"));
		
		return lista;
	}
	
	/**
	 * Retorna todos os anos possíveis em um combo
	 * @return
	 */
	public List<SelectItem> getAnosConsulta(){
		List<SelectItem> lista = new ArrayList<SelectItem>();
		ComboBoxMBean comboBox = new ComboBoxMBean();
		lista.addAll(comboBox.getAnosColeta());
		lista.add(new SelectItem(FormularioMetadadoPrograma.TODOS_ANOS, "TODOS OS ANOS"));
		
		return lista;
	}
	
	/*public Collection<SelectItem> getPeriodosAvaliacao() throws Exception {
		return toSelectItens(getDao(PeriodoAvaliacaoDao.class).findPeriodoByTipoAvalTipoEtapaSubEtapa(TipoAvaliacao.AVALIACAO_DE_PROGRAMAS, 0, 0), "id", "nmPeriodoAvaliacao");
	}*/
	
	/**
	 * Responsável por mudar de aba
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String mudarAba(int nrAbaAtual, int nrProxAba) throws DAOException{
		
		String retorno = null;
	
		if(abasHabilitadas.get(nrProxAba) && validateAba(nrAbaAtual)) {
			retorno = mapAbas.get(nrProxAba);
		}
		
		return retorno;
	}
	
	
	public String proximaAba(int nrAbaAtual) throws Exception {
		String retorno = null;

		carregaObjetoOrdemListagem();

		if(validateAba(nrAbaAtual)){
			
			abasHabilitadas.put(nrAbaAtual, true);

			if(cadastrar(nrAbaAtual)) {
				retorno = mapAbas.get(nrAbaAtual+1);
			}
		}
		
		return retorno;
	}
	public boolean cadastrar(int nrAbaAtual) throws Exception{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(null);
		
		if(nrAbaAtual==2)
			obj.setAvancado(tipoFormAvancado);
			processadorMetadado.saveMetadados(obj);	
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(null);
		
		if (ValidatorUtil.isEmpty(obj.getModalidade()))
			obj.setModalidade(new ProgramaModalidade());
				
		addMensagemInformacao("%s salvo com sucesso.", "Formulário da Proposta de Programa");
		
		if(ultimaAba(nrAbaAtual)){
			finalizarOperacao();
			getMBean(FormularioMetadadoProgramaMBean.class).consultar();
		}
		
		return true;
	}

	/**
	 * Valida os dados da aba atual
	 * @param numeroAba
	 * @return
	 */
	private boolean validateAba(int numeroAba) {
		
		boolean valid = true; 
		
		if(numeroAba == ABA_ITEM_QUESITO)
			valid = validateItensQuesitos();
		
		return valid;
	}
	
	/**
	 * Valida os campos da aba Dados Gerais
	 * @return
	 */
	private boolean validateItensQuesitos() {
		ListaMensagens lista = new ListaMensagens();
		
		if(ValidatorUtil.validateRequiredData(controladorMetadados.getItens(), lista, "É necessário que haja pelo menos um quesito adicionado ao formulário.")){
			for(MetadadosPrograma m : obj.getMetadados()){
				ValidatorUtil.validateRequired(m.getItens(), lista, "É necessário que o quesito "+m.getNmItemPropostaPrograma()+" tenha pelo menos um item associado.");
			}
		}
		
		addMensagens(lista);
		
		return lista.isEmpty();
	}

	private void carregaObjetoOrdemListagem() {
		obj.setMetadados(new ArrayList<MetadadosPrograma>());
		for(OrdemItemListagem<MetadadosPrograma> item : controladorMetadados.getItens()){
			item.getObjeto().setNrOrdemApresentacao(item.getNrOrdem());
			obj.getMetadados().add(item.getObjeto());
		}
	}
		
	public List<SelectItem> getComboFormularios(){
		if(ValidatorUtil.isEmpty(comboFormularios))
			return comboFormularios = toSelectItens(getDao(FormularioMetadadoProgramaDao.class).findByEvento(obj.getEvento().getId()), "id", "descricaoNomeAno");
		
		return comboFormularios ;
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
		
	public void atualizaTipoDado(ValueChangeEvent e) {
		item.getTipoDado().setId((Long) e.getNewValue());
	}
		
	public List<SelectItem> getTiposDado() throws Exception{
		List<SelectItem> tipos =toSelectItens(getGenericDao().findAll(TipoDadoItemFormulario.class), "id", "nome");
		List<SelectItem> retorno = new ArrayList<SelectItem>();
		List<Long> restritos = new ArrayList<Long>();
		restritos.add(TipoDadoItemFormulario.UPLOAD);
		restritos.add(TipoDadoItemFormulario.AUTOCOMPLETE);
		restritos.add(TipoDadoItemFormulario.COMBO);
		for (SelectItem selectItem : tipos) {
			if(!restritos.contains((Long)selectItem.getValue()))
				retorno.add(selectItem);
		}
		return retorno;
	}
	
	public List<SelectItem> getListaValores() throws Exception{
		return toSelectItens(getDao(ListaValorItemDao.class).findAtivoByTipo(item.getTipoDado().getId(), null), "id", "nome");
	}
	
	public List<SelectItem> getListaItens() throws Exception{
		List<ItemFormularioDinamico> itens = new ArrayList<>();
		for(ItemFormularioDinamico i : recuperaItensOrdenados()) {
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
	
	public List<ItemFormularioDinamico> getItens() throws DAOException{
		return getDao(FormularioDinamicoProgramaDao.class).findItens(getParameterLong("idFormulario"));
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

	public List<FormularioMetadadoPrograma> getFormularios() {
		return formularios;
	}

	public void setFormularios(List<FormularioMetadadoPrograma> formularios) {
		this.formularios = formularios;
	}

	public ItemFormularioDinamico getItem() {
		return item;
	}

	public void setItem(ItemFormularioDinamico item) {
		this.item = item;
	}

	public DataModel<ItemFormularioDinamico> getModelItens() {
		return modelItens;
	}

	public void setModelItens(DataModel<ItemFormularioDinamico> modelItens) {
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

	public ControladorOrdemItensListagem<ItemFormularioDinamico> getControladorOrdenacao() {
		return controladorOrdenacao;
	}

	public void setControladorOrdenacao(ControladorOrdemItensListagem<ItemFormularioDinamico> controladorOrdenacao) {
		this.controladorOrdenacao = controladorOrdenacao;
	}
	
	public boolean isExibeListaValores() {
		return getItem().getTipoDado().isCombo() || getItem().getTipoDado().isAutocomplete();
	}
	
	public boolean isExibeValorReferenteLattes() {
		return getItem().getTipoDado().getId() > 0 && !getItem().getTipoDado().isUpload();
	}
	
	public boolean isExibeTamanho() {
		return getItem().getTipoDado().getId() > 0 && !getItem().getTipoDado().isUpload();
	}
	
	public boolean isExibeMascara() {
		return getItem().getTipoDado().isData()
					|| getItem().getTipoDado().isInteiro()
					|| getItem().getTipoDado().isNumerico()
					|| getItem().getTipoDado().isString();
	}
	
	public boolean isExibeCheckProducao() {
		return getItem().getTipoDado().isUpload();
	}

	public FormularioMetadadoPrograma getFormularioCopia() {
		return formularioCopia;
	}

	public void setFormularioCopia(FormularioMetadadoPrograma formularioCopia) {
		this.formularioCopia = formularioCopia;
	}
	
	public boolean isExibeItemCondicional() {
		return getItem().getTipoDado().isBoolean() || getItem().getTipoDado().isCombo();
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
		/*FormularioHelper helper = new FormularioHelper();
		
		return helper.getValoresCombo(itemFormularioCondicional);*/
		return null;
	}

	@Override
	public Object getAsObject(FacesContext context, UIComponent component, String valor) {
		if (valor == null)
		      return null;
		
		for(ItemFormularioDinamico i : recuperaItensOrdenados()) {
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
		
		for(ItemFormularioDinamico i : recuperaItensOrdenados()) {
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


	public Map<Integer, Boolean> getAbasHabilitadas() {
		return abasHabilitadas;
	}


	public void setAbasHabilitadas(Map<Integer, Boolean> abasHabilitadas) {
		this.abasHabilitadas = abasHabilitadas;
	}

	public ControladorOrdemItensListagem<MetadadosPrograma> getControladorMetadados() {
		return controladorMetadados;
	}


	public void setControladorMetadados(ControladorOrdemItensListagem<MetadadosPrograma> controladorMetadados) {
		this.controladorMetadados = controladorMetadados;
	}


	public MetadadosPrograma getMetadado() {
		return metadado;
	}


	public void setMetadado(MetadadosPrograma metadado) {
		this.metadado = metadado;
	}


	public MetadadosPrograma getMetadadoProgramaView() {
		return metadadoProgramaView;
	}


	public void setMetadadoProgramaView(MetadadosPrograma metadadoProgramaView) {
		this.metadadoProgramaView = metadadoProgramaView;
	}

	public boolean isTipoFormAvancado() {
		return tipoFormAvancado;
	}

	public void setTipoFormAvancado(boolean tipoFormAvancado) {
		this.tipoFormAvancado = tipoFormAvancado;
	}
}
