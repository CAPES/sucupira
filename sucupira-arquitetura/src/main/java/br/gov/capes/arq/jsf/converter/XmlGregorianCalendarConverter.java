package br.gov.capes.arq.jsf.converter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;
import javax.xml.datatype.XMLGregorianCalendar;

import br.gov.capes.arq.mensagem.MensagemUtil;

@FacesConverter(forClass = Date.class,value="xmlGregorianCalendarConverter")
public class XmlGregorianCalendarConverter implements Converter {
	
	private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

	@Override
	public Object getAsObject(FacesContext f, UIComponent comp, String value) {
		if (value == null || "".equals(value.trim())) {
			return null;
		}
		
		Pattern padraoAceitavel = Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[012])/(\\d{4}?)$");
		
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
			FacesMessage fm = null;
			if (comp.getAttributes().containsKey("title"))
				fm = MensagemUtil.criarMensagemErro("%s: "+mensagem,(String) comp.getAttributes().get("title"));
			else
				fm = MensagemUtil.criarMensagemErro(mensagem);
			throw new ConverterException(fm);
		}

		return dataConvertida;
	}

	@Override
	public String getAsString(FacesContext f, UIComponent comp, Object value) {
		if (value == null) {
			return null;
		}
		
		Date data = ((XMLGregorianCalendar) value).toGregorianCalendar().getTime();
		String stringData = sdf.format(data);
		
		Pattern padraoAceitavel = Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[012])/(\\d{4}?)$");
		
		boolean erro = true;
		
		Matcher matcher = padraoAceitavel.matcher(stringData);
		if(matcher.find()){
			erro = false;
		}
		
		if(erro){
			String mensagem = "Formato de data inválido.";
			FacesMessage fm = null;
			if (comp.getAttributes().containsKey("title"))
				fm = MensagemUtil.criarMensagemErro("%s: "+mensagem,(String) comp.getAttributes().get("title"));
			else
				fm = MensagemUtil.criarMensagemErro(mensagem);
			throw new ConverterException(fm);
		}
		
		return stringData;
	}
}