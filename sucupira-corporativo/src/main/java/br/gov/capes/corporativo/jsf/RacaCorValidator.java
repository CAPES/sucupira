package br.gov.capes.corporativo.jsf;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.MensagemUtil;
import br.gov.capes.corporativo.dominio.RacaCor;

@FacesValidator("racaCorValidator")
public class RacaCorValidator implements Validator {

	@Override
	public void validate(FacesContext faces, UIComponent comp, Object value) throws ValidatorException {
		if (value == null || !(value instanceof RacaCor)){
			if(comp.getAttributes().get("title")!=null) {
				ListaMensagemUtil.addMensagemErro(String.format("%s: O valor informado não representa uma Raça/Cor.", comp.getAttributes().get("title")));
				FacesMessage erro = MensagemUtil.criarMensagemErro("%s: O valor informado não representa uma Raça/Cor.", comp.getAttributes().get("title"));
				throw new ValidatorException(erro);				
			}
		}
	}
}
