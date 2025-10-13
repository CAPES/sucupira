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

@FacesConverter(forClass = Date.class, value = "dateConverterFacesContext")
public class DateConverterFacesContext implements Converter {
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    /**
     * Vem da tela / request
     */
    public Object getAsObject(FacesContext f, UIComponent comp, String value) throws ConverterException {

        if (value == null || "".equals(value.trim())) {
            return null;
        }

        Pattern padraoAceitavel = Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[012])/(\\d{4}?)$");

        boolean erro = true;

        Matcher matcher = padraoAceitavel.matcher(value);
        if (matcher.find()) {
            erro = false;
        }

        Date dataConvertida = null;

        try {
            sdf.setLenient(false);
            dataConvertida = sdf.parse(value);
        } catch (ParseException e) {
            erro = true;
        }

        if (dataConvertida == null || erro) {
            String converterMessage = (String) comp.getAttributes().get("converterMessage");
            if (converterMessage != null && !converterMessage.isEmpty()) {
                FacesMessage mensagemErro = new FacesMessage(FacesMessage.SEVERITY_ERROR, converterMessage, null);
                FacesContext.getCurrentInstance().addMessage(null, mensagemErro);
                throw new ConverterException();
            }
            return dataConvertida;
        }

        return dataConvertida;
    }

    /**
     * Vai para tela / response
     */
    public String getAsString(FacesContext f, UIComponent comp, Object value) throws ConverterException {
        if (value == null)
            return null;
        return sdf.format(value);
    }
}
