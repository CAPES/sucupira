package br.gov.capes.sucupira.avaliacao.jsf;

import br.gov.capes.arq.exceptions.ArqException;
import br.gov.capes.sucupira.avaliacao.dominio.ContextoAvaliacao;

/**
 * Esta interface serve para centralizar as consultas de contexto de avaliacao.
 * 
 * @author Taeko Elias
 *
 */
public interface ClientelaAvaliacao {
	
	public void setContexto(ContextoAvaliacao contexto) throws ArqException;

	public String iniciarConsulta() throws ArqException;
	
	public String iniciarCadastro() throws ArqException;
	
	public String finalizarCadastro() throws ArqException;
	
	public String finalizarAlterar() throws ArqException;
	
	public String finalizarRemover() throws Exception;
	
}
