package br.gov.capes.sucupirabase.jsf.componente;

import br.gov.capes.arq.exceptions.ArqException;

/**
 * Interface utilizada para centralizar as operações envolvendo navegação por abas e botões na plataforma
 * 
 */
public interface INavigationTabButtons {

	/** Método chamado para operar na mudança de abas. Recebe a aba de origem e a aba de destino. */
	String mudarAba(int abaOrigem, int abaDestino) throws Exception;
	
	/** Método utilizado pelo botão 'Avançar' na navegação por botões. */
	String avancar(int abaAtual) throws Exception;
	
	/** Método utilizado pelo botão 'Voltar' na navegação por botões. */
	String voltar(int abaAtual) throws Exception;
	
	/** Indica se a aba passada como parâmetro é a final. */
	boolean ultimaAba(int abaAtual);
	
	/** Indica a execução da operação de salvamento na aba 
	 * @throws ArqException */
	String salvar(int abaAtual) throws ArqException;
	
	/** Operação executada na ultima aba. 
	 * @throws ArqException */
	String finalizar() throws ArqException;
}
