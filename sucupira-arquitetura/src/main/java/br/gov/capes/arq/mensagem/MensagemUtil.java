package br.gov.capes.arq.mensagem;

import javax.faces.application.FacesMessage;
import javax.faces.application.FacesMessage.Severity;

import br.gov.capes.arq.util.StringUtil;

/**
 * Classe utilizada por centralizar a criação das mensagens que serão exibidas ao usuário
 * 
 * @author Mário Melo
 *
 */
public class MensagemUtil {
	
	public static FacesMessage criarMensagemErro(String msg){
		return criarFacesMessage(msg, FacesMessage.SEVERITY_ERROR);
	}
	
	public static FacesMessage criarMensagemErro(String msg,Object... campo){
		return criarFacesMessage(String.format(msg, campo), FacesMessage.SEVERITY_ERROR);
	}
	
	public static FacesMessage criarMensagemInformacao(String msg){
		return criarFacesMessage(msg, FacesMessage.SEVERITY_INFO);
	}
	
	public static FacesMessage criarMensagemInformacao(String msg,Object... campo){
		return criarFacesMessage(String.format(msg, campo), FacesMessage.SEVERITY_INFO);
	}
	
	public static FacesMessage criarMensagemAviso(String msg){
		return criarFacesMessage(msg, FacesMessage.SEVERITY_WARN);
	}
	
	public static FacesMessage criarMensagemAviso(String msg,Object... campo){
		return criarFacesMessage(String.format(msg, campo), FacesMessage.SEVERITY_WARN);
	}
	
	public static FacesMessage criarMensagemFatal(String msg){
		return criarFacesMessage(msg, FacesMessage.SEVERITY_FATAL);
	}
	
	public static FacesMessage criarMensagemFatal(String msg,Object... campo){
		return criarFacesMessage(String.format(msg, campo), FacesMessage.SEVERITY_FATAL);
	}
	
	public static FacesMessage criarFacesMessage(String msg, Severity tipo){
		return new FacesMessage(tipo, msg,null);
	}
	
	private static Object[] campoNegrito(Object... campo) {
		Object[] resultado = new Object[campo.length];
		
		for (int i = 0 ; i < campo.length ; i++)
			resultado[i] = StringUtil.converteJavaToHtml("<b>"+String.valueOf(campo[i])+"</b>");
		
		return resultado;
	}
}
