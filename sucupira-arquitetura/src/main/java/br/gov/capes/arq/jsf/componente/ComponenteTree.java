package br.gov.capes.arq.jsf.componente;

import java.io.Serializable;

import javax.el.ELContext;
import javax.el.MethodExpression;
import javax.faces.component.FacesComponent;
import javax.faces.component.UINamingContainer;
import javax.faces.context.FacesContext;
import javax.faces.event.AjaxBehaviorEvent;

/**
 * 
 * @author Mário Melo
 *
 */
@FacesComponent(value="treeAreaConhecimento")
public class ComponenteTree extends UINamingContainer implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private MethodExpression actionAdd;
	
	private MethodExpression afterSelection;
	
	public ComponenteTree(){
	}
	
	public void executeActionAdd(AjaxBehaviorEvent e){
		if(actionAdd != null){
			ELContext elContext = FacesContext.getCurrentInstance().getELContext();
			actionAdd.invoke(elContext, new Object[]{e});
		}
	}
	
	public void executeAfterSelection(){
		if(afterSelection != null){
			ELContext elContext = FacesContext.getCurrentInstance().getELContext();
			afterSelection.invoke(elContext, new Object[]{});
		}
	}
	
	public MethodExpression getActionAdd() {
		return actionAdd;
	}

	public void setActionAdd(MethodExpression actionAdd) {
		this.actionAdd = actionAdd;
	}

	public MethodExpression getAfterSelection() {
		return afterSelection;
	}

	public void setAfterSelection(MethodExpression afterSelection) {
		this.afterSelection = afterSelection;
	}
}
