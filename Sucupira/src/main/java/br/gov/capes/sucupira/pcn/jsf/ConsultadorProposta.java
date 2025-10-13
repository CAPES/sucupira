package br.gov.capes.sucupira.pcn.jsf;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.arq.exceptions.DAOException;

/**
 * Esta interface serve para centralizar as consultas propostas realizadas com a 
 * tela de filtro
 * 
 * @author Thalisson Muriel
 *
 */
public interface ConsultadorProposta {
	
	/**
	 * Responsável por redirecionar na tela de consultas das propostas
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String iniciarConsulta() throws Exception;
	
	/**
	 * Método que realiza o carregamento dos dados da proposta segundo a operação 
	 * que a utilizar
	 */
	public void recuperarDadosProposta() throws DAOException;
	
	/**
	 * Ação para onde o caso de uso deve redirecionar quando a proposta for selecionada
	 * 
	 * @return
	 * @throws ArqException
	 */
	public String finalizarConsulta() throws ArqException;
}
