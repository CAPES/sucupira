/*package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemDao;
import br.gov.capes.sucupira.coletaonline.dao.ListaValorItemFormularioDao;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItem;
import br.gov.capes.sucupira.coletaonline.dominio.ListaValorItemFormulario;
import br.gov.capes.sucupira.coletaonline.dominio.TipoDadoItemFormulario;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorListaValorItemFormulario;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.AbstractCadastroMBean;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;

*//**
 * 
 * @author Jusabe Samuel
 *
 *//*
@Named("listaValorItemFormularioMBean")
@SessionScoped
public class ListaValorItemFormularioMBean extends AbstractCadastroMBean<ListaValorItemFormulario>{
	private static final String TRANSACAO = "coletaOnline.listaValorItemFormulario.gerenciar";
	
	private static final String INDEX = "/coleta_online/index";
	
	private static final String CADASTRO = "/coleta_online/listaValorItemFormulario/formListaValorItemFormulario";

	private final static String LISTAGEM = "/coleta_online/listaValorItemFormulario/listaListaValorItemFormulario";
	
	private List<ListaValorItemFormulario> listaValoresItemFormulario;
	
	private List<ListaValorItem> itensRemovidos;
	
	private ListaValorItem itemAdicionado;
	
	private ListaValorItem itemRemovido;
	
	@EJB
	private ProcessadorListaValorItemFormulario processador;
	
	private void init(){
		obj = new ListaValorItemFormulario();
		obj.setListaValorItens(new ArrayList<ListaValorItem>());
		
		itemAdicionado = new ListaValorItem();
		itemRemovido = new ListaValorItem();
		itensRemovidos = new ArrayList<ListaValorItem>();
	}
	
	public void reset(){
		listaValoresItemFormulario = new ArrayList<ListaValorItemFormulario>();
		model = new ListDataModel<ListaValorItemFormulario>(listaValoresItemFormulario);
	}
	
	public String preCadastrar(){
		checkTransacao(TRANSACAO);
		init();
		iniciarOperacao();
		return CADASTRO;
	}
	
	public String cadastrarAlterar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO);
		
		obj.setNome(obj.getNome().trim());
		
		if(!validate())
			return null;
		
		try {
			if(!isAlterar()){
				processador.salvar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Item de Formulário");
			}else{
				processador.alterar(obj, itensRemovidos);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Item de Formulário");
				return LISTAGEM;
			}	
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
		}
		
		finalizarOperacao();
		return INDEX;
	}
	
	public void adicionarItem(){
		checkTransacao(TRANSACAO);
		
		itemAdicionado.setValor(itemAdicionado.getValor().trim());
		if(!validateItem())
			return;
		
		obj.getListaValorItens().add(itemAdicionado);
		
		itemAdicionado = new ListaValorItem();
	}
	
	public void removerItem(){
		checkTransacao(TRANSACAO);
		
		if(itemRemovido.getId() != 0){
			itensRemovidos.add(itemRemovido);
		}
		
		for(ListaValorItem lvi : obj.getListaValorItens()){
			if(itemRemovido.getValor().equals(lvi.getValor())){
				obj.getListaValorItens().remove(lvi);
				break;
			}
		}
		
		itemRemovido = new ListaValorItem();
	}
	
	public void ativarDesativar() throws DAOException{
		checkTransacao(TRANSACAO);
		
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
	
	
	private boolean validateItem() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(itemAdicionado.getValor(), "Valor do Item", lista);
		
		if(itemAdicionado.getValor().length()>255)
			lista.addErro("Valor do Item não pode ter mais que 255 caracteres.");
		
		for(ListaValorItem lvi : obj.getListaValorItens()){
			if(itemAdicionado.getValor().toLowerCase().equals(lvi.getValor().toLowerCase())){
				lista.addErro(MensagensArquitetura.CAMPO_JA_INFORMADO, "Valor do Item");
				break;
			}
		}

		addMensagens(lista);
		
		return lista.isEmpty();
	}

	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	public String preAlterar(){
		checkTransacao(TRANSACAO);
		
		init();
		iniciarOperacao();
		obj = model.getRowData();
		
		obj.setListaValorItens(getDao(ListaValorItemDao.class).findByIdListaValorItemForm(obj.getId()));
		
		return CADASTRO;
	}
	
	public boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Item de Formulário", lista);
		
		if(obj.getNome().length()>255)
			lista.addErro("Item de Formulário não pode ter mais que 255 caracteres.");
		
		if(obj.getListaValorItens().isEmpty())
			lista.addErro(MensagensArquitetura.CAMPO_OBRIGATORIO, "Valor do Item");

		addMensagens(lista);
		
		return lista.isEmpty();
	}
	
	public String irParaListar(){
		checkTransacao(TRANSACAO);
		return LISTAGEM;
	}
	
	public void preencherListagem() throws DAOException, ConfiguracaoAmbienteException{
		reset();
		listaValoresItemFormulario = getDao(ListaValorItemFormularioDao.class).findAllAtivosByTipo(TipoDadoItemFormulario.COMBO);
		model = new ListDataModel<ListaValorItemFormulario>(listaValoresItemFormulario);
	}
	
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO);
		long idListaValorItemFormulario = getParameterLong("idListaValorItemFormulario");
		
		obj = getGenericDao().findByPrimaryKey(ListaValorItemFormulario.class, idListaValorItemFormulario);
		
		obj.setListaValorItens(getDao(ListaValorItemDao.class).findByIdListaValorItemForm(idListaValorItemFormulario));
	}
	
	public Collection<SelectItem> getItensFormulario() throws Exception{
		return toSelectItens(getDao(ListaValorItemFormularioDao.class).findAllClassNull(), "id", "nome");
	}

	public List<ListaValorItemFormulario> getListaValoresItemFormulario() {
		return listaValoresItemFormulario;
	}

	public void setListaValoresItemFormulario(
			List<ListaValorItemFormulario> listaValoresItemFormulario) {
		this.listaValoresItemFormulario = listaValoresItemFormulario;
	}

	public List<ListaValorItem> getItensRemovidos() {
		return itensRemovidos;
	}

	public void setItensRemovidos(List<ListaValorItem> itensRemovidos) {
		this.itensRemovidos = itensRemovidos;
	}

	public ListaValorItem getItemAdicionado() {
		return itemAdicionado;
	}

	public void setItemAdicionado(ListaValorItem itemAdicionado) {
		this.itemAdicionado = itemAdicionado;
	}

	public ListaValorItem getItemRemovido() {
		return itemRemovido;
	}

	public void setItemRemovido(ListaValorItem itemRemovido) {
		this.itemRemovido = itemRemovido;
	}

}
*/