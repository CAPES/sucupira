package br.gov.capes.arq.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

/**
 * Classe responsável por converter informações de CEP
 * 
 * @author Mário Melo
 *
 */
@FacesConverter("cepConverter")
public class CepConverter implements Converter {
	
		/**
		 * Irá converter CEP formatado para um sem traços.
	     * Ex.: 355245-198 torna-se 355245198
		 */
		@Override
		public Object getAsObject(FacesContext context, UIComponent component, String value) throws ConverterException {
	         
	          String cep = value;
	          
	          if (value!= null && !value.equals(""))
	        	  cep = value.replaceAll("\\-", "");

	          return cep;
	     }
		
		/**
		 * Irá converter CEP não formatado para um com traços.
	     * Ex.: 355245198 torna-se 355245-198.
		 */
		@Override
	    public String getAsString(FacesContext context, UIComponent component, Object value) throws ConverterException {
	         
	          String cep= (String) value;
	          
	          if (cep != null && cep.length() == 8)
	        	  cep = cep.substring(0, 5) + "-" + cep.substring(5, 8);

	          return cep;
	    }
	}
