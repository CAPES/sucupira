package br.gov.capes.sucupira.avaliacao.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.ListDataModel;
import javax.inject.Inject;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.jsf.PaginacaoListagem;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.sucupira.avaliacao.dao.GrupoConceitoDao;
import br.gov.capes.sucupira.avaliacao.dominio.GrupoConceito;
import br.gov.capes.sucupira.avaliacao.dominio.ItemGrupoConceito;
import br.gov.capes.sucupira.avaliacao.negocio.ProcessadorGrupoConcento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve grupo de conceito
 * 
 * @author Cristiano Gomes
 *
 */
@Named
@SessionScoped
public class ManutencaoGrupoConceitoMBean extends SucupiraMBean<ItemGrupoConceito> {
	private static final String TRANSACAO = "gestaoCursosNovos.gruposConceito.gerenciar";
	
	private static final String CADASTRO = "/avaliacao/grupoConceito/formGrupoConceito";
	private static final String LISTAGEM = "/avaliacao/grupoConceito/listaGrupoConceito";
	
	/** Responsável por realizar as validações de regra de negócio referente ao grupo de 
	 * conceito */
	@EJB
	private ProcessadorGrupoConcento processador;
	
	/** Responsável pelas consultas referentes ao grupo de conceito */
	@Inject
	private GrupoConceitoDao dao;
	
	/** Variável referente ao grupo de conceito */
	private GrupoConceito grupoConceito;
	
	/** Representa a listagem de itens inseridos no grupo de conceito */
	private List<ItemGrupoConceito> itensInseridos;

	/** Representa os grupos de conceito recuperado na consulta */
	private List<GrupoConceito> grupos;
	
	/** Indica a alteração de item */
	private boolean alterarItem;
	
	private boolean alterar;

	/**
	 * Inicializa os objetos
	 */
	public void reset(){
		checkTransacao(TRANSACAO);
		
		obj = new ItemGrupoConceito();
		grupoConceito = new GrupoConceito();
		obj.setGrupoConceito(grupoConceito);
		
		grupos = new ArrayList<GrupoConceito>();
		
		itensInseridos = new ArrayList<ItemGrupoConceito>();
		
		alterar = false;
		alterarItem = false;
		
		setPaginacao(new PaginacaoListagem(1));
		setPaginaListagem(LISTAGEM);
	}
	
	/**
	 * Responsável por inicializar o cadastro de um grupo de conceito
	 * 
	 * @return
	 */
	public String preCadastrar(){
		reset();
		return CADASTRO;
	}
	
	/**
	 * Cadastra ou altera um grupo de avaliação
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cadastrar() throws DAOException{
		checkTransacao(TRANSACAO);
		
		if(!validate())
			return null;
		
		try {
			
			obj.setNome(obj.getNome().trim());
			grupoConceito.setNome(grupoConceito.getNome());
			grupoConceito.setItens(itensInseridos);

			if(alterar){
				processador.alterar(grupoConceito);
				
				finalizarOperacao();
				addMensagemInformacao(MensagensArquitetura.ALTERADO_COM_SUCESSO, "Grupo de Conceito");
				
				return listar();
			}else{
				
				processador.cadastrar(grupoConceito);
				
				finalizarOperacao();
				addMensagemInformacao(MensagensArquitetura.CADASTRADO_COM_SUCESSO, "Grupo de Conceito");
				
				return cancelar();
			}
		} catch (NegocioException e) {
			addMensagens(e.getListaMensagens());
			return null;
		}
	}
	
	/**
	 * Preenche os dados do grupo de conceito para a alteração
	 * 
	 * @return
	 * @throws Exception
	 */
	public String preAlterar() throws Exception{
		checkTransacao(TRANSACAO);
		
		int idGrupo = getParameterInt("idGrupo");
		
		alterar = true;
		alterarItem = false;
		
		iniciarOperacao();
		
		grupoConceito = getGenericDao().findByPrimaryKey(GrupoConceito.class, idGrupo);
		itensInseridos = dao.findAllByGrupo(grupoConceito.getId());
		
		for (ItemGrupoConceito item : itensInseridos)
			item.setOrdemAnterior(item.getOrdem());
		
		return CADASTRO;
	}
	
	/**
	 * Adicionar um Item ao grupo de conceito
	 */
	public String adicionarItem(){
		if(!validateItens())
			return null;
		
		obj.setOrdem(itensInseridos.size() + 1);
		obj.setOrdemAnterior(obj.getOrdem());
		
		itensInseridos.add(obj);
		model = new ListDataModel<ItemGrupoConceito>(itensInseridos);
		
		obj = new ItemGrupoConceito();
		obj.setGrupoConceito(grupoConceito);
		
		return null;
	}
	
	/**
	 * Move um item já adicionado para a posição anterior à atual, se possível
	 * 
	 * @return
	 */
	public String moverItemCima(AjaxBehaviorEvent e) {
		int ordem = getParameterInt("ordemItemAtual");
		
		if(ordem <= 1 || ordem > itensInseridos.size() + 1)
			return null;
		
		//Pegando item anterior ao escolhido
		int posAnterior = ordem - 2;
		ItemGrupoConceito anterior = itensInseridos.get(posAnterior);
		
		trocarOrdemItens(posAnterior, anterior);
		
		return null;
	}
	
	/**
	 * Move um item já adicionado para a posição posterior à atual, se possível
	 * 
	 * @return
	 */
	public String moverItemBaixo(AjaxBehaviorEvent e) {
		int ordem = getParameterInt("ordemItemAtual");
		
		if(ordem >= itensInseridos.size() || ordem < 1)
			return null;
		
		//Pegando item escolhido
		int posAnterior = ordem - 1;
		ItemGrupoConceito item = itensInseridos.get(posAnterior);
		
		trocarOrdemItens(posAnterior, item);
		
		return null;
	}
	
	/**
	 * Troca as posições do item passado com o da próxima posição
	 * 
	 * @param posAnterior
	 * @param anterior
	 */
	private void trocarOrdemItens(int posAnterior, ItemGrupoConceito anterior) {
		itensInseridos.remove(posAnterior);
		itensInseridos.add(posAnterior + 1, anterior);
		
		atualizarOrdemListaItem();
	}
	
	/**
	 * Atualiza a ordem dos itens adicionados na lista
	 */
	private void atualizarOrdemListaItem() {
		int o = 1;
		
		for (ItemGrupoConceito item : itensInseridos)
			item.setOrdem(o++);
	}
	
	/**
	 * Carrega os dados do item para serem alterados
	 */
	public String preAlterarItem() {
		int ordem = getParameterInt("ordemItem");
		
		if(ordem > itensInseridos.size() || ordem < 1 ) {
			return "";
		}
		
		for(ItemGrupoConceito item : itensInseridos){
			if(item.getOrdem() == ordem){
				obj = item;
				break;
			}
		}
		
		alterarItem = true;
		
		return null;
	}
	
	/**
	 * Usado para alterar um item
	 * 
	 * @return
	 */
	public String alterarItem(){
		if(!validateItens())
			return null;
		
		for(ItemGrupoConceito item : itensInseridos) {
			if(item.getOrdem() == obj.getOrdem()){
				
				item.setNome(obj.getNome());
				item.setValorItem(obj.getValorItem());
				item.setValorInicio(obj.getValorInicio());
				item.setValorFim(obj.getValorFim());
				item.setAbreviatura(obj.getAbreviatura());
				
				break;
			}
		}
		
		obj = new ItemGrupoConceito();
		alterarItem = false;
		
		return null;
	}
	
	/**
	 * Remove um item previamente adicionado da lista
	 * 
	 * @return
	 */
	public void removerItem() {
		int ordem = getParameterInt("ordemItemRemovido");
		
		if(ordem > itensInseridos.size() || ordem < 1 )
			return;
		
		if(ValidatorUtil.isEmpty(grupoConceito.getItensRemovidos()))
			grupoConceito.setItensRemovidos(new ArrayList<ItemGrupoConceito>());
		
		grupoConceito.getItensRemovidos().add(itensInseridos.get(ordem - 1));
		
		itensInseridos.remove(ordem - 1);
		
		atualizarOrdemListaItem();
	}
	
	/**
	 * Responsável por ativar/desativar um grupo de conceito
	 * 
	 * @param idGrupo
	 * @return
	 * @throws DAOException
	 * @throws NegocioException 
	 */
	public String remover() throws DAOException{
		checkTransacao(TRANSACAO);
		
		int idGrupo = getParameterInt("idGrupo");
		
		try {
			grupoConceito = getGenericDao().findByPrimaryKey(GrupoConceito.class, idGrupo);
			processador.remover(grupoConceito);
			addMensagemInformacao(MensagensArquitetura.REMOVIDO_COM_SUCESSO, "Grupo de Conceito");
		} catch (NegocioException e) {
			addMensagemErro(e.getMessage());
			return null;
		}

		return listar();
	}
	
	/**
	 * Responsável por consultar e listar os grupos de conceitos cadastrados
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String listar() throws DAOException{
		reset();
		
		carregarDadosListagem();
		
		if(ValidatorUtil.isEmpty(grupos))
			addMensagemAviso(MensagensArquitetura.BUSCA_SEM_RESULTADOS);
		
		return LISTAGEM;
	}
	
	public void carregarDadosListagem(){
		grupos = getDao(GrupoConceitoDao.class).findAllAtivo(getPaginacao());
	}
	
	/**
	 * Responsável por visualizar um grupo de conceito
	 * 
	 * @throws Exception
	 */
	public void visualizar() throws Exception{
		checkTransacao(TRANSACAO);
		
		long idGrupo = getParameterLong("idGrupo");
		
		grupoConceito = getGenericDao().findByPrimaryKey(GrupoConceito.class, idGrupo);
		List<ItemGrupoConceito> itens = dao.findAllByGrupo(idGrupo);
		
		grupoConceito.setItens(itens);
	}
	
	/**
	 * Responsável por validar os dados de um grupo de conceito
	 * 
	 * @return
	 */
	private boolean validate() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(grupoConceito.getNome(), "Denominação", lista);
		ValidatorUtil.validateRequired(itensInseridos, "Itens", lista);
		
		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		
		return false;
	}
	
	/**
	 * Responsável por validar os itens de um grupo de conceito
	 * 
	 * @return
	 */
	private boolean validateItens() {
		ListaMensagens lista = new ListaMensagens();
		
		ValidatorUtil.validateRequired(obj.getNome(), "Descrição", lista);
		ValidatorUtil.validateRequired(obj.getAbreviatura(), "Abreviatura", lista);
		
		if(obj.getValorItem() < 0)
			lista.addErro("Valor: Informe um valor maior ou igual a zero.");

		if(obj.getValorInicio() < 0)
			lista.addErro("Intervalo: Informe um valor maior ou igual a zero.");
		
		if(obj.getValorInicio() > obj.getValorFim())
			lista.addErro("Intervalo: O valor incial deve ser menor ou igual ao valor final.");
		
		if(!alterarItem)
			for (ItemGrupoConceito item : itensInseridos) 
				if(item.getNome().equals(obj.getNome()))
					lista.addErro("Descrição: Já existe um item cadastrado com o mesmo nome.");

		addMensagens(lista);
		
		if(lista.isEmpty())
			return true;
		return false;
	}
	
	/**
	 * Usado para cancelar a operação de alteração
	 * 
	 * @return
	 * @throws DAOException
	 */
	public String cancelarAlterar() throws DAOException{
		finalizarOperacao();
		return LISTAGEM;
	}

	public List<ItemGrupoConceito> getItensInseridos() {
		return itensInseridos;
	}

	public void setItensInseridos(List<ItemGrupoConceito> itensInseridos) {
		this.itensInseridos = itensInseridos;
	}

	public GrupoConceito getGrupoConceito() {
		return grupoConceito;
	}

	public void setGrupoConceito(GrupoConceito grupoConceito) {
		this.grupoConceito = grupoConceito;
	}

	public List<GrupoConceito> getGrupos() {
		return grupos;
	}

	public void setGrupos(List<GrupoConceito> grupos) {
		this.grupos = grupos;
	}

	public boolean isAlterarItem() {
		return alterarItem;
	}

	public void setAlterarItem(boolean alterarItem) {
		this.alterarItem = alterarItem;
	}

	public boolean isAlterar() {
		return alterar;
	}

	public void setAlterar(boolean alterar) {
		this.alterar = alterar;
	}
}
