package br.gov.capes.sucupira.avaliacao.jsf;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;

/**
 * Entidade responsável pelo Preenchimento de Ficha
 * 
 * @author Thalisson Muriel
 *
 */
public interface ConsultadorPreenchimentoFicha {
	
	public String selecionar(AbstractFichaAvaliacao abstractFicha) throws ConfiguracaoAmbienteException, Exception;

}