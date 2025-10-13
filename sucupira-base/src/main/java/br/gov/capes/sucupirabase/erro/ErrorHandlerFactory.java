package br.gov.capes.sucupirabase.erro;


import javax.faces.context.ExceptionHandler;
import javax.faces.context.ExceptionHandlerFactory;
 
/**
 * Handler responsável pelas mensagens de erro
 * 
 * @author Mário Melo
 *
 */
public class ErrorHandlerFactory extends ExceptionHandlerFactory {
 
    private ExceptionHandlerFactory parent;
 
    public ErrorHandlerFactory(ExceptionHandlerFactory parent) {
        this.parent = parent;
    }
 
    @Override
    public ExceptionHandler getExceptionHandler() {
    	ExceptionHandler  result = parent.getExceptionHandler();
        result = new ErrorHandler(result);
 
        return result;
    }
 
 
}
