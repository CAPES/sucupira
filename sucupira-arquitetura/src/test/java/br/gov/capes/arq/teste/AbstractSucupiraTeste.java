package br.gov.capes.arq.teste;

import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.runners.MockitoJUnitRunner;

import br.gov.capes.arq.exceptions.DAOException;

/**
 * <p>Classe abstrata que concentra métodos e atributos de uso comum para criação de uma classe de testes na plataforma.</p>
 * 
 * <p>É esperado que toda e qualquer classe de testes do sistema herde dessa classe e implemente os métodos 
 * necessários para inicialização dos componentes que, por ventura, o teste necessite. </p>
 * 
 * <p>A classe contém um atributo {@link ExpectedException} que deve ser utilizado quando se deseja verificar 
 * o tratamento das exceções lançadas no caso de testes. Para casos de exceções customizadas, por exemplo, 
 * {@link DAOException}, é necessário a criação de um Matcher. Ver exemplo {@link NegocioExceptionMatcher}.</p>
 * 
 * <p>Existe a classe {@link #setup()} que é executado antes da execução dos casos de teste a fim de inicializar
 * componentes necessários.</p>
 * 
 * <p>Já esta anotada pra o uso de mock em JUnit através do Mockito.</p>
 * 
 * @author taekob
 *
 */
@RunWith(MockitoJUnitRunner.class)
public abstract class AbstractSucupiraTeste implements SucupiraTeste {

	/**
	 * Atributo utilizado para verificar o tratamento das exceções lançadas no caso de testes.
	 */
	@Rule
	public ExpectedException exception = ExpectedException.none();
	
	/**
	 * Método executado antes da execução dos casos de teste a fim de inicializar componentes necessários
	 */
	@Before
	public void setup() {
	    inicializaDao();
	    inicializaProcessador();
	}
	
	protected void lancaNegocioException(String msg){
		exception.expect(NegocioExceptionMatcher.hasCode(msg));
	}

}
