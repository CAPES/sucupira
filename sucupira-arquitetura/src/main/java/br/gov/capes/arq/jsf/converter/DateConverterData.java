package br.gov.capes.arq.jsf.converter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

/**
 * Classe responsável por converter a data e período
 * 
 * @author Eurico Miranda
 *
 */
@FacesConverter(forClass = Date.class,value="dateConverterData")
public class DateConverterData implements Converter{
	private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
	
	/**
	 * Vem da tela / request
	 */
	public Object getAsObject(FacesContext f, UIComponent comp, String value) throws ConverterException {

		if (value == null || "".equals(value.trim())) {
			return null;
		}
		
		Pattern padraoAceitavel = Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[012])/(\\d{4}?)$");
				
		Date dataConvertida = null;
		
		try {
			sdf.setLenient(false);
			dataConvertida = sdf.parse(value);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		if(dataConvertida == null){
			try {
				dataConvertida = sdf.parse("01/01/1900");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				return null;
			}
			
			return dataConvertida;
		}
		
		return dataConvertida;
	}
	
	/**
	 * Vai para tela / response
	 */
	public String getAsString(FacesContext f, UIComponent comp, Object value) throws ConverterException {
		if(value == null)
			return null;
		return sdf.format(value);
	}
}
