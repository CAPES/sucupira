package br.gov.capes.arq.jsf.converter;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

/**
 * Entidade responsável pela conversão de informações de ORCid
 */
@FacesConverter("orcidConverter")
public class ORCIdConverter implements Converter {
     
	/**
	 * Irá converter ORCid formatado para um sem pontos e traço.
     * Ex.: 9999-9999-9999-999X torna-se 999999999999999X.
	 */
	public Object getAsObject(FacesContext context, UIComponent component, String value) throws ConverterException {
        
          String cpf = value;
          
          if (value!= null && !value.equals(""))
               cpf = value.replaceAll("\\.", "").replaceAll("\\-", "");

          return cpf;
     }

	/**
	 * Irá converter ORCid não formatado para um com pontos e traço.
     * Ex.: 999999999999999X torna-se 9999-9999-9999-999X.
	 */
     public String getAsString(FacesContext context, UIComponent component, Object value) throws ConverterException {
         
          String cpf= (String) value;
          
          if (cpf != null && cpf.length() == 16)
               cpf = cpf.substring(0, 4) + "-" + cpf.substring(4, 8) + "-" + cpf.substring(8, 12) + "-" + cpf.substring(12, 16);

          return cpf;
     }
}

