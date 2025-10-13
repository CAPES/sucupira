package br.gov.capes.arq.jsf.converter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.FacesConverter;

/**
 * Classe responsável por converter horas
 * 
 * @author Thiago Adelino
 *
 */
@FacesConverter(forClass = Date.class,value="horaConverter")
public class HoraConverter implements Converter{
	
	private SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
	
	@Override
	public Object getAsObject(FacesContext f, UIComponent comp, String value) {
		if (value == null || "".equals(value.trim())) {
			return null;
		}
		
		Pattern padraoAceitavel = Pattern.compile("([01]?[0-9]|2[0-3]):[0-5][0-9]");
		
		boolean erro = true;
		
		Matcher matcher = padraoAceitavel.matcher(value);
		if(matcher.find()){
			erro = false;
		}
		
		Date dataConvertida = null;
		
		try {
			sdf.setLenient(false);
			dataConvertida = sdf.parse(value);
		} catch (ParseException e) {
			erro = true;
		}
		
		if(dataConvertida == null || erro){
//			String label = (String) comp.getAttributes().get("title");
//			FacesMessage fm =  MensagemUtil.criarMensagemErro("Campo de preenchimento obrigatório ou a hora informada é inválida.",label,value);
//			f.addMessage(comp.getClientId(),fm);
			return null;
		}
		
		return dataConvertida;
	}

	@Override
	public String getAsString(FacesContext f, UIComponent comp, Object value) {
		if(value == null)
			return null;
		return sdf.format(value);
	}
}

