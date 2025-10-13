package br.gov.capes.sucupira.publico.jsf;

import br.gov.capes.arq.exceptions.DAOException;

/**
 * Interface para garantir a padronização e a implementação dos métodos necessários para 
 * as consultas públicas
 * 
 * @author Jusabe Samuel
 *
 */

public interface BaseConsultaPublica {
	
	/**
	 * Método de entrada para a consulta pública
	 * 
	 * @return
	 * @throws Exception 
	 */
	public String entrarConsultaPublica() throws Exception;

	/**
	 * Método para limpar os objetos da consulta
	 */
	public void reset() throws Exception;
	
	/**
	 * Método para validar os filtros da consulta
	 * 
	 * @return
	 */
	public boolean validate() throws DAOException;
	
	/**
	 * Método que realiza as consultas baseado no filtros
	 * 
	 * @return
	 * @throws Exception
	 */
	public String consultar() throws Exception;
	
	/**
	 * Método usado para visualizar detalhadamente a entidade em questão
	 * 
	 * @return
	 */
	public String visualizar() throws Exception;
	
}
