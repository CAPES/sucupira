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

import br.gov.capes.arq.mensagem.MensagemUtil;

/**
 * Classe responsável por converter a data
 * 
 * @author Mário Melo
 *
 */
@FacesConverter(forClass = Date.class,value="dateConverter")
public class DateConverter implements Converter{
	private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
	
	/**
	 * Vem da tela / Request
	 */
	public Object getAsObject(FacesContext f, UIComponent comp, String value) throws ConverterException {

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
			String mensagem = "%s: Formato de data inválido.";
			FacesMessage erroThrow = MensagemUtil.criarMensagemErro(mensagem, trataLabel(comp));
			throw new ConverterException(erroThrow);
			
		}
		
		return dataConvertida;
	}
	
	/**
	 * Redireciona para a tela / Response
	 */
	public String getAsString(FacesContext f, UIComponent comp, Object value) throws ConverterException {
		if(value == null)
			return null;
		return sdf.format(value);
	}
	private String trataLabel(UIComponent comp) {
		String label = "";
		if(comp.getAttributes().get("title")==null && comp.getClientId().equals("form:dataMatricula"))
			label =  "Data da Matrícula";
		else
			label = (String) comp.getAttributes().get("title");
		return label;
	}
}
