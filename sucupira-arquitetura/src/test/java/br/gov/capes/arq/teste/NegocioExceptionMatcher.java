package br.gov.capes.arq.teste;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.util.ValidatorUtil;

/**
 * Classe utilizada para validar exceções do tipo {@link NegocioException} 
 * em casos de teste utilizando {@ org.junit.rules.ExpectedException}.
 * @author taekob
 *
 */
public class NegocioExceptionMatcher extends TypeSafeMatcher<NegocioException> {
	
	private final String expectedError;
	private String foundError;
	
	/**
	 * Método de factory que retorna um {@link NegocioExceptionMatcher} 
	 * para validar a mensagem de erro passada como parametro
	 * @param error
	 * @return
	 */
	public static NegocioExceptionMatcher hasCode(String error){
		return new NegocioExceptionMatcher(error);
	}
	
	private NegocioExceptionMatcher(String expectedError) {
		this.expectedError = expectedError;
	}
	
	/**
	 * Método responsável por montar a mensagem de erro caso de matcher inválido.
	 */
	public void describeTo(Description description) {
		description.appendValue(expectedError)
        .appendText(", instead of ")
        .appendValue(foundError);

	}

	/**
	 * Método que faz a verificação da exceção dada a mensagem de erro esperada.
	 */
	protected boolean matchesSafely(NegocioException item) {
		
		foundError = "";
		if (ValidatorUtil.isNotEmpty(item.getListaMensagens())){
			for (String msg : item.getListaMensagens().getMensagens()){
				foundError += msg+"::";
				if (msg.equals(expectedError)){
					return true;
				}
			}
		} else {
			foundError = item.getMessage();
			return item.getMessage().equals(expectedError);
		}
		return false;
	}

}
