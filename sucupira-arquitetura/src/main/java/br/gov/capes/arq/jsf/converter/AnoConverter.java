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

import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.util.CalendarUtil;

@FacesConverter(forClass = Date.class,value="anoConverter")
public class AnoConverter implements Converter {

	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
	
	@Override
	public Object getAsObject(FacesContext f, UIComponent comp, String value) {
		if (value == null || "".equals(value.trim()) || value.equals("--SELECIONE--")) {
			return null;
		}
		
		Pattern padraoAceitavel = Pattern.compile("^(\\d{4})");
		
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
			String mensagem = "Formato de data inválido.";
			if (comp.getAttributes().containsKey("title"))
				ListaMensagemUtil.addMensagemErro("%s: "+mensagem,(String) comp.getAttributes().get("title"));
			else
				ListaMensagemUtil.addMensagemErro(mensagem);
		}
		
		return String.valueOf(CalendarUtil.getAno(dataConvertida));
	}

	@Override
	public String getAsString(FacesContext f, UIComponent comp, Object value) {
		if (value == null) {
			return null;
		}
		
		String dateString = value.toString();
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy");
		Date date = null;
		
		try {
			date = formatter.parse(dateString);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		formatter.applyPattern(sdf.toPattern());
		String dateStr = formatter.format(date);
		
		return dateStr;
	}

}
