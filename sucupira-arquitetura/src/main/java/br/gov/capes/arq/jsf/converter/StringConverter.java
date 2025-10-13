package br.gov.capes.arq.jsf.converter;

import java.util.Map;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

import br.gov.capes.arq.util.AmbienteUtil;
import br.gov.capes.arq.util.StringUtil;

/**
 * Conversor utilizado para evitar erros de acentos no sistema
 * 
 * @author Mário Melo
 *
 */
@FacesConverter(forClass = String.class)
public class StringConverter implements Converter {

	//vem da tela / request
	public Object getAsObject(FacesContext ctx, UIComponent arg1, String value) throws ConverterException {
		if ("".equals(value.trim())) {
			return null;
		}
		
		Map<String,String> mapa = ctx.getExternalContext().getRequestHeaderMap();
		
		if(!"Producao".equalsIgnoreCase(AmbienteUtil.getAmbiente()) && "partial/ajax".equals(mapa.get("Faces-Request"))){
			String convertedString = StringUtil.convertUtf8ToIso88591(value);
			return convertedString;
		}
		
		return value;
	}

	//vai para tela / response
		public String getAsString(FacesContext ctx, UIComponent arg1, Object value) throws ConverterException {
			Map<String,String> mapa = ctx.getExternalContext().getRequestHeaderMap();
			
			if(!"Producao".equalsIgnoreCase(AmbienteUtil.getAmbiente()) && "partial/ajax".equals(mapa.get("Faces-Request"))){			
				return StringUtil.convertUtf8ToIso88591(value);	
			}		
			
			return (String) value;
		}
}
