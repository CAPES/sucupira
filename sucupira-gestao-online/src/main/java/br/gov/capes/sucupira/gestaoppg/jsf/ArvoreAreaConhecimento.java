package br.gov.capes.sucupira.gestaoppg.jsf;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.SessionScoped;
import javax.faces.component.UIComponent;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;
import javax.inject.Inject;
import javax.inject.Named;

import org.richfaces.component.UITree;
import org.richfaces.event.TreeSelectionChangeEvent;
import org.richfaces.event.TreeToggleEvent;
import org.richfaces.model.TreeNode;

import br.gov.capes.arq.exceptions.DAOException;
import br.gov.capes.arq.jsf.componente.ComponenteAutoComplete;
import br.gov.capes.arq.jsf.componente.ComponenteTree;
import br.gov.capes.arq.parametrizacao.ParametroHelper;
import br.gov.capes.arq.parametrizacao.ParametrosGerais;
import br.gov.capes.arq.util.ValidatorUtil;
import br.gov.capes.corporativo.dao.AreaConhecimentoDao;
import br.gov.capes.corporativo.dominio.AreaConhecimento;
import br.gov.capes.corporativo.dominio.TipoAreaConhecimento;
import br.gov.capes.sucupirabase.jsf.SucupiraMBean;

/**
 * Responsável por realizar as operações que envolve a árvore da área de conhecimento
 * 
 * @author Thalisson Muriel
 *
 */
@Named("arvoreAreaConhecimento")
@SessionScoped
public class ArvoreAreaConhecimento extends SucupiraMBean<AreaConhecimento>{
	
	private NodeTree raiz = null;
	
	/** Indica se área de conhecimento está selecionada */
	private AreaConhecimento areaSelecionada;
	
	/** Indica a área de conhecimento para o autocomplete */
	private AreaConhecimento areaAutocomplete;
	
	/** Associa a AreaConhecimentoDao a entidade ArvoreAreaConhecimento */
	@Inject
	private AreaConhecimentoDao dao;
	
	public ArvoreAreaConhecimento(){}
	
	/**
	 * Inicializa a árvore
	 * 
	 * @throws DAOException
	 */
	public void reset() throws DAOException{
		carregarArvoreInicial();
	}
	
	/**
	 * Carrega os nós iniciais da árvore
	 * 
	 * @throws DAOException
	 */
    private void carregarArvoreInicial() throws DAOException {    	
		 raiz = new NodeTree("raiz");
		 areaSelecionada = new AreaConhecimento();
		 areaAutocomplete = new AreaConhecimento();
		 
		 List<AreaConhecimento> grandeAreas = dao.findByTipo(TipoAreaConhecimento.GRANDE_AREA, ParametroHelper.getInstance().getParametroLongArray(ParametrosGerais.DADOS_NAO_EXIBIDOS_ARVORE_CONHECIMENTO));
		 
		 for(AreaConhecimento area : grandeAreas){
			NodeTree nodeArea = new NodeTree("grande-area");
			nodeArea.setData(area);
			raiz.addChild(area.toString(), nodeArea);
		 }
    }
    
    /**
     * Responsável por carregar as áreas filhas de uma área ao tentar expandi-la
     * 
     * @param event
     */
    public void expandir(TreeToggleEvent event) {
    	UITree tree = (UITree) event.getComponent();
    	
    	NodeTree nodeSelecionado = (NodeTree)tree.getRowData();
    	
    	if(event.isExpanded() && nodeSelecionado.getData().getAreasFilhas() == null &&
    		!nodeSelecionado.getData().getTipoAreaConhecimento().isEspecialidade())
    		recuperarFilhos(nodeSelecionado);
    }
    
    /**
     * Responsável por recuperar as áreas filhas de uma determinada área de conhecimento
     * 
     * @param nodePai
     * @param area
     */
    private void recuperarFilhos(NodeTree nodePai){
    	List<AreaConhecimento> areas = dao.findByAreaPai(nodePai.getData().getId());
        
        if(areas != null && areas.size() > 0){
        	nodePai.getData().setAreasFilhas(areas);
        	
        	for(AreaConhecimento a : areas){
        		NodeTree nodeFilho;
        		
        		if(a.getTipoAreaConhecimento().isArea())
        			nodeFilho = new NodeTree("area");
        		else if(a.getTipoAreaConhecimento().isSubArea())
        			nodeFilho = new NodeTree("sub-area");
        		else
        			nodeFilho = new NodeTree("especialidade");
        		
        		nodeFilho.setData(a);
        		nodePai.addChild(a.toString(), nodeFilho);
        	}
        }
    }
    
    /**
     * Responsável por recuperar a área selecionada na árvore
     * 
     * @param event
     */
    public void selecionar(TreeSelectionChangeEvent event) throws Exception{
    	
    	if(ValidatorUtil.isEmpty(event.getNewSelection())) {
			return;
		}
    	
    	List<Object> selection = new ArrayList<Object>(event.getNewSelection());   	
    	
        Object currentSelectionKey = selection.get(0);
        UITree tree = (UITree) event.getSource();
        
        Object storedKey = tree.getRowKey();
        tree.setRowKey(currentSelectionKey);
        
		NodeTree nodeSelecionado = (NodeTree)tree.getRowData();
        
        if(!nodeSelecionado.getData().getTipoAreaConhecimento().isGrandeArea()){
        	areaSelecionada = dao.findByPrimaryKey(AreaConhecimento.class, nodeSelecionado.getData().getId());
        	
        	areaAutocomplete.setId(areaSelecionada.getId());
        	areaAutocomplete.setCodigoNome(areaSelecionada.getCodigoNome());
        }
        else
        	areaSelecionada = new AreaConhecimento();
        
        ComponenteTree compTree = (ComponenteTree)UIComponent.getCurrentCompositeComponent(getFacesContext());
        compTree.executeAfterSelection();
        
        tree.setRowKey(storedKey);
    }
    
    /**
     * Método recurssivo responsável por recuperar os todos nós da árvore
     * 
     * @param node
     * @param area
     */
	public void addNode(NodeTree node, AreaConhecimento area){
		if(area.getTipoAreaConhecimento().isEspecialidade())
			return;
		
		List<AreaConhecimento> areas = dao.findByAreaPai(area.getId());

		NodeTree nodeArea = new NodeTree();
		nodeArea.setData(area);
        
        node.addChild(area.toString(), nodeArea);
        
        if(areas != null && areas.size() > 0){
        	for (AreaConhecimento a : areas){
        		if(area.getId() != a.getId()){
        			addNode(nodeArea,a);
        		}
        	}
        }
	}
	
	/**
	 * Autocomplete das áreas de conhecimento
	 * 
	 * @param codigoNome
	 * @return
	 * @throws Exception
	 */
	public List<SelectItem> autocomplete(String codigoNome) throws Exception {
		return toSelectItens(dao.findByNomeCodigoTipo(codigoNome, null, true), "id", "codigoNome");
	}
	
	/**
	 * Responsável por expandir a árvore de acordo o o item selecionado pelo autocomplete
	 * 
	 * @param event
	 */
	public void selecionaAutocomplete(AjaxBehaviorEvent e) throws Exception{
		if(areaAutocomplete != null && areaAutocomplete.getId() > 0){
			areaSelecionada = dao.findByPrimaryKey(areaAutocomplete);
			
			ComponenteAutoComplete auto = (ComponenteAutoComplete)UIComponent.getCompositeComponentParent(e.getComponent());
			
			ComponenteTree componenteTree = (ComponenteTree)UIComponent.getCompositeComponentParent(auto);
			
			componenteTree.executeAfterSelection();
		}
	}
	
	public TreeNode getRaiz() throws DAOException{
		if (raiz == null) 
            carregarArvoreInicial();
        return raiz;
	}

	public void setRaiz(NodeTree raiz){
		this.raiz = raiz;
	}

	public AreaConhecimento getAreaSelecionada() {
		return areaSelecionada;
	}

	public void setAreaSelecionada(AreaConhecimento areaSelecionada) {
		this.areaSelecionada = areaSelecionada;
		areaAutocomplete = new AreaConhecimento();
		areaAutocomplete.setId(areaSelecionada.getId());
	}

	public AreaConhecimento getAreaAutocomplete() {
		return areaAutocomplete;
	}

	public void setAreaAutocomplete(AreaConhecimento areaAutocomplete) {
		this.areaAutocomplete = areaAutocomplete;
	}

}
