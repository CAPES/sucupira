package br.gov.capes.corporativo.jsf;

import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

import br.gov.capes.arq.mensagem.ListaMensagemUtil;
import br.gov.capes.arq.mensagem.MensagemUtil;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.corporativo.dominio.EPortadorNecessidadesEspeciais;

@FacesValidator("necessidadeEspecialValidator")
public class NecessidadeEspecialValidator implements Validator {

	@Override
	public void validate(FacesContext faces, UIComponent component, Object value) throws ValidatorException {
		if (value == null || value.equals(EPortadorNecessidadesEspeciais.NAO_INFORMADO)){
			ListaMensagemUtil.addMensagemErro(String.format(MensagensArquitetura.CAMPO_OBRIGATORIO, component.getAttributes().get("title")));
			FacesMessage erro = MensagemUtil.criarMensagemErro(MensagensArquitetura.CAMPO_OBRIGATORIO, component.getAttributes().get("title"));
			throw new ValidatorException(erro);
		}
	}
}
