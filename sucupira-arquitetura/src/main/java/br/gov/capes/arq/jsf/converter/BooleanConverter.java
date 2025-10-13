package br.gov.capes.arq.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 * Responsável por converter um objeto boolean
 * 
 * @author Thalisson Muriel
 *
 */
@FacesConverter(value="booleanConverter")
public class BooleanConverter implements Converter{

	@Override
	public Object getAsObject(FacesContext f, UIComponent comp, String value){
		if(value == null || value.isEmpty())
			return null;
		return value.equalsIgnoreCase("true");
	}

	@Override
	public String getAsString(FacesContext f, UIComponent comp, Object value){
		if(value == null)
			return null;
 		return value.toString();
	}

}