package br.gov.capes.arq.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

/**
 * Entidade responsável pela conversão de informações de CNPJ
 * 
 * @author Thiago Adelino, Mário Melo
 *
 */
@FacesConverter("cnpjConverter")
public class CnpjConverter implements Converter {
     
	/**
	 * Irá converter CNPJ formatado para um sem pontos, barras e traços.
     * Ex.: 55.245.198/0000-87 torna-se 55245198000087.
	 */
	public Object getAsObject(FacesContext context, UIComponent component, String value) throws ConverterException {
         
          String cnpj = value;
          
          if (value!= null && !value.equals(""))
        	  cnpj = value.replaceAll("\\.", "").replaceAll("\\-", "").replaceAll("\\/", "");

          return cnpj;
     }

	/**
	 * Irá converter CNPJ não formatado para um com pontos e traço.
     * Ex.: 55245198000087 torna-se 55.245.198/0000-87.
	 */
     public String getAsString(FacesContext context, UIComponent component, Object value) throws ConverterException {
        
          String cnpj= (String) value;
          
          if (cnpj != null && cnpj.length() == 14)
        	  cnpj = cnpj.substring(0, 2) + "." + cnpj.substring(2, 5) + "." + cnpj.substring(5, 8) + "/" + cnpj.substring(8, 12) + "-" + cnpj.substring(12, 14);
          
          return cnpj;
     }
}

