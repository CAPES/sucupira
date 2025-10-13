package br.gov.capes.arq.jsf.validator;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.MensagemUtil;
import br.gov.capes.arq.mensagem.MensagensArquitetura;

@FacesValidator("dataValidator")
public class DataValidator  implements Validator {
	
	@Override
	public void validate(FacesContext context, UIComponent component,Object value) throws ValidatorException {
		if(value!=null) {
			SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			sdf.setLenient(false);
			try {
				Date situacao = (Date) value;
				sdf.parse(sdf.format(situacao));
			} catch (ParseException e) {
				ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.DATA_INVALIDA, component.getAttributes().get("title")));
				FacesMessage erro = MensagemUtil.criarMensagemErro(MensagensArquitetura.DATA_INVALIDA, component.getAttributes().get("title"));
				throw new ValidatorException(erro);
			}			
		}
	}
}
