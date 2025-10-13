package br.gov.capes.arq.helper;

import java.util.Arrays;

import br.gov.capes.arq.exceptions.NegocioException;
import br.gov.capes.arq.mensagem.ListaMensagemNegocio;
import br.gov.capes.arq.mensagem.ListaMensagens;

/**
 * Classe helper criada com o objetivo lidar com as exceções de negócio do
 * sistema
 */
public final class ExceptionHelper {

	/**
	 * Lança {@link NegocioException} com a mensagem informada caso a condição seja
	 * verdadeira
	 * 
	 * @param condicao
	 * @param mensagem
	 * @throws NegocioException
	 */
	public static void throwIf(boolean condicao, String mensagem, String ... parametros) throws NegocioException {
		if (condicao) {
			Object[] args = parametros != null ? Arrays.asList(parametros).toArray(new Object[parametros.length]) : null;
			throw new NegocioException(String.format(mensagem, args));
		}
	}
	
	/**
	 * Adiciona à lista de mensagens de negócio a mensagem informada caso a condição seja verdadeira
	 * 
	 * @param condicao
	 * @param mensagens
	 * @param mensagem
	 * @param parametros
	 * @throws NegocioException
	 */
	public static void addMsgIf(boolean condicao, ListaMensagemNegocio mensagens, String mensagem, String ... parametros) throws NegocioException {
		if (condicao) {
			Object[] args = parametros != null ? Arrays.asList(parametros).toArray(new Object[parametros.length]) : null;
			mensagens.addErro(mensagem, args);
		}
	}
	
	/**
	 * Adiciona à lista de mensagens de negócio a mensagem informada caso a condição seja verdadeira
	 * 
	 * @param condicao
	 * @param mensagens
	 * @param mensagem
	 * @param parametros
	 * @throws NegocioException
	 */
	public static void addMsgIf(boolean condicao, ListaMensagens mensagens, String mensagem, String ... parametros) throws NegocioException {
		if (condicao) {
			Object[] args = parametros != null ? Arrays.asList(parametros).toArray(new Object[parametros.length]) : null;
			mensagens.addErro(mensagem, args);
		}
	}
	
	/**
	 * Lança {@link NegocioException} caso possuam mensagens na lista
	 * 
	 * @param mensagens
	 * @throws NegocioException
	 */
	public static void throwIfNotEmpty(ListaMensagemNegocio mensagens) throws NegocioException {
		if (mensagens != null && !mensagens.isEmpty()) {
			throw new NegocioException(mensagens);
		}
	}

}
