package br.gov.capes.arq.jsf.converter;

import java.text.DecimalFormat;
import java.util.Date;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 * Classe responsável por converter números decimais
 * 
 * @author Cristiano Gomes
 *
 */
@FacesConverter(forClass = Date.class, value = "decimalConverter")
public class DecimalConverter implements Converter {

	@Override
	public Object getAsObject(FacesContext f, UIComponent comp, String value) {
		if (value == null || value.equals(""))
			return null;
		
		String valor = value.replace(",", ".");
		return Double.parseDouble(valor);
	}

	@Override
	public String getAsString(FacesContext f, UIComponent comp, Object value) {
		if (value == null || value.equals(""))
			return null;
		
		DecimalFormat fmt = new DecimalFormat("0.00");
		String string = fmt.format(value);
		String valor = string.replace(",", ".");

		return valor;
	}
}
