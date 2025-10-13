package br.gov.capes.arq.jsf.componente;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.el.ELContext;
import javax.el.MethodExpression;
import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;
import javax.faces.model.SelectItem;

/**
 * Componente que representa o autocomplete como elemento do JSF
 * 
 * @author Mário Melo
 *
 */
@FacesComponent(value="componente")
public class ComponenteAutoComplete extends UINamingContainer implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private MethodExpression completionItemsMethod;
	
	/** Representa os itens de formulário */
	private List<SelectItem> itens;
	
	private MethodExpression listener;
	
	/**
	 * Construtor
	 */
	public ComponenteAutoComplete(){
		itens = new ArrayList<SelectItem>();
	}
	
	public void executeListener(AjaxBehaviorEvent e){
		if(listener != null){
			ELContext elContext = FacesContext.getCurrentInstance().getELContext();
			
			listener.invoke(elContext, new Object[]{e});
		}
	}
	
	public MethodExpression getCompletionItemsMethod() {
		return completionItemsMethod;
	}

	public void setCompletionItemsMethod(MethodExpression completionItemsMethod) {
		this.completionItemsMethod = completionItemsMethod;
	}

	public List<SelectItem> getItens() {
		return itens;
	}

	public void setItens(List<SelectItem> itens) {
		this.itens = itens;
	}

	public MethodExpression getListener() {
		return listener;
	}

	public void setListener(MethodExpression listener) {
		this.listener = listener;
	}
	
}
