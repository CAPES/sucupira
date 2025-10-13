package br.gov.capes.arq.jsf.validator;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.ListaMensagens;
import br.gov.capes.arq.util.ValidatorUtil;

@FacesValidator("emailValidator")
public class EmailValidator implements Validator {

	@Override
	public void validate(FacesContext context, UIComponent component,Object value) throws ValidatorException {
		ListaMensagens lista = new ListaMensagens();
		if (!ValidatorUtil.validateEmail(String.valueOf(value), String.valueOf(component.getAttributes().get("title")), lista))
			ListaMensagemUtil.addMensagemErro(lista.iterator().iterator().next().getSummary());
	}

}
