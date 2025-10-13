package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.richfaces.event.DropEvent;

import br.gov.capes.arq.componente.dominio.OrdemItemListagem;
import br.gov.capes.arq.componente.jsf.ControladorOrdemItensListagem;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.CloneUtil;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemDao;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemFormularioDao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorListaValorItem;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * MBean responsável por controlar o conteúdo de uma Lista de Itens
 * 
 * @author Jusabe Samuel
 *
 */
@Named("listaValorItemMBean")
@SessionScoped
public class ListaValorItemMBean extends SucupiraMBean<ListaValorItem>{
	
	/** Transação para o acesso ao caso de uso */
	private static final String TRANSACAO_GERENCIAR = "coletaOnline.listaValorItemFormulario.gerenciar";
	
	/** Transação para o acesso a visualização */
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "coletaOnline_ListaValorItemFormulario_ListarVisualizar";

	private static final String INDEX = "/coleta_online/index";
	
	/** Caminho para a página que contém o cadastro da Lista Valor Item */
	private static final String CADASTRO = "/coleta_online/listaValorItem/formListaValorItem";

	/** Caminho para a página que contém a listagem da Lista Valor Item */
	private final static String LISTAGEM = "/coleta_online/listaValorItem/listaListaValorItem";
	
	/** Representa uma lista de valores itens */
	private List<ListaValorItem> listaValoresItem;
	
	/** Representa os itens removidos do formulário */
	private List<ListaValorItemFormulario> itensFormularioRemovidos;
	
	/** Representa os itens adicionados ao formulário */
	private ListaValorItemFormulario itemFormularioAdicionado;
	
	private boolean isAlteracao;
	
	private String valoritemFormularioAlteracao;
	
	/** Responsável pelas validações das regras de negócio referenets a lista valor item */
	@EJB
	private ProcessadorListaValorItem processador;
	
	@Inject
	private ControladorOrdemItensListagem<ListaValorItemFormulario> controladorOrdenacao;
	
	/**
	 * 
	 */
	@PostConstruct
	private void init(){
		obj = new ListaValorItem();
		obj.setListaValoresItemFormulario(new ArrayList<ListaValorItemFormulario>());
		isAlteracao = false;
		
		itemFormularioAdicionado = new ListaValorItemFormulario();
		itensFormularioRemovidos = new ArrayList<ListaValorItemFormulario>();
		controladorOrdenacao = new ControladorOrdemItensListagem<>();
	}
	
	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);		
		listaValoresItem = new ArrayList<ListaValorItem>();
		model = new ListDataModel<ListaValorItem>(listaValoresItem);
	}
	
	/**
	 * Realiza a inicialização do cadastro
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	/**
	 * Método responsável pela alteração de dados do cadastro
	 * 
	 * @return
	 * @throws DAOException
	 * @throws NegocioException
	 */
	public String cadastrarAlterar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj.setNome(obj.getNome().trim());
		obj.setListaValoresItemFormulario(recuperaItensOrdenados());
		
		if(!validate())
			return null;
		
		try {
			if(!isAlterar()){
				processador.salvar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Item de Formulário");
			}else{
				processador.alterar(obj, itensFormularioRemovidos);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Item de Formulário");
				return LISTAGEM;
			}	
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			throw new NegocioException();
		}
		
		finalizarOperacao();
		return INDEX;
	}
	
	/**
	 * Método responsável por adicionar itens ao formulário
	 * 
	 * @return
	 */
	public String adicionarItem(){
		itemFormularioAdicionado.setValor(itemFormularioAdicionado.getValor().trim());

		if(!validateItem())
			return null;
		
		if(isAlteracao()) {
			Iterator itr = CloneUtil.clone(obj.getListaValoresItemFormulario()).iterator();
			if(ValidatorUtil.isNotEmpty(obj.getId()))  {
		        while (itr.hasNext()) {
		            ListaValorItemFormulario i = (ListaValorItemFormulario)itr.next(); 
		  
		            if(i.getValor().equalsIgnoreCase(valoritemFormularioAlteracao)) {
		               obj.getListaValoresItemFormulario().get(i.getNrOrdem()-1).setValor(itemFormularioAdicionado.getValor());
		               controladorOrdenacao.substituiItem(i.getNrOrdem(), itemFormularioAdicionado);
		            }
		        }
			}else {
				while (itr.hasNext()) {
		            ListaValorItemFormulario i = (ListaValorItemFormulario)itr.next(); 
		            int index = itemFormularioAdicionado.getNrOrdem();
		            if(i.getValor().equalsIgnoreCase(valoritemFormularioAlteracao)) {
		            	obj.getListaValoresItemFormulario().get(index-1).setValor(itemFormularioAdicionado.getValor());
		    			controladorOrdenacao.substituiItem(index, itemFormularioAdicionado);
		            }
		        }
			}
		}else {
			obj.getListaValoresItemFormulario().add(itemFormularioAdicionado);
			controladorOrdenacao.adicionaItem(itemFormularioAdicionado);			
		}
		
		itemFormularioAdicionado = new ListaValorItemFormulario();
		
		return null;
	}
	
	/**
	 * Método que é utilizado para remover um item da listagem
	 * 
	 * @return
	 */
	public String removerItem(){
		Integer index = getParameterInt("index");
		
		if(index != null){
			if(!ValidatorUtil.isEmpty(obj.getListaValoresItemFormulario())){
				ListaValorItemFormulario item = obj.getListaValoresItemFormulario().get(index);
				
				if(item.getId()>0){
					itensFormularioRemovidos.add(item);
					obj.getListaValoresItemFormulario().remove(index.intValue());
				}else{
					obj.getListaValoresItemFormulario().remove(index.intValue());
				}
				controladorOrdenacao.removeItem(index);
				addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Nome do Item");
			}
		}
		
		return null;
	}

	/**
	 * Verifica os valores dos itens do formulário
	 * 
	 * @return
	 */
	private boolean validateItem() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(itemFormularioAdicionado.getValor(), "Valor do Item", lista);
		
		if(itemFormularioAdicionado.getValor().length()>255)
			lista.addErro("Valor do Item não pode ter mais que 255 caracteres.");
		
		for(ListaValorItemFormulario lvif : obj.getListaValoresItemFormulario()){
			if(itemFormularioAdicionado.getValor().toLowerCase().equals(lvif.getValor().toLowerCase())){
				lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Valor do Item");
				break;
			}
		}

		addMensagens(lista);
		
		return lista.isEmpty();
	}

	/**
	 * Método responsável por cancelar uma alteração
	 * 
	 * @return
	 */
	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	/**
	 * Método responsável por inicializar uma alteração 
	 * 
	 * @return
	 */
	public String preAlterar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		init();
		iniciarOperacao();
		obj = model.getRowData();
		
		obj.setListaValoresItemFormulario(getDao(ListaValorItemFormularioDao.class).findAtivosByListaValorItem(obj.getId()));
		List<ListaValorItemFormulario> listaValores = obj.getListaValoresItemFormulario();
		int j = 1;
		for (ListaValorItemFormulario valorItem : listaValores) {
			if(ValidatorUtil.isEmpty(valorItem.getNrOrdem())) {
					valorItem.setNrOrdem(j);
					j++;
			}
		}
		
		for (ListaValorItemFormulario i : listaValores) {
			controladorOrdenacao.adicionaItem(i);
		}
		
		return CADASTRO;
	}
	
	/**
	 * Ativa ou desativa um item de formulário
	 * 
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public void ativarDesativar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj = model.getRowData();
		
		if(obj.getDataFim() == null)
			obj.setDataFim(new Date());
		else
			obj.setDataFim(null);
		
		processador.ativarDesativar(obj);
		
		if(obj.getDataFim() == null)
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Item de Formulário");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Item de Formulário");
	}
	
	/**
	 * Método responsável por validar os campos obrigatórios do formulário
	 * 
	 * @return
	 */
	public boolean validate(){
		
		ListaMensagens lista = new ListaMensagens();
		if(itemFormularioAdicionado.getValor().equals(valoritemFormularioAlteracao))
			lista.addErro("Nome do item não foi alterado.");
		
		if(!isAlteracao)
			ValidatorUtil.validateRequired(obj.getNome(), "Item de Formulário", lista);
		
		if(obj.getNome().length()>255)
			lista.addErro("Item de Formulário não pode ter mais que 255 caracteres.");
		
		if(obj.getListaValoresItemFormulario().isEmpty())
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Valor do Item");

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	/**
	 * Método responsável por redirecionar para a listagem
	 * 
	 * @return
	 * @throws ConfiguracaoAmbienteException 
	 * @throws DAOException 
	 */
	public String irParaListar() throws DAOException, ConfiguracaoAmbienteException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		consultar();
		return LISTAGEM;
	}
	
	/**
	 * Método resposnável por realizar a consulta
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void consultar() throws DAOException, ConfiguracaoAmbienteException{
		reset();
		getPaginacao().setPaginaAtual(1);
		carregarDadosListagem();
	}
	
	/**
	 * Método responsável pelo preenchimento dos campos da listagem
	 * 
	 * @throws DAOException
	 * @throws ConfiguracaoAmbienteException
	 */
	public void carregarDadosListagem() throws DAOException, ConfiguracaoAmbienteException{		
		listaValoresItem = getDao(ListaValorItemDao.class).findAllByTipo(TipoDadoItemFormulario.COMBO, getPaginacao());
		model = new ListDataModel<ListaValorItem>(listaValoresItem);
	}
	
	/**
	 * Método responsável pelas visualização dos dados do formulário
	 * 
	 * @throws DAOException
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		long idListaValorItem = getParameterLong("idListaValorItem");
		
		obj = getGenericDao().findByPrimaryKey(ListaValorItem.class, idListaValorItem);
		
		obj.setListaValoresItemFormulario(getDao(ListaValorItemFormularioDao.class).findAtivosByListaValorItem(idListaValorItem));
	}
	
	public void reordenaItens(DropEvent e){
		Integer origem = (Integer) e.getDragValue();
		Integer destino = (Integer) e.getDropValue();
		
		if (origem > destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem > destino){
				controladorOrdenacao.moveParaCima(novaOrdemOrigem);
				controladorOrdenacao.getObjeto(novaOrdemOrigem).setNrOrdem(novaOrdemOrigem);
				novaOrdemOrigem--;
			}
		} else if (origem < destino){
			Integer novaOrdemOrigem = origem;
			while (novaOrdemOrigem < destino){
				controladorOrdenacao.moveParaBaixo(novaOrdemOrigem);
				controladorOrdenacao.getObjeto(novaOrdemOrigem).setNrOrdem(novaOrdemOrigem);
				novaOrdemOrigem++;
			}
		}
		
		ListaValorItemFormulario objeto= controladorOrdenacao.getObjeto(destino);
		isAlteracao = true;
		
		if (obj.getListaValoresItemFormulario() != null)
			obj.setListaValoresItemFormulario(new ArrayList<ListaValorItemFormulario>());
	}
	
	private List<ListaValorItemFormulario> recuperaItensOrdenados() {
		List<ListaValorItemFormulario> itensOrdenados = new ArrayList<>();
		for (OrdemItemListagem<ListaValorItemFormulario> i : controladorOrdenacao.getItens()) {
			ListaValorItemFormulario lista = i.getObjeto();
			lista.setNrOrdem(i.getNrOrdem());
			itensOrdenados.add(lista);
		}
		
		return itensOrdenados;
	}
	
	public String preAlterarItem(){
		int index = getParameterInt("index");
		
		itemFormularioAdicionado = CloneUtil.cloneCloneable(controladorOrdenacao.getObjeto(index));
		itemFormularioAdicionado.setNrOrdem(index);
		valoritemFormularioAlteracao = itemFormularioAdicionado.getValor();
		isAlteracao = true;
		
		return CADASTRO;
	}
	
	/**
	 * Método responsável por recuperar os itens de do formulário
	 * 
	 * @return
	 * @throws Exception
	 */
	public Collection<SelectItem> getItensFormulario() throws Exception{
		return toSelectItens(getDao(ListaValorItemFormularioDao.class).findAllClassNull(), "id", "nome");
	}

	public List<ListaValorItem> getListaValoresItem() {
		return listaValoresItem;
	}

	public void setListaValoresItem(List<ListaValorItem> listaValoresItem) {
		this.listaValoresItem = listaValoresItem;
	}

	public List<ListaValorItemFormulario> getItensFormularioRemovidos() {
		return itensFormularioRemovidos;
	}

	public void setItensFormularioRemovidos(
			List<ListaValorItemFormulario> itensFormularioRemovidos) {
		this.itensFormularioRemovidos = itensFormularioRemovidos;
	}

	public ListaValorItemFormulario getItemFormularioAdicionado() {
		return itemFormularioAdicionado;
	}

	public void setItemFormularioAdicionado(
			ListaValorItemFormulario itemFormularioAdicionado) {
		this.itemFormularioAdicionado = itemFormularioAdicionado;
	}

	public boolean isAlteracao() {
		return isAlteracao;
	}

	public void setAlteracao(boolean isAlteracao) {
		this.isAlteracao = isAlteracao;
	}

	public String getValoritemFormularioAlteracao() {
		return valoritemFormularioAlteracao;
	}

	public void setValoritemFormularioAlteracao(String valoritemFormularioAlteracao) {
		this.valoritemFormularioAlteracao = valoritemFormularioAlteracao;
	}

	public ControladorOrdemItensListagem<ListaValorItemFormulario> getControladorOrdenacao() {
		return controladorOrdenacao;
	}

	public void setControladorOrdenacao(ControladorOrdemItensListagem<ListaValorItemFormulario> controladorOrdenacao) {
		this.controladorOrdenacao = controladorOrdenacao;
	}

}
