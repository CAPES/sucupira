package br.gov.capes.sucupira.minter_dinter.jsf;

import java.io.IOException;
import java.sql.SQLException;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;

/**
 * Entidade responsável pelas informações referentes a consultador de Minter/Dinter
 * 
 * @author Breno Pessoa
 *
 */
public interface ConsultadorMinterDinter {

	/**
	 * Responsável por redirecionar na tela de consultas das propostas
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String iniciarConsulta() throws Exception;
	
	/**
	 * Método que realiza o carregamento dos dados da proposta segundo a operação que a utilizar
	 * @throws SQLException 
	 * @throws IOException 
	 * @throws ConfiguracaoAmbienteException 
	 */
	public void recuperarDadosProposta() throws Exception;
	
	/**
	 * Ação para onde o caso de uso deve redirecionar quando a proposta for selecionada
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String finalizarConsulta() throws ArqException;
}
