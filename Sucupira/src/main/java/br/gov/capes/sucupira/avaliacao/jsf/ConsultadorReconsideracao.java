package br.gov.capes.sucupira.avaliacao.jsf;

import br.gov.capes.arq.exceptions.ConfiguracaoAmbienteException;
import br.gov.capes.sucupira.avaliacao.dominio.AbstractFichaAvaliacao;
import br.gov.capes.sucupira.avaliacao.dominio.Reconsideracao;

/**
 * Método responsável por centralizar às ações referentes ao Consultador de
 * Reconsideração
 * 
 * @author Jusabe Samuel
 *
 */
public interface ConsultadorReconsideracao {

	public String selecionar(Reconsideracao reconsideracao) throws ConfiguracaoAmbienteException, Exception;
	
	public String selecionarFicha(AbstractFichaAvaliacao ficha) throws ConfiguracaoAmbienteException, Exception;
}
