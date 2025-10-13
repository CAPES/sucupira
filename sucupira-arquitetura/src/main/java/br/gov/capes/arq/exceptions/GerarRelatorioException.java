package br.gov.capes.arq.exceptions;

import javax.ejb.ApplicationException;

/**
 * Exceção utilizada para falhas durante a geração ou recuperação de relatórios XLS.
 * Segue o padrão de exceções da arquitetura CAPES.
 *
 * @author Leysson
 */
@ApplicationException(rollback = true)
public class GerarRelatorioException extends ArqException {

    private static final long serialVersionUID = 1L;

    public GerarRelatorioException(Exception e) {
        super(e);
    }

    public GerarRelatorioException(String msg) {
        super(msg);
    }

    public GerarRelatorioException(String msg, Throwable e) {
        super(msg, e);
    }
}
