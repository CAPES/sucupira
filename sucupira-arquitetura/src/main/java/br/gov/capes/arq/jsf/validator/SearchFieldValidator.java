package br.gov.capes.arq.jsf.validator;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.validator.FacesValidator;
import javax.faces.validator.Validator;
import javax.faces.validator.ValidatorException;

import br.gov.capes.arq.mensagem.MensagemUtil;
import br.gov.capes.arq.mensagem.MensagensArquitetura;
import br.gov.capes.arq.util.ValidatorUtil;

@FacesValidator("searchFieldValidator")
public class SearchFieldValidator implements Validator {

	@Override
	public void validate(FacesContext context, UIComponent component,Object value) throws ValidatorException {

		Long l = null;
		Integer i = null;
		try {
			String texto = String.valueOf(value);
			l = Long.valueOf(texto);
			i = Integer.valueOf(texto);
		} catch (NumberFormatException e) {
			l = Long.MAX_VALUE;
			i = Integer.MAX_VALUE;
		}
		
		if (ValidatorUtil.isEmpty(value) || ValidatorUtil.isEmpty(l) || ValidatorUtil.isEmpty(i)){
			String titulo = "";
			if (ValidatorUtil.isNotEmpty(component.getAttributes().get("title")))
				titulo = ((String) component.getAttributes().get("title")).trim().replace(":", "");
			
			throw new ValidatorException(MensagemUtil.criarMensagemErro(MensagensArquitetura.CAMPO_FILTRO_BUSCA, titulo));
		}
	}

}
