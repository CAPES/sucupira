package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Exceção utilizada para falhas durante a geração ou recuperação de relatórios XLS.
 * Segue o padrão de exceções da arquitetura CAPES.
 *
 * @author Leysson
 */
@ApplicationException(rollback = true)
public class AutoCompleteException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public AutoCompleteException(String message, Throwable cause) {
        super(message, cause);
    }
}
