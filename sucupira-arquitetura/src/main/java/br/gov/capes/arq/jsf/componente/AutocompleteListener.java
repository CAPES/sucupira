package br.gov.capes.arq.jsf.componente;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.el.ELContext;
import javax.enterprise.context.SessionScoped;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.component.UISelectItems;
import javax.faces.component.UISelectOne;
import javax.faces.component.html.HtmlInputHidden;
import javax.faces.context.FacesContext;
import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;
import javax.inject.Named;

import br.gov.capes.arq.exceptions.AutoCompleteException;
import br.gov.capes.arq.jsf.AbstractMBean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Realiza a busca e validações referentes ao autocomplete
 * 
 * @author Mário Melo
 *
 */
@Named
@SessionScoped
public class AutocompleteListener extends AbstractMBean{

    private static final Logger log = LoggerFactory.getLogger(AutocompleteListener.class);
	private static final long serialVersionUID = 1L;

	@SuppressWarnings("unchecked")
    public void valueChanged(ValueChangeEvent e) {
        if (e == null || e.getNewValue() == null) {
            return;
        }

        UIInput input = (UIInput) e.getSource();
        ComponenteAutoComplete componente = (ComponenteAutoComplete) UIComponent.getCompositeComponentParent(input);
        ELContext elContext = FacesContext.getCurrentInstance().getELContext();

        UISelectOne listbox = (UISelectOne) input.findComponent("listbox");

        if (listbox != null) {
            UISelectItems items = (UISelectItems) listbox.getChildren().get(0);
            Map<String, Object> attrs = listbox.getAttributes();

            try {
                String valorDigitado = input.getValue().toString().trim();
                if (!valorDigitado.isEmpty()) {
                    List<SelectItem> newItems = (List<SelectItem>) componente.getCompletionItemsMethod()
                            .invoke(elContext, new Object[]{input.getValue()});

                    if (newItems == null) {
                        newItems = new ArrayList<>();
                    }

                    items.setValue(newItems);
                    setListboxStyle(newItems.size(), attrs);
                }
            } catch (Exception ex) {
                log.error("Erro ao recuperar itens do autocomplete para o valor: '{}'", input.getValue(), ex);
                throw new AutoCompleteException("Erro ao invocar método de autocomplete com o valor: " + input.getValue(), ex);
            }
        }
    }

	public void completionItemSelected(ValueChangeEvent e) {
		UISelectOne listbox = (UISelectOne)e.getSource();
		UIInput input = (UIInput)listbox.findComponent("input");
		HtmlInputHidden htmlHidden = (HtmlInputHidden) listbox.findComponent("valueId");
		if(input != null) {
			UISelectItems items = (UISelectItems)listbox.getChildren().get(0);  

			@SuppressWarnings("unchecked")  
			ArrayList<SelectItem> selectItemsGroup = (ArrayList<SelectItem>)items.getValue();

			for(SelectItem item : selectItemsGroup) {  
				if(item != null && listbox != null 
					&& item.getValue() != null && listbox.getValue() != null
					&& item.getValue().toString().equalsIgnoreCase(listbox.getValue().toString())) {  
					input.setValue(item.getLabel());  
					break;  
				}  
			}
			
			htmlHidden.setValue(listbox.getValue());
		}
		Map<String, Object> attrs = listbox.getAttributes();
		attrs.put("style", "display: none");
		listbox.setValue(null);
	}

	private void setListboxStyle(int rows, Map<String, Object> attrs) {
		if (rows > 0) {
			Map<String, String> reqParams = FacesContext.getCurrentInstance()
					.getExternalContext().getRequestParameterMap();
			
			String y = reqParams.get("y");
			String x = reqParams.get("x");
			
			double yVal = (y != null ? Double.parseDouble(y) + 9: 0);
			double xVal = (x != null ? Double.parseDouble(x) : 0);
			
			attrs.put("style", "display: inline; position: absolute; left: "
					+ xVal + "px;" + " top: " + yVal + "px");

			attrs.put("size", rows == 1 ? 2 : rows);
		}
		else
			attrs.put("style", "display: none;");
	}
}