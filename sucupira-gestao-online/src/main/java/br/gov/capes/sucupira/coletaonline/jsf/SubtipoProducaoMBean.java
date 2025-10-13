package br.gov.capes.sucupira.coletaonline.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.model.ListDataModel;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.coletaonline.dao.SubtipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dao.TipoProducaoDao;
import br.gov.capes.sucupira.coletaonline.dominio.SubtipoProducao;
import br.gov.capes.sucupira.coletaonline.negocio.ProcessadorSubtipoProducao;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;
import br.gov.capes.webqualislegado.dao.TipoProducaoQualisDao;
import br.gov.capes.webqualislegado.dominio.TipoProducaoQualis;

/**
 * Responsável por realizar as operações que envolvem os subtipos de produção.
 * 
 * @author Thalisson Muriel
 *
 */
@Named
@SessionScoped
public class SubtipoProducaoMBean extends SucupiraMBean<SubtipoProducao>{
	
	private static final String TRANSACAO_GERENCIAR = "coletaOnline.subTipoProducao.gerenciar";
	
	private static final String TRANSACAO_LISTAR_VISUALIZAR = "coletaOnline_subTipoProducao_ListarVisualizar";
	
	public final static String CADASTRAR = "/coleta_online/subtipoProducao/formSubtipoProducao";
	
	public final static String LISTAGEM = "/coleta_online/subtipoProducao/listaSubtipoProducao";
	
	/** Realiza as validações de regra referentes ao sub tipo de produção */
	@Inject
	private ProcessadorSubtipoProducao processador;
	
	/** Indica os subtipos encontrados na consulta */
	private List<SubtipoProducao> subtipos;
	
	/**
	 * Construtor padrão
	 */
	public SubtipoProducaoMBean(){
		reset();
	}
	
	/**
	 * Inicializa os objetos
	 */
	private void reset(){
		obj = new SubtipoProducao();
		obj.setTipoProducaoQualis(new TipoProducaoQualis());
		subtipos = new ArrayList<SubtipoProducao>();
		model = new ListDataModel<SubtipoProducao>(subtipos);
	}
	
	/**
	 * Responsável por iniciar o cadastro de um subtipo de produção
	 * 
	 * @return
	 */
	public String preCadastrar(){
		checkTransacao(TRANSACAO_GERENCIAR);
		
		iniciarOperacao();
		reset();
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Responsável por realizar a consulta dos subtipos de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String consultar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		iniciarOperacao();
		reset();
		
		subtipos = getDao(SubtipoProducaoDao.class).findAll();
		
		if(subtipos.isEmpty()){
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		} else {
			model = new ListDataModel<SubtipoProducao>(subtipos);
		}
		
		return redirect(LISTAGEM);
	}
	
	/**
	 * Responsável por cadastrar um subtipo de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String cadastrar() throws DAOException{
		try {
			checkTransacao(TRANSACAO_GERENCIAR);
			
			if(!validate())
				return null;
			
			if(!isAlterar()){
				processador.cadastrar(obj);
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Subtipo de Produção");
			}
			else {
				processador.alterar(obj);
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Subtipo de Produção");
			}
			
			finalizarOperacao();	
			
			consultar();
			
			return LISTAGEM;
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	public String cancelarAlterar(){
		return LISTAGEM;
	}
	
	/**
	 * Verifica se os campos obrigatórios foram preenchidos
	 * 
	 * @return
	 */
	private boolean validate(){
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Subtipo de Produção", lista);
		ValidatorUtil.validateMaxCaracteres(obj.getNome(), 255, "Subtipo de Produção", lista);
		
		ValidatorUtil.validateRequired(obj.getTipo(), "Tipo de Produção", lista);
		
		ValidatorUtil.validateMaxCaracteres(obj.getDescricao(), 4000, "Descrição", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		else 
			return false;
	}
	
	/**
	 * Responsável por recuperar um subtipo de produção que será alterado
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public String preAlterar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		iniciarOperacao();
		obj = model.getRowData();
		
		if(ValidatorUtil.isEmpty(obj.getTipoProducaoQualis()))
			obj.setTipoProducaoQualis(new TipoProducaoQualis());
		
		return redirect(CADASTRAR);
	}
	
	/**
	 * Responsável por visualizar os dados de um subtipo de produção
	 * 
	 * @return
	 * @throws DAOException 
	 */
	public void visualizar() throws DAOException{
		checkTransacao(TRANSACAO_GERENCIAR, TRANSACAO_LISTAR_VISUALIZAR);
		
		obj = new SubtipoProducao();
		
		long idSubtipo = getParameterLong("idSubtipo");
		
		if(idSubtipo > 0)
			obj = getGenericDao().findByPrimaryKey(SubtipoProducao.class, idSubtipo);
	}
	
	/**
	 * Realiza a ativação ou desativação de um Subtipo de Produção
	 *  
	 * @throws DAOException 
	 * @throws NegocioException 
	 */
	public void ativarDesativar() throws DAOException, NegocioException{
		checkTransacao(TRANSACAO_GERENCIAR);
		
		obj = model.getRowData();
		
		obj.setInAtivo(!obj.isAtivo());

		processador.alterar(obj);
		
		if(obj.isAtivo())
			addMensagemInformacao(MensagensArquitetura.ATIVADO_COM_SUCESSO, "Subtipo de Produção");
		else
			addMensagemInformacao(MensagensArquitetura.DESATIVADO_COM_SUCESSO, "Subtipo de Produção");
	}
	
	public List<SelectItem> getTiposProducao() throws Exception{
		return toSelectItens(getDao(TipoProducaoDao.class).findAtivos(), "id", "nome");
	}

	public List<SelectItem> getTiposProducaoQualis() throws DAOException, Exception{
		return toSelectItens(getDao(TipoProducaoQualisDao.class).findTiposProducaoQualis(), "id", "nmTipoProducao");
	}
	
	public List<SubtipoProducao> getSubtipos() {
		return subtipos;
	}
	
	public void setSubtipos(List<SubtipoProducao> subtipos) {
		this.subtipos = subtipos;
	}
	
	public List<SelectItem> getSubtiposAtivosCombo() throws Exception{
		
		List<SubtipoProducao> subtipos =  getDao(SubtipoProducaoDao.class).findAtivosQualis();
		List<SelectItem> itens = new ArrayList<SelectItem>();
		
		for(SubtipoProducao subtipo : subtipos) {
			SelectItem item = new SelectItem();
			item.setValue(subtipo.getId());
			item.setLabel(subtipo.getNome() + " - " + subtipo.getTipoProducaoQualis().getNmTipoProducao());
			itens.add(item);
		}
		
		return itens;
	}

}