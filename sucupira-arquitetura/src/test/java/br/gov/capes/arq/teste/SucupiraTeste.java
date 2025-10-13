package br.gov.capes.arq.teste;
/**
 * Interface utilizada para padronizar os metodos de inicialização de componentes da plataforma nas classes de teste
 * 
 * @author taekob
 *
 */
public interface SucupiraTeste {

	/**
	 * Método que inicializara as dependencias dos processadores utilizados nas classes de teste do sistema
	 */
	public void inicializaProcessador();
	
	/**
	 * Método que inicializara as dependencias dos DAOs utilizados nas classes de teste do sistema
	 */
	public void inicializaDao();
	
}
